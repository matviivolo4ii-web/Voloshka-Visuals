package com.voloshka.visuals.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import com.voloshka.visuals.animation.Anim;
import com.voloshka.visuals.config.ConfigManager;
import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.InterfaceModules;
import com.voloshka.visuals.modules.Module;
import com.voloshka.visuals.modules.ModuleManager;
import com.voloshka.visuals.modules.Setting;
import com.voloshka.visuals.notification.Notifications;
import com.voloshka.visuals.render.Draw;
import com.voloshka.visuals.utils.Colors;

public final class ClickGuiScreen extends Screen {
    private record Hit(int x, int y, int w, int h, Click action) {
        boolean contains(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }
    private interface Click { void run(double mx, int button); }
    private interface Drag { void to(double mx); }

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private final Map<Module, Anim> expandAnim = new HashMap<>(), toggleAnim = new HashMap<>();
    private final Anim open = new Anim(0);
    private final Anim scrollAnim = new Anim(0), tabAnim = new Anim(0), pageAnim = new Anim(0);
    private Category category;
    private Module expanded, binding;
    private Setting.Color hexTarget;
    private String hex = "", search = "";
    private Drag drag;
    private boolean closing;
    private float scroll, maxScroll;
    private int clipTop, clipBottom;

    public ClickGuiScreen(Screen parent, Category category) {
        super(Text.literal("Voloshka Visuals"));
        this.parent = parent;
        this.category = category;
    }

    public void focus(Module module) { category = module.category; expanded = module; }

    @Override public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float t = open.to(closing ? 0 : 1, 16);
        if (closing && t < 0.03f) {
            client.setScreen(parent);
            return;
        }
        if (client.world == null) renderPanoramaBackground(ctx, delta); else applyBlur();
        ctx.fill(0, 0, width, height, Colors.argb((int) (110 * t), 0x07060C));
        hits.clear();

        int w = Math.min(460, width - 12), h = Math.min(290, height - 12);
        int x = (width - w) / 2, y = (height - h) / 2 + (int) ((1 - t) * 24);
        int accent = InterfaceModules.primary();
        Draw.rounded(ctx, x, y, w, h, 10, 0xD8121019);
        Draw.gradientH(ctx, x + 10, y, w - 20, 2, accent, InterfaceModules.secondary(), 255);
        ctx.drawTextWithShadow(textRenderer, "✿ Voloshka", x + 10, y + 11, Colors.argb(255, accent));

        int cy = y + 34;
        // the highlight slides between categories
        float tab = tabAnim.to(category.ordinal() * 23, 18);
        if (search.isEmpty()) Draw.rounded(ctx, x + 6, cy + (int) tab, 84, 20, 5, Colors.argb(90, accent));
        for (Category c : Category.values()) {
            boolean selected = c == category && search.isEmpty();
            if (!selected && inside(mx, my, x + 6, cy, 84, 20)) Draw.rounded(ctx, x + 6, cy, 84, 20, 5, 0x30FFFFFF);
            ctx.drawTextWithShadow(textRenderer, c.title, x + 14, cy + 6, selected ? 0xFFFFFFFF : 0xFFA8A4B8);
            hit(x + 6, cy, 84, 20, (a, b) -> {
                if (category != c) pageAnim.set(0);
                category = c;
                search = "";
                scroll = 0;
                scrollAnim.set(0);
            });
            cy += 23;
        }

        int left = x + 98, listW = w - 106;
        Draw.rounded(ctx, left, y + 7, listW, 18, 5, 0x50000000);
        ctx.drawTextWithShadow(textRenderer, search.isEmpty() ? "Type to search..." : search + "_", left + 6, y + 12,
                search.isEmpty() ? 0xFF6E6A80 : 0xFFFFFFFF);

        clipTop = y + 30;
        clipBottom = y + h - 6;
        if (category == Category.SETTINGS && search.isEmpty()) clipTop += 24;
        if (category == Category.HUD && search.isEmpty()) clipTop += 24;
        if (category == Category.SETTINGS && search.isEmpty()) {
            button(ctx, mx, my, left, y + 30, 90, "Profiles", () -> client.setScreen(new ProfilesScreen(this)));
            button(ctx, mx, my, left + 96, y + 30, 90, "Reset all", ConfigManager::resetAll);
            button(ctx, mx, my, left + 192, y + 30, 70, "Save", () -> {
                ConfigManager.save();
                Notifications.push("Configuration Saved", ConfigManager.current(), true);
            });
        }
        if (category == Category.HUD && search.isEmpty()) {
            button(ctx, mx, my, left, y + 30, 110, "HUD Editor", () -> {
                if (client.world != null) client.setScreen(new HudEditorScreen(this));
                else Notifications.push("HUD Editor", "Join a world first", false);
            });
        }

