package net.minecraft.core;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface HolderSet extends java.lang.Iterable, net.neoforged.neoforge.common.extensions.IHolderSetExtension {
    boolean contains(net.minecraft.core.Holder p0);
    static net.minecraft.core.HolderSet.Direct direct(net.minecraft.core.Holder[] p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet.direct");
    }
    java.util.stream.Stream stream();

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static class Named extends net.minecraft.core.HolderSet.ListBacked {
        public Named(net.minecraft.core.HolderOwner p0, net.minecraft.tags.TagKey p1) {
            super();
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$Named.<init>");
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
        public ListBacked() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderSet$ListBacked.<init>");
        }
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
    }
}
