package net.neoforged.neoforge.fluids;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** The stand-in for NeoForge's FluidUtil: a fluid's bucket, and what goes between a tank and what a player holds, as its documentation says it (observed: BucketProbe, TankProbe). What it does of the world's own fluids isn't here. */
public class FluidUtil {
    private FluidUtil() {}

    /** What a player holds is filled from the block, else emptied into it. */
    public static boolean interactWithFluidHandler(Player player, InteractionHand hand, Level level, BlockPos pos, Direction side) {
        return getFluidHandler(level, pos, side).map(tank -> interactWithFluidHandler(player, hand, tank)).orElse(false);
    }

    public static boolean interactWithFluidHandler(Player player, InteractionHand hand, IFluidHandler handler) {
        ItemStack held = player.getItemInHand(hand);
        IItemHandler pockets = held.isEmpty() ? null : player.getCapability(Capabilities.ItemHandler.ENTITY);
        if (pockets == null) return false;
        FluidActionResult done = tryFillContainerAndStow(held, handler, pockets, Integer.MAX_VALUE, player, true);
        if (!done.isSuccess()) done = tryEmptyContainerAndStow(held, handler, pockets, Integer.MAX_VALUE, player, true);
        if (done.isSuccess()) player.setItemInHand(hand, done.getResult());
        return done.isSuccess();
    }

    public static FluidActionResult tryFillContainer(ItemStack container, IFluidHandler fluidSource, int maxAmount, Player player, boolean doFill) {
        return one(container, fluidSource, maxAmount, player, doFill, true);
    }

    public static FluidActionResult tryEmptyContainer(ItemStack container, IFluidHandler fluidDestination, int maxAmount, Player player, boolean doDrain) {
        return one(container, fluidDestination, maxAmount, player, doDrain, false);
    }

    /** One of these containers, by itself: the stack given stays as it is. The container is changed even when the tank isn't to be. */
    private static FluidActionResult one(ItemStack container, IFluidHandler tank, int most, Player player, boolean really, boolean fills) {
        IFluidHandlerItem held = getFluidHandler(container.copyWithCount(1)).orElse(null);
        if (held == null) return FluidActionResult.FAILURE;
        IFluidHandler to = fills ? held : tank, from = fills ? tank : held;
        // A bucket gives all it has or nothing: into a tank with room for less, none; asked what would come of it, it comes back as it was, as if it had (observed: TankProbe).
        FluidStack some = tryFluidTransfer(to, from, most, really);
        if (some.isEmpty()) return FluidActionResult.FAILURE;
        if (really) {
            SoundEvent sound = player == null ? null : some.getFluidType().getSound(fills ? SoundActions.BUCKET_FILL : SoundActions.BUCKET_EMPTY);
            if (sound != null) player.level().playSound(null, player.getX(), player.getY() + 0.5, player.getZ(), sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        } else if (fills) {
            held.fill(some, FluidAction.EXECUTE);
        } else {
            held.drain(some, FluidAction.EXECUTE);
        }
        return new FluidActionResult(held.getContainer());
    }

    public static FluidActionResult tryFillContainerAndStow(ItemStack container, IFluidHandler fluidSource, IItemHandler inventory, int maxAmount, Player player, boolean doFill) {
        return stowed(container, fluidSource, inventory, maxAmount, player, doFill, true);
    }

    public static FluidActionResult tryEmptyContainerAndStow(ItemStack container, IFluidHandler fluidDestination, IItemHandler inventory, int maxAmount, Player player, boolean doDrain) {
        return stowed(container, fluidDestination, inventory, maxAmount, player, doDrain, false);
    }

    /** One of a stack goes in the inventory, or to the player, or isn't changed when there is no place; in creative what is held stays as it is. */
    private static FluidActionResult stowed(ItemStack container, IFluidHandler tank, IItemHandler inventory, int most, Player player, boolean really, boolean fills) {
        if (container.isEmpty()) return FluidActionResult.FAILURE;
        boolean free = player != null && player.getAbilities().instabuild;
        if (free || container.getCount() == 1) {
            FluidActionResult done = one(container, tank, most, player, really, fills);
            return done.isSuccess() && free ? new FluidActionResult(container) : done;
        }
        FluidActionResult would = one(container, tank, most, player, false, fills);
        if (!would.isSuccess() || player == null && !ItemHandlerHelper.insertItemStacked(inventory, would.getResult(), true).isEmpty()) return FluidActionResult.FAILURE;
        ItemStack left = ItemHandlerHelper.insertItemStacked(inventory, one(container, tank, most, player, really, fills).getResult(), !really);
        if (!left.isEmpty() && player != null && really) ItemHandlerHelper.giveItemToPlayer(player, left);
        ItemStack rest = container.copy();
        rest.shrink(1);
        return new FluidActionResult(rest);
    }

    /** As much as the one gives and the other takes, `maxAmount` at most. */
    public static FluidStack tryFluidTransfer(IFluidHandler fluidDestination, IFluidHandler fluidSource, int maxAmount, boolean doTransfer) {
        return moved(fluidDestination, fluidSource, fluidSource.drain(maxAmount, FluidAction.SIMULATE), doTransfer);
    }

    /** The same of that fluid alone. */
    public static FluidStack tryFluidTransfer(IFluidHandler fluidDestination, IFluidHandler fluidSource, FluidStack resource, boolean doTransfer) {
        FluidStack there = fluidSource.drain(resource, FluidAction.SIMULATE);
        return FluidStack.isSameFluidSameComponents(resource, there) ? moved(fluidDestination, fluidSource, there, doTransfer) : FluidStack.EMPTY;
    }

    private static FluidStack moved(IFluidHandler to, IFluidHandler from, FluidStack there, boolean really) {
        int takes = there.isEmpty() ? 0 : to.fill(there, FluidAction.SIMULATE);
        if (takes <= 0) return FluidStack.EMPTY;
        FluidStack some = there.copyWithAmount(takes);
        if (!really) return some;
        FluidStack taken = from.drain(some, FluidAction.EXECUTE);
        if (!taken.isEmpty()) taken.setAmount(to.fill(taken, FluidAction.EXECUTE));
        return taken;
    }

    public static Optional<IFluidHandlerItem> getFluidHandler(ItemStack itemStack) {
        return Optional.ofNullable(itemStack.getCapability(Capabilities.FluidHandler.ITEM));
    }

    /** What a container of one holds, as one that gives all it can. */
    public static Optional<FluidStack> getFluidContained(ItemStack container) {
        if (container.isEmpty()) return Optional.empty();
        return getFluidHandler(container.copyWithCount(1)).map(held -> held.drain(Integer.MAX_VALUE, FluidAction.SIMULATE)).filter(fluid -> !fluid.isEmpty());
    }

    public static Optional<IFluidHandler> getFluidHandler(Level level, BlockPos blockPos, Direction side) {
        return Optional.ofNullable(level.getCapability(Capabilities.FluidHandler.BLOCK, blockPos, side));
    }

    /** The bucket of a fluid: its own, without what the fluid had besides; none, an empty stack, for one without a bucket. */
    public static ItemStack getFilledBucket(FluidStack fluidStack) {
        return fluidStack.getFluidType().getBucket(fluidStack);
    }
}
