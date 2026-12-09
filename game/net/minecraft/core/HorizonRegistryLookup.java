package net.minecraft.core;

/**
 * Not the game's: a registry's lookup (Registry.asLookup), which owns its holders. Made, its registry known; what it
 * lists or finds isn't modelled (each question refuses).
 */
public final class HorizonRegistryLookup implements HolderLookup.RegistryLookup {
    private final net.minecraft.resources.ResourceKey<?> registry;

    HorizonRegistryLookup(net.minecraft.resources.ResourceKey<?> registry) {
        this.registry = registry;
    }

    /** Its registry's key. */
    public net.minecraft.resources.ResourceKey<?> key() {
        return registry;
    }

    @Override
    public HolderLookup.RegistryLookup filterElements(java.util.function.Predicate p0) {
        throw new UnsupportedOperationException("the lookup of " + registry.location() + ": filtering isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("the lookup of " + registry.location() + ": its text isn't modelled (horizon-port-neoforge)");
    }
}
