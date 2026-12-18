package com.cleantv.launcher;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import java.util.Random;

/**
 * Built-in backgrounds (seasons, holidays, space, fantasy; cinema in {@link CinemaArt}), drawn in code: no image files, no network.
 *
 * Every picture is dark on purpose, so the white clock and the tiles stay readable, and each seed
 * gives a different arrangement, so rotation has something to rotate through. Drawn at half the
 * screen size (smooth gradients scale up cleanly) to keep memory low.
 */
final class SeasonArt {

    private SeasonArt() {
    }

    /** Scenes per theme: 3 for seasons and holidays, 4 for space and fantasy, 5 for cinema. */
    static int variants(String key) {
        if (Seasons.CINEMA.equals(key)) return CinemaArt.VARIANTS;
        return Seasons.SPACE.equals(key) || Seasons.FANTASY.equals(key) ? 4 : 3;
    }

    /** Where a scene's moving parts sit (see {@link CinemaArt#stage}), or null when it needs none. */
    static float[] stage(String key, int variant, long seed) {
        return Seasons.CINEMA.equals(key) ? CinemaArt.stage(variant, seed) : null;
    }

    /** True for every theme render() can draw. */
    static boolean knows(String key) {
        switch (key) {
            case Seasons.SUMMER: case Seasons.AUTUMN: case Seasons.WINTER: case Seasons.SPRING:
            case Seasons.CHRISTMAS: case Seasons.HALLOWEEN: case Seasons.EASTER:
            case Seasons.SPACE: case Seasons.FANTASY: case Seasons.CINEMA:
                return true;
            default:
                return false;
        }
    }

    static Bitmap render(String key, int variant, int screenW, int screenH, long seed) {
        int w = Math.max(640, screenW / 2), h = Math.max(360, screenH / 2);
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Random r = new Random(seed);
        int v = Math.floorMod(variant, variants(key));
        switch (key) {
            case Seasons.SUMMER: if (v == 0) summer(c, w, h, r); else if (v == 1) nightBeach(c, w, h, r); else outback(c, w, h, r); break;
            case Seasons.AUTUMN: if (v == 0) autumn(c, w, h, r); else if (v == 1) mistyForest(c, w, h, r); else harvestMoon(c, w, h, r); break;
            case Seasons.WINTER: if (v == 0) winter(c, w, h, r); else if (v == 1) aurora(c, w, h, r); else cabin(c, w, h, r); break;
            case Seasons.SPRING: if (v == 0) spring(c, w, h, r); else if (v == 1) tulips(c, w, h, r); else pond(c, w, h, r); break;
            case Seasons.HALLOWEEN: if (v == 0) halloween(c, w, h, r); else if (v == 1) hauntedHouse(c, w, h, r); else spookyForest(c, w, h, r); break;
            case Seasons.EASTER: if (v == 0) easter(c, w, h, r); else if (v == 1) bunnyHill(c, w, h, r); else basket(c, w, h, r); break;
            case Seasons.SPACE: if (v == 0) twinSuns(c, w, h, r); else if (v == 1) nebula(c, w, h, r); else if (v == 2) fleet(c, w, h, r); else crossedBeams(c, w, h, r); break;
            case Seasons.CINEMA: CinemaArt.render(c, w, h, v, seed, r); break;
            case Seasons.FANTASY: if (v == 0) castle(c, w, h, r); else if (v == 1) hunter(c, w, h, r); else if (v == 2) swamp(c, w, h, r); else emberForest(c, w, h, r); break;
            default: if (v == 0) christmas(c, w, h, r); else if (v == 1) christmasTree(c, w, h, r); else village(c, w, h, r);
        }
        // Keep the top-left, where the greeting and clock sit, the darkest part of the picture.
        Paint shade = new Paint();
        shade.setShader(new RadialGradient(0, 0, w * 0.55f,
                Color.argb(150, 0, 0, 0), Color.TRANSPARENT, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, shade);
        return b;
    }

    /** The moving layer for a scene ({@link Motion} type), or Motion.NONE for a still one. */
    static String motion(String key, int variant) {
        int v = Math.floorMod(variant, variants(key));
        switch (key) {
            case Seasons.SUMMER: return v == 0 ? Motion.NONE : v == 1 ? Motion.TWINKLE : Motion.FIREFLIES;
            case Seasons.AUTUMN: return v == 2 ? Motion.NONE : Motion.LEAVES;
            case Seasons.WINTER: return v == 1 ? Motion.TWINKLE : Motion.SNOW;
            case Seasons.SPRING: return v == 1 ? Motion.FIREFLIES : Motion.PETALS;
            case Seasons.HALLOWEEN: return v == 2 ? Motion.FIREFLIES : Motion.BATS;
            case Seasons.EASTER: return v == 1 ? Motion.NONE : Motion.PETALS;
            case Seasons.SPACE: return v == 0 ? Motion.NONE : Motion.TWINKLE;
            case Seasons.CINEMA: return CinemaArt.motion(v);
            case Seasons.FANTASY: return v == 0 ? Motion.TWINKLE : v == 1 ? Motion.NONE : v == 2 ? Motion.FIREFLIES : Motion.EMBERS;
            default: return v == 0 ? Motion.TWINKLE : Motion.SNOW;
        }
    }

    // ---- scenes ----

    /** Dusk over the sea: warm sun low on the horizon, its reflection on the water. */
    private static void summer(Canvas c, int w, int h, Random r) {
        float horizon = h * between(r, 0.5f, 0.57f), sunX = w * between(r, 0.55f, 0.82f);
        int warm = pick(r, 0xFFFF9E5E, 0xFFFF8A65, 0xFFFFB067);
        sky(c, w, horizon, 0xFF070B1F, 0xFF22163A, mix(0xFF22163A, warm, 0.55f));
        glow(c, sunX, horizon, h * 0.6f, warm, 120);
        glow(c, sunX, horizon, h * 0.12f, 0xFFFFE2B8, 200);
        Paint sea = new Paint();
        sea.setShader(new LinearGradient(0, horizon, 0, h, 0xFF141A36, 0xFF03050C, Shader.TileMode.CLAMP));
        c.drawRect(0, horizon, w, h, sea);
        // Reflection: short bright strokes under the sun, thinning out towards the shore.
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 46; i++) {
            float t = r.nextFloat(), y = horizon + 3 + t * (h - horizon) * 0.85f;
            float half = w * (0.012f + 0.06f * (1 - t)) * between(r, 0.4f, 1f);
            float x = sunX + (r.nextFloat() - 0.5f) * w * 0.08f * (1 + t);
            p.setStrokeWidth(Math.max(1f, h * 0.004f * (1 - t * 0.6f)));
            p.setColor(withAlpha(mix(warm, 0xFFFFE2B8, r.nextFloat()), (int) (150 * (1 - t) + 20)));
            c.drawLine(x - half, y, x + half, y, p);
        }
        // Faint first stars in the high sky.
        stars(c, w, horizon * 0.55f, r, 40, 0xFFFFFFFF, 25, 110, h * 0.0015f, h * 0.003f);
    }

