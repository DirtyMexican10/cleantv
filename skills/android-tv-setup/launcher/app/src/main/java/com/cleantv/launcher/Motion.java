package com.cleantv.launcher;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import java.util.Random;

/**
 * Light particle motion over a background: snow, leaves, petals, fireflies, bats, twinkling stars.
 *
 * Plain android.graphics, no View, so it can be previewed off the TV. Everything is allocated in the
 * constructor: step() and draw() create no objects, so a frame costs a few dozen simple shapes.
 */
final class Motion {

    static final String NONE = "none", SNOW = "snow", LEAVES = "leaves", PETALS = "petals",
            FIREFLIES = "fireflies", BATS = "bats", TWINKLE = "twinkle", EMBERS = "embers";

    private final String type;
    private final int w, h, n;
    private final Random r;
    private final float[] x, y, vx, vy, size, phase, rot, vr;
    private final int[] color;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint[] glows;
    private final Path shape = new Path();
    private float time;

    /**
     * @param palette colours for the particles; glows (fireflies, twinkle) use one pre-built shader per colour
     */
    Motion(String type, int w, int h, long seed, int[] palette) {
        this.type = type;
        this.w = Math.max(1, w);
        this.h = Math.max(1, h);
        this.r = new Random(seed);
        switch (type) {
            case SNOW: n = 110; break;
            case LEAVES: n = 16; break;
            case PETALS: n = 22; break;
            case FIREFLIES: n = 24; break;
            case BATS: n = 4; break;
            case TWINKLE: n = 36; break;
            case EMBERS: n = 45; break;
            default: n = 0;
        }
        x = new float[n]; y = new float[n]; vx = new float[n]; vy = new float[n];
        size = new float[n]; phase = new float[n]; rot = new float[n]; vr = new float[n];
        color = new int[n];
        for (int i = 0; i < n; i++) {
            color[i] = palette[r.nextInt(palette.length)];
            spawn(i, true);
        }
        // A unit glow per colour, drawn scaled: no shader is made per frame.
        glows = new Paint[palette.length];
        for (int i = 0; i < palette.length; i++) {
            glows[i] = new Paint(Paint.ANTI_ALIAS_FLAG);
            glows[i].setShader(new RadialGradient(0, 0, 1,
                    new int[]{palette[i], (palette[i] & 0x00FFFFFF) | 0x55000000, palette[i] & 0x00FFFFFF},
                    new float[]{0f, 0.35f, 1f}, Shader.TileMode.CLAMP));
        }
        buildShape();
    }

    boolean isStill() {
        return n == 0;
    }

    private void buildShape() {
        shape.reset();
        switch (type) {
            case LEAVES:
                // Unit leaf pointing right.
                shape.moveTo(-1, 0);
                shape.quadTo(0, -0.75f, 1, 0);
                shape.quadTo(0, 0.75f, -1, 0);
                shape.close();
                break;
            case PETALS:
                shape.addOval(-1f, -0.6f, 1f, 0.6f, Path.Direction.CW);
                break;
            case BATS:
                // Unit bat, wings spread; flapping scales it vertically.
                shape.moveTo(0, 0);
                shape.quadTo(-0.5f, -0.6f, -1.6f, -0.3f);
                shape.quadTo(-1.2f, 0, -1.3f, 0.15f);
                shape.quadTo(-0.9f, -0.05f, -0.7f, 0.25f);
                shape.quadTo(-0.4f, 0.05f, 0, 0.3f);
                shape.quadTo(0.4f, 0.05f, 0.7f, 0.25f);
                shape.quadTo(0.9f, -0.05f, 1.3f, 0.15f);
                shape.quadTo(1.2f, 0, 1.6f, -0.3f);
                shape.quadTo(0.5f, -0.6f, 0, 0);
                shape.close();
                shape.addCircle(0, 0.05f, 0.22f, Path.Direction.CW);
                break;
            default:
        }
    }

