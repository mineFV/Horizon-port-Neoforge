package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Not the game's: the ways several of its kinds of blocks turn, and what shape a mod's block of one of these kinds has. */
public final class HorizonTurns {
    private HorizonTurns() {}

    /** One that lies along an axis: a quarter turn swaps the two level ones. */
    public static BlockState axis(BlockState state, EnumProperty<Direction.Axis> property, Rotation rotation) {
        Direction.Axis axis = state.getValue(property);
        if (axis == Direction.Axis.Y || rotation == Rotation.NONE || rotation == Rotation.CLOCKWISE_180) return state;
        return state.setValue(property, axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
    }

    /** One with a value for each of its four sides (north, east, south, west): they go round with it. */
    public static BlockState around(BlockState state, Rotation rotation) {
        BlockState to = state;
        for (Direction side : Direction.Plane.HORIZONTAL) to = give(state, to, side, rotation.rotate(side));
        return to;
    }

    public static BlockState around(BlockState state, Mirror mirror) {
        BlockState to = state;
        for (Direction side : Direction.Plane.HORIZONTAL) to = give(state, to, side, mirror.mirror(side));
        return to;
    }

    private static BlockState give(BlockState from, BlockState to, Direction side, Direction other) {
        return set(to, named(from, other.getName()), from.getValue(named(from, side.getName())));
    }

    private static Property<?> named(BlockState state, String name) {
        for (Property<?> property : state.getProperties()) if (property.getName().equals(name)) return property;
        throw new IllegalStateException(state + " has no " + name);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState set(BlockState state, Property property, Comparable<?> value) {
        return (BlockState) state.setValue(property, (Comparable) value);
    }

    /** The shape of a block of one of the game's kinds that says nothing more of it: Horizon's, which has the block on that kind's own template. */
    public static VoxelShape shape(BlockState state, BlockGetter level, BlockPos pos, boolean collision) {
        return net.minecraft.world.level.HorizonWorld.shape(level, state, pos, collision);
    }
}
