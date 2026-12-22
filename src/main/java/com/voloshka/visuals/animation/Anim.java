package com.voloshka.visuals.animation;

/** Frame-rate independent exponential smoothing. */
public final class Anim {
    private float value;
    private long last = System.nanoTime();

    public Anim(float start) { value = start; }

    public float to(float target, float speed) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1.0e9f, 0.1f);
        last = now;
        value += (target - value) * (1f - (float) Math.exp(-speed * dt));
        if (Math.abs(target - value) < 0.001f) value = target;
        return value;
    }

    public void set(float v) { value = v; last = System.nanoTime(); }
}
