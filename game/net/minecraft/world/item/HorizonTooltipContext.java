package net.minecraft.world.item;

/**
 * Not the game's: Item.TooltipContext.EMPTY, the context the bridge gives an item's tooltip (no level). What a context
 * gives isn't modelled: asking it refuses.
 */
final class HorizonTooltipContext implements Item.TooltipContext {
    @Override
    public net.minecraft.core.HolderLookup.Provider registries() {
        throw new UnsupportedOperationException("a tooltip's context isn't modelled: registries (horizon-port-neoforge)");
    }

    @Override
    public float tickRate() {
        throw new UnsupportedOperationException("a tooltip's context isn't modelled: tickRate (horizon-port-neoforge)");
    }
}
