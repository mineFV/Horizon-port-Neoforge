package net.minecraft.world.item;

/**
 * The stand-in for the game's ElytraItem: made, registered to be dispensed as an armour piece is, its slot the
 * chest's (observed in a server: GearProbe). Flying with it isn't modelled.
 */
public class ElytraItem extends Item implements Equipable {
    public ElytraItem(Item.Properties properties) {
        super(properties);
        // How a dispenser deals with the game's own is Horizon's.
        if (!horizonGames()) net.minecraft.world.level.block.DispenserBlock.registerBehavior(this, ArmorItem.DISPENSE_ITEM_BEHAVIOR);
    }

    public net.minecraft.world.entity.EquipmentSlot getEquipmentSlot() {
        return net.minecraft.world.entity.EquipmentSlot.CHEST;
    }

    /** Observed: a phantom's membrane. */
    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(net.neoforged.neoforge.registries.HorizonRegistries.item("minecraft:phantom_membrane"));
    }

    /** The game's own way of using one is Horizon's: it goes on to it (HorizonBridge.usedItem), whatever a mod's own does before. */
    @Override
    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand usedHand) {
        return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(usedHand));
    }

    /** Until it is about to break (observed: GearProbe). */
    public static boolean isFlyEnabled(ItemStack stack) {
        return stack.getDamageValue() < stack.getMaxDamage() - 1;
    }

    @Override
    public boolean canElytraFly(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return isFlyEnabled(stack);
    }
}
