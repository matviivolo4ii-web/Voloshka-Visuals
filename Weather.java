package com.voloshka.visuals.modules.visuals;

import java.util.Random;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import com.voloshka.visuals.modules.Category;
import com.voloshka.visuals.modules.Module;
import com.voloshka.visuals.modules.Setting;

public final class Weather extends Module {
    private final Random random = new Random();
    private final Setting.Mode mode = add(new Setting.Mode("Type", "Rain", "Snow", "Petals"));
    private final Setting.Num amount = add(new Setting.Num("Particles", 10, 1, 60));

    Weather() { super("Weather Effects", "Client-side rain, snow or petals", Category.EFFECTS, false); }

    @Override
    public void tick() {
        ParticleEffect effect = switch (mode.value) {
            case "Snow" -> ParticleTypes.SNOWFLAKE;
            case "Petals" -> ParticleTypes.CHERRY_LEAVES;
            default -> ParticleTypes.FALLING_WATER;
        };
        for (int i = 0; i < (int) amount.value; i++) {
            mc.world.addParticle(effect, mc.player.getX() + (random.nextDouble() - 0.5) * 24,
                    mc.player.getY() + 4 + random.nextDouble() * 6,
                    mc.player.getZ() + (random.nextDouble() - 0.5) * 24, 0, -0.05, 0);
        }
    }
}
