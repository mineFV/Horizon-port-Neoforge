package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * A mod's own fluid, made as Mekanism's buckets make theirs (NeoForge's BaseFlowingFluid, a source and a flowing one
 * over a type of the mod's), its states and what can be asked of it without a world; and the integer property a
 * flowing fluid's level is.
 */
final class ModFluidProbe {
    private ModFluidProbe() {}

    static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.FLUID_TYPES, "horizonprobe");
    static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, "horizonprobe");
    static final DeferredHolder<FluidType, FluidType> TYPE = TYPES.register("goo", () -> new FluidType(FluidType.Properties.create()));
    static final DeferredHolder<Fluid, BaseFlowingFluid.Source> SOURCE = FLUIDS.register("goo", () -> new BaseFlowingFluid.Source(properties()));
    static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING = FLUIDS.register("flowing_goo", () -> new BaseFlowingFluid.Flowing(properties()));

    /** Another of that type, with a bucket of the game's own class, and one of a class of the mod's (BucketProbe). */
    static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(Registries.ITEM, "horizonprobe");
    static final DeferredHolder<Fluid, BaseFlowingFluid.Source> BREW = FLUIDS.register("brew", () -> new BaseFlowingFluid.Source(brew()));
    static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_BREW = FLUIDS.register("flowing_brew", () -> new BaseFlowingFluid.Flowing(brew()));
    static final DeferredHolder<net.minecraft.world.item.Item, net.minecraft.world.item.BucketItem> BREW_BUCKET = ITEMS.register("brew_bucket",
            () -> new net.minecraft.world.item.BucketItem(BREW.get(), new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    static final DeferredHolder<net.minecraft.world.item.Item, net.minecraft.world.item.BucketItem> OWN_BUCKET = ITEMS.register("own_bucket", () -> new Own(BREW.get(), new net.minecraft.world.item.Item.Properties()));

    static final class Own extends net.minecraft.world.item.BucketItem {
        Own(Fluid content, net.minecraft.world.item.Item.Properties properties) {
            super(content, properties);
        }
    }

    /** A block of the first one, with a bucket of the game's for want of its own. */
    static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, "horizonprobe");
    static final DeferredHolder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.LiquidBlock> GOO = BLOCKS.register("goo",
            () -> new net.minecraft.world.level.block.LiquidBlock(SOURCE.get(), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().replaceable().noCollission().strength(100.0F)));

    private static BaseFlowingFluid.Properties properties() {
        return new BaseFlowingFluid.Properties(TYPE, SOURCE, FLOWING).block(GOO);
    }

    private static BaseFlowingFluid.Properties brew() {
        return new BaseFlowingFluid.Properties(TYPE, BREW, FLOWING_BREW).bucket(BREW_BUCKET);
    }

    static void run() {
        p("own fluid resists", () -> SOURCE.get().defaultFluidState().getExplosionResistance() + " " + BREW.get().defaultFluidState().getExplosionResistance());
        p("liquid block", () -> {
            net.minecraft.world.level.block.LiquidBlock block = GOO.get();
            StringBuilder b = new StringBuilder().append(block.defaultBlockState()).append(' ').append(block.fluid == SOURCE.get()).append(block.getPickupSound());
            for (net.minecraft.world.level.block.state.BlockState state : block.getStateDefinition().getPossibleStates()) {
                FluidState f = state.getFluidState();
                b.append("; ").append(state.getValue(net.minecraft.world.level.block.LiquidBlock.LEVEL)).append(' ').append(f.getType() == SOURCE.get() ? "source" : f.getType() == FLOWING.get() ? "flowing" : "?").append(f.isSource()).append(f.getAmount())
                        .append(f.getValue(FlowingFluid.FALLING)).append(' ').append(f.createLegacyBlock() == state).append(state.liquid()).append(state.isAir()).append(state.getRenderShape()).append(state.canBeReplaced());
            }
            return b;
        });
        p("fluid states' blocks", () -> {
            StringBuilder b = new StringBuilder();
            for (Fluid of : new Fluid[] {SOURCE.get(), FLOWING.get(), BREW.get()}) {
                for (FluidState f : of.getStateDefinition().getPossibleStates()) b.append(f.createLegacyBlock()).append(' ');
            }
            return b;
        });
        p("integer property", () -> {
            IntegerProperty n = IntegerProperty.create("n", 1, 8);
            return n.getPossibleValues() + " " + n.getName(3) + " " + n.getValue("3") + " " + n.getValue("9") + " " + n.getValue("x") + " " + n.getValue("+3") + " " + n.getValue("03")
                    + " " + n.equals(IntegerProperty.create("n", 1, 8)) + " " + n.equals(IntegerProperty.create("n", 0, 8)) + " " + n.hashCode() + " " + n + " "
                    + attempt(() -> IntegerProperty.create("n", -1, 2)) + " " + attempt(() -> IntegerProperty.create("n", 3, 3));
        });
        p("fluid level", () -> BlockStateProperties.LEVEL_FLOWING + " " + BlockStateProperties.LEVEL_FLOWING.getPossibleValues() + " " + (FlowingFluid.LEVEL == BlockStateProperties.LEVEL_FLOWING));
        p("mod fluid", () -> {
            BaseFlowingFluid.Source source = SOURCE.get();
            BaseFlowingFluid.Flowing flowing = FLOWING.get();
            FluidState s = source.defaultFluidState(), f = flowing.defaultFluidState();
            return source.isSource(s) + " " + source.getAmount(s) + " " + s.getValue(FlowingFluid.FALLING) + " " + flowing.isSource(f) + " " + flowing.getAmount(f) + " "
                    + f.getValue(FlowingFluid.LEVEL) + " " + f.getValue(FlowingFluid.FALLING) + " " + (source.getFluidType() == TYPE.get()) + " " + (flowing.getFluidType() == TYPE.get()) + " "
                    + (source.getSource() == source) + " " + (source.getFlowing() == flowing) + " " + (flowing.getSource() == source) + " " + source.isSame(flowing) + " "
                    + flowing.isSame(source) + " " + source.isSame(net.minecraft.world.level.material.Fluids.WATER) + " " + source.getStateDefinition().getProperties() + " "
                    + flowing.getStateDefinition().getProperties();
        });
    }

    private static String attempt(Supplier<Object> call) {
        try {
            return String.valueOf(call.get());
        } catch (RuntimeException e) {
            return e.getClass().getName() + ": " + e.getMessage();
        }
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
