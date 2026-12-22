package com.voloshka.visuals.modules.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import com.voloshka.visuals.render.Draw;

public final class KeystrokesHud extends HudModule {
    KeystrokesHud() { super("Keystrokes", "WASD, space and mouse buttons", 0.01f, 0.55f, false); }

    @Override protected int width() { return 66; }
    @Override protected int height() { return 78; }

    @Override
    protected void content(DrawContext ctx) {
        key(ctx, "W", mc.options.forwardKey, 23, 3, 20);
        key(ctx, "A", mc.options.leftKey, 2, 22, 20);
        key(ctx, "S", mc.options.backKey, 23, 22, 20);
        key(ctx, "D", mc.options.rightKey, 44, 22, 20);
        key(ctx, "LMB", mc.options.attackKey, 2, 41, 30);
        key(ctx, "RMB", mc.options.useKey, 34, 41, 30);
        key(ctx, "SPACE", mc.options.jumpKey, 2, 59, 62);
    }

    private void key(DrawContext ctx, String label, KeyBinding bind, int x, int y, int w) {
        boolean down = bind.isPressed();
        Draw.rounded(ctx, x, y, w, 17, 3, down ? accent() : 0x80302C40);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + 5, down ? 0xFF101010 : 0xFFFFFFFF);
    }
}
