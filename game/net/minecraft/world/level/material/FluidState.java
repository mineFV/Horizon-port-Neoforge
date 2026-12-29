package net.minecraft.world.level.material;

/** The stand-in for the game's FluidState: a state of a fluid, its answers its fluid's (observed, `standins --horizon-src`). */
public final class FluidState extends net.minecraft.world.level.block.state.StateHolder<Fluid, FluidState> implements net.neoforged.neoforge.common.extensions.IFluidStateExtension {
    /** Fluid's: the game's own constructor takes the state's properties as its maps, which aren't modelled. */
    public FluidState(Fluid fluid, java.util.Map<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> values) {
        super(fluid, values);
    }

    public Fluid getType() {
        return owner;
    }

    public boolean isEmpty() {
        return owner.isEmpty();
    }

    public boolean isSource() {
        return owner.isSource(this);
    }

    public float getHeight(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        return getType().getHeight(this, level, pos);
    }

    public float getOwnHeight() {
        return getType().getOwnHeight(this);
    }

    public int getAmount() {
        return owner.getAmount(this);
    }

    public boolean is(Fluid fluid) {
        return owner == fluid;
    }

    public boolean is(net.minecraft.tags.TagKey<Fluid> tag) {
        return owner.builtInRegistryHolder().is(tag);
    }

    /** Its fluid's block of this state (observed on each state of the game's blocks: FlowProbe). */
    public net.minecraft.world.level.block.state.BlockState createLegacyBlock() {
        return owner.createLegacyBlock(this);
    }

    public java.util.stream.Stream<net.minecraft.tags.TagKey<Fluid>> getTags() {
        return owner.builtInRegistryHolder().tags();
    }

    public float getExplosionResistance() {
        return getType().horizonResistance();
    }

    /** From its block's floor to how high it stands there. */
    public net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        return isEmpty() ? net.minecraft.world.phys.shapes.Shapes.empty() : net.minecraft.world.phys.shapes.Shapes.box(0.0, 0.0, 0.0, 1.0, getHeight(level, pos), 1.0);
    }
}
