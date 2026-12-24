package net.minecraft.core;

/** Not the game's: who lists the whole of one of the game's registries (HorizonGameWhole). */
public interface HorizonWhole {
    void list(HorizonRegistry<?> registry);
}
