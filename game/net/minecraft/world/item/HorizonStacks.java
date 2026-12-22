package net.minecraft.world.item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.neoforged.neoforge.fluids.FluidStack;

/** Not the game's: what the ingredients' stacks need. */
public final class HorizonStacks {
    private HorizonStacks() {}

    /** The stacks in their order, of those with the same item and components the first alone. */
    public static List<ItemStack> distinct(Stream<ItemStack> stacks) {
        List<ItemStack> kept = new ArrayList<>();
        Map<Integer, List<ItemStack>> alike = new HashMap<>();
        stacks.forEach(stack -> {
            List<ItemStack> same = alike.computeIfAbsent(ItemStack.hashItemAndComponents(stack), hash -> new ArrayList<>());
            for (ItemStack other : same) if (ItemStack.isSameItemSameComponents(other, stack)) return;
            same.add(stack);
            kept.add(stack);
        });
        return kept;
    }

    /** As distinct, for fluids. */
    public static List<FluidStack> distinctFluids(Stream<FluidStack> stacks) {
        List<FluidStack> kept = new ArrayList<>();
        Map<Integer, List<FluidStack>> alike = new HashMap<>();
        stacks.forEach(stack -> {
            List<FluidStack> same = alike.computeIfAbsent(FluidStack.hashFluidAndComponents(stack), hash -> new ArrayList<>());
            for (FluidStack other : same) if (FluidStack.isSameFluidSameComponents(other, stack)) return;
            same.add(stack);
            kept.add(stack);
        });
        return kept;
    }

    /** The game's barrier, which stands for a tag with nothing in it. */
    public static Item barrier() {
        return net.neoforged.neoforge.registries.HorizonRegistries.item("minecraft:barrier");
    }
}
