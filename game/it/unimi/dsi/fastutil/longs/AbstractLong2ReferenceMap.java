package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's AbstractLong2ReferenceMap: its equality, hash and text refuse (not modelled). */
public abstract class AbstractLong2ReferenceMap<V> extends AbstractLong2ReferenceFunction<V> implements Long2ReferenceMap<V>, java.io.Serializable {
    protected AbstractLong2ReferenceMap() {}

    @Override
    public boolean equals(Object o) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.AbstractLong2ReferenceMap.equals");
    }

    @Override
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.AbstractLong2ReferenceMap.hashCode");
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.AbstractLong2ReferenceMap.toString");
    }
}
