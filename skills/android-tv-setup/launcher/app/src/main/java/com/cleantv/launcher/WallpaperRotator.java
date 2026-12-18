package com.cleantv.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.PorterDuff;
import android.media.ExifInterface;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Home screen background: seasonal, rotating, crossfading between two image layers.
 *
 * Where each picture comes from, first match wins (all under the launcher's own folder, so no storage
 * permission is needed: /sdcard/Android/data/com.cleantv.launcher/files/):
 *   1. wallpapers/<key>/      your photos for today: christmas, halloween, easter, summer, autumn, winter or spring,
 *                             or the everyday theme (wallpaper_everyday, e.g. cinema) in place of the season
 *   2. built-in art for <key> drawn by {@link SeasonArt}, when wallpaper_builtin is on
 *   3. wallpapers/<season>/   the season's photos also cover a holiday when built-in art is off
 *   4. wallpapers/            photos for any time of year
 *   5. wallpaper.jpg          the original single picture
 * With wallpaper_seasonal off, steps 1-3 are skipped.
 *
 * Kept light for TVs with little RAM: one picture is made at a time, at about screen size, on a
 * background thread, and the old one is freed after the fade. The timer only runs while Home is on screen.
 */
final class WallpaperRotator {

    private static final long FADE_MS = 1200;
    private static final String[] EXTENSIONS = {".jpg", ".jpeg", ".png", ".webp"};
    private static final String ART = "art:";

    private final ImageView[] layers;
    private final MotionView motion;
    private final SharedPreferences prefs;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Random random = new Random();

    private final File folder, single;
    private final long intervalMs;
    private final boolean changeOnHome, shuffle, seasonal, christmas, halloween, easter, builtin, moving;
    private final String[] extras;
    private final int extraShare;
    private final long motionSleepMs;
    private final String hemisphere, everyday;
    private final int dim, targetW, targetH;

    // Touched only on the io thread.
    /** Pictures of the current source not yet shown in this round; refilled when it runs out. */
    private final List<String> queue = new ArrayList<>();
    private File queueSource;

