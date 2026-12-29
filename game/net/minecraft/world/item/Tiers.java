package net.minecraft.world.item;

/** The stand-in for the game's Tiers, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public enum Tiers implements Tier {
    WOOD(net.minecraft.tags.BlockTags.INCORRECT_FOR_WOODEN_TOOL, 59, 2.0F, 0.0F, 15, () -> net.minecraft.world.item.crafting.Ingredient.of(net.minecraft.tags.ItemTags.PLANKS)),
    STONE(net.minecraft.tags.BlockTags.INCORRECT_FOR_STONE_TOOL, 131, 4.0F, 1.0F, 5, () -> net.minecraft.world.item.crafting.Ingredient.of(net.minecraft.tags.ItemTags.STONE_TOOL_MATERIALS)),
    IRON(net.minecraft.tags.BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 2.0F, 14, () -> net.minecraft.world.item.crafting.Ingredient.of(Items.IRON_INGOT)),
    DIAMOND(net.minecraft.tags.BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 8.0F, 3.0F, 10, () -> net.minecraft.world.item.crafting.Ingredient.of(Items.DIAMOND)),
    GOLD(net.minecraft.tags.BlockTags.INCORRECT_FOR_GOLD_TOOL, 32, 12.0F, 0.0F, 22, () -> net.minecraft.world.item.crafting.Ingredient.of(Items.GOLD_INGOT)),
    NETHERITE(net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 9.0F, 4.0F, 15, () -> net.minecraft.world.item.crafting.Ingredient.of(Items.NETHERITE_INGOT));

    private final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> incorrect;
    private final int uses;
    private final float speed;
    private final float damage;
    private final int enchantmentValue;
    private final java.util.function.Supplier<net.minecraft.world.item.crafting.Ingredient> repair;

    Tiers(net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> incorrect, int uses, float speed, float damage, int enchantmentValue, java.util.function.Supplier<net.minecraft.world.item.crafting.Ingredient> repair) {
        this.incorrect = incorrect;
        this.uses = uses;
        this.speed = speed;
        this.damage = damage;
        this.enchantmentValue = enchantmentValue;
        this.repair = repair;
    }

    @Override
    public int getUses() {
        return uses;
    }

    @Override
    public float getSpeed() {
        return speed;
    }

    @Override
    public float getAttackDamageBonus() {
        return damage;
    }

    @Override
    public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
        return incorrect;
    }

    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    @Override
    public net.minecraft.world.item.crafting.Ingredient getRepairIngredient() {
        return repair.get();
    }
}