    /** Place particle i: anywhere at the start, otherwise just off the edge it enters from. */
    private void spawn(int i, boolean anywhere) {
        float s = Math.min(w, h);
        phase[i] = r.nextFloat() * 6.283f;
        rot[i] = r.nextFloat() * 360;
        switch (type) {
            case SNOW:
                size[i] = s * (0.0018f + r.nextFloat() * 0.0045f);
                // Bigger flakes are nearer: they fall faster.
                vy[i] = s * (0.025f + 0.9f * size[i] / s * 12f) + s * r.nextFloat() * 0.02f;
                vx[i] = s * (r.nextFloat() - 0.5f) * 0.01f;
                x[i] = r.nextFloat() * w;
                y[i] = anywhere ? r.nextFloat() * h : -size[i] * 2;
                break;
            case LEAVES:
            case PETALS:
                size[i] = s * (type.equals(LEAVES) ? 0.012f + r.nextFloat() * 0.014f : 0.006f + r.nextFloat() * 0.006f);
                vy[i] = s * (0.03f + r.nextFloat() * 0.035f);
                vx[i] = s * (type.equals(PETALS) ? -0.025f - r.nextFloat() * 0.03f : (r.nextFloat() - 0.6f) * 0.03f);
                vr[i] = (r.nextFloat() - 0.5f) * 140;
                x[i] = anywhere ? r.nextFloat() * w : r.nextFloat() * w * 1.3f;
                y[i] = anywhere ? r.nextFloat() * h : -size[i] * 3;
                break;
            case FIREFLIES:
                size[i] = s * (0.008f + r.nextFloat() * 0.012f);
                x[i] = r.nextFloat() * w;
                // Mostly in the lower middle, under the clock and above the dock.
                y[i] = h * (0.3f + r.nextFloat() * 0.38f);
                vx[i] = s * (r.nextFloat() - 0.5f) * 0.03f;
                vy[i] = s * (r.nextFloat() - 0.5f) * 0.02f;
                break;
            case BATS:
                size[i] = s * (0.014f + r.nextFloat() * 0.016f);
                boolean leftToRight = r.nextBoolean();
                vx[i] = s * (0.07f + r.nextFloat() * 0.08f) * (leftToRight ? 1 : -1);
                vy[i] = s * (r.nextFloat() - 0.5f) * 0.02f;
                x[i] = anywhere ? r.nextFloat() * w : (leftToRight ? -size[i] * 3 : w + size[i] * 3);
                y[i] = h * (0.22f + r.nextFloat() * 0.38f);
                // Space bats out: wait a while before entering again.
                if (!anywhere) x[i] -= Math.signum(vx[i]) * w * r.nextFloat() * 0.8f;
                break;
            case EMBERS:
                size[i] = s * (0.0015f + r.nextFloat() * 0.003f);
                // Rise from the fire low down, drifting right with the heat.
                vy[i] = -s * (0.04f + r.nextFloat() * 0.07f);
                vx[i] = s * (0.005f + r.nextFloat() * 0.025f);
                x[i] = r.nextFloat() * w;
                y[i] = anywhere ? h * (0.15f + r.nextFloat() * 0.6f) : h * (0.7f + r.nextFloat() * 0.1f);
                break;
            case TWINKLE:
                size[i] = s * (0.004f + r.nextFloat() * 0.01f);
                x[i] = r.nextFloat() * w;
                y[i] = h * (0.05f + r.nextFloat() * 0.6f);
                // Keep the clock (top left) and the buttons (top right) clear.
                if (y[i] < h * 0.22f && (x[i] < w * 0.32f || x[i] > w * 0.45f)) y[i] += h * 0.2f;
                vr[i] = 0.5f + r.nextFloat() * 1.5f;   // twinkles per second
                break;
            default:
        }
    }

    /** Advance by dt seconds. */
    void step(float dt) {
        if (n == 0) return;
        dt = Math.min(dt, 0.1f);   // after a pause, do not jump
        time += dt;
        for (int i = 0; i < n; i++) {
            switch (type) {
                case SNOW:
                    x[i] += (vx[i] + (float) Math.sin(time * 0.8f + phase[i]) * size[i] * 6) * dt;
                    y[i] += vy[i] * dt;
                    if (y[i] > h + size[i] * 2) spawn(i, false);
                    if (x[i] < -10) x[i] += w + 20; else if (x[i] > w + 10) x[i] -= w + 20;
                    break;
                case LEAVES:
                case PETALS:
                    x[i] += (vx[i] + (float) Math.sin(time * 1.1f + phase[i]) * size[i] * 4) * dt;
                    y[i] += vy[i] * dt;
                    rot[i] += vr[i] * dt;
                    if (y[i] > h + size[i] * 3 || x[i] < -size[i] * 4) spawn(i, false);
                    break;
                case FIREFLIES:
                    vx[i] += (r.nextFloat() - 0.5f) * size[i] * 4 * dt;
                    vy[i] += (r.nextFloat() - 0.5f) * size[i] * 4 * dt;
                    float lim = size[i] * 3;
                    vx[i] = Math.max(-lim, Math.min(lim, vx[i]));
                    vy[i] = Math.max(-lim, Math.min(lim, vy[i]));
                    x[i] += vx[i] * dt;
                    y[i] += vy[i] * dt;
                    if (x[i] < 0 || x[i] > w) vx[i] = -vx[i];
                    if (y[i] < h * 0.25f || y[i] > h * 0.72f) vy[i] = -vy[i];
                    break;
                case EMBERS:
                    x[i] += (vx[i] + (float) Math.sin(time * 2.3f + phase[i]) * size[i] * 10) * dt;
                    y[i] += vy[i] * dt;
                    if (y[i] < h * 0.1f || x[i] > w + 10) spawn(i, false);
                    break;
                case BATS:
                    x[i] += vx[i] * dt;
                    y[i] += (vy[i] + (float) Math.sin(time * 2 + phase[i]) * size[i] * 2) * dt;
                    if (x[i] < -w * 0.9f || x[i] > w * 1.9f) spawn(i, false);
                    break;
                default:
            }
        }
    }

