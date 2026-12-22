package com.voloshka.visuals.modules.visuals;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.Setting;
import com.voloshka.visuals.render.WorldDraw;

public final class JumpCircle extends WorldModule {
    private static final long LIFE = 900;
    private final Setting.Color color = add(new Setting.Color("Color", 0x8B5CF6));
    private final Setting.Num size = add(new Setting.Num("Radius", 1.2f, 0.5f, 3f));
    private final List<Circle> circles = new ArrayList<>();
    private boolean wasOnGround = true;
    private Vec3d lastGround = Vec3d.ZERO;

    private record Circle(Vec3d pos, long start) {}

    JumpCircle() { super("Jump Circle", "Expanding ring when you jump", Category.EFFECTS); }

    @Override
    public void tick() {
        boolean ground = mc.player.isOnGround();
        if (wasOnGround && !ground && mc.player.getVelocity().y > 0) {
            circles.add(new Circle(lastGround.add(0, 0.03, 0), System.currentTimeMillis()));
        }
        if (ground) lastGround = mc.player.getPos();
        wasOnGround = ground;
        circles.removeIf(c -> System.currentTimeMillis() - c.start() > LIFE);
    }

    @Override
    public void render(WorldRenderContext ctx) {
        if (circles.isEmpty()) return;
        Vec3d cam = ctx.camera().getPos();
        for (Circle c : circles) {
            float t = (System.currentTimeMillis() - c.start()) / (float) LIFE;
            if (t >= 1) continue;
            float eased = 1 - (1 - t) * (1 - t);
            WorldDraw.ring(ctx.matrixStack(), ctx.consumers().getBuffer(RenderLayer.getDebugQuads()),
                    c.pos().subtract(cam), size.value * eased, 0.08, color.value, (int) (220 * (1 - t)));
        }
    }
}
