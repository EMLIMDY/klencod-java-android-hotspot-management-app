package com.mywifi.ly;

/** لقطة (غير قابلة للتعديل) لجهاز متصل بنقطة الاتصال. */
final class ConnectedDevice {
    final String ip;
    /** قد يكون null عندما يمنع النظام قراءة جدول ARP (أندرويد 10+). */
    final String mac;
    /** الاسم المكتشف تلقائياً (mDNS / NetBIOS) — قد يكون null. */
    final String name;

    ConnectedDevice(String ip, String mac, String name) {
        this.ip = ip;
        this.mac = mac;
        this.name = name;
    }

    /** مفتاح ثابت لحفظ الاسم المخصص: MAC إن وُجد وإلا IP. */
    String key() {
        return mac != null ? mac : ip;
    }

    String lastOctet() {
        int i = ip.lastIndexOf('.');
        return i >= 0 ? ip.substring(i + 1) : ip;
    }
}
