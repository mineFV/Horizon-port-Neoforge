package horizonneo.probe;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;

/**
 * Buckets as fluid containers: which items NeoForge makes one of by itself (the game's, milk's once asked for as a fluid,
 * a mod's own), and what filling and emptying each does; each fluid's bucket; milk's fluid type. In a server only.
 */
final class BucketProbe {
    private BucketProbe() {}

    private static Fluid fluid(String id) {
        return BuiltInRegistries.FLUID.get(ResourceLocation.parse(id));
    }

    private static String f(FluidStack s) {
        return s.isEmpty() ? "none" : s.getAmount() + " " + BuiltInRegistries.FLUID.getKey(s.getFluid()).getPath() + (s.isComponentsPatchEmpty() ? "" : " changed");
    }

    private static String i(ItemStack s) {
        return s.getCount() + " " + BuiltInRegistries.ITEM.getKey(s.getItem()).getPath() + (s.isComponentsPatchEmpty() ? "" : " changed");
    }

    static void run() {
        net.neoforged.neoforge.common.NeoForgeMod.enableMilkFluid();
        List<Fluid> fluids = List.of(Fluids.WATER, Fluids.LAVA, Fluids.EMPTY, Fluids.FLOWING_WATER, fluid("minecraft:milk"), fluid("minecraft:flowing_milk"), ModFluidProbe.SOURCE.get(), ModFluidProbe.BREW.get(),
                ModFluidProbe.FLOWING_BREW.get());
        List<Item> items = List.of(Items.BUCKET, IngredientProbe.item("water_bucket"), Items.LAVA_BUCKET, IngredientProbe.item("milk_bucket"), IngredientProbe.item("cod_bucket"), IngredientProbe.item("powder_snow_bucket"),
                ModFluidProbe.BREW_BUCKET.get(), ModFluidProbe.OWN_BUCKET.get(), Items.DIAMOND);
        for (Fluid fl : fluids) {
            String id = BuiltInRegistries.FLUID.getKey(fl).getPath();
            p("fluid itself " + id, () -> fl + " " + fl.builtInRegistryHolder().key() + " " + (BuiltInRegistries.FLUID.wrapAsHolder(fl) == fl.builtInRegistryHolder()) + " " + BuiltInRegistries.FLUID.getKey(fl) + " "
                    + new FluidStack(fl, 1000));
            p("bucket of " + id, () -> BuiltInRegistries.ITEM.getKey(fl.getBucket()) + " " + i(fl.getFluidType().getBucket(new FluidStack(fl, 1))) + " " + i(FluidUtil.getFilledBucket(new FluidStack(fl, 5000)))
                    + " " + i(fl.getFluidType().getBucket(FluidStack.EMPTY)));
        }
        for (Item item : items) {
            String id = BuiltInRegistries.ITEM.getKey(item).getPath();
            p("bucket handler " + id, () -> {
                IFluidHandlerItem h = new ItemStack(item).getCapability(Capabilities.FluidHandler.ITEM);
                return h == null ? "none" : h.getClass().getName() + " " + h.getTanks() + " " + f(h.getFluidInTank(0)) + " " + f(h.getFluidInTank(7)) + " " + h.getTankCapacity(0) + " " + h.getTankCapacity(-1) + " "
                        + fluids.stream().map(fl -> h.isFluidValid(0, new FluidStack(fl, 1))).toList();
            });
            for (int count : new int[] {1, 2}) {
                p("bucket filled " + id + " x" + count, () -> tried(item, count, fluids, false));
                p("bucket emptied " + id + " x" + count, () -> tried(item, count, fluids, true));
            }
        }
        p("bucket changed", () -> {
            ItemStack full = new ItemStack(IngredientProbe.item("water_bucket")), empty = new ItemStack(Items.BUCKET);
            full.set(DataComponents.REPAIR_COST, 3);
            empty.set(DataComponents.REPAIR_COST, 3);
            FluidStack water = new FluidStack(Fluids.WATER, 1000);
            water.set(DataComponents.REPAIR_COST, 3);
            IFluidHandlerItem a = full.getCapability(Capabilities.FluidHandler.ITEM), b = empty.getCapability(Capabilities.FluidHandler.ITEM), c = full.getCapability(Capabilities.FluidHandler.ITEM);
            return (a.getContainer() == full) + (a == full.getCapability(Capabilities.FluidHandler.ITEM) ? " one" : " another each time") + " " + f(c.drain(water, FluidAction.EXECUTE)) + " " + f(a.drain(1000, FluidAction.EXECUTE)) + " "
                    + i(a.getContainer()) + " " + b.fill(water, FluidAction.EXECUTE) + " " + i(b.getContainer()) + " " + f(b.getFluidInTank(0)) + " " + i(full) + " " + i(empty);
        });
        p("bucket milk", () -> {
            net.neoforged.neoforge.fluids.FluidType t = fluid("minecraft:milk").getFluidType();
            return t.getLightLevel() + " " + t.getDensity() + " " + t.getTemperature() + " " + t.getViscosity() + " " + t.getRarity() + " " + t.getDescriptionId() + " " + t + " " + t.isAir() + " "
                    + (fluid("minecraft:flowing_milk").getFluidType() == t) + " " + new FluidStack(fluid("minecraft:milk"), 5).getHoverName() + " " + net.neoforged.neoforge.common.NeoForgeMod.MILK.getId() + " "
                    + (net.neoforged.neoforge.common.NeoForgeMod.MILK.get() == fluid("minecraft:milk")) + " " + (fluid("minecraft:milk") instanceof net.minecraft.world.level.material.FlowingFluid) + " "
                    + fluid("minecraft:milk").isSame(fluid("minecraft:flowing_milk")) + " " + fluid("minecraft:milk") + " " + t.getSound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL).getLocation() + " "
                    + t.getSound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY).getLocation();
        });
    }

    /** Each amount, simulated and done, of each fluid (or of any, emptying): what is taken or given, the container then, whether it is still the same stack. */
    private static String tried(Item item, int count, List<Fluid> fluids, boolean emptied) {
        StringBuilder b = new StringBuilder();
        for (int amount : new int[] {-1, 0, 999, 1000, 5000}) {
            for (FluidAction action : FluidAction.values()) {
                if (emptied) {
                    FluidBucketWrapper w = new FluidBucketWrapper(new ItemStack(item, count));
                    ItemStack before = w.getContainer();
                    said(b, amount + " " + action.simulate(), f(w.drain(amount, action)), "none", w, before);
                }
                for (Fluid fl : fluids) {
                    FluidBucketWrapper w = new FluidBucketWrapper(new ItemStack(item, count));
                    ItemStack before = w.getContainer();
                    FluidStack stack = new FluidStack(fl, amount);
                    String key = amount + " " + BuiltInRegistries.FLUID.getKey(fl).getPath() + " " + action.simulate();
                    if (emptied) said(b, key, f(w.drain(stack, action)), "none", w, before);
                    else said(b, key, String.valueOf(w.fill(stack, action)), "0", w, before);
                }
            }
        }
        return b.length() == 0 ? "nothing" : b.toString();
    }

    private static void said(StringBuilder b, String key, String got, String nothing, FluidBucketWrapper w, ItemStack before) {
        if (got.equals(nothing) && w.getContainer() == before) return;
        b.append(key).append("=").append(got).append(' ').append(i(w.getContainer())).append(w.getContainer() == before).append(' ').append(f(w.getFluid())).append("; ");
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
