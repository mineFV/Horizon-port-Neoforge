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

    private static final Object HELD = new Object();
    private static volatile boolean holds;

    /** A thread of its own asks the world something while it holds what this one needs next: the server answers it as it waits, or neither would go on. */
    static String held(net.minecraft.world.level.Level level, BlockPos pos) {
        String[] told = new String[1];
        Thread holder = new Thread(() -> {
            synchronized (HELD) {
                holds = true;
                told[0] = String.valueOf(level.getBlockState(pos));
            }
        });
        holder.start();
        try {
            while (!holds) Thread.sleep(1);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
        synchronized (HELD) {
            return "held: " + told[0] + " ";
        }
    }

    private static volatile String unheard;

    /**
     * A thread of its own asks what a tag holds, once the tick that began it is over, and is answered at a later one: what else asks the game's data
     * meanwhile goes on. Then says what it was told.
     */
    static String asks(BlockState state) {
        if (unheard != null) return unheard;
        unheard = "unheard: nothing yet ";
        Thread asker = new Thread(() -> {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                throw new IllegalStateException(e);
            }
            unheard = "unheard: " + state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("counter", "unheard"))) + " ";
        });
        asker.setDaemon(true);
        asker.start();
        return "";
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
