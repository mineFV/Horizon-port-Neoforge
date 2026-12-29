package net.minecraft.core.dispenser;

/**
 * The stand-in for the game's BlockSource: a dispenser at work, its level, position, state and block entity.
 */
public record BlockSource(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.block.entity.DispenserBlockEntity blockEntity) {

    public net.minecraft.world.phys.Vec3 center() {
        return net.minecraft.world.phys.Vec3.atCenterOf(pos);
    }
}
