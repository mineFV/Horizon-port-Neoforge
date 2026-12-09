package net.minecraft.core;

/**
 * Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run; a
 * registry's named set of a tag is made (Named).
 */
public interface HolderSet extends java.lang.Iterable, net.neoforged.neoforge.common.extensions.IHolderSetExtension {
    boolean contains(net.minecraft.core.Holder p0);
    static net.minecraft.core.HolderSet.Direct direct(net.minecraft.core.Holder[] p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet.direct");
    }
    java.util.stream.Stream stream();

    /** A named set's tag; none for others. */
    java.util.Optional unwrapKey();

    /**
     * A registry's set of a tag (Registry.getOrCreateTag): made, its tag known; its contents aren't modelled (the
     * server's tags aren't), so what asks them refuses.
     */
    public static class Named extends net.minecraft.core.HolderSet.ListBacked {
        private final net.minecraft.core.HolderOwner owner;
        private final net.minecraft.tags.TagKey key;

        Named(net.minecraft.core.HolderOwner p0, net.minecraft.tags.TagKey p1) {
            super();
            this.owner = p0;
            this.key = p1;
        }

        public net.minecraft.tags.TagKey key() {
            return key;
        }

        public java.util.Optional unwrapKey() {
            return java.util.Optional.of(key);
        }
        public boolean contains(net.minecraft.core.Holder p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$Named.contains");
        }
        public java.lang.String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$Named.toString");
        }
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static abstract class ListBacked implements net.minecraft.core.HolderSet {
        public ListBacked() {}
        public net.minecraft.core.Holder get(int p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$ListBacked.get");
        }
        public java.util.Iterator iterator() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$ListBacked.iterator");
        }
        public int size() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$ListBacked.size");
        }
        public java.util.stream.Stream stream() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$ListBacked.stream");
        }
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static final class Direct extends net.minecraft.core.HolderSet.ListBacked {
        public Direct(java.util.List p0) {
            super();
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$Direct.<init>");
        }
        public boolean equals(java.lang.Object p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$Direct.equals");
        }
        public int hashCode() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$Direct.hashCode");
        }
        public java.lang.String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$Direct.toString");
        }
        public boolean contains(net.minecraft.core.Holder p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$Direct.contains");
        }
        public java.util.Optional unwrapKey() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$Direct.unwrapKey");
        }
    }
}
