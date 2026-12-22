package com.voloshka.visuals.events;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import com.voloshka.visuals.config.ConfigManager;
import com.voloshka.visuals.gui.ClickGuiScreen;
import com.voloshka.visuals.gui.HudEditorScreen;
import com.voloshka.visuals.gui.VoloshkaTitleScreen;
import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.InterfaceModules;
import com.voloshka.visuals.modules.Module;
import com.voloshka.visuals.modules.ModuleManager;
import com.voloshka.visuals.modules.hud.HudModule;
import com.voloshka.visuals.modules.hud.HudModules;
import com.voloshka.visuals.modules.visuals.VisualModules;
import com.voloshka.visuals.modules.visuals.WorldModule;
import com.voloshka.visuals.notification.Notifications;

public final class EventHandlers {
    public static void register() {
        KeyBinding openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.voloshka.gui",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.voloshka"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen(null, Category.VISUALS));
            }
            if (InterfaceModules.mainMenu.isEnabled() && client.currentScreen != null
                    && client.currentScreen.getClass() == TitleScreen.class) {
                client.setScreen(new VoloshkaTitleScreen());
            }
            tickModules(client);
            ConfigManager.tick();
        });

        HudRenderCallback.EVENT.register((ctx, counter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.options.hudHidden) return;
            if (!(client.currentScreen instanceof HudEditorScreen) && !client.getDebugHud().shouldShowDebugHud()) {
                for (Module m : ModuleManager.ALL) if (m instanceof HudModule h && m.isEnabled()) h.render(ctx);
            }
            Notifications.render(ctx);
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
            if (ctx.consumers() == null || MinecraftClient.getInstance().player == null) return;
            for (Module m : ModuleManager.ALL) if (m instanceof WorldModule w && m.isEnabled()) w.render(ctx);
        });

        WorldRenderEvents.BLOCK_OUTLINE.register((ctx, outline) ->
                !VisualModules.highlight.render(ctx, outline.blockPos(), outline.blockState()));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> HudModules.startSession());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());
    }

    private static void tickModules(MinecraftClient client) {
        long window = client.getWindow().getHandle();
        for (Module m : ModuleManager.ALL) {
            boolean down = m.key >= 0 && InputUtil.isKeyPressed(window, m.key);
            if (down && !m.keyWasDown && client.currentScreen == null) m.toggle();
            m.keyWasDown = down;
            if (m.isEnabled() && client.player != null && client.world != null && !client.isPaused()) m.tick();
        }
    }
}
