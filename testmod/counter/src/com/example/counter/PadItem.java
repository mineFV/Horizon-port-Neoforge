package com.example.counter;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;

/** An item with a menu of its own, over no block: two places for as long as it is open, which it is while its player holds the item in the hand they used it with. */
public class PadItem extends Item {
    public static final DeferredHolder<MenuType<?>, MenuType<Pad>> TYPE = DialMenu.TYPES.register("pad", () -> IMenuTypeExtension.create((id, inventory, data) -> new Pad(id, inventory, data.readEnum(InteractionHand.class))));

    public PadItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!level.isClientSide) player.openMenu(new SimpleMenuProvider((id, inventory, who) -> new Pad(id, inventory, hand), Component.literal("Pad")), data -> data.writeEnum(hand));
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
    }

    /** What is left in its places goes to its player as it closes. */
    public static class Pad extends AbstractContainerMenu {
        private final SimpleContainer places = new SimpleContainer(2);
        private final InteractionHand hand;

        Pad(int id, Inventory inventory, InteractionHand hand) {
            super(TYPE.get(), id);
            this.hand = hand;
            addSlot(new Slot(places, 0, 62, 20));
            addSlot(new Slot(places, 1, 98, 20) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.is(ModItems.TALLY);
                }
            });
            for (int row = 0; row < 3; row++) for (int column = 0; column < 9; column++) addSlot(new Slot(inventory, 9 + row * 9 + column, 8 + column * 18, 51 + row * 18));
            for (int column = 0; column < 9; column++) addSlot(new Slot(inventory, column, 8 + column * 18, 109));
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            Slot slot = slots.get(index);
            ItemStack stack = slot.getItem(), before = stack.copy();
            if (stack.isEmpty() || !(index < 2 ? moveItemStackTo(stack, 2, slots.size(), true) : moveItemStackTo(stack, 0, 2, false))) return ItemStack.EMPTY;
            slot.setByPlayer(stack);
            return before;
        }

        @Override
        public boolean stillValid(Player player) {
            return player.getItemInHand(hand).getItem() instanceof PadItem;
        }

        @Override
        public void removed(Player player) {
            super.removed(player);
            clearContainer(player, places);
        }
    }
}
