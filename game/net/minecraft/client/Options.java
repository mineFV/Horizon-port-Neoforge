package net.minecraft.client;

/** The stand-in for the game's Options: the player's, Horizon's own ("option"); those a mod's screen reads. */
public class Options {
    public boolean advancedItemTooltips;
    public boolean hideGui;
    /** The game's own keys (after Horizon's keybinds.rs, MIT; those a mod's screens show observed, ClientProbe), each as the player has it. */
    public final KeyMapping keyUp = key("key.forward", 87, "movement"), keyLeft = key("key.left", 65, "movement"), keyDown = key("key.back", 83, "movement"), keyRight = key("key.right", 68, "movement"),
            keyJump = key("key.jump", 32, "movement"), keyShift = key("key.sneak", 340, "movement"), keySprint = key("key.sprint", 341, "movement"),
            keyInventory = key("key.inventory", 69, "inventory"), keySwapOffhand = key("key.swapOffhand", 70, "inventory"), keyDrop = key("key.drop", 81, "inventory"),
            keyUse = mouse("key.use", 1, "gameplay"), keyAttack = mouse("key.attack", 0, "gameplay"), keyPickItem = mouse("key.pickItem", 2, "gameplay"),
            keyChat = key("key.chat", 84, "multiplayer"), keyPlayerList = key("key.playerlist", 258, "multiplayer"), keyCommand = key("key.command", 47, "multiplayer"),
            keySocialInteractions = key("key.socialInteractions", 80, "multiplayer"), keyScreenshot = key("key.screenshot", 291, "misc"), keyTogglePerspective = key("key.togglePerspective", 294, "misc"),
            keySmoothCamera = key("key.smoothCamera", -1, "misc"), keyFullscreen = key("key.fullscreen", 300, "misc"), keySpectatorOutlines = key("key.spectatorOutlines", -1, "misc"),
            keyAdvancements = key("key.advancements", 76, "misc"), keySaveHotbarActivator = key("key.saveToolbarActivator", 67, "creative"), keyLoadHotbarActivator = key("key.loadToolbarActivator", 88, "creative");
    public final KeyMapping[] keyHotbarSlots = new KeyMapping[9];

    Options() {
        for (int i = 0; i < 9; i++) keyHotbarSlots[i] = key("key.hotbar." + (i + 1), 49 + i, "inventory");
    }

    private static KeyMapping key(String name, int key, String category) {
        return new HorizonGameKey(name, com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, key, "key.categories." + category);
    }

    private static KeyMapping mouse(String name, int button, String category) {
        return new HorizonGameKey(name, com.mojang.blaze3d.platform.InputConstants.Type.MOUSE, button, "key.categories." + category);
    }

    /** How much what one does widens or narrows what they see: as the game's own options have it, Horizon not saying the player's. */
    public OptionInstance<Double> fovEffectScale() {
        return new OptionInstance<>(1.0);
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
