package net.minecraft.core.dispenser;

/**
 * The stand-in for the game's BlockSource: a dispenser at work, its level, position and state. Its block entity's type
 * (DispenserBlockEntity) isn't modelled, so that component is an Object here; nothing of the stand-ins makes one.
 */
public record BlockSource(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, Object blockEntity) {
}
