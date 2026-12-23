package net.minecraft.world.level.block.entity;

/**
 * The stand-in for the game's ContainerOpenersCounter: how many players have a container open (a chest's lid, a
 * barrel's state follow it). Made with none (observed: OpenersProbe), as Mekanism's personal chest and barrel make
 * theirs; as each opens and closes it, what its container is told, in order, and the game events (observed in a server: essais'
 * explore Openers). Not modelled: looking at the players around again every five ticks, which the game does lest one have gone
 * without closing it: Horizon closes the menu of one who goes (HorizonBridge.menuClosed).
 */
public abstract class ContainerOpenersCounter {
    private int openCount;

    public ContainerOpenersCounter() {}

    protected abstract void onOpen(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state);

    protected abstract void onClose(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state);

    protected abstract void openerCountChanged(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, int count, int openCount);

    protected abstract boolean isOwnContainer(net.minecraft.world.entity.player.Player player);

    public void incrementOpeners(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        int before = openCount++;
        if (before == 0) {
            onOpen(level, pos, state);
            level.gameEvent(player, net.minecraft.world.level.gameevent.GameEvent.CONTAINER_OPEN, pos);
        }
        openerCountChanged(level, pos, state, before, openCount);
    }

    public void decrementOpeners(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        int before = openCount--;
        if (openCount == 0) {
            onClose(level, pos, state);
            level.gameEvent(player, net.minecraft.world.level.gameevent.GameEvent.CONTAINER_CLOSE, pos);
        }
        openerCountChanged(level, pos, state, before, openCount);
    }

    public void recheckOpeners(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.entity.ContainerOpenersCounter.recheckOpeners");
    }

    /** How many have it open: none until incremented, which isn't here (observed: 0 once made). */
    public int getOpenerCount() {
        return openCount;
    }
}
