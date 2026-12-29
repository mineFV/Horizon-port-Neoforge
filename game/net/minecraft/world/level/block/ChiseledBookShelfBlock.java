package net.minecraft.world.level.block;

/** The stand-in for the game's ChiseledBookShelfBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ChiseledBookShelfBlock extends net.minecraft.world.level.block.BaseEntityBlock {
    public static final int BOOKS_PER_ROW = 3;

    public ChiseledBookShelfBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_0_OCCUPIED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_1_OCCUPIED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_2_OCCUPIED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_3_OCCUPIED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_4_OCCUPIED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_5_OCCUPIED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_2_OCCUPIED, net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_5_OCCUPIED, net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_4_OCCUPIED, net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_0_OCCUPIED, net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_1_OCCUPIED, net.minecraft.world.level.block.state.properties.BlockStateProperties.CHISELED_BOOKSHELF_SLOT_3_OCCUPIED);
    }

    public net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return p0.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, p1.rotate(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)));
    }

    public net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return p0.rotate(p1.getRotation(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)));
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChiseledBookShelfBlock.newBlockEntity");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.ChiseledBookShelfBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChiseledBookShelfBlock.codec");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChiseledBookShelfBlock.getStateForPlacement");
    }

    protected void onRemove(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        if (horizonOther()) {
            super.onRemove(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChiseledBookShelfBlock.onRemove");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChiseledBookShelfBlock.useWithoutItem");
    }

    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3, net.minecraft.world.entity.player.Player p4, net.minecraft.world.InteractionHand p5, net.minecraft.world.phys.BlockHitResult p6) {
        if (horizonOther()) return super.useItemOn(p0, p1, p2, p3, p4, p5, p6);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChiseledBookShelfBlock.useItemOn");
    }

    protected net.minecraft.world.level.block.RenderShape getRenderShape(net.minecraft.world.level.block.state.BlockState p0) {
        return net.minecraft.world.level.block.RenderShape.MODEL;
    }

    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getAnalogOutputSignal(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChiseledBookShelfBlock.getAnalogOutputSignal");
    }
}
