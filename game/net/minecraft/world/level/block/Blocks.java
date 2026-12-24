package net.minecraft.world.level.block;

/** The stand-in for the game's Blocks: those of its blocks a mod names. */
public class Blocks {
    public static final Block AIR = game("air");
    public static final Block CRAFTING_TABLE = game("crafting_table");
    public static final Block CAULDRON = game("cauldron");
    public static final Block WATER_CAULDRON = game("water_cauldron");
    public static final Block LAVA_CAULDRON = game("lava_cauldron");

    private static Block game(String name) {
        return net.neoforged.neoforge.registries.HorizonRegistries.block("minecraft:" + name);
    }
}
