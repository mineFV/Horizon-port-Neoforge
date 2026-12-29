package net.minecraft.world.effect;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

/** The stand-in for the game's MobEffectUtil: how long an effect lasts, told; how fast one digs and whether one breathes under water by their effects. */
public final class MobEffectUtil {
    public MobEffectUtil() {}

    public static Component formatDuration(MobEffectInstance effect, float durationFactor, float ticksPerSecond) {
        if (effect.isInfiniteDuration()) return Component.translatable("effect.duration.infinite");
        return Component.literal(net.minecraft.util.StringUtil.formatTickDuration(net.minecraft.util.Mth.floor(effect.getDuration() * durationFactor), ticksPerSecond));
    }

    public static boolean hasDigSpeed(LivingEntity entity) {
        return entity.hasEffect(MobEffects.DIG_SPEED) || entity.hasEffect(MobEffects.CONDUIT_POWER);
    }

    public static int getDigSpeedAmplification(LivingEntity entity) {
        int haste = entity.hasEffect(MobEffects.DIG_SPEED) ? entity.getEffect(MobEffects.DIG_SPEED).getAmplifier() : 0;
        int conduit = entity.hasEffect(MobEffects.CONDUIT_POWER) ? entity.getEffect(MobEffects.CONDUIT_POWER).getAmplifier() : 0;
        return Math.max(haste, conduit);
    }

    public static boolean hasWaterBreathing(LivingEntity entity) {
        return entity.hasEffect(MobEffects.WATER_BREATHING) || entity.hasEffect(MobEffects.CONDUIT_POWER);
    }
}
