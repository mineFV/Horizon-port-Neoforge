package mekanism.common.tile.base;

/** Mekanism's (MIT): the member HorizonMekanism calls, for what a machine does on the client. Signatures only (apis/README.md). */
public abstract class TileEntityMekanism extends net.minecraft.world.level.block.entity.BlockEntity {
    protected TileEntityMekanism() {
        super(null, null, null);
    }

    public void addContainerTrackers(mekanism.common.inventory.container.MekanismContainer container) {
        throw new UnsupportedOperationException();
    }

    public static void tickClient(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, TileEntityMekanism tile) {
        throw new UnsupportedOperationException();
    }
}
