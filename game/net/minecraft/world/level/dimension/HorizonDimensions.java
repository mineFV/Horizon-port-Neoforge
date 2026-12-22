package net.minecraft.world.level.dimension;

/**
 * Not the game's: the dimension types of Horizon's levels, one object for each (as Level.dimensionType gives the same
 * object each time, observed), made from what Horizon says of one (HorizonWorld.dimensionType).
 */
public final class HorizonDimensions {
    private HorizonDimensions() {}

    private static final java.util.Map<String, DimensionType> KNOWN = new java.util.HashMap<>();

    /**
     * The dimension type of this answer: its id, whether its time is fixed, whether it has a sky light, a ceiling, its
     * coordinates' scale (a double's bits), whether respawn anchors work, its lowest y, height and logical height, its
     * ambient light (a float's bits), one space between each.
     */
    public static synchronized DimensionType of(String answer) {
        DimensionType known = KNOWN.get(answer);
        if (known != null) return known;
        String[] p = answer.split(" ");
        DimensionType made = new DimensionType(p[0], p[1].equals("true"), p[2].equals("true"), p[3].equals("true"), Double.longBitsToDouble(Long.parseLong(p[4])), p[5].equals("true"),
                Integer.parseInt(p[6]), Integer.parseInt(p[7]), Integer.parseInt(p[8]), Float.intBitsToFloat(Integer.parseInt(p[9])));
        KNOWN.put(answer, made);
        return made;
    }
}
