package net.minecraft.world.phys.shapes;

/** The stand-in for the game's ArrayVoxelShape: a shape over boundaries of any values (VoxelShape). */
public class ArrayVoxelShape extends VoxelShape {
    ArrayVoxelShape(double[][] coords, long[] cells, boolean[] cubeAxes, int[] discreteMin, int[] discreteMax, boolean empty) {
        super(coords, cells, cubeAxes, discreteMin, discreteMax, empty);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected it.unimi.dsi.fastutil.doubles.DoubleList getCoords(net.minecraft.core.Direction.Axis a0) {
        return super.getCoords(a0);
    }
}
