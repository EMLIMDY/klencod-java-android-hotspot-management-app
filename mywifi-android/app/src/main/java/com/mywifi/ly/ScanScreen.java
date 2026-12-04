package com.mywifi.ly;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** الشاشة الأولى: التعرف على الهاتف خطوة بخطوة، ثم زر عرض خيار نقطة الاتصال. */
final class ScanScreen {

    interface OnContinue {
        void onContinue();
    }

    private static final int OK = 0;
    private static final int WARN = 1;
    private static final int BAD = 2;

    private final Context c;
    private final OnContinue onContinue;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ScrollView root;
    private final List<Row> rows = new ArrayList<>();
    private PulseView pulse;
    private TextView statusTitle;
    private TextView statusSub;
    private TextView button;
    private boolean wifiSupported = true;

    private static final class Row {
        View container;
        FrameLayout badge;
        ImageView badgeIcon;
        TextView value;
        String valueText;
        int status;
    }

    ScanScreen(Context context, OnContinue cb) {
        this.c = context;
        this.onContinue = cb;
        root = new ScrollView(c);
        root.setFillViewport(true);
        root.setVerticalScrollBarEnabled(false);
        build();
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                startSequence();
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                handler.removeCallbacksAndMessages(null);
            }
        });
    }

    View getView() {
        return root;
    }

    private void build() {
        LinearLayout col = Ui.column(c);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(Ui.dp(c, 22), Ui.dp(c, 28), Ui.dp(c, 22), Ui.dp(c, 28));
        root.addView(col, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // الرادار
        FrameLayout radar = new FrameLayout(c);
        pulse = new PulseView(c);
        pulse.setSweep(true);
        radar.addView(pulse, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        FrameLayout core = new FrameLayout(c);
        core.setBackground(Ui.gradientOval(Ui.CYAN, Ui.VIOLET));
        ImageView wifi = Ui.icon(c, R.drawable.ic_wifi, Color.WHITE, 42);
        FrameLayout.LayoutParams wlp = new FrameLayout.LayoutParams(Ui.dp(c, 42), Ui.dp(c, 42), Gravity.CENTER);
        core.addView(wifi, wlp);
        radar.addView(core, new FrameLayout.LayoutParams(Ui.dp(c, 90), Ui.dp(c, 90), Gravity.CENTER));
        col.addView(radar, Ui.lp(Ui.dp(c, 230), Ui.dp(c, 230)));

        TextView name = Ui.text(c, c.getString(R.string.app_name), 32, Ui.TEXT, true);
        name.setLetterSpacing(0.02f);
        col.addView(name, Ui.lpm(c, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 4, 0, 0));

        TextView tag = Ui.text(c, c.getString(R.string.tagline), 13, Ui.TEXT2, false);
        tag.setGravity(Gravity.CENTER);
        col.addView(tag, Ui.lpm(c, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 8, 0, 0));

        statusTitle = Ui.text(c, c.getString(R.string.scan_working), 18, Ui.CYAN, true);
        statusTitle.setGravity(Gravity.CENTER);
        col.addView(statusTitle, Ui.lpm(c, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 26, 0, 0));

        statusSub = Ui.text(c, " ", 13, Ui.TEXT2, false);
        statusSub.setGravity(Gravity.CENTER);
        col.addView(statusSub, Ui.lpm(c, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 6, 0, 0));

        // بطاقة النتائج
        LinearLayout card = Ui.column(c);
        card.setBackground(Ui.card(c));
        card.setPadding(Ui.dp(c, 16), Ui.dp(c, 6), Ui.dp(c, 16), Ui.dp(c, 6));
        col.addView(card, Ui.lpm(c, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 22, 0, 0));

        wifiSupported = DeviceInfo.hasWifi(c);
        boolean locOn = DeviceInfo.isLocationOn(c);
        boolean perm = DeviceInfo.hasHotspotPermission(c);

        addRow(card, c.getString(R.string.chk_device), DeviceInfo.model(), OK, false);
        addRow(card, c.getString(R.string.chk_android), DeviceInfo.androidVersion(c), OK, false);
        addRow(card, c.getString(R.string.chk_id), DeviceInfo.androidId(c), OK, true);
        addRow(card, c.getString(R.string.chk_wifi),
                c.getString(wifiSupported ? R.string.val_supported : R.string.val_unsupported),
                wifiSupported ? OK : BAD, false);
        addRow(card, c.getString(R.string.chk_location),
                c.getString(locOn ? R.string.val_on : R.string.val_off), locOn ? OK : WARN, false);
        addRow(card, c.getString(R.string.chk_perm),
                c.getString(perm ? R.string.val_granted : R.string.val_will_ask), perm ? OK : WARN, false);

        // الزر
        button = Ui.primaryButton(c, c.getString(wifiSupported ? R.string.btn_continue : R.string.btn_unsupported),
                v -> {
                    if (wifiSupported && onContinue != null) onContinue.onContinue();
                });
        button.setVisibility(View.INVISIBLE);
        col.addView(button, Ui.lpm(c, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 22, 0, 0));
    }

    private void addRow(LinearLayout card, String label, String value, int status, boolean mono) {
        final Row r = new Row();
        r.valueText = value;
        r.status = status;

        LinearLayout row = Ui.row(c);
        row.setPadding(0, Ui.dp(c, 12), 0, Ui.dp(c, 12));
        row.setAlpha(0.35f);
        r.container = row;

        r.badge = new FrameLayout(c);
        r.badge.setBackground(Ui.oval(0x1AFFFFFF));
        r.badgeIcon = new ImageView(c);
        r.badgeIcon.setVisibility(View.INVISIBLE);
        r.badge.addView(r.badgeIcon, new FrameLayout.LayoutParams(Ui.dp(c, 14), Ui.dp(c, 14), Gravity.CENTER));
        row.addView(r.badge, Ui.lpm(c, Ui.dp(c, 26), Ui.dp(c, 26), 0, 0, 0, 12, 0));

        TextView l = Ui.text(c, label, 14, Ui.TEXT2, false);
        row.addView(l, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        r.value = Ui.text(c, "…", 14, Ui.TEXT, true);
        r.value.setSingleLine(true);
        r.value.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        r.value.setGravity(Gravity.END);
        r.value.setTextDirection(View.TEXT_DIRECTION_LTR);
        if (mono) r.value.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        row.addView(r.value, Ui.lpm(c, 0, ViewGroup.LayoutParams.WRAP_CONTENT, 1, 12, 0, 0, 0));

        card.addView(row, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (rows.size() < 5) {
            View d = new View(c);
            d.setBackgroundColor(0x12FFFFFF);
            card.addView(d, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(c, 1))));
        }
        rows.add(r);
    }

    private void startSequence() {
        handler.removeCallbacksAndMessages(null);
        for (int i = 0; i < rows.size(); i++) {
            final int idx = i;
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    reveal(idx);
                }
            }, 600 + i * 420L);
        }
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                finish();
            }
        }, 600 + rows.size() * 420L + 300);
    }

    private void reveal(int i) {
        Row r = rows.get(i);
        r.value.setText(r.valueText);
        int color = r.status == OK ? Ui.GREEN : (r.status == WARN ? Ui.AMBER : Ui.RED);
        int icon = r.status == OK ? R.drawable.ic_check : (r.status == WARN ? R.drawable.ic_info : R.drawable.ic_close);
        r.badge.setBackground(Ui.oval((color & 0x00FFFFFF) | 0x33000000));
        r.badgeIcon.setImageResource(icon);
        r.badgeIcon.setColorFilter(color);
        r.badgeIcon.setVisibility(View.VISIBLE);
        r.badgeIcon.setScaleX(0f);
        r.badgeIcon.setScaleY(0f);
        r.badgeIcon.animate().scaleX(1f).scaleY(1f).setDuration(320)
                .setInterpolator(new OvershootInterpolator(2.5f)).start();
        r.container.animate().alpha(1f).setDuration(260).start();
    }

    private void finish() {
        pulse.setSweep(false);
        statusTitle.setText(c.getString(R.string.scan_done));
        statusTitle.setTextColor(wifiSupported ? Ui.GREEN : Ui.RED);
        statusSub.setText(c.getString(wifiSupported ? R.string.scan_sub_ok : R.string.scan_sub_bad));
        button.setVisibility(View.VISIBLE);
        button.setAlpha(0f);
        button.setTranslationY(Ui.dp(c, 16));
        button.animate().alpha(wifiSupported ? 1f : 0.45f).translationY(0f).setDuration(380).start();
    }
}
