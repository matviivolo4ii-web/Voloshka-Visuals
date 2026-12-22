package com.voloshka.visuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import com.voloshka.visuals.config.ConfigManager;
import com.voloshka.visuals.modules.InterfaceModules;
import com.voloshka.visuals.modules.Module;
import com.voloshka.visuals.modules.ModuleManager;
import com.voloshka.visuals.modules.hud.HudModule;
import com.voloshka.visuals.utils.Colors;

public final class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudModule dragged;
    private double grabX, grabY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Editor"));
        this.parent = parent;
    }

    @Override public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag to move · scroll to scale · right-click for settings",
                width / 2, height / 2, 0xFFFFFFFF);
        for (Module m : ModuleManager.ALL) {
            if (m instanceof HudModule h && m.isEnabled()) {
                h.render(ctx);
                ctx.drawBorder(h.left(width) - 1, h.top(height) - 1, Math.max(20, h.scaledWidth()) + 2,
                        Math.max(10, h.scaledHeight()) + 2, Colors.argb(h == at(mx, my) ? 255 : 90, InterfaceModules.primary()));
            }
        }
    }

    private HudModule at(double mx, double my) {
        HudModule found = null;
        for (Module m : ModuleManager.ALL) {
            if (m instanceof HudModule h && m.isEnabled()) {
                int x = h.left(width), y = h.top(height);
                if (mx >= x && my >= y && mx < x + Math.max(20, h.scaledWidth()) && my < y + Math.max(10, h.scaledHeight())) found = h;
            }
        }
        return found;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        HudModule h = at(mx, my);
        if (h == null) return false;
        if (button == 1) {
            ClickGuiScreen gui = new ClickGuiScreen(this, h.category);
            gui.focus(h);
            client.setScreen(gui);
        } else {
            dragged = h;
            grabX = mx - h.left(width);
            grabY = my - h.top(height);
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragged == null) return false;
        dragged.x = (float) (Math.max(0, Math.min(mx - grabX, width - dragged.scaledWidth())) / width);
        dragged.y = (float) (Math.max(0, Math.min(my - grabY, height - dragged.scaledHeight())) / height);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (dragged != null) ConfigManager.save();
        dragged = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        HudModule h = at(mx, my);
        if (h == null) return false;
        for (var s : h.settings) {
            if (s.name.equals("Scale") && s instanceof com.voloshka.visuals.modules.Setting.Num n) n.set(n.value + (float) vertical * 0.05f);
        }
        ConfigManager.markDirty();
        return true;
    }

    @Override public void close() { client.setScreen(parent); }
}
