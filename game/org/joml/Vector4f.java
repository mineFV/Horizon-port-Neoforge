package org.joml;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class Vector4f implements java.io.Externalizable, java.lang.Cloneable, org.joml.Vector4fc {
    public float x;
    public float y;
    public float z;
    public Vector4f() {
        throw net.minecraft.HorizonRefused.of("org.joml.Vector4f.<init>");
    }
    public java.lang.Object clone() {
        throw net.minecraft.HorizonRefused.of("org.joml.Vector4f.clone");
    }
    public boolean equals(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("org.joml.Vector4f.equals");
    }
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("org.joml.Vector4f.hashCode");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("org.joml.Vector4f.toString");
    }
    public void readExternal(java.io.ObjectInput p0) {
        throw net.minecraft.HorizonRefused.of("org.joml.Vector4f.readExternal");
    }
    public void writeExternal(java.io.ObjectOutput p0) {
        throw net.minecraft.HorizonRefused.of("org.joml.Vector4f.writeExternal");
    }
}
