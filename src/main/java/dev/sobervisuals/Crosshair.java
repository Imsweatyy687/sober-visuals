package dev.sobervisuals;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Crosshair shapes ported from SoberClient's CrosshairRenderer (GPL-3.0, Copyright (C) 2026 Violet). */
public final class Crosshair {
    private static final float[][] BOTTLE_LINES = {
        {-0.18F, -1.16F, 0.18F, -1.16F}, {0.18F, -1.16F, 0.18F, -1.0F}, {0.18F, -1.0F, -0.18F, -1.0F}, {-0.18F, -1.0F, -0.18F, -1.16F},
        {-0.14F, -1.0F, -0.14F, -0.72F}, {0.14F, -1.0F, 0.14F, -0.72F}, {-0.14F, -0.72F, -0.3F, -0.62F}, {-0.3F, -0.62F, -0.42F, -0.45F},
        {0.14F, -0.72F, 0.3F, -0.62F}, {0.3F, -0.62F, 0.42F, -0.45F}, {-0.42F, -0.45F, -0.42F, 0.75F}, {0.42F, -0.45F, 0.42F, 0.75F},
        {-0.42F, 0.75F, -0.3F, 0.88F}, {-0.3F, 0.88F, 0.3F, 0.88F}, {0.3F, 0.88F, 0.42F, 0.75F}, {0.0F, 0.88F, 0.0F, 0.98F}};
    private static final float[][] BOTTLE_LABEL = {
        {-0.27F, -0.28F, 0.27F, -0.28F}, {0.27F, -0.28F, 0.27F, 0.28F}, {0.27F, 0.28F, -0.27F, 0.28F}, {-0.27F, 0.28F, -0.27F, -0.28F}};
    private static final Map<String, float[]> CACHE = new HashMap<>();
    private static final Map<String, Integer> SIZES = new HashMap<>();

