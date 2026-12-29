package net.minecraft.world.level.block;

/** The stand-in for the game's Fallable, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface Fallable {
    default net.minecraft.world.damagesource.DamageSource getFallDamageSource(net.minecraft.world.entity.Entity p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.Fallable.getFallDamageSource");
    }
}
