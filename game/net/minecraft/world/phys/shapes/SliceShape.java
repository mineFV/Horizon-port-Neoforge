package net.minecraft.world.phys.shapes;

/** The stand-in for the game's SliceShape: one layer of another's cells, as deep as the block (VoxelShape.getFaceShape). */
public class SliceShape extends VoxelShape {
    /** Where the game's bits are read before the first, for a layer before the other's: 0 when they aren't. */
    private final int before;

    SliceShape(double[][] coords, long[] cells, boolean[] cubeAxes, int[] discreteMin, int[] discreteMax, boolean empty, int before) {
        super(coords, cells, cubeAxes, discreteMin, discreteMax, empty);
        this.before = before;
    }

    @Override
    double[][] boxes() {
        if (before < 0) throw new IndexOutOfBoundsException("bitIndex < 0: " + before);
        return super.boxes();
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected it.unimi.dsi.fastutil.doubles.DoubleList getCoords(net.minecraft.core.Direction.Axis a0) {
        return super.getCoords(a0);
    }
}
