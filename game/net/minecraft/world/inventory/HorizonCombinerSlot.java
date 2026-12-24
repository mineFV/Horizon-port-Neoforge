package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Not the game's: a slot of an ItemCombinerMenu: one of what it takes, or (`makes`) what it makes of them, which the menu says who may take. */
final class HorizonCombinerSlot extends Slot {
    private final ItemCombinerMenu menu;
    private final ItemCombinerMenuSlotDefinition.SlotDefinition of;
    private final boolean makes;

    HorizonCombinerSlot(ItemCombinerMenu menu, Container container, ItemCombinerMenuSlotDefinition.SlotDefinition of, boolean makes) {
        super(container, of.slotIndex(), of.x(), of.y());
        this.menu = menu;
        this.of = of;
        this.makes = makes;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return !makes && of.mayPlace().test(stack);
    }

    @Override
    public boolean mayPickup(Player player) {
        return makes ? menu.mayPickup(player, hasItem()) : super.mayPickup(player);
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        if (makes) menu.onTake(player, stack);
        else super.onTake(player, stack);
    }
}
