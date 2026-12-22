package net.minecraft.core;

import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.HorizonRegistries;

/**
 * Not the game's: the registries a level, a server and what is loaded or saved are given, one object for them all
 * (observed: a server's and its levels' are the same). Those made at the game's start that are modelled, and the mod's
 * own; asking for another (a data pack's: biomes, enchantments, damage types...; another mod's) isn't modelled and says
 * so, where the game would give it, or none.
 */
public final class HorizonAccess implements RegistryAccess.Frozen {
    public static final HorizonAccess INSTANCE = new HorizonAccess();

    private HorizonAccess() {}

    @Override
    @SuppressWarnings("unchecked")
    public <E> Optional<Registry<E>> registry(ResourceKey<? extends Registry<? extends E>> key) {
        Registry<?> registry = HorizonRegistries.registry(key);
        if (registry == null) throw new UnsupportedOperationException("the registry " + key.location() + " isn't modelled (horizon-port-neoforge)");
        return Optional.of((Registry<E>) registry);
    }
}
