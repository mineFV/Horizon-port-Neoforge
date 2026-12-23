package net.neoforged.neoforge.event;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.util.BlockSnapshot;

/**
 * The stand-in for NeoForge's EventHooks: whether a listener refuses what the mod is about to do. The mod's own are the only ones here,
 * and none that a mod tried so far has listens to these: none refuses (observed in a server without another mod: probe/PlacingProbe).
 */
public class EventHooks {
    public static boolean onBlockPlace(Entity entity, BlockSnapshot blockSnapshot, Direction direction) {
        return false;
    }

    public static boolean onEntityStruckByLightning(Entity entity, LightningBolt bolt) {
        return false;
    }

    /** Horizon asks its mods as it sets it off. */
    public static boolean onExplosionStart(Level level, Explosion explosion) {
        return false;
    }

    public static boolean onProjectileImpact(Projectile projectile, HitResult ray) {
        return false;
    }
}
