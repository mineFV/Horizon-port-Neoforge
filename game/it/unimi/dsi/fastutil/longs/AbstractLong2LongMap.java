package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's AbstractLong2LongMap: its equality, hash and text, which go through its entries in its
 * table's order, refuse.
 */
public abstract class AbstractLong2LongMap extends AbstractLong2LongFunction implements Long2LongMap, java.io.Serializable {
    private static final long serialVersionUID = -4940583368468432370L;

    protected AbstractLong2LongMap() {}

    @Override
    public boolean equals(Object o) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.AbstractLong2LongMap.equals");
    }

    @Override
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.AbstractLong2LongMap.hashCode");
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.AbstractLong2LongMap.toString");
    }
}
