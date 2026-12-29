package net.minecraft.client.color.block;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.HorizonWorld;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's BlockColors: the colours the mod gives its blocks; the game's own are Horizon's to say (HorizonWorld.tint). */
public class BlockColors {
    private final Map<Block, BlockColor> colors = new HashMap<>();

    public void register(BlockColor color, Block... of) {
        for (Block one : of) colors.put(one, color);
    }

    /** Not the game's: that block's; null when the mod gave it none. */
    public BlockColor horizonColor(Block of) {
        return colors.get(of);
    }

    /** The colour of the faces of that index: -1, none. */
    public int getColor(BlockState state, BlockAndTintGetter level, BlockPos pos, int tintIndex) {
        BlockColor own = colors.get(state.getBlock());
        if (own != null) return own.getColor(state, level, pos, tintIndex);
        if (level == null || pos == null) throw new UnsupportedOperationException("the game's own colour of " + state + " out of any world isn't known (horizon-port-neoforge)");
        return HorizonWorld.tint(level, pos, net.minecraft.world.level.block.HorizonGameBlocks.text(state), tintIndex);
    }
}
