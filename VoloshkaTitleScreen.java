package com.voloshka.visuals.gui;

import java.util.Random;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import com.voloshka.visuals.animation.Anim;
import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.InterfaceModules;
import com.voloshka.visuals.render.Draw;
import com.voloshka.visuals.utils.Colors;

public final class VoloshkaTitleScreen extends Screen {
    private static final Identifier LOGO = Identifier.of("voloshka", "textures/gui/logo.png");
    private static final String[] LABELS = {"Singleplayer", "Multiplayer", "Settings", "Visuals", "Cosmetics", "Exit"};
    private final Anim[] hover = new Anim[LABELS.length];
    private final Anim intro = new Anim(0);
    private final float[][] particles = new float[70][3];

    public VoloshkaTitleScreen() {
        super(Text.literal("Voloshka Visuals"));
        Random r = new Random();
        for (float[] p : particles) { p[0] = r.nextFloat(); p[1] = r.nextFloat(); p[2] = 0.3f + r.nextFloat(); }
        for (int i = 0; i < hover.length; i++) hover[i] = new Anim(0);
    }

    @Override public boolean shouldCloseOnEsc() { return false; }

    private int buttonY(int i) { return Math.max(70, height / 2 - 55) + i * Math.min(24, (height - 85) / 6); }
    private int buttonH() { return Math.min(24, (height - 85) / 6) - 3; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float t = intro.to(1, 4);
        renderPanoramaBackground(ctx, delta);
        ctx.fillGradient(0, 0, width, height, 0x60100A24, 0xD0050409);
        double time = System.currentTimeMillis() / 1000.0;
        for (float[] p : particles) {
            double fy = p[1] - time * 0.02 * p[2];
            int x = (int) (p[0] * width + Math.sin(time * p[2] + p[1] * 9) * 8);
            int y = (int) ((fy - Math.floor(fy)) * height);
            ctx.fill(x, y, x + 2, y + 2, Colors.argb((int) (150 * t), InterfaceModules.secondary()));
        }
        int lw = Math.min(256, width - 20), lh = lw / 4;
        int ly = Math.max(4, buttonY(0) - lh - 8);
        ctx.drawTexture(RenderLayer::getGuiTextured, LOGO, (width - lw) / 2, ly, 0, 0, lw, lh, lw, lh);

        for (int i = 0; i < LABELS.length; i++) {
            int y = buttonY(i) + (int) ((1 - t) * (20 + i * 8));
            boolean over = over(mx, my, i);
            float h = hover[i].to(over ? 1 : 0, 14);
            int w = 180 + (int) (12 * h), x = (width - w) / 2;
            Draw.rounded(ctx, x, y, w, buttonH(), 7, Colors.argb((int) ((150 + 70 * h) * t),
                    Colors.mix(0x171424, InterfaceModules.primary(), h * 0.7f)));
            if (h > 0.01f) Draw.gradientH(ctx, x + 8, y + buttonH() - 2, w - 16, 1,
                    InterfaceModules.primary(), InterfaceModules.secondary(), (int) (255 * h));
            ctx.drawCenteredTextWithShadow(textRenderer, LABELS[i], width / 2, y + (buttonH() - 8) / 2, 0xFFFFFFFF);
        }
        ctx.drawTextWithShadow(textRenderer, "Voloshka Visuals 1.1.0 · Minecraft 1.21.4", 4, height - 11, 0xFFA8A4B8);
    }

    private boolean over(double mx, double my, int i) {
        return Math.abs(mx - width / 2.0) < 90 && my >= buttonY(i) && my < buttonY(i) + buttonH();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        for (int i = 0; i < LABELS.length; i++) {
            if (!over(mx, my, i)) continue;
            switch (i) {
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new OptionsScreen(this, client.options));
                case 3 -> client.setScreen(new ClickGuiScreen(this, Category.VISUALS));
                case 4 -> client.setScreen(new ClickGuiScreen(this, Category.COSMETICS));
                default -> client.scheduleStop();
            }
            return true;
        }
        return false;
    }
}
