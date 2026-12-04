package com.mywifi.ly;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Build;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** معلومات الهاتف الحالي + فحص الصلاحيات المطلوبة لتشغيل نقطة الاتصال. */
final class DeviceInfo {
    private DeviceInfo() {}

    static String model() {
        String maker = Build.MANUFACTURER == null ? "" : Build.MANUFACTURER.trim();
        String model = Build.MODEL == null ? "" : Build.MODEL.trim();
        if (model.isEmpty()) return capitalize(maker);
        if (!maker.isEmpty() && model.toLowerCase(Locale.US).startsWith(maker.toLowerCase(Locale.US))) {
            return capitalize(model);
        }
        return (capitalize(maker) + " " + model).trim();
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** رقم الهوية الخاص بالهاتف (ANDROID_ID). */
    static String androidId(Context c) {
        String id = null;
        try {
            id = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ANDROID_ID);
        } catch (Exception ignored) {
        }
        return (id == null || id.isEmpty()) ? "unknown" : id;
    }

    static String androidVersion(Context c) {
        return c.getString(R.string.android_fmt, Build.VERSION.RELEASE, Build.VERSION.SDK_INT);
    }

    static boolean hasWifi(Context c) {
        return c.getPackageManager().hasSystemFeature(PackageManager.FEATURE_WIFI);
    }

    static boolean isLocationOn(Context c) {
        try {
            LocationManager lm = (LocationManager) c.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return false;
            if (Build.VERSION.SDK_INT >= 28) return lm.isLocationEnabled();
            int mode = Settings.Secure.getInt(c.getContentResolver(), Settings.Secure.LOCATION_MODE,
                    Settings.Secure.LOCATION_MODE_OFF);
            return mode != Settings.Secure.LOCATION_MODE_OFF;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean granted(Context c, String perm) {
        return c.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED;
    }

    /** الصلاحية الأساسية لتشغيل النقطة: الموقع (8–12) أو الأجهزة القريبة (13+). */
    static boolean hasHotspotPermission(Context c) {
        if (Build.VERSION.SDK_INT >= 33) return granted(c, Manifest.permission.NEARBY_WIFI_DEVICES);
        return granted(c, Manifest.permission.ACCESS_FINE_LOCATION);
    }

    /** كل الصلاحيات التي لم تُمنح بعد (تشمل الإشعارات على أندرويد 13+). */
    static String[] missingPermissions(Context c) {
        List<String> list = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= 33) {
            if (!granted(c, Manifest.permission.NEARBY_WIFI_DEVICES)) {
                list.add(Manifest.permission.NEARBY_WIFI_DEVICES);
            }
            if (!granted(c, Manifest.permission.POST_NOTIFICATIONS)) {
                list.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        } else if (!granted(c, Manifest.permission.ACCESS_FINE_LOCATION)) {
            list.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        return list.toArray(new String[0]);
    }
}
