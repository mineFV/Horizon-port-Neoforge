package net.neoforged.neoforge.client.extensions.common;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * The stand-in for NeoForge's RegisterClientExtensionsEvent, posted before the mod's first screen (HorizonBridge.screens): how its
 * fluids look is kept (IClientFluidTypeExtensions.of), and how its items do (HorizonItemLooks); how its blocks are drawn is Horizon's, from
 * their models: nothing here asks what the mod registers for them.
 */
public final class RegisterClientExtensionsEvent extends Event implements IModBusEvent {
    public RegisterClientExtensionsEvent() {}

    /** Not NeoForge's: how many fluid types have looks of their mod's. */
    public static int horizonFluids() {
        return HorizonFluidLooks.REGISTERED.size();
    }

    public void registerBlock(IClientBlockExtensions extensions, Block... blocks) {}

    @SafeVarargs
    public final void registerBlock(IClientBlockExtensions extensions, Holder<Block>... blocks) {}

    public void registerItem(IClientItemExtensions extensions, Item... items) {
        for (Item item : items) HorizonItemExtensions.register(extensions, item);
    }

    @SafeVarargs
    public final void registerItem(IClientItemExtensions extensions, Holder<Item>... items) {
        for (Holder<Item> item : items) HorizonItemExtensions.register(extensions, item.value());
    }

    public void registerFluidType(IClientFluidTypeExtensions extensions, FluidType... fluidTypes) {
        for (FluidType type : fluidTypes) {
            if (HorizonFluidLooks.REGISTERED.putIfAbsent(type, extensions) != null) throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent.registerFluidType, of one registered");
        }
    }

    @SafeVarargs
    public final void registerFluidType(IClientFluidTypeExtensions extensions, Holder<FluidType>... fluidTypes) {
        for (Holder<FluidType> type : fluidTypes) registerFluidType(extensions, type.value());
    }
}
