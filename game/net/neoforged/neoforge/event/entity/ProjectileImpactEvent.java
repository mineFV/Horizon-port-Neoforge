package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;

/** The stand-in for NeoForge's ProjectileImpactEvent: a projectile is about to hit something; cancelled, it doesn't. */
public class ProjectileImpactEvent extends EntityEvent implements net.neoforged.bus.api.ICancellableEvent {
    private final HitResult ray;
    private final Projectile projectile;

    public ProjectileImpactEvent(Projectile projectile, HitResult ray) {
        super(projectile);
        this.ray = ray;
        this.projectile = projectile;
    }

    public HitResult getRayTraceResult() {
        return ray;
    }

    public Projectile getProjectile() {
        return projectile;
    }
}
