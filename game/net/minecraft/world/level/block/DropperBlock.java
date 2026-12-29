package net.minecraft.world.level.block;

/** The stand-in for the game's DropperBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class DropperBlock extends net.minecraft.world.level.block.DispenserBlock {

    public DropperBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.TRIGGERED, false));
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        if (horizonOther()) return super.newBlockEntity(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DropperBlock.newBlockEntity");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.DropperBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DropperBlock.codec");
    }

    protected void dispenseFrom(net.minecraft.server.level.ServerLevel p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DropperBlock.dispenseFrom");
    }

    protected net.minecraft.core.dispenser.DispenseItemBehavior getDispenseMethod(net.minecraft.world.level.Level p0, net.minecraft.world.item.ItemStack p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DropperBlock.getDispenseMethod");
    }
}
