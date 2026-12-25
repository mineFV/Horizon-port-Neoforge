package net.minecraft.world.item.enchantment;

import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's EnchantmentHelper: what a stack's enchantments are and hold (observed: probe/EnchantProbe). */
public class EnchantmentHelper {
    /** Where a stack keeps them: a book, those it would give. */
    private static DataComponentType<ItemEnchantments> component(ItemStack stack) {
        return stack.is(net.neoforged.neoforge.registries.HorizonRegistries.item("minecraft:enchanted_book")) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
    }

    /** The stack's own, as its item has it (NeoForge). */
    public static int getItemEnchantmentLevel(Holder<Enchantment> enchantment, ItemStack stack) {
        return stack.getEnchantmentLevel(enchantment);
    }

    /** What its data say, whatever its item. */
    public static int getTagEnchantmentLevel(Holder<Enchantment> enchantment, ItemStack stack) {
        return stack.getTagEnchantments().getLevel(enchantment);
    }

    /** Changes those it has; what they are then. None at all (a stack without the component) stays none. */
    /** What its enchantments that are for that slot change of whoever has it there (observed: essais' explore EnchMods). */
    public static void forEachModifier(ItemStack stack, net.minecraft.world.entity.EquipmentSlot slot,
            java.util.function.BiConsumer<Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> action) {
        for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Holder<Enchantment>> e : stack.getEnchantments().entrySet()) HorizonEnchantments.changes(e.getKey().value(), e.getIntValue(), slot, action);
    }

    public static ItemEnchantments updateEnchantments(ItemStack stack, Consumer<ItemEnchantments.Mutable> updater) {
        DataComponentType<ItemEnchantments> type = component(stack);
        ItemEnchantments now = stack.get(type);
        if (now == null) return ItemEnchantments.EMPTY;
        ItemEnchantments.Mutable changed = new ItemEnchantments.Mutable(now);
        updater.accept(changed);
        ItemEnchantments then = changed.toImmutable();
        stack.set(type, then);
        return then;
    }

    /** Whether it has them at all, be they none: a stack without the component has no place for them. */
    public static boolean canStoreEnchantments(ItemStack stack) {
        return stack.has(component(stack));
    }

    /** Those a station works with: a book's are those it would give. */
    public static ItemEnchantments getEnchantmentsForCrafting(ItemStack stack) {
        return stack.getOrDefault(component(stack), ItemEnchantments.EMPTY);
    }

    public static void setEnchantments(ItemStack stack, ItemEnchantments enchantments) {
        stack.set(component(stack), enchantments);
    }

    /** Whether one of those it has does something of that kind: as its item has it. */
    public static boolean has(ItemStack stack, DataComponentType<?> componentType) {
        for (Holder<Enchantment> one : stack.getAllEnchantments(HorizonEnchantments.REGISTRY.asLookup()).keySet()) if (one.value().effects().has(componentType)) return true;
        return false;
    }
}
