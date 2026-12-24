package net.minecraft.world.level.dimension;

import java.util.OptionalLong;

/**
 * The stand-in for the game's DimensionType: what Horizon says of a level's dimension type (HorizonDimensions, from
 * "dimensiontype"), its height limits, and the time of day it gives a day time, observed (`standins`,
 * probe/SkyProbe.java). Not here: a dimension type of a mod's making (the game's constructor), its codecs, the moon,
 * the monsters' settings. What Horizon doesn't say of it (whether it is natural, whether beds work, whether water boils away, the
 * hour of a fixed time, but for the game's own three; its effects) refuses, and so does comparing two that aren't the same
 * object, or its text, which need all of it.
 */
public record DimensionType(String horizonId, boolean horizonFixed, boolean hasSkyLight, boolean hasCeiling, double coordinateScale, boolean respawnAnchorWorks,
        int minY, int height, int logicalHeight, float ambientLight) {
    public static final int BITS_FOR_Y = 12;
    public static final int MIN_HEIGHT = 16;
    public static final int Y_SIZE = 4064;
    public static final int MAX_Y = 2031;
    public static final int MIN_Y = -2032;
    public static final int WAY_ABOVE_MAX_Y = 32496;
    public static final int WAY_BELOW_MIN_Y = -32512;

    public boolean hasFixedTime() {
        return horizonFixed;
    }

    /**
     * The time its sky stays at, none when it goes on. Horizon says only whether it does: the game's Nether and End
     * stay at 18000 and 6000 (observed in a server of 1.21.1), another dimension type's hour refuses.
     */
    public OptionalLong fixedTime() {
        if (!horizonFixed) return OptionalLong.empty();
        if (horizonId.equals("minecraft:the_nether")) return OptionalLong.of(18000);
        if (horizonId.equals("minecraft:the_end")) return OptionalLong.of(6000);
        throw new UnsupportedOperationException("the hour the sky of " + horizonId + " stays at isn't known (horizon-port-neoforge)");
    }

    /**
     * The time of day a day time gives, 0 at noon (tick 6000), 0.5 at midnight, or its fixed time's: horizonTimeOfDay.
     */
    public float timeOfDay(long dayTime) {
        return horizonTimeOfDay(fixedTime().orElse(dayTime));
    }

    /**
     * Found from the game's answers alone (1.21.1's, every tick of a day, 2026-12-21): with d the part of the day gone
     * since noon, they fit 1/6 + 2 d / 3 - cos(pi d) / 6, and (2 d + 1/2 - cos(pi d) / 2) / 3 with its sum made a float
     * before it is divided gives each of the 24000 exactly, and 4000 more taken over all the longs.
     */
    public static float horizonTimeOfDay(long dayTime) {
        double days = dayTime / 24000.0 - 0.25, d = days - Math.floor(days);
        return (float) (d * 2.0 + (0.5 - Math.cos(d * Math.PI) / 2.0)) / 3.0F;
    }

    /** The game's own three (observed: VirtualsProbe); another's isn't told by Horizon. */
    private boolean games(String what, boolean overworld, boolean nether, boolean end) {
        return switch (horizonId) {
            case "minecraft:overworld" -> overworld;
            case "minecraft:the_nether" -> nether;
            case "minecraft:the_end" -> end;
            default -> throw unknown(what);
        };
    }

    public boolean ultraWarm() {
        return games("ultraWarm", false, true, false);
    }

    public boolean natural() {
        return games("natural", true, false, false);
    }

    public boolean bedWorks() {
        return games("bedWorks", true, false, false);
    }

    public net.minecraft.resources.ResourceLocation effectsLocation() {
        throw unknown("effectsLocation");
    }

    private UnsupportedOperationException unknown(String what) {
        return new UnsupportedOperationException("a dimension type's " + what + " isn't asked of Horizon (horizon-port-neoforge): " + horizonId);
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof DimensionType)) return false;
        throw unknown("equality with another one");
    }

    @Override
    public int hashCode() {
        throw unknown("hash");
    }

    @Override
    public String toString() {
        throw unknown("text");
    }
}
