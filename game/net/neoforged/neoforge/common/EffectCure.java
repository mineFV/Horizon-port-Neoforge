package net.neoforged.neoforge.common;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The stand-in for NeoForge's EffectCure: what takes effects off, one for each name (observed: probe/EffectProbe). */
public final class EffectCure {
    private static final Map<String, EffectCure> CURES = new ConcurrentHashMap<>();
    public static com.mojang.serialization.Codec<EffectCure> CODEC = com.mojang.serialization.Codec.STRING.xmap(EffectCure::get, EffectCure::name);
    private final String name;

    private EffectCure(String name) {
        this.name = name;
    }

    public static Collection<EffectCure> getAllCures() {
        return Collections.unmodifiableCollection(CURES.values());
    }

    public static EffectCure get(String name) {
        return CURES.computeIfAbsent(name, EffectCure::new);
    }

    public String name() {
        return name;
    }

    @Override
    public String toString() {
        return "EffectCure[" + name + "]";
    }
}
