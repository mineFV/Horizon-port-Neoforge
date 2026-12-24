package net.neoforged.neoforge.registries;

import java.util.Iterator;
import net.minecraft.core.Registry;

/** Not NeoForge's: the registries modelled, one by one (HorizonRegistries.all); there are more in the game, which asking past them says. */
final class HorizonRegistryIterator implements Iterator<Registry<?>> {
    private final Iterator<Registry<?>> known;

    HorizonRegistryIterator(Iterator<Registry<?>> known) {
        this.known = known;
    }

    @Override
    public boolean hasNext() {
        if (known.hasNext()) return true;
        throw new UnsupportedOperationException("the game's other registries aren't modelled (horizon-port-neoforge): BuiltInRegistries.REGISTRY");
    }

    @Override
    public Registry<?> next() {
        return known.next();
    }
}
