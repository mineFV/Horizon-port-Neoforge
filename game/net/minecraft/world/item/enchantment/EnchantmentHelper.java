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

    // ---- what a stack's enchantments make of a number (HorizonEnchantValues; compared: probe/EnchantProbe)

    private static HorizonEnchantValues.About about(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity entity, net.minecraft.world.damagesource.DamageSource source, ItemStack tool) {
        return new HorizonEnchantValues.About(entity, source, tool, entity == null ? level.getRandom() : entity.getRandom());
    }

    public static boolean hasAnyEnchantments(ItemStack stack) {
        return !stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty() || !stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
    }

    public static int processDurabilityChange(net.minecraft.server.level.ServerLevel level, ItemStack stack, int damage) {
        return (int) HorizonEnchantValues.modify(stack, "minecraft:item_damage", about(level, null, null, stack), damage);
    }

    public static int processAmmoUse(net.minecraft.server.level.ServerLevel level, ItemStack weapon, ItemStack ammo, int count) {
        return (int) HorizonEnchantValues.modify(weapon, "minecraft:ammo_use", about(level, null, null, ammo), count);
    }

    public static int processBlockExperience(net.minecraft.server.level.ServerLevel level, ItemStack stack, int experience) {
        return (int) HorizonEnchantValues.modify(stack, "minecraft:block_experience", about(level, null, null, stack), experience);
    }

    /** As the killer's enchantments have it, those of all it wears and holds. */
    public static int processMobExperience(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity killer, net.minecraft.world.entity.Entity mob, int experience) {
        if (!(killer instanceof net.minecraft.world.entity.LivingEntity living)) return experience;
        float value = experience;
        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            ItemStack worn = living.getItemBySlot(slot);
            if (!worn.isEmpty()) value = HorizonEnchantValues.modify(worn, "minecraft:mob_experience", about(level, mob, null, worn), value);
        }
        return Math.max(0, (int) value);
    }

    public static float modifyDamage(net.minecraft.server.level.ServerLevel level, ItemStack tool, net.minecraft.world.entity.Entity entity, net.minecraft.world.damagesource.DamageSource damageSource, float damage) {
        return HorizonEnchantValues.modify(tool, "minecraft:damage", about(level, entity, damageSource, tool), damage);
    }

    public static float modifyFallBasedDamage(net.minecraft.server.level.ServerLevel level, ItemStack tool, net.minecraft.world.entity.Entity entity, net.minecraft.world.damagesource.DamageSource damageSource, float fallBasedDamage) {
        return HorizonEnchantValues.modify(tool, "minecraft:smash_damage_per_fallen_block", about(level, entity, damageSource, tool), fallBasedDamage);
    }

    public static float modifyArmorEffectiveness(net.minecraft.server.level.ServerLevel level, ItemStack tool, net.minecraft.world.entity.Entity entity, net.minecraft.world.damagesource.DamageSource damageSource, float armorEffectiveness) {
        return HorizonEnchantValues.modify(tool, "minecraft:armor_effectiveness", about(level, entity, damageSource, tool), armorEffectiveness);
    }

    public static float modifyKnockback(net.minecraft.server.level.ServerLevel level, ItemStack tool, net.minecraft.world.entity.Entity entity, net.minecraft.world.damagesource.DamageSource damageSource, float knockback) {
        return HorizonEnchantValues.modify(tool, "minecraft:knockback", about(level, entity, damageSource, tool), knockback);
    }

    public static int processProjectileCount(net.minecraft.server.level.ServerLevel level, ItemStack tool, net.minecraft.world.entity.Entity entity, int projectileCount) {
        return Math.max(0, (int) HorizonEnchantValues.modify(tool, "minecraft:projectile_count", about(level, entity, null, tool), projectileCount));
    }

    public static float processProjectileSpread(net.minecraft.server.level.ServerLevel level, ItemStack tool, net.minecraft.world.entity.Entity entity, float projectileSpread) {
        return Math.max(0.0F, HorizonEnchantValues.modify(tool, "minecraft:projectile_spread", about(level, entity, null, tool), projectileSpread));
    }

    public static int getPiercingCount(net.minecraft.server.level.ServerLevel level, ItemStack firedFromWeapon, ItemStack pickupItemStack) {
        return Math.max(0, (int) HorizonEnchantValues.modify(firedFromWeapon, "minecraft:projectile_piercing", about(level, null, null, pickupItemStack), 0.0F));
    }

    public static int getFishingLuckBonus(net.minecraft.server.level.ServerLevel level, ItemStack stack, net.minecraft.world.entity.Entity entity) {
        return Math.max(0, (int) HorizonEnchantValues.modify(stack, "minecraft:fishing_luck_bonus", about(level, entity, null, stack), 0.0F));
    }

    public static float getFishingTimeReduction(net.minecraft.server.level.ServerLevel level, ItemStack stack, net.minecraft.world.entity.Entity entity) {
        return Math.max(0.0F, HorizonEnchantValues.modify(stack, "minecraft:fishing_time_reduction", about(level, entity, null, stack), 0.0F));
    }

    public static int getTridentReturnToOwnerAcceleration(net.minecraft.server.level.ServerLevel level, ItemStack stack, net.minecraft.world.entity.Entity entity) {
        return Math.max(0, (int) HorizonEnchantValues.modify(stack, "minecraft:trident_return_acceleration", about(level, entity, null, stack), 0.0F));
    }

    public static float modifyCrossbowChargingTime(ItemStack stack, net.minecraft.world.entity.LivingEntity entity, float crossbowChargingTime) {
        return Math.max(0.0F, HorizonEnchantValues.modify(stack, "minecraft:crossbow_charge_time", new HorizonEnchantValues.About(entity, null, stack, entity.getRandom()), crossbowChargingTime));
    }

    public static float getTridentSpinAttackStrength(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return HorizonEnchantValues.modify(stack, "minecraft:trident_spin_attack_strength", new HorizonEnchantValues.About(entity, null, stack, entity.getRandom()), 0.0F);
    }

    /** The highest level of what one has on where it works. */
    public static int getEnchantmentLevel(Holder<Enchantment> enchantment, net.minecraft.world.entity.LivingEntity entity) {
        int most = 0;
        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            if (enchantment.value().definition().slots().stream().anyMatch(group -> group.test(slot))) most = Math.max(most, getItemEnchantmentLevel(enchantment, entity.getItemBySlot(slot)));
        }
        return most;
    }

    /** What its weapon's enchantments do to an arrow as it is made: it burns (Flame). */
    public static void onProjectileSpawned(net.minecraft.server.level.ServerLevel level, ItemStack firedFromWeapon, net.minecraft.world.entity.projectile.AbstractArrow arrow, Consumer<net.minecraft.world.item.Item> onBreak) {
        HorizonEnchantValues.each(firedFromWeapon, "minecraft:projectile_spawned", about(level, arrow, null, firedFromWeapon), (one, at) -> does(level, one.getAsJsonObject("effect"), at, arrow));
    }

    /** What the weapon's enchantments do to one it has just harmed, or to who harmed it; and what those of the one harmed do. */
    public static void doPostAttackEffectsWithItemSource(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity entity, net.minecraft.world.damagesource.DamageSource damageSource, ItemStack itemSource) {
        if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
            for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
                ItemStack worn = living.getItemBySlot(slot);
                if (!worn.isEmpty()) attacked(level, worn, slot, entity, damageSource, "victim");
            }
        }
        if (itemSource != null && !itemSource.isEmpty()) attacked(level, itemSource, null, entity, damageSource, "attacker");
    }

    public static void doPostAttackEffects(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity entity, net.minecraft.world.damagesource.DamageSource damageSource) {
        doPostAttackEffectsWithItemSource(level, entity, damageSource, damageSource.getEntity() instanceof net.minecraft.world.entity.LivingEntity attacker ? attacker.getWeaponItem() : null);
    }

    /** Those of a stack told by whose it is: each names whom it affects. */
    private static void attacked(net.minecraft.server.level.ServerLevel level, ItemStack stack, net.minecraft.world.entity.EquipmentSlot slot, net.minecraft.world.entity.Entity victim,
            net.minecraft.world.damagesource.DamageSource source, String whose) {
        HorizonEnchantValues.each(stack, "minecraft:post_attack", about(level, victim, source, stack), (one, at) -> {
            if (!one.get("enchanted").getAsString().equals(whose)) return;
            net.minecraft.world.entity.Entity struck = switch (one.get("affected").getAsString()) {
                case "attacker" -> source.getEntity();
                case "damaging_entity" -> source.getDirectEntity();
                default -> victim;
            };
            if (struck != null) does(level, one.getAsJsonObject("effect"), at, struck);
        });
    }

    /** What strikes a block does by its enchantments: none of the game's own does anything of an arrow's. */
    public static void onHitBlock(net.minecraft.server.level.ServerLevel level, ItemStack stack, net.minecraft.world.entity.LivingEntity owner, net.minecraft.world.entity.Entity entity, net.minecraft.world.entity.EquipmentSlot slot,
            net.minecraft.world.phys.Vec3 pos, net.minecraft.world.level.block.state.BlockState state, Consumer<net.minecraft.world.item.Item> onBreak) {
        HorizonEnchantValues.each(stack, "minecraft:hit_block", about(level, entity, null, stack), (one, at) -> does(level, one.getAsJsonObject("effect"), at, entity));
    }

    private static final java.util.Set<String> UNDONE = new java.util.HashSet<>();

    /** One effect on one: those of the game's arrows; another is left out, said once. */
    private static void does(net.minecraft.server.level.ServerLevel level, com.google.gson.JsonObject effect, int at, net.minecraft.world.entity.Entity one) {
        String type = effect.get("type").getAsString();
        if (type.equals("minecraft:ignite")) one.igniteForSeconds(HorizonEnchantValues.number(effect.get("duration"), at));
        else if (UNDONE.add(type)) com.mojang.logging.LogUtils.getLogger().warn("what an enchantment does by {} isn't done for what the mod's own code shoots (horizon-port-neoforge)", type);
    }
}
