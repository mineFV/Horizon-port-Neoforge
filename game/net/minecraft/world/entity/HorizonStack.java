package net.minecraft.world.entity;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.HorizonAsk;

/**
 * Not the game's: a stack of Horizon's world's (what an entity wears, an item on the ground) as the mod's Java has it: the game's own
 * object, which it changes in place. What it changed goes to Horizon before anything there may look at it, and as the Java's
 * turn ends; the object stays the same while Horizon's stack is the one it stands for.
 */
public final class HorizonStack implements HorizonEntities.Touched {
    /** The questions that ask for it, and that change it (the stack's own text after it, "-" for nothing). */
    private final String asks;
    private final String gives;
    private ItemStack now = ItemStack.EMPTY;
    private ItemStack was = ItemStack.EMPTY;
    private int at = -1;

    public HorizonStack(String asks, String gives) {
        this.asks = asks;
        this.gives = gives;
    }

    /** One the mod gave Horizon itself: its own object stands for it from now on. */
    public HorizonStack(String asks, String gives, ItemStack given) {
        this(asks, gives);
        this.now = given;
        this.was = given.copy();
    }

    public ItemStack get() {
        if (at != HorizonEntities.turn()) {
            net.minecraft.nbt.Tag tag = HorizonAsk.tag(asks);
            ItemStack there = tag instanceof net.minecraft.nbt.CompoundTag c && !c.isEmpty() ? ItemStack.parseOptional(net.minecraft.core.HorizonAccess.INSTANCE, c) : ItemStack.EMPTY;
            if (!ItemStack.matches(there, was)) {
                now = there;
                was = there.copy();
            }
            at = HorizonEntities.turn();
        }
        HorizonEntities.touched(this);
        return now;
    }

    public void set(ItemStack stack) {
        get();
        now = stack;
        horizonGivesBack();
    }

    @Override
    public void horizonGivesBack() {
        if (ItemStack.matches(now, was)) return;
        give(gives, now);
        was = now.copy();
    }

    /** What `question` names holds that from now on. */
    public static void give(String question, ItemStack stack) {
        String saved = stack.isEmpty() ? "-" : stack.save(net.minecraft.core.HorizonAccess.INSTANCE).toString();
        if (!"true".equals(HorizonAsk.ask(question + " " + saved))) throw new UnsupportedOperationException("Horizon doesn't take " + stack + ": " + question + " (horizon-port-neoforge)");
    }

    @Override
    public void horizonEnds() {
        at = -1;
    }
}
