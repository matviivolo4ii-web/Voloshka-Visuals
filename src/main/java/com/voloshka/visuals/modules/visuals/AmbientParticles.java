package com.voloshka.visuals.modules.visuals;

import java.util.Random;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.Module;
import com.voloshka.visuals.modules.Setting;

public final class AmbientParticles extends Module {
    private final Random random = new Random();
    private final Setting.Mode shape = add(new Setting.Mode("Shape", "Stars", "Hearts", "Sparks", "Snowflakes", "Bubbles", "Custom Color"));
    private final Setting.Num amount = add(new Setting.Num("Amount", 2, 1, 10));
    private final Setting.Color color = add(new Setting.Color("Color", 0xC084FC));

    AmbientParticles() { super("Particles", "Decorative particles around you", Category.EFFECTS, false); }

    @Override
    public void tick() {
        ParticleEffect effect = switch (shape.value) {
            case "Hearts" -> ParticleTypes.HEART;
            case "Sparks" -> ParticleTypes.ELECTRIC_SPARK;
            case "Snowflakes" -> ParticleTypes.SNOWFLAKE;
            case "Bubbles" -> ParticleTypes.BUBBLE_POP;
            case "Custom Color" -> new DustParticleEffect(color.value, 1f);
            default -> ParticleTypes.END_ROD;
        };
        for (int i = 0; i < (int) amount.value; i++) {
            mc.world.addParticle(effect, mc.player.getX() + random.nextGaussian() * 3,
                    mc.player.getY() + random.nextDouble() * 3, mc.player.getZ() + random.nextGaussian() * 3, 0, 0.005, 0);
        }
    }
}
