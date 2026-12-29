package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's BaseFireBlock: what fire goes where (observed: essais' explore Paths, probe/PlacingProbe). */
public abstract class BaseFireBlock extends Block {
    /** A sixteenth of a block high (observed: KindProbe). */
    protected static final net.minecraft.world.phys.shapes.VoxelShape DOWN_AABB = box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
    /** What it does to what stands in it, which is Horizon's to do. */
    private final float fireDamage;

    @Override
    protected abstract com.mojang.serialization.MapCodec<? extends BaseFireBlock> codec();

    public BaseFireBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties, float fireDamage) {
        super(properties);
        this.fireDamage = fireDamage;
    }

    private static BlockState fire(String name) {
        return net.neoforged.neoforge.registries.HorizonRegistries.block("minecraft:" + name).defaultBlockState();
    }

    /** On what souls burn on, theirs; else fire, on the ground or against what burns beside it. */
    public static BlockState getState(BlockGetter reader, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState under = reader.getBlockState(below);
        String id = String.valueOf(under.getBlock().horizonId());
        if (id.equals("minecraft:soul_sand") || id.equals("minecraft:soul_soil")) return fire("soul_fire");
        BlockState state = fire("fire");
        if (HorizonFire.burns(under.getBlock()) || under.isFaceSturdy(reader, below, Direction.UP)) return state;
        for (Direction side : Direction.values()) {
            if (side == Direction.DOWN) continue;
            net.minecraft.world.level.block.state.properties.Property<?> property = state.getBlock().getStateDefinition().getProperty(side.getSerializedName());
            if (property instanceof net.minecraft.world.level.block.state.properties.BooleanProperty is) state = state.setValue(is, HorizonFire.burns(reader.getBlockState(pos.relative(side)).getBlock()));
        }
        return state;
    }

    /** Whether it holds there, in the air: on the ground, or against what burns; a portal's frame has a ground. */
    public static boolean canBePlacedAt(Level level, BlockPos pos, Direction direction) {
        if (!level.getBlockState(pos).isAir()) return false;
        BlockPos below = pos.below();
        if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) return true;
        for (Direction side : Direction.values()) if (HorizonFire.burns(level.getBlockState(pos.relative(side)).getBlock())) return true;
        return false;
    }

    /** How one of the game's is placed is the game's own, and Horizon's to do. */
    @Override
    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        throw new UnsupportedOperationException("how a block of the game is placed is the game's own, Horizon's to do (horizon-port-neoforge)");
    }

    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return DOWN_AABB;
    }

    @Override
    public void animateTick(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {}

    @Override
    public net.minecraft.world.level.block.state.BlockState playerWillDestroy(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.entity.player.Player player) {
        return super.playerWillDestroy(level, pos, state, player);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void entityInside(net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.level.Level a1, net.minecraft.core.BlockPos a2, net.minecraft.world.entity.Entity a3) {
        super.entityInside(a0, a1, a2, a3);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void onPlace(net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.level.Level a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, boolean a4) {
        super.onPlace(a0, a1, a2, a3, a4);
    }
}
