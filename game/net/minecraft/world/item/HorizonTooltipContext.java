package net.minecraft.world.item;

/**
 * Not the game's: Item.TooltipContext's: EMPTY, the context the bridge gives an item's tooltip (no level), and the one of a level a
 * mod's screen gives. What else a context gives isn't modelled: asking it refuses.
 */
record HorizonTooltipContext(net.minecraft.world.level.Level level, net.minecraft.core.HolderLookup.Provider registries) implements Item.TooltipContext {
    @Override
    public net.minecraft.core.HolderLookup.Provider registries() {
        if (registries == null) throw new UnsupportedOperationException("a tooltip's context isn't modelled: registries (horizon-port-neoforge)");
        return registries;
    }

    @Override
    public float tickRate() {
        throw new UnsupportedOperationException("a tooltip's context isn't modelled: tickRate (horizon-port-neoforge)");
    }
}
