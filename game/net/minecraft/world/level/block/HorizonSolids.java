package net.minecraft.world.level.block;

import java.util.Set;
import net.minecraft.world.level.block.state.BlockState;

/** Not the game's: the blocks of the game's that are solid, or aren't, whatever their shape says (observed on each of its states: essais' explore Solids). */
public final class HorizonSolids {
    private HorizonSolids() {}

    private static final Set<String> SOLID = Set.of("cobweb", "moving_piston", "cake", "chain", "conduit", "bamboo_sapling", "lantern", "soul_lantern", "amethyst_cluster", "large_amethyst_bud", "medium_amethyst_bud",
            "small_amethyst_bud", "sculk_vein", "lightning_rod", "turtle_egg", "bell", "pointed_dripstone");
    private static final Set<String> NOT = Set.of("ladder", "snow", "end_rod", "chorus_plant", "chorus_flower", "scaffolding", "azalea", "flowering_azalea", "big_dripleaf");
    private static final String[] ENDS = {"_sign", "_pressure_plate", "_banner", "_fence_gate", "_wall"};

    /** Null where its shape says. */
    public static Boolean of(BlockState state) {
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!id.getNamespace().equals("minecraft")) return null;
        String name = id.getPath();
        if (SOLID.contains(name) || name.startsWith("dead_") && name.contains("_coral")) return true;
        if (NOT.contains(name)) return false;
        for (String end : ENDS) if (name.endsWith(end)) return true;
        return null;
    }
}
