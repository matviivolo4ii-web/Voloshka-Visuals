package com.voloshka.visuals.render;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Helpers for camera-relative colored quads. */
public final class WorldDraw {
    public static void quad(MatrixStack ms, VertexConsumer vc, Vec3d a, Vec3d b, Vec3d c, Vec3d d, int rgb, int alpha) {
        Matrix4f m = ms.peek().getPositionMatrix();
        int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, bl = rgb & 255;
        for (Vec3d v : new Vec3d[] {a, b, c, d}) {
            vc.vertex(m, (float) v.x, (float) v.y, (float) v.z).color(r, g, bl, alpha);
        }
    }

    /** Flat horizontal ring. */
    public static void ring(MatrixStack ms, VertexConsumer vc, Vec3d center, double radius, double width, int rgb, int alpha) {
        int steps = 48;
        for (int i = 0; i < steps; i++) {
            double a1 = Math.PI * 2 * i / steps, a2 = Math.PI * 2 * (i + 1) / steps;
            quad(ms, vc, polar(center, a1, radius), polar(center, a2, radius),
                    polar(center, a2, radius + width), polar(center, a1, radius + width), rgb, alpha);
        }
    }

    public static Vec3d polar(Vec3d c, double angle, double radius) {
        return c.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
    }

    public static void box(MatrixStack ms, VertexConsumer vc, double x1, double y1, double z1,
                           double x2, double y2, double z2, int rgb, int alpha) {
        Vec3d a = new Vec3d(x1, y1, z1), b = new Vec3d(x2, y1, z1), c = new Vec3d(x2, y1, z2), d = new Vec3d(x1, y1, z2);
        Vec3d e = new Vec3d(x1, y2, z1), f = new Vec3d(x2, y2, z1), g = new Vec3d(x2, y2, z2), h = new Vec3d(x1, y2, z2);
        quad(ms, vc, a, b, c, d, rgb, alpha);
        quad(ms, vc, e, h, g, f, rgb, alpha);
        quad(ms, vc, a, e, f, b, rgb, alpha);
        quad(ms, vc, d, c, g, h, rgb, alpha);
        quad(ms, vc, a, d, h, e, rgb, alpha);
        quad(ms, vc, b, f, g, c, rgb, alpha);
    }
}
