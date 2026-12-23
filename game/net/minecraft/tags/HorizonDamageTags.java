package net.minecraft.tags;

/** Not the game's: makes DamageTypeTags' keys. */
final class HorizonDamageTags {
    private HorizonDamageTags() {}

    static TagKey<net.minecraft.world.damagesource.DamageType> of(String name) {
        return TagKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, net.minecraft.resources.ResourceLocation.withDefaultNamespace(name));
    }
}
