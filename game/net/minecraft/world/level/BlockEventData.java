package net.minecraft.world.level;

/** The stand-in for the game's BlockEventData: an event of a block's waiting for its level's turn (ServerLevel.blockEvent). */
public record BlockEventData(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block, int paramA, int paramB) {}
