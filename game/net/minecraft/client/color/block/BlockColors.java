package net.minecraft.client.color.block;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;

/** The stand-in for the game's BlockColors: the colours the mod gives its blocks; the game's own are Horizon's. */
public class BlockColors {
    private final Map<Block, BlockColor> colors = new HashMap<>();

    public void register(BlockColor color, Block... of) {
        for (Block one : of) colors.put(one, color);
    }

    /** Not the game's: that block's; null when the mod gave it none. */
    public BlockColor horizonColor(Block of) {
        return colors.get(of);
    }
}
