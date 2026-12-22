package com.voloshka.visuals.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.voloshka.visuals.modules.visuals.VisualModules;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void voloshka$push(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                               float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                               VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        matrices.push();
        if (VisualModules.hand == null || !VisualModules.hand.isEnabled()) return;
        float side = hand == Hand.MAIN_HAND ? 1 : -1;
        float sway = (float) Math.sin(System.currentTimeMillis() / 500.0) * 0.03f * VisualModules.handSway.value;
        matrices.translate(VisualModules.handX.value * side, VisualModules.handY.value + sway, VisualModules.handZ.value);
        float s = VisualModules.handScale.value;
        matrices.translate(0.56f * side, -0.52f, -0.72f);
        matrices.scale(s, s, s);
        matrices.translate(-0.56f * side, 0.52f, 0.72f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void voloshka$pop(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                              float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                              VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
