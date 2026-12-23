package net.minecraft.stats;

/** The stand-in for the game's StatsCounter: what statistics are (ServerStatsCounter). */
public abstract class StatsCounter {
    public abstract int getValue(Stat<?> stat);

    public <T> int getValue(StatType<T> type, T value) {
        return getValue(type.get(value));
    }
}
