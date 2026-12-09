package net.minecraft.world.item;

/**
 * The stand-in for the game's ElytraItem: made, registered to be dispensed as an armour piece is, its slot the
 * chest's (observed in a server: GearProbe). Flying with it isn't modelled.
 */
public class ElytraItem extends Item implements Equipable {
    public ElytraItem(Item.Properties properties) {
        super(properties);
        net.minecraft.world.level.block.DispenserBlock.registerBehavior(this, ArmorItem.DISPENSE_ITEM_BEHAVIOR);
    }

    public net.minecraft.world.entity.EquipmentSlot getEquipmentSlot() {
        return net.minecraft.world.entity.EquipmentSlot.CHEST;
    }
}
