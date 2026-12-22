package com.voloshka.visuals.notification;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import com.voloshka.visuals.modules.InterfaceModules;
import com.voloshka.visuals.render.Draw;

public final class Notifications {
    private static final long LIFE = 2500;
    private static final List<Entry> entries = new ArrayList<>();

    private record Entry(String title, String text, boolean positive, long created) {}

    public static void push(String title, String text, boolean positive) {
        if (InterfaceModules.notifications == null || !InterfaceModules.notifications.isEnabled()) return;
        entries.add(new Entry(title, text, positive, System.currentTimeMillis()));
        if (entries.size() > 5) entries.remove(0);
    }

    public static void render(DrawContext ctx) {
        long now = System.currentTimeMillis();
        entries.removeIf(e -> now - e.created > LIFE);
        MinecraftClient mc = MinecraftClient.getInstance();
        int w = 150, h = 30;
        int y = ctx.getScaledWindowHeight() - h - 6;
        for (int i = entries.size() - 1; i >= 0; i--, y -= h + 4) {
            Entry e = entries.get(i);
            long age = now - e.created;
            float in = Math.min(1f, age / 200f), out = Math.min(1f, (LIFE - age) / 200f);
            float t = Math.min(in, out);
            int x = ctx.getScaledWindowWidth() - (int) ((w + 6) * (1f - (1f - t) * (1f - t)));
            Draw.rounded(ctx, x, y, w, h, 6, 0xE0121018);
            ctx.drawTextWithShadow(mc.textRenderer, e.positive ? "✔" : "✖", x + 7, y + 10,
                    0xFF000000 | InterfaceModules.primary());
            ctx.drawTextWithShadow(mc.textRenderer, e.title, x + 20, y + 5, 0xFFFFFFFF);
            ctx.drawTextWithShadow(mc.textRenderer, e.text, x + 20, y + 16, 0xFFA8A4B8);
            Draw.gradientH(ctx, x + 6, y + h - 3, (int) ((w - 12) * (1f - age / (float) LIFE)), 2,
                    InterfaceModules.primary(), InterfaceModules.secondary(), 255);
        }
    }
}
