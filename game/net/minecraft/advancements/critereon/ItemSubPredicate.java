package net.minecraft.advancements.critereon;

/** The stand-in for the game's ItemSubPredicate: one more thing asked of a stack. */
public interface ItemSubPredicate {
    boolean matches(net.minecraft.world.item.ItemStack stack);

    /** The stand-in for ItemSubPredicate.Type: a kind of them, by how it is written. */
    record Type<T extends ItemSubPredicate>(com.mojang.serialization.Codec<T> codec) {}
}
