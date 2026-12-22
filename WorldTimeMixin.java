package com.voloshka.visuals.mixin;

import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.voloshka.visuals.modules.visuals.VisualModules;

@Mixin(ClientWorld.Properties.class)
public class WorldTimeMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void voloshka$time(CallbackInfoReturnable<Long> cir) {
        if (VisualModules.time != null && VisualModules.time.isEnabled()) cir.setReturnValue(VisualModules.timeValue());
    }
}
