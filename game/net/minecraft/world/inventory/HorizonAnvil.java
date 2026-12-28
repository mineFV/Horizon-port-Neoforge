package net.minecraft.world.inventory;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/** Not the game's: what an anvil makes of one or two things and a name, for its menu (AnvilMenu) and for Horizon's own anvil, when one of the two is the mod's (HorizonBridge.anvil). */
public final class HorizonAnvil {
    private HorizonAnvil() {}

    private static final int EXPENSIVE = 40;

    /** What comes of it, none when it is empty; the levels it costs, and how many of the second thing. */
    public record Made(ItemStack result, int cost, int material) {}

    public static Made of(ItemStack input, ItemStack addition, String name, boolean creative) {
        ItemStack result = input.copy();
        ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(result));
        long tax = (long) input.getOrDefault(DataComponents.REPAIR_COST, 0) + addition.getOrDefault(DataComponents.REPAIR_COST, 0);
        int price = 0, naming = 0, material = 0;
        if (!addition.isEmpty()) {
            boolean book = addition.has(DataComponents.STORED_ENCHANTMENTS);
            if (result.isDamageableItem() && result.getItem().isValidRepairItem(input, addition)) {
                int repair = Math.min(result.getDamageValue(), result.getMaxDamage() / 4);
                if (repair <= 0) {
                    return new Made(ItemStack.EMPTY, 0, material);
                }
                int count = 0;
                while (repair > 0 && count < addition.getCount()) {
                    result.setDamageValue(result.getDamageValue() - repair);
                    price++;
                    repair = Math.min(result.getDamageValue(), result.getMaxDamage() / 4);
                    count++;
                }
                material = count;
            } else {
                if (!book && (!result.is(addition.getItem()) || !result.isDamageableItem())) {
                    return new Made(ItemStack.EMPTY, 0, material);
                }
                if (result.isDamageableItem() && !book) {
                    int left = input.getMaxDamage() - input.getDamageValue(), more = addition.getMaxDamage() - addition.getDamageValue() + result.getMaxDamage() * 12 / 100;
                    int damage = Math.max(0, result.getMaxDamage() - (left + more));
                    if (damage < result.getDamageValue()) {
                        result.setDamageValue(damage);
                        price += 2;
                    }
                }
                boolean some = false, none = false;
                for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Holder<Enchantment>> one : EnchantmentHelper.getEnchantmentsForCrafting(addition).entrySet()) {
                    Holder<Enchantment> enchantment = one.getKey();
                    int there = enchantments.getLevel(enchantment), level = there == one.getIntValue() ? one.getIntValue() + 1 : Math.max(one.getIntValue(), there);
                    boolean fits = input.supportsEnchantment(enchantment);
                    if (creative || input.is(net.neoforged.neoforge.registries.HorizonRegistries.item("minecraft:enchanted_book"))) fits = true;
                    for (Holder<Enchantment> other : enchantments.keySet()) {
                        if (other.equals(enchantment) || Enchantment.areCompatible(enchantment, other)) continue;
                        fits = false;
                        price++;
                    }
                    if (!fits) {
                        none = true;
                        continue;
                    }
                    some = true;
                    level = Math.min(level, enchantment.value().getMaxLevel());
                    enchantments.set(enchantment, level);
                    int fee = enchantment.value().getAnvilCost();
                    price += (book ? Math.max(1, fee / 2) : fee) * level;
                    if (input.getCount() > 1) price = EXPENSIVE;
                }
                if (none && !some) {
                    return new Made(ItemStack.EMPTY, 0, material);
                }
            }
        }
        if (name != null && !StringUtil.isBlank(name)) {
            if (!name.equals(input.getHoverName().getString())) {
                naming = 1;
                price += naming;
                result.set(DataComponents.CUSTOM_NAME, Component.literal(name));
            }
        } else if (input.has(DataComponents.CUSTOM_NAME)) {
            naming = 1;
            price += naming;
            result.remove(DataComponents.CUSTOM_NAME);
        }
        int cost = (int) Math.max(0, Math.min(Integer.MAX_VALUE, tax + price));
        if (price <= 0 || addition.has(DataComponents.STORED_ENCHANTMENTS) && !input.isBookEnchantable(addition)) result = ItemStack.EMPTY;
        if (naming == price && naming > 0 && cost >= EXPENSIVE) cost = EXPENSIVE - 1;
        if (cost >= EXPENSIVE && !creative) result = ItemStack.EMPTY;
        if (!result.isEmpty()) {
            int before = Math.max(result.getOrDefault(DataComponents.REPAIR_COST, 0), addition.getOrDefault(DataComponents.REPAIR_COST, 0));
            result.set(DataComponents.REPAIR_COST, naming != price || naming == 0 ? AnvilMenu.calculateIncreasedRepairCost(before) : before);
            EnchantmentHelper.setEnchantments(result, enchantments.toImmutable());
        }
        return new Made(result, cost, material);
    }
}
