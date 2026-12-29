package net.minecraft.world.item;

/** The stand-in for the game's WindChargeItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WindChargeItem extends net.minecraft.world.item.Item implements net.minecraft.world.item.ProjectileItem {

    public WindChargeItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.WindChargeItem.use");
    }

    public net.minecraft.world.entity.projectile.Projectile asProjectile(net.minecraft.world.level.Level p0, net.minecraft.core.Position p1, net.minecraft.world.item.ItemStack p2, net.minecraft.core.Direction p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.WindChargeItem.asProjectile");
    }

    public net.minecraft.world.item.ProjectileItem.DispenseConfig createDispenseConfig() {
        return net.minecraft.world.item.ProjectileItem.DispenseConfig.builder().positionFunction((source, direction) -> net.minecraft.world.level.block.DispenserBlock.getDispensePosition(source, 1.0, net.minecraft.world.phys.Vec3.ZERO)).uncertainty(6.6666665F).power(1.0F).overrideDispenseEvent(1051).build();
    }

    public void shoot(net.minecraft.world.entity.projectile.Projectile p0, double p1, double p2, double p3, float p4, float p5) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.WindChargeItem.shoot");
    }
}
