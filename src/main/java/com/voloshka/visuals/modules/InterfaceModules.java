package com.voloshka.visuals.modules;

public final class InterfaceModules {
    public static Module mainMenu, notifications, theme;
    private static Setting.Mode preset;
    private static Setting.Color primary, secondary;

    public static void register() {
        theme = ModuleManager.add(new Module("Theme", "Color theme of the whole client", Category.INTERFACE, true));
        preset = theme.add(new Setting.Mode("Preset", "Voloshka Purple", "Ocean Blue", "Neon Pink",
                "Emerald", "Sunset", "Dark", "Monochrome", "Custom"));
        primary = theme.add(new Setting.Color("Custom primary", 0x8B5CF6));
        secondary = theme.add(new Setting.Color("Custom secondary", 0x38BDF8));
        mainMenu = ModuleManager.add(new Module("Main Menu", "Voloshka title screen", Category.INTERFACE, true));
        notifications = ModuleManager.add(new Module("Notifications", "Pop-ups in the bottom right", Category.SETTINGS, true));
    }

    public static int primary() {
        return switch (preset.value) {
            case "Ocean Blue" -> 0x2563EB;
            case "Neon Pink" -> 0xFF2D95;
            case "Emerald" -> 0x10B981;
            case "Sunset" -> 0xFF6B35;
            case "Dark" -> 0x64748B;
            case "Monochrome" -> 0xE5E5E5;
            case "Custom" -> primary.value;
            default -> 0x8B5CF6;
        };
    }

    public static int secondary() {
        return switch (preset.value) {
            case "Ocean Blue" -> 0x22D3EE;
            case "Neon Pink" -> 0xA855F7;
            case "Emerald" -> 0x84CC16;
            case "Sunset" -> 0xEC4899;
            case "Dark" -> 0x334155;
            case "Monochrome" -> 0x8A8A8A;
            case "Custom" -> secondary.value;
            default -> 0x38BDF8;
        };
    }

    public static String themeName() { return preset.value; }
}
