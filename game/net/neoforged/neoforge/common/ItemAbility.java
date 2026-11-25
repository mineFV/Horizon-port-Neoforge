package net.neoforged.neoforge.common;

/** The stand-in for NeoForge's ItemAbility: one for each name (get), its text "ItemAbility[name]" (observed). */
public final class ItemAbility {
    private static final java.util.Map<String, ItemAbility> ABILITIES = new java.util.concurrent.ConcurrentHashMap<>();

    private final String name;

    private ItemAbility(String name) {
        this.name = name;
    }

    /** The ability of a name: made the first time, the same one after. */
    public static ItemAbility get(String name) {
        return ABILITIES.computeIfAbsent(name, ItemAbility::new);
    }

    public String name() {
        return name;
    }

    @Override
    public String toString() {
        return "ItemAbility[" + name + "]";
    }
}
