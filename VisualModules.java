package com.voloshka.visuals.modules.visuals;

import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.Module;
import com.voloshka.visuals.modules.ModuleManager;
import com.voloshka.visuals.modules.Setting;

public final class VisualModules {
    public static Module time, fog, hand;
    public static Setting.Mode timeMode;
    public static Setting.Color fogColor;
    public static Setting.Num fogStart, fogEnd, fogAlpha;
    public static Setting.Num handX, handY, handZ, handScale, handSway;
    public static Module sword, physics, stretch;
    public static Setting.Mode swingStyle, stretchMode;
    public static Setting.Num swingDuration, swordX, swordY, swordZ, physicsSpin, stretchAmount;
    public static BlockHighlight highlight;

    public static void register() {
        time = ModuleManager.add(new Module("Time Changer", "Client-side time of day", Category.VISUALS, false));
        timeMode = add(time, new Setting.Mode("Time", "Day", "Sunset", "Night", "Sunrise"));

        fog = ModuleManager.add(new Module("Custom Fog", "Fog color and distance (not in water or lava)", Category.VISUALS, false));
        fogColor = add(fog, new Setting.Color("Color", 0x8B7CF6));
        fogStart = add(fog, new Setting.Num("Start", 0.3f, 0f, 1f));
        fogEnd = add(fog, new Setting.Num("End", 1f, 0.2f, 1f));
        fogAlpha = add(fog, new Setting.Num("Opacity", 1f, 0f, 1f));

        hand = ModuleManager.add(new Module("Custom Hand", "Position, scale and idle sway of hands", Category.VISUALS, false));
        handX = add(hand, new Setting.Num("Offset X", 0f, -0.6f, 0.6f));
        handY = add(hand, new Setting.Num("Offset Y", 0f, -0.6f, 0.6f));
        handZ = add(hand, new Setting.Num("Offset Z", 0f, -0.6f, 0.6f));
        handScale = add(hand, new Setting.Num("Scale", 1f, 0.4f, 1.6f));
        handSway = add(hand, new Setting.Num("Sway", 0f, 0f, 1f));

        swingStyle = add(hand, new Setting.Mode("Style", "Vanilla", "Old", "Smooth", "Slam", "Spin", "Push"));
        swingDuration = add(hand, new Setting.Num("Swing duration", 1f, 0.6f, 3f));

        sword = ModuleManager.add(new Module("Sword Angle", "Hold the sword at your own angle", Category.VISUALS, false));
        swordX = add(sword, new Setting.Num("Tilt X", 0f, -90f, 90f));
        swordY = add(sword, new Setting.Num("Turn Y", -15f, -90f, 90f));
        swordZ = add(sword, new Setting.Num("Roll Z", 20f, -90f, 90f));

        physics = ModuleManager.add(new Module("Item Physics", "Dropped items tumble and lie flat", Category.VISUALS, false));
        physicsSpin = add(physics, new Setting.Num("Spin speed", 1f, 0f, 3f));

        stretch = ModuleManager.add(new Module("Screen Stretch", "Stretched resolution look", Category.VISUALS, false));
        stretchMode = add(stretch, new Setting.Mode("Aspect", "4:3", "5:4", "16:10", "Custom"));
        stretchAmount = add(stretch, new Setting.Num("Custom stretch", 1.2f, 1f, 1.8f));

        highlight = ModuleManager.add(new BlockHighlight());
        ModuleManager.add(new JumpCircle());
        ModuleManager.add(new Trails());
        ModuleManager.add(new AmbientParticles());
        ModuleManager.add(new Weather());
    }

    private static <T extends Setting> T add(Module m, T s) { m.settings.add(s); return s; }

    /** Horizontal stretch factor: how much wider the picture becomes (never below 1, so nothing pops in at the edges). */
    public static float stretchFactor(float screenAspect) {
        float target = switch (stretchMode.value) {
            case "5:4" -> 5f / 4f;
            case "16:10" -> 16f / 10f;
            case "Custom" -> screenAspect / stretchAmount.value;
            default -> 4f / 3f;
        };
        return Math.max(1f, Math.min(1.8f, screenAspect / target));
    }

    public static long timeValue() {
        return switch (timeMode.value) {
            case "Sunset" -> 12500L;
            case "Night" -> 18000L;
            case "Sunrise" -> 23000L;
            default -> 6000L;
        };
    }
}
