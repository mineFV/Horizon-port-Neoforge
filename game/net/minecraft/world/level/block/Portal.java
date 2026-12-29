package net.minecraft.world.level.block;

/** The stand-in for the game's Portal, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface Portal {
    net.minecraft.world.level.portal.DimensionTransition getPortalDestination(net.minecraft.server.level.ServerLevel p0, net.minecraft.world.entity.Entity p1, net.minecraft.core.BlockPos p2);

    default int getPortalTransitionTime(net.minecraft.server.level.ServerLevel p0, net.minecraft.world.entity.Entity p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.Portal.getPortalTransitionTime");
    }
}
