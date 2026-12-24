package net.minecraft.advancements.critereon;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record EntityPredicate(java.util.Optional entityType, java.util.Optional distanceToPlayer, java.util.Optional movement, net.minecraft.advancements.critereon.EntityPredicate.LocationWrapper location, java.util.Optional effects, java.util.Optional nbt, java.util.Optional flags, java.util.Optional equipment, java.util.Optional subPredicate, java.util.Optional periodicTick, java.util.Optional vehicle, java.util.Optional passenger, java.util.Optional targetedEntity, java.util.Optional team, java.util.Optional slots) {
    public EntityPredicate {
        if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.EntityPredicate.<init>");
    }
    public static final com.mojang.serialization.Codec<ContextAwarePredicate> ADVANCEMENT_CODEC = com.mojang.serialization.HorizonCodecs.game("EntityPredicate.ADVANCEMENT_CODEC");

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static record LocationWrapper(java.util.Optional located, java.util.Optional steppingOn, java.util.Optional affectsMovement) {
        public LocationWrapper {
            if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.EntityPredicate$LocationWrapper.<init>");
        }
    }
}
