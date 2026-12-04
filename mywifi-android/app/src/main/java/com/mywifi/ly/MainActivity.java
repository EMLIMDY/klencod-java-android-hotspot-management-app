package com.mywifi.ly;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.FrameLayout;

/**
 * شاشة واحدة تنتقل بين:
 *  1) ScanScreen — التعرف على الهاتف
 *  2) HomeScreen — خيار نقطة الاتصال (تشغيل / بيانات / باركود / أجهزة)
 */
public class MainActivity extends Activity implements HomeScreen.Host {

    private static final int REQ_PERMISSIONS = 42;
    private static boolean introDone = false;

    private FrameLayout root;
    private HomeScreen home;
    private boolean started;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(Ui.background());
        root = new FrameLayout(this);
        setContentView(root);
        if (introDone) {
            showHome();
        } else {
            showScan();
        }
    }

    private void swap(View v) {
        root.removeAllViews();
        v.setAlpha(0f);
        root.addView(v, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        v.animate().alpha(1f).setDuration(350).start();
    }

    private void showScan() {
        ScanScreen s = new ScanScreen(this, new ScanScreen.OnContinue() {
            @Override
            public void onContinue() {
                introDone = true;
                showHome();
            }
        });
        swap(s.getView());
    }

    private void showHome() {
        if (home != null) home.detach();
        home = new HomeScreen(this, this);
        swap(home.getView());
        if (started) home.attach();
    }

    @Override
    protected void onStart() {
        super.onStart();
        started = true;
        if (home != null) home.attach();
    }

    @Override
    protected void onStop() {
        started = false;
        if (home != null) home.detach();
        super.onStop();
    }

    // ------------------------------------------------------------ الصلاحيات

    @Override
    public void requestStartHotspot() {
        if (!DeviceInfo.hasWifi(this)) return;
        String[] missing = DeviceInfo.missingPermissions(this);
        if (missing.length > 0) {
            requestPermissions(missing, REQ_PERMISSIONS);
            return;
        }
        proceedStart();
    }

    private void proceedStart() {
        // أندرويد 8–12 يرفض تشغيل النقطة إذا كانت خدمة الموقع متوقفة
        if (Build.VERSION.SDK_INT < 33 && !DeviceInfo.isLocationOn(this)) {
            Dialogs.confirm(this, R.string.location_off_title, getString(R.string.location_off_msg),
                    R.string.open_settings, false, new Runnable() {
                        @Override
                        public void run() {
                            openLocationSettings();
                        }
                    });
            return;
        }
        HotspotController.get(this).start();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_PERMISSIONS) return;
        if (DeviceInfo.hasHotspotPermission(this)) {
            proceedStart();
        } else {
            Dialogs.confirm(this, R.string.perm_title, getString(R.string.perm_msg),
                    R.string.btn_app_settings, false, new Runnable() {
                        @Override
                        public void run() {
                            openAppSettings();
                        }
                    });
        }
    }

    @Override
    public void openAppSettings() {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", getPackageName(), null));
            startActivity(i);
        } catch (ActivityNotFoundException ignored) {
        }
    }

    @Override
    public void openLocationSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
        } catch (ActivityNotFoundException ignored) {
        }
    }
}
