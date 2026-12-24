package net.minecraft.server.packs.resources;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/** Not the game's: the resource manager the bridge gives a reload listener, whose files can't be read here. */
public final class HorizonResources implements ResourceManager {
    @Override
    public Optional<Resource> getResource(ResourceLocation location) {
        throw new UnsupportedOperationException("a data pack's files aren't modelled: " + location + " (horizon-port-neoforge)");
    }
}
