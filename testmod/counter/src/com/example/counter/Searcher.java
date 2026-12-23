package com.example.counter;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** A thread that looks through a chunk's blocks while the server ticks on, as a mining machine looks for its ores. */
final class Searcher extends Thread {
    private static Searcher one;
    private final LevelChunk chunk;
    private volatile String found;

    private Searcher(LevelChunk chunk) {
        this.chunk = chunk;
        setDaemon(true);
    }

    /** Begins it, then says what it found, once it has; nothing meanwhile. */
    static String look(ServerLevel level) {
        if (one == null) {
            one = new Searcher(level.getChunkSource().getChunkNow(1, 1));
            one.start();
            return "searched: " + (level.getChunkSource().getChunkNow(9, 9) == null) + one.chunk.isYSpaceEmpty(16, 47) + one.chunk.isYSpaceEmpty(64, 90) + " ";
        }
        return one.found == null ? "" : one.found;
    }

    @Override
    public void run() {
        int stones = 0, lit = 0, airs = 0;
        BlockPos first = null;
        for (int y = 16; y < 48; y++) {
            for (int z = 16; z < 32; z++) {
                for (int x = 16; x < 32; x++) {
                    BlockPos at = new BlockPos(x, y, z);
                    BlockState state = chunk.getBlockState(at);
                    if (state.isAir()) airs++;
                    else if (state.toString().equals("Block{minecraft:stone}")) stones++;
                    else {
                        if (first == null) first = at;
                        lit++;
                    }
                }
            }
        }
        found = stones + " stone, " + airs + " air, " + lit + " others from " + first + " " + chunk.getBlockState(first) + " " + chunk.getFluidState(new BlockPos(16, 47, 16)).isEmpty() + " " + (chunk.getBlockEntity(first) == null);
        // The last it asks: the test's sign that it is done.
        chunk.getLevel().hasChunk(2, 1);
    }
}
