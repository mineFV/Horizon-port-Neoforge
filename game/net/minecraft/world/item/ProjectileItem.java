package net.minecraft.world.item;

/** The stand-in for the game's ProjectileItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface ProjectileItem {
    net.minecraft.world.entity.projectile.Projectile asProjectile(net.minecraft.world.level.Level p0, net.minecraft.core.Position p1, net.minecraft.world.item.ItemStack p2, net.minecraft.core.Direction p3);

    default void shoot(net.minecraft.world.entity.projectile.Projectile p0, double p1, double p2, double p3, float p4, float p5) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ProjectileItem.shoot");
    }
}
