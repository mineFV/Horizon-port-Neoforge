package net.minecraft.core;

import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;

/** Not the game's by that name: RegistryAccess.EMPTY, which has no registry. */
final class HorizonNoRegistries implements RegistryAccess.Frozen {
    @Override
    public <E> Optional<Registry<E>> registry(ResourceKey<? extends Registry<? extends E>> key) {
        return Optional.empty();
    }
}
