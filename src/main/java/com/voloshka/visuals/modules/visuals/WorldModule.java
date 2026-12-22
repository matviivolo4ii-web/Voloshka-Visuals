package com.voloshka.visuals.modules.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.Module;

public abstract class WorldModule extends Module {
    protected WorldModule(String name, String description, Category category) {
        super(name, description, category, false);
    }

    public abstract void render(WorldRenderContext ctx);
}
