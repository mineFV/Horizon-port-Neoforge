package net.minecraft.world.item;

/** The stand-in for the game's ArrowItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ArrowItem extends net.minecraft.world.item.Item implements net.minecraft.world.item.ProjectileItem {

    public ArrowItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public boolean isInfinite(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1, net.minecraft.world.entity.LivingEntity p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ArrowItem.isInfinite");
    }

    public net.minecraft.world.entity.projectile.Projectile asProjectile(net.minecraft.world.level.Level p0, net.minecraft.core.Position p1, net.minecraft.world.item.ItemStack p2, net.minecraft.core.Direction p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ArrowItem.asProjectile");
    }
}
