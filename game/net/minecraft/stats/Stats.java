package net.minecraft.stats;

/**
 * The stand-in for the game's Stats: the ids of the custom stats a mod names (Mekanism's: opening a chest, a barrel),
 * observed in a server (`standins --horizon-src`, probe/ChunkProbe.java), and the types of statistics (observed: essais'
 * explore StatAwards), but the entities' killed. Not here: the other ids, the registry they are in.
 */
public class Stats {
    public static final net.minecraft.resources.ResourceLocation OPEN_CHEST = net.minecraft.resources.ResourceLocation.withDefaultNamespace("open_chest");
    public static final net.minecraft.resources.ResourceLocation OPEN_BARREL = net.minecraft.resources.ResourceLocation.withDefaultNamespace("open_barrel");

    public static final net.minecraft.resources.ResourceLocation FILL_CAULDRON = net.minecraft.resources.ResourceLocation.withDefaultNamespace("fill_cauldron");
    public static final net.minecraft.resources.ResourceLocation USE_CAULDRON = net.minecraft.resources.ResourceLocation.withDefaultNamespace("use_cauldron");
    public static final net.minecraft.resources.ResourceLocation DAMAGE_BLOCKED_BY_SHIELD = net.minecraft.resources.ResourceLocation.withDefaultNamespace("damage_blocked_by_shield");

    public static final StatType<net.minecraft.world.level.block.Block> BLOCK_MINED = new StatType<>(net.minecraft.core.registries.BuiltInRegistries.BLOCK, "mined");
    public static final StatType<net.minecraft.world.item.Item> ITEM_CRAFTED = items("crafted");
    public static final StatType<net.minecraft.world.item.Item> ITEM_USED = items("used");
    public static final StatType<net.minecraft.world.item.Item> ITEM_BROKEN = items("broken");
    public static final StatType<net.minecraft.world.item.Item> ITEM_PICKED_UP = items("picked_up");
    public static final StatType<net.minecraft.world.item.Item> ITEM_DROPPED = items("dropped");
    public static final StatType<net.minecraft.resources.ResourceLocation> CUSTOM = new StatType<>(null, "custom");

    private static StatType<net.minecraft.world.item.Item> items(String id) {
        return new StatType<>(net.minecraft.core.registries.BuiltInRegistries.ITEM, id);
    }

    public Stats() {}
}
