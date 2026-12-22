package com.voloshka.visuals.modules.hud;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.effect.StatusEffectInstance;
import com.voloshka.visuals.modules.Module;
import com.voloshka.visuals.modules.ModuleManager;
import com.voloshka.visuals.utils.Clicks;

public final class HudModules {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static long sessionStart = System.currentTimeMillis();

    public static void startSession() { sessionStart = System.currentTimeMillis(); }

    public static void register() {
        text("Watermark", "Voloshka Visuals label", 0.01f, 0.01f, true, () -> List.of("✿ Voloshka Visuals 1.1.0"));
        text("FPS Counter", "Frames per second", 0.01f, 0.07f, true, () -> List.of("FPS: " + mc().getCurrentFps()));
        text("Coordinates", "Your position", 0.01f, 0.13f, true, () -> List.of(String.format(Locale.ROOT, "XYZ: %.1f %.1f %.1f",
                mc().player.getX(), mc().player.getY(), mc().player.getZ())));
        text("Clock", "Real-world time", 0.01f, 0.19f, false, () -> List.of(LocalTime.now().format(CLOCK)));
        text("Ping", "Server latency", 0.01f, 0.25f, false, HudModules::ping);
        text("Speed", "Horizontal speed in blocks per second", 0.01f, 0.31f, false, () -> {
            double dx = mc().player.getX() - mc().player.prevX, dz = mc().player.getZ() - mc().player.prevZ;
            return List.of(String.format(Locale.ROOT, "Speed: %.2f b/s", Math.sqrt(dx * dx + dz * dz) * 20));
        });
        text("CPS Counter", "Clicks per second", 0.01f, 0.37f, false,
                () -> List.of("CPS: " + Clicks.left() + " | " + Clicks.right()));
        text("Direction", "Facing direction", 0.01f, 0.43f, false,
                () -> List.of("Facing: " + mc().player.getHorizontalFacing().asString().toUpperCase(Locale.ROOT)));
        text("Session Timer", "Time since joining", 0.01f, 0.49f, false, () -> {
            long s = (System.currentTimeMillis() - sessionStart) / 1000;
            return List.of(String.format("Session: %02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60));
        });
        text("Potion Effects", "Active effects and time left", 0.8f, 0.4f, false, HudModules::potions);
        text("Active Modules", "Enabled visuals and cosmetics", 0.85f, 0.01f, true, () -> {
            List<String> names = new ArrayList<>();
            for (Module m : ModuleManager.ALL) {
                if (m.isEnabled() && !(m instanceof HudModule) && m.category != com.voloshka.visuals.modules.Category.INTERFACE
                        && m.category != com.voloshka.visuals.modules.Category.SETTINGS) names.add(m.name);
            }
            return names;
        });
        ModuleManager.add(new KeystrokesHud());
        ModuleManager.add(new ItemsHud("Armor HUD", "Worn armor and durability", 0.4f, 0.75f, true));
        ModuleManager.add(new ItemsHud("Inventory HUD", "Main inventory preview", 0.7f, 0.7f, false));
    }

    private static MinecraftClient mc() { return MinecraftClient.getInstance(); }

    private static void text(String name, String description, float x, float y, boolean on,
                             java.util.function.Supplier<List<String>> lines) {
        ModuleManager.add(new TextHud(name, description, x, y, on, lines));
    }

    private static List<String> ping() {
        if (mc().getNetworkHandler() == null) return List.of("Ping: -");
        PlayerListEntry e = mc().getNetworkHandler().getPlayerListEntry(mc().player.getUuid());
        return List.of("Ping: " + (e == null ? "-" : e.getLatency() + " ms"));
    }

    private static List<String> potions() {
        List<String> out = new ArrayList<>();
        for (StatusEffectInstance e : mc().player.getStatusEffects()) {
            String time = e.isInfinite() ? "∞" : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
            out.add(e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
        }
        return out;
    }
}
