package net.minecraft.world.level.block;

/** The stand-in for the game's SignBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class SignBlock extends net.minecraft.world.level.block.BaseEntityBlock implements net.minecraft.world.level.block.SimpleWaterloggedBlock {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WATERLOGGED = net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;
    protected static final float AABB_OFFSET = 4.0F;
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.level.block.state.properties.WoodType type;

    protected SignBlock(net.minecraft.world.level.block.state.properties.WoodType p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        type = p0;
    }

    public net.minecraft.world.level.block.state.properties.WoodType type() {
        return type;
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SignBlock.newBlockEntity");
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.SignBlock> codec();

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SignBlock.updateShape");
    }

    public boolean isPossibleToRespawnInThis(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    public net.minecraft.world.level.block.entity.BlockEntityTicker getTicker(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.block.entity.BlockEntityType p2) {
        if (horizonOther()) return super.getTicker(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SignBlock.getTicker");
    }

    protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState p0) {
        if (horizonOther()) return super.getFluidState(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SignBlock.getFluidState");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SignBlock.useWithoutItem");
    }

    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3, net.minecraft.world.entity.player.Player p4, net.minecraft.world.InteractionHand p5, net.minecraft.world.phys.BlockHitResult p6) {
        if (horizonOther()) return super.useItemOn(p0, p1, p2, p3, p4, p5, p6);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SignBlock.useItemOn");
    }

    public abstract float getYRotationDegrees(net.minecraft.world.level.block.state.BlockState p0);

    public net.minecraft.world.phys.Vec3 getSignHitboxCenterPosition(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SignBlock.getSignHitboxCenterPosition");
    }

    public static net.minecraft.world.level.block.state.properties.WoodType getWoodType(net.minecraft.world.level.block.Block p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SignBlock.getWoodType");
    }
}
