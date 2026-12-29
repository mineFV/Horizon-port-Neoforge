package net.minecraft.core;

/** Not the game's: a registry's holders by their values' numbers (Registry.asHolderIdMap). */
final class HorizonHolderIds<T> implements IdMap<Holder<T>> {
    private final Registry<T> registry;

    HorizonHolderIds(Registry<T> registry) {
        this.registry = registry;
    }

    @Override
    public int getId(Holder<T> value) {
        return registry.getId(value.value());
    }

    @Override
    public Holder<T> byId(int id) {
        return registry.getHolder(id).orElse(null);
    }

    @Override
    public int size() {
        return registry.size();
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public java.util.Iterator<Holder<T>> iterator() {
        return (java.util.Iterator) registry.holders().iterator();
    }
}
