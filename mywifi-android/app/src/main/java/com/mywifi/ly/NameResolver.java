package com.mywifi.ly;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.Charset;
import java.util.Locale;

/**
 * محاولة معرفة اسم جهاز متصل بدون صلاحيات خاصة:
 *  1) mDNS (يرد عليه iPhone / Mac / بعض الأجهزة)
 *  2) NetBIOS NBSTAT (يرد عليه حواسيب Windows)
 * أجهزة أندرويد لا تعلن اسمها، لذلك يمكن للمستخدم تسميتها يدوياً من التطبيق.
 */
final class NameResolver {
    private NameResolver() {}

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final int TIMEOUT_MS = 800;

    static String resolve(String ip) {
        String n = null;
        try {
            n = mdns(ip);
        } catch (Exception ignored) {
        }
        if (n == null) {
            try {
                n = netbios(ip);
            } catch (Exception ignored) {
            }
        }
        return clean(n);
    }

    private static String clean(String n) {
        if (n == null) return null;
        n = n.trim();
        if (n.toLowerCase(Locale.US).endsWith(".local")) n = n.substring(0, n.length() - 6);
        if (n.endsWith(".")) n = n.substring(0, n.length() - 1);
        n = n.replace('-', ' ').trim();
        return n.isEmpty() ? null : n;
    }

    // ------------------------------------------------------------------ mDNS

    private static String mdns(String ip) throws Exception {
        String[] o = ip.split("\\.");
        if (o.length != 4) return null;
        String rev = o[3] + "." + o[2] + "." + o[1] + "." + o[0] + ".in-addr.arpa";

        byte[] q = new byte[512];
        int p = 0;
        // header: id=0, flags=0, qdcount=1
        p += 4;
        q[p++] = 0;
        q[p++] = 1;
        p += 6;
        for (String label : rev.split("\\.")) {
            byte[] b = label.getBytes(UTF8);
            q[p++] = (byte) b.length;
            System.arraycopy(b, 0, q, p, b.length);
            p += b.length;
        }
        q[p++] = 0;
        q[p++] = 0;
        q[p++] = 12;          // QTYPE = PTR
        q[p++] = (byte) 0x80; // QCLASS = IN + unicast-response
        q[p++] = 1;

        DatagramSocket s = new DatagramSocket();
        try {
            s.setSoTimeout(TIMEOUT_MS);
            s.send(new DatagramPacket(q, p, InetAddress.getByName(ip), 5353));
            byte[] buf = new byte[1500];
            DatagramPacket r = new DatagramPacket(buf, buf.length);
            s.receive(r);
            return parseMdns(buf, r.getLength());
        } finally {
            s.close();
        }
    }

    private static String parseMdns(byte[] d, int len) {
        if (len < 12) return null;
        int qd = u16(d, 4);
        int an = u16(d, 6);
        int[] pos = {12};
        for (int i = 0; i < qd; i++) {
            readName(d, len, pos);
            pos[0] += 4;
        }
        for (int i = 0; i < an && pos[0] < len; i++) {
            readName(d, len, pos);
            if (pos[0] + 10 > len) return null;
            int type = u16(d, pos[0]);
            int rdlen = u16(d, pos[0] + 8);
            pos[0] += 10;
            if (type == 12) {
                int[] rp = {pos[0]};
                String name = readName(d, len, rp);
                return name.isEmpty() ? null : name;
            }
            pos[0] += rdlen;
        }
        return null;
    }

    /** يقرأ اسم DNS (يدعم الضغط بالمؤشرات) ويحدّث pos[0] إلى ما بعد الاسم. */
    private static String readName(byte[] p, int len, int[] pos) {
        StringBuilder sb = new StringBuilder();
        int off = pos[0];
        int end = -1;
        boolean jumped = false;
        int guard = 0;
        while (off < len && guard++ < 64) {
            int l = p[off] & 0xFF;
            if (l == 0) {
                off++;
                break;
            }
            if ((l & 0xC0) == 0xC0) {
                if (off + 1 >= len) break;
                int ptr = ((l & 0x3F) << 8) | (p[off + 1] & 0xFF);
                if (!jumped) {
                    end = off + 2;
                    jumped = true;
                }
                off = ptr;
                continue;
            }
            off++;
            if (off + l > len) break;
            if (sb.length() > 0) sb.append('.');
            sb.append(new String(p, off, l, UTF8));
            off += l;
        }
        pos[0] = jumped ? end : off;
        return sb.toString();
    }

    private static int u16(byte[] b, int i) {
        return ((b[i] & 0xFF) << 8) | (b[i + 1] & 0xFF);
    }

    // --------------------------------------------------------------- NetBIOS

    private static String netbios(String ip) throws Exception {
        byte[] q = new byte[50];
        q[0] = 0x4D;
        q[1] = 0x57;               // transaction id
        q[5] = 1;                  // qdcount = 1
        q[12] = 0x20;              // name length (32)
        q[13] = 'C';
        q[14] = 'K';
        for (int i = 15; i < 45; i++) q[i] = 'A';   // "*" + 15 NUL، مشفّرة
        q[45] = 0;                 // نهاية الاسم
        q[46] = 0;
        q[47] = 0x21;              // NBSTAT
        q[48] = 0;
        q[49] = 1;                 // IN

        DatagramSocket s = new DatagramSocket();
        try {
            s.setSoTimeout(TIMEOUT_MS);
            s.send(new DatagramPacket(q, q.length, InetAddress.getByName(ip), 137));
            byte[] buf = new byte[1024];
            DatagramPacket r = new DatagramPacket(buf, buf.length);
            s.receive(r);
            return parseNbstat(buf, r.getLength());
        } finally {
            s.close();
        }
    }

    private static String parseNbstat(byte[] d, int len) {
        if (len < 57) return null;
        int p = 12;
        // اسم السؤال/الجواب: إمّا مؤشر (2 بايت) أو 34 بايت
        if ((d[p] & 0xC0) == 0xC0) {
            p += 2;
        } else {
            while (p < len && d[p] != 0) p += (d[p] & 0xFF) + 1;
            p++;
        }
        p += 10; // type + class + ttl + rdlength
        if (p >= len) return null;
        int count = d[p++] & 0xFF;
        for (int i = 0; i < count && p + 18 <= len; i++, p += 18) {
            int suffix = d[p + 15] & 0xFF;
            int flags = ((d[p + 16] & 0xFF) << 8) | (d[p + 17] & 0xFF);
            boolean group = (flags & 0x8000) != 0;
            if (suffix == 0x00 && !group) {
                String name = new String(d, p, 15, UTF8).trim();
                if (!name.isEmpty()) return name;
            }
        }
        return null;
    }
}
