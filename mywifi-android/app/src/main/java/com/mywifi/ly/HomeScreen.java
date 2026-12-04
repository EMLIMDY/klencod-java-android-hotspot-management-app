package com.mywifi.ly;

import android.animation.LayoutTransition;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/** الشاشة الرئيسية: جهاز المستخدم + زر تشغيل النقطة + البيانات والباركود + الأجهزة المتصلة. */
final class HomeScreen implements HotspotController.Listener {

    interface Host {
        void requestStartHotspot();

        void openAppSettings();

        void openLocationSettings();
    }

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private final Activity a;
    private final Host host;
    private final HotspotController hc;
    private final Prefs prefs;
    private final ScrollView root;

    // رأس الصفحة
    private TextView chip;
    // البطل (زر التشغيل)
    private PulseView pulse;
    private FrameLayout powerBtn;
    private ImageView powerIcon;
    private TextView heroSub;
    // الأخطاء
    private LinearLayout errorCard;
    private TextView errorMsg;
    private LinearLayout errorActions;
    // البيانات
    private LinearLayout credsCard;
    private TextView ssidView;
    private TextView passView;
    private ImageView eyeBtn;
    private ImageView qrImage;
    private View qrLock;
    private boolean passVisible;
    private String lastPayload;
    private Bitmap qrBitmap;
    // الأجهزة
    private LinearLayout devicesCard;
    private TextView countChip;
    private TextView limitValue;
    private Switch autoSwitch;
    private LinearLayout overBanner;
    private TextView overText;
    private LinearLayout deviceList;
    private boolean suppressSwitch;

    HomeScreen(Activity activity, Host host) {
        this.a = activity;
        this.host = host;
        this.hc = HotspotController.get(activity);
        this.prefs = hc.getPrefs();

        root = new ScrollView(a);
        root.setFillViewport(true);
        root.setVerticalScrollBarEnabled(false);

        LinearLayout col = Ui.column(a);
        col.setPadding(Ui.dp(a, 18), Ui.dp(a, 16), Ui.dp(a, 18), Ui.dp(a, 32));
        LayoutTransition lt = new LayoutTransition();
        lt.enableTransitionType(LayoutTransition.CHANGING);
        col.setLayoutTransition(lt);
        root.addView(col, new ViewGroup.LayoutParams(MATCH, WRAP));

        col.addView(buildHeader());
        col.addView(buildPhoneCard(), Ui.lpm(a, MATCH, WRAP, 0, 0, 18, 0, 0));
        col.addView(buildHero(), Ui.lpm(a, MATCH, WRAP, 0, 0, 14, 0, 0));
        col.addView(buildError(), Ui.lpm(a, MATCH, WRAP, 0, 0, 14, 0, 0));
        col.addView(buildCreds(), Ui.lpm(a, MATCH, WRAP, 0, 0, 14, 0, 0));
        col.addView(buildDevices(), Ui.lpm(a, MATCH, WRAP, 0, 0, 14, 0, 0));
        col.addView(buildNote(), Ui.lpm(a, MATCH, WRAP, 0, 0, 14, 0, 0));

        refresh();
    }

    View getView() {
        return root;
    }

    void attach() {
        hc.addListener(this);
        refresh();
        hc.refreshDevices();
    }

    void detach() {
        hc.removeListener(this);
    }

    @Override
    public void onHotspotChanged() {
        refresh();
    }

    // ================================================================ البناء

    private View buildHeader() {
        LinearLayout row = Ui.row(a);
        ImageView logo = new ImageView(a);
        logo.setImageResource(R.drawable.app_icon);
        row.addView(logo, Ui.lp(Ui.dp(a, 46), Ui.dp(a, 46)));

        LinearLayout names = Ui.column(a);
        names.addView(Ui.text(a, a.getString(R.string.app_name), 24, Ui.TEXT, true));
        TextView tag = Ui.text(a, a.getString(R.string.tagline), 12, Ui.TEXT2, false);
        names.addView(tag, Ui.lpm(a, WRAP, WRAP, 0, 0, 4, 0, 0));
        row.addView(names, Ui.lpm(a, 0, WRAP, 1, 12, 0, 8, 0));

        chip = Ui.text(a, "", 12, Ui.TEXT, true);
        chip.setPadding(Ui.dp(a, 12), Ui.dp(a, 7), Ui.dp(a, 12), Ui.dp(a, 7));
        row.addView(chip, Ui.lp(WRAP, WRAP));
        return row;
    }

