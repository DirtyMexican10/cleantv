package com.cleantv.launcher;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

import java.util.Random;

import static com.cleantv.launcher.SeasonArt.between;
import static com.cleantv.launcher.SeasonArt.glow;
import static com.cleantv.launcher.SeasonArt.mix;
import static com.cleantv.launcher.SeasonArt.pick;
import static com.cleantv.launcher.SeasonArt.sky;
import static com.cleantv.launcher.SeasonArt.stars;
import static com.cleantv.launcher.SeasonArt.withAlpha;

/**
 * The cinema theme: the feel of going to the movies, with no film, character or logo in it.
 *
 * Scenes: movie palace, drive-in at dusk, premiere night, rainy noir street, projection booth.
 * The moving parts (projector beams, searchlights, rain, reels) are drawn by {@link Motion}; where they
 * sit comes from {@link #stage}, which the drawing and the motion both read from the same seed.
 * Same composition rules as the other scenes: the clock (top left) and buttons (top right, above 0.2h)
 * stay clear, the focal point sits between 0.2h and 0.65h, and below about 0.68h is behind the dock.
 */
final class CinemaArt {

    static final int VARIANTS = 5;

    private CinemaArt() {
    }

    static String motion(int variant) {
        switch (Math.floorMod(variant, VARIANTS)) {
            case 0: case 1: return Motion.PROJECTOR;
            case 2: return Motion.SEARCHLIGHTS;
            case 3: return Motion.RAIN;
            default: return Motion.REELS;
        }
    }

    /**
     * Where the moving parts are, as fractions of the width and height. Layout by motion:
     * PROJECTOR: beam source x,y, far corners ax,ay, bx,by, screen left, top, right, bottom.
     * SEARCHLIGHTS: base y, then the x of each light. RAIN: lamp x, y, light radius (in heights).
     * REELS: beam source and far corners as above, then each reel's x, y, radius (in heights).
     */
    static float[] stage(int variant, long seed) {
        Random r = new Random(seed ^ 0x2545F4914F6CDD1DL);
        switch (Math.floorMod(variant, VARIANTS)) {
            case 0: {
                // Movie palace: a scope screen on the right, the beam from the booth window up on the left.
                float l = between(r, 0.47f, 0.5f), wd = between(r, 0.38f, 0.41f), t = between(r, 0.25f, 0.27f);
                float rr = l + wd, b = t + wd * 0.74f;
                return new float[]{between(r, 0.35f, 0.38f), between(r, 0.08f, 0.1f), rr, t, l, b, l, t, rr, b};
            }
            case 1: {
                // Drive-in: the screen on the right, the beam from the projection hut low among the cars.
                float l = between(r, 0.5f, 0.54f), wd = between(r, 0.34f, 0.37f), t = between(r, 0.22f, 0.24f);
                float rr = l + wd, b = t + wd * 0.8f;
                return new float[]{between(r, 0.26f, 0.32f), 0.6f, l, t, rr, b, l, t, rr, b};
            }
            case 2: {
                // Premiere night: searchlights on the street in front of the theatre.
                int n = 3 + r.nextInt(2);
                float[] s = new float[n + 1];
                s[0] = 0.66f;
                for (int i = 0; i < n; i++) s[i + 1] = 0.52f + 0.4f * (i + between(r, 0.2f, 0.8f)) / n;
                return s;
            }
            case 3:
                // Rainy street: one lamp right of centre.
                return new float[]{between(r, 0.63f, 0.7f), 0.31f, 0.34f};
            default: {
                // Projection booth: lens on the right of the projector, beam out through the port window.
                float lx = 0.625f, ly = between(r, 0.49f, 0.51f);
                return new float[]{lx, ly, 0.93f, ly - 0.075f, 0.93f, ly + 0.075f,
                        0.405f, 0.29f, 0.1f, 0.565f, 0.3f, 0.09f};
            }
        }
    }

