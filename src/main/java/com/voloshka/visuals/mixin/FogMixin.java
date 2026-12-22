package com.voloshka.visuals.mixin;

import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.FogShape;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.voloshka.visuals.modules.visuals.VisualModules;

@Mixin(BackgroundRenderer.class)
public class FogMixin {
    @Inject(method = "applyFog", at = @At("RETURN"), cancellable = true)
    private static void voloshka$fog(Camera camera, BackgroundRenderer.FogType type, Vector4f color, float viewDistance,
                                     boolean thickenFog, float tickDelta, CallbackInfoReturnable<Fog> cir) {
        if (VisualModules.fog == null || !VisualModules.fog.isEnabled()) return;
        if (type != BackgroundRenderer.FogType.FOG_TERRAIN || thickenFog) return;
        // Never override gameplay fog (water, lava, blindness, darkness): that would be an advantage.
        if (camera.getSubmersionType() != CameraSubmersionType.NONE) return;
        if (camera.getFocusedEntity() instanceof LivingEntity living
                && (living.hasStatusEffect(StatusEffects.BLINDNESS) || living.hasStatusEffect(StatusEffects.DARKNESS))) return;
        int c = VisualModules.fogColor.value;
        float end = viewDistance * VisualModules.fogEnd.value;
        float start = Math.min(end - 1, viewDistance * VisualModules.fogStart.value);
        cir.setReturnValue(new Fog(start, end, FogShape.CYLINDER, ((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f,
                (c & 255) / 255f, VisualModules.fogAlpha.value));
    }
}
