package com.voloshka.visuals.render;

import net.minecraft.client.gui.DrawContext;
import com.voloshka.visuals.utils.Colors;

public final class Draw {
    /** Rounded rectangle built from spans, color is ARGB. */
    public static void rounded(DrawContext ctx, int x, int y, int w, int h, int r, int argb) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            ctx.fill(x + inset, y + i, x + w - inset, y + i + 1, argb);
            ctx.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, argb);
        }
        ctx.fill(x, y + r, x + w, y + h - r, argb);
    }

    /** Horizontal gradient that slowly shifts over time. */
    public static void gradientH(DrawContext ctx, int x, int y, int w, int h, int from, int to, int alpha) {
        double time = System.currentTimeMillis() / 900.0;
        for (int i = 0; i < w; i += 2) {
            float t = (float) (0.5 + 0.5 * Math.sin(time + i / 40.0));
            ctx.fill(x + i, y, x + Math.min(w, i + 2), y + h, Colors.argb(alpha, Colors.mix(from, to, t)));
        }
    }
}
