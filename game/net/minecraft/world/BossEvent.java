package net.minecraft.world;

import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** The stand-in for the game's BossEvent: a bar at the top of the screen: its name, how full it is, its look. */
public abstract class BossEvent {
    private final UUID id;
    protected Component name;
    protected float progress;
    protected BossBarColor color;
    protected BossBarOverlay overlay;
    protected boolean darkenScreen;
    protected boolean playBossMusic;
    protected boolean createWorldFog;

    /** Full as it is made. */
    public BossEvent(UUID id, Component name, BossBarColor color, BossBarOverlay overlay) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.overlay = overlay;
        this.progress = 1.0F;
    }

    public UUID getId() {
        return id;
    }

    public Component getName() {
        return name;
    }

    public void setName(Component name) {
        this.name = name;
    }

    public float getProgress() {
        return progress;
    }

    public void setProgress(float progress) {
        this.progress = progress;
    }

    public BossBarColor getColor() {
        return color;
    }

    public void setColor(BossBarColor color) {
        this.color = color;
    }

    public BossBarOverlay getOverlay() {
        return overlay;
    }

    public void setOverlay(BossBarOverlay overlay) {
        this.overlay = overlay;
    }

    public boolean shouldDarkenScreen() {
        return darkenScreen;
    }

    public BossEvent setDarkenScreen(boolean darkenSky) {
        darkenScreen = darkenSky;
        return this;
    }

    public boolean shouldPlayBossMusic() {
        return playBossMusic;
    }

    public BossEvent setPlayBossMusic(boolean playEndBossMusic) {
        playBossMusic = playEndBossMusic;
        return this;
    }

    public BossEvent setCreateWorldFog(boolean createFog) {
        createWorldFog = createFog;
        return this;
    }

    public boolean shouldCreateWorldFog() {
        return createWorldFog;
    }

    /** The stand-in for BossEvent.BossBarColor (observed: probe/SmallProbe). */
    public enum BossBarColor {
        PINK("pink", ChatFormatting.RED),
        BLUE("blue", ChatFormatting.BLUE),
        RED("red", ChatFormatting.DARK_RED),
        GREEN("green", ChatFormatting.GREEN),
        YELLOW("yellow", ChatFormatting.YELLOW),
        PURPLE("purple", ChatFormatting.DARK_BLUE),
        WHITE("white", ChatFormatting.WHITE);

        private final String name;
        private final ChatFormatting formatting;

        BossBarColor(String name, ChatFormatting formatting) {
            this.name = name;
            this.formatting = formatting;
        }

        public ChatFormatting getFormatting() {
            return formatting;
        }

        public String getName() {
            return name;
        }

        /** White for one there is none of. */
        public static BossBarColor byName(String name) {
            for (BossBarColor one : values()) if (one.name.equals(name)) return one;
            return WHITE;
        }
    }

    /** The stand-in for BossEvent.BossBarOverlay. */
    public enum BossBarOverlay {
        PROGRESS("progress"),
        NOTCHED_6("notched_6"),
        NOTCHED_10("notched_10"),
        NOTCHED_12("notched_12"),
        NOTCHED_20("notched_20");

        private final String name;

        BossBarOverlay(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public static BossBarOverlay byName(String name) {
            for (BossBarOverlay one : values()) if (one.name.equals(name)) return one;
            return PROGRESS;
        }
    }
}
