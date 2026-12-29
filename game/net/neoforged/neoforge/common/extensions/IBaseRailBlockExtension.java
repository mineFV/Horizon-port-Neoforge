package net.neoforged.neoforge.common.extensions;

/** The stand-in for the game's IBaseRailBlockExtension, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface IBaseRailBlockExtension {
    net.minecraft.world.level.block.state.properties.RailShape getRailDirection(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.vehicle.AbstractMinecart p3);

    boolean isFlexibleRail(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2);

    default boolean canMakeSlopes(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension.canMakeSlopes");
    }

    default float getRailMaxSpeed(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.vehicle.AbstractMinecart p3) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension.getRailMaxSpeed");
    }

    default void onMinecartPass(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.vehicle.AbstractMinecart p3) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension.onMinecartPass");
    }

    default boolean isValidRailShape(net.minecraft.world.level.block.state.properties.RailShape p0) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension.isValidRailShape");
    }
}
