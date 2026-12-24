package net.minecraft.core;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/** Not the game's: a registry's lookup without the values that aren't so (HolderLookup.RegistryLookup.filterElements), its tags left as they are. */
final class HorizonFilteredLookup<T> implements HolderLookup.RegistryLookup<T> {
    private final HolderLookup.RegistryLookup<T> of;
    private final Predicate<T> kept;

    HorizonFilteredLookup(HolderLookup.RegistryLookup<T> of, Predicate<T> kept) {
        this.of = of;
        this.kept = kept;
    }

    @Override
    public ResourceKey<? extends Registry<? extends T>> key() {
        return of.key();
    }

    @Override
    public Optional<Holder.Reference<T>> get(ResourceKey<T> key) {
        return of.get(key).filter(h -> kept.test(h.value()));
    }

    @Override
    public Optional<HolderSet.Named<T>> get(TagKey<T> tag) {
        return of.get(tag);
    }

    @Override
    public Stream<Holder.Reference<T>> listElements() {
        return of.listElements().filter(h -> kept.test(h.value()));
    }

    @Override
    public Stream<HolderSet.Named<T>> listTags() {
        return of.listTags();
    }
}
