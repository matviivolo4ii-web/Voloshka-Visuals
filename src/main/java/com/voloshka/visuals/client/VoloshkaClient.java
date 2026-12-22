package com.voloshka.visuals.client;

import net.fabricmc.api.ClientModInitializer;
import com.voloshka.visuals.config.ConfigManager;
import com.voloshka.visuals.events.EventHandlers;
import com.voloshka.visuals.modules.ModuleManager;

public final class VoloshkaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.init();
        EventHandlers.register();
    }
}
