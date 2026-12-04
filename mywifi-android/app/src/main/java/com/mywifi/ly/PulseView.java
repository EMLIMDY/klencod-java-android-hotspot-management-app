package com.mywifi.ly;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.SweepGradient;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** حلقات نابضة متحركة (مع مؤشر رادار اختياري) تُرسم خلف الأزرار. */
public class PulseView extends View {
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sweepPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private ValueAnimator animator;
    private float t;
    private boolean active = true;
    private boolean sweep;
    private int color = Ui.CYAN;

    public PulseView(Context c) {
        super(c);
        density = c.getResources().getDisplayMetrics().density;
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(1.5f * density);
    }

    void setSweep(boolean s) {
        sweep = s;
        invalidate();
    }

    void setColor(int c) {
        color = c;
        rebuildShader();
        invalidate();
    }

    void setActive(boolean a) {
        active = a;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        rebuildShader();
    }

    private void rebuildShader() {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;
        int clear = color & 0x00FFFFFF;
        int strong = clear | 0x99000000;
        sweepPaint.setShader(new SweepGradient(w / 2f, h / 2f,
                new int[]{clear, clear, strong}, new float[]{0f, 0.72f, 1f}));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(2800);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                t = (Float) a.getAnimatedValue();
                invalidate();
            }
        });
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float maxR = Math.min(cx, cy) - 2 * density;
        if (maxR <= 0) return;

        // حلقات ثابتة خافتة
        ring.setColor(color);
        ring.setAlpha(active ? 38 : 22);
        canvas.drawCircle(cx, cy, maxR * 0.62f, ring);
        canvas.drawCircle(cx, cy, maxR * 0.82f, ring);
        canvas.drawCircle(cx, cy, maxR, ring);

        if (active) {
            for (int i = 0; i < 3; i++) {
                float p = (t + i / 3f) % 1f;
                float r = maxR * (0.40f + 0.60f * p);
                ring.setColor(color);
                ring.setAlpha((int) (150 * (1f - p)));
                canvas.drawCircle(cx, cy, r, ring);
            }
        }

        if (sweep && sweepPaint.getShader() != null) {
            canvas.save();
            canvas.rotate(t * 360f, cx, cy);
            canvas.drawCircle(cx, cy, maxR * 0.97f, sweepPaint);
            canvas.restore();
        }
    }
}
