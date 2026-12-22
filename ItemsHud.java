package com.voloshka.visuals.modules.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

/** Armor (4 slots) or main inventory (27 slots). */
public final class ItemsHud extends HudModule {
    private final boolean armor;

    ItemsHud(String name, String description, float x, float y, boolean armor) {
        super(name, description, x, y, false);
        this.armor = armor;
    }

    @Override protected int width() { return armor ? 4 * 18 + 6 : 9 * 18 + 6; }
    @Override protected int height() { return armor ? 24 : 3 * 18 + 6; }

    @Override
    protected void content(DrawContext ctx) {
        if (mc.player == null) return;
        int count = armor ? 4 : 27;
        for (int i = 0; i < count; i++) {
            ItemStack stack = armor ? mc.player.getInventory().getArmorStack(3 - i) : mc.player.getInventory().getStack(i + 9);
            int x = 4 + (armor ? i : i % 9) * 18, y = 4 + (armor ? 0 : i / 9) * 18;
            ctx.drawItem(stack, x, y);
            ctx.drawStackOverlay(mc.textRenderer, stack, x, y);
        }
    }
}
