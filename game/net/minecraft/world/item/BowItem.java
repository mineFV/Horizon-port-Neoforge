package net.minecraft.world.item;

/**
 * The stand-in for the game's BowItem: made as an item is, from its properties, its constructor adding nothing to them
 * (observed in a server: a bow and a plain item made with the same properties have the same components). Using it
 * (drawing, releasing, shooting arrows) isn't modelled, so not declared.
 */
public class BowItem extends ProjectileWeaponItem {
    public BowItem(Item.Properties properties) {
        super(properties);
    }

    /** The game's own way of using one is Horizon's: it goes on to it (HorizonBridge.usedItem), whatever a mod's own does before. */
    @Override
    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand usedHand) {
        return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(usedHand));
    }
}
