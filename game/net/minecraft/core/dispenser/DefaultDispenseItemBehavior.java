package net.minecraft.core.dispenser;

import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's DefaultDispenseItemBehavior: made as a mod makes one (its subclasses override execute).
 * A dispenser at work is Horizon's world's: dispensing, and the game's own execute (dropping the stack in front), refuse.
 */
public class DefaultDispenseItemBehavior implements DispenseItemBehavior {
    public DefaultDispenseItemBehavior() {}

    @Override
    public final ItemStack dispense(BlockSource source, ItemStack stack) {
        throw new UnsupportedOperationException("a dispenser at work isn't modelled (horizon-port-neoforge)");
    }

    protected ItemStack execute(BlockSource source, ItemStack stack) {
        throw new UnsupportedOperationException("a dispenser at work isn't modelled (horizon-port-neoforge)");
    }
}
