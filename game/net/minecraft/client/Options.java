package net.minecraft.client;

/** The stand-in for the game's Options: the player's, Horizon's own ("option"); those a mod's screen reads. */
public class Options {
    public boolean advancedItemTooltips;
    public boolean hideGui;
    /** The game's own keys, not the player's (observed, ClientProbe). */
    public final KeyMapping keyPickItem = new KeyMapping("key.pickItem", com.mojang.blaze3d.platform.InputConstants.Type.MOUSE, 2, "key.categories.gameplay");

    Options() {}

    /** The colour behind a text: black, as see-through as the player's options have it (observed, ClientProbe: half of it at the game's own). */
    public int getBackgroundColor(float opacity) {
        return (int) (opacity * 255.0F) << 24 & -16777216;
    }

    public OptionInstance<Boolean> touchscreen() {
        return new OptionInstance<>(false);
    }

    public OptionInstance<Double> gamma() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.Options.gamma");
    }

    public CameraType getCameraType() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.Options.getCameraType");
    }

    public final float getSoundSourceVolume(net.minecraft.sounds.SoundSource category) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.Options.getSoundSourceVolume");
    }

    public OptionInstance<Boolean> showSubtitles() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.Options.showSubtitles");
    }
}
