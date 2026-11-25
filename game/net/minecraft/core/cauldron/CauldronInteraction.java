package net.minecraft.core.cauldron;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface CauldronInteraction {
    final net.minecraft.core.cauldron.CauldronInteraction.InteractionMap EMPTY = net.minecraft.HorizonRefused.<net.minecraft.core.cauldron.CauldronInteraction.InteractionMap>value("net.minecraft.core.cauldron.CauldronInteraction.EMPTY");
    final net.minecraft.core.cauldron.CauldronInteraction.InteractionMap LAVA = net.minecraft.HorizonRefused.<net.minecraft.core.cauldron.CauldronInteraction.InteractionMap>value("net.minecraft.core.cauldron.CauldronInteraction.LAVA");
    final net.minecraft.core.cauldron.CauldronInteraction.InteractionMap WATER = net.minecraft.HorizonRefused.<net.minecraft.core.cauldron.CauldronInteraction.InteractionMap>value("net.minecraft.core.cauldron.CauldronInteraction.WATER");

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static record InteractionMap(java.lang.String name, java.util.Map map) {
        public InteractionMap {
            if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.core.cauldron.CauldronInteraction$InteractionMap.<init>");
        }
    }
}
