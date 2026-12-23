package net.minecraft.world.level.block;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class BaseEntityBlock extends net.minecraft.world.level.block.Block implements net.minecraft.world.level.block.EntityBlock {
    protected BaseEntityBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(net.minecraft.HorizonRefused.<net.minecraft.world.level.block.state.BlockBehaviour.Properties>value("net.minecraft.world.level.block.BaseEntityBlock.<init>"));
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BaseEntityBlock.<init>");
    }
    protected boolean triggerEvent(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, int p3, int p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BaseEntityBlock.triggerEvent");
    }
}
