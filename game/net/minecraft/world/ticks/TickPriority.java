package net.minecraft.world.ticks;

/** The stand-in for the game's TickPriority: which of the ticks of one moment come first (compared: probe/PlantProbe). */
public enum TickPriority {
    EXTREMELY_HIGH(-3), VERY_HIGH(-2), HIGH(-1), NORMAL(0), LOW(1), VERY_LOW(2), EXTREMELY_LOW(3);

    private final int value;

    TickPriority(int value) {
        this.value = value;
    }

    /** The one of a number, or the first or the last. */
    public static TickPriority byValue(int priority) {
        for (TickPriority one : values()) if (one.value == priority) return one;
        return priority < EXTREMELY_HIGH.value ? EXTREMELY_HIGH : EXTREMELY_LOW;
    }

    public int getValue() {
        return value;
    }
}
