package com.mywifi.ly;

import android.content.Context;
import android.content.Intent;
import android.net.wifi.SoftApConfiguration;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * المتحكم الوحيد بنقطة الاتصال (Singleton).
 * يستخدم WifiManager.startLocalOnlyHotspot — الطريقة الرسمية الوحيدة المتاحة
 * للتطبيقات العادية على أندرويد 8+ (الاسم وكلمة السر يولّدهما النظام).
 */
final class HotspotController {

    enum State { OFF, STARTING, ON, FAILED }

    interface Listener {
        void onHotspotChanged();
    }

    static final int ERR_PERMISSION = -1;
    static final int ERR_NO_WIFI = -2;
    static final int ERR_UNKNOWN = -3;

    private static HotspotController instance;

    static synchronized HotspotController get(Context c) {
        if (instance == null) instance = new HotspotController(c.getApplicationContext());
        return instance;
    }

    private final Context app;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private final Prefs prefs;
    private final NetworkScanner scanner;

    private WifiManager.LocalOnlyHotspotReservation reservation;
    private State state = State.OFF;
    private String ssid;
    private String password;
    private int securityType = -1;
    private int errorCode;
    private List<ConnectedDevice> devices = Collections.emptyList();
    private boolean discoveryAvailable = true;
    private boolean scanned = false;
    private int generation;
    private long lastRestart;

    private final Runnable restartRunnable = new Runnable() {
        @Override
        public void run() {
            startInternal(0, true);
        }
    };

