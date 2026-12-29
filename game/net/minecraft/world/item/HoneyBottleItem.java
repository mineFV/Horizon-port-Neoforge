package net.minecraft.world.item;

/** The stand-in for the game's HoneyBottleItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class HoneyBottleItem extends net.minecraft.world.item.Item {

    public HoneyBottleItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HoneyBottleItem.use");
    }

    public int getUseDuration(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1) {
        if (horizonGames()) return super.getUseDuration(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HoneyBottleItem.getUseDuration");
    }

    public net.minecraft.world.item.UseAnim getUseAnimation(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getUseAnimation(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HoneyBottleItem.getUseAnimation");
    }

    public net.minecraft.world.item.ItemStack finishUsingItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) return super.finishUsingItem(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HoneyBottleItem.finishUsingItem");
    }

    public net.minecraft.sounds.SoundEvent getDrinkingSound() {
        return net.minecraft.sounds.SoundEvents.horizonOf("item.honey_bottle.drink");
    }

    public net.minecraft.sounds.SoundEvent getEatingSound() {
        return net.minecraft.sounds.SoundEvents.horizonOf("item.honey_bottle.drink");
    }
}
