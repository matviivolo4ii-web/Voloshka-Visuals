package com.voloshka.visuals.render;

/** Extra data that Item Physics attaches to the item render state. */
public interface PhysicsState {
    /** Rotation around X in radians: tumbling in the air, a quarter turn when lying. */
    float voloshka$tilt();

    void voloshka$setTilt(float tilt);
}
