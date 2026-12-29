package net.neoforged.neoforge.common.extensions;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for NeoForge's IItemExtension: an item's say over its stacks' size and damage, which ItemStack asks it
 * (observed with an item overriding them, `standins --horizon-src`).
 */
public interface IItemExtension {
    boolean isRepairable(ItemStack stack);

    /** Observed (probe/InventoryProbe.java): nothing before the block it is used on. */
    default net.minecraft.world.InteractionResult onItemUseFirst(ItemStack stack, net.minecraft.world.item.context.UseOnContext context) {
        return net.minecraft.world.InteractionResult.PASS;
    }

    /** Observed: what an item of the game's can do (HorizonAbilities); nothing, for one that says nothing of its own. */
    default boolean canPerformAction(ItemStack stack, net.neoforged.neoforge.common.ItemAbility itemAbility) {
        return net.neoforged.neoforge.common.HorizonAbilities.can(stack.getItem(), itemAbility);
    }

    default net.minecraft.world.item.component.ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return ((net.minecraft.world.item.Item) this).getDefaultAttributeModifiers();
    }

    /** Whether piglins barter for it: gold ingots alone of the game's items (observed on each: essais' explore Says). */
    default boolean isPiglinCurrency(ItemStack stack) {
        return HorizonItemSays.is(stack, "minecraft:gold_ingot");
    }

    /** Whether they leave alone one who wears it: the game's gold armour alone, a horse's too (observed on each item: essais' explore Says). */
    default boolean makesPiglinsNeutral(ItemStack stack, net.minecraft.world.entity.LivingEntity wearer) {
        return HorizonItemSays.is(stack, "minecraft:golden_helmet", "minecraft:golden_chestplate", "minecraft:golden_leggings", "minecraft:golden_boots", "minecraft:golden_horse_armor");
    }

    /** Whether endermen don't mind the look of one who wears it: a carved pumpkin alone (observed on each item: essais' explore Says). */
    default boolean isEnderMask(ItemStack stack, net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.monster.EnderMan endermanEntity) {
        return HorizonItemSays.is(stack, "minecraft:carved_pumpkin");
    }

    /** Whether one walks on powder snow with it: leather boots alone (observed on each item: essais' explore Says). */
    default boolean canWalkOnPowderedSnow(ItemStack stack, net.minecraft.world.entity.LivingEntity wearer) {
        return HorizonItemSays.is(stack, "minecraft:leather_boots");
    }

    /** The wear it takes: as much as it is given (observed: SaysProbe). */
    default <T extends net.minecraft.world.entity.LivingEntity> int damageItem(ItemStack stack, int amount, T entity, java.util.function.Consumer<net.minecraft.world.item.Item> onBroken) {
        return amount;
    }

    /** A tick of one who flies with it: whether they go on (observed: SaysProbe: no, for an item that says nothing). */
    default boolean elytraFlightTick(ItemStack stack, net.minecraft.world.entity.LivingEntity entity, int flightTicks) {
        return false;
    }

    /** Whether one flies with it. */
    default boolean canElytraFly(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return false;
    }

    /** Observed: a block isn't used by one who crouches with it in hand. */
    default boolean doesSneakBypassUse(ItemStack stack, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player) {
        return false;
    }

    default int getMaxStackSize(ItemStack stack) {
        return stack.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
    }

    default int getMaxDamage(ItemStack stack) {
        return stack.getOrDefault(DataComponents.MAX_DAMAGE, 0);
    }

    default int getDamage(ItemStack stack) {
        return net.minecraft.util.Mth.clamp(stack.getOrDefault(DataComponents.DAMAGE, 0), 0, stack.getMaxDamage());
    }

    default boolean isDamaged(ItemStack stack) {
        return stack.getDamageValue() > 0;
    }

    default void setDamage(ItemStack stack, int damage) {
        stack.set(DataComponents.DAMAGE, net.minecraft.util.Mth.clamp(damage, 0, stack.getMaxDamage()));
    }

    /** Observed (`standins --horizon-src`): the item's own (Item.hasCraftingRemainingItem). */
    default boolean hasCraftingRemainingItem(ItemStack stack) {
        return ((net.minecraft.world.item.Item) this).hasCraftingRemainingItem();
    }

    /** Observed: a stack of one of the item's remainder, else the empty stack. */
    default ItemStack getCraftingRemainingItem(ItemStack stack) {
        if (!hasCraftingRemainingItem(stack)) return ItemStack.EMPTY;
        return new ItemStack(((net.minecraft.world.item.Item) this).getCraftingRemainingItem());
    }

    /** Its furnace fuels data map's value for the stack's item, else 0 (observed, `standins --horizon-src`). */
    default int getBurnTime(ItemStack stack, net.minecraft.world.item.crafting.RecipeType<?> recipeType) {
        net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel fuel =
                stack.getItemHolder().getData(net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps.FURNACE_FUELS);
        return fuel == null ? 0 : fuel.burnTime();
    }

    /**
     * Observed: its id's namespace. A stack of one of the game's items whose components were changed isn't modelled
     * (what it holds, an enchantment or a potion, may be another mod's): refused.
     */
    default String getCreatorModId(ItemStack stack) {
        String namespace = stack.getItem().horizonId().getNamespace();
        if (namespace.equals("minecraft") && !stack.isComponentsPatchEmpty())
            throw new UnsupportedOperationException("the mod that made a changed stack of " + stack.getItem() + " isn't modelled (horizon-port-neoforge)");
        return namespace;
    }

    /** Observed: whether the entity puts the stack in that slot (which entities decide, refusing here). */
    /** Where a stack of it is worn, when that isn't what its class or its armour says; null: they do. */
    default net.minecraft.world.entity.EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return null;
    }

    default boolean canEquip(ItemStack stack, net.minecraft.world.entity.EquipmentSlot armorType, net.minecraft.world.entity.LivingEntity entity) {
        return entity.getEquipmentSlotForItem(stack) == armorType;
    }

    /** Observed (FoodProbe): what the stack is as food, null when it is none; the game's items', Horizon's say (HorizonFoods). */
    default net.minecraft.world.food.FoodProperties getFoodProperties(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return net.minecraft.world.food.HorizonFoods.of(stack);
    }

    // ---- what enchants it (observed: probe/EnchantProbe) ----

    /** Whether a book of that enchants it: yes. */
    default boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return true;
    }

    /** Whether an enchantment is one an enchanting table gives it: any for a book; else one it takes, of its first ones where it has some. */
    default boolean isPrimaryItemFor(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
        if (String.valueOf(stack.getItem().horizonId()).equals("minecraft:book")) return true;
        java.util.Optional<net.minecraft.core.HolderSet<net.minecraft.world.item.Item>> first = enchantment.value().definition().primaryItems();
        return supportsEnchantment(stack, enchantment) && (first.isEmpty() || first.get().contains(stack.getItemHolder()));
    }

    /** Any for an enchanted book. */
    default boolean supportsEnchantment(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
        return String.valueOf(stack.getItem().horizonId()).equals("minecraft:enchanted_book") || enchantment.value().isSupportedItem(stack);
    }

    /** The stack's own. */
    default int getEnchantmentLevel(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
        return stack.getTagEnchantments().getLevel(enchantment);
    }

    default net.minecraft.world.item.enchantment.ItemEnchantments getAllEnchantments(ItemStack stack, net.minecraft.core.HolderLookup.RegistryLookup<net.minecraft.world.item.enchantment.Enchantment> lookup) {
        return stack.getTagEnchantments();
    }

    /** Whether the hand moves as the stack in it changes: when it is another. */
    default boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !oldStack.equals(newStack);
    }

    /** Whether digging begins again as the stack changes: when it is another item, or one that doesn't wear with other data (observed). */
    default boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        if (!newStack.is(oldStack.getItem())) return true;
        if (!newStack.isDamageableItem() || !oldStack.isDamageableItem()) return !ItemStack.isSameItemSameComponents(newStack, oldStack);
        net.minecraft.core.component.DataComponentMap now = newStack.getComponents(), then = oldStack.getComponents();
        if (now.isEmpty() || then.isEmpty()) return !(now.isEmpty() && then.isEmpty());
        java.util.Set<net.minecraft.core.component.DataComponentType<?>> keys = new java.util.HashSet<>(now.keySet()), before = new java.util.HashSet<>(then.keySet());
        keys.remove(net.minecraft.core.component.DataComponents.DAMAGE);
        before.remove(net.minecraft.core.component.DataComponents.DAMAGE);
        if (!keys.equals(before)) return true;
        for (net.minecraft.core.component.DataComponentType<?> key : keys) if (!java.util.Objects.equals(now.get(key), then.get(key))) return true;
        return false;
    }

    /** Whether picking a block leaves it in its slot: an enchanted one. */
    default boolean isNotReplaceableByPickAction(ItemStack stack, net.minecraft.world.entity.player.Player player, int inventorySlot) {
        return stack.isEnchanted();
    }

    default int getEnchantmentValue(ItemStack stack) {
        return ((net.minecraft.world.item.Item) this).getEnchantmentValue();
    }

    /** One drops it by hand: whether it falls. */
    default boolean onDroppedByPlayer(ItemStack item, net.minecraft.world.entity.player.Player player) {
        return true;
    }

    default net.minecraft.network.chat.Component getHighlightTip(ItemStack item, net.minecraft.network.chat.Component displayName) {
        return displayName;
    }

    /** What an experience orb mends of it: twice what it is worth. */
    default float getXpRepairRatio(ItemStack stack) {
        return 1.0F;
    }

    /** Its use is over, however it ends. */
    default void onStopUsing(ItemStack stack, net.minecraft.world.entity.LivingEntity entity, int count) {}

    /** One strikes an entity with it: whether that is all that happens. */
    default boolean onLeftClickEntity(ItemStack stack, net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.Entity entity) {
        return false;
    }

    /** How many ticks one on the ground stays: five minutes. */
    default int getEntityLifespan(ItemStack itemStack, net.minecraft.world.level.Level level) {
        return 6000;
    }

    default boolean hasCustomEntity(ItemStack stack) {
        return false;
    }

    default net.minecraft.world.entity.Entity createEntity(net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity location, ItemStack stack) {
        return null;
    }

    default boolean onEntityItemUpdate(ItemStack stack, net.minecraft.world.entity.item.ItemEntity entity) {
        return false;
    }

    /** One swings it: whether that is all that happens. */
    default boolean onEntitySwing(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return false;
    }

    default boolean onEntitySwing(ItemStack stack, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.InteractionHand hand) {
        return onEntitySwing(stack, entity);
    }

    /** Whether its use goes on once the stack held is another. */
    default boolean canContinueUsing(ItemStack oldStack, ItemStack newStack) {
        return oldStack == newStack ? true : !oldStack.isEmpty() && !newStack.isEmpty() && ItemStack.isSameItem(newStack, oldStack);
    }

    default boolean canDisableShield(ItemStack stack, ItemStack shield, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.LivingEntity attacker) {
        return this instanceof net.minecraft.world.item.AxeItem;
    }

    default void onDestroyed(net.minecraft.world.entity.item.ItemEntity itemEntity, net.minecraft.world.damagesource.DamageSource damageSource) {
        ((net.minecraft.world.item.Item) this).onDestroyed(itemEntity);
    }

    default boolean isDamageable(ItemStack stack) {
        return stack.has(net.minecraft.core.component.DataComponents.MAX_DAMAGE);
    }

    /** What a sword's sweep reaches: a block around the one struck, a quarter up and down. */
    default net.minecraft.world.phys.AABB getSweepHitBox(ItemStack stack, net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.Entity target) {
        return target.getBoundingBox().inflate(1.0, 0.25, 1.0);
    }

    default boolean canGrindstoneRepair(ItemStack stack) {
        return false;
    }

    /** Whether that harms one on the ground: not fire, what doesn't burn. */
    default boolean canBeHurtBy(ItemStack stack, net.minecraft.world.damagesource.DamageSource source) {
        return !stack.has(net.minecraft.core.component.DataComponents.FIRE_RESISTANT) || !source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE);
    }

    default boolean canFitInsideContainerItems(ItemStack stack) {
        return ((net.minecraft.world.item.Item) this).canFitInsideContainerItems();
    }
}
