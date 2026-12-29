package net.neoforged.neoforge.common.extensions;

import net.neoforged.neoforge.capabilities.ItemCapability;

/**
 * The stand-in for NeoForge's IItemStackExtension: a stack's capabilities, its item's providers' (ItemCapability), and
 * its burn time.
 */
public interface IItemStackExtension {
    default <T, C> T getCapability(ItemCapability<T, C> capability, C context) {
        return capability.getCapability((net.minecraft.world.item.ItemStack) this, context);
    }

    default <T> T getCapability(ItemCapability<T, Void> capability) {
        return capability.getCapability((net.minecraft.world.item.ItemStack) this, null);
    }

    /** Observed (probe/InventoryProbe.java): its item's say; nothing, for an empty one. */
    /** What it changes of whoever has it: its own, or its item's, as those who listen leave them (observed: AttributeProbe). */
    default net.minecraft.world.item.component.ItemAttributeModifiers getAttributeModifiers() {
        net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack) this;
        net.minecraft.world.item.component.ItemAttributeModifiers own = stack.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
        if (own.modifiers().isEmpty()) own = stack.getItem().getDefaultAttributeModifiers(stack);
        net.neoforged.neoforge.event.ItemAttributeModifierEvent event = new net.neoforged.neoforge.event.ItemAttributeModifierEvent(stack, own);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        return event.build();
    }

    default boolean elytraFlightTick(net.minecraft.world.entity.LivingEntity entity, int flightTicks) {
        net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack) this;
        return stack.getItem().elytraFlightTick(stack, entity, flightTicks);
    }

    default boolean canElytraFly(net.minecraft.world.entity.LivingEntity entity) {
        net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack) this;
        return stack.getItem().canElytraFly(stack, entity);
    }

    default boolean canPerformAction(net.neoforged.neoforge.common.ItemAbility itemAbility) {
        net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack) this;
        return !stack.isEmpty() && stack.getItem().canPerformAction(stack, itemAbility);
    }

    /** Observed (`standins --horizon-src`): its item's say. */
    default boolean hasCraftingRemainingItem() {
        net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack) this;
        return stack.getItem().hasCraftingRemainingItem(stack);
    }

    default net.minecraft.world.item.ItemStack getCraftingRemainingItem() {
        net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack) this;
        return stack.getItem().getCraftingRemainingItem(stack);
    }

    /**
     * Observed (`standins --horizon-src`): 0 for an empty stack; else its item's, which FurnaceFuelBurnTimeEvent's
     * listeners on NeoForge.EVENT_BUS may change.
     */
    default int getBurnTime(net.minecraft.world.item.crafting.RecipeType<?> recipeType) {
        net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack) this;
        if (stack.isEmpty()) return 0;
        net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent event =
                new net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent(stack, stack.getItem().getBurnTime(stack, recipeType), recipeType);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        return event.getBurnTime();
    }

    /** Its item's say (observed). */
    default boolean canEquip(net.minecraft.world.entity.EquipmentSlot armorType, net.minecraft.world.entity.LivingEntity entity) {
        net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack) this;
        return stack.getItem().canEquip(stack, armorType, entity);
    }

    /** Observed (FoodProbe): its item's say. */
    default net.minecraft.world.food.FoodProperties getFoodProperties(net.minecraft.world.entity.LivingEntity entity) {
        net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack) this;
        return stack.getItem().getFoodProperties(stack, entity);
    }

    // ---- what enchants it: its item's say

    private net.minecraft.world.item.ItemStack horizonStack() {
        return (net.minecraft.world.item.ItemStack) this;
    }

    default boolean isPrimaryItemFor(net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
        return horizonStack().getItem().isPrimaryItemFor(horizonStack(), enchantment);
    }

    default boolean supportsEnchantment(net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
        return horizonStack().getItem().supportsEnchantment(horizonStack(), enchantment);
    }

    default int getEnchantmentLevel(net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
        return horizonStack().getItem().getEnchantmentLevel(horizonStack(), enchantment);
    }

    default net.minecraft.world.item.enchantment.ItemEnchantments getAllEnchantments(net.minecraft.core.HolderLookup.RegistryLookup<net.minecraft.world.item.enchantment.Enchantment> lookup) {
        return horizonStack().getItem().getAllEnchantments(horizonStack(), lookup);
    }

    default int getEnchantmentValue() {
        return horizonStack().getItem().getEnchantmentValue(horizonStack());
    }

    default boolean isBookEnchantable(net.minecraft.world.item.ItemStack book) {
        return horizonStack().getItem().isBookEnchantable(horizonStack(), book);
    }

    private net.minecraft.world.item.ItemStack stack() {
        return (net.minecraft.world.item.ItemStack) this;
    }

    default boolean canDisableShield(net.minecraft.world.item.ItemStack shield, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.LivingEntity attacker) {
        return stack().getItem().canDisableShield(stack(), shield, entity, attacker);
    }

    default boolean onEntitySwing(net.minecraft.world.entity.LivingEntity entity) {
        return stack().getItem().onEntitySwing(stack(), entity);
    }

    default boolean onEntitySwing(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.InteractionHand hand) {
        return stack().getItem().onEntitySwing(stack(), entity, hand);
    }

    default void onStopUsing(net.minecraft.world.entity.LivingEntity entity, int count) {
        stack().getItem().onStopUsing(stack(), entity, count);
    }

    default int getEntityLifespan(net.minecraft.world.level.Level level) {
        return stack().getItem().getEntityLifespan(stack(), level);
    }

    default float getXpRepairRatio() {
        return stack().getItem().getXpRepairRatio(stack());
    }

    default boolean onDroppedByPlayer(net.minecraft.world.entity.player.Player player) {
        return stack().getItem().onDroppedByPlayer(stack(), player);
    }

    default net.minecraft.network.chat.Component getHighlightTip(net.minecraft.network.chat.Component displayName) {
        return stack().getItem().getHighlightTip(stack(), displayName);
    }

    default boolean isRepairable() {
        return stack().getItem().isRepairable(stack());
    }

    default net.minecraft.world.phys.AABB getSweepHitBox(net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.Entity target) {
        return stack().getItem().getSweepHitBox(stack(), player, target);
    }

    default void onDestroyed(net.minecraft.world.entity.item.ItemEntity itemEntity, net.minecraft.world.damagesource.DamageSource damageSource) {
        stack().getItem().onDestroyed(itemEntity, damageSource);
    }

    default boolean canGrindstoneRepair() {
        return stack().getItem().canGrindstoneRepair(stack());
    }

    default boolean canFitInsideContainerItems() {
        return stack().getItem().canFitInsideContainerItems(stack());
    }

    default boolean canWalkOnPowderedSnow(net.minecraft.world.entity.LivingEntity wearer) {
        return ((net.minecraft.world.item.ItemStack) (Object) this).getItem().canWalkOnPowderedSnow((net.minecraft.world.item.ItemStack) (Object) this, wearer);
    }
}