    /** Falling leaves in rust and amber over a deep brown evening. */
    private static void autumn(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF0D0807, 0xFF22120C, 0xFF3A1A0D);
        glow(c, w * between(r, 0.6f, 0.9f), h * between(r, 0.15f, 0.35f), h * 0.6f, 0xFFE38B3B, 60);
        int[] colors = {0xFFC1502E, 0xFFD9822B, 0xFFE3A33B, 0xFF9B3420, 0xFFB86B2A};
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int n = 45 + r.nextInt(25);
        for (int i = 0; i < n; i++) {
            float x = r.nextFloat() * w, y = r.nextFloat() * h;
            // Bigger, brighter leaves towards the bottom right; small faint ones under the clock.
            float weight = 0.35f + 0.65f * (x / w + y / h) / 2;
            float size = h * between(r, 0.014f, 0.045f) * weight;
            p.setColor(withAlpha(colors[r.nextInt(colors.length)], (int) (between(r, 70, 190) * weight)));
            leaf(c, x, y, size, r.nextFloat() * 360, p);
        }
    }

    /** Snow falling over dark mountains under a cold moon. */
    private static void winter(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF03081A, 0xFF0B1A35, 0xFF19304F);
        float moonX = w * between(r, 0.5f, 0.8f), moonY = h * between(r, 0.26f, 0.36f);
        glow(c, moonX, moonY, h * 0.35f, 0xFF9CC3FF, 70);
        glow(c, moonX, moonY, h * 0.045f, 0xFFEFF5FF, 230);
        mountains(c, w, h, r, h * 0.55f, h * 0.2f, 0xFF0F1E36);
        mountains(c, w, h, r, h * 0.64f, h * 0.15f, 0xFF081224);
        stars(c, w, h, r, 180 + r.nextInt(80), 0xFFFFFFFF, 50, 200, h * 0.0018f, h * 0.0055f);
    }

    /** Blossom branches and drifting petals over a deep green dusk. */
    private static void spring(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF04100C, 0xFF0B241C, 0xFF143A2B);
        glow(c, w * between(r, 0.65f, 0.9f), h * between(r, 0.2f, 0.4f), h * 0.6f, 0xFFF7C6D9, 45);
        Paint wood = new Paint(Paint.ANTI_ALIAS_FLAG);
        wood.setStyle(Paint.Style.STROKE);
        wood.setStrokeCap(Paint.Cap.ROUND);
        wood.setColor(0xFF2A1E18);
        Paint petal = new Paint(Paint.ANTI_ALIAS_FLAG);
        int branches = 1 + r.nextInt(2);
        for (int i = 0; i < branches; i++) {
            // From the right edge towards the middle, bending down.
            float x0 = w * 1.02f, y0 = h * between(r, 0.3f, 0.5f);
            float x1 = w * between(r, 0.42f, 0.6f), y1 = y0 + h * between(r, 0.02f, 0.14f);
            float cx = (x0 + x1) / 2, cy = Math.min(y0, y1) - h * between(r, 0.04f, 0.1f);
            Path path = new Path();
            path.moveTo(x0, y0);
            path.quadTo(cx, cy, x1, y1);
            wood.setStrokeWidth(h * 0.012f);
            c.drawPath(path, wood);
            int flowers = 9 + r.nextInt(7);
            for (int k = 0; k < flowers; k++) {
                float t = r.nextFloat();
                float px = quad(x0, cx, x1, t) + (r.nextFloat() - 0.5f) * h * 0.05f;
                float py = quad(y0, cy, y1, t) + (r.nextFloat() - 0.5f) * h * 0.05f;
                blossom(c, px, py, h * between(r, 0.016f, 0.03f), r, petal);
            }
        }
        // Loose petals drifting down.
        int loose = 25 + r.nextInt(20);
        for (int i = 0; i < loose; i++) {
            petal.setColor(withAlpha(pick(r, 0xFFF4A6C1, 0xFFF7C6D9, 0xFFFFFFFF), (int) between(r, 50, 140)));
            float x = w * between(r, 0.2f, 1f), y = r.nextFloat() * h, s = h * between(r, 0.004f, 0.009f);
            c.save();
            c.rotate(r.nextFloat() * 180, x, y);
            c.drawOval(x - s * 1.6f, y - s, x + s * 1.6f, y + s, petal);
            c.restore();
        }
    }

    /** Soft out-of-focus Christmas lights and a little snow. */
    private static void christmas(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF030D08, 0xFF082016, 0xFF10301E);
        int[] lights = {0xFFFF4D4D, 0xFFFFC857, 0xFF5CDB95, 0xFFFFF1D0, 0xFFFF7A59};
        int n = 38 + r.nextInt(20);
        for (int i = 0; i < n; i++) {
            float x = r.nextFloat() * w, y = r.nextFloat() * h;
            if (y < h * 0.2f && x > w * 0.45f) y += h * 0.2f;  // keep the top-right buttons clear
            // Brighter and bigger away from the clock in the top left.
            float weight = 0.35f + 0.65f * Math.min(1f, (x / w + y / h) / 1.2f);
            glow(c, x, y, h * between(r, 0.03f, 0.1f) * (0.6f + weight * 0.6f), lights[r.nextInt(lights.length)],
                    (int) (between(r, 120, 220) * weight));
        }
        // A string of small sharp lights sagging across the top.
        Paint bulb = new Paint(Paint.ANTI_ALIAS_FLAG);
        float y0 = h * between(r, 0.24f, 0.3f), sag = h * between(r, 0.08f, 0.14f);
        int bulbs = 18;
        for (int i = 0; i <= bulbs; i++) {
            float t = i / (float) bulbs, x = w * (0.4f + 0.62f * t);
            float y = y0 + sag * 4 * t * (1 - t);
            int col = lights[i % lights.length];
            glow(c, x, y, h * 0.035f, col, 160);
            bulb.setColor(withAlpha(col, 230));
            c.drawCircle(x, y, h * 0.006f, bulb);
        }
        stars(c, w, h, r, 90, 0xFFFFFFFF, 40, 150, h * 0.0015f, h * 0.004f);
    }

    /** A big orange moon, bats, a bare tree and glowing pumpkins on a hill. */
    private static void halloween(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF07040F, 0xFF1A0B26, 0xFF2B1030);
        float moonX = w * between(r, 0.55f, 0.78f), moonY = h * between(r, 0.3f, 0.38f), moonR = h * 0.11f;
        glow(c, moonX, moonY, h * 0.5f, 0xFFFF8C2B, 90);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(moonX - moonR * 0.3f, moonY - moonR * 0.3f, moonR * 1.4f,
                0xFFFFE0A3, 0xFFF29A3C, Shader.TileMode.CLAMP));
        c.drawCircle(moonX, moonY, moonR, p);
        p.setShader(null);
        // Wisps of cloud across the moon.
        for (int i = 0; i < 3; i++) {
            p.setColor(withAlpha(0xFF1A0B26, 110));
            float cy = moonY + moonR * between(r, -0.6f, 0.6f), half = moonR * between(r, 1.2f, 2.2f);
            c.drawOval(moonX - half, cy - moonR * 0.08f, moonX + half * 1.3f, cy + moonR * 0.08f, p);
        }
        // Rolling hill.
        float hill = h * 0.6f;
        float[] left = {0, hill + h * 0.04f, w * 0.35f, hill - h * 0.06f, w * 0.7f, hill};
        float[] right = {w * 0.7f, hill, w * 0.88f, hill + h * 0.03f, w, hill - h * 0.01f};
        Path ground = new Path();
        ground.moveTo(0, h);
        ground.lineTo(left[0], left[1]);
        ground.quadTo(left[2], left[3], left[4], left[5]);
        ground.quadTo(right[2], right[3], right[4], right[5]);
        ground.lineTo(w, h);
        ground.close();
        p.setColor(0xFF0A0510);
        c.drawPath(ground, p);
        // A bare tree on the hill, left of the moon.
        float treeX = w * between(r, 0.32f, 0.44f);
        bareTree(c, treeX, curveY(left, treeX) + h * 0.01f, h * 0.3f, r, 0xFF0A0510);
        // Pumpkins glowing on the hill crest.
        int pumpkins = 2 + r.nextInt(2);
        for (int i = 0; i < pumpkins; i++) {
            float x = w * (0.55f + i * between(r, 0.08f, 0.11f));
            float y = (x <= w * 0.7f ? curveY(left, x) : curveY(right, x)) + h * 0.006f;
            pumpkin(c, x, y, h * between(r, 0.035f, 0.05f), p);
        }
        // Bats.
        int bats = 5 + r.nextInt(5);
        for (int i = 0; i < bats; i++) {
            float x = moonX + (r.nextFloat() - 0.5f) * w * 0.5f, y = moonY + (r.nextFloat() - 0.6f) * h * 0.35f;
            if (y < h * 0.2f && x > w * 0.45f) y += h * 0.15f;  // keep the top-right buttons clear
            bat(c, x, y, h * between(r, 0.015f, 0.032f), r.nextFloat() * 30 - 15, p);
        }
        stars(c, w, h * 0.5f, r, 50, 0xFFFFFFFF, 30, 120, h * 0.0015f, h * 0.003f);
    }

    /** Pastel eggs in a nest of grass at dawn, with small spring flowers. */
    private static void easter(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF0A0F1F, 0xFF1D2142, 0xFF3A2E52);
        glow(c, w * between(r, 0.6f, 0.8f), h * 0.58f, h * 0.6f, 0xFFFFC9A8, 90);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Grass mound.
        float top = h * 0.58f;
        float[] edge = {0, top + h * 0.06f, w * 0.6f, top - h * 0.07f, w, top + h * 0.02f};
        Path mound = new Path();
        mound.moveTo(0, h);
        mound.lineTo(edge[0], edge[1]);
        mound.quadTo(edge[2], edge[3], edge[4], edge[5]);
        mound.lineTo(w, h);
        mound.close();
        p.setShader(new LinearGradient(0, top - h * 0.05f, 0, h, 0xFF1F3B2A, 0xFF08140D, Shader.TileMode.CLAMP));
        c.drawPath(mound, p);
        p.setShader(null);
        // Eggs on the mound, nestled in front of blades of grass.
        int[] pastel = {0xFFF7B5C8, 0xFFB5D8F7, 0xFFF9E7A0, 0xFFC9B5F7, 0xFFB5F0C9, 0xFFFFD1A8};
        int eggs = 4 + r.nextInt(2);
        float startX = w * between(r, 0.5f, 0.58f);
        for (int i = 0; i < eggs; i++) {
            float x = startX + i * w * between(r, 0.07f, 0.09f);
            float y = curveY(edge, x) + h * between(r, 0.012f, 0.025f);
            egg(c, x, y, h * between(r, 0.048f, 0.066f), pastel[(i + r.nextInt(2)) % pastel.length], r, p);
        }
        Paint blade = new Paint(Paint.ANTI_ALIAS_FLAG);
        blade.setStyle(Paint.Style.STROKE);
        blade.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 160; i++) {
            float x = r.nextFloat() * w, y = curveY(edge, x) + h * between(r, 0.005f, 0.03f);
            blade.setStrokeWidth(h * between(r, 0.002f, 0.004f));
            blade.setColor(withAlpha(pick(r, 0xFF3F7A4E, 0xFF5A9A60, 0xFF2E5E3B), (int) between(r, 120, 220)));
            float len = h * between(r, 0.02f, 0.05f), lean = (r.nextFloat() - 0.5f) * len * 0.6f;
            c.drawLine(x, y, x + lean, y - len, blade);
        }
        // Small flowers dotted on the grass.
        for (int i = 0; i < 18; i++) {
            float x = r.nextFloat() * w, y = curveY(edge, x) + h * between(r, 0.015f, 0.08f);
            blossom(c, x, y, h * between(r, 0.008f, 0.014f), r, p);
        }
        stars(c, w, h * 0.45f, r, 40, 0xFFFFFFFF, 20, 90, h * 0.0015f, h * 0.003f);
    }

    /** y of a quadratic curve {x0, y0, cx, cy, x1, y1} at x (x must rise along the curve). */
    private static float curveY(float[] q, float x) {
        float lo = 0, hi = 1;
        for (int i = 0; i < 24; i++) {
            float t = (lo + hi) / 2;
            if (quad(q[0], q[2], q[4], t) < x) lo = t;
            else hi = t;
        }
        return quad(q[1], q[3], q[5], (lo + hi) / 2);
    }

    // ---- more scenes ----

    /** Summer night at the beach: moon over the sea, palms on the shore. */
    private static void nightBeach(Canvas c, int w, int h, Random r) {
        float horizon = h * between(r, 0.52f, 0.58f), moonX = w * between(r, 0.55f, 0.75f), moonY = h * 0.3f;
        sky(c, w, horizon, 0xFF02040E, 0xFF07162E, 0xFF123250);
        stars(c, w, horizon * 0.9f, r, 120, 0xFFFFFFFF, 40, 170, h * 0.0015f, h * 0.0035f);
        glow(c, moonX, moonY, h * 0.32f, 0xFFBFD8FF, 70);
        glow(c, moonX, moonY, h * 0.05f, 0xFFF4F8FF, 240);
        Paint sea = new Paint();
        sea.setShader(new LinearGradient(0, horizon, 0, h, 0xFF0B1E36, 0xFF02060E, Shader.TileMode.CLAMP));
        c.drawRect(0, horizon, w, h, sea);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 40; i++) {
            float t = r.nextFloat(), y = horizon + 3 + t * (h - horizon) * 0.8f;
            float half = w * (0.008f + 0.04f * (1 - t)) * between(r, 0.4f, 1f);
            float x = moonX + (r.nextFloat() - 0.5f) * w * 0.06f * (1 + t);
            p.setStrokeWidth(Math.max(1f, h * 0.003f));
            p.setColor(withAlpha(0xFFDCE8FF, (int) (140 * (1 - t) + 20)));
            c.drawLine(x - half, y, x + half, y, p);
        }
        // Sand bank in the foreground and two palms.
        Path sand = new Path();
        sand.moveTo(0, h);
        sand.lineTo(0, horizon + h * 0.08f);
        sand.quadTo(w * 0.25f, horizon + h * 0.03f, w * 0.48f, horizon + h * 0.12f);
        sand.lineTo(w * 0.48f, h);
        sand.close();
        p.setColor(0xFF05080F);
        c.drawPath(sand, p);
        palm(c, w * between(r, 0.15f, 0.22f), horizon + h * 0.08f, h * 0.36f, between(r, 8, 16), r, 0xFF03050A);
        palm(c, w * between(r, 0.3f, 0.36f), horizon + h * 0.1f, h * 0.26f, between(r, -10, -2), r, 0xFF03050A);
    }

    /** Outback dusk: red earth, a big rock on the horizon, a gum tree in silhouette. */
    private static void outback(Canvas c, int w, int h, Random r) {
        float horizon = h * between(r, 0.56f, 0.6f);
        sky(c, w, horizon, 0xFF0C0A24, 0xFF4A1F4F, 0xFFE0703A);
        glow(c, w * between(r, 0.6f, 0.8f), horizon, h * 0.5f, 0xFFFFA45C, 110);
        stars(c, w, horizon * 0.4f, r, 30, 0xFFFFFFFF, 25, 110, h * 0.0015f, h * 0.003f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // The rock: a long rounded mound on the horizon.
        float rx = w * between(r, 0.55f, 0.7f), rw = w * between(r, 0.18f, 0.24f), rh = h * between(r, 0.07f, 0.1f);
        Path rock = new Path();
        rock.moveTo(rx - rw / 2, horizon);
        rock.cubicTo(rx - rw * 0.45f, horizon - rh, rx + rw * 0.4f, horizon - rh * 1.05f, rx + rw / 2, horizon);
        rock.close();
        p.setColor(0xFF4A1A12);
        c.drawPath(rock, p);
        Paint earth = new Paint();
        earth.setShader(new LinearGradient(0, horizon, 0, h, 0xFF5A2414, 0xFF140604, Shader.TileMode.CLAMP));
        c.drawRect(0, horizon, w, h, earth);
        // Spinifex tufts.
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 60; i++) {
            float x = r.nextFloat() * w, y = horizon + h * between(r, 0.01f, 0.12f);
            p.setColor(withAlpha(0xFF1E0A06, 200));
            p.setStrokeWidth(h * 0.002f);
            for (int k = 0; k < 5; k++) {
                float len = h * between(r, 0.008f, 0.02f), a = (float) Math.toRadians(between(r, -150, -30));
                c.drawLine(x, y, x + (float) Math.cos(a) * len, y + (float) Math.sin(a) * len, p);
            }
        }
        p.setStyle(Paint.Style.FILL);
        gumTree(c, w * between(r, 0.3f, 0.4f), horizon + h * 0.04f, h * 0.34f, r, 0xFF0D0507);
    }

    /** Autumn: a misty forest of tall trunks, fog between the rows, low amber light. */
    private static void mistyForest(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF120B08, 0xFF2A1A10, 0xFF3A2414);
        glow(c, w * between(r, 0.65f, 0.85f), h * 0.4f, h * 0.7f, 0xFFF0A050, 80);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int[] layer = {0xFF3B2A1E, 0xFF261A12, 0xFF140D09};
        for (int L = 0; L < 3; L++) {
            int trunks = 7 + L * 2;
            for (int i = 0; i < trunks; i++) {
                float x = r.nextFloat() * w, tw = h * (0.012f + L * 0.012f) * between(r, 0.7f, 1.3f);
                p.setColor(layer[L]);
                c.drawRect(x - tw / 2, 0, x + tw / 2, h, p);
            }
            fog(c, w, h * (0.45f + L * 0.08f), h * 0.12f, 0xFFD9B48A, 45 - L * 8);
        }
        // Amber leaves on the ground line.
        for (int i = 0; i < 40; i++) {
            p.setColor(withAlpha(pick(r, 0xFFC1502E, 0xFFD9822B, 0xFFE3A33B), (int) between(r, 90, 180)));
            leaf(c, r.nextFloat() * w, h * between(r, 0.55f, 0.68f), h * between(r, 0.008f, 0.016f), r.nextFloat() * 360, p);
        }
    }

    /** Autumn: a harvest moon over layered hills and a lone tree keeping its last leaves. */
    private static void harvestMoon(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF0A0812, 0xFF1F1426, 0xFF3A2020);
        float moonX = w * between(r, 0.55f, 0.75f), moonY = h * 0.36f;
        glow(c, moonX, moonY, h * 0.45f, 0xFFFFC46B, 90);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(moonX - h * 0.03f, moonY - h * 0.03f, h * 0.14f, 0xFFFFF0C8, 0xFFF0B35A, Shader.TileMode.CLAMP));
        c.drawCircle(moonX, moonY, h * 0.1f, p);
        p.setShader(null);
        hills(c, w, h, r, h * 0.52f, 0xFF2A1416);
        hills(c, w, h, r, h * 0.58f, 0xFF1A0C0E);
        hills(c, w, h, r, h * 0.64f, 0xFF0D0607);
        float tx = w * between(r, 0.3f, 0.42f), ty = h * 0.6f;
        bareTree(c, tx, ty, h * 0.3f, r, 0xFF0D0607);
        for (int i = 0; i < 26; i++) {
            p.setColor(withAlpha(pick(r, 0xFFC1502E, 0xFFD9822B, 0xFFE3A33B), (int) between(r, 140, 230)));
            leaf(c, tx + (r.nextFloat() - 0.5f) * h * 0.28f, ty - h * between(r, 0.12f, 0.3f), h * between(r, 0.008f, 0.014f), r.nextFloat() * 360, p);
        }
    }

    /** Winter: aurora over a frozen lake ringed with pines. */
    private static void aurora(Canvas c, int w, int h, Random r) {
        float shore = h * between(r, 0.56f, 0.6f);
        sky(c, w, shore, 0xFF01030A, 0xFF041024, 0xFF0A1E33);
        stars(c, w, shore, r, 150, 0xFFFFFFFF, 40, 180, h * 0.0012f, h * 0.003f);
        int[] cols = {0xFF4DFFB0, 0xFF3DDCFF, 0xFFB08CFF};
        for (int band = 0; band < 3; band++) auroraBand(c, w, h, r, h * (0.26f + band * 0.06f), cols[band % cols.length]);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lake = new Paint();
        lake.setShader(new LinearGradient(0, shore, 0, h, 0xFF0C2436, 0xFF020810, Shader.TileMode.CLAMP));
        c.drawRect(0, shore, w, h, lake);
        // Faint reflection of the aurora on the ice.
        glow(c, w * 0.6f, shore + h * 0.05f, h * 0.3f, 0xFF4DFFB0, 40);
        float x = -h * 0.02f;
        while (x < w) {
            float th = h * between(r, 0.06f, 0.14f);
            pine(c, x, shore + h * 0.005f, th, 0xFF020509, p);
            x += th * between(r, 0.25f, 0.6f);
        }
    }

    /** Winter: a cabin with a warm window among snowy pines. */
    private static void cabin(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF050A18, 0xFF10203A, 0xFF1F3550);
        stars(c, w, h * 0.5f, r, 80, 0xFFFFFFFF, 40, 160, h * 0.0012f, h * 0.003f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float ground = h * 0.6f;
        Path snow = new Path();
        snow.moveTo(0, h);
        snow.lineTo(0, ground + h * 0.03f);
        snow.quadTo(w * 0.5f, ground - h * 0.05f, w, ground + h * 0.02f);
        snow.lineTo(w, h);
        snow.close();
        p.setShader(new LinearGradient(0, ground - h * 0.05f, 0, h, 0xFF6A7E9C, 0xFF151E30, Shader.TileMode.CLAMP));
        c.drawPath(snow, p);
        p.setShader(null);
        float cx = w * between(r, 0.55f, 0.68f), cw = h * 0.2f, ch = h * 0.12f, base = ground - h * 0.005f;
        glow(c, cx, base - ch * 0.5f, h * 0.35f, 0xFFFFB45A, 70);
        p.setColor(0xFF1A1310);
        c.drawRect(cx - cw / 2, base - ch, cx + cw / 2, base, p);
        Path roof = new Path();
        roof.moveTo(cx - cw * 0.62f, base - ch);
        roof.lineTo(cx, base - ch - h * 0.08f);
        roof.lineTo(cx + cw * 0.62f, base - ch);
        roof.close();
        p.setColor(0xFFDDE6F2);
        c.drawPath(roof, p);
        p.setColor(0xFF1A1310);
        c.drawRect(cx + cw * 0.18f, base - ch - h * 0.07f, cx + cw * 0.3f, base - ch - h * 0.02f, p);
        p.setColor(0xFFFFC870);
        c.drawRect(cx - cw * 0.3f, base - ch * 0.7f, cx - cw * 0.08f, base - ch * 0.35f, p);
        c.drawRect(cx + cw * 0.08f, base - ch * 0.7f, cx + cw * 0.3f, base - ch * 0.35f, p);
        // Pines around, snow on their tiers.
        for (int i = 0; i < 12; i++) {
            float px = r.nextFloat() * w;
            if (Math.abs(px - cx) < cw * 0.8f) continue;
            float ph = h * between(r, 0.1f, 0.2f);
            pine(c, px, ground + h * between(r, -0.01f, 0.03f), ph, 0xFF0A1622, p);
            p.setColor(withAlpha(0xFFDDE6F2, 200));
            c.drawCircle(px, ground - ph * 0.55f, ph * 0.05f, p);
        }
    }

    /** Spring: rows of tulips under a dusky sky. */
    private static void tulips(Canvas c, int w, int h, Random r) {
        float horizon = h * 0.5f;
        sky(c, w, horizon, 0xFF0F0A22, 0xFF3A2350, 0xFFE89A8A);
        glow(c, w * between(r, 0.55f, 0.8f), horizon, h * 0.45f, 0xFFFFC2A0, 90);
        Paint field = new Paint();
        field.setShader(new LinearGradient(0, horizon, 0, h, 0xFF1F3320, 0xFF08120A, Shader.TileMode.CLAMP));
        c.drawRect(0, horizon, w, h, field);
        int[] cols = {0xFFFF5A7A, 0xFFFFB13B, 0xFFFF7FB0, 0xFFE8443A, 0xFFFFE070, 0xFFC77DFF};
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Rows, small and dense near the horizon, bigger nearer.
        for (int row = 0; row < 9; row++) {
            float t = row / 8f, y = horizon + h * (0.01f + 0.2f * t * t);
            float size = h * (0.006f + 0.022f * t);
            int rowColor = cols[r.nextInt(cols.length)];
            for (float x = -size; x < w + size; x += size * between(r, 1.6f, 2.2f)) {
                p.setColor(0xFF2E5E2E);
                c.drawRect(x - size * 0.08f, y, x + size * 0.08f, y + size * 2f, p);
                int col = r.nextFloat() < 0.6f ? rowColor : cols[r.nextInt(cols.length)];
                tulip(c, x, y, size, withAlpha(mix(col, 0xFF1F3320, 0.25f), 210), p);
            }
        }
    }

    /** Spring: a dark pond with lily pads, lotus flowers and floating petals. */
    private static void pond(Canvas c, int w, int h, Random r) {
        Paint water = new Paint();
        water.setShader(new RadialGradient(w * 0.6f, h * 0.45f, w * 0.7f, 0xFF123A3A, 0xFF03100F, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, water);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        for (int i = 0; i < 6; i++) {
            float x = w * between(r, 0.4f, 0.95f), y = h * between(r, 0.25f, 0.65f);
            for (int k = 1; k <= 3; k++) {
                p.setStrokeWidth(h * 0.002f);
                p.setColor(withAlpha(0xFFBFE8E0, 60 / k));
                c.drawOval(x - h * 0.03f * k, y - h * 0.012f * k, x + h * 0.03f * k, y + h * 0.012f * k, p);
            }
        }
        p.setStyle(Paint.Style.FILL);
        int pads = 9 + r.nextInt(4);
        for (int i = 0; i < pads; i++) {
            float x = w * between(r, 0.35f, 1f), y = h * between(r, 0.22f, 0.68f);
            if (y < h * 0.2f && x > w * 0.45f) continue;
            float s = h * between(r, 0.04f, 0.07f);
            lilyPad(c, x, y, s, r.nextFloat() * 360, p);
            if (r.nextFloat() < 0.45f) lotus(c, x + s * 0.2f, y - s * 0.1f, s * 0.45f, r, p);
        }
        for (int i = 0; i < 30; i++) {
            p.setColor(withAlpha(pick(r, 0xFFF4A6C1, 0xFFF7C6D9, 0xFFFFFFFF), (int) between(r, 80, 170)));
            float x = w * between(r, 0.25f, 1f), y = h * between(r, 0.2f, 0.7f), s = h * between(r, 0.004f, 0.008f);
            c.save();
            c.rotate(r.nextFloat() * 180, x, y);
            c.drawOval(x - s * 1.6f, y - s, x + s * 1.6f, y + s, p);
            c.restore();
        }
    }

    /** Christmas: a decorated tree with a glowing star, on snow. */
    private static void christmasTree(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF030712, 0xFF0A1630, 0xFF14284A);
        stars(c, w, h * 0.55f, r, 70, 0xFFFFFFFF, 40, 160, h * 0.0012f, h * 0.003f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float ground = h * 0.64f;
        p.setShader(new LinearGradient(0, ground, 0, h, 0xFF7A8CA8, 0xFF151E30, Shader.TileMode.CLAMP));
        c.drawRect(0, ground, w, h, p);
        p.setShader(null);
        float tx = w * between(r, 0.58f, 0.7f), th = h * 0.42f, base = ground + h * 0.01f;
        glow(c, tx, base - th * 0.45f, th * 0.9f, 0xFFFFC857, 50);
        p.setColor(0xFF3A2414);
        c.drawRect(tx - h * 0.015f, base - h * 0.04f, tx + h * 0.015f, base, p);
        for (int tier = 0; tier < 4; tier++) {
            float tb = base - h * 0.03f - tier * th * 0.22f, half = th * (0.36f - tier * 0.07f);
            Path tri = new Path();
            tri.moveTo(tx - half, tb);
            tri.lineTo(tx, tb - th * 0.34f);
            tri.lineTo(tx + half, tb);
            tri.close();
            p.setColor(tier % 2 == 0 ? 0xFF0F3A22 : 0xFF124428);
            c.drawPath(tri, p);
        }
        int[] lights = {0xFFFF4D4D, 0xFFFFC857, 0xFF5CDB95, 0xFFFFF1D0, 0xFF6EC1FF};
        for (int i = 0; i < 40; i++) {
            float t = r.nextFloat(), y = base - h * 0.04f - t * th * 0.85f;
            float half = th * 0.36f * (1 - t) * 0.9f, x = tx + (r.nextFloat() * 2 - 1) * half;
            int col = lights[r.nextInt(lights.length)];
            glow(c, x, y, h * 0.018f, col, 150);
            p.setColor(col);
            c.drawCircle(x, y, h * 0.004f, p);
        }
        float starY = base - h * 0.03f - th * 0.66f - th * 0.34f + h * 0.01f;
        glow(c, tx, starY, h * 0.08f, 0xFFFFE08A, 200);
        star(c, tx, starY, h * 0.025f, 0xFFFFE9A8, p);
    }

    /** Christmas: a snowy village with lit windows under the stars. */
    private static void village(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF02040C, 0xFF0B1530, 0xFF1A2A4A);
        stars(c, w, h * 0.5f, r, 110, 0xFFFFFFFF, 40, 180, h * 0.0012f, h * 0.0032f);
        glow(c, w * between(r, 0.6f, 0.8f), h * 0.3f, h * 0.05f, 0xFFF4F8FF, 220);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float ground = h * 0.62f;
        float x = w * 0.3f;
        while (x < w) {
            float hw = h * between(r, 0.07f, 0.11f), hh = h * between(r, 0.06f, 0.1f);
            boolean church = r.nextFloat() < 0.12f;
            house(c, x + hw / 2, ground, hw, hh, church, r, p);
            x += hw * between(r, 1.05f, 1.3f);
        }
        p.setShader(new LinearGradient(0, ground, 0, h, 0xFF7A8CA8, 0xFF151E30, Shader.TileMode.CLAMP));
        c.drawRect(0, ground, w, h, p);
        p.setShader(null);
    }

    /** Halloween: a haunted house on a hill with lit windows, moon behind. */
    private static void hauntedHouse(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF05030C, 0xFF1C0B2E, 0xFF3A1240);
        float moonX = w * between(r, 0.58f, 0.72f), moonY = h * 0.3f;
        glow(c, moonX, moonY, h * 0.4f, 0xFFE8D8FF, 70);
        glow(c, moonX, moonY, h * 0.085f, 0xFFF5EEFF, 245);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        hills(c, w, h, r, h * 0.62f, 0xFF0A0510);
        float hx = moonX - h * 0.05f, base = h * 0.6f, hw = h * 0.26f, hh = h * 0.14f;
        p.setColor(0xFF08040C);
        c.drawRect(hx - hw / 2, base - hh, hx + hw / 2, base + h * 0.02f, p);
        Path roof = new Path();
        roof.moveTo(hx - hw * 0.58f, base - hh);
        roof.lineTo(hx - hw * 0.1f, base - hh - h * 0.09f);
        roof.lineTo(hx + hw * 0.58f, base - hh);
        roof.close();
        c.drawPath(roof, p);
        // Tower with a pointed roof.
        float tx = hx + hw * 0.32f;
        c.drawRect(tx - h * 0.03f, base - hh - h * 0.12f, tx + h * 0.03f, base - hh, p);
        Path spire = new Path();
        spire.moveTo(tx - h * 0.042f, base - hh - h * 0.12f);
        spire.lineTo(tx, base - hh - h * 0.21f);
        spire.lineTo(tx + h * 0.042f, base - hh - h * 0.12f);
        spire.close();
        c.drawPath(spire, p);
        p.setColor(0xFFFFC24A);
        for (int i = 0; i < 6; i++) {
            if (r.nextFloat() < 0.35f) continue;
            float wx = hx - hw * 0.4f + (i % 3) * hw * 0.3f, wy = base - hh * (0.8f - (i / 3) * 0.4f);
            glow(c, wx + h * 0.012f, wy + h * 0.015f, h * 0.04f, 0xFFFFA030, 90);
            c.drawRect(wx, wy, wx + h * 0.024f, wy + h * 0.03f, p);
        }
        p.setColor(0xFFFFC24A);
        c.drawRect(tx - h * 0.01f, base - hh - h * 0.09f, tx + h * 0.01f, base - hh - h * 0.06f, p);
        bareTree(c, w * between(r, 0.28f, 0.38f), h * 0.62f, h * 0.32f, r, 0xFF0A0510);
        stars(c, w, h * 0.45f, r, 40, 0xFFFFFFFF, 30, 120, h * 0.0012f, h * 0.0028f);
    }

    /** Halloween: a dark forest in green fog, glowing eyes watching. */
    private static void spookyForest(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF020604, 0xFF08140F, 0xFF10231A);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int[] layer = {0xFF13261C, 0xFF0B1711, 0xFF040906};
        for (int L = 0; L < 3; L++) {
            for (int i = 0; i < 6 + L * 2; i++) {
                float x = r.nextFloat() * w, tw = h * (0.01f + L * 0.012f);
                p.setColor(layer[L]);
                c.drawRect(x - tw / 2, 0, x + tw / 2, h, p);
                // A few crooked branches.
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(tw * 0.35f);
                for (int k = 0; k < 3; k++) {
                    float by = h * between(r, 0.15f, 0.5f), len = h * between(r, 0.04f, 0.1f);
                    float dir = r.nextBoolean() ? 1 : -1;
                    c.drawLine(x, by, x + dir * len, by - len * 0.5f, p);
                }
                p.setStyle(Paint.Style.FILL);
            }
            fog(c, w, h * (0.45f + L * 0.07f), h * 0.12f, 0xFF7FD98A, 40 - L * 8);
        }
        // Pairs of eyes in the dark.
        for (int i = 0; i < 5; i++) {
            float x = w * between(r, 0.35f, 0.95f), y = h * between(r, 0.35f, 0.6f), s = h * between(r, 0.006f, 0.01f);
            int col = pick(r, 0xFFFFE04A, 0xFFB8FF5A, 0xFFFF7A3A);
            for (int e = -1; e <= 1; e += 2) {
                glow(c, x + e * s * 2.2f, y, s * 4, col, 120);
                p.setColor(col);
                c.drawOval(x + e * s * 2.2f - s, y - s * 0.6f, x + e * s * 2.2f + s, y + s * 0.6f, p);
            }
        }
        pumpkin(c, w * between(r, 0.6f, 0.8f), h * 0.66f, h * 0.05f, p);
    }

    /** Easter: a rabbit on a hilltop against a soft sunrise. */
    private static void bunnyHill(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF141838, 0xFF5A4A7A, 0xFFF2B8A0);
        float sunX = w * between(r, 0.55f, 0.72f), hillTop = h * 0.56f;
        glow(c, sunX, hillTop, h * 0.6f, 0xFFFFD8B0, 140);
        glow(c, sunX, hillTop - h * 0.02f, h * 0.08f, 0xFFFFF4E0, 230);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float[] edge = {0, hillTop + h * 0.1f, sunX, hillTop - h * 0.06f, w, hillTop + h * 0.08f};
        Path hill = new Path();
        hill.moveTo(0, h);
        hill.lineTo(edge[0], edge[1]);
        hill.quadTo(edge[2], edge[3], edge[4], edge[5]);
        hill.lineTo(w, h);
        hill.close();
        p.setColor(0xFF1A2A20);
        c.drawPath(hill, p);
        float bx = sunX - h * 0.03f;
        rabbit(c, bx, curveY(edge, bx) + h * 0.005f, h * 0.07f, 0xFF101A14, p);
        for (int i = 0; i < 24; i++) {
            float x = r.nextFloat() * w, y = curveY(edge, x) + h * between(r, 0.01f, 0.08f);
            blossom(c, x, y, h * between(r, 0.008f, 0.014f), r, p);
        }
    }

    /** Easter: a woven basket of decorated eggs with a ribbon. */
    private static void basket(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF101428, 0xFF262A4A, 0xFF3E3458);
        float bx = w * between(r, 0.58f, 0.7f), by = h * 0.6f, bw = h * 0.34f, bh = h * 0.14f;
        glow(c, bx, by - bh, h * 0.5f, 0xFFFFD8E8, 80);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Handle behind the eggs.
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(h * 0.018f);
        p.setColor(0xFFA87444);
        c.drawArc(bx - bw * 0.42f, by - bh - h * 0.26f, bx + bw * 0.42f, by - bh + h * 0.1f, 180, 180, false, p);
        p.setStyle(Paint.Style.FILL);
        int[] pastel = {0xFFF7B5C8, 0xFFB5D8F7, 0xFFF9E7A0, 0xFFC9B5F7, 0xFFB5F0C9, 0xFFFFD1A8};
        for (int i = 0; i < 6; i++) {
            float ex = bx - bw * 0.38f + i * bw * 0.15f, ey = by - bh * 0.85f - (i % 2) * h * 0.02f;
            egg(c, ex, ey, h * between(r, 0.042f, 0.052f), pastel[i % pastel.length], r, p);
        }
        // Woven basket.
        Path body = new Path();
        body.moveTo(bx - bw / 2, by - bh);
        body.lineTo(bx + bw / 2, by - bh);
        body.lineTo(bx + bw * 0.4f, by);
        body.lineTo(bx - bw * 0.4f, by);
        body.close();
        p.setShader(new LinearGradient(0, by - bh, 0, by, 0xFFC28A52, 0xFF6E4424, Shader.TileMode.CLAMP));
        c.drawPath(body, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(h * 0.004f);
        p.setColor(0x66402810);
        for (int k = 1; k < 4; k++) {
            float y = by - bh + bh * k / 4f, inset = bw * 0.1f * k / 4f;
            c.drawLine(bx - bw / 2 + inset, y, bx + bw / 2 - inset, y, p);
        }
        for (int k = -4; k <= 4; k++) {
            c.drawLine(bx + k * bw * 0.1f, by - bh, bx + k * bw * 0.08f, by, p);
        }
        p.setStyle(Paint.Style.FILL);
        // Ribbon bow on the rim.
        p.setColor(0xFFFF8FB8);
        c.drawOval(bx - bw * 0.36f - h * 0.035f, by - bh - h * 0.015f, bx - bw * 0.36f, by - bh + h * 0.02f, p);
        c.drawOval(bx - bw * 0.36f, by - bh - h * 0.015f, bx - bw * 0.36f + h * 0.035f, by - bh + h * 0.02f, p);
        for (int i = 0; i < 16; i++) {
            float x = bx + (r.nextFloat() - 0.5f) * bw * 1.8f, y = by + h * between(r, -0.01f, 0.05f);
            blossom(c, x, y, h * between(r, 0.01f, 0.016f), r, p);
        }
    }

    // ---- extra themes: space and fantasy (generic, no franchise designs) ----

    /** Two suns setting over desert dunes. */
    private static void twinSuns(Canvas c, int w, int h, Random r) {
        float horizon = h * between(r, 0.55f, 0.6f);
        sky(c, w, horizon, 0xFF0B1024, 0xFF3A3A5E, 0xFFE8A06A);
        float s1x = w * between(r, 0.55f, 0.65f), s2x = s1x + w * between(r, 0.09f, 0.14f);
        glow(c, s1x, horizon - h * 0.04f, h * 0.55f, 0xFFFFB070, 120);
        glow(c, s1x, horizon - h * 0.04f, h * 0.06f, 0xFFFFE6C0, 250);
        glow(c, s2x, horizon - h * 0.09f, h * 0.035f, 0xFFFFF4E0, 240);
        stars(c, w, horizon * 0.35f, r, 30, 0xFFFFFFFF, 25, 100, h * 0.0012f, h * 0.0028f);
        int[] dune = {0xFF8A4E2E, 0xFF6A3620, 0xFF4A2414, 0xFF2A140A};
        for (int i = 0; i < dune.length; i++) {
            float base = horizon + h * (0.005f + i * 0.035f);
            Path d = new Path();
            d.moveTo(0, h);
            d.lineTo(0, base + h * between(r, -0.01f, 0.02f));
            float x = 0;
            while (x < w) {
                float step = w * between(r, 0.18f, 0.35f);
                d.quadTo(x + step * 0.6f, base - h * between(r, 0.01f, 0.04f), x + step, base + h * between(r, 0f, 0.02f));
                x += step;
            }
            d.lineTo(w, h);
            d.close();
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(dune[i]);
            c.drawPath(d, p);
        }
    }

    /** Deep space: nebula clouds and a ringed planet. */
    private static void nebula(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF02020A, 0xFF06061A, 0xFF0A0A22);
        int[] cloud = {0xFF7A3CFF, 0xFFFF4FA3, 0xFF3CA0FF, 0xFF3CFFD0};
        float nx = w * between(r, 0.45f, 0.65f), ny = h * between(r, 0.35f, 0.5f);
        for (int i = 0; i < 26; i++) {
            float x = nx + (r.nextFloat() - 0.5f) * w * 0.6f, y = ny + (r.nextFloat() - 0.5f) * h * 0.4f;
            glow(c, x, y, h * between(r, 0.1f, 0.3f), cloud[r.nextInt(cloud.length)], (int) between(r, 25, 60));
        }
        stars(c, w, h, r, 260, 0xFFFFFFFF, 40, 220, h * 0.001f, h * 0.0035f);
        float px = w * between(r, 0.66f, 0.8f), py = h * between(r, 0.42f, 0.5f), pr = h * between(r, 0.09f, 0.12f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(pr * 0.08f);
        p.setColor(0x99E8D2B0);
        c.save();
        c.rotate(-18, px, py);
        c.drawArc(px - pr * 2f, py - pr * 0.5f, px + pr * 2f, py + pr * 0.5f, 180, 180, false, p);
        c.restore();
        p.setStyle(Paint.Style.FILL);
        p.setShader(new RadialGradient(px - pr * 0.4f, py - pr * 0.4f, pr * 1.6f, 0xFFE8C9A0, 0xFF4A3020, Shader.TileMode.CLAMP));
        c.drawCircle(px, py, pr, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(0xCCF0DCC0);
        c.save();
        c.rotate(-18, px, py);
        c.drawArc(px - pr * 2f, py - pr * 0.5f, px + pr * 2f, py + pr * 0.5f, 0, 180, false, p);
        c.restore();
    }

    /** A fleet of ships over a planet's glowing horizon. */
    private static void fleet(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF010208, 0xFF040818, 0xFF08102A);
        stars(c, w, h, r, 200, 0xFFFFFFFF, 40, 200, h * 0.001f, h * 0.003f);
        // Planet: a huge circle whose top edge is the horizon, lit along the rim.
        float cx = w * 0.5f, cy = h * 0.62f + w * 1.2f, rad = w * 1.2f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(cx, cy, rad, new int[]{0xFF0A1830, 0xFF0A1830, 0xFF2A6AB0, 0x00000000},
                new float[]{0f, 0.985f, 0.995f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, rad, p);
        p.setShader(null);
        glow(c, w * between(r, 0.6f, 0.8f), h * 0.62f, h * 0.3f, 0xFF7FC8FF, 90);
        // Formation of simple wedge ships with engine glow, heading left.
        float lx = w * between(r, 0.55f, 0.7f), ly = h * between(r, 0.32f, 0.4f);
        int ships = 5 + r.nextInt(3);
        for (int i = 0; i < ships; i++) {
            int row = i % 2 == 0 ? i / 2 : -(i + 1) / 2;
            float x = lx + Math.abs(row) * h * 0.09f, y = ly + row * h * 0.06f;
            float s = h * (i == 0 ? 0.05f : between(r, 0.025f, 0.035f));
            ship(c, x, y, s, p);
        }
    }

    /** A castle on a cliff above a misty valley, under the moon. */
    private static void castle(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF04060E, 0xFF101A2E, 0xFF22304A);
        float moonX = w * between(r, 0.48f, 0.6f), moonY = h * 0.26f;
        glow(c, moonX, moonY, h * 0.35f, 0xFFD8E4FF, 70);
        glow(c, moonX, moonY, h * 0.06f, 0xFFF2F6FF, 240);
        mountains(c, w, h, r, h * 0.56f, h * 0.16f, 0xFF141E30);
        fog(c, w, h * 0.58f, h * 0.08f, 0xFFB8C8E0, 60);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Cliff from the right.
        float cliffX = w * between(r, 0.62f, 0.7f), top = h * 0.46f;
        Path cliff = new Path();
        cliff.moveTo(w, h);
        cliff.lineTo(cliffX - w * 0.04f, h);
        cliff.lineTo(cliffX - w * 0.02f, top + h * 0.1f);
        cliff.lineTo(cliffX, top);
        cliff.lineTo(w, top - h * 0.01f);
        cliff.close();
        p.setColor(0xFF070A12);
        c.drawPath(cliff, p);
        // Keep, walls and towers.
        float kx = cliffX + w * 0.1f;
        c.drawRect(cliffX + w * 0.01f, top - h * 0.06f, w * 0.98f, top + 1, p);
        tower(c, cliffX + w * 0.02f, top, h * 0.025f, h * 0.13f, p);
        tower(c, kx, top, h * 0.04f, h * 0.22f, p);
        tower(c, kx + w * 0.09f, top, h * 0.03f, h * 0.16f, p);
        p.setColor(0xFFFFC870);
        for (int i = 0; i < 5; i++) {
            if (r.nextFloat() < 0.3f) continue;
            float wx = cliffX + w * (0.03f + i * 0.05f), wy = top - h * between(r, 0.03f, 0.05f);
            glow(c, wx, wy, h * 0.025f, 0xFFFFA040, 90);
            c.drawRect(wx - h * 0.004f, wy - h * 0.008f, wx + h * 0.004f, wy + h * 0.008f, p);
        }
        c.drawRect(kx - h * 0.006f, top - h * 0.16f, kx + h * 0.006f, top - h * 0.14f, p);
    }

    /** A hooded wanderer with a sword and a wolf on a ridge, looking over a misty valley. */
    private static void hunter(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF060810, 0xFF1A2030, 0xFF3A3A48);
        float moonX = w * between(r, 0.6f, 0.75f), moonY = h * 0.3f;
        glow(c, moonX, moonY, h * 0.4f, 0xFFE0E6F0, 60);
        glow(c, moonX, moonY, h * 0.07f, 0xFFF4F6FA, 235);
        mountains(c, w, h, r, h * 0.52f, h * 0.18f, 0xFF1C2230);
        fog(c, w, h * 0.55f, h * 0.07f, 0xFFC8D0DC, 70);
        mountains(c, w, h, r, h * 0.6f, h * 0.1f, 0xFF10141C);
        fog(c, w, h * 0.62f, h * 0.05f, 0xFFC8D0DC, 50);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Rocky ridge from the left.
        Path ridge = new Path();
        ridge.moveTo(0, h);
        ridge.lineTo(0, h * 0.6f);
        ridge.lineTo(w * 0.22f, h * 0.61f);
        ridge.lineTo(w * 0.42f, h * 0.6f);
        ridge.lineTo(w * 0.58f, h * 0.7f);
        ridge.lineTo(w * 0.58f, h);
        ridge.close();
        p.setColor(0xFF06070A);
        c.drawPath(ridge, p);
        float fx = w * 0.4f, fy = h * 0.605f, s = h * 0.22f;
        // Cloaked figure from behind: hood, cloak widening to the ground, a sword hilt over the shoulder.
        Path cloak = new Path();
        cloak.moveTo(fx - s * 0.12f, fy - s * 0.82f);
        cloak.quadTo(fx - s * 0.3f, fy - s * 0.4f, fx - s * 0.28f, fy);
        cloak.lineTo(fx + s * 0.28f, fy);
        cloak.quadTo(fx + s * 0.3f, fy - s * 0.4f, fx + s * 0.12f, fy - s * 0.82f);
        cloak.close();
        c.drawPath(cloak, p);
        c.drawCircle(fx, fy - s * 0.88f, s * 0.13f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(s * 0.035f);
        c.drawLine(fx + s * 0.08f, fy - s * 0.55f, fx + s * 0.3f, fy - s * 1.05f, p);
        c.drawLine(fx + s * 0.22f, fy - s * 0.92f, fx + s * 0.34f, fy - s * 0.86f, p);
        p.setStyle(Paint.Style.FILL);
        // A wolf sitting beside, facing the moon.
        float wx = fx - s * 0.6f, wy = fy + h * 0.005f, ws = s * 0.5f;
        Path wolf = new Path();
        wolf.moveTo(wx - ws * 0.4f, wy);
        wolf.quadTo(wx - ws * 0.45f, wy - ws * 0.6f, wx - ws * 0.1f, wy - ws * 0.95f);
        wolf.lineTo(wx + ws * 0.02f, wy - ws * 1.25f);
        wolf.lineTo(wx + ws * 0.1f, wy - ws * 1.05f);
        wolf.lineTo(wx + ws * 0.42f, wy - ws * 0.98f);
        wolf.lineTo(wx + ws * 0.15f, wy - ws * 0.8f);
        wolf.quadTo(wx + ws * 0.25f, wy - ws * 0.4f, wx + ws * 0.3f, wy);
        wolf.close();
        c.drawPath(wolf, p);
    }

    /** A night swamp: twisted trees, hanging moss, still water and glowing wisps. */
    private static void swamp(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF030806, 0xFF0A1612, 0xFF12221C);
        float water = h * 0.58f;
        Paint pond = new Paint();
        pond.setShader(new LinearGradient(0, water, 0, h, 0xFF0E1E1C, 0xFF020605, Shader.TileMode.CLAMP));
        c.drawRect(0, water, w, h, pond);
        fog(c, w, water, h * 0.08f, 0xFF8FD0C0, 55);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < 6; i++) {
            float x = w * between(r, 0.3f, 1f), height = h * between(r, 0.3f, 0.5f);
            bareTree(c, x, water + h * 0.01f, height, r, 0xFF040907);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(h * 0.002f);
            p.setColor(withAlpha(0xFF3A5A40, 170));
            for (int k = 0; k < 6; k++) {
                float mx = x + (r.nextFloat() - 0.5f) * height * 0.5f, my = water - height * between(r, 0.45f, 0.8f);
                c.drawLine(mx, my, mx, my + h * between(r, 0.04f, 0.1f), p);
            }
            p.setStyle(Paint.Style.FILL);
        }
        // Wisps and their reflections.
        for (int i = 0; i < 8; i++) {
            float x = w * between(r, 0.35f, 0.95f), y = h * between(r, 0.38f, 0.55f);
            int col = pick(r, 0xFF8AE8FF, 0xFFB8FFF0, 0xFFC9B8FF);
            glow(c, x, y, h * 0.04f, col, 200);
            glow(c, x, water + (water - y) * 0.4f, h * 0.03f, col, 60);
        }
    }

    /** Two beams of light, blue and red, crossing in a purple nebula and flaring where they meet. */
    private static void crossedBeams(Canvas c, int w, int h, Random r) {
        sky(c, w, h, 0xFF06020F, 0xFF140828, 0xFF1E0A30);
        // Smoke: soft violet on the left, magenta on the right.
        for (int i = 0; i < 30; i++) {
            boolean right = r.nextBoolean();
            float x = w * (right ? between(r, 0.55f, 1f) : between(r, 0.2f, 0.6f)), y = h * between(r, 0.1f, 0.75f);
            glow(c, x, y, h * between(r, 0.12f, 0.3f), right ? pick(r, 0xFFFF2E7A, 0xFFB01E6A) : pick(r, 0xFF5A2EFF, 0xFF3A1EA0),
                    (int) between(r, 25, 55));
        }
        stars(c, w, h, r, 160, 0xFFFFFFFF, 40, 200, h * 0.001f, h * 0.003f);
        float cx = w * between(r, 0.6f, 0.66f), cy = h * between(r, 0.46f, 0.5f), len = h * 0.42f;
        float tilt = between(r, 38, 46);
        beam(c, cx, cy, len, -90 - tilt, 0xFF4FC3FF, h);
        beam(c, cx, cy, len, -90 + tilt, 0xFFFF2E5A, h);
        glow(c, cx, cy, h * 0.12f, 0xFFE7B8FF, 200);
        glow(c, cx, cy, h * 0.03f, 0xFFFFFFFF, 255);
        // Sparks thrown off where they cross.
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < 26; i++) {
            double a = r.nextFloat() * Math.PI * 2;
            float d = h * between(r, 0.02f, 0.12f);
            p.setColor(withAlpha(pick(r, 0xFFFFFFFF, 0xFFB8E4FF, 0xFFFFB8C8), (int) between(r, 120, 240)));
            c.drawCircle(cx + (float) Math.cos(a) * d, cy + (float) Math.sin(a) * d, h * between(r, 0.0015f, 0.004f), p);
        }
    }

    /** A beam from (x, y) along angle: wide soft glow, a bright core and a white-hot centre line. */
    private static void beam(Canvas c, float x, float y, float len, float angleDeg, int color, int h) {
        double a = Math.toRadians(angleDeg);
        float ex = x + (float) Math.cos(a) * len, ey = y + (float) Math.sin(a) * len;
        // The beam runs on past the crossing point, so two of them make an X.
        float sx = x - (float) Math.cos(a) * len * 0.4f, sy = y - (float) Math.sin(a) * len * 0.4f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStrokeCap(Paint.Cap.ROUND);
        float[][] layers = {{0.06f, 30}, {0.035f, 60}, {0.018f, 130}, {0.009f, 220}};
        for (float[] l : layers) {
            p.setStrokeWidth(h * l[0]);
            p.setColor(withAlpha(color, (int) l[1]));
            c.drawLine(sx, sy, ex, ey, p);
        }
        p.setStrokeWidth(h * 0.004f);
        p.setColor(0xF0FFFFFF);
        c.drawLine(sx, sy, ex, ey, p);
        glow(c, ex, ey, h * 0.05f, color, 140);
        glow(c, sx, sy, h * 0.035f, color, 110);
    }

    /** A burnt forest at fiery dusk: charred spikes of trunks, sky from fire to cold teal, embers in the air. */
    private static void emberForest(Canvas c, int w, int h, Random r) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Sky: teal high on the right, fire low on the left.
        p.setShader(new LinearGradient(w, 0, w * 0.2f, h, new int[]{0xFF0E2A36, 0xFF3A1E1A, 0xFFB8380E, 0xFFFF7A1A},
                new float[]{0f, 0.45f, 0.8f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
        glow(c, w * between(r, 0.2f, 0.4f), h * 0.68f, h * 0.6f, 0xFFFF6A10, 150);
        glow(c, w * between(r, 0.5f, 0.7f), h * 0.66f, h * 0.35f, 0xFFFFB040, 90);
        // Smoke drifting across the middle.
        for (int i = 0; i < 12; i++) {
            glow(c, r.nextFloat() * w, h * between(r, 0.2f, 0.5f), h * between(r, 0.12f, 0.25f), 0xFF20100E, (int) between(r, 40, 90));
        }
        // Charred trunks: thin spikes with broken stubs, denser and darker to the right.
        for (int i = 0; i < 22; i++) {
            float t = r.nextFloat(), x = w * (0.35f + 0.65f * (float) Math.sqrt(t));
            float top = h * between(r, 0.12f, 0.45f), half = h * between(r, 0.004f, 0.012f);
            if (top < h * 0.22f && x > w * 0.45f) top = h * between(r, 0.22f, 0.3f);  // under the buttons
            Path trunk = new Path();
            trunk.moveTo(x - half, h);
            trunk.lineTo(x - half * 0.3f, top);
            trunk.lineTo(x + half * 0.3f, top);
            trunk.lineTo(x + half, h);
            trunk.close();
            p.setColor(mix(0xFF120806, 0xFF2A1410, r.nextFloat() * 0.5f));
            c.drawPath(trunk, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(half * 0.5f);
            for (int k = 0; k < 2 + r.nextInt(3); k++) {
                float by = top + (h - top) * between(r, 0.05f, 0.5f), dir = r.nextBoolean() ? 1 : -1;
                float len = h * between(r, 0.015f, 0.04f);
                c.drawLine(x, by, x + dir * len, by - len * 0.7f, p);
            }
            p.setStyle(Paint.Style.FILL);
        }
        // Glowing ground line and embers frozen in the air (the motion adds rising ones).
        Paint ground = new Paint();
        ground.setShader(new LinearGradient(0, h * 0.64f, 0, h, 0xFF2A0C06, 0xFF080302, Shader.TileMode.CLAMP));
        c.drawRect(0, h * 0.64f, w, h, ground);
        for (int i = 0; i < 70; i++) {
            float x = r.nextFloat() * w, y = h * between(r, 0.25f, 0.7f);
            p.setColor(withAlpha(pick(r, 0xFFFFB040, 0xFFFF6A10, 0xFFFFE08A), (int) between(r, 80, 220)));
            c.drawCircle(x, y, h * between(r, 0.0012f, 0.0035f), p);
        }
    }

    private static void ship(Canvas c, float x, float y, float s, Paint p) {
        glow(c, x + s * 1.1f, y, s * 1.2f, 0xFF7FC8FF, 160);
        Path hull = new Path();
        hull.moveTo(x - s, y);
        hull.lineTo(x + s * 0.9f, y - s * 0.32f);
        hull.lineTo(x + s * 0.7f, y);
        hull.lineTo(x + s * 0.9f, y + s * 0.32f);
        hull.close();
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF1A2232);
        c.drawPath(hull, p);
        p.setColor(0xFF4A5A72);
        c.drawRect(x - s * 0.2f, y - s * 0.05f, x + s * 0.5f, y + s * 0.02f, p);
        p.setColor(0xFFCCEBFF);
        c.drawCircle(x + s * 0.88f, y, s * 0.08f, p);
    }

    private static void tower(Canvas c, float x, float base, float half, float height, Paint p) {
        p.setShader(null);
        p.setColor(0xFF070A12);
        c.drawRect(x - half, base - height, x + half, base, p);
        Path roof = new Path();
        roof.moveTo(x - half * 1.35f, base - height);
        roof.lineTo(x, base - height - half * 2.6f);
        roof.lineTo(x + half * 1.35f, base - height);
        roof.close();
        c.drawPath(roof, p);
    }

    // ---- more shapes ----

    private static void palm(Canvas c, float x, float y, float height, float lean, Random r, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        double a = Math.toRadians(lean);
        float topX = x + (float) Math.sin(a) * height, topY = y - (float) Math.cos(a) * height;
        Path trunk = new Path();
        trunk.moveTo(x, y);
        trunk.quadTo(x + (topX - x) * 0.2f + height * 0.08f, (y + topY) / 2, topX, topY);
        p.setStrokeWidth(height * 0.04f);
        c.drawPath(trunk, p);
        p.setStrokeWidth(height * 0.018f);
        for (int i = 0; i < 7; i++) {
            float ang = (float) Math.toRadians(-170 + i * 26 + between(r, -8, 8));
            float len = height * between(r, 0.32f, 0.45f);
            float ex = topX + (float) Math.cos(ang) * len, ey = topY + (float) Math.sin(ang) * len * 0.6f + len * 0.25f;
            Path frond = new Path();
            frond.moveTo(topX, topY);
            frond.quadTo(topX + (float) Math.cos(ang) * len * 0.5f, topY + (float) Math.sin(ang) * len * 0.6f - len * 0.12f, ex, ey);
            c.drawPath(frond, p);
        }
    }

    private static void gumTree(Canvas c, float x, float y, float height, Random r, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(color);
        branch(c, x, y, -90 + between(r, -6, 6), height * 0.42f, height * 0.05f, 2, r, p);
        // Loose leafy clumps at the top.
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 14; i++) {
            float cx = x + (r.nextFloat() - 0.5f) * height * 0.8f, cy = y - height * between(r, 0.55f, 0.85f);
            c.drawOval(cx - height * 0.09f, cy - height * 0.035f, cx + height * 0.09f, cy + height * 0.035f, p);
        }
    }

    private static void pine(Canvas c, float x, float base, float height, int color, Paint p) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        for (int t = 0; t < 3; t++) {
            float tb = base - t * height * 0.28f, half = height * (0.28f - t * 0.06f);
            Path tri = new Path();
            tri.moveTo(x - half, tb);
            tri.lineTo(x, tb - height * 0.45f);
            tri.lineTo(x + half, tb);
            tri.close();
            c.drawPath(tri, p);
        }
    }

    private static void hills(Canvas c, int w, int h, Random r, float base, int color) {
        Path p = new Path();
        p.moveTo(0, h);
        p.lineTo(0, base + h * between(r, -0.03f, 0.03f));
        float x = 0;
        while (x < w) {
            float step = w * between(r, 0.2f, 0.4f);
            p.quadTo(x + step / 2, base - h * between(r, 0.02f, 0.07f), x + step, base + h * between(r, -0.02f, 0.02f));
            x += step;
        }
        p.lineTo(w, h);
        p.close();
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        c.drawPath(p, paint);
    }

    private static void fog(Canvas c, int w, float y, float height, int color, int alpha) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, y - height, 0, y + height,
                new int[]{Color.TRANSPARENT, withAlpha(color, alpha), Color.TRANSPARENT}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, y - height, w, y + height, p);
    }

    private static void auroraBand(Canvas c, int w, int h, Random r, float y, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStrokeCap(Paint.Cap.ROUND);
        float amp = h * between(r, 0.03f, 0.07f), freq = between(r, 1.5f, 3f), ph = r.nextFloat() * 6.28f;
        float startX = w * between(r, 0.05f, 0.3f);
        for (float x = startX; x < w; x += Math.max(1f, w / 400f)) {
            float t = (x - startX) / (w - startX);
            float cy = y + (float) Math.sin(t * freq * 6.28f + ph) * amp;
            float len = h * (0.08f + 0.08f * (float) Math.sin(t * 9 + ph));
            float fade = (float) Math.sin(Math.PI * t);
            p.setShader(new LinearGradient(x, cy - len, x, cy + len * 0.2f,
                    new int[]{Color.TRANSPARENT, withAlpha(color, (int) (90 * fade)), Color.TRANSPARENT},
                    new float[]{0f, 0.8f, 1f}, Shader.TileMode.CLAMP));
            p.setStrokeWidth(Math.max(1.5f, w / 380f));
            c.drawLine(x, cy - len, x, cy + len * 0.2f, p);
        }
    }

    private static void house(Canvas c, float x, float ground, float hw, float hh, boolean church, Random r, Paint p) {
        p.setShader(null);
        p.setColor(0xFF0A0F1C);
        c.drawRect(x - hw / 2, ground - hh, x + hw / 2, ground, p);
        Path roof = new Path();
        roof.moveTo(x - hw * 0.58f, ground - hh);
        roof.lineTo(x, ground - hh - hw * 0.45f);
        roof.lineTo(x + hw * 0.58f, ground - hh);
        roof.close();
        p.setColor(0xFFD5E0EE);
        c.drawPath(roof, p);
        if (church) {
            p.setColor(0xFF0A0F1C);
            c.drawRect(x - hw * 0.12f, ground - hh - hw * 0.9f, x + hw * 0.12f, ground - hh - hw * 0.2f, p);
            Path spire = new Path();
            spire.moveTo(x - hw * 0.16f, ground - hh - hw * 0.9f);
            spire.lineTo(x, ground - hh - hw * 1.4f);
            spire.lineTo(x + hw * 0.16f, ground - hh - hw * 0.9f);
            spire.close();
            p.setColor(0xFFD5E0EE);
            c.drawPath(spire, p);
        }
        for (int i = 0; i < 2; i++) {
            if (r.nextFloat() < 0.25f) continue;
            float wx = x - hw * 0.3f + i * hw * 0.38f, wy = ground - hh * 0.72f;
            glow(c, wx + hw * 0.1f, wy + hh * 0.12f, hw * 0.4f, 0xFFFFB45A, 70);
            p.setColor(0xFFFFCC77);
            c.drawRect(wx, wy, wx + hw * 0.2f, wy + hh * 0.28f, p);
        }
    }

    private static void star(Canvas c, float x, float y, float r, int color, Paint p) {
        Path s = new Path();
        for (int i = 0; i < 10; i++) {
            double a = Math.toRadians(-90 + i * 36);
            float rad = i % 2 == 0 ? r : r * 0.45f;
            float px = x + (float) Math.cos(a) * rad, py = y + (float) Math.sin(a) * rad;
            if (i == 0) s.moveTo(px, py); else s.lineTo(px, py);
        }
        s.close();
        p.setShader(null);
        p.setColor(color);
        c.drawPath(s, p);
    }

    private static void tulip(Canvas c, float x, float y, float size, int color, Paint p) {
        p.setShader(null);
        p.setColor(color);
        Path cup = new Path();
        cup.moveTo(x - size * 0.5f, y - size * 0.9f);
        cup.lineTo(x - size * 0.25f, y - size * 0.55f);
        cup.lineTo(x, y - size);
        cup.lineTo(x + size * 0.25f, y - size * 0.55f);
        cup.lineTo(x + size * 0.5f, y - size * 0.9f);
        cup.quadTo(x + size * 0.55f, y, x, y);
        cup.quadTo(x - size * 0.55f, y, x - size * 0.5f, y - size * 0.9f);
        cup.close();
        c.drawPath(cup, p);
    }

    private static void lilyPad(Canvas c, float x, float y, float s, float angle, Paint p) {
        p.setShader(null);
        p.setColor(0xFF2F6B3A);
        // A circle with a wedge cut out, squashed into perspective.
        c.save();
        c.scale(1f, 0.55f, x, y);
        c.drawArc(x - s, y - s, x + s, y + s, angle + 20, 320, true, p);
        p.setColor(0x334CA05A);
        c.drawArc(x - s * 0.7f, y - s * 0.7f, x + s * 0.7f, y + s * 0.7f, angle + 20, 320, true, p);
        c.restore();
    }

    private static void lotus(Canvas c, float x, float y, float s, Random r, Paint p) {
        int col = pick(r, 0xFFF7A8C8, 0xFFFFD0E0, 0xFFFFFFFF);
        glow(c, x, y, s * 2.5f, col, 60);
        p.setShader(null);
        for (int i = -2; i <= 2; i++) {
            c.save();
            c.rotate(i * 22, x, y + s * 0.4f);
            p.setColor(withAlpha(mix(col, 0xFFFFFFFF, 0.2f * Math.abs(i)), 235));
            c.drawOval(x - s * 0.22f, y - s * 0.9f, x + s * 0.22f, y + s * 0.4f, p);
            c.restore();
        }
        p.setColor(0xFFF2D16B);
        c.drawCircle(x, y + s * 0.15f, s * 0.12f, p);
    }

    private static void rabbit(Canvas c, float x, float ground, float s, int color, Paint p) {
        p.setShader(null);
        p.setColor(color);
        // Sitting rabbit facing left: body, head, two long ears, tail.
        c.drawOval(x - s * 0.55f, ground - s * 0.75f, x + s * 0.45f, ground, p);
        c.drawOval(x - s * 0.8f, ground - s * 1.05f, x - s * 0.25f, ground - s * 0.6f, p);
        c.save();
        c.rotate(-12, x - s * 0.5f, ground - s * 0.95f);
        c.drawOval(x - s * 0.62f, ground - s * 1.75f, x - s * 0.44f, ground - s * 0.9f, p);
        c.restore();
        c.save();
        c.rotate(8, x - s * 0.42f, ground - s * 0.95f);
        c.drawOval(x - s * 0.48f, ground - s * 1.7f, x - s * 0.3f, ground - s * 0.9f, p);
        c.restore();
        c.drawCircle(x + s * 0.45f, ground - s * 0.3f, s * 0.13f, p);
    }

    // ---- shapes ----

    static void sky(Canvas c, int w, float h, int top, int middle, int bottom) {
        Paint p = new Paint();
        p.setShader(new LinearGradient(0, 0, 0, h, new int[]{top, middle, bottom},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
    }

    static void glow(Canvas c, float x, float y, float radius, int color, int alpha) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(x, y, Math.max(1f, radius),
                new int[]{withAlpha(color, alpha), withAlpha(color, alpha / 3), Color.TRANSPARENT},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, radius, p);
    }

    static void stars(Canvas c, int w, float h, Random r, int n, int color,
                              int minA, int maxA, float minR, float maxR) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < n; i++) {
            p.setColor(withAlpha(color, (int) between(r, minA, maxA)));
            c.drawCircle(r.nextFloat() * w, r.nextFloat() * h, between(r, minR, maxR), p);
        }
    }

    private static void mountains(Canvas c, int w, int h, Random r, float base, float height, int color) {
        Path p = new Path();
        p.moveTo(0, h);
        p.lineTo(0, base);
        float x = 0;
        while (x < w) {
            float peak = base - height * between(r, 0.3f, 1f), step = w * between(r, 0.06f, 0.14f);
            p.lineTo(x + step / 2, peak);
            p.lineTo(x + step, base - height * between(r, 0f, 0.3f));
            x += step;
        }
        p.lineTo(w, h);
        p.close();
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        c.drawPath(p, paint);
    }

    private static void leaf(Canvas c, float x, float y, float size, float angle, Paint p) {
        c.save();
        c.rotate(angle, x, y);
        Path path = new Path();
        path.moveTo(x - size, y);
        path.quadTo(x, y - size * 0.75f, x + size, y);
        path.quadTo(x, y + size * 0.75f, x - size, y);
        path.close();
        c.drawPath(path, p);
        c.restore();
    }

    private static void bareTree(Canvas c, float x, float y, float height, Random r, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(color);
        branch(c, x, y, -90, height * 0.4f, height * 0.06f, 0, r, p);
    }

    private static void branch(Canvas c, float x, float y, float angle, float len, float width, int depth,
                               Random r, Paint p) {
        double a = Math.toRadians(angle);
        float x2 = x + (float) Math.cos(a) * len, y2 = y + (float) Math.sin(a) * len;
        p.setStrokeWidth(Math.max(1f, width));
        c.drawLine(x, y, x2, y2, p);
        if (depth >= 5) return;
        int kids = 2 + (depth > 1 && r.nextBoolean() ? 1 : 0);
        for (int i = 0; i < kids; i++) {
            branch(c, x2, y2, angle + between(r, -42, 42), len * between(r, 0.6f, 0.78f), width * 0.65f,
                    depth + 1, r, p);
        }
    }

    private static void pumpkin(Canvas c, float x, float y, float size, Paint p) {
        glow(c, x, y - size * 0.6f, size * 3f, 0xFFFF8C2B, 110);
        p.setShader(null);
        // Ribs: overlapping ovals.
        p.setColor(0xFFD96A1E);
        c.drawOval(x - size * 1.1f, y - size * 1.3f, x - size * 0.1f, y, p);
        c.drawOval(x + size * 0.1f, y - size * 1.3f, x + size * 1.1f, y, p);
        p.setColor(0xFFEF8A2C);
        c.drawOval(x - size * 0.6f, y - size * 1.35f, x + size * 0.6f, y, p);
        // Stem.
        p.setColor(0xFF3D5A2A);
        c.drawRect(x - size * 0.08f, y - size * 1.6f, x + size * 0.1f, y - size * 1.25f, p);
        // Glowing face.
        p.setColor(0xFFFFE28A);
        Path face = new Path();
        face.moveTo(x - size * 0.5f, y - size * 0.75f);
        face.lineTo(x - size * 0.25f, y - size * 1.0f);
        face.lineTo(x - size * 0.15f, y - size * 0.72f);
        face.close();
        face.moveTo(x + size * 0.5f, y - size * 0.75f);
        face.lineTo(x + size * 0.25f, y - size * 1.0f);
        face.lineTo(x + size * 0.15f, y - size * 0.72f);
        face.close();
        face.moveTo(x - size * 0.55f, y - size * 0.45f);
        face.quadTo(x, y - size * 0.05f, x + size * 0.55f, y - size * 0.45f);
        face.quadTo(x, y - size * 0.3f, x - size * 0.55f, y - size * 0.45f);
        face.close();
        c.drawPath(face, p);
    }

    private static void bat(Canvas c, float x, float y, float size, float tilt, Paint p) {
        c.save();
        c.rotate(tilt, x, y);
        p.setShader(null);
        p.setColor(0xFF050208);
        Path b = new Path();
        b.moveTo(x, y);
        b.quadTo(x - size * 0.5f, y - size * 0.6f, x - size * 1.6f, y - size * 0.3f);
        b.quadTo(x - size * 1.2f, y, x - size * 1.3f, y + size * 0.15f);
        b.quadTo(x - size * 0.9f, y - size * 0.05f, x - size * 0.7f, y + size * 0.25f);
        b.quadTo(x - size * 0.4f, y + size * 0.05f, x, y + size * 0.3f);
        b.quadTo(x + size * 0.4f, y + size * 0.05f, x + size * 0.7f, y + size * 0.25f);
        b.quadTo(x + size * 0.9f, y - size * 0.05f, x + size * 1.3f, y + size * 0.15f);
        b.quadTo(x + size * 1.2f, y, x + size * 1.6f, y - size * 0.3f);
        b.quadTo(x + size * 0.5f, y - size * 0.6f, x, y);
        b.close();
        c.drawPath(b, p);
        c.drawCircle(x, y + size * 0.05f, size * 0.22f, p);
        c.restore();
    }

    private static void egg(Canvas c, float x, float y, float size, int color, Random r, Paint p) {
        c.save();
        c.rotate(between(r, -18, 18), x, y);
        float l = x - size * 0.72f, t = y - size * 2f, rr = x + size * 0.72f, b = y;
        p.setShader(new RadialGradient(x - size * 0.25f, y - size * 1.3f, size * 1.6f,
                mix(color, 0xFFFFFFFF, 0.45f), mix(color, 0xFF000000, 0.25f), Shader.TileMode.CLAMP));
        c.drawOval(l, t, rr, b, p);
        p.setShader(null);
        // A band of decoration: zigzag stripe or dots.
        int deco = mix(color, 0xFF000000, 0.35f);
        p.setColor(withAlpha(deco, 200));
        float midY = y - size * between(r, 0.8f, 1.1f);
        if (r.nextBoolean()) {
            Path zig = new Path();
            int teeth = 6;
            zig.moveTo(l + size * 0.05f, midY);
            for (int i = 1; i <= teeth; i++) {
                float px = l + size * 0.05f + (rr - l - size * 0.1f) * i / teeth;
                zig.lineTo(px, midY + (i % 2 == 0 ? 0 : -size * 0.18f));
            }
            for (int i = teeth; i >= 0; i--) {
                float px = l + size * 0.05f + (rr - l - size * 0.1f) * i / teeth;
                zig.lineTo(px, midY + size * 0.14f + (i % 2 == 0 ? 0 : -size * 0.18f));
            }
            zig.close();
            c.drawPath(zig, p);
        } else {
            for (int i = 0; i < 4; i++) {
                c.drawCircle(l + size * 0.3f + i * size * 0.3f, midY + (i % 2) * size * 0.25f, size * 0.09f, p);
            }
        }
        c.restore();
    }

    private static void blossom(Canvas c, float x, float y, float size, Random r, Paint p) {
        int col = pick(r, 0xFFF4A6C1, 0xFFF7C6D9, 0xFFFBE3EC);
        p.setColor(withAlpha(col, (int) between(r, 120, 210)));
        float turn = r.nextFloat() * 72;
        for (int i = 0; i < 5; i++) {
            double a = Math.toRadians(turn + i * 72);
            c.drawCircle(x + (float) Math.cos(a) * size * 0.55f, y + (float) Math.sin(a) * size * 0.55f,
                    size * 0.5f, p);
        }
        p.setColor(withAlpha(0xFFF2D16B, 220));
        c.drawCircle(x, y, size * 0.22f, p);
    }

    // ---- helpers ----

    static float between(Random r, float lo, float hi) {
        return lo + r.nextFloat() * (hi - lo);
    }

    static int pick(Random r, int... colors) {
        return colors[r.nextInt(colors.length)];
    }

    private static float quad(float a, float b, float c, float t) {
        float u = 1 - t;
        return u * u * a + 2 * u * t * b + t * t * c;
    }

    static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    static int mix(int a, int b, float t) {
        return Color.rgb((int) (Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }
}
