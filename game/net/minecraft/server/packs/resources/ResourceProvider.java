package net.minecraft.server.packs.resources;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's ResourceProvider: files by their ids. */
@FunctionalInterface
public interface ResourceProvider {
    Optional<Resource> getResource(ResourceLocation location);

    default Resource getResourceOrThrow(ResourceLocation location) throws FileNotFoundException {
        Optional<Resource> found = getResource(location);
        if (found.isEmpty()) throw new FileNotFoundException(location.toString());
        return found.get();
    }

    default InputStream open(ResourceLocation location) throws IOException {
        return getResourceOrThrow(location).open();
    }
}
