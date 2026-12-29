package net.minecraft.world.item;

/** The stand-in for the game's Tier, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface Tier {
    int getUses();

    float getSpeed();

    float getAttackDamageBonus();

    net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops();

    int getEnchantmentValue();

    net.minecraft.world.item.crafting.Ingredient getRepairIngredient();
}
