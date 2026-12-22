package com.voloshka.visuals.modules.hud;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;

public final class TextHud extends HudModule {
    private final Supplier<List<String>> lines;

    TextHud(String name, String description, float x, float y, boolean enabled, Supplier<List<String>> lines) {
        super(name, description, x, y, enabled);
        this.lines = lines;
    }

    private List<String> safeLines() { return mc.player == null ? List.of() : lines.get(); }

    @Override
    protected int width() {
        int w = 0;
        for (String s : safeLines()) w = Math.max(w, mc.textRenderer.getWidth(s));
        return w == 0 ? 0 : w + 10;
    }

    @Override
    protected int height() {
        int n = safeLines().size();
        return n == 0 ? 0 : n * 11 + 5;
    }

    @Override
    protected void content(DrawContext ctx) {
        int y = 4;
        for (String s : safeLines()) {
            ctx.drawTextWithShadow(mc.textRenderer, s, 5, y, accent());
            y += 11;
        }
    }
}
