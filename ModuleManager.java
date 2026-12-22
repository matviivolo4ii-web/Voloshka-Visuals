package com.voloshka.visuals.modules;

import java.util.ArrayList;
import java.util.List;
import com.voloshka.visuals.modules.cosmetics.CosmeticModules;
import com.voloshka.visuals.modules.hud.HudModules;
import com.voloshka.visuals.modules.visuals.VisualModules;

public final class ModuleManager {
    public static final List<Module> ALL = new ArrayList<>();

    public static void init() {
        VisualModules.register();
        HudModules.register();
        CosmeticModules.register();
        InterfaceModules.register();
    }

    public static <T extends Module> T add(T module) { ALL.add(module); return module; }
}
