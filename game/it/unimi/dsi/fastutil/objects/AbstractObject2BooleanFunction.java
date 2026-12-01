package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's AbstractObject2BooleanFunction: made (an empty map), as Mekanism's construction makes one
 * (TransmitterNetworkRegistry's initializer); its other members, made from its signatures, refusing.
 */
public abstract class AbstractObject2BooleanFunction implements it.unimi.dsi.fastutil.objects.Object2BooleanFunction, java.io.Serializable {
    protected AbstractObject2BooleanFunction() {
    }
}
