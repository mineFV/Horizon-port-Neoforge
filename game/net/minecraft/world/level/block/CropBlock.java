package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.TriState;

/** The stand-in for the game's CropBlock: what grows on farmland, in the light, the faster the better its soil (after Horizon's level/tick.rs and bonemeal.rs, MIT; compared: probe/PlantProbe). */
public class CropBlock extends BushBlock implements BonemealableBlock {
    public static final com.mojang.serialization.MapCodec<CropBlock> CODEC = com.mojang.serialization.HorizonCodecs.gameMap("CropBlock.codec");
    public static final int MAX_AGE = 7;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_7;

    public CropBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public com.mojang.serialization.MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    /** Two sixteenths higher with each age. */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (horizonOther()) return HorizonTurns.shape(state, level, pos, false);
        return Block.box(0.0, 0.0, 0.0, 16.0, 2.0 * (Math.min(getAge(state), 7) + 1), 16.0);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.FARMLAND);
    }

    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    public int getMaxAge() {
        return 7;
    }

    public int getAge(BlockState state) {
        return state.getValue(getAgeProperty());
    }

    public BlockState getStateForAge(int age) {
        return defaultBlockState().setValue(getAgeProperty(), age);
    }

    public final boolean isMaxAge(BlockState state) {
        return getAge(state) >= getMaxAge();
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !isMaxAge(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1) || level.getRawBrightness(pos, 0) < 9) return;
        int age = getAge(state);
        if (age >= getMaxAge()) return;
        float speed = getGrowthSpeed(state, level, pos);
        if (!CommonHooks.canCropGrow(level, pos, state, random.nextInt((int) (25.0F / speed) + 1) == 0)) return;
        level.setBlock(pos, getStateForAge(age + 1), 2);
        CommonHooks.fireCropGrowPost(level, pos, state);
    }

    public void growCrops(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, getStateForAge(Math.min(getAge(state) + getBonemealAgeIncrease(level), getMaxAge())), 2);
    }

    protected int getBonemealAgeIncrease(Level level) {
        return Mth.nextInt(level.random, 2, 5);
    }

    /** By the soil under it and around, a wet one three times a dry one's, a quarter for those beside; half as fast among others of its kind but in one row. */
    protected static float getGrowthSpeed(BlockState blockState, BlockGetter level, BlockPos pos) {
        Block block = blockState.getBlock();
        float speed = 1.0F;
        BlockPos under = pos.below();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                float gives = 0.0F;
                BlockPos at = under.offset(x, 0, z);
                BlockState soil = level.getBlockState(at);
                TriState bears = soil.canSustainPlant(level, at, Direction.UP, blockState);
                if (bears.isDefault() ? soil.is(Blocks.FARMLAND) : bears.isTrue()) gives = soil.isFertile(level, at) ? 3.0F : 1.0F;
                speed += x == 0 && z == 0 ? gives : gives / 4.0F;
            }
        }
        BlockPos north = pos.north(), south = pos.south(), west = pos.west(), east = pos.east();
        boolean along = level.getBlockState(west).is(block) || level.getBlockState(east).is(block);
        boolean across = level.getBlockState(north).is(block) || level.getBlockState(south).is(block);
        if (along && across || level.getBlockState(west.north()).is(block) || level.getBlockState(east.north()).is(block) || level.getBlockState(east.south()).is(block)
                || level.getBlockState(west.south()).is(block)) speed /= 2.0F;
        return speed;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (horizonOther()) return super.canSurvive(state, level, pos);
        return hasSufficientLight(level, pos) && super.canSurvive(state, level, pos);
    }

    protected static boolean hasSufficientLight(LevelReader level, BlockPos pos) {
        return level.getRawBrightness(pos, 0) >= 8;
    }

    /** A ravager tramples it, where the world lets mobs do so. */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!horizonOther() && entity.getType() == EntityType.RAVAGER && net.neoforged.neoforge.event.EventHooks.canEntityGrief(level, entity)) level.destroyBlock(pos, true, entity);
        super.entityInside(state, level, pos, entity);
    }

    protected ItemLike getBaseSeedId() {
        return Items.WHEAT_SEEDS;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return horizonOther() ? super.getCloneItemStack(level, pos, state) : new ItemStack(getBaseSeedId());
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return !isMaxAge(state);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        growCrops(level, pos, state);
    }
}
