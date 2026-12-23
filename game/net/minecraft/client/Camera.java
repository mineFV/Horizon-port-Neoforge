package net.minecraft.client;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class Camera {
    public Camera() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.Camera.<init>");
    }
    public net.minecraft.world.entity.Entity getEntity() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.Camera.getEntity");
    }
    public net.minecraft.world.phys.Vec3 getPosition() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.Camera.getPosition");
    }
    public org.joml.Quaternionf rotation() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.Camera.rotation");
    }
}
