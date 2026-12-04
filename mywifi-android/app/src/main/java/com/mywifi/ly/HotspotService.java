package com.mywifi.ly;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.IBinder;

/** خدمة أمامية تُبقي نقطة الاتصال تعمل حتى لو أُغلقت واجهة التطبيق. */
public class HotspotService extends Service implements HotspotController.Listener {

    static final String ACTION_STOP = "com.mywifi.ly.action.STOP";
    private static final String CHANNEL_ID = "hotspot_status";
    private static final int NOTIF_ID = 1001;

    private HotspotController controller;
    private boolean listening;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        controller = HotspotController.get(this);
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID,
                    getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            nm.createNotificationChannel(ch);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            controller.stop();
            stopForeground(STOP_FOREGROUND_REMOVE);
            stopSelf();
            return START_NOT_STICKY;
        }
        Notification n = buildNotification();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
        } else {
            startForeground(NOTIF_ID, n);
        }
        if (!listening) {
            controller.addListener(this);
            listening = true;
        }
        // ربما انتهت الحالة قبل بدء الخدمة
        HotspotController.State s = controller.getState();
        if (s == HotspotController.State.OFF || s == HotspotController.State.FAILED) {
            stopForeground(STOP_FOREGROUND_REMOVE);
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onHotspotChanged() {
        HotspotController.State s = controller.getState();
        if (s == HotspotController.State.OFF || s == HotspotController.State.FAILED) {
            stopForeground(STOP_FOREGROUND_REMOVE);
            stopSelf();
            return;
        }
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) nm.notify(NOTIF_ID, buildNotification());
    }

    @Override
    public void onDestroy() {
        if (listening) {
            controller.removeListener(this);
            listening = false;
        }
        super.onDestroy();
    }

    private Notification buildNotification() {
        String text;
        if (controller.getState() == HotspotController.State.ON) {
            text = getString(R.string.notif_text, controller.getSsid(), controller.getDevices().size());
        } else {
            text = getString(R.string.hs_starting);
        }

        int flags = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), flags);
        Intent stop = new Intent(this, HotspotService.class).setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 1, stop, flags);

        Notification.Action stopAction = new Notification.Action.Builder(
                Icon.createWithResource(this, R.drawable.ic_power),
                getString(R.string.notif_stop), stopPi).build();

        return new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_wifi)
                .setContentTitle(getString(R.string.notif_title))
                .setContentText(text)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(Notification.CATEGORY_SERVICE)
                .setContentIntent(open)
                .addAction(stopAction)
                .build();
    }
}
