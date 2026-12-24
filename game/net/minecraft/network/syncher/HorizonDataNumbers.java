package net.minecraft.network.syncher;

import java.util.HashMap;
import java.util.Map;

/**
 * Not the game's: the numbers of what an entity's class shows its clients. A class's own come after those of the classes above it; how many
 * the game's have was observed (probe/OwnEntityProbe: a class on each).
 */
final class HorizonDataNumbers {
    private HorizonDataNumbers() {}

    /** The last number given to a class of the mod's. */
    private static final Map<Class<?>, Integer> LAST = new HashMap<>();

    private static int ofTheGame(String name) {
        switch (name.substring(name.lastIndexOf('.') + 1)) {
            case "Entity":
            case "Projectile":
            case "LightningBolt":
            case "ExperienceOrb":
                return 8;
            case "ItemEntity":
                return 9;
            case "LivingEntity":
                return 15;
            case "Mob":
            case "PathfinderMob":
            case "AbstractGolem":
                return 16;
            case "AgeableMob":
            case "Animal":
            case "Cow":
                return 17;
            default:
                throw new UnsupportedOperationException("how many data " + name + " shows its clients isn't modelled (horizon-port-neoforge)");
        }
    }

    /** Whether a class is the mod's: one of the game's has the game's data alone, which are Horizon's. */
    static boolean own(Class<?> of) {
        return !of.getName().startsWith("net.minecraft.") && !of.getName().startsWith("net.neoforged.");
    }

    /** How many a class has, those above it counted. */
    static int count(Class<?> of) {
        for (Class<?> c = of; c != null; c = c.getSuperclass()) {
            Integer last = LAST.get(c);
            if (last != null) return last + 1;
            if (c.getName().startsWith("net.minecraft.")) return ofTheGame(c.getName());
        }
        throw new IllegalArgumentException(of + " is no entity's class");
    }

    /** How many of them are the game's. */
    static int game(Class<?> of) {
        for (Class<?> c = of; c != null; c = c.getSuperclass()) if (c.getName().startsWith("net.minecraft.")) return ofTheGame(c.getName());
        throw new IllegalArgumentException(of + " is no entity's class");
    }

    static int next(Class<?> of) {
        int number = count(of);
        LAST.put(of, number);
        return number;
    }
}
