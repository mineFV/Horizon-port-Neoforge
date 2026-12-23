package net.minecraft.core;

/** Not the game's: the positions from one corner of a box to the other (BlockPos.betweenClosed). */
final class HorizonBetween implements java.util.Iterator<BlockPos> {
    private final int x1, y1, z1, wide, high, all;
    private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
    private int next;

    HorizonBetween(int x1, int y1, int z1, int x2, int y2, int z2) {
        this.x1 = x1;
        this.y1 = y1;
        this.z1 = z1;
        this.wide = x2 - x1 + 1;
        this.high = y2 - y1 + 1;
        int deep = z2 - z1 + 1;
        this.all = wide <= 0 || high <= 0 || deep <= 0 ? 0 : wide * high * deep;
    }

    @Override
    public boolean hasNext() {
        return next < all;
    }

    @Override
    public BlockPos next() {
        if (next >= all) throw new java.util.NoSuchElementException();
        int row = next / wide;
        at.set(x1 + next % wide, y1 + row % high, z1 + row / high);
        next++;
        return at;
    }
}
