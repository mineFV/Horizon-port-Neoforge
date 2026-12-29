package net.minecraft.world.entity.monster;

import net.minecraft.world.entity.LivingEntity;

/** The stand-in for the game's RangedAttackMob: one that shoots, so strongly. */
public interface RangedAttackMob {
    void performRangedAttack(LivingEntity target, float velocity);
}