        ctx.enableScissor(left, clipTop, left + listW, clipBottom);
        int my0 = clipTop - (int) scrollAnim.to(scroll, 18), ry = my0;
        int slide = (int) ((1 - pageAnim.to(1, 12)) * 18);
        String q = search.toLowerCase(Locale.ROOT);
        for (Module m : ModuleManager.ALL) {
            boolean match = q.isEmpty() ? m.category == category
                    : (m.name + " " + m.description).toLowerCase(Locale.ROOT).contains(q);
            if (match) ry = moduleCard(ctx, mx, my, m, left + slide, ry, listW) + 4;
        }
        ctx.disableScissor();
        maxScroll = Math.max(0, ry - my0 - (clipBottom - clipTop));
        scroll = Math.min(scroll, maxScroll);
    }

    private int moduleCard(DrawContext ctx, int mx, int my, Module m, int x, int y, int w) {
        int full = 4 + 18;
        for (Setting s : m.settings) full += s instanceof Setting.Color ? 18 * 4 : 18;
        float e = expandAnim.computeIfAbsent(m, k -> new Anim(0)).to(m == expanded ? 1 : 0, 14);
        int h = 30 + (int) (full * e);
        boolean hover = inside(mx, my, x, y, w, 30) && my >= clipTop && my < clipBottom;
        Draw.rounded(ctx, x, y, w, h, 6, hover ? 0x60383250 : 0x50201D2E);
        ctx.drawTextWithShadow(textRenderer, m.name, x + 8, y + 5, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.description, w - 46), x + 8, y + 17, 0xFF807C92);
        clippedHit(x, y, w, 30, (a, b) -> expanded = expanded == m ? null : m);

        float on = toggleAnim.computeIfAbsent(m, k -> new Anim(m.isEnabled() ? 1 : 0)).to(m.isEnabled() ? 1 : 0, 18);
        int tx = x + w - 34, ty = y + 9;
        Draw.rounded(ctx, tx, ty, 24, 12, 6, Colors.argb(255, Colors.mix(0x3A3748, InterfaceModules.primary(), on)));
        Draw.rounded(ctx, tx + 1 + (int) (12 * on), ty + 1, 10, 10, 5, 0xFFFFFFFF);
        clippedHit(tx, ty - 3, 24, 18, (a, b) -> m.toggle());