    static void render(Canvas c, int w, int h, int variant, long seed, Random r) {
        float[] g = stage(variant, seed);
        switch (Math.floorMod(variant, VARIANTS)) {
            case 0: palace(c, w, h, r, g); break;
            case 1: driveIn(c, w, h, r, g); break;
            case 2: premiere(c, w, h, r, g); break;
            case 3: noir(c, w, h, r, g); break;
            default: booth(c, w, h, r, g);
        }
    }

    // ---- scenes ----

    /** An old movie palace: red curtains, a glowing screen, the projector beam over the seats. */
    private static void palace(Canvas c, int w, int h, Random r, float[] g) {
        sky(c, w, h, 0xFF050204, 0xFF0E0509, 0xFF14060B);
        float l = g[6] * w, t = g[7] * h, rr = g[8] * w, b = g[9] * h;
        // Light off the screen on the walls and ceiling.
        glow(c, (l + rr) / 2, (t + b) / 2, h * 0.8f, 0xFF6F86B8, 45);
        screen(c, l, t, rr, b, r, 0xFF6A7E98, 0xFF414F64);
        // Curtains drawn back on both sides, a valance across the top.
        float cw = w * 0.07f;
        curtain(c, l - cw, h * 0.21f, l + cw * 0.18f, h * 0.7f, r, false);
        curtain(c, rr - cw * 0.18f, h * 0.21f, rr + cw, h * 0.7f, r, true);
        valance(c, l - cw, rr + cw, h * 0.205f, h * 0.05f, r);
        // Warm wall lights low on the side walls.
        for (float x : new float[]{w * 0.08f, w * 0.97f}) {
            glow(c, x, h * 0.52f, h * 0.09f, 0xFFFFB070, 90);
            glow(c, x, h * 0.52f, h * 0.012f, 0xFFFFE0B0, 220);
        }
        cone(c, g[0] * w, g[1] * h, g[2] * w, g[3] * h, g[4] * w, g[5] * h, 0xFFFFF2D8, 50);
        glow(c, g[0] * w, g[1] * h, h * 0.045f, 0xFFFFF2D8, 210);
        seats(c, w, h, r, 0.6f, 0xFF050206, 0xFF3A2C3C, true);
    }

