package com.voloshka.visuals.mixin;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.voloshka.visuals.modules.visuals.VisualModules;
import com.voloshka.visuals.render.PhysicsState;

/** Item Physics: purely visual, the item entity itself is not changed. */
@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    @Shadow @Final private Random random;

    /** Per item: {how far it has settled 0..1, age at the previous frame}. */
    @Unique
    private final Map<ItemEntity, float[]> voloshka$settled = new WeakHashMap<>();

    @Inject(method = "updateRenderState(Lnet/minecraft/entity/ItemEntity;"
            + "Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V", at = @At("TAIL"))
    private void voloshka$update(ItemEntity entity, ItemEntityRenderState state, float tickDelta, CallbackInfo ci) {
        if (VisualModules.physics == null || !VisualModules.physics.isEnabled()) return;
        boolean ground = entity.isOnGround();
        float[] data = voloshka$settled.computeIfAbsent(entity, k -> new float[] {ground ? 1 : 0, state.age});
        float dt = MathHelper.clamp(state.age - data[1], 0f, 5f);
        data[0] += ((ground ? 1 : 0) - data[0]) * (1f - (float) Math.exp(-0.6f * dt));
        data[1] = state.age;
        float flat = MathHelper.HALF_PI;
        float air = state.age * 0.25f * VisualModules.physicsSpin.value + state.uniqueOffset;
        float diff = (float) Math.IEEEremainder(air - flat, Math.PI * 2);
        ((PhysicsState) state).voloshka$setTilt(flat + diff * (1f - data[0]));
    }

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;"
            + "Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"), cancellable = true)
    private void voloshka$render(ItemEntityRenderState state, MatrixStack matrices, VertexConsumerProvider consumers,
                                 int light, CallbackInfo ci) {
        if (VisualModules.physics == null || !VisualModules.physics.isEnabled()) return;
        if (state.itemRenderState.isEmpty()) return;
        Transformation ground = state.itemRenderState.getTransformation();
        boolean block = state.itemRenderState.hasDepth();
        float height = block ? ground.scale.y() * 0.5f : ground.scale.y() / 32f + 0.01f;
        if (!block) height += (state.renderedAmount - 1) * ground.scale.z() * 0.05f;

        matrices.push();
        matrices.translate(0f, height, 0f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(state.uniqueOffset));
        float tilt = ((PhysicsState) state).voloshka$tilt();
        // blocks rest on a face, flat items rest on their side
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(block ? tilt - MathHelper.HALF_PI : tilt));
        // cancel the model's own lift so it rotates around its centre
        matrices.translate(-ground.translation.x(), -ground.translation.y(), -ground.translation.z());
        ItemEntityRenderer.renderStack(matrices, consumers, light, state, this.random);
        matrices.pop();
        ci.cancel();
    }
}
