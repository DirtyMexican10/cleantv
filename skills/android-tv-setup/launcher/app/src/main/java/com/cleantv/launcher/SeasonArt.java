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
 * Built-in seasonal backgrounds, drawn in code: no image files, no network.
 *
 * Every picture is dark on purpose, so the white clock and the tiles stay readable, and each seed
 * gives a different arrangement, so rotation has something to rotate through. Drawn at half the
 * screen size (smooth gradients scale up cleanly) to keep memory low.
 */
final class SeasonArt {

    private SeasonArt() {
    }

    static Bitmap render(String key, int screenW, int screenH, long seed) {
        int w = Math.max(640, screenW / 2), h = Math.max(360, screenH / 2);
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Random r = new Random(seed);
        switch (key) {
            case Seasons.SUMMER: summer(c, w, h, r); break;
            case Seasons.AUTUMN: autumn(c, w, h, r); break;
            case Seasons.WINTER: winter(c, w, h, r); break;
            case Seasons.SPRING: spring(c, w, h, r); break;
            case Seasons.HALLOWEEN: halloween(c, w, h, r); break;
            case Seasons.EASTER: easter(c, w, h, r); break;
            default: christmas(c, w, h, r);
        }
        // Keep the top-left, where the greeting and clock sit, the darkest part of the picture.
        Paint shade = new Paint();
        shade.setShader(new RadialGradient(0, 0, w * 0.55f,
                Color.argb(150, 0, 0, 0), Color.TRANSPARENT, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, shade);
        return b;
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

    // ---- shapes ----

    private static void sky(Canvas c, int w, float h, int top, int middle, int bottom) {
        Paint p = new Paint();
        p.setShader(new LinearGradient(0, 0, 0, h, new int[]{top, middle, bottom},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
    }

    private static void glow(Canvas c, float x, float y, float radius, int color, int alpha) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(x, y, Math.max(1f, radius),
                new int[]{withAlpha(color, alpha), withAlpha(color, alpha / 3), Color.TRANSPARENT},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, radius, p);
    }

    private static void stars(Canvas c, int w, float h, Random r, int n, int color,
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

    private static float between(Random r, float lo, float hi) {
        return lo + r.nextFloat() * (hi - lo);
    }

    private static int pick(Random r, int... colors) {
        return colors[r.nextInt(colors.length)];
    }

    private static float quad(float a, float b, float c, float t) {
        float u = 1 - t;
        return u * u * a + 2 * u * t * b + t * t * c;
    }

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    private static int mix(int a, int b, float t) {
        return Color.rgb((int) (Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }
}
