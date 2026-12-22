package net.minecraft.core;

import com.mojang.datafixers.util.Either;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.stream.Stream;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.common.extensions.IHolderSetExtension;

/**
 * The stand-in for the game's HolderSet: several of a registry's holders, those a tag holds (Named) or listed (Direct),
 * observed (RegistryCodecProbe).
 */
public interface HolderSet<T> extends Iterable<Holder<T>>, IHolderSetExtension<T> {
    Stream<Holder<T>> stream();

    int size();

    /** A named set's tag, or a listed one's holders. */
    Either<TagKey<T>, List<Holder<T>>> unwrap();

    Holder<T> get(int index);

    boolean contains(Holder<T> holder);

    /** A named set's tag; none for others. */
    Optional<TagKey<T>> unwrapKey();

    @SafeVarargs
    static <T> Direct<T> direct(Holder<T>... holders) {
        return new Direct<>(List.of(holders));
    }

    static <T> Direct<T> direct(List<? extends Holder<T>> holders) {
        return new Direct<>(List.copyOf(holders));
    }

    /**
     * A registry's set of a tag (Registry.getOrCreateTag): what the tag holds now, in the tag's order, an immutable list
     * (HorizonRegistry.members).
     */
    class Named<T> extends ListBacked<T> {
        private final HolderOwner<T> owner;
        private final TagKey<T> key;

        Named(HolderOwner<T> owner, TagKey<T> key) {
            this.owner = owner;
            this.key = key;
        }

        public TagKey<T> key() {
            return key;
        }

        @Override
        @SuppressWarnings("unchecked")
        protected List<Holder<T>> contents() {
            return ((HorizonRegistryLookup<T>) owner).members(key);
        }

        @Override
        public Either<TagKey<T>, List<Holder<T>>> unwrap() {
            return Either.left(key);
        }

        @Override
        public Optional<TagKey<T>> unwrapKey() {
            return Optional.of(key);
        }

        /** Observed: whether the holder says it is in the tag. */
        @Override
        public boolean contains(Holder<T> holder) {
            return holder.is(key);
        }

        @Override
        public String toString() {
            return "NamedSet(" + key + ")[" + contents() + "]";
        }
    }

    /** The stand-in for HolderSet.ListBacked: a set over a list. */
    abstract class ListBacked<T> implements HolderSet<T> {
        public ListBacked() {}

        protected abstract List<Holder<T>> contents();

        @Override
        public int size() {
            return contents().size();
        }

        @Override
        public Spliterator<Holder<T>> spliterator() {
            return contents().spliterator();
        }

        @Override
        public Iterator<Holder<T>> iterator() {
            return contents().iterator();
        }

        @Override
        public Stream<Holder<T>> stream() {
            return contents().stream();
        }

        @Override
        public Holder<T> get(int index) {
            return contents().get(index);
        }
    }

    /** The stand-in for HolderSet.Direct: the holders listed, equal by them. */
    final class Direct<T> extends ListBacked<T> {
        private final List<Holder<T>> contents;
        private Set<Holder<T>> asSet;

        Direct(List<Holder<T>> contents) {
            this.contents = contents;
        }

        @Override
        protected List<Holder<T>> contents() {
            return contents;
        }

        @Override
        public Either<TagKey<T>, List<Holder<T>>> unwrap() {
            return Either.right(contents);
        }

        @Override
        public Optional<TagKey<T>> unwrapKey() {
            return Optional.empty();
        }

        /** Observed: whether one of them equals it. */
        @Override
        public boolean contains(Holder<T> holder) {
            if (asSet == null) asSet = Set.copyOf(contents);
            return asSet.contains(holder);
        }

        @Override
        public String toString() {
            return "DirectSet[" + contents + "]";
        }

        @Override
        public boolean equals(Object other) {
            return this == other || other instanceof Direct<?> direct && contents.equals(direct.contents);
        }

        @Override
        public int hashCode() {
            return contents.hashCode();
        }
    }
}
