package com.mojang.math;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public final class Transformation implements net.neoforged.neoforge.common.extensions.ITransformationExtension {
    public Transformation(org.joml.Vector3f p0, org.joml.Quaternionf p1, org.joml.Vector3f p2, org.joml.Quaternionf p3) {
        throw net.minecraft.HorizonRefused.of("com.mojang.math.Transformation.<init>");
    }
    public com.mojang.math.Transformation compose(com.mojang.math.Transformation p0) {
        throw net.minecraft.HorizonRefused.of("com.mojang.math.Transformation.compose");
    }
    public boolean equals(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("com.mojang.math.Transformation.equals");
    }
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("com.mojang.math.Transformation.hashCode");
    }
    public static com.mojang.math.Transformation identity() {
        throw net.minecraft.HorizonRefused.of("com.mojang.math.Transformation.identity");
    }
}