    // Touched only on the main thread.
    private int front;
    private boolean loading, running, everShown;
    private volatile String current;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            show(false, true);
            schedule();
        }
    };

    private final Runnable sleep = new Runnable() {
        @Override
        public void run() {
            motion.stop();
        }
    };

    WallpaperRotator(Context ctx, ImageView a, ImageView b, MotionView motion, SharedPreferences prefs) {
        this.layers = new ImageView[]{a, b};
        this.motion = motion;
        this.prefs = prefs;
        Resources r = ctx.getResources();
        File files = ctx.getExternalFilesDir(null);
        folder = files == null ? null : new File(files, r.getString(R.string.wallpaper_folder));
        single = files == null ? null : new File(files, r.getString(R.string.wallpaper_file));
        if (folder != null && !folder.isDirectory()) folder.mkdirs();
        intervalMs = r.getInteger(R.integer.wallpaper_interval_min) * 60_000L;
        changeOnHome = r.getBoolean(R.bool.wallpaper_change_on_home);
        shuffle = r.getBoolean(R.bool.wallpaper_shuffle);
        seasonal = r.getBoolean(R.bool.wallpaper_seasonal);
        christmas = r.getBoolean(R.bool.wallpaper_christmas);
        halloween = r.getBoolean(R.bool.wallpaper_halloween);
        easter = r.getBoolean(R.bool.wallpaper_easter);
        builtin = r.getBoolean(R.bool.wallpaper_builtin);
        hemisphere = r.getString(R.string.wallpaper_hemisphere);
        everyday = r.getString(R.string.wallpaper_everyday).trim().toLowerCase(Locale.ROOT);
        extras = r.getStringArray(R.array.wallpaper_extra_themes);
        extraShare = r.getInteger(R.integer.wallpaper_extra_percent);
        moving = r.getBoolean(R.bool.wallpaper_motion);
        motionSleepMs = r.getInteger(R.integer.wallpaper_motion_minutes) * 60_000L;
        dim = r.getInteger(R.integer.wallpaper_dim);
        targetW = r.getDisplayMetrics().widthPixels;
        targetH = r.getDisplayMetrics().heightPixels;
        current = prefs.getString("wallpaper", null);
        for (ImageView v : layers) v.setVisibility(View.GONE);
    }

    /** Home is on screen. The first call brings back the last picture; later ones move on if configured. */
    void onResume() {
        running = true;
        wake();
        if (!everShown) show(true, false);
        else if (changeOnHome) show(false, true);
        schedule();
    }

    /** Home left the screen: no work while an app is open. */
    void onPause() {
        running = false;
        main.removeCallbacks(tick);
        main.removeCallbacks(sleep);
        motion.stop();
    }

    /** A key was pressed on Home: let the motion run again, and restart its sleep timer. */
    void onUserActivity() {
        if (running) wake();
    }

    private void wake() {
        motion.start();
        main.removeCallbacks(sleep);
        if (motionSleepMs > 0) main.postDelayed(sleep, motionSleepMs);
    }

    void destroy() {
        onPause();
        io.shutdownNow();
    }

    private void schedule() {
        main.removeCallbacks(tick);
        if (running && intervalMs > 0) main.postDelayed(tick, intervalMs);
    }

    /** Make the next picture off the main thread and fade it in. keepCurrent: the last one, if it still applies. */
    private void show(boolean keepCurrent, boolean fade) {
        if (loading || io.isShutdown()) return;
        loading = true;
        String last = current;
        io.execute(() -> {
            String id = pick(keepCurrent ? last : null, last);
            Bitmap bmp = id == null ? null : make(id);
            main.post(() -> {
                loading = false;
                everShown = true;
                if (bmp == null) {
                    // Nothing to show at all: plain black, as before. An unreadable photo just skips a turn.
                    if (id == null) for (ImageView v : layers) clear(v);
                    return;
                }
                current = id;
                prefs.edit().putString("wallpaper", id).apply();
                swap(bmp, !id.startsWith(ART), fade);
            });
        });
    }

    // ---- choosing (io thread) ----

    /**
     * An id for the next picture: a file path, "art:<theme>:<variant>:<seed>" for built-in art, or null for none.
     * preferred is returned again when it is still valid for today, so a restart shows the same picture.
     */
    private String pick(String preferred, String last) {
        String season = null, key = null;
        if (seasonal || builtin) {
            Calendar now = Calendar.getInstance();
            String zone = TimeZone.getDefault().getID();
            season = Seasons.season(now, hemisphere, zone);
            key = seasonal ? Seasons.key(now, hemisphere, zone, christmas, halloween, easter) : season;
        }
        if (seasonal) {
            boolean holiday = !key.equals(season);
            // On ordinary days an everyday theme (cinema) can stand in for the season, if it has pictures.
            if (!holiday && !everyday.isEmpty() && !everyday.equals("season")
                    && (!scan(sub(everyday)).isEmpty() || (builtin && SeasonArt.knows(everyday)))) {
                key = everyday;
            }
            // Outside the holidays, the extra themes (space, fantasy) mix in now and then.
            boolean ordinary = !holiday && extras.length > 0;
            if (ordinary && preferred != null && isExtra(preferred)) return preferred;
            if (ordinary && random.nextInt(100) < extraShare) {
                String theme = extras[random.nextInt(extras.length)];
                if (!scan(sub(theme)).isEmpty()) return fromFolder(sub(theme), null, last);
                if (builtin && SeasonArt.knows(theme)) return art(theme, null, last);
            }
            File today = sub(key);
            if (!scan(today).isEmpty()) return fromFolder(today, preferred, last);
            if (builtin) return art(key, preferred, last);
            if (holiday && !scan(sub(season)).isEmpty()) return fromFolder(sub(season), preferred, last);
        }
        if (!scan(folder).isEmpty()) return fromFolder(folder, preferred, last);
        if (single != null && single.isFile()) return single.getPath();
        if (builtin) return art(key, preferred, last);
        return null;
    }

    /** True when an id is a picture of one of the extra themes (drawn, or from its photo folder). */
    private boolean isExtra(String id) {
        for (String t : extras) {
            if (id.startsWith(ART + t + ":")) return true;
            File dir = sub(t);
            if (dir != null && dir.equals(new File(id).getParentFile()) && new File(id).isFile()) return true;
        }
        return false;
    }

    private File sub(String name) {
        return folder == null ? null : new File(folder, name);
    }

    /** A drawn picture of theme: a different scene from the last one where possible, a fresh seed every time. */
    private String art(String theme, String preferred, String last) {
        String prefix = ART + theme + ":";
        if (preferred != null && preferred.startsWith(prefix) && preferred.split(":").length == 4) return preferred;
        int count = SeasonArt.variants(theme);
        int variant = random.nextInt(count);
        if (last != null && last.startsWith(prefix)) {
            String[] parts = last.split(":");
            if (parts.length == 4) {
                int prev = Integer.parseInt(parts[2]);
                variant = (prev + 1 + random.nextInt(count - 1)) % count;
            }
        }
        return prefix + variant + ":" + random.nextLong();
    }

    private String fromFolder(File dir, String preferred, String last) {
        List<String> all = scan(dir);
        if (!dir.equals(queueSource)) {
            queue.clear();
            queueSource = dir;
        }
        if (preferred != null) {
            File f = new File(preferred);
            if (dir.equals(f.getParentFile()) && all.contains(f.getName())) {
                queue.remove(f.getName());
                return preferred;
            }
        }
        queue.retainAll(all);
        if (queue.isEmpty()) {
            queue.addAll(all);
            if (shuffle) {
                Collections.shuffle(queue, random);
            } else if (last != null) {
                // In order: carry on after the picture shown last, also after a restart.
                int i = all.indexOf(new File(last).getName());
                if (i >= 0) Collections.rotate(queue, -(i + 1));
            }
            // Never the same picture twice in a row across rounds.
            if (queue.size() > 1 && last != null && new File(dir, queue.get(0)).getPath().equals(last)) {
                queue.add(queue.remove(0));
            }
        }
        return new File(dir, queue.remove(0)).getPath();
    }

    private static List<String> scan(File dir) {
        String[] names = dir == null ? null : dir.list((d, n) -> {
            String l = n.toLowerCase(Locale.ROOT);
            if (l.startsWith(".")) return false;
            for (String e : EXTENSIONS) if (l.endsWith(e)) return true;
            return false;
        });
        List<String> out = names == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(names));
        Collections.sort(out, String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    // ---- making the picture (io thread) ----

    private Bitmap make(String id) {
        try {
            if (id.startsWith(ART)) {
                String[] parts = id.split(":");
                return SeasonArt.render(parts[1], Integer.parseInt(parts[2]), targetW, targetH, Long.parseLong(parts[3]));
            }
            return decode(new File(id));
        } catch (OutOfMemoryError | RuntimeException e) {
            return null;
        }
    }

    /** Decode scaled down to about the screen size, upright according to the photo's EXIF orientation. */
    private Bitmap decode(File f) {
        int rotation = rotationOf(f);
        boolean sideways = rotation == 90 || rotation == 270;
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(f.getPath(), o);
        if (o.outWidth <= 0 || o.outHeight <= 0) return null;
        int w = sideways ? o.outHeight : o.outWidth, h = sideways ? o.outWidth : o.outHeight;
        o.inSampleSize = 1;
        while (w / (o.inSampleSize * 2) >= targetW && h / (o.inSampleSize * 2) >= targetH) o.inSampleSize *= 2;
        o.inJustDecodeBounds = false;
        o.inPreferredConfig = Bitmap.Config.RGB_565;
        Bitmap b = BitmapFactory.decodeFile(f.getPath(), o);
        if (b == null || rotation == 0) return b;
        Matrix m = new Matrix();
        m.postRotate(rotation);
        Bitmap r = Bitmap.createBitmap(b, 0, 0, b.getWidth(), b.getHeight(), m, true);
        if (r != b) b.recycle();
        return r;
    }

    private static int rotationOf(File f) {
        try {
            switch (new ExifInterface(f.getPath()).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                case ExifInterface.ORIENTATION_ROTATE_90: return 90;
                case ExifInterface.ORIENTATION_ROTATE_180: return 180;
                case ExifInterface.ORIENTATION_ROTATE_270: return 270;
                default: return 0;
            }
        } catch (IOException | RuntimeException e) {
            return 0;
        }
    }

    // ---- showing (main thread) ----

    /** Put the picture on the hidden layer and crossfade to it, then free the old one. */
    private void swap(Bitmap bmp, boolean photo, boolean fade) {
        ImageView old = layers[front], next = layers[1 - front];
        old.animate().cancel();
        next.animate().cancel();
        clear(next);
        next.setImageBitmap(bmp);
        // Photos get darkened so the clock stays readable; the built-in art is drawn dark already.
        if (photo) next.setColorFilter(Color.argb(dim, 0, 0, 0), PorterDuff.Mode.SRC_ATOP);
        else next.clearColorFilter();
        // Above the old layer. Both live in their own container, so this never moves them over the page.
        next.bringToFront();
        next.setVisibility(View.VISIBLE);
        motion.bringToFront();
        // Drawn scenes may move; photos stay still.
        String[] parts = photo ? null : current.split(":");
        boolean art = parts != null && parts.length == 4;
        String kind = moving && art ? SeasonArt.motion(parts[1], Integer.parseInt(parts[2])) : Motion.NONE;
        motion.setMotion(kind, art ? parts[1] : Motion.NONE, art ? Integer.parseInt(parts[2]) : 0,
                art ? Long.parseLong(parts[3]) : 0);
        if (running) wake();
        front = 1 - front;
        if (!fade || old.getVisibility() != View.VISIBLE) {
            next.setAlpha(1f);
            clear(old);
            return;
        }
        next.setAlpha(0f);
        next.animate().alpha(1f).setDuration(FADE_MS).withEndAction(() -> clear(old)).start();
    }

    /** Drop the picture. No recycle(): since Android 8 its memory is freed with the object, and recycling
     *  a bitmap the render thread may still be drawing is a crash. */
    private static void clear(ImageView v) {
        v.setImageDrawable(null);
        v.setVisibility(View.GONE);
    }
}
