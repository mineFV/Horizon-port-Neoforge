package net.minecraft.world.level.block;

/** The stand-in for the game's BedBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BedBlock extends net.minecraft.world.level.block.HorizontalDirectionalBlock implements net.minecraft.world.level.block.EntityBlock {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.BedPart> PART = net.minecraft.world.level.block.state.properties.BlockStateProperties.BED_PART;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty OCCUPIED = net.minecraft.world.level.block.state.properties.BlockStateProperties.OCCUPIED;
    protected static final int HEIGHT = 9;
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.item.DyeColor getColor;

    public BedBlock(net.minecraft.world.item.DyeColor p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OCCUPIED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BED_PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT));
        getColor = p0;
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.BED_PART, net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, net.minecraft.world.level.block.state.properties.BlockStateProperties.OCCUPIED);
    }

    protected long getSeed(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BedBlock.getSeed");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BedBlock.newBlockEntity");
    }

    public static net.minecraft.core.Direction getBedOrientation(net.minecraft.world.level.BlockGetter p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BedBlock.getBedOrientation");
    }

    public static java.util.Optional<net.minecraft.world.phys.Vec3> findStandUpPosition(net.minecraft.world.entity.EntityType<?> p0, net.minecraft.world.level.CollisionGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3, float p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BedBlock.findStandUpPosition");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.BedBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("BedBlock.codec");
    }

    public net.minecraft.world.item.DyeColor getColor() {
        return getColor;
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BedBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BedBlock.getStateForPlacement");
    }

    public net.minecraft.world.level.block.state.BlockState playerWillDestroy(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.player.Player p3) {
        if (horizonOther()) return super.playerWillDestroy(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BedBlock.playerWillDestroy");
    }

    public void setPlacedBy(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.LivingEntity p3, net.minecraft.world.item.ItemStack p4) {
        if (horizonOther()) {
            super.setPlacedBy(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BedBlock.setPlacedBy");
    }

    public void fallOn(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3, float p4) {
        if (HorizonTouch.theirs(this, p3)) {
            super.fallOn(p0, p1, p2, p3, p4);
            return;
        }
        super.fallOn(p0, p1, p2, p3, p4 * 0.5F);
    }

    public void updateEntityAfterFallOn(net.minecraft.world.level.BlockGetter p0, net.minecraft.world.entity.Entity p1) {
        if (HorizonTouch.theirs(this, p1)) {
            super.updateEntityAfterFallOn(p0, p1);
            return;
        }
        if (p1.isSuppressingBounce()) super.updateEntityAfterFallOn(p0, p1);
        else HorizonTouch.bounces(p1, 0.66F);
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BedBlock.useWithoutItem");
    }

    protected net.minecraft.world.level.block.RenderShape getRenderShape(net.minecraft.world.level.block.state.BlockState p0) {
        return net.minecraft.world.level.block.RenderShape.ENTITYBLOCK_ANIMATED;
    }

    public static net.minecraft.core.Direction getConnectedDirection(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BedBlock.getConnectedDirection");
    }

    public static boolean canSetSpawn(net.minecraft.world.level.Level p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BedBlock.canSetSpawn");
    }
}
