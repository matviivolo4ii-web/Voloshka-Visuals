package com.voloshka.visuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.voloshka.visuals.modules.visuals.VisualModules;

/** Screen Stretch: scales the finished projection horizontally. The HUD is not affected. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
    private void voloshka$stretch(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (VisualModules.stretch == null || !VisualModules.stretch.isEnabled()) return;
        var window = MinecraftClient.getInstance().getWindow();
        if (window.getFramebufferHeight() <= 0) return;
        float aspect = (float) window.getFramebufferWidth() / window.getFramebufferHeight();
        cir.getReturnValue().scaleLocal(VisualModules.stretchFactor(aspect), 1f, 1f);
    }
}
