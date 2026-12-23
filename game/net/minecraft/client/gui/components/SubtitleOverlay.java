package net.minecraft.client.gui.components;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class SubtitleOverlay implements net.minecraft.client.sounds.SoundEventListener {
    public java.util.List audibleSubtitles;
    public SubtitleOverlay(net.minecraft.client.Minecraft p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.SubtitleOverlay.<init>");
    }
    public void onPlaySound(net.minecraft.client.resources.sounds.SoundInstance p0, net.minecraft.client.sounds.WeighedSoundEvents p1, float p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.SubtitleOverlay.onPlaySound");
    }
}
