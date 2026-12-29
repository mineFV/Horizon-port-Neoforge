package net.minecraft.world.item;

/** The stand-in for the game's FireworkRocketItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class FireworkRocketItem extends net.minecraft.world.item.Item implements net.minecraft.world.item.ProjectileItem {
    public static final double ROCKET_PLACEMENT_OFFSET = 0.15;

    public FireworkRocketItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.FireworkRocketItem.use");
    }

    public net.minecraft.world.entity.projectile.Projectile asProjectile(net.minecraft.world.level.Level p0, net.minecraft.core.Position p1, net.minecraft.world.item.ItemStack p2, net.minecraft.core.Direction p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.FireworkRocketItem.asProjectile");
    }

    public net.minecraft.world.item.ProjectileItem.DispenseConfig createDispenseConfig() {
        return net.minecraft.world.item.ProjectileItem.DispenseConfig.builder().positionFunction((source, direction) -> source.center().add(direction.getStepX() * (0.5000099999997474 - 0.125),
                direction.getStepY() * (0.5000099999997474 - 0.125) - 0.125, direction.getStepZ() * (0.5000099999997474 - 0.125))).uncertainty(1.0F).power(0.5F).overrideDispenseEvent(1004).build();
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.FireworkRocketItem.appendHoverText");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.FireworkRocketItem.useOn");
    }
}
