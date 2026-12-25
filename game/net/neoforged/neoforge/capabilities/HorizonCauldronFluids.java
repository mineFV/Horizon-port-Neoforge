package net.neoforged.neoforge.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizonGameBlocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Not NeoForge's: what it gives for a cauldron, whichever side of it is asked: a tank of a bucket, filled when it is empty and emptied when it is full, by the bucket. Observed (essais' explore
 * Handlers and Cauldron2): a third of water is 333, two 666; less than a bucket neither goes in nor out; powder snow's cauldron has none.
 */
final class HorizonCauldronFluids implements IFluidHandler {
    private static final int BUCKET = 1000;
    private final Level level;
    private final BlockPos pos;

    private HorizonCauldronFluids(Level level, BlockPos pos) {
        this.level = level;
        this.pos = pos;
    }

    /** What a cauldron in that state holds; null for another block. */
    private static FluidStack held(BlockState state) {
        return switch (BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString()) {
            case "minecraft:cauldron" -> FluidStack.EMPTY;
            case "minecraft:lava_cauldron" -> new FluidStack(Fluids.LAVA, BUCKET);
            case "minecraft:water_cauldron" -> {
                int thirds = state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL_CAULDRON);
                yield new FluidStack(Fluids.WATER, thirds == 3 ? BUCKET : 333 * thirds);
            }
            default -> null;
        };
    }

    static HorizonCauldronFluids of(Level level, BlockPos pos, BlockState state) {
        return held(state) == null ? null : new HorizonCauldronFluids(level, pos.immutable());
    }

    private FluidStack held() {
        FluidStack held = held(level.getBlockState(pos));
        if (held == null) throw new IllegalStateException("Unexpected error: no cauldron at location " + pos);
        return held;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return held();
    }

    @Override
    public int getTankCapacity(int tank) {
        return BUCKET;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return stack.getFluid() == Fluids.WATER || stack.getFluid() == Fluids.LAVA;
    }

    private void becomes(String state) {
        level.setBlockAndUpdate(pos, HorizonGameBlocks.state(state));
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.getAmount() < BUCKET || !isFluidValid(0, resource) || !held().isEmpty()) return 0;
        if (action.execute()) becomes(resource.getFluid() == Fluids.LAVA ? "minecraft:lava_cauldron" : "minecraft:water_cauldron[level=3]");
        return BUCKET;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return !resource.isEmpty() && FluidStack.isSameFluidSameComponents(resource, held()) ? drain(resource.getAmount(), action) : FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        FluidStack held = held();
        if (maxDrain < BUCKET || held.getAmount() < BUCKET) return FluidStack.EMPTY;
        if (action.execute()) becomes("minecraft:cauldron");
        return held;
    }
}
