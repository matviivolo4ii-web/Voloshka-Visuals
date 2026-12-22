package com.voloshka.visuals.modules.cosmetics;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.Setting;
import com.voloshka.visuals.modules.visuals.WorldModule;
import com.voloshka.visuals.render.WorldDraw;

/** Purely decorative, visible only to the local player in third person. */
public final class Cosmetic extends WorldModule {
    enum Kind { HALO, WINGS, HAT, AURA }

    private final Kind kind;
    private final Setting.Color color = add(new Setting.Color("Color", 0xA78BFA));
    private final Setting.Num size = add(new Setting.Num("Size", 1f, 0.5f, 1.8f));

    Cosmetic(String name, String description, Kind kind) {
        super(name, description, Category.COSMETICS);
        this.kind = kind;
    }

    @Override
    public void render(WorldRenderContext ctx) {
        if (mc.options.getPerspective().isFirstPerson() || mc.player.isInvisible()) return;
        float td = ctx.tickCounter().getTickDelta(false);
        Vec3d feet = mc.player.getLerpedPos(td).subtract(ctx.camera().getPos());
        MatrixStack ms = ctx.matrixStack();
        VertexConsumer vc = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        double time = System.currentTimeMillis() / 1000.0;
        double head = mc.player.getHeight();
        double s = size.value;
        switch (kind) {
            case HALO -> WorldDraw.ring(ms, vc, feet.add(0, head + 0.3 + Math.sin(time * 2) * 0.04, 0),
                    0.28 * s, 0.07, color.value, 220);
            case HAT -> {
                Vec3d base = feet.add(0, head + 0.05, 0), tip = base.add(0, 0.28 * s, 0);
                for (int i = 0; i < 32; i++) {
                    double a1 = Math.PI * i / 16, a2 = Math.PI * (i + 1) / 16;
                    WorldDraw.quad(ms, vc, tip, tip, WorldDraw.polar(base, a1, 0.55 * s),
                            WorldDraw.polar(base, a2, 0.55 * s), color.value, i % 2 == 0 ? 190 : 150);
                }
            }
            case AURA -> {
                for (int i = 0; i < 6; i++) {
                    double a = time * 2 + Math.PI * i / 3;
                    Vec3d p = WorldDraw.polar(feet.add(0, 0.9 + Math.sin(time * 3 + i) * 0.5, 0), a, 0.8);
                    double r = 0.04 * s;
                    WorldDraw.box(ms, vc, p.x - r, p.y - r, p.z - r, p.x + r, p.y + r, p.z + r, color.value, 210);
                }
            }
            case WINGS -> {
                double yaw = Math.toRadians(mc.player.getBodyYaw());
                Vec3d forward = new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw));
                Vec3d side = new Vec3d(forward.z, 0, -forward.x);
                double flap = 0.45 + Math.sin(time * 3) * 0.3;
                Vec3d root = feet.add(forward.multiply(-0.18)).add(0, head * 0.7, 0);
                for (int dir : new int[] {-1, 1}) {
                    Vec3d out = side.multiply(dir * Math.cos(flap)).subtract(forward.multiply(Math.sin(flap)));
                    Vec3d top = root.add(out.multiply(0.9 * s)).add(0, 0.55 * s, 0);
                    Vec3d end = root.add(out.multiply(1.2 * s)).add(0, -0.05 * s, 0);
                    Vec3d low = root.add(out.multiply(0.45 * s)).add(0, -0.55 * s, 0);
                    WorldDraw.quad(ms, vc, root, top, end, low, color.value, 160);
                }
            }
        }
    }
}
