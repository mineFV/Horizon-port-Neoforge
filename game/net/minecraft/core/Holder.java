package net.minecraft.core;

import net.neoforged.neoforge.common.extensions.IHolderExtension;

/** The stand-in for the game's Holder: a value of a registry, as a DeferredHolder holds one, or a value alone (Direct). */
public interface Holder<T> extends IHolderExtension<T> {
    T value();

    /** A holder of a value alone, no registry's (observed, RegistryCodecProbe). */
    static <T> Holder<T> direct(T value) {
        return new Direct<>(value);
    }

    /** Whether it holds a registry's value by its key (REFERENCE) or a value alone (DIRECT): observed. */
    Kind kind();

    /** The stand-in for Holder.Kind. */
    enum Kind {
        REFERENCE,
        DIRECT
    }

    boolean isBound();

    boolean is(net.minecraft.resources.ResourceLocation id);

    boolean is(net.minecraft.resources.ResourceKey<T> key);

    boolean is(java.util.function.Predicate<net.minecraft.resources.ResourceKey<T>> test);

    boolean is(Holder<T> other);

    java.util.Optional<net.minecraft.resources.ResourceKey<T>> unwrapKey();

    /** Observed (`standins --horizon-src`): its key's id, else "[unregistered]". */
    default String getRegisteredName() {
        return unwrapKey().map(k -> k.location().toString()).orElse("[unregistered]");
    }

    /** Whether one of that owner may write it by its name: one alone anywhere, a registry's in its own. */
    boolean canSerializeIn(HolderOwner<T> owner);

    /** Whether its value is in a tag, as the tags were given (HorizonTags). */
    boolean is(net.minecraft.tags.TagKey<T> tag);

    /** The tags its value is in, as given (HorizonTags), by their ids' order: the game's order changes from run to run. */
    java.util.stream.Stream<net.minecraft.tags.TagKey<T>> tags();

    /** The stand-in for Holder.Reference: a registered value with its key. */
    class Reference<T> implements Holder<T> {
        private net.minecraft.resources.ResourceKey<T> key;
        private final T value;

        /** HorizonRegistries': the game's own constructor binds it to a registry. */
        public Reference(net.minecraft.resources.ResourceKey<T> key, T value) {
            this.key = key;
            this.value = value;
        }

        /** HorizonRegistries': an intrusive holder's key, once its value is registered. Not the game's API. */
        public void horizonBind(net.minecraft.resources.ResourceKey<T> key) {
            this.key = key;
        }

        /**
         * Observed: an intrusive holder whose value isn't registered yet has none, and says so (unwrapKey too). The
         * game's text then names the registry's holder owner, an object of its own whose text is its identity: here the
         * registry's.
         */
        public net.minecraft.resources.ResourceKey<T> key() {
            if (key == null) throw new IllegalStateException("Trying to access unbound value '" + value + "' from registry " + net.neoforged.neoforge.registries.HorizonRegistries.intrusiveOwner(value));
            return key;
        }

        @Override
        public boolean canSerializeIn(HolderOwner<T> owner) {
            // Its registry's; an owner that isn't one of a registry's lookup may be a mod's own.
            if (owner instanceof HolderLookup.RegistryLookup<?> lookup) return key != null && lookup.key().location().equals(key.registry());
            return owner != null;
        }

        @Override
        public Kind kind() {
            return Kind.REFERENCE;
        }

        @Override
        public T value() {
            return value;
        }

        @Override
        public boolean is(net.minecraft.resources.ResourceLocation id) {
            return key.location().equals(id);
        }

        @Override
        public boolean isBound() {
            return key != null && value != null;
        }

        @Override
        public boolean is(net.minecraft.resources.ResourceKey<T> other) {
            return key == other;
        }

        @Override
        public boolean is(java.util.function.Predicate<net.minecraft.resources.ResourceKey<T>> test) {
            return test.test(key);
        }

        /** Observed: whether it is that holder (a DeferredHolder of it is too: its key's). */
        @Override
        public boolean is(Holder<T> other) {
            return this == other || other instanceof net.neoforged.neoforge.registries.DeferredHolder<?, ?> d && d.getKey() == key;
        }

        @Override
        public java.util.Optional<net.minecraft.resources.ResourceKey<T>> unwrapKey() {
            return java.util.Optional.of(key());
        }

        @Override
        public boolean is(net.minecraft.tags.TagKey<T> tag) {
            return net.minecraft.tags.HorizonTags.is(key, tag);
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public java.util.stream.Stream<net.minecraft.tags.TagKey<T>> tags() {
            return (java.util.stream.Stream) net.minecraft.tags.HorizonTags.tags(key).stream();
        }

        /** What a data map gives its key (HorizonDataMaps). */
        @Override
        public <A> A getData(net.neoforged.neoforge.registries.datamaps.DataMapType<T, A> type) {
            return net.neoforged.neoforge.registries.datamaps.HorizonDataMaps.value(key().registry(), type, key());
        }

        /** Observed in a server (`standins --horizon-src`): "Reference{" key "=" value "}". */
        @Override
        public String toString() {
            return "Reference{" + key + "=" + value + "}";
        }

        /**
         * Observed: itself, and a DeferredHolder of its key (RegistryCodecProbe). The stand-ins make one for each value
         * (the game's builtInRegistryHolder), so another reference of its key isn't met here.
         */
        @Override
        public boolean equals(Object other) {
            return this == other || other instanceof Holder<?> holder && holder.kind() == Kind.REFERENCE && holder.unwrapKey().orElse(null) == (Object) key;
        }

        /** Observed: its key's. */
        @Override
        public int hashCode() {
            return key.hashCode();
        }
    }

    /** The stand-in for Holder.Direct: a value alone. Observed (RegistryCodecProbe): no key, no tag, bound, its text. */
    record Direct<T>(T value) implements Holder<T> {
        @Override
        public boolean canSerializeIn(HolderOwner<T> owner) {
            return true;
        }

        @Override
        public Kind kind() {
            return Kind.DIRECT;
        }

        @Override
        public boolean isBound() {
            return true;
        }

        @Override
        public boolean is(net.minecraft.resources.ResourceLocation id) {
            return false;
        }

        @Override
        public boolean is(net.minecraft.resources.ResourceKey<T> key) {
            return false;
        }

        @Override
        public boolean is(java.util.function.Predicate<net.minecraft.resources.ResourceKey<T>> test) {
            return false;
        }

        /** Observed: whether the other's value equals its own. */
        @Override
        public boolean is(Holder<T> other) {
            return value.equals(other.value());
        }

        @Override
        public boolean is(net.minecraft.tags.TagKey<T> tag) {
            return false;
        }

        @Override
        public java.util.Optional<net.minecraft.resources.ResourceKey<T>> unwrapKey() {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.stream.Stream<net.minecraft.tags.TagKey<T>> tags() {
            return java.util.stream.Stream.of();
        }

        @Override
        public String toString() {
            return "Direct{" + value + "}";
        }
    }
}
