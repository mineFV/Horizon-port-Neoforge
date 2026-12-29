package net.minecraft.world.level.block;

import net.minecraft.core.Direction;

/** The stand-in for the game's Mirror: a structure turned about (observed: probe/PlacingProbe). */
public enum Mirror implements net.minecraft.util.StringRepresentable {
    NONE("none"),
    LEFT_RIGHT("left_right"),
    FRONT_BACK("front_back");

    private final String id;

    Mirror(String id) {
        this.id = id;
    }

    private boolean along(Direction facing) {
        return this == LEFT_RIGHT && facing.getAxis() == Direction.Axis.Z || this == FRONT_BACK && facing.getAxis() == Direction.Axis.X;
    }

    public Rotation getRotation(Direction facing) {
        return along(facing) ? Rotation.CLOCKWISE_180 : Rotation.NONE;
    }

    /** Observed (KindProbe): an index among count, a turn as a sign's sixteen are, seen in the mirror. */
    public int mirror(int rotation, int rotationCount) {
        if (this == LEFT_RIGHT) return Math.floorMod(rotationCount / 2 - rotation, rotationCount);
        if (this == FRONT_BACK) return Math.floorMod(-rotation, rotationCount);
        return rotation;
    }

    public Direction mirror(Direction facing) {
        return along(facing) ? facing.getOpposite() : facing;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
