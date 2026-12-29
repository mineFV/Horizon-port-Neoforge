package net.minecraft.commands;

import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/** Not the game's: the registries of another, as a command's arguments read them. */
record HorizonBuildContext(HolderLookup.Provider of) implements CommandBuildContext {
    @Override
    public <T> Optional<HolderLookup.RegistryLookup<T>> lookup(ResourceKey<? extends Registry<? extends T>> registryKey) {
        return of.lookup(registryKey);
    }
}
