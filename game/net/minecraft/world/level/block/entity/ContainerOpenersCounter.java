package net.minecraft.world.level.block.entity;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class ContainerOpenersCounter {
    public ContainerOpenersCounter() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.entity.ContainerOpenersCounter.<init>");
    }
    public void decrementOpeners(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.entity.ContainerOpenersCounter.decrementOpeners");
    }
    public void incrementOpeners(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.entity.ContainerOpenersCounter.incrementOpeners");
    }
    public void recheckOpeners(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.entity.ContainerOpenersCounter.recheckOpeners");
    }
}
