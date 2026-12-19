package dev.sobervisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

/** Ported from SoberClient's Animated Typing (GPL-3.0, Copyright (C) 2026 Violet). */
public final class AnimatedTyping {
    public static boolean applies() {
        return Modules.TYPING.on && Minecraft.getInstance().screen instanceof ChatScreen;
    }

    public static long[] track(String last, String now, long[] times) {
        if (now == null) return new long[0];
        if (last == null || times == null || times.length != last.length()) return new long[now.length()];
        if (last.equals(now)) return times;
        int max = Math.min(last.length(), now.length()), prefix = 0, suffix = 0;
        while (prefix < max && last.charAt(prefix) == now.charAt(prefix)) prefix++;
        while (suffix < max - prefix && last.charAt(last.length() - 1 - suffix) == now.charAt(now.length() - 1 - suffix)) suffix++;
        long[] out = new long[now.length()];
        System.arraycopy(times, 0, out, 0, prefix);
        System.arraycopy(times, last.length() - suffix, out, now.length() - suffix, suffix);
        int inserted = now.length() - suffix - prefix;
        long stamp = System.currentTimeMillis();
        long step = inserted > 1 ? Math.max(4, Math.min(18, 360 / inserted)) : 0L;
        for (int i = 0; i < inserted; i++) out[prefix + i] = stamp + i * step;
        return out;
    }

    public static int length(FormattedCharSequence text) {
        int[] n = {0};
        text.accept((i, style, cp) -> { n[0] += Character.charCount(cp); return true; });
        return n[0];
    }

    public static void draw(GuiGraphicsExtractor g, Font font, FormattedCharSequence text, int x, int y, int color,
                            boolean shadow, long[] times, int start) {
        long now = System.currentTimeMillis();
        float duration = Modules.TYPING.options[0].number();
        float rise = Modules.TYPING.options[1].number();
        float[] cursor = {x};
        int[] index = {start};
        text.accept((i, style, cp) -> {
            FormattedCharSequence glyph = FormattedCharSequence.codepoint(cp, style);
            int width = font.width(glyph);
            int at = index[0];
            index[0] += Character.charCount(cp);
            long stamp = at >= 0 && at < times.length ? times[at] : 0L;
            float progress = stamp == 0L ? 1.0F : Math.max(0.0F, Math.min(1.0F, (now - stamp) / duration));
            if (progress >= 1.0F) {
                g.text(font, glyph, Math.round(cursor[0]), y, color, shadow);
            } else if (progress > 0.0F) {
                float eased = 1.0F - (1.0F - progress) * (1.0F - progress) * (1.0F - progress);
                int alpha = Math.round((color >>> 24) * eased);
                if (alpha > 3) {
                    g.text(font, glyph, Math.round(cursor[0]), Math.round(y + rise * (1.0F - eased)), alpha << 24 | color & 0xFFFFFF, shadow);
                }
            }
            cursor[0] += width;
            return true;
        });
    }
}
