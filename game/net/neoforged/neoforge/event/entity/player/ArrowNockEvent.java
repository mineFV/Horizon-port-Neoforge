package net.neoforged.neoforge.event.entity.player;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.ICancellableEvent;

/** The stand-in for NeoForge's ArrowNockEvent: a bow is about to be drawn. */
public class ArrowNockEvent extends PlayerEvent implements ICancellableEvent {
    private final ItemStack bow;
    private final InteractionHand hand;
    private final Level level;
    private final boolean hasAmmo;
    private InteractionResultHolder<ItemStack> action;

    public ArrowNockEvent(Player player, ItemStack item, InteractionHand hand, Level level, boolean hasAmmo) {
        super(player);
        this.bow = item;
        this.hand = hand;
        this.level = level;
        this.hasAmmo = hasAmmo;
    }

    public ItemStack getBow() {
        return bow;
    }

    public Level getLevel() {
        return level;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public boolean hasAmmo() {
        return hasAmmo;
    }

    public InteractionResultHolder<ItemStack> getAction() {
        return action;
    }

    public void setAction(InteractionResultHolder<ItemStack> action) {
        this.action = action;
    }
}
