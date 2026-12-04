package com.mywifi.ly;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** حوارات مخصصة تتناسب مع تصميم التطبيق الداكن. */
final class Dialogs {
    private Dialogs() {}

    interface TextCallback {
        void onText(String text);
    }

    private static Dialog base(Context c, View panel) {
        Dialog d = new Dialog(c);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        FrameLayout wrap = new FrameLayout(c);
        int pad = Ui.dp(c, 22);
        wrap.setPadding(pad, 0, pad, 0);
        wrap.addView(panel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        d.setContentView(wrap);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setDimAmount(0.7f);
        }
        return d;
    }

    private static LinearLayout panel(Context c) {
        LinearLayout l = Ui.column(c);
        int p = Ui.dp(c, 22);
        l.setPadding(p, p, p, Ui.dp(c, 18));
        l.setBackground(Ui.shape(0xFF141B3A, 0x2EFFFFFF, Math.max(1, Ui.dp(c, 1)), Ui.dpf(c, 26)));
        return l;
    }

    static void confirm(Context c, int titleRes, CharSequence message, int positiveRes,
                        boolean danger, final Runnable onPositive) {
        final Dialog[] ref = new Dialog[1];
        LinearLayout p = panel(c);
        p.addView(Ui.text(c, c.getString(titleRes), 19, Ui.TEXT, true));
        TextView msg = Ui.text(c, message, 14, Ui.TEXT2, false);
        msg.setLineSpacing(Ui.dpf(c, 3), 1f);
        p.addView(msg, Ui.lpm(c, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 12, 0, 20));

        LinearLayout btns = Ui.row(c);
        TextView cancel = Ui.ghostButton(c, c.getString(R.string.cancel), Ui.TEXT2, v -> ref[0].dismiss());
        TextView ok;
        if (danger) {
            ok = Ui.ghostButton(c, c.getString(positiveRes), Ui.RED, v -> {
                ref[0].dismiss();
                if (onPositive != null) onPositive.run();
            });
            ok.setBackground(Ui.ripple(Ui.shape(0x26F87171, 0x66F87171, Math.max(1, Ui.dp(c, 1)), Ui.dpf(c, 14)), Ui.dpf(c, 14)));
        } else {
            ok = Ui.primaryButton(c, c.getString(positiveRes), v -> {
                ref[0].dismiss();
                if (onPositive != null) onPositive.run();
            });
            ok.setTextSize(14);
            ok.setPadding(Ui.dp(c, 16), Ui.dp(c, 11), Ui.dp(c, 16), Ui.dp(c, 11));
        }
        btns.addView(cancel, Ui.lpm(c, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1, 0, 0, 6, 0));
        btns.addView(ok, Ui.lpm(c, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f, 6, 0, 0, 0));
        p.addView(btns);

        ref[0] = base(c, p);
        ref[0].show();
    }

    static void input(final Context c, int titleRes, int hintRes, String initial, final TextCallback cb) {
        final Dialog[] ref = new Dialog[1];
        LinearLayout p = panel(c);
        p.addView(Ui.text(c, c.getString(titleRes), 19, Ui.TEXT, true));

        final EditText et = new EditText(c);
        et.setText(initial == null ? "" : initial);
        et.setSelection(et.getText().length());
        et.setHint(hintRes);
        et.setTextColor(Ui.TEXT);
        et.setHintTextColor(Ui.TEXT3);
        et.setTextSize(16);
        et.setSingleLine(true);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(28)});
        et.setBackground(Ui.shape(0x14FFFFFF, 0x33FFFFFF, Math.max(1, Ui.dp(c, 1)), Ui.dpf(c, 14)));
        et.setPadding(Ui.dp(c, 14), Ui.dp(c, 12), Ui.dp(c, 14), Ui.dp(c, 12));
        p.addView(et, Ui.lpm(c, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 14, 0, 18));

        LinearLayout btns = Ui.row(c);
        TextView cancel = Ui.ghostButton(c, c.getString(R.string.cancel), Ui.TEXT2, v -> ref[0].dismiss());
        TextView save = Ui.primaryButton(c, c.getString(R.string.save), v -> {
            ref[0].dismiss();
            if (cb != null) cb.onText(et.getText().toString());
        });
        save.setTextSize(14);
        save.setPadding(Ui.dp(c, 16), Ui.dp(c, 11), Ui.dp(c, 16), Ui.dp(c, 11));
        btns.addView(cancel, Ui.lpm(c, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1, 0, 0, 6, 0));
        btns.addView(save, Ui.lpm(c, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f, 6, 0, 0, 0));
        p.addView(btns);

        ref[0] = base(c, p);
        Window w = ref[0].getWindow();
        if (w != null) w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        ref[0].show();
    }

    /** يعرض الباركود بحجم كبير مع رفع سطوع الشاشة ليسهل مسحه من جهاز آخر. */
    static void qr(Context c, Bitmap bmp, String ssid) {
        if (bmp == null) return;
        final Dialog[] ref = new Dialog[1];
        LinearLayout p = panel(c);
        p.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = Ui.text(c, c.getString(R.string.qr_title), 20, Ui.TEXT, true);
        title.setGravity(Gravity.CENTER);
        p.addView(title);
        TextView name = Ui.text(c, ssid, 14, Ui.CYAN, true);
        name.setGravity(Gravity.CENTER);
        name.setTextDirection(View.TEXT_DIRECTION_LTR);
        p.addView(name, Ui.lpm(c, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 6, 0, 16));

        int avail = c.getResources().getDisplayMetrics().widthPixels - Ui.dp(c, 22 * 2 + 22 * 2 + 36);
        int size = Math.min(avail, Ui.dp(c, 300));
        FrameLayout tile = new FrameLayout(c);
        tile.setBackground(Ui.shape(Color.WHITE, Ui.dpf(c, 22)));
        int tp = Ui.dp(c, 16);
        tile.setPadding(tp, tp, tp, tp);
        ImageView img = new ImageView(c);
        img.setImageBitmap(bmp);
        img.setScaleType(ImageView.ScaleType.FIT_XY);
        tile.addView(img, new FrameLayout.LayoutParams(size, size));
        p.addView(tile, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView desc = Ui.text(c, c.getString(R.string.qr_desc), 13, Ui.TEXT2, false);
        desc.setGravity(Gravity.CENTER);
        desc.setLineSpacing(Ui.dpf(c, 3), 1f);
        p.addView(desc, Ui.lpm(c, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 4, 16, 4, 16));

        TextView close = Ui.primaryButton(c, c.getString(R.string.close), v -> ref[0].dismiss());
        close.setTextSize(14);
        p.addView(close, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ref[0] = base(c, p);
        Window w = ref[0].getWindow();
        if (w != null) {
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.screenBrightness = 1f;
            w.setAttributes(lp);
        }
        ref[0].show();
    }
}
