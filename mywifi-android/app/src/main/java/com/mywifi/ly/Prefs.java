package com.mywifi.ly;

import android.content.Context;
import android.content.SharedPreferences;

/** إعدادات التطبيق المحفوظة: الحد الأقصى للأجهزة، الفرض التلقائي، وأسماء الأجهزة المخصصة. */
final class Prefs {
    static final int MIN_DEVICES = 1;
    static final int MAX_DEVICES = 10;
    static final int DEFAULT_DEVICES = 5;

    private final SharedPreferences sp;

    Prefs(Context c) {
        sp = c.getApplicationContext().getSharedPreferences("mywifi_prefs", Context.MODE_PRIVATE);
    }

    int getMaxDevices() {
        int v = sp.getInt("max_devices", DEFAULT_DEVICES);
        return Math.max(MIN_DEVICES, Math.min(MAX_DEVICES, v));
    }

    void setMaxDevices(int v) {
        sp.edit().putInt("max_devices", Math.max(MIN_DEVICES, Math.min(MAX_DEVICES, v))).apply();
    }

    boolean isAutoEnforce() {
        return sp.getBoolean("auto_enforce", false);
    }

    void setAutoEnforce(boolean on) {
        sp.edit().putBoolean("auto_enforce", on).apply();
    }

    String getAlias(String key) {
        return sp.getString("alias_" + key, null);
    }

    void setAlias(String key, String alias) {
        SharedPreferences.Editor e = sp.edit();
        if (alias == null || alias.trim().isEmpty()) {
            e.remove("alias_" + key);
        } else {
            e.putString("alias_" + key, alias.trim());
        }
        e.apply();
    }
}
