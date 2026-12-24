package net.minecraft.client;

/** The stand-in for the game's Options: the player's, Horizon's own ("option"); those a mod's screen reads. */
public class Options {
    public boolean advancedItemTooltips;
    public boolean hideGui;
    /** The game's own keys, not the player's (observed, ClientProbe). */
    public final KeyMapping keyInventory = key("key.inventory", 69, "key.categories.inventory"), keySwapOffhand = key("key.swapOffhand", 70, "key.categories.inventory"),
            keyDrop = key("key.drop", 81, "key.categories.inventory");
    public final KeyMapping[] keyHotbarSlots = new KeyMapping[9];
    public final KeyMapping keyPickItem = new KeyMapping("key.pickItem", com.mojang.blaze3d.platform.InputConstants.Type.MOUSE, 2, "key.categories.gameplay");

    Options() {
        for (int i = 0; i < 9; i++) keyHotbarSlots[i] = key("key.hotbar." + (i + 1), 49 + i, "key.categories.inventory");
    }

    private static KeyMapping key(String name, int key, String category) {
        return new KeyMapping(name, com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, key, category);
    }

    /** The colour behind a text: black, as see-through as the player's options have it (observed, ClientProbe: half of it at the game's own). */
    public int getBackgroundColor(float opacity) {
        return (int) (opacity * 255.0F) << 24 & -16777216;
    }

    public OptionInstance<Boolean> touchscreen() {
        return new OptionInstance<>(false);
    }

    public OptionInstance<Double> gamma() {
        return new OptionInstance<>(Double.parseDouble(option("brightness")));
    }

    public CameraType getCameraType() {
        return CameraType.valueOf(option("camera"));
    }

    /** The whole's as the player's options have it; a kind's own isn't given by Horizon: as loud as the game's own options have each, which Horizon's lower as it plays the sound. */
    public final float getSoundSourceVolume(net.minecraft.sounds.SoundSource category) {
        return category == net.minecraft.sounds.SoundSource.MASTER ? Float.parseFloat(option("volume")) : 1.0F;
    }

    public OptionInstance<Boolean> showSubtitles() {
        return new OptionInstance<>(option("subtitles").equals("true"));
    }

    /** How many particles the player wants. */
    public OptionInstance<ParticleStatus> particles() {
        return new OptionInstance<>(ParticleStatus.byId(Integer.parseInt(option("particles"))));
    }

    /** One of the player's, as Horizon has it. */
    private static String option(String name) {
        String said = net.minecraft.world.level.HorizonAsk.ask("option " + name);
        if (said == null) throw new IllegalStateException("no client says its option " + name);
        return said;
    }
}
