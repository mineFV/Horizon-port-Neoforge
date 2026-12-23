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
        net.minecraft.world.level.block.DispenserBlock.registerBehavior(this, DISPENSE_ITEM_BEHAVIOR);
    }

    public Type getType() {
        return type;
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

    /** How well it takes enchantments (observed: probe/EnchantProbe). */
    @Override
    public int getEnchantmentValue() {
        return material.value().enchantmentValue();
    }
}
