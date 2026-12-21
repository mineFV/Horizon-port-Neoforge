package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's AbstractLong2DoubleMap: its equality, hash and text, which go through its entries in its
 * table's order, refuse.
 */
public abstract class AbstractLong2DoubleMap extends AbstractLong2DoubleFunction implements Long2DoubleMap, java.io.Serializable {
    private static final long serialVersionUID = -4940583368468432370L;

    protected AbstractLong2DoubleMap() {}

    @Override
    public boolean equals(Object o) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.AbstractLong2DoubleMap.equals");
    }

    @Override
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.AbstractLong2DoubleMap.hashCode");
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.AbstractLong2DoubleMap.toString");
    }
}
