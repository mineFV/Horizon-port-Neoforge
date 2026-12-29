package net.neoforged.neoforge.event.entity.player;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.util.TriState;

/** The stand-in for NeoForge's ItemEntityPickupEvent: a player over something on the ground: whether they take it (Pre), or that they did (Post). */
public abstract class ItemEntityPickupEvent extends Event {
    private final Player player;
    private final ItemEntity itemEntity;

    public ItemEntityPickupEvent(Player player, ItemEntity itemEntity) {
        this.player = player;
        this.itemEntity = itemEntity;
    }

    public Player getPlayer() {
        return player;
    }

    public ItemEntity getItemEntity() {
        return itemEntity;
    }

    /** The stand-in for ItemEntityPickupEvent.Pre: as the game has it, unless a listener says. */
    public static class Pre extends ItemEntityPickupEvent {
        private TriState canPickup = TriState.DEFAULT;

        public Pre(Player player, ItemEntity itemEntity) {
            super(player, itemEntity);
        }

        public void setCanPickup(TriState state) {
            canPickup = state;
        }

        public TriState canPickup() {
            return canPickup;
        }
    }

    /** The stand-in for ItemEntityPickupEvent.Post: what was there, and what is left of it. */
    public static class Post extends ItemEntityPickupEvent {
        private final ItemStack originalStack;

        public Post(Player player, ItemEntity itemEntity, ItemStack originalStack) {
            super(player, itemEntity);
            this.originalStack = originalStack;
        }

        public ItemStack getOriginalStack() {
            return originalStack.copy();
        }

        public ItemStack getCurrentStack() {
            return getItemEntity().getItem().copy();
        }
    }
}
