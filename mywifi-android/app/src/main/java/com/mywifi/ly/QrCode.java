package com.mywifi.ly;

import android.graphics.Bitmap;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.util.EnumMap;
import java.util.Map;

/** توليد باركود QR لاتصال الواي فاي (صيغة WIFI:T:WPA;S:name;P:pass;;). */
final class QrCode {
    private QrCode() {}

    /** auth: "WPA" أو "SAE" أو "nopass". */
    static String wifiPayload(String ssid, String password, String auth) {
        StringBuilder sb = new StringBuilder("WIFI:T:").append(auth).append(";S:");
        sb.append(quoteIfHex(escape(ssid))).append(';');
        if (!"nopass".equals(auth) && password != null) {
            sb.append("P:").append(quoteIfHex(escape(password))).append(';');
        }
        sb.append(";");
        return sb.toString();
    }

    private static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\' || ch == ';' || ch == ',' || ch == ':' || ch == '"') sb.append('\\');
            sb.append(ch);
        }
        return sb.toString();
    }

    /** القيم المكوّنة من أرقام hex فقط يجب وضعها بين علامتي اقتباس حتى لا تُفسَّر كـ hex. */
    private static String quoteIfHex(String s) {
        return s.matches("[0-9A-Fa-f]+") ? "\"" + s + "\"" : s;
    }

    static Bitmap create(String content, int size, int fg, int bg) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 0);
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            BitMatrix m = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints);
            int w = m.getWidth();
            int h = m.getHeight();
            int[] px = new int[w * h];
            for (int y = 0; y < h; y++) {
                int off = y * w;
                for (int x = 0; x < w; x++) {
                    px[off + x] = m.get(x, y) ? fg : bg;
                }
            }
            return Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888);
        } catch (WriterException | RuntimeException e) {
            return null;
        }
    }
}
