package net.minecraft.world;

/** The stand-in for the game's Nameable: a name, and a custom one none by default (observed). */
public interface Nameable {
    net.minecraft.network.chat.Component getName();

    /** Observed: whether getCustomName gives one. */
    default boolean hasCustomName() {
        return getCustomName() != null;
    }

    /** Observed: getName's. */
    default net.minecraft.network.chat.Component getDisplayName() {
        return getName();
    }

    /** Observed: none. */
    default net.minecraft.network.chat.Component getCustomName() {
        return null;
    }
}
