package net.minecraft.client.resources.sounds;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class Sound implements net.minecraft.client.sounds.Weighted {
    protected Sound() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.sounds.Sound.<init>");
    }
    public int getAttenuationDistance() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.sounds.Sound.getAttenuationDistance");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.sounds.Sound.toString");
    }
}
