package com.cleantv.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

/**
 * Draws a {@link Motion} over the background at about 30 frames a second, only while started.
 * The rotator starts it while Home is on screen and stops it when Home leaves or the TV sits idle.
 */
public final class MotionView extends View {

    private static final long FRAME_MS = 33;

    private Motion motion;
    private String kind = Motion.NONE, theme = "";
    private long seed, lastFrame;
    private int variant;
    private boolean started;

    public MotionView(Context c) {
        super(c);
    }

    public MotionView(Context c, AttributeSet a) {
        super(c, a);
    }

    /** Switch to another kind of motion (Motion.NONE for none). The same scene and seed keeps the particles. */
    void setMotion(String kind, String theme, int variant, long seed) {
        if (kind.equals(this.kind) && theme.equals(this.theme) && variant == this.variant && seed == this.seed
                && motion != null) return;
        this.kind = kind;
        this.theme = theme;
        this.variant = variant;
        this.seed = seed;
        motion = null;
        if (!Motion.NONE.equals(kind)) {
            setAlpha(0f);
            animate().alpha(1f).setDuration(1200).start();
        }
        invalidate();
    }

    void start() {
        if (started) return;
        started = true;
        lastFrame = 0;
        invalidate();
    }

    void stop() {
        started = false;
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        motion = null;
    }

    @Override
    protected void onDraw(Canvas c) {
        if (Motion.NONE.equals(kind) || getWidth() == 0) return;
        if (motion == null) motion = new Motion(kind, getWidth(), getHeight(), seed, Motion.palette(theme, kind),
                SeasonArt.stage(theme, variant, seed));
        long now = SystemClock.uptimeMillis();
        if (started) {
            if (lastFrame != 0) motion.step((now - lastFrame) / 1000f);
            lastFrame = now;
        }
        motion.draw(c);
        if (started) postInvalidateDelayed(FRAME_MS);
    }
}
