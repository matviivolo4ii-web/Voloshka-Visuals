package com.voloshka.visuals.modules.cosmetics;

import com.voloshka.visuals.modules.ModuleManager;

public final class CosmeticModules {
    public static void register() {
        ModuleManager.add(new Cosmetic("Halo", "Floating ring above your head", Cosmetic.Kind.HALO));
        ModuleManager.add(new Cosmetic("Wings", "Flapping wings on your back", Cosmetic.Kind.WINGS));
        ModuleManager.add(new Cosmetic("Hat", "Cone hat", Cosmetic.Kind.HAT));
        ModuleManager.add(new Cosmetic("Aura", "Orbiting light orbs", Cosmetic.Kind.AURA));
    }
}
