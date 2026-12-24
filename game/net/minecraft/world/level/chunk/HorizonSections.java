package net.minecraft.world.level.chunk;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Not the game's: a chunk's blocks as another of the mod's threads sees them, a section of 16 at a time: such a thread waits a server's
 * tick for each answer (bridge.rs, ASIDE), where the game lets it look at the chunks themselves. A section is as it was when it was first asked for.
 */
final class HorizonSections {
    /** Whole, by its height: a state for each block, along x, then z, then y; null for one that isn't loaded. */
    private final Map<Integer, BlockState[]> sections = new HashMap<>();
    private final int x, z;
    private final net.minecraft.world.level.Level level;

    HorizonSections(net.minecraft.world.level.Level level, net.minecraft.world.level.ChunkPos pos) {
        this.level = level;
        this.x = pos.x;
        this.z = pos.z;
    }

    synchronized BlockState at(int blockX, int blockY, int blockZ) {
        int y = blockY >> 4;
        BlockState[] section = sections.get(y);
        if (section == null && !sections.containsKey(y)) {
            section = read(net.minecraft.world.level.HorizonWorld.section(level, x, y, z));
            sections.put(y, section);
        }
        return section == null ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : section[(blockY & 15) << 8 | (blockZ & 15) << 4 | blockX & 15];
    }

    /** "states|how many:which,...", the states ";" between; null for one that isn't loaded. */
    private static BlockState[] read(String said) {
        if (said == null || said.equals("-")) return null;
        int bar = said.indexOf('|');
        String[] names = said.substring(0, bar).split(";");
        BlockState[] states = new BlockState[names.length];
        for (int i = 0; i < names.length; i++) states[i] = net.minecraft.world.level.block.HorizonGameBlocks.state(names[i]);
        BlockState[] all = new BlockState[4096];
        int at = 0, many = 0, which = 0;
        boolean second = false;
        for (int i = bar + 1; i <= said.length(); i++) {
            char c = i < said.length() ? said.charAt(i) : ',';
            if (c == ':') second = true;
            else if (c == ',') {
                for (int n = 0; n < many; n++) all[at++] = states[which];
                many = which = 0;
                second = false;
            } else if (second) which = which * 10 + c - '0';
            else many = many * 10 + c - '0';
        }
        return all;
    }
}
