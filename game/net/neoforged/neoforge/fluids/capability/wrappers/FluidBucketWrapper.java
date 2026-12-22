package net.neoforged.neoforge.fluids.capability.wrappers;

import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * The stand-in for NeoForge's FluidBucketWrapper: a bucket as a container of one bucket's volume, whole or not at all, one
 * at a time (a stack of several takes and gives nothing). Filled or emptied it is another item, a new stack: what the
 * bucket had of its own (a name, a cost) is gone. Observed in a server (BucketProbe).
 */
public class FluidBucketWrapper implements IFluidHandlerItem {
    protected ItemStack container;

    public FluidBucketWrapper(ItemStack container) {
        this.container = container;
    }

    @Override
    public ItemStack getContainer() {
        return container;
    }

    /** Whether a bucket of it is: the fluid's own, or none. */
    public boolean canFillFluidType(FluidStack fluid) {
        return !fluid.getFluidType().getBucket(fluid).isEmpty();
    }

    /** What the bucket holds: its item's content, milk in milk's once a mod asked for it as a fluid; anything else nothing. */
    public FluidStack getFluid() {
        if (container.getItem() instanceof BucketItem bucket) return new FluidStack(bucket.content, FluidType.BUCKET_VOLUME);
        boolean milk = net.neoforged.neoforge.common.NeoForgeMod.horizonMilkFluid() && container.getItem() == net.neoforged.neoforge.registries.HorizonRegistries.item("minecraft:milk_bucket");
        return milk ? new FluidStack(net.neoforged.neoforge.common.NeoForgeMod.MILK.get(), FluidType.BUCKET_VOLUME) : FluidStack.EMPTY;
    }

    protected void setFluid(FluidStack fluid) {
        container = fluid.isEmpty() ? new ItemStack(Items.BUCKET) : FluidUtil.getFilledBucket(fluid);
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return getFluid();
    }

    @Override
    public int getTankCapacity(int tank) {
        return FluidType.BUCKET_VOLUME;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return true;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (container.getCount() != 1 || resource.getAmount() < FluidType.BUCKET_VOLUME || !getFluid().isEmpty() || !canFillFluidType(resource)) return 0;
        if (action.execute()) setFluid(resource);
        return FluidType.BUCKET_VOLUME;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        FluidStack held = getFluid();
        if (!FluidStack.isSameFluidSameComponents(held, resource)) return FluidStack.EMPTY;
        return drain(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (container.getCount() != 1 || maxDrain < FluidType.BUCKET_VOLUME) return FluidStack.EMPTY;
        FluidStack held = getFluid();
        if (!held.isEmpty() && action.execute()) setFluid(FluidStack.EMPTY);
        return held;
    }
}
