package com.voloshka.visuals.mixin;

import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import com.voloshka.visuals.render.PhysicsState;

@Mixin(ItemEntityRenderState.class)
public class ItemEntityRenderStateMixin implements PhysicsState {
    @Unique
    private float voloshka$tiltValue;

    @Override
    public float voloshka$tilt() { return voloshka$tiltValue; }

    @Override
    public void voloshka$setTilt(float tilt) { voloshka$tiltValue = tilt; }
}
