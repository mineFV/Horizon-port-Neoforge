package net.minecraft.world.level;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * The stand-in for the game's Explosion: one the mod's Java makes, which Horizon's world sets off whole (LevelRef::explode: what it
 * breaks, whom it harms, what is seen and heard of it), where the game has explode find what it breaks and harm, then finalizeExplosion break it.
 */
public class Explosion {
    /** What becomes of the blocks (observed: the game's own names, in its order). */
    public enum BlockInteraction {
        KEEP, DESTROY, DESTROY_WITH_DECAY, TRIGGER_BLOCK
    }

    private final boolean fire;
    private final BlockInteraction blockInteraction;
    private final Entity source;
    private final Vec3 center;
    private final float radius;
    private final Level level;
    private boolean found;

    public Explosion(Level level, Entity source, double x, double y, double z, float radius, boolean fire, BlockInteraction blockInteraction) {
        this.level = level;
        this.source = source;
        this.radius = radius;
        this.center = new Vec3(x, y, z);
        this.fire = fire;
        this.blockInteraction = blockInteraction;
    }

    public float radius() {
        return radius;
    }

    public Vec3 center() {
        return center;
    }

    public Entity getDirectSourceEntity() {
        return source;
    }

    /** Who is behind it: itself where it lives, else whose it is. */
    public net.minecraft.world.entity.LivingEntity getIndirectSourceEntity() {
        if (source instanceof net.minecraft.world.entity.LivingEntity living) return living;
        return source instanceof net.minecraft.world.entity.TraceableEntity its && its.getOwner() instanceof net.minecraft.world.entity.LivingEntity living ? living : null;
    }

    public BlockInteraction getBlockInteraction() {
        return blockInteraction;
    }

    public boolean interactsWithBlocks() {
        return blockInteraction != BlockInteraction.KEEP;
    }

    /** Not the game's: as Horizon's questions have it: where, how far, whether it lights fires, what of the blocks, whose. */
    public String horizonSaid() {
        String blocks = switch (blockInteraction) {
            case KEEP -> "none";
            case TRIGGER_BLOCK -> "trigger";
            // Whether what they drop thins out is the game rule's to say, there.
            default -> "block";
        };
        return center.x() + " " + center.y() + " " + center.z() + " " + Float.floatToRawIntBits(radius) + " " + fire + " " + blocks + " " + (source != null && source.horizonThere() ? source.horizonKey() : "-");
    }

    /** What it breaks and harms is found and done as it ends. */
    public void explode() {
        found = true;
    }

    public void finalizeExplosion(boolean spawnParticles) {
        if (found) HorizonWorld.explode(level, this);
    }

    /** Whom it pushed: Horizon tells their clients. */
    public Map<Player, Vec3> getHitPlayers() {
        return Map.of();
    }

    /** What it broke: Horizon tells the clients. */
    public List<BlockPos> getToBlow() {
        return new ArrayList<>();
    }

    public void clearToBlow() {}

    /** What is seen of it is Horizon's own, as what is heard. */
    public net.minecraft.core.particles.ParticleOptions getSmallExplosionParticles() {
        return null;
    }

    public net.minecraft.core.particles.ParticleOptions getLargeExplosionParticles() {
        return null;
    }

    public net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> getExplosionSound() {
        return null;
    }

    /** One stack more where a block fell: on those of its kind while they hold it (observed: probe/PlacingProbe). */
    public static void addOrAppendStack(List<com.mojang.datafixers.util.Pair<ItemStack, BlockPos>> drops, ItemStack stack, BlockPos pos) {
        for (int i = 0; i < drops.size(); i++) {
            com.mojang.datafixers.util.Pair<ItemStack, BlockPos> there = drops.get(i);
            if (net.minecraft.world.entity.item.ItemEntity.areMergable(there.getFirst(), stack)) {
                drops.set(i, com.mojang.datafixers.util.Pair.of(net.minecraft.world.entity.item.ItemEntity.merge(there.getFirst(), stack, 16), there.getSecond()));
                if (stack.isEmpty()) return;
            }
        }
        drops.add(com.mojang.datafixers.util.Pair.of(stack, pos));
    }
}
