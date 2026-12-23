package net.minecraft.world.item.enchantment;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's Enchantment: one of the data's (HorizonEnchantments): its name, what it goes on, how far, what it goes
 * with. What it does in the world is Horizon's (observed: probe/EnchantProbe).
 */
public record Enchantment(Component description, EnchantmentDefinition definition, HolderSet<Enchantment> exclusiveSet, DataComponentMap effects) {
    public static final int MAX_LEVEL = 255;

    /** What it costs, by its level. */
    public record Cost(int base, int perLevelAboveFirst) {
        public int calculate(int level) {
            return base + perLevelAboveFirst * (level - 1);
        }
    }

    /** What it goes on, how rare and how high it is. */
    public record EnchantmentDefinition(HolderSet<Item> supportedItems, Optional<HolderSet<Item>> primaryItems, int weight, int maxLevel, Cost minCost, Cost maxCost, int anvilCost,
            List<net.minecraft.world.entity.EquipmentSlotGroup> slots) {}

    public HolderSet<Item> getSupportedItems() {
        return definition.supportedItems();
    }

    /** Whether an enchanting table gives it to that: one it goes on, of its first ones where it has some. */
    public boolean isPrimaryItem(ItemStack stack) {
        return isSupportedItem(stack) && (definition.primaryItems().isEmpty() || definition.primaryItems().get().contains(stack.getItemHolder()));
    }

    public boolean isSupportedItem(ItemStack stack) {
        return definition.supportedItems().contains(stack.getItemHolder());
    }

    /** Whether it goes on that (an anvil's question). */
    public boolean canEnchant(ItemStack stack) {
        return isSupportedItem(stack);
    }

    public int getWeight() {
        return definition.weight();
    }

    public int getAnvilCost() {
        return definition.anvilCost();
    }

    public int getMinLevel() {
        return 1;
    }

    public int getMaxLevel() {
        return definition.maxLevel();
    }

    public int getMinCost(int level) {
        return definition.minCost().calculate(level);
    }

    public int getMaxCost(int level) {
        return definition.maxCost().calculate(level);
    }

    /** Whether both may be on one thing: another, that neither excludes. */
    public static boolean areCompatible(Holder<Enchantment> first, Holder<Enchantment> second) {
        return !first.equals(second) && !first.value().exclusiveSet().contains(second) && !second.value().exclusiveSet().contains(first);
    }

    @Override
    public String toString() {
        return "Enchantment " + description.getString();
    }
}
