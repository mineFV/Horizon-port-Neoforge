package net.minecraft.world.level.block.entity;

/**
 * The stand-in for the game's ContainerOpenersCounter: how many players have a container open (a chest's lid, a
 * barrel's state follow it). Made with none (observed: OpenersProbe), as Mekanism's personal chest and barrel make
 * theirs. Counting openers isn't here: a player opens a mod block's menu through Horizon (BlockPart's use), which
 * doesn't run the mod's menu, so nothing increments it; incrementing, decrementing and rechecking refuse.
 */
public abstract class ContainerOpenersCounter {
    private int openCount;

    public ContainerOpenersCounter() {}

    protected abstract void onOpen(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state);

    protected abstract void onClose(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state);

    protected abstract void openerCountChanged(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, int count, int openCount);

    protected abstract boolean isOwnContainer(net.minecraft.world.entity.player.Player player);

    public void decrementOpeners(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.entity.ContainerOpenersCounter.decrementOpeners");
    }

    public void incrementOpeners(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.entity.ContainerOpenersCounter.incrementOpeners");
    }

    public void recheckOpeners(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.entity.ContainerOpenersCounter.recheckOpeners");
    }

    /** How many have it open: none until incremented, which isn't here (observed: 0 once made). */
    public int getOpenerCount() {
        return openCount;
    }
}
