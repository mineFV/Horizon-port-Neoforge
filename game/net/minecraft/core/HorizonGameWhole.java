package net.minecraft.core;

/**
 * Not the game's: the game's items, blocks and fluids, all of them, for a registry asked its whole (HorizonRegistry.horizonLists). Apart from the registry: any iteration in
 * a mod's code may reach its iterator, which so names nothing of what makes an item or a block; who makes this one does.
 */
public final class HorizonGameWhole implements HorizonWhole {
    @Override
    public void list(HorizonRegistry<?> registry) {
        registry.horizonList();
    }
}
