package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's AbstractObject2BooleanMap: made (an empty map), as Mekanism's construction makes one
 * (TransmitterNetworkRegistry's initializer); its other members, made from its signatures, refusing.
 */
public abstract class AbstractObject2BooleanMap extends it.unimi.dsi.fastutil.objects.AbstractObject2BooleanFunction implements it.unimi.dsi.fastutil.objects.Object2BooleanMap, java.io.Serializable {
    protected AbstractObject2BooleanMap() {
        super();
    }
    public boolean equals(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.AbstractObject2BooleanMap.equals");
    }
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.AbstractObject2BooleanMap.hashCode");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.AbstractObject2BooleanMap.toString");
    }
}
