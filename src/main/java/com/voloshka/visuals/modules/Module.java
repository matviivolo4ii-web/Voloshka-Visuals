package com.voloshka.visuals.modules;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import com.voloshka.visuals.config.ConfigManager;
import com.voloshka.visuals.notification.Notifications;

public class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    public final String name, description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    private final boolean defaultEnabled;
    private boolean enabled;
    /** GLFW key code, -1 = none. */
    public int key = -1;
    public boolean keyWasDown;

    public Module(String name, String description, Category category, boolean defaultEnabled) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.defaultEnabled = defaultEnabled;
        this.enabled = defaultEnabled;
    }

    protected <T extends Setting> T add(T setting) { settings.add(setting); return setting; }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean value) { enabled = value; }

    public void toggle() {
        enabled = !enabled;
        Notifications.push(enabled ? "Module Enabled" : "Module Disabled", name, enabled);
        ConfigManager.markDirty();
    }

    public void reset() {
        enabled = defaultEnabled;
        key = -1;
        settings.forEach(Setting::reset);
    }

    /** Called every client tick while enabled and in a world. */
    public void tick() {}
}
