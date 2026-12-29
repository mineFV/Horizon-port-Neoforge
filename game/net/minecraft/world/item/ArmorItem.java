package net.minecraft.world.item;

/**
 * The stand-in for the game's ArmorItem: its Type, and an armour item made with its material and piece, their slot,
 * registered to be dispensed (observed in a server: GearProbe). What wearing it does isn't modelled.
 */
public class ArmorItem extends Item implements Equipable {
    /** Observed: what an armour piece and an elytra register to be dispensed (equipping isn't modelled: dispensing refuses). */
    public static final net.minecraft.core.dispenser.DispenseItemBehavior DISPENSE_ITEM_BEHAVIOR = new net.minecraft.core.dispenser.DefaultDispenseItemBehavior();
    private final net.minecraft.core.Holder<ArmorMaterial> material;
    private final Type type;

    public ArmorItem(net.minecraft.core.Holder<ArmorMaterial> material, Type type, Item.Properties properties) {
        super(properties);
        this.material = material;
        this.type = type;
        // How a dispenser deals with the game's own is Horizon's.
        if (!horizonGames()) net.minecraft.world.level.block.DispenserBlock.registerBehavior(this, DISPENSE_ITEM_BEHAVIOR);
    }

    /**
     * Observed (essais' explore Dispense): the first who stands before the dispenser and takes that piece wears one of the stack: anyone but a
     * spectator whose place for it is empty; a mob only when it picks things up, and it stays in the world then. Not here: that the mob drops it for
     * certain when it dies.
     */
    public static boolean dispenseArmor(net.minecraft.core.dispenser.BlockSource blockSource, ItemStack armorItem) {
        net.minecraft.core.BlockPos before = blockSource.pos().relative(blockSource.state().getValue(net.minecraft.world.level.block.DispenserBlock.FACING));
        for (net.minecraft.world.entity.LivingEntity living : blockSource.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(before))) {
            if (living.isSpectator() || !living.canTakeItem(armorItem)) continue;
            living.setItemSlot(living.getEquipmentSlotForItem(armorItem), armorItem.split(1));
            if (living instanceof net.minecraft.world.entity.Mob mob) mob.setPersistenceRequired();
            return true;
        }
        return false;
    }

    public Type getType() {
        return type;
    }

    /** What its material is mended with. */
    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return material.value().repairIngredient().get().test(repair) || super.isValidRepairItem(toRepair, repair);
    }

    public net.minecraft.core.Holder<ArmorMaterial> getMaterial() {
        return material;
    }

    public net.minecraft.world.entity.EquipmentSlot getEquipmentSlot() {
        return type.getSlot();
    }

    /** The stand-in for ArmorItem.Type: the pieces of armour, their names, slots and durability (observed). */
    public enum Type implements net.minecraft.util.StringRepresentable {
        HELMET(net.minecraft.world.entity.EquipmentSlot.HEAD, 11, "helmet"),
        CHESTPLATE(net.minecraft.world.entity.EquipmentSlot.CHEST, 16, "chestplate"),
        LEGGINGS(net.minecraft.world.entity.EquipmentSlot.LEGS, 15, "leggings"),
        BOOTS(net.minecraft.world.entity.EquipmentSlot.FEET, 13, "boots"),
        BODY(net.minecraft.world.entity.EquipmentSlot.BODY, 16, "body");

        private final net.minecraft.world.entity.EquipmentSlot slot;
        private final int unitDurability;
        private final String name;

        Type(net.minecraft.world.entity.EquipmentSlot slot, int unitDurability, String name) {
            this.slot = slot;
            this.unitDurability = unitDurability;
            this.name = name;
        }

        public int getDurability(int multiplier) {
            return unitDurability * multiplier;
        }

        public net.minecraft.world.entity.EquipmentSlot getSlot() {
            return slot;
        }

        public String getName() {
            return name;
        }

        /** Observed: every piece but an animal's body armour. */
        public boolean hasTrims() {
            return this != BODY;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    /** The game's own way of using one is Horizon's: it goes on to it (HorizonBridge.usedItem), whatever a mod's own does before. */
    @Override
    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand usedHand) {
        return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(usedHand));
    }

    private net.minecraft.world.item.component.ItemAttributeModifiers horizonModifiers;

    /** What a piece of its material gives where it is worn: its defence, its toughness, how it holds against being knocked back when it does (observed: GearProbe). */
    @Override
    public synchronized net.minecraft.world.item.component.ItemAttributeModifiers getDefaultAttributeModifiers() {
        if (horizonModifiers == null) {
            net.minecraft.world.entity.EquipmentSlotGroup slot = net.minecraft.world.entity.EquipmentSlotGroup.bySlot(type.getSlot());
            net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.withDefaultNamespace("armor." + type.getName());
            net.minecraft.world.item.component.ItemAttributeModifiers.Builder made = net.minecraft.world.item.component.ItemAttributeModifiers.builder();
            made.add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, adds(id, material.value().getDefense(type)), slot);
            made.add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, adds(id, material.value().toughness()), slot);
            float holds = material.value().knockbackResistance();
            if (holds > 0.0F) made.add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, adds(id, holds), slot);
            horizonModifiers = made.build();
        }
        return horizonModifiers;
    }

    private static net.minecraft.world.entity.ai.attributes.AttributeModifier adds(net.minecraft.resources.ResourceLocation id, double amount) {
        return new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, amount, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE);
    }

    /** How well it takes enchantments (observed: probe/EnchantProbe). */
    @Override
    public int getEnchantmentValue() {
        return material.value().enchantmentValue();
    }
}
