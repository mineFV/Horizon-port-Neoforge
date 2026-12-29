package net.minecraft.world.level.block;

/** The stand-in for the game's ShulkerBoxBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ShulkerBoxBlock extends net.minecraft.world.level.block.BaseEntityBlock {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.item.DyeColor getColor;

    public ShulkerBoxBlock(net.minecraft.world.item.DyeColor p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, net.minecraft.core.Direction.UP));
        getColor = p0;
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return p0.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, p1.rotate(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING)));
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return p0.rotate(p1.getRotation(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING)));
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.newBlockEntity");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.ShulkerBoxBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.codec");
    }

    public net.minecraft.world.item.DyeColor getColor() {
        return getColor;
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.getStateForPlacement");
    }

    public net.minecraft.world.level.block.state.BlockState playerWillDestroy(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.player.Player p3) {
        if (horizonOther()) return super.playerWillDestroy(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.playerWillDestroy");
    }

    public net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        if (horizonOther()) return super.getCloneItemStack(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.getCloneItemStack");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonOther()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.appendHoverText");
    }

    public net.minecraft.world.level.block.entity.BlockEntityTicker getTicker(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.block.entity.BlockEntityType p2) {
        if (horizonOther()) return super.getTicker(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.getTicker");
    }

    protected void onRemove(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        if (horizonOther()) {
            super.onRemove(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.onRemove");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.useWithoutItem");
    }

    protected net.minecraft.world.level.block.RenderShape getRenderShape(net.minecraft.world.level.block.state.BlockState p0) {
        return net.minecraft.world.level.block.RenderShape.ENTITYBLOCK_ANIMATED;
    }

    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getBlockSupportShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getBlockSupportShape(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.getBlockSupportShape");
    }

    protected boolean propagatesSkylightDown(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return false;
    }

    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getAnalogOutputSignal(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.getAnalogOutputSignal");
    }

    public static net.minecraft.world.item.ItemStack getColoredItemStack(net.minecraft.world.item.DyeColor p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.getColoredItemStack");
    }

    public static net.minecraft.world.item.DyeColor getColorFromItem(net.minecraft.world.item.Item p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.getColorFromItem");
    }

    public static net.minecraft.world.item.DyeColor getColorFromBlock(net.minecraft.world.level.block.Block p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.getColorFromBlock");
    }

    public static net.minecraft.world.level.block.Block getBlockByColor(net.minecraft.world.item.DyeColor p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ShulkerBoxBlock.getBlockByColor");
    }
}
