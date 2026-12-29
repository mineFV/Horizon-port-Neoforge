package net.minecraft.world.phys.shapes;

/** The stand-in for the game's CubeVoxelShape: a shape over a cube's boundaries, i / size (VoxelShape). */
public final class CubeVoxelShape extends VoxelShape {
    CubeVoxelShape(double[][] coords, long[] cells, boolean[] cubeAxes, int[] discreteMin, int[] discreteMax, boolean empty) {
        super(coords, cells, cubeAxes, discreteMin, discreteMax, empty);
    }

    @Override
    protected int findIndex(net.minecraft.core.Direction.Axis axis, double position) {
        int size = sizes[axis.ordinal()];
        return net.minecraft.util.Mth.floor(net.minecraft.util.Mth.clamp(position * size, -1.0, size));
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected it.unimi.dsi.fastutil.doubles.DoubleList getCoords(net.minecraft.core.Direction.Axis a0) {
        return super.getCoords(a0);
    }
}
