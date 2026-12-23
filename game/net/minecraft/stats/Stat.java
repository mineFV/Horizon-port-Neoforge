package net.minecraft.stats;

import net.minecraft.world.scores.criteria.ObjectiveCriteria;

/** The stand-in for the game's Stat: a statistic of a player's: its type and what it counts (observed: essais' explore StatAwards). How it is shown isn't modelled. */
public class Stat<T> extends ObjectiveCriteria {
    private final StatType<T> type;
    private final T value;

    Stat(StatType<T> type, T value) {
        super(key(type.horizonId()) + ":" + key(type.horizonKey(value)));
        this.type = type;
        this.value = value;
    }

    private static String key(net.minecraft.resources.ResourceLocation id) {
        return id.toString().replace(':', '.');
    }

    public StatType<T> getType() {
        return type;
    }

    public T getValue() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Stat<?> stat && getName().equals(stat.getName());
    }

    @Override
    public int hashCode() {
        return getName().hashCode();
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.stats.Stat.toString");
    }
}
