package com.mywifi.ly;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** أدوات مساعدة لبناء الواجهة برمجياً (ألوان، خلفيات، نصوص، أيقونات). */
final class Ui {
    private Ui() {}

    // ---- لوحة الألوان ----
    static final int BG_TOP = 0xFF060A18;
    static final int BG_MID = 0xFF0C1330;
    static final int BG_BOTTOM = 0xFF1A1048;
    static final int CARD = 0x14FFFFFF;
    static final int CARD_STROKE = 0x1FFFFFFF;
    static final int CHIP = 0x1AFFFFFF;
    static final int TEXT = 0xFFF8FAFC;
    static final int TEXT2 = 0xFF9AA6C4;
    static final int TEXT3 = 0xFF6B7794;
    static final int CYAN = 0xFF22D3EE;
    static final int BLUE = 0xFF3B82F6;
    static final int VIOLET = 0xFF8B5CF6;
    static final int GREEN = 0xFF34D399;
    static final int RED = 0xFFF87171;
    static final int AMBER = 0xFFFBBF24;

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static float dpf(Context c, float v) {
        return v * c.getResources().getDisplayMetrics().density;
    }

    static GradientDrawable background() {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{BG_TOP, BG_MID, BG_BOTTOM});
    }

    static GradientDrawable shape(int color, float radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radiusPx);
        return g;
    }

    static GradientDrawable shape(int color, int strokeColor, int strokePx, float radiusPx) {
        GradientDrawable g = shape(color, radiusPx);
        g.setStroke(strokePx, strokeColor);
        return g;
    }

    static GradientDrawable oval(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    static GradientDrawable gradientOval(int c1, int c2) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        g.setShape(GradientDrawable.OVAL);
        return g;
    }

    static GradientDrawable gradient(int c1, int c2, float radiusPx) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        g.setCornerRadius(radiusPx);
        return g;
    }

    static GradientDrawable card(Context c) {
        return shape(CARD, CARD_STROKE, Math.max(1, dp(c, 1)), dpf(c, 22));
    }

    /** يضيف تأثير الضغط (Ripple) فوق خلفية موجودة. */
    static Drawable ripple(Drawable content, float radiusPx) {
        return new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), content, shape(Color.WHITE, radiusPx));
    }

    static TextView text(Context c, CharSequence s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    static ImageView icon(Context c, int resId, int tint, int sizeDp) {
        ImageView v = new ImageView(c);
        v.setImageResource(resId);
        v.setColorFilter(tint);
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
        return v;
    }

    /** زر أيقونة دائري صغير. */
    static ImageView iconButton(Context c, int resId, int tint, int sizeDp, int padDp,
                                CharSequence desc, View.OnClickListener l) {
        ImageView v = new ImageView(c);
        v.setImageResource(resId);
        v.setColorFilter(tint);
        int size = dp(c, sizeDp);
        v.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        int p = dp(c, padDp);
        v.setPadding(p, p, p, p);
        v.setBackground(ripple(oval(0x0DFFFFFF), size / 2f));
        v.setContentDescription(desc);
        v.setClickable(true);
        v.setOnClickListener(l);
        return v;
    }

    static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    static LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    /** LayoutParams بهوامش (start, top, end, bottom) بالـ dp — تدعم RTL. */
    static LinearLayout.LayoutParams lpm(Context c, int w, int h, float weight,
                                         int startDp, int topDp, int endDp, int bottomDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h, weight);
        p.setMarginStart(dp(c, startDp));
        p.topMargin = dp(c, topDp);
        p.setMarginEnd(dp(c, endDp));
        p.bottomMargin = dp(c, bottomDp);
        return p;
    }

    static View space(Context c, int heightDp) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, heightDp)));
        return v;
    }

    static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(0x14FFFFFF);
        v.setLayoutParams(lpm(c, LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1)), 0, 0, 12, 0, 12));
        return v;
    }

    static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    /** زر رئيسي متدرج اللون. */
    static TextView primaryButton(Context c, CharSequence label, View.OnClickListener l) {
        TextView b = text(c, label, 16, Color.WHITE, true);
        b.setGravity(Gravity.CENTER);
        float r = dpf(c, 18);
        b.setBackground(ripple(gradient(CYAN, VIOLET, r), r));
        b.setPadding(dp(c, 20), dp(c, 16), dp(c, 20), dp(c, 16));
        b.setClickable(true);
        b.setOnClickListener(l);
        return b;
    }

    /** زر ثانوي شفاف بحدود. */
    static TextView ghostButton(Context c, CharSequence label, int color, View.OnClickListener l) {
        TextView b = text(c, label, 14, color, true);
        b.setGravity(Gravity.CENTER);
        float r = dpf(c, 14);
        b.setBackground(ripple(shape(0x0DFFFFFF, 0x26FFFFFF, Math.max(1, dp(c, 1)), r), r));
        b.setPadding(dp(c, 16), dp(c, 11), dp(c, 16), dp(c, 11));
        b.setClickable(true);
        b.setOnClickListener(l);
        return b;
    }
}
