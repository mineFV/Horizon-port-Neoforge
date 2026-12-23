package net.minecraft.world.item;

/** The stand-in for the game's ItemUtils (observed: probe/PlacingProbe). */
public class ItemUtils {
    /** They begin to use what that hand holds. */
    public static net.minecraft.world.InteractionResultHolder<ItemStack> startUsingInstantly(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) {
        player.startUsingItem(hand);
        return net.minecraft.world.InteractionResultHolder.consume(player.getItemInHand(hand));
    }
}
