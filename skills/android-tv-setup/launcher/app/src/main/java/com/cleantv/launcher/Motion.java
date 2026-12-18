package com.cleantv.launcher;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import java.util.Random;

/**
 * Light particle motion over a background: snow, leaves, petals, fireflies, bats, twinkling stars,
 * embers, and for the cinema scenes dust in a flickering projector beam, sweeping searchlights,
 * rain, and turning film reels.
 *
 * Plain android.graphics, no View, so it can be previewed off the TV. Everything is allocated in the
 * constructor: step() and draw() create no objects, so a frame costs a few dozen simple shapes.
 */
final class Motion {

    static final String NONE = "none", SNOW = "snow", LEAVES = "leaves", PETALS = "petals",
            FIREFLIES = "fireflies", BATS = "bats", TWINKLE = "twinkle", EMBERS = "embers",
            PROJECTOR = "projector", SEARCHLIGHTS = "searchlights", RAIN = "rain", REELS = "reels";

    private final String type;
    private final int w, h, n;
    private final Random r;
    private final float[] x, y, vx, vy, size, phase, rot, vr;
    private final int[] color;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint[] glows;
    private final Path shape = new Path();
    /** Where the moving parts sit, as fractions of the size: see {@link CinemaArt#stage}. Null for most kinds. */
    private final float[] stage;
    /** The projector beam (PROJECTOR, REELS) and the unit searchlight beam, built once. */
    private final Path cone = new Path();
    private final Paint conePaint = new Paint(Paint.ANTI_ALIAS_FLAG), beamPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float time;

    Motion(String type, int w, int h, long seed, int[] palette) {
        this(type, w, h, seed, palette, null);
    }

