package net.minecraft.world.entity;

/** Not the game's: what the class of one of the mod's own lets through of a harm that is coming (LivingEntity.horizonLets), found by stopping where the game's own code would deal it. */
final class HorizonBlow extends RuntimeException {
    final float amount;

    HorizonBlow(float amount) {
        super("a harm that is only asked about (horizon-port-neoforge)");
        this.amount = amount;
    }
}
