package net.minecraft.stats;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's StatType: the statistics of a kind, one for each thing of its registry (observed: essais' explore StatAwards). */
public class StatType<T> implements Iterable<Stat<T>> {
    private final Registry<T> registry;
    private final ResourceLocation id;
    private final Map<T, Stat<T>> stats = new HashMap<>();

    /** Not the game's constructor: `id`, its own in the registry of statistics' types; the registry of the custom ones, of their ids themselves, isn't modelled (null). */
    StatType(Registry<T> registry, String id) {
        this.registry = registry;
        this.id = ResourceLocation.withDefaultNamespace(id);
    }

    ResourceLocation horizonId() {
        return id;
    }

    public Registry<T> getRegistry() {
        if (registry == null) throw net.minecraft.HorizonRefused.of("net.minecraft.stats.StatType.getRegistry, the custom ones'");
        return registry;
    }

    ResourceLocation horizonKey(T value) {
        return registry == null ? (ResourceLocation) value : registry.getKey(value);
    }

    public Stat<T> get(T value) {
        return stats.computeIfAbsent(value, v -> new Stat<>(this, v));
    }

    @Override
    public Iterator<Stat<T>> iterator() {
        return stats.values().iterator();
    }

    /** Not the game's: that statistic as Horizon names it: its type and what it counts. */
    public static String horizonName(Stat<?> stat) {
        return named(stat);
    }

    private static <T> String named(Stat<T> stat) {
        return stat.getType().id.getPath() + " " + stat.getType().horizonKey(stat.getValue());
    }
}
