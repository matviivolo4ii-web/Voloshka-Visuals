package com.voloshka.visuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.voloshka.visuals.modules.visuals.VisualModules;

/** Swing duration: only the animation of your own client player; attack cooldown is unchanged. */
@Mixin(LivingEntity.class)
public class SwingSpeedMixin {
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void voloshka$duration(CallbackInfoReturnable<Integer> cir) {
        if (VisualModules.hand == null || !VisualModules.hand.isEnabled()) return;
        if ((Object) this != MinecraftClient.getInstance().player) return;
        cir.setReturnValue(Math.max(1, Math.round(cir.getReturnValue() * VisualModules.swingDuration.value)));
    }
}