    private View buildPhoneCard() {
        LinearLayout card = Ui.column(a);
        card.setBackground(Ui.card(a));
        card.setPadding(Ui.dp(a, 16), Ui.dp(a, 16), Ui.dp(a, 16), Ui.dp(a, 14));

        LinearLayout top = Ui.row(a);
        FrameLayout av = new FrameLayout(a);
        av.setBackground(Ui.oval(0x1F22D3EE));
        av.addView(Ui.icon(a, R.drawable.ic_phone, Ui.CYAN, 22),
                new FrameLayout.LayoutParams(Ui.dp(a, 22), Ui.dp(a, 22), Gravity.CENTER));
        top.addView(av, Ui.lp(Ui.dp(a, 46), Ui.dp(a, 46)));

        LinearLayout info = Ui.column(a);
        TextView model = Ui.text(a, DeviceInfo.model(), 16, Ui.TEXT, true);
        model.setSingleLine(true);
        model.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(model);
        info.addView(Ui.text(a, DeviceInfo.androidVersion(a), 12, Ui.TEXT2, false),
                Ui.lpm(a, WRAP, WRAP, 0, 0, 5, 0, 0));
        top.addView(info, Ui.lpm(a, 0, WRAP, 1, 12, 0, 0, 0));
        card.addView(top);

        card.addView(Ui.divider(a));

        final String id = DeviceInfo.androidId(a);
        LinearLayout idRow = Ui.row(a);
        idRow.addView(Ui.icon(a, R.drawable.ic_info, Ui.TEXT3, 18));
        TextView label = Ui.text(a, a.getString(R.string.phone_id_label), 12, Ui.TEXT2, false);
        idRow.addView(label, Ui.lpm(a, WRAP, WRAP, 0, 8, 0, 8, 0));
        TextView idView = Ui.text(a, id, 13, Ui.TEXT, true);
        idView.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        idView.setSingleLine(true);
        idView.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        idView.setGravity(Gravity.END);
        idView.setTextDirection(View.TEXT_DIRECTION_LTR);
        idView.setOnClickListener(v -> copy(id));
        idRow.addView(idView, Ui.lp(0, WRAP, 1));
        idRow.addView(Ui.iconButton(a, R.drawable.ic_copy, Ui.TEXT2, 34, 8,
                a.getString(R.string.cd_copy), v -> copy(id)), Ui.lpm(a, WRAP, WRAP, 0, 6, 0, 0, 0));
        card.addView(idRow);
        return card;
    }

