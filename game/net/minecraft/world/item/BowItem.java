package net.minecraft.world.item;

/**
 * The stand-in for the game's BowItem: made as an item is, from its properties, its constructor adding nothing to them
 * (observed in a server: a bow and a plain item made with the same properties have the same components). One of a mod's
 * is drawn and shoots as Horizon's own does (HorizonBow).
 */
public class BowItem extends ProjectileWeaponItem {
    public BowItem(Item.Properties properties) {
        super(properties);
    }

    /** It is drawn, by one who has an arrow or needs none (Horizon's use_hand.rs). */
    @Override
    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (HorizonBow.slot(player) < 0 && !player.hasInfiniteMaterials()) return net.minecraft.world.InteractionResultHolder.fail(stack);
        player.startUsingItem(usedHand);
        return net.minecraft.world.InteractionResultHolder.consume(stack);
    }

    /** Let go: its arrow flies off (HorizonBow). */
    @Override
    public void releaseUsing(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity entityLiving, int timeLeft) {
        if (entityLiving instanceof net.minecraft.world.entity.player.Player player) HorizonBow.release(this, stack, level, player, getUseDuration(stack, entityLiving) - timeLeft);
    }

    /** As long as it is held (observed: VirtualsProbe). */
    @Override
    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    /** How far it is drawn after that many ticks, up to 1 (observed for each: AttributeProbe). */
    public static float getPowerForTime(int charge) {
        float drawn = charge / 20.0F;
        drawn = (drawn * drawn + drawn * 2.0F) / 3.0F;
        return Math.min(drawn, 1.0F);
    }
}
