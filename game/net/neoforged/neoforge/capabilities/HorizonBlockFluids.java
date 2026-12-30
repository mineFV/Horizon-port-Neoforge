package net.neoforged.neoforge.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.HorizonWorld;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Not NeoForge's: the tanks of a block that isn't the mod's, as one side of it reaches them: another mod's, through Horizon's own handler of them there (FLUIDS), asked each time. A fluid the mod's
 * game doesn't know (another mod's own) shows as none; one with components goes neither in nor out.
 */
final class HorizonBlockFluids implements IFluidHandler {
    private final Level level;
    private final BlockPos pos;
    private final String at;

    private HorizonBlockFluids(Level level, BlockPos pos, String at) {
        this.level = level;
        this.pos = pos;
        this.at = at;
    }

    /** Those through that side (null: none in particular); null where there are none. */
    static HorizonBlockFluids of(Level level, BlockPos pos, Direction side) {
        HorizonBlockFluids fluids = new HorizonBlockFluids(level, pos.immutable(), " " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + (side == null ? "-" : side.ordinal()));
        String size = fluids.ask("size", "");
        return size == null || size.equals("-") ? null : fluids;
    }

    private String ask(String what, String about) {
        return HorizonWorld.ask(level, "tank " + what + at + about);
    }

    private int number(String what, String about) {
        String answer = ask(what, about);
        return answer == null || answer.equals("-") ? 0 : Integer.parseInt(answer);
    }

    @Override
    public int getTanks() {
        return number("size", "");
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        String held = ask("held", " " + tank);
        if (held == null || held.equals("-")) return FluidStack.EMPTY;
        int cut = held.indexOf(' ');
        Fluid fluid = BuiltInRegistries.FLUID.get(ResourceLocation.parse(held.substring(0, cut)));
        return fluid == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(fluid, Integer.parseInt(held.substring(cut + 1)));
    }

    @Override
    public int getTankCapacity(int tank) {
        return number("most", " " + tank);
    }

    private static String named(FluidStack stack) {
        return " " + BuiltInRegistries.FLUID.getKey(stack.getFluid());
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return !stack.isEmpty() && stack.isComponentsPatchEmpty() && number("fits", " " + tank + named(stack)) > 0;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !resource.isComponentsPatchEmpty()) return 0;
        return number("fill", " " + resource.getAmount() + " " + action.execute() + named(resource));
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !resource.isComponentsPatchEmpty()) return FluidStack.EMPTY;
        int came = number("drain", " " + resource.getAmount() + " " + action.execute() + named(resource));
        return came <= 0 ? FluidStack.EMPTY : resource.copyWithAmount(came);
    }

    /** Of the first of its tanks that gives any. */
    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        for (int i = 0, n = maxDrain <= 0 ? 0 : getTanks(); i < n; i++) {
            FluidStack held = getFluidInTank(i);
            FluidStack came = held.isEmpty() ? held : drain(held.copyWithAmount(maxDrain), action);
            if (!came.isEmpty()) return came;
        }
        return FluidStack.EMPTY;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof HorizonBlockFluids o && at.equals(o.at) && level.dimension().equals(o.level.dimension());
    }

    @Override
    public int hashCode() {
        return pos.hashCode();
    }
}
