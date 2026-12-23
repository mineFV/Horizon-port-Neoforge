package net.minecraft.world.level.block;

import java.util.Set;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Not the game's: which of the game's blocks burn (observed on each state of 1.21.1's: essais' explore Fire): none that holds water. A mod's own says so itself. */
public final class HorizonFire {
    private HorizonFire() {}

    private static final Set<String> BURNS = Set.of((
            "oak_planks,spruce_planks,birch_planks,jungle_planks,acacia_planks,cherry_planks,dark_oak_planks,mangrove_planks,bamboo_planks,bamboo_mosaic,oak_log," +
            "spruce_log,birch_log,jungle_log,acacia_log,cherry_log,dark_oak_log,mangrove_log,mangrove_roots,bamboo_block,stripped_spruce_log,stripped_birch_log," +
            "stripped_jungle_log,stripped_acacia_log,stripped_cherry_log,stripped_dark_oak_log,stripped_oak_log,stripped_mangrove_log,stripped_bamboo_block," +
            "oak_wood,spruce_wood,birch_wood,jungle_wood,acacia_wood,cherry_wood,dark_oak_wood,mangrove_wood,stripped_oak_wood,stripped_spruce_wood," +
            "stripped_birch_wood,stripped_jungle_wood,stripped_acacia_wood,stripped_cherry_wood,stripped_dark_oak_wood,stripped_mangrove_wood,oak_leaves," +
            "spruce_leaves,birch_leaves,jungle_leaves,acacia_leaves,cherry_leaves,dark_oak_leaves,mangrove_leaves,azalea_leaves,flowering_azalea_leaves,short_grass," +
            "fern,dead_bush,white_wool,orange_wool,magenta_wool,light_blue_wool,yellow_wool,lime_wool,pink_wool,gray_wool,light_gray_wool,cyan_wool,purple_wool," +
            "blue_wool,brown_wool,green_wool,red_wool,black_wool,dandelion,torchflower,poppy,blue_orchid,allium,azure_bluet,red_tulip,orange_tulip,white_tulip," +
            "pink_tulip,oxeye_daisy,cornflower,wither_rose,lily_of_the_valley,tnt,bookshelf,oak_stairs,oak_fence,vine,glow_lichen,oak_fence_gate,spruce_stairs," +
            "birch_stairs,jungle_stairs,acacia_stairs,cherry_stairs,dark_oak_stairs,mangrove_stairs,bamboo_stairs,bamboo_mosaic_stairs,hay_block,white_carpet," +
            "orange_carpet,magenta_carpet,light_blue_carpet,yellow_carpet,lime_carpet,pink_carpet,gray_carpet,light_gray_carpet,cyan_carpet,purple_carpet," +
            "blue_carpet,brown_carpet,green_carpet,red_carpet,black_carpet,coal_block,sunflower,lilac,rose_bush,peony,tall_grass,large_fern,oak_slab,spruce_slab," +
            "birch_slab,jungle_slab,acacia_slab,cherry_slab,dark_oak_slab,mangrove_slab,bamboo_slab,bamboo_mosaic_slab,spruce_fence_gate,birch_fence_gate," +
            "jungle_fence_gate,acacia_fence_gate,cherry_fence_gate,dark_oak_fence_gate,mangrove_fence_gate,bamboo_fence_gate,spruce_fence,birch_fence,jungle_fence," +
            "acacia_fence,cherry_fence,dark_oak_fence,mangrove_fence,bamboo_fence,pitcher_plant,dried_kelp_block,bamboo,scaffolding,lectern,sweet_berry_bush," +
            "composter,target,bee_nest,beehive,cave_vines,cave_vines_plant,spore_blossom,azalea,flowering_azalea,pink_petals,big_dripleaf,big_dripleaf_stem," +
            "small_dripleaf,hanging_roots").split(","));

    static boolean burns(Block block) {
        String id = String.valueOf(block.horizonId());
        return id.startsWith("minecraft:") && BURNS.contains(id.substring(10));
    }

    public static boolean burns(BlockState state) {
        return burns(state.getBlock()) && !(state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED));
    }
}