    void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            switch (type) {
                case SNOW: {
                    paint.setColor(withAlpha(color[i], 90 + (int) (size[i] / Math.min(w, h) * 20000)));
                    c.drawCircle(x[i], y[i], size[i], paint);
                    break;
                }
                case LEAVES:
                case PETALS: {
                    paint.setColor(color[i]);
                    c.save();
                    c.translate(x[i], y[i]);
                    c.rotate(rot[i]);
                    // A tumbling leaf shows its edge now and then.
                    c.scale(size[i], size[i] * (0.35f + 0.65f * Math.abs((float) Math.cos(time * 1.7f + phase[i]))));
                    c.drawPath(shape, paint);
                    c.restore();
                    break;
                }
                case FIREFLIES: {
                    float pulse = 0.25f + 0.75f * Math.max(0f, (float) Math.sin(time * 1.3f + phase[i]));
                    Paint g = glows[i % glows.length];
                    g.setAlpha((int) (255 * pulse));
                    c.save();
                    c.translate(x[i], y[i]);
                    c.scale(size[i], size[i]);
                    c.drawCircle(0, 0, 1, g);
                    c.restore();
                    break;
                }
                case EMBERS: {
                    // Fade out as they climb; flicker as they go.
                    float life = Math.max(0f, Math.min(1f, (y[i] - h * 0.1f) / (h * 0.6f)));
                    float flicker = 0.6f + 0.4f * (float) Math.sin(time * 11 + phase[i] * 3);
                    paint.setColor(withAlpha(color[i], (int) (255 * life * flicker)));
                    c.drawCircle(x[i], y[i], size[i], paint);
                    break;
                }
                case BATS: {
                    if (x[i] < -size[i] * 3 || x[i] > w + size[i] * 3) break;
                    paint.setColor(0xF0050208);
                    float flap = 0.35f + 0.65f * Math.abs((float) Math.sin(time * 9 + phase[i]));
                    c.save();
                    c.translate(x[i], y[i]);
                    c.scale(size[i] * Math.signum(vx[i]), size[i] * flap);
                    c.drawPath(shape, paint);
                    c.restore();
                    break;
                }
                case TWINKLE: {
                    float t = 0.5f + 0.5f * (float) Math.sin(time * vr[i] * 3.1416f + phase[i]);
                    t = t * t * t;   // mostly dim, short bright peaks
                    Paint g = glows[i % glows.length];
                    g.setAlpha((int) (40 + 215 * t));
                    float rad = size[i] * (0.6f + 0.8f * t);
                    c.save();
                    c.translate(x[i], y[i]);
                    c.scale(rad, rad);
                    c.drawCircle(0, 0, 1, g);
                    c.restore();
                    break;
                }
                default:
            }
        }
    }

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    /** Colours for each motion, matched to the scenes. */
    static int[] palette(String key, String motion) {
        switch (motion) {
            case SNOW: return new int[]{Color.WHITE, 0xFFE8F0FF};
            case LEAVES: return new int[]{0xE0C1502E, 0xE0D9822B, 0xE0E3A33B, 0xE09B3420};
            case PETALS: return Seasons.EASTER.equals(key)
                    ? new int[]{0xD0F7B5C8, 0xD0F9E7A0, 0xD0C9B5F7, 0xD0FFFFFF}
                    : new int[]{0xD0F4A6C1, 0xD0F7C6D9, 0xD0FFFFFF};
            case FIREFLIES: if (Seasons.FANTASY.equals(key)) return new int[]{0xFF8AE8FF, 0xFFB8FFF0, 0xFFC9B8FF};
                return Seasons.HALLOWEEN.equals(key)
                    ? new int[]{0xFF9CFF8A, 0xFFC6FF6B}
                    : new int[]{0xFFFFE28A, 0xFFFFF1B8, 0xFFD9FF8A};
            case EMBERS: return new int[]{0xFFFFB040, 0xFFFF7A1A, 0xFFFFE08A, 0xFFFF5A10};
            case TWINKLE: if (Seasons.SPACE.equals(key)) return new int[]{0xFFFFFFFF, 0xFFBFD8FF, 0xFFFFD6F0};
                return Seasons.CHRISTMAS.equals(key)
                    ? new int[]{0xFFFF4D4D, 0xFFFFC857, 0xFF5CDB95, 0xFFFFF1D0}
                    : new int[]{0xFFFFFFFF, 0xFFDDE8FF, 0xFFFFF4DA};
            default: return new int[]{Color.WHITE};
        }
    }
}
