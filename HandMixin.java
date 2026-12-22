package com.voloshka.visuals.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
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

    /** Sword Angle: rotates the sword right before its model is drawn, after equip and swing transforms. */
    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;"
            + "Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;Z"
            + "Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
    private void voloshka$sword(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (VisualModules.sword == null || !VisualModules.sword.isEnabled() || !item.isIn(ItemTags.SWORDS)) return;
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == Arm.RIGHT ? 1 : -1;
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(VisualModules.swordX.value));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * VisualModules.swordY.value));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * VisualModules.swordZ.value));
    }

    /** Swing styles: replaces the vanilla swing rotation. Every style is neutral when progress is 0. */
    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true)
    private void voloshka$swing(MatrixStack matrices, Arm arm, float progress, CallbackInfo ci) {
        if (VisualModules.hand == null || !VisualModules.hand.isEnabled() || VisualModules.swingStyle.is("Vanilla")) return;
        float side = arm == Arm.RIGHT ? 1 : -1;
        float late = MathHelper.sin(progress * progress * (float) Math.PI);
        float early = MathHelper.sin(MathHelper.sqrt(progress) * (float) Math.PI);
        float arc = MathHelper.sin(progress * (float) Math.PI);
        switch (VisualModules.swingStyle.value) {
            case "Old" -> {
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (45f - late * 10f)));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * early * -10f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(early * -40f));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -45f));
            }
            case "Smooth" -> {
                matrices.translate(0f, -0.05f * arc, 0f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(arc * -50f));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * arc * -15f));
            }
            case "Slam" -> {
                matrices.translate(0f, 0.15f * arc, 0f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(early * -105f));
            }
            case "Spin" -> {
                float eased = progress * progress * (3f - 2f * progress);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * eased * -360f));
            }
            case "Push" -> {
                matrices.translate(0f, 0f, -0.35f * early);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(early * -15f));
            }
            default -> { }
        }
        ci.cancel();
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void voloshka$pop(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                              float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                              VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
