package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;

/** The stand-in for the game's EntityTypePredicate: whether an entity is one of those kinds (observed: probe/PlacingProbe). */
public record EntityTypePredicate(HolderSet<EntityType<?>> types) {
    public static final Codec<EntityTypePredicate> CODEC = net.minecraft.core.RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).xmap(EntityTypePredicate::new, EntityTypePredicate::types);

    public static EntityTypePredicate of(EntityType<?> type) {
        return new EntityTypePredicate(HolderSet.direct(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type)));
    }

    public static EntityTypePredicate of(net.minecraft.tags.TagKey<EntityType<?>> tag) {
        return new EntityTypePredicate(BuiltInRegistries.ENTITY_TYPE.getOrCreateTag(tag));
    }

    public boolean matches(EntityType<?> type) {
        return types.contains(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type));
    }
}
