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

    /** The game's own way of using one is Horizon's: it goes on to it (HorizonBridge.usedItem), whatever a mod's own does before. */
    @Override
    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand usedHand) {
        return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(usedHand));
    }
}