    /** A drive-in at dusk: a big screen in a field, rows of cars, the beam from the projection hut. */
    private static void driveIn(Canvas c, int w, int h, Random r, float[] g) {
        float ground = h * 0.61f;
        sky(c, w, ground, 0xFF03051A, 0xFF181438, 0xFF4A2A4C);
        glow(c, w * between(r, 0.15f, 0.4f), ground, h * 0.55f, 0xFFE08A5A, 70);
        stars(c, w, h * 0.42f, r, 150, 0xFFFFFFFF, 40, 190, h * 0.0012f, h * 0.0035f);
        // Tree line along the horizon.
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFF07060F);
        for (float x = -w * 0.02f; x < w * 1.02f; x += w * between(r, 0.015f, 0.03f)) {
            float s = h * between(r, 0.02f, 0.05f);
            c.drawOval(x - s, ground - s * 1.4f, x + s, ground + s * 0.4f, p);
        }
        Paint field = new Paint();
        field.setShader(new LinearGradient(0, ground, 0, h, 0xFF0C0A14, 0xFF030206, Shader.TileMode.CLAMP));
        c.drawRect(0, ground, w, h, field);
        // The screen on its scaffold.
        float l = g[6] * w, t = g[7] * h, rr = g[8] * w, b = g[9] * h;
        p.setColor(0xFF06050C);
        float post = w * 0.008f;
        for (float x : new float[]{l + (rr - l) * 0.12f, rr - (rr - l) * 0.12f})
            c.drawRect(x - post, b, x + post, ground + h * 0.01f, p);
        c.drawRect(l - w * 0.008f, t - h * 0.012f, rr + w * 0.008f, b + h * 0.02f, p);
        glow(c, (l + rr) / 2, (t + b) / 2, (rr - l) * 0.85f, 0xFF8FA6D8, 55);
        screen(c, l, t, rr, b, r, 0xFF8494B0, 0xFF56637C);
        // Projection hut and its beam.
        float sx = g[0] * w, sy = g[1] * h;
        cone(c, sx, sy, g[2] * w, g[3] * h, g[4] * w, g[5] * h, 0xFFE8EEFF, 46);
        p.setColor(0xFF0A0812);
        c.drawRect(sx - w * 0.035f, sy - h * 0.012f, sx + w * 0.01f, ground + h * 0.03f, p);
        glow(c, sx, sy, h * 0.035f, 0xFFFFF4E0, 230);
        // Cars facing the screen, rows getting nearer and bigger.
        for (int row = 0; row < 3; row++) {
            float y = ground + h * (0.035f + row * 0.05f), cw = w * (0.05f + row * 0.018f);
            for (float x = -cw * between(r, 0f, 1f); x < w + cw; x += cw * between(r, 1.35f, 1.7f)) {
                if (row == 0 && Math.abs(x - sx) < cw) continue;   // leave room for the hut
                car(c, x, y, cw, 0xFF040309, r.nextInt(3) == 0, p);
            }
        }
    }

    /** Premiere night: a city skyline, a theatre with a lit marquee, searchlights sweeping the sky. */
    private static void premiere(Canvas c, int w, int h, Random r, float[] g) {
        float street = h * 0.64f;
        sky(c, w, street, 0xFF02030A, 0xFF0A0E24, 0xFF1E1A40);
        stars(c, w, h * 0.35f, r, 60, 0xFFFFFFFF, 30, 140, h * 0.001f, h * 0.0025f);
        glow(c, w * 0.7f, street, h * 0.6f, 0xFF7A6CFF, 50);
        // Skyline: lower under the clock on the left, taller to the right.
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint win = new Paint();
        float tx0 = w * between(r, 0.56f, 0.6f), tx1 = tx0 + w * 0.19f;
        for (float x = 0; x < w; ) {
            float bw = w * between(r, 0.035f, 0.075f);
            float tall = h * (0.06f + 0.22f * Math.min(1f, x / w * 1.4f) * between(r, 0.4f, 1f));
            float top = street - tall;
            p.setColor(pick(r, 0xFF05060D, 0xFF070812, 0xFF04050B));
            c.drawRect(x, top, x + bw + 1, street, p);
            for (float wy = top + h * 0.015f; wy < street - h * 0.02f; wy += h * 0.022f)
                for (float wx = x + bw * 0.15f; wx < x + bw * 0.85f; wx += bw * 0.2f)
                    if (r.nextInt(6) == 0) {
                        win.setColor(withAlpha(pick(r, 0xFFFFD58A, 0xFFFFE6B8, 0xFF9EC8FF), (int) between(r, 50, 140)));
                        c.drawRect(wx, wy, wx + bw * 0.08f, wy + h * 0.008f, win);
                    }
            x += bw;
        }
        // The theatre: a low facade, a lit marquee and a tall blade sign, all without lettering.
        p.setColor(0xFF0A0710);
        c.drawRect(tx0, street - h * 0.12f, tx1, street, p);
        float my0 = street - h * 0.085f, my1 = street - h * 0.05f;
        glow(c, (tx0 + tx1) / 2, my1, h * 0.25f, 0xFFFFC870, 80);
        Paint marquee = new Paint();
        marquee.setShader(new LinearGradient(0, my0, 0, my1, 0xFFFFE6A8, 0xFFD89A40, Shader.TileMode.CLAMP));
        c.drawRect(tx0 - w * 0.012f, my0, tx1 + w * 0.012f, my1, marquee);
        bulbs(c, tx0 - w * 0.012f, tx1 + w * 0.012f, my0, h, true);
        bulbs(c, tx0 - w * 0.012f, tx1 + w * 0.012f, my1, h, true);
        float bx = (tx0 + tx1) / 2, bw = w * 0.013f, b0 = street - h * 0.3f;
        p.setColor(0xFF5A0F1E);
        c.drawRect(bx - bw, b0, bx + bw, my0, p);
        glow(c, bx, (b0 + my0) / 2, h * 0.12f, 0xFFFF6A5A, 50);
        bulbs(c, b0, my0, bx - bw, h, false);
        bulbs(c, b0, my0, bx + bw, h, false);
        // The street, with the marquee's light on it.
        Paint road = new Paint();
        road.setShader(new LinearGradient(0, street, 0, h, 0xFF0C0A14, 0xFF030306, Shader.TileMode.CLAMP));
        c.drawRect(0, street, w, h, road);
        glow(c, (tx0 + tx1) / 2, street + h * 0.02f, h * 0.18f, 0xFFFFC870, 60);
        // Where the searchlights stand.
        for (int i = 1; i < g.length; i++) glow(c, g[i] * w, g[0] * h, h * 0.05f, 0xFFDDE6FF, 120);
    }

    /** A rainy street at night: one lamp, wet reflections, a figure in a coat and hat. */
    private static void noir(Canvas c, int w, int h, Random r, float[] g) {
        float ground = h * 0.665f, lx = g[0] * w, ly = g[1] * h;
        sky(c, w, ground, 0xFF030406, 0xFF080C12, 0xFF101822);
        glow(c, w * 0.85f, h * 0.35f, h * 0.5f, 0xFF2A6C78, 40);
        // Buildings along the far side of the street.
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint win = new Paint();
        for (float x = -w * 0.02f; x < w; ) {
            float bw = w * between(r, 0.07f, 0.14f), top = h * between(r, 0.18f, 0.4f);
            if (x < w * 0.35f) top = Math.max(top, h * 0.34f);   // keep the clock and title on dark sky
            p.setColor(pick(r, 0xFF06080C, 0xFF080A0F, 0xFF05070A));
            c.drawRect(x, top, x + bw + 1, ground, p);
            for (float wy = top + h * 0.03f; wy < ground - h * 0.05f; wy += h * 0.05f)
                for (float wx = x + bw * 0.12f; wx < x + bw * 0.85f; wx += bw * 0.25f)
                    if (r.nextInt(9) == 0) {
                        win.setColor(withAlpha(pick(r, 0xFFFFC878, 0xFFFFDDA0, 0xFF7FD8E0), (int) between(r, 35, 95)));
                        c.drawRect(wx, wy, wx + bw * 0.06f, wy + h * 0.014f, win);
                    }
            x += bw;
        }
        // A blank neon sign on the right.
        float nx = w * between(r, 0.8f, 0.86f), ny = h * between(r, 0.3f, 0.36f);
        glow(c, nx, ny + h * 0.06f, h * 0.14f, 0xFFFF3D8A, 70);
        p.setColor(0xFFFF7AB0);
        c.drawRect(nx - w * 0.004f, ny, nx + w * 0.004f, ny + h * 0.12f, p);
        // Wet street with long reflections.
        Paint road = new Paint();
        road.setShader(new LinearGradient(0, ground, 0, h, 0xFF0B0F15, 0xFF020304, Shader.TileMode.CLAMP));
        c.drawRect(0, ground, w, h, road);
        c.save();
        c.scale(0.5f, 3.2f, lx, ground);
        glow(c, lx, ground + h * 0.012f, h * 0.06f, 0xFFFFD9A0, 120);
        glow(c, nx, ground + h * 0.01f, h * 0.05f, 0xFFFF3D8A, 70);
        c.restore();
        // The lamp: pole, arm, head, the light falling to the pavement.
        p.setColor(0xFF020304);
        c.drawRect(lx - w * 0.0035f, ly, lx + w * 0.0035f, ground, p);
        c.drawRect(lx - w * 0.012f, ly - h * 0.012f, lx + w * 0.012f, ly + h * 0.006f, p);
        cone(c, lx, ly, lx - w * 0.11f, ground, lx + w * 0.11f, ground, 0xFFFFD9A0, 60);
        glow(c, lx, ground, h * 0.14f, 0xFFFFD9A0, 60);
        glow(c, lx, ly + h * 0.01f, h * 0.3f, 0xFFFFD9A0, 45);
        glow(c, lx, ly + h * 0.01f, h * 0.03f, 0xFFFFF0D0, 240);
        // A figure in a long coat and hat, just inside the light.
        figure(c, lx - w * between(r, 0.035f, 0.06f), ground, h * 0.17f, p);
    }

    /** A projection booth: the projector with its two reels, the beam out through the port window. */
    private static void booth(Canvas c, int w, int h, Random r, float[] g) {
        sky(c, w, h, 0xFF040404, 0xFF0B0A09, 0xFF0F0D0B);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Board wall, very faint.
        p.setColor(0x10FFFFFF);
        for (float x = w * between(r, 0f, 0.06f); x < w; x += w * 0.06f) c.drawRect(x, 0, x + 1, h, p);
        // Port window with the light of the auditorium beyond.
        float px = g[2] * w, py0 = g[3] * h - h * 0.02f, py1 = g[5] * h + h * 0.02f;
        glow(c, px + w * 0.02f, (py0 + py1) / 2, h * 0.25f, 0xFF8FA6D8, 60);
        p.setColor(0xFF2A3448);
        c.drawRect(px - w * 0.004f, py0, px + w * 0.04f, py1, p);
        float lx = g[0] * w, ly = g[1] * h;
        cone(c, lx, ly, g[2] * w, g[3] * h, g[4] * w, g[5] * h, 0xFFFFF2D8, 80);
        // Warm light leaking from the lamphouse.
        glow(c, w * 0.33f, h * 0.5f, h * 0.22f, 0xFFFF9A50, 45);
        // Pedestal, lamphouse, body, lens.
        p.setColor(0xFF0D0E10);
        c.drawRect(w * 0.43f, h * 0.58f, w * 0.52f, h * 0.75f, p);
        Paint metal = new Paint(Paint.ANTI_ALIAS_FLAG);
        metal.setShader(new LinearGradient(0, h * 0.41f, 0, h * 0.59f, 0xFF30343B, 0xFF121417, Shader.TileMode.CLAMP));
        c.drawRoundRect(w * 0.3f, h * 0.43f, w * 0.37f, h * 0.57f, h * 0.01f, h * 0.01f, metal);
        c.drawRoundRect(w * 0.36f, h * 0.41f, w * 0.59f, h * 0.59f, h * 0.012f, h * 0.012f, metal);
        p.setColor(0x30FFFFFF);
        c.drawRect(w * 0.365f, h * 0.41f, w * 0.585f, h * 0.413f, p);
        for (float y = h * 0.45f; y < h * 0.55f; y += h * 0.016f) {
            p.setColor(0xFF08090B);
            c.drawRect(w * 0.31f, y, w * 0.36f, y + h * 0.005f, p);
        }
        metal.setShader(new LinearGradient(0, ly - h * 0.03f, 0, ly + h * 0.03f, 0xFF3A3F47, 0xFF16181C, Shader.TileMode.CLAMP));
        c.drawRect(w * 0.585f, ly - h * 0.028f, lx, ly + h * 0.028f, metal);
        glow(c, lx, ly, h * 0.04f, 0xFFFFF4E0, 230);
        glow(c, w * 0.39f, h * 0.555f, h * 0.008f, 0xFFFF3030, 230);   // pilot light
        // Reel arms and the film running down into the projector.
        Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        line.setStrokeWidth(h * 0.008f);
        line.setColor(0xFF1C1E22);
        float r1x = g[6] * w, r1y = g[7] * h, r1 = g[8] * h, r2x = g[9] * w, r2y = g[10] * h, r2 = g[11] * h;
        c.drawLine(r1x, r1y, w * 0.42f, h * 0.42f, line);
        c.drawLine(r2x, r2y, w * 0.54f, h * 0.42f, line);
        line.setStrokeWidth(h * 0.003f);
        line.setColor(0xFF2A2420);
        c.drawLine(r1x - r1 * 0.85f, r1y, w * 0.385f, h * 0.43f, line);
        c.drawLine(r2x + r2 * 0.8f, r2y, w * 0.575f, h * 0.43f, line);
        Motion.reel(c, r1x, r1y, r1, 0, p);
        Motion.reel(c, r2x, r2y, r2, 20, p);
        // Film cans on a shelf to the right.
        for (int i = 0; i < 4; i++) {
            float cx = w * (0.72f + i * 0.04f), cy = h * (0.63f - (i % 2) * 0.012f), cr = w * 0.018f;
            p.setColor(0xFF1A1C20);
            c.drawOval(cx - cr, cy - cr * 0.35f, cx + cr, cy + cr * 0.35f, p);
            p.setColor(0x30FFFFFF);
            c.drawOval(cx - cr * 0.7f, cy - cr * 0.22f, cx + cr * 0.7f, cy + cr * 0.22f, p);
        }
    }

    // ---- parts ----

    /** A lit screen with a soft, unfocused picture in it. */
    private static void screen(Canvas c, float l, float t, float rr, float b, Random r, int top, int bottom) {
        Paint p = new Paint();
        p.setShader(new LinearGradient(0, t, 0, b, top, bottom, Shader.TileMode.CLAMP));
        c.drawRect(l, t, rr, b, p);
        // A soft, unfocused picture: small glows that stay inside the screen.
        for (int i = 0; i < 4; i++) {
            float x = l + (rr - l) * between(r, 0.3f, 0.7f), y = t + (b - t) * between(r, 0.4f, 0.6f);
            glow(c, x, y, (b - t) * between(r, 0.22f, 0.36f),
                    pick(r, 0xFFFFE6C0, 0xFFB8D0FF, 0xFFFFC8A8, 0xFFD8F0FF), (int) between(r, 50, 90));
        }
        // Darker edges, as a projected picture has.
        Paint edge = new Paint();
        edge.setColor(0x30000000);
        float e = (b - t) * 0.05f;
        c.drawRect(l, t, rr, t + e, edge);
        c.drawRect(l, b - e, rr, b, edge);
    }

    /** A projector or lamp beam: brightest at the source, fading towards the far side. */
    static void cone(Canvas c, float sx, float sy, float ax, float ay, float bx, float by, int color, int alpha) {
        Path path = new Path();
        path.moveTo(sx, sy);
        path.lineTo(ax, ay);
        path.lineTo(bx, by);
        path.close();
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(sx, sy, (ax + bx) / 2, (ay + by) / 2,
                new int[]{withAlpha(color, alpha), withAlpha(color, alpha / 3), withAlpha(color, alpha / 7)},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        c.drawPath(path, p);
    }

    /** A curtain gathered in vertical folds; inner says which side faces the screen (lit). */
    private static void curtain(Canvas c, float l, float t, float rr, float b, Random r, boolean rightSide) {
        int folds = 6;
        float fw = (rr - l) / folds;
        Paint p = new Paint();
        for (int i = 0; i < folds; i++) {
            float x = l + i * fw;
            // Lighter towards the screen side.
            float lit = rightSide ? 1f - i / (float) folds : i / (float) folds;
            int mid = mix(0xFF3A0912, 0xFF7A1826, 0.3f + 0.7f * lit);
            p.setShader(new LinearGradient(x, 0, x + fw, 0, new int[]{0xFF120205, mid, 0xFF120205},
                    new float[]{0f, between(r, 0.4f, 0.6f), 1f}, Shader.TileMode.CLAMP));
            c.drawRect(x, t, x + fw + 1, b, p);
        }
    }

    /** The scalloped valance over the screen. */
    private static void valance(Canvas c, float l, float rr, float t, float depth, Random r) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, t, 0, t + depth, 0xFF2A060C, 0xFF5A1220, Shader.TileMode.CLAMP));
        c.drawRect(l, t, rr, t + depth * 0.6f, p);
        int n = 9;
        float sw = (rr - l) / n;
        for (int i = 0; i < n; i++)
            c.drawOval(l + i * sw, t + depth * 0.2f, l + (i + 1) * sw, t + depth, p);
        Paint gold = new Paint(Paint.ANTI_ALIAS_FLAG);
        gold.setColor(0x80C89A50);
        c.drawRect(l, t + depth * 0.55f, rr, t + depth * 0.58f, gold);
    }

    /** Rows of seat backs (and a few heads), lit along their tops by the screen. */
    private static void seats(Canvas c, int w, int h, Random r, float top, int color, int rim, boolean heads) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int row = 0; row < 3; row++) {
            float y = h * (top + row * 0.055f), sw = w * (0.045f + row * 0.012f), sh = h * 0.12f;
            for (float x = -sw * between(r, 0f, 1f); x < w + sw; x += sw * 1.08f) {
                if (heads && r.nextInt(4) == 0) {
                    p.setColor(rim);
                    c.drawCircle(x + sw * 0.5f, y - sw * 0.24f, sw * 0.3f, p);
                    p.setColor(color);
                    c.drawCircle(x + sw * 0.5f, y - sw * 0.22f, sw * 0.29f, p);
                }
                p.setColor(rim);
                c.drawRoundRect(x, y - h * 0.003f, x + sw, y + sh, sw * 0.3f, sw * 0.3f, p);
                p.setColor(color);
                c.drawRoundRect(x, y, x + sw, y + sh, sw * 0.3f, sw * 0.3f, p);
            }
        }
    }

    /** A car seen from behind, as parked at a drive-in. */
    private static void car(Canvas c, float x, float base, float width, int color, boolean lights, Paint p) {
        p.setColor(color);
        float bh = width * 0.3f;
        c.drawRoundRect(x, base - bh, x + width, base, width * 0.08f, width * 0.08f, p);
        c.drawRoundRect(x + width * 0.18f, base - bh * 1.75f, x + width * 0.82f, base - bh * 0.7f,
                width * 0.1f, width * 0.1f, p);
        if (lights) {
            glow(c, x + width * 0.1f, base - bh * 0.55f, width * 0.07f, 0xFFFF3030, 120);
            glow(c, x + width * 0.9f, base - bh * 0.55f, width * 0.07f, 0xFFFF3030, 120);
        }
    }

    /** A row of marquee bulbs along a line: horizontal from a to b at y, or vertical from a to b at x. */
    private static void bulbs(Canvas c, float a, float b, float at, int h, boolean horizontal) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFFFFF4D0);
        float step = h * 0.014f;
        for (float s = a + step / 2; s < b; s += step) {
            float x = horizontal ? s : at, y = horizontal ? at : s;
            c.drawCircle(x, y, h * 0.0028f, p);
        }
    }

    /** A figure in a long coat and a brimmed hat. */
    private static void figure(Canvas c, float x, float ground, float height, Paint p) {
        p.setColor(0xFF010203);
        float s = height;
        Path body = new Path();
        body.moveTo(x - s * 0.1f, ground - s * 0.78f);
        body.quadTo(x, ground - s * 0.83f, x + s * 0.1f, ground - s * 0.78f);
        body.lineTo(x + s * 0.14f, ground - s * 0.12f);
        body.lineTo(x - s * 0.14f, ground - s * 0.12f);
        body.close();
        c.drawPath(body, p);
        c.drawRect(x - s * 0.07f, ground - s * 0.14f, x - s * 0.025f, ground, p);
        c.drawRect(x + s * 0.025f, ground - s * 0.14f, x + s * 0.07f, ground, p);
        c.drawCircle(x, ground - s * 0.86f, s * 0.065f, p);
        c.drawOval(x - s * 0.13f, ground - s * 0.92f, x + s * 0.13f, ground - s * 0.88f, p);
        c.drawRoundRect(x - s * 0.07f, ground - s * 0.99f, x + s * 0.07f, ground - s * 0.9f, s * 0.02f, s * 0.02f, p);
    }
}
