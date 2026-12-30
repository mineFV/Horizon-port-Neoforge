package net.minecraft.world.level.block;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Not the game's: how blocks burn, by the odds they take fire by and those they go by (FireBlock.setFlammable): the game's, observed on each state of 1.21.1's (essais' explore Fire), and what a mod
 * says of its own as it loads; nothing said, one doesn't burn, whatever it is declared like. None that holds water does.
 */
public final class HorizonFire {
    private HorizonFire() {}

    /** The game's: the two odds, then the blocks that have them. */
    private static final String[] GAMES = {
            "15 100 tnt vine glow_lichen",
            "15 20 target",
            "15 60 cave_vines cave_vines_plant",
            "30 20 bookshelf lectern bee_nest",
            "30 60 oak_leaves spruce_leaves birch_leaves jungle_leaves acacia_leaves cherry_leaves dark_oak_leaves mangrove_leaves azalea_leaves" +
                    " flowering_azalea_leaves white_wool orange_wool magenta_wool light_blue_wool yellow_wool lime_wool pink_wool gray_wool light_gray_wool" +
                    " cyan_wool purple_wool blue_wool brown_wool green_wool red_wool black_wool dried_kelp_block azalea flowering_azalea hanging_roots",
            "5 20 oak_planks spruce_planks birch_planks jungle_planks acacia_planks cherry_planks dark_oak_planks mangrove_planks bamboo_planks" +
                    " bamboo_mosaic mangrove_roots oak_stairs oak_fence oak_fence_gate spruce_stairs birch_stairs jungle_stairs acacia_stairs cherry_stairs" +
                    " dark_oak_stairs mangrove_stairs bamboo_stairs bamboo_mosaic_stairs oak_slab spruce_slab birch_slab jungle_slab acacia_slab cherry_slab" +
                    " dark_oak_slab mangrove_slab bamboo_slab bamboo_mosaic_slab spruce_fence_gate birch_fence_gate jungle_fence_gate acacia_fence_gate" +
                    " cherry_fence_gate dark_oak_fence_gate mangrove_fence_gate bamboo_fence_gate spruce_fence birch_fence jungle_fence acacia_fence cherry_fence" +
                    " dark_oak_fence mangrove_fence bamboo_fence composter beehive",
            "5 5 oak_log spruce_log birch_log jungle_log acacia_log cherry_log dark_oak_log mangrove_log bamboo_block stripped_spruce_log" +
                    " stripped_birch_log stripped_jungle_log stripped_acacia_log stripped_cherry_log stripped_dark_oak_log stripped_oak_log stripped_mangrove_log" +
                    " stripped_bamboo_block oak_wood spruce_wood birch_wood jungle_wood acacia_wood cherry_wood dark_oak_wood mangrove_wood stripped_oak_wood" +
                    " stripped_spruce_wood stripped_birch_wood stripped_jungle_wood stripped_acacia_wood stripped_cherry_wood stripped_dark_oak_wood" +
                    " stripped_mangrove_wood coal_block",
            "60 100 short_grass fern dead_bush dandelion torchflower poppy blue_orchid allium azure_bluet red_tulip orange_tulip white_tulip pink_tulip" +
                    " oxeye_daisy cornflower wither_rose lily_of_the_valley sunflower lilac rose_bush peony tall_grass large_fern pitcher_plant sweet_berry_bush" +
                    " spore_blossom pink_petals big_dripleaf big_dripleaf_stem small_dripleaf",
            "60 20 hay_block white_carpet orange_carpet magenta_carpet light_blue_carpet yellow_carpet lime_carpet pink_carpet gray_carpet" +
                    " light_gray_carpet cyan_carpet purple_carpet blue_carpet brown_carpet green_carpet red_carpet black_carpet",
            "60 60 bamboo scaffolding",
    };

    /** By a block's id: the odds it takes fire by, then those it goes by. */
    private static final Map<String, int[]> ODDS = new HashMap<>();

    static {
        for (String row : GAMES) {
            String[] words = row.split(" ");
            for (int i = 2; i < words.length; i++) ODDS.put("minecraft:" + words[i], new int[] {Integer.parseInt(words[0]), Integer.parseInt(words[1])});
        }
    }

    /** FireBlock.setFlammable: air is refused (observed). */
    static synchronized void burns(Block block, int ignite, int burn) {
        if (block == Blocks.AIR) throw new IllegalArgumentException("Tried to set air on fire... This is bad.");
        ODDS.put(String.valueOf(block.horizonId()), new int[] {ignite, burn});
    }

    private static int[] odds(BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED) ? null : ODDS.get(String.valueOf(state.getBlock().horizonId()));
    }

    /** The odds it takes fire by. */
    public static synchronized int ignites(BlockState state) {
        int[] odds = odds(state);
        return odds == null ? 0 : odds[0];
    }

    /** Those it goes by. */
    public static synchronized int burnsBy(BlockState state) {
        int[] odds = odds(state);
        return odds == null ? 0 : odds[1];
    }

    static boolean burns(Block block) {
        return ODDS.containsKey(String.valueOf(block.horizonId()));
    }

    public static boolean burns(BlockState state) {
        return burnsBy(state) > 0;
    }
}