    private HotspotController(Context app) {
        this.app = app;
        this.prefs = new Prefs(app);
        this.scanner = new NetworkScanner(new NetworkScanner.Listener() {
            @Override
            public void onResult(final List<ConnectedDevice> list, final boolean available) {
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        onScan(list, available);
                    }
                });
            }
        });
    }

    // ------------------------------------------------------------ الحالة

    State getState() { return state; }
    String getSsid() { return ssid; }
    String getPassword() { return password; }
    int getErrorCode() { return errorCode; }
    List<ConnectedDevice> getDevices() { return devices; }
    boolean isDiscoveryAvailable() { return discoveryAvailable; }
    boolean hasScanned() { return scanned; }
    Prefs getPrefs() { return prefs; }

    /** نوع المصادقة لباركود الاتصال. */
    String qrAuth() {
        if (password == null || password.isEmpty()) return "nopass";
        if (securityType == 3) return "SAE"; // SECURITY_TYPE_WPA3_SAE
        return "WPA";
    }

    void addListener(Listener l) {
        if (!listeners.contains(l)) listeners.add(l);
    }

    void removeListener(Listener l) {
        listeners.remove(l);
    }

    private void notifyChanged() {
        for (Listener l : listeners) l.onHotspotChanged();
    }

    private void setState(State s) {
        state = s;
        notifyChanged();
    }

    // ------------------------------------------------------------ تشغيل / إيقاف

    /** يجب استدعاؤها بعد منح الصلاحيات. */
    void start() {
        if (state == State.STARTING || state == State.ON) return;
        main.removeCallbacks(restartRunnable);
        startInternal(0, false);
    }

    void stop() {
        main.removeCallbacks(restartRunnable);
        generation++;
        closeReservation();
        resetRuntime();
        setState(State.OFF);
    }

    /** إيقاف ثم تشغيل: يولّد النظام اسماً وكلمة سر جديدين، فتنقطع كل الأجهزة. */
    void restart() {
        if (state == State.OFF || state == State.FAILED) return;
        lastRestart = System.currentTimeMillis();
        main.removeCallbacks(restartRunnable);
        generation++;
        closeReservation();
        resetRuntime();
        setState(State.STARTING);
        main.postDelayed(restartRunnable, 1500);
    }

    void refreshDevices() {
        if (state == State.ON) scanner.scanNow();
    }

    /** يُستدعى عند تغيير الحد الأقصى أو خيار الفرض التلقائي. */
    void checkLimit() {
        if (state != State.ON) return;
        if (prefs.isAutoEnforce() && devices.size() > prefs.getMaxDevices()
                && System.currentTimeMillis() - lastRestart > 30000) {
            restart();
            Toast.makeText(app, R.string.restarted, Toast.LENGTH_LONG).show();
        }
    }

    private void resetRuntime() {
        scanner.stop();
        devices = Collections.emptyList();
        scanned = false;
        ssid = null;
        password = null;
        securityType = -1;
    }

    private void closeReservation() {
        if (reservation != null) {
            try {
                reservation.close();
            } catch (Exception ignored) {
            }
            reservation = null;
        }
    }

    private void fail(int code) {
        closeReservation();
        resetRuntime();
        errorCode = code;
        setState(State.FAILED);
    }

    private void startInternal(final int retries, final boolean fromRestart) {
        final int gen = ++generation;
        WifiManager wm = (WifiManager) app.getSystemService(Context.WIFI_SERVICE);
        if (wm == null) {
            fail(ERR_NO_WIFI);
            return;
        }
        errorCode = 0;
        if (state != State.STARTING) setState(State.STARTING);
        if (!fromRestart) startForegroundService();

        try {
            wm.startLocalOnlyHotspot(new WifiManager.LocalOnlyHotspotCallback() {
                @Override
                public void onStarted(WifiManager.LocalOnlyHotspotReservation r) {
                    if (gen != generation) {
                        try {
                            r.close();
                        } catch (Exception ignored) {
                        }
                        return;
                    }
                    onHotspotStarted(r);
                }

                @Override
                public void onStopped() {
                    if (gen != generation) return;
                    // أوقفها النظام (مثلاً المستخدم شغّل نقطة اتصال النظام)
                    reservation = null;
                    resetRuntime();
                    setState(State.OFF);
                }

                @Override
                public void onFailed(final int reason) {
                    if (gen != generation) return;
                    boolean transientError = reason == ERROR_INCOMPATIBLE_MODE || reason == ERROR_GENERIC;
                    if (fromRestart && retries < 2 && transientError) {
                        main.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (gen == generation) startInternal(retries + 1, true);
                            }
                        }, 1500);
                        return;
                    }
                    fail(reason);
                }
            }, main);
        } catch (SecurityException e) {
            fail(ERR_PERMISSION);
        } catch (Exception e) {
            fail(ERR_UNKNOWN);
        }
    }

    @SuppressWarnings("deprecation")
    private void onHotspotStarted(WifiManager.LocalOnlyHotspotReservation r) {
        reservation = r;
        String s = null;
        String p = null;
        int sec = -1;
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                SoftApConfiguration c = r.getSoftApConfiguration();
                if (c != null) {
                    s = c.getSsid();
                    p = c.getPassphrase();
                    sec = c.getSecurityType();
                }
            } else {
                WifiConfiguration c = r.getWifiConfiguration();
                if (c != null) {
                    s = unquote(c.SSID);
                    p = unquote(c.preSharedKey);
                    sec = 1; // WPA2-PSK
                }
            }
        } catch (Exception ignored) {
        }
        ssid = s == null ? "" : s;
        password = p;
        securityType = sec;
        scanned = false;
        devices = Collections.emptyList();
        state = State.ON;
        scanner.start();
        notifyChanged();
    }

    private static String unquote(String v) {
        if (v == null) return null;
        if (v.length() >= 2 && v.startsWith("\"") && v.endsWith("\"")) {
            return v.substring(1, v.length() - 1);
        }
        return v;
    }

    private void onScan(List<ConnectedDevice> list, boolean available) {
        if (state != State.ON) return;
        devices = new ArrayList<>(list);
        discoveryAvailable = available;
        scanned = true;
        notifyChanged();
        checkLimit();
    }

    private void startForegroundService() {
        try {
            app.startForegroundService(new Intent(app, HotspotService.class));
        } catch (Exception ignored) {
            // قد يُرفض إن كان التطبيق في الخلفية؛ الواجهة تعمل بدون خدمة أيضاً
        }
    }
}
