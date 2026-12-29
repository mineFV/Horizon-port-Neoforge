package net.minecraft.core;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.ObjIntConsumer;

/** Not the game's: positions one after the other, the same mutable one moved on (BlockPos' iterables). */
final class HorizonPositions implements Iterator<BlockPos> {
    private final BlockPos.MutableBlockPos here = new BlockPos.MutableBlockPos();
    private final int size;
    /** Puts it at the nth. */
    private final ObjIntConsumer<BlockPos.MutableBlockPos> goes;
    private int next;

    HorizonPositions(int size, ObjIntConsumer<BlockPos.MutableBlockPos> goes) {
        this.size = size;
        this.goes = goes;
    }

    @Override
    public boolean hasNext() {
        return next < size;
    }

    @Override
    public BlockPos next() {
        if (next >= size) throw new NoSuchElementException();
        goes.accept(here, next++);
        return here;
    }
}
