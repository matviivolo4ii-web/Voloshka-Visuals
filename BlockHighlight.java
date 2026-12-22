package com.voloshka.visuals.modules.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.Module;
import com.voloshka.visuals.modules.Setting;
import com.voloshka.visuals.render.WorldDraw;

public final class BlockHighlight extends Module {
    private final Setting.Color color = add(new Setting.Color("Color", 0xA78BFA));
    private final Setting.Num width = add(new Setting.Num("Thickness", 0.015f, 0.005f, 0.05f));
    private final Setting.Num alpha = add(new Setting.Num("Opacity", 0.9f, 0.1f, 1f));
    private final Setting.Bool pulse = add(new Setting.Bool("Pulse", true));

    BlockHighlight() { super("Block Highlight", "Glowing outline of the targeted block", Category.VISUALS, false); }

    /** Returns true when the outline was drawn and vanilla must be skipped. */
    public boolean render(WorldRenderContext ctx, BlockPos pos, BlockState state) {
        if (!isEnabled() || ctx.consumers() == null || mc.world == null) return false;
        VoxelShape shape = state.getOutlineShape(mc.world, pos);
        if (shape.isEmpty()) return false;
        Vec3d cam = ctx.camera().getPos();
        Box b = shape.getBoundingBox().offset(pos).offset(-cam.x, -cam.y, -cam.z).expand(0.002);
        float p = pulse.value ? 0.65f + 0.35f * (float) Math.sin(System.currentTimeMillis() / 250.0) : 1f;
        int a = (int) (255 * alpha.value * p);
        double t = width.value / 2;
        MatrixStack ms = ctx.matrixStack();
        VertexConsumer vc = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        for (double y : new double[] {b.minY, b.maxY}) for (double z : new double[] {b.minZ, b.maxZ})
            WorldDraw.box(ms, vc, b.minX - t, y - t, z - t, b.maxX + t, y + t, z + t, color.value, a);
        for (double x : new double[] {b.minX, b.maxX}) for (double z : new double[] {b.minZ, b.maxZ})
            WorldDraw.box(ms, vc, x - t, b.minY + t, z - t, x + t, b.maxY - t, z + t, color.value, a);
        for (double x : new double[] {b.minX, b.maxX}) for (double y : new double[] {b.minY, b.maxY})
            WorldDraw.box(ms, vc, x - t, y - t, b.minZ + t, x + t, y + t, b.maxZ - t, color.value, a);
        return true;
    }
}
