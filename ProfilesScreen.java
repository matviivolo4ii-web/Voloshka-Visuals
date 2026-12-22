package com.voloshka.visuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import com.voloshka.visuals.config.ConfigManager;

public final class ProfilesScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget name;

    public ProfilesScreen(Screen parent) {
        super(Text.literal("Profiles"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 110, y = 40;
        name = addDrawableChild(new TextFieldWidget(textRenderer, x, y, 220, 18, Text.literal("Profile name")));
        name.setMaxLength(24);
        button("Create", x, y + 22, 70, () -> ConfigManager.create(name.getText().trim()));
        button("Rename", x + 75, y + 22, 70, () -> ConfigManager.rename(name.getText().trim()));
        button("Back", x + 150, y + 22, 70, this::close);
        y += 52;
        for (String profile : ConfigManager.list()) {
            if (y > height - 24) break;
            String label = (profile.equals(ConfigManager.current()) ? "● " : "") + profile;
            button(label, x, y, 170, () -> {
                ConfigManager.save();
                ConfigManager.load(profile);
            });
            button("Delete", x + 175, y, 45, () -> ConfigManager.delete(profile));
            y += 22;
        }
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run();
            if (client.currentScreen == this) clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Profiles (names: A-Z, 0-9, _ -)", width / 2, 20, 0xFFFFFFFF);
    }

    @Override public void close() { client.setScreen(parent); }
}
