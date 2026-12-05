package net.minecraft.world.level.block.entity;

import java.util.Set;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;

/**
 * Not the game's: the components a block entity is given (BlockEntity.applyComponents), each type its
 * applyImplicitComponents asks for noted (a set by identity, as types don't compare otherwise).
 */
final class HorizonComponentInput implements BlockEntity.DataComponentInput {
    final Set<DataComponentType<?>> asked = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private final DataComponentMap components;

    HorizonComponentInput(DataComponentMap components) {
        this.components = components;
    }

    @Override
    public <T> T get(DataComponentType<T> type) {
        asked.add(type);
        return components.get(type);
    }

    @Override
    public <T> T getOrDefault(DataComponentType<? extends T> type, T fallback) {
        asked.add(type);
        return components.getOrDefault(type, fallback);
    }

    /** Whether the type is the game's minecraft:block_entity_data, which a block entity never holds after being given. */
    static boolean blockEntityData(DataComponentType<?> type) {
        net.minecraft.resources.ResourceLocation id = DataComponentType.horizonId(type);
        return id != null && id.toString().equals("minecraft:block_entity_data");
    }
}
