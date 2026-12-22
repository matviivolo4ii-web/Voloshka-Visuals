package com.voloshka.visuals.modules.visuals;

import java.util.ArrayDeque;
import java.util.Iterator;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.Vec3d;
import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.Setting;
import com.voloshka.visuals.render.WorldDraw;

public final class Trails extends WorldModule {
    private final Setting.Color color = add(new Setting.Color("Color", 0x38BDF8));
    private final Setting.Num length = add(new Setting.Num("Length", 20, 5, 60));
    private final Setting.Num height = add(new Setting.Num("Height", 0.5f, 0.1f, 1.5f));
    private final ArrayDeque<Vec3d> points = new ArrayDeque<>();
    private Object world;

    Trails() { super("Player Trails", "Ribbon that follows you (third person)", Category.EFFECTS); }

    @Override
    public void tick() {
        if (world != mc.world) { points.clear(); world = mc.world; }
        points.addFirst(mc.player.getPos());
        while (points.size() > (int) length.value) points.removeLast();
    }

    @Override
    public void render(WorldRenderContext ctx) {
        if (points.size() < 2 || mc.options.getPerspective().isFirstPerson()) return;
        Vec3d cam = ctx.camera().getPos();
        VertexConsumer vc = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        Iterator<Vec3d> it = points.iterator();
        Vec3d prev = it.next().subtract(cam);
        int i = 0;
        while (it.hasNext()) {
            Vec3d next = it.next().subtract(cam);
            int alpha = (int) (170 * (1 - i++ / (float) points.size()));
            if (prev.squaredDistanceTo(next) < 16) {
                WorldDraw.quad(ctx.matrixStack(), vc, prev.add(0, 0.1, 0), next.add(0, 0.1, 0),
                        next.add(0, 0.1 + height.value, 0), prev.add(0, 0.1 + height.value, 0), color.value, alpha);
            }
            prev = next;
        }
    }
}