    private Drawable circleRipple(Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), content, Ui.oval(Color.WHITE));
    }

    private View buildHero() {
        LinearLayout card = Ui.column(a);
        card.setBackground(Ui.card(a));
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(Ui.dp(a, 16), Ui.dp(a, 14), Ui.dp(a, 16), Ui.dp(a, 20));

        FrameLayout stage = new FrameLayout(a);
        pulse = new PulseView(a);
        stage.addView(pulse, new FrameLayout.LayoutParams(MATCH, MATCH));

        powerBtn = new FrameLayout(a);
        powerBtn.setClickable(true);
        powerBtn.setContentDescription(a.getString(R.string.hotspot_title));
        powerBtn.setOnClickListener(v -> onPower());
        powerIcon = new ImageView(a);
        powerIcon.setImageResource(R.drawable.ic_power);
        powerBtn.addView(powerIcon, new FrameLayout.LayoutParams(Ui.dp(a, 44), Ui.dp(a, 44), Gravity.CENTER));
        stage.addView(powerBtn, new FrameLayout.LayoutParams(Ui.dp(a, 108), Ui.dp(a, 108), Gravity.CENTER));
        card.addView(stage, Ui.lp(Ui.dp(a, 230), Ui.dp(a, 230)));

        TextView title = Ui.text(a, a.getString(R.string.hotspot_title), 19, Ui.TEXT, true);
        card.addView(title, Ui.lpm(a, WRAP, WRAP, 0, 0, 2, 0, 0));
        heroSub = Ui.text(a, "", 13, Ui.TEXT2, false);
        heroSub.setGravity(Gravity.CENTER);
        card.addView(heroSub, Ui.lpm(a, WRAP, WRAP, 0, 0, 8, 0, 0));
        return card;
    }

    private View buildError() {
        errorCard = Ui.column(a);
        float r = Ui.dpf(a, 20);
        errorCard.setBackground(Ui.shape(0x22F87171, 0x55F87171, Math.max(1, Ui.dp(a, 1)), r));
        errorCard.setPadding(Ui.dp(a, 16), Ui.dp(a, 14), Ui.dp(a, 16), Ui.dp(a, 14));
        errorCard.setVisibility(View.GONE);

        LinearLayout head = Ui.row(a);
        head.addView(Ui.icon(a, R.drawable.ic_warning, Ui.RED, 20));
        head.addView(Ui.text(a, a.getString(R.string.err_title), 15, Ui.RED, true),
                Ui.lpm(a, WRAP, WRAP, 0, 8, 0, 0, 0));
        errorCard.addView(head);

        errorMsg = Ui.text(a, "", 13, Ui.TEXT, false);
        errorMsg.setLineSpacing(Ui.dpf(a, 3), 1f);
        errorCard.addView(errorMsg, Ui.lpm(a, MATCH, WRAP, 0, 0, 8, 0, 12));

        errorActions = Ui.row(a);
        errorCard.addView(errorActions);
        return errorCard;
    }

    private View buildCreds() {
        credsCard = Ui.row(a);
        credsCard.setBackground(Ui.card(a));
        credsCard.setPadding(Ui.dp(a, 16), Ui.dp(a, 16), Ui.dp(a, 16), Ui.dp(a, 14));
        credsCard.setGravity(Gravity.TOP);
        credsCard.setVisibility(View.GONE);

        LinearLayout left = Ui.column(a);
        left.addView(Ui.text(a, a.getString(R.string.net_name), 12, Ui.TEXT2, false));

        LinearLayout ssidRow = Ui.row(a);
        ssidView = Ui.text(a, "", 15, Ui.TEXT, true);
        ssidView.setTextDirection(View.TEXT_DIRECTION_LTR);
        ssidView.setMaxLines(2);
        ssidRow.addView(ssidView, Ui.lp(0, WRAP, 1));
        ssidRow.addView(Ui.iconButton(a, R.drawable.ic_copy, Ui.TEXT2, 32, 7, a.getString(R.string.cd_copy),
                v -> copy(hc.getSsid())), Ui.lpm(a, WRAP, WRAP, 0, 4, 0, 0, 0));
        left.addView(ssidRow, Ui.lpm(a, MATCH, WRAP, 0, 0, 4, 0, 0));

        left.addView(Ui.text(a, a.getString(R.string.password), 12, Ui.TEXT2, false),
                Ui.lpm(a, WRAP, WRAP, 0, 0, 14, 0, 0));

        LinearLayout passRow = Ui.row(a);
        passView = Ui.text(a, "", 14, Ui.TEXT, true);
        passView.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        passView.setTextDirection(View.TEXT_DIRECTION_LTR);
        passView.setMaxLines(2);
        passRow.addView(passView, Ui.lp(0, WRAP, 1));
        eyeBtn = Ui.iconButton(a, R.drawable.ic_eye, Ui.TEXT2, 32, 7, a.getString(R.string.cd_show), v -> {
            passVisible = !passVisible;
            updateCreds();
        });
        passRow.addView(eyeBtn, Ui.lpm(a, WRAP, WRAP, 0, 4, 0, 0, 0));
        passRow.addView(Ui.iconButton(a, R.drawable.ic_copy, Ui.TEXT2, 32, 7, a.getString(R.string.cd_copy),
                v -> copy(hc.getPassword())), Ui.lpm(a, WRAP, WRAP, 0, 2, 0, 0, 0));
        left.addView(passRow, Ui.lpm(a, MATCH, WRAP, 0, 0, 4, 0, 0));

        credsCard.addView(left, Ui.lp(0, WRAP, 1));

        // الباركود الصغير
        LinearLayout right = Ui.column(a);
        right.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout tile = new FrameLayout(a);
        float tr = Ui.dpf(a, 18);
        tile.setBackground(Ui.ripple(Ui.shape(Color.WHITE, tr), tr));
        int tp = Ui.dp(a, 9);
        tile.setPadding(tp, tp, tp, tp);
        tile.setClickable(true);
        tile.setContentDescription(a.getString(R.string.qr_title));
        tile.setOnClickListener(v -> onQrClick());
        qrImage = new ImageView(a);
        qrImage.setScaleType(ImageView.ScaleType.FIT_XY);
        tile.addView(qrImage, new FrameLayout.LayoutParams(MATCH, MATCH));

        FrameLayout lock = new FrameLayout(a);
        lock.setBackground(Ui.shape(0xE60B1020, tr));
        lock.addView(Ui.icon(a, R.drawable.ic_lock, Ui.AMBER, 28),
                new FrameLayout.LayoutParams(Ui.dp(a, 28), Ui.dp(a, 28), Gravity.CENTER));
        lock.setVisibility(View.GONE);
        qrLock = lock;
        FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(MATCH, MATCH);
        tile.addView(lock, llp);

        right.addView(tile, Ui.lp(Ui.dp(a, 96), Ui.dp(a, 96)));
        TextView hint = Ui.text(a, a.getString(R.string.qr_hint), 11, Ui.TEXT3, false);
        hint.setGravity(Gravity.CENTER);
        right.addView(hint, Ui.lpm(a, WRAP, WRAP, 0, 0, 7, 0, 0));
        credsCard.addView(right, Ui.lpm(a, WRAP, WRAP, 0, 14, 0, 0, 0));
        return credsCard;
    }

    private View buildDevices() {
        devicesCard = Ui.column(a);
        devicesCard.setBackground(Ui.card(a));
        devicesCard.setPadding(Ui.dp(a, 16), Ui.dp(a, 16), Ui.dp(a, 16), Ui.dp(a, 12));
        devicesCard.setVisibility(View.GONE);

        // العنوان
        LinearLayout head = Ui.row(a);
        head.addView(Ui.icon(a, R.drawable.ic_people, Ui.CYAN, 22));
        head.addView(Ui.text(a, a.getString(R.string.devices_title), 16, Ui.TEXT, true),
                Ui.lpm(a, 0, WRAP, 1, 10, 0, 8, 0));
        countChip = Ui.text(a, "0/0", 12, Ui.GREEN, true);
        countChip.setPadding(Ui.dp(a, 10), Ui.dp(a, 5), Ui.dp(a, 10), Ui.dp(a, 5));
        head.addView(countChip, Ui.lp(WRAP, WRAP));
        head.addView(Ui.iconButton(a, R.drawable.ic_refresh, Ui.TEXT2, 34, 8, a.getString(R.string.cd_refresh),
                v -> hc.refreshDevices()), Ui.lpm(a, WRAP, WRAP, 0, 6, 0, 0, 0));
        devicesCard.addView(head);

        devicesCard.addView(Ui.divider(a));

        // الحد الأقصى
        LinearLayout limitRow = Ui.row(a);
        LinearLayout lt = Ui.column(a);
        lt.addView(Ui.text(a, a.getString(R.string.limit_title), 14, Ui.TEXT, true));
        lt.addView(Ui.text(a, a.getString(R.string.limit_desc), 12, Ui.TEXT2, false),
                Ui.lpm(a, WRAP, WRAP, 0, 0, 4, 0, 0));
        limitRow.addView(lt, Ui.lp(0, WRAP, 1));
        limitRow.addView(Ui.iconButton(a, R.drawable.ic_remove, Ui.TEXT, 36, 9, a.getString(R.string.cd_minus), v -> {
            prefs.setMaxDevices(prefs.getMaxDevices() - 1);
            refresh();
            hc.checkLimit();
        }));
        limitValue = Ui.text(a, "5", 20, Ui.CYAN, true);
        limitValue.setGravity(Gravity.CENTER);
        limitRow.addView(limitValue, Ui.lp(Ui.dp(a, 38), WRAP));
        limitRow.addView(Ui.iconButton(a, R.drawable.ic_add, Ui.TEXT, 36, 9, a.getString(R.string.cd_plus), v -> {
            prefs.setMaxDevices(prefs.getMaxDevices() + 1);
            refresh();
            hc.checkLimit();
        }));
        devicesCard.addView(limitRow);

        // الفرض التلقائي
        LinearLayout autoRow = Ui.row(a);
        LinearLayout at = Ui.column(a);
        at.addView(Ui.text(a, a.getString(R.string.auto_enforce), 14, Ui.TEXT, true));
        TextView ad = Ui.text(a, a.getString(R.string.auto_enforce_desc), 12, Ui.TEXT2, false);
        at.addView(ad, Ui.lpm(a, WRAP, WRAP, 0, 0, 4, 0, 0));
        autoRow.addView(at, Ui.lp(0, WRAP, 1));
        autoSwitch = new Switch(a);
        autoSwitch.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Ui.CYAN, 0xFF94A3B8}));
        autoSwitch.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{0x6622D3EE, 0x33FFFFFF}));
        autoSwitch.setOnCheckedChangeListener((b, checked) -> {
            if (suppressSwitch) return;
            prefs.setAutoEnforce(checked);
            hc.checkLimit();
        });
        autoRow.addView(autoSwitch, Ui.lpm(a, WRAP, WRAP, 0, 10, 0, 0, 0));
        devicesCard.addView(autoRow, Ui.lpm(a, MATCH, WRAP, 0, 0, 14, 0, 0));

        // تنبيه تجاوز الحد
        overBanner = Ui.column(a);
        overBanner.setBackground(Ui.shape(0x22FBBF24, 0x55FBBF24, Math.max(1, Ui.dp(a, 1)), Ui.dpf(a, 16)));
        overBanner.setPadding(Ui.dp(a, 14), Ui.dp(a, 12), Ui.dp(a, 14), Ui.dp(a, 12));
        LinearLayout ob = Ui.row(a);
        ob.addView(Ui.icon(a, R.drawable.ic_warning, Ui.AMBER, 20));
        overText = Ui.text(a, "", 13, Ui.TEXT, true);
        ob.addView(overText, Ui.lpm(a, 0, WRAP, 1, 10, 0, 0, 0));
        overBanner.addView(ob);
        TextView fix = Ui.ghostButton(a, a.getString(R.string.over_limit_btn), Ui.AMBER, v ->
                Dialogs.confirm(a, R.string.remove_title, a.getString(R.string.restart_msg),
                        R.string.remove_btn, true, this::restartHotspot));
        overBanner.addView(fix, Ui.lpm(a, MATCH, WRAP, 0, 0, 10, 0, 0));
        overBanner.setVisibility(View.GONE);
        devicesCard.addView(overBanner, Ui.lpm(a, MATCH, WRAP, 0, 0, 14, 0, 0));

        devicesCard.addView(Ui.divider(a));

        deviceList = Ui.column(a);
        devicesCard.addView(deviceList);
        return devicesCard;
    }

    private View buildNote() {
        LinearLayout note = Ui.row(a);
        note.setGravity(Gravity.TOP);
        note.setBackground(Ui.shape(Ui.CHIP, Ui.dpf(a, 16)));
        note.setPadding(Ui.dp(a, 14), Ui.dp(a, 12), Ui.dp(a, 14), Ui.dp(a, 12));
        note.addView(Ui.icon(a, R.drawable.ic_info, Ui.TEXT3, 18), Ui.lpm(a, Ui.dp(a, 18), Ui.dp(a, 18), 0, 0, 1, 10, 0));
        TextView t = Ui.text(a, a.getString(R.string.note_local), 12, Ui.TEXT2, false);
        t.setLineSpacing(Ui.dpf(a, 3), 1f);
        note.addView(t, Ui.lp(0, WRAP, 1));
        return note;
    }

    // ================================================================ التحديث

    private void refresh() {
        HotspotController.State s = hc.getState();
        boolean on = s == HotspotController.State.ON;

        updateChip(s);
        updateHero(s);
        updateError(s);

        credsCard.setVisibility(on ? View.VISIBLE : View.GONE);
        devicesCard.setVisibility(on ? View.VISIBLE : View.GONE);
        if (on) {
            updateCreds();
            updateDevices();
        } else {
            passVisible = false;
        }
    }

    private void updateChip(HotspotController.State s) {
        int fg;
        int bg;
        String label;
        switch (s) {
            case ON:
                fg = Ui.GREEN;
                bg = 0x2234D399;
                label = a.getString(R.string.chip_on);
                break;
            case STARTING:
                fg = Ui.AMBER;
                bg = 0x22FBBF24;
                label = a.getString(R.string.chip_starting);
                break;
            case FAILED:
                fg = Ui.RED;
                bg = 0x22F87171;
                label = a.getString(R.string.chip_error);
                break;
            default:
                fg = Ui.TEXT2;
                bg = Ui.CHIP;
                label = a.getString(R.string.chip_off);
                break;
        }
        chip.setText("●  " + label);
        chip.setTextColor(fg);
        chip.setBackground(Ui.shape(bg, Ui.dpf(a, 20)));
    }

    private void updateHero(HotspotController.State s) {
        Drawable bg;
        int iconTint;
        int sub;
        boolean active;
        int pulseColor;
        switch (s) {
            case ON:
                bg = Ui.gradientOval(Ui.CYAN, Ui.VIOLET);
                iconTint = Color.WHITE;
                sub = R.string.hs_on;
                active = true;
                pulseColor = Ui.CYAN;
                break;
            case STARTING:
                bg = Ui.gradientOval(0xFFFBBF24, 0xFFF97316);
                iconTint = Color.WHITE;
                sub = R.string.hs_starting;
                active = true;
                pulseColor = Ui.AMBER;
                break;
            default:
                bg = Ui.gradientOval(0xFF2B3763, 0xFF1B2347);
                iconTint = Ui.TEXT2;
                sub = R.string.hs_off;
                active = false;
                pulseColor = Ui.CYAN;
                break;
        }
        powerBtn.setBackground(circleRipple(bg));
        powerIcon.setColorFilter(iconTint);
        pulse.setColor(pulseColor);
        pulse.setActive(active);
        heroSub.setText(sub);
    }

    private void updateError(HotspotController.State s) {
        if (s != HotspotController.State.FAILED) {
            errorCard.setVisibility(View.GONE);
            return;
        }
        int code = hc.getErrorCode();
        errorMsg.setText(errorText(code));
        errorActions.removeAllViews();
        errorActions.addView(Ui.ghostButton(a, a.getString(R.string.btn_retry), Ui.TEXT, v -> host.requestStartHotspot()));
        if (code == HotspotController.ERR_PERMISSION) {
            errorActions.addView(Ui.ghostButton(a, a.getString(R.string.btn_app_settings), Ui.CYAN,
                    v -> host.openAppSettings()), Ui.lpm(a, WRAP, WRAP, 0, 8, 0, 0, 0));
        } else if (code == android.net.wifi.WifiManager.LocalOnlyHotspotCallback.ERROR_GENERIC) {
            errorActions.addView(Ui.ghostButton(a, a.getString(R.string.btn_location_settings), Ui.CYAN,
                    v -> host.openLocationSettings()), Ui.lpm(a, WRAP, WRAP, 0, 8, 0, 0, 0));
        }
        errorCard.setVisibility(View.VISIBLE);
    }

    private String errorText(int code) {
        if (code == android.net.wifi.WifiManager.LocalOnlyHotspotCallback.ERROR_NO_CHANNEL) {
            return a.getString(R.string.err_no_channel);
        } else if (code == android.net.wifi.WifiManager.LocalOnlyHotspotCallback.ERROR_GENERIC) {
            return a.getString(R.string.err_generic);
        } else if (code == android.net.wifi.WifiManager.LocalOnlyHotspotCallback.ERROR_INCOMPATIBLE_MODE) {
            return a.getString(R.string.err_incompatible);
        } else if (code == android.net.wifi.WifiManager.LocalOnlyHotspotCallback.ERROR_TETHERING_DISALLOWED) {
            return a.getString(R.string.err_disallowed);
        } else if (code == HotspotController.ERR_PERMISSION) {
            return a.getString(R.string.err_permission);
        } else if (code == HotspotController.ERR_NO_WIFI) {
            return a.getString(R.string.err_no_wifi);
        }
        return a.getString(R.string.err_unknown, code);
    }

    private void updateCreds() {
        String ssid = hc.getSsid() == null ? "" : hc.getSsid();
        String pw = hc.getPassword();
        ssidView.setText(ssid);
        if (pw == null || pw.isEmpty()) {
            passView.setText("—");
        } else if (passVisible) {
            passView.setText(pw);
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < pw.length(); i++) sb.append('•');
            passView.setText(sb.toString());
        }
        eyeBtn.setImageResource(passVisible ? R.drawable.ic_eye_off : R.drawable.ic_eye);
        eyeBtn.setContentDescription(a.getString(passVisible ? R.string.cd_hide : R.string.cd_show));

        String payload = QrCode.wifiPayload(ssid, pw, hc.qrAuth());
        if (!payload.equals(lastPayload)) {
            qrBitmap = QrCode.create(payload, 640, 0xFF0B1020, Color.WHITE);
            qrImage.setImageBitmap(qrBitmap);
            lastPayload = payload;
        }
        qrLock.setVisibility(isFull() ? View.VISIBLE : View.GONE);
    }

    private boolean isFull() {
        return hc.getDevices().size() >= prefs.getMaxDevices();
    }

    private void updateDevices() {
        List<ConnectedDevice> list = hc.getDevices();
        int limit = prefs.getMaxDevices();
        int n = list.size();

        int color = n > limit ? Ui.RED : (n == limit ? Ui.AMBER : Ui.GREEN);
        countChip.setText(n + "/" + limit);
        countChip.setTextColor(color);
        countChip.setBackground(Ui.shape((color & 0x00FFFFFF) | 0x22000000, Ui.dpf(a, 20)));
        limitValue.setText(String.valueOf(limit));

        suppressSwitch = true;
        autoSwitch.setChecked(prefs.isAutoEnforce());
        suppressSwitch = false;

        if (n > limit) {
            overText.setText(a.getString(R.string.over_limit, n, limit));
            overBanner.setVisibility(View.VISIBLE);
        } else {
            overBanner.setVisibility(View.GONE);
        }

        deviceList.removeAllViews();
        if (list.isEmpty()) {
            int msg = !hc.hasScanned() ? R.string.devices_searching
                    : (!hc.isDiscoveryAvailable() ? R.string.devices_unavailable : R.string.devices_empty);
            TextView empty = Ui.text(a, a.getString(msg), 13, Ui.TEXT3, false);
            empty.setGravity(Gravity.CENTER);
            empty.setLineSpacing(Ui.dpf(a, 3), 1f);
            empty.setPadding(Ui.dp(a, 8), Ui.dp(a, 16), Ui.dp(a, 8), Ui.dp(a, 10));
            deviceList.addView(empty, Ui.lp(MATCH, WRAP));
            return;
        }
        for (ConnectedDevice d : list) {
            deviceList.addView(deviceRow(d), Ui.lpm(a, MATCH, WRAP, 0, 0, 0, 0, 8));
        }
    }

    private String displayName(ConnectedDevice d) {
        String alias = prefs.getAlias(d.key());
        if (alias == null && d.mac != null) alias = prefs.getAlias(d.ip);
        if (alias != null) return alias;
        if (d.name != null) return d.name;
        return a.getString(R.string.unknown_device, d.lastOctet());
    }

    private View deviceRow(final ConnectedDevice d) {
        final String name = displayName(d);
        LinearLayout row = Ui.row(a);
        float r = Ui.dpf(a, 16);
        row.setBackground(Ui.ripple(Ui.shape(0x0DFFFFFF, r), r));
        row.setPadding(Ui.dp(a, 12), Ui.dp(a, 10), Ui.dp(a, 6), Ui.dp(a, 10));
        row.setClickable(true);
        row.setOnClickListener(v -> rename(d, name));

        FrameLayout av = new FrameLayout(a);
        av.setBackground(Ui.oval(0x1F22D3EE));
        av.addView(Ui.icon(a, R.drawable.ic_phone, Ui.CYAN, 20),
                new FrameLayout.LayoutParams(Ui.dp(a, 20), Ui.dp(a, 20), Gravity.CENTER));
        row.addView(av, Ui.lp(Ui.dp(a, 42), Ui.dp(a, 42)));

        LinearLayout info = Ui.column(a);
        TextView n = Ui.text(a, name, 15, Ui.TEXT, true);
        n.setSingleLine(true);
        n.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(n);
        String detail = d.ip + (d.mac != null ? "  ·  " + d.mac : "");
        TextView det = Ui.text(a, detail, 11, Ui.TEXT2, false);
        det.setTypeface(Typeface.MONOSPACE);
        det.setSingleLine(true);
        det.setEllipsize(TextUtils.TruncateAt.END);
        det.setTextDirection(View.TEXT_DIRECTION_LTR);
        info.addView(det, Ui.lpm(a, WRAP, WRAP, 0, 0, 5, 0, 0));
        row.addView(info, Ui.lpm(a, 0, WRAP, 1, 12, 0, 6, 0));

        row.addView(Ui.iconButton(a, R.drawable.ic_edit, Ui.TEXT2, 36, 9, a.getString(R.string.cd_edit),
                v -> rename(d, name)));
        row.addView(Ui.iconButton(a, R.drawable.ic_delete, Ui.RED, 36, 9, a.getString(R.string.cd_delete),
                v -> Dialogs.confirm(a, R.string.remove_title, a.getString(R.string.remove_msg, name),
                        R.string.remove_btn, true, this::restartHotspot)), Ui.lpm(a, WRAP, WRAP, 0, 4, 0, 0, 0));
        return row;
    }

    // ================================================================ الإجراءات

    private void onPower() {
        HotspotController.State s = hc.getState();
        if (s == HotspotController.State.ON || s == HotspotController.State.STARTING) {
            hc.stop();
        } else {
            host.requestStartHotspot();
        }
    }

    private void onQrClick() {
        if (hc.getState() != HotspotController.State.ON || qrBitmap == null) return;
        if (isFull()) {
            Toast.makeText(a, a.getString(R.string.qr_full, hc.getDevices().size(), prefs.getMaxDevices()),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        Dialogs.qr(a, qrBitmap, hc.getSsid());
    }

    private void rename(final ConnectedDevice d, String current) {
        Dialogs.input(a, R.string.rename_title, R.string.rename_hint, current, text -> {
            prefs.setAlias(d.key(), text);
            refresh();
        });
    }

    private void restartHotspot() {
        hc.restart();
        Toast.makeText(a, R.string.restarted, Toast.LENGTH_LONG).show();
    }

    private void copy(String text) {
        if (text == null || text.isEmpty()) return;
        ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("mywifi", text));
            Toast.makeText(a, R.string.copied, Toast.LENGTH_SHORT).show();
        }
    }
}