    /**
     * @param palette colours for the particles; glows (fireflies, twinkle) use one pre-built shader per colour
     * @param stage   positions for the cinema motions; a kind that needs one and gets none stays still
     */
    Motion(String type, int w, int h, long seed, int[] palette, float[] stage) {
        this.w = Math.max(1, w);
        this.h = Math.max(1, h);
        this.r = new Random(seed);
        boolean staged = needsStage(type);
        this.stage = staged && stage != null && stage.length >= minStage(type) ? stage : null;
        if (staged && this.stage == null) type = NONE;
        this.type = type;
        switch (type) {
            case SNOW: n = 110; break;
            case LEAVES: n = 16; break;
            case PETALS: n = 22; break;
            case FIREFLIES: n = 24; break;
            case BATS: n = 4; break;
            case TWINKLE: n = 36; break;
            case EMBERS: n = 45; break;
            case PROJECTOR: n = 40; break;
            case REELS: n = 28; break;
            case SEARCHLIGHTS: n = this.stage.length - 1; break;
            case RAIN: n = 120; break;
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
        if (this.stage != null) buildStage(palette[0]);
    }

    private static boolean needsStage(String type) {
        return PROJECTOR.equals(type) || REELS.equals(type) || SEARCHLIGHTS.equals(type) || RAIN.equals(type);
    }

    private static int minStage(String type) {
        switch (type) {
            case PROJECTOR: return 6;
            case REELS: return 12;
            case SEARCHLIGHTS: return 2;
            default: return 3;
        }
    }

    /** Beam shapes and their gradients, made once so that drawing allocates nothing. */
    private void buildStage(int light) {
        if (PROJECTOR.equals(type) || REELS.equals(type)) {
            float sx = stage[0] * w, sy = stage[1] * h, ax = stage[2] * w, ay = stage[3] * h, bx = stage[4] * w, by = stage[5] * h;
            cone.moveTo(sx, sy);
            cone.lineTo(ax, ay);
            cone.lineTo(bx, by);
            cone.close();
            conePaint.setShader(new LinearGradient(sx, sy, (ax + bx) / 2, (ay + by) / 2,
                    new int[]{withAlpha(light, 46), withAlpha(light, 14), withAlpha(light, 0)},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        } else if (SEARCHLIGHTS.equals(type)) {
            // Unit beam pointing up from the origin: narrow at the lamp, wide and faint at the top.
            cone.moveTo(-0.006f, 0);
            cone.lineTo(-0.06f, -1);
            cone.lineTo(0.06f, -1);
            cone.lineTo(0.006f, 0);
            cone.close();
            beamPaint.setShader(new LinearGradient(0, 0, 0, -1,
                    new int[]{withAlpha(light, 120), withAlpha(light, 40), withAlpha(light, 0)},
                    new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        }
    }

    /**
     * A film reel: metal disc, five windows onto the film wound inside, hub. Shared with the drawing,
     * so the still picture and the turning one match. Allocates nothing.
     */
    static void reel(Canvas c, float x, float y, float rad, float deg, Paint p) {
        p.setColor(0xFF3A3F47);
        c.drawCircle(x, y, rad, p);
        p.setColor(0xFF23262B);
        c.drawCircle(x, y, rad * 0.94f, p);
        p.setColor(0xFF0B0A09);
        for (int k = 0; k < 5; k++) {
            double a = Math.toRadians(deg + k * 72);
            c.drawCircle(x + (float) Math.cos(a) * rad * 0.56f, y + (float) Math.sin(a) * rad * 0.56f, rad * 0.25f, p);
        }
        p.setColor(0xFF5A606A);
        c.drawCircle(x, y, rad * 0.14f, p);
        p.setColor(0xFF111214);
        c.drawCircle(x, y, rad * 0.05f, p);
    }

    /** True when the point lies in the projector beam. */
    private boolean inCone(float px, float py) {
        float sx = stage[0] * w, sy = stage[1] * h, ax = stage[2] * w, ay = stage[3] * h, bx = stage[4] * w, by = stage[5] * h;
        float d1 = (px - bx) * (sy - by) - (sx - bx) * (py - by);
        float d2 = (px - sx) * (ay - sy) - (ax - sx) * (py - sy);
        float d3 = (px - ax) * (by - ay) - (bx - ax) * (py - ay);
        boolean neg = d1 < 0 || d2 < 0 || d3 < 0, pos = d1 > 0 || d2 > 0 || d3 > 0;
        return !(neg && pos);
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
            case PROJECTOR:
            case REELS: {
                // Somewhere in the beam, nearer the screen more often (the beam is wider there).
                float u = r.nextFloat(), v = r.nextFloat();
                if (u + v > 1) { u = 1 - u; v = 1 - v; }
                x[i] = (stage[0] + u * (stage[2] - stage[0]) + v * (stage[4] - stage[0])) * w;
                y[i] = (stage[1] + u * (stage[3] - stage[1]) + v * (stage[5] - stage[1])) * h;
                size[i] = s * (0.0012f + r.nextFloat() * 0.0026f);
                vx[i] = s * (r.nextFloat() - 0.5f) * 0.012f;
                vy[i] = s * (r.nextFloat() - 0.35f) * 0.01f;
                vr[i] = 3 + r.nextFloat() * 5;          // lifetime, seconds
                rot[i] = anywhere ? r.nextFloat() * vr[i] : 0;   // age
                break;
            }
            case SEARCHLIGHTS: {
                x[i] = stage[i + 1] * w;
                y[i] = stage[0] * h;
                // Fan out from the middle; lights on the left lean less far left, away from the clock.
                float centre = (x[i] / w - 0.7f) * 40f;
                vy[i] = centre;                              // resting angle, degrees
                size[i] = 16 + r.nextFloat() * 10;           // swing either side, degrees
                if (centre - size[i] < -26) size[i] = Math.max(6, centre + 26);
                vr[i] = 0.18f + r.nextFloat() * 0.16f;       // radians a second
                break;
            }
            case RAIN:
                size[i] = s * (0.018f + r.nextFloat() * 0.03f);   // streak length
                vy[i] = s * (1.1f + r.nextFloat() * 0.7f);
                vx[i] = -vy[i] * 0.12f;
                x[i] = r.nextFloat() * w * 1.1f;
                y[i] = anywhere ? r.nextFloat() * h : -size[i] - r.nextFloat() * h * 0.2f;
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
                case PROJECTOR:
                case REELS:
                    vx[i] += (r.nextFloat() - 0.5f) * size[i] * 3 * dt;
                    vy[i] += (r.nextFloat() - 0.5f) * size[i] * 3 * dt;
                    x[i] += vx[i] * dt;
                    y[i] += vy[i] * dt;
                    rot[i] += dt;
                    if (rot[i] > vr[i]) spawn(i, false);
                    break;
                case RAIN:
                    x[i] += vx[i] * dt;
                    y[i] += vy[i] * dt;
                    if (y[i] - size[i] > h) spawn(i, false);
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
        if (n == 0) return;
        if (stage != null) drawStage(c);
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
                case PROJECTOR:
                case REELS: {
                    // Specks show only while they are in the light, and glint as they turn.
                    if (!inCone(x[i], y[i])) break;
                    float life = (float) Math.sin(Math.PI * Math.min(1f, rot[i] / vr[i]));
                    float glint = 0.55f + 0.45f * (float) Math.sin(time * 3 + phase[i]);
                    paint.setColor(withAlpha(color[i], (int) (200 * life * glint)));
                    c.drawCircle(x[i], y[i], size[i], paint);
                    break;
                }
                case SEARCHLIGHTS: {
                    float angle = vy[i] + size[i] * (float) Math.sin(time * vr[i] + phase[i]);
                    float len = h * 0.5f;   // tops fade out below the buttons
                    beamPaint.setAlpha((int) (200 + 55 * Math.sin(time * 0.7f + phase[i])));
                    c.save();
                    c.translate(x[i], y[i]);
                    c.rotate(angle);
                    c.scale(len, len);
                    c.drawPath(cone, beamPaint);
                    c.restore();
                    Paint g = glows[0];
                    g.setAlpha(230);
                    c.save();
                    c.translate(x[i], y[i]);
                    c.scale(h * 0.02f, h * 0.02f);
                    c.drawCircle(0, 0, 1, g);
                    c.restore();
                    break;
                }
                case RAIN: {
                    // Faint everywhere, bright where the lamp catches the drops.
                    float dx = x[i] - stage[0] * w, dy = y[i] - stage[1] * h, rad = stage[2] * h;
                    float near = Math.max(0f, 1f - (float) Math.sqrt(dx * dx + dy * dy) / rad);
                    paint.setColor(withAlpha(color[i], (int) (38 + 150 * near * near)));
                    paint.setStrokeWidth(Math.max(1f, size[i] * 0.06f));
                    c.drawLine(x[i], y[i], x[i] - vx[i] / vy[i] * size[i], y[i] - size[i], paint);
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

    /** The parts drawn once per frame before the particles: beam flicker, screen flicker, reels. */
    private void drawStage(Canvas c) {
        if (PROJECTOR.equals(type) || REELS.equals(type)) {
            // An old projector's light breathes a little and dips now and then.
            float f = 0.8f + 0.12f * (float) Math.sin(time * 23) + 0.08f * (float) Math.sin(time * 37 + 1.3f);
            if (Math.sin(time * 1.7f) > 0.97) f *= 0.6f;
            conePaint.setAlpha((int) (255 * Math.max(0f, Math.min(1f, f))));
            c.drawPath(cone, conePaint);
            if (PROJECTOR.equals(type) && stage.length >= 10) {
                paint.setColor(withAlpha(0xFFFFFFFF, (int) (6 + 18 * (1 - f))));
                c.drawRect(stage[6] * w, stage[7] * h, stage[8] * w, stage[9] * h, paint);
            }
            if (REELS.equals(type)) {
                reel(c, stage[6] * w, stage[7] * h, stage[8] * h, time * 38, paint);
                reel(c, stage[9] * w, stage[10] * h, stage[11] * h, 20 + time * 52, paint);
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
            case PROJECTOR: case REELS: return new int[]{0xFFFFF3DC, 0xFFFFFFFF, 0xFFE6EEFF};
            case SEARCHLIGHTS: return new int[]{0xFFE4ECFF};
            case RAIN: return new int[]{0xFFB4C4D8, 0xFFC8D4E4};
            case TWINKLE: if (Seasons.SPACE.equals(key)) return new int[]{0xFFFFFFFF, 0xFFBFD8FF, 0xFFFFD6F0};
                return Seasons.CHRISTMAS.equals(key)
                    ? new int[]{0xFFFF4D4D, 0xFFFFC857, 0xFF5CDB95, 0xFFFFF1D0}
                    : new int[]{0xFFFFFFFF, 0xFFDDE8FF, 0xFFFFF4DA};
            default: return new int[]{Color.WHITE};
        }
    }
}
