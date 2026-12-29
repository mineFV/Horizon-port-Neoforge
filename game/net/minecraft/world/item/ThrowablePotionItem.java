package net.minecraft.world.item;

/** The stand-in for the game's ThrowablePotionItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ThrowablePotionItem extends net.minecraft.world.item.PotionItem implements net.minecraft.world.item.ProjectileItem {

    public ThrowablePotionItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ThrowablePotionItem.use");
    }

    public net.minecraft.world.entity.projectile.Projectile asProjectile(net.minecraft.world.level.Level p0, net.minecraft.core.Position p1, net.minecraft.world.item.ItemStack p2, net.minecraft.core.Direction p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ThrowablePotionItem.asProjectile");
    }

    public net.minecraft.world.item.ProjectileItem.DispenseConfig createDispenseConfig() {
        return net.minecraft.world.item.ProjectileItem.DispenseConfig.builder().uncertainty(DispenseConfig.DEFAULT.uncertainty() * 0.5F).power(DispenseConfig.DEFAULT.power() * 1.25F).build();
    }
}
