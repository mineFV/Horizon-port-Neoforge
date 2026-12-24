package net.minecraft.world.level.levelgen.placement;

/** The stand-in for the game's PlacementModifier: where a feature goes as the world is made, which is Horizon's to do. */
public abstract class PlacementModifier {
    public abstract PlacementModifierType<?> type();
}