    public static void draw(GuiGraphicsExtractor g) {
        Modules.Module m = Modules.CROSSHAIR;
        String style = m.options[0].value();
        float size = Float.parseFloat(m.options[1].value());
        float thick = Float.parseFloat(m.options[2].value());
        float gap = Float.parseFloat(m.options[3].value());
        String key = style + "|" + size + "|" + thick + "|" + gap;
        float[] mask = CACHE.get(key);
        if (mask == null) {
            mask = build(style, size, thick, gap);
            if (CACHE.size() > 40) { CACHE.clear(); SIZES.clear(); }
            CACHE.put(key, mask);
        }
        int n = SIZES.get(key);
        int x0 = g.guiWidth() / 2 - n / 2, y0 = g.guiHeight() / 2 - n / 2;
        int rgb = color(m.options[4].value());
        float opacity = Integer.parseInt(m.options[5].value()) / 100.0F;
        boolean outline = m.options[6].value().equals("On");
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                float a = mask[y * n + x];
                if (outline && a < 0.5F) {
                    float near = 0;
                    for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                        int xx = x + dx, yy = y + dy;
                        if (xx >= 0 && yy >= 0 && xx < n && yy < n) near = Math.max(near, mask[yy * n + xx]);
                    }
                    int oa = Math.round(near * 0.75F * opacity * (1 - a) * 255);
                    if (oa > 6) g.fill(x0 + x, y0 + y, x0 + x + 1, y0 + y + 1, oa << 24);
                }
                int alpha = Math.round(a * opacity * 255);
                if (alpha > 6) g.fill(x0 + x, y0 + y, x0 + x + 1, y0 + y + 1, alpha << 24 | rgb);
            }
        }
    }

    private static int color(String name) {
        if (name.equals("Rainbow")) {
            return java.awt.Color.HSBtoRGB((float) (System.currentTimeMillis() % 6000 / 6000.0), 0.75F, 1.0F) & 0xFFFFFF;
        }
        for (int i = 0; i < Modules.COLOR_NAMES.length; i++) if (Modules.COLOR_NAMES[i].equals(name)) return Modules.RGB_VALUES[i];
        return 0xFFFFFF;
    }

    private static float[] build(String style, float size, float thick, float gap) {
        String key = style + "|" + size + "|" + thick + "|" + gap;
        String image = switch (style) {
            case "Orbit" -> "orbit"; case "Diamond" -> "diamond"; case "Chevron" -> "chevron"; case "Triad" -> "triad";
            case "Corners" -> "corners"; case "Micro Dot" -> "microdot"; case "Thin Plus" -> "plus"; case "Tee" -> "tee";
            default -> null;
        };
        if (image != null) {
            int n = Math.max(5, Math.round(size * 2.8F));
            float[] out = new float[n * n];
            try (var in = Crosshair.class.getResourceAsStream("/assets/sobervisuals/crosshair/" + image + ".png")) {
                BufferedImage img = ImageIO.read(in);
                for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
                    float sum = 0; int count = 0;
                    int x1 = x * 64 / n, x2 = Math.max(x1 + 1, (x + 1) * 64 / n), y1 = y * 64 / n, y2 = Math.max(y1 + 1, (y + 1) * 64 / n);
                    for (int yy = y1; yy < y2; yy++) for (int xx = x1; xx < x2; xx++) { sum += (img.getRGB(xx, yy) >>> 24) / 255.0F; count++; }
                    out[y * n + x] = Math.min(1.0F, sum / count * 2.2F);
                }
            } catch (Exception e) {
                System.err.println("Sober Visuals crosshair image failed: " + e);
            }
            SIZES.put(key, n);
            return out;
        }
        float extent = switch (style) {
            case "Sober Bottle" -> size * 1.6F * 1.16F + thick + 3.0F;
            case "Dot" -> 0.6F + size * 0.22F + thick * 0.5F;
            case "Cross", "SoberClient Y" -> gap + size + thick;
            case "Ring", "Wave" -> size * 0.8F + gap * 0.5F + size * 0.12F + thick;
            case "Island Sun" -> thick * 1.2F + 1.5F + gap + size * 0.6F + thick;
            default -> gap + size * 0.7F + thick;
        };
        int n = 2 * ((int) Math.ceil(extent) + 2) + 1;
        float[] out = new float[n * n];
        float half = n / 2.0F;
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
            int hit = 0;
            for (int sy = 0; sy < 4; sy++) for (int sx = 0; sx < 4; sx++) {
                float px = x + (sx + 0.5F) / 4.0F - half, py = y + (sy + 0.5F) / 4.0F - half;
                if (distance(style, px, py, size, thick, gap) <= 0.0F) hit++;
            }
            out[y * n + x] = hit / 16.0F;
        }
        SIZES.put(key, n);
        return out;
    }

    private static float capsule(float px, float py, float ax, float ay, float bx, float by, float r) {
        float dx = bx - ax, dy = by - ay;
        float t = Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy) / Math.max(1.0E-6F, dx * dx + dy * dy)));
        float cx = ax + dx * t - px, cy = ay + dy * t - py;
        return (float) Math.sqrt(cx * cx + cy * cy) - r;
    }

    private static float ray(float px, float py, double angle, float from, float to, float r) {
        float c = (float) Math.cos(angle), s = (float) Math.sin(angle);
        return capsule(px, py, c * from, s * from, c * to, s * to, r);
    }

    private static float distance(String style, float x, float y, float size, float thick, float gap) {
        float d = (float) Math.sqrt(x * x + y * y);
        float r = thick / 2.0F, dot = Math.max(0.9F, thick * 0.75F);
        switch (style) {
            case "Sober Bottle" -> {
                float sc = size * 1.6F, best = d - dot * 0.85F;
                for (float[] l : BOTTLE_LINES) best = Math.min(best, capsule(x, y, l[0] * sc, l[1] * sc, l[2] * sc, l[3] * sc, r));
                for (float[] l : BOTTLE_LABEL) best = Math.min(best, capsule(x, y, l[0] * sc, l[1] * sc, l[2] * sc, l[3] * sc, r * 0.8F));
                float cy = 1.04F * sc, cr = Math.max(r * 1.4F, 0.07F * sc);
                return Math.min(best, (float) Math.sqrt(x * x + (y - cy) * (y - cy)) - cr);
            }
            case "Dot" -> { return d - (0.6F + size * 0.22F + thick * 0.5F); }
            case "Cross" -> {
                float best = Float.MAX_VALUE;
                for (int i = 0; i < 4; i++) best = Math.min(best, ray(x, y, i * Math.PI / 2, gap + r, gap + size, r));
                return best;
            }
            case "Ring" -> { float rad = size * 0.8F + gap * 0.5F; return Math.min(Math.abs(d - rad) - r, d - dot); }
            case "Island Sun" -> {
                float core = thick * 1.2F + 1.0F, best = d - core, from = core + 1.5F + gap, to = from + size * 0.6F;
                for (int i = 0; i < 8; i++) best = Math.min(best, ray(x, y, i * Math.PI / 4 - Math.PI / 2, from, to, r * 0.9F));
                return best;
            }
            case "Wave" -> {
                float rad = size * 0.8F + gap * 0.5F;
                float wave = rad + Math.max(0.8F, size * 0.12F) * (float) Math.sin(Math.atan2(y, x) * 8.0);
                return Math.min(Math.abs(d - wave) - r, d - dot);
            }
            case "SoberClient Y" -> {
                float best = d - dot;
                for (double a : new double[] {Math.PI / 2, Math.toRadians(210), Math.toRadians(330)}) best = Math.min(best, ray(x, y, a, gap + r + 1.0F, gap + size, r));
                return best;
            }
            case "Brackets" -> {
                float k = gap + size * 0.7F, arm = Math.max(2.0F, size * 0.45F), best = d - dot;
                for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2) {
                    float cx = sx * k, cy = sy * k;
                    best = Math.min(best, capsule(x, y, cx, cy, cx - sx * arm, cy, r));
                    best = Math.min(best, capsule(x, y, cx, cy, cx, cy - sy * arm, r));
                }
                return best;
            }
            default -> { return d - dot; }
        }
    }
}