        if (e <= 0.01f) return y + h;
        ctx.enableScissor(x, y + 30, x + w, y + h);
        int ry = y + 32;
        for (Setting s : m.settings) ry = settingRow(ctx, s, x + 8, ry, w - 16);
        String key = binding == m ? "press a key..." : m.key < 0 ? "none"
                : InputUtil.fromKeyCode(m.key, 0).getLocalizedText().getString();
        ctx.drawTextWithShadow(textRenderer, "Keybind: " + key, x + 8, ry + 4, 0xFFA8A4B8);
        if (m == expanded) clippedHit(x + 8, ry, w - 16, 16, (a, b) -> binding = m);
        ctx.disableScissor();
        return y + h;
    }

    private int settingRow(DrawContext ctx, Setting s, int x, int y, int w) {
        ctx.drawTextWithShadow(textRenderer, s.name, x, y + 5, 0xFFD0CDDD);
        int cx = x + w / 2, cw = w / 2;
        if (s instanceof Setting.Bool b) {
            Draw.rounded(ctx, x + w - 12, y + 3, 12, 12, 3,
                    b.value ? Colors.argb(255, InterfaceModules.primary()) : 0xFF3A3748);
            clippedHit(cx, y, cw, 18, (a, c) -> { b.value = !b.value; ConfigManager.markDirty(); });
        } else if (s instanceof Setting.Mode mode) {
            String label = "< " + mode.value + " >";
            ctx.drawTextWithShadow(textRenderer, label, x + w - textRenderer.getWidth(label), y + 5, 0xFFFFFFFF);
            clippedHit(cx, y, cw, 18, (a, button) -> {
                mode.cycle(button == 1 || a < cx + cw / 2.0 ? -1 : 1);
                if (mode.name.equals("Preset")) Notifications.push("Theme Changed", mode.value, true);
                ConfigManager.markDirty();
            });
        } else if (s instanceof Setting.Num n) {
            slider(ctx, cx, y, cw, (n.value - n.min) / (n.max - n.min),
                    String.format(Locale.ROOT, "%.3f", n.value), f -> n.set(n.min + f * (n.max - n.min)));
        } else if (s instanceof Setting.Color c) {
            String label = hexTarget == c ? "#" + hex + "_" : String.format("#%06X", c.value);
            ctx.drawTextWithShadow(textRenderer, label, cx, y + 5, 0xFFFFFFFF);
            Draw.rounded(ctx, x + w - 14, y + 2, 14, 14, 3, Colors.argb(255, c.value));
            clippedHit(cx, y, cw, 18, (a, b) -> { hexTarget = c; hex = ""; });
            String[] names = {"R", "G", "B"};
            for (int i = 0; i < 3; i++) {
                int shift = 16 - i * 8, value = (c.value >> shift) & 255;
                y += 18;
                ctx.drawTextWithShadow(textRenderer, "  " + names[i], x, y + 5, 0xFF807C92);
                slider(ctx, cx, y, cw, value / 255f, Integer.toString(value),
                        f -> c.value = (c.value & ~(255 << shift)) | (Math.round(f * 255) << shift));
            }
        }
        return y + 18;
    }

    private interface Fraction { void set(float f); }

    private void slider(DrawContext ctx, int x, int y, int w, float f, String label, Fraction setter) {
        int bar = w - 36;
        Draw.rounded(ctx, x, y + 7, bar, 4, 2, 0xFF3A3748);
        Draw.gradientH(ctx, x, y + 7, (int) (bar * f), 4, InterfaceModules.primary(), InterfaceModules.secondary(), 255);
        Draw.rounded(ctx, x + (int) (bar * f) - 3, y + 5, 7, 8, 3, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, label, x + w - textRenderer.getWidth(label), y + 5, 0xFFA8A4B8);
        clippedHit(x - 3, y, bar + 6, 18, (mx, b) -> {
            drag = m -> {
                setter.set((float) Math.max(0, Math.min(1, (m - x) / bar)));
                ConfigManager.markDirty();
            };
            drag.to(mx);
        });
    }

    private void button(DrawContext ctx, int mx, int my, int x, int y, int w, String label, Runnable run) {
        Draw.rounded(ctx, x, y, w, 20, 5,
                Colors.argb(inside(mx, my, x, y, w, 20) ? 200 : 110, InterfaceModules.primary()));
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + 6, 0xFFFFFFFF);
        hit(x, y, w, 20, (a, b) -> run.run());
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void hit(int x, int y, int w, int h, Click c) { hits.add(new Hit(x, y, w, h, c)); }

    private void clippedHit(int x, int y, int w, int h, Click c) {
        int top = Math.max(y, clipTop), bottom = Math.min(y + h, clipBottom);
        if (bottom > top) hit(x, top, w, bottom - top, c);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        hexTarget = null;
        binding = null;
        // Later hits are drawn on top, so test them first.
        for (int i = hits.size() - 1; i >= 0; i--) {
            if (hits.get(i).contains(mx, my)) {
                hits.get(i).action().run(mx, button);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (drag != null) drag.to(mx);
        return drag != null;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        drag = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll = (float) Math.max(0, Math.min(maxScroll, scroll - vertical * 24));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (binding != null) return true;
        if (hexTarget != null) {
            if (Character.digit(chr, 16) >= 0 && hex.length() < 6) hex += Character.toUpperCase(chr);
            if (hex.length() == 6) {
                hexTarget.value = Integer.parseInt(hex, 16);
                hexTarget = null;
                ConfigManager.markDirty();
            }
        } else if (search.length() < 24 && chr >= ' ') {
            search += chr;
            scroll = 0;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (binding != null) {
            binding.key = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE
                    || key == GLFW.GLFW_KEY_RIGHT_SHIFT ? -1 : key;
            binding.keyWasDown = true;
            binding = null;
            ConfigManager.markDirty();
        } else if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
        } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (hexTarget != null && !hex.isEmpty()) hex = hex.substring(0, hex.length() - 1);
            else if (hexTarget == null && !search.isEmpty()) search = search.substring(0, search.length() - 1);
        }
        return true;
    }

    @Override
    public void close() {
        closing = true;
        ConfigManager.save();
    }

    @Override
    protected void init() {
        closing = false;
    }
}
