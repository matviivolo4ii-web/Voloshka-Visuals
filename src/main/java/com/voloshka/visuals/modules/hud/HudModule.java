package com.voloshka.visuals.modules.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.InterfaceModules;
import com.voloshka.visuals.modules.Module;
import com.voloshka.visuals.modules.Setting;
import com.voloshka.visuals.render.Draw;
import com.voloshka.visuals.utils.Colors;

public abstract class HudModule extends Module {
    /** Position as a fraction of the screen, so layouts survive resolution changes. */
    public float x, y;
    private final float defX, defY;
    private final Setting.Bool themeColor = add(new Setting.Bool("Theme color", true));
    private final Setting.Color color = add(new Setting.Color("Color", 0xFFFFFF));
    private final Setting.Num scale = add(new Setting.Num("Scale", 1f, 0.5f, 2f));
    private final Setting.Num alpha = add(new Setting.Num("Background", 0.6f, 0f, 1f));
    private final Setting.Num radius = add(new Setting.Num("Rounding", 4, 0, 10));

    protected HudModule(String name, String description, float x, float y, boolean enabled) {
        super(name, description, Category.HUD, enabled);
        this.x = this.defX = x;
        this.y = this.defY = y;
    }

    public void resetPosition() { x = defX; y = defY; }

    protected int accent() { return 0xFF000000 | (themeColor.value ? InterfaceModules.primary() : color.value); }

    protected abstract int width();
    protected abstract int height();
    protected abstract void content(DrawContext ctx);

    public int scaledWidth() { return Math.round(width() * scale.value); }
    public int scaledHeight() { return Math.round(height() * scale.value); }
    public int left(int screenW) { return Math.round(Math.max(0, Math.min(x * screenW, screenW - scaledWidth()))); }
    public int top(int screenH) { return Math.round(Math.max(0, Math.min(y * screenH, screenH - scaledHeight()))); }

    public void render(DrawContext ctx) {
        if (width() <= 0 || height() <= 0) return;
        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(left(ctx.getScaledWindowWidth()), top(ctx.getScaledWindowHeight()), 0);
        ms.scale(scale.value, scale.value, 1);
        Draw.rounded(ctx, 0, 0, width(), height(), (int) radius.value, Colors.argb((int) (255 * alpha.value), 0x0F0D17));
        content(ctx);
        ms.pop();
    }
}
