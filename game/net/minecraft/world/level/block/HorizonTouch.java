package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Not the game's: what its blocks do to what is in them, steps on them or falls on them, after Horizon's mobs/ai.rs (`effects_from_blocks`, `honey_slide`), motion/fluids.rs and block_landing.rs (MIT; compared:
 * probe/BeingMoreProbe). It is run for one the mod's Java moves, and for anyone in a mod's own block of the same class; what Horizon's blocks do to its own beings, and the harm they do to the body of one of the
 * mod's (a cactus, a campfire, magma, fire put out by snow, trodden eggs), is Horizon's.
 */
final class HorizonTouch {
    private HorizonTouch() {}

    /** Whether nothing of it is the Java's to do: Horizon's own block, and one that Horizon moves. */
    static boolean theirs(Block block, Entity entity) {
        return block.horizonOther() && !entity.horizonMoved();
    }

    // ---- in it

    static void web(BlockState state, Entity entity) {
        entity.makeStuckInBlock(state, entity instanceof LivingEntity living && living.hasEffect(MobEffects.WEAVING) ? new Vec3(0.5, 0.25, 0.5) : new Vec3(0.25, 0.05F, 0.25));
    }

    /** It pricks who moves in it, once it has grown. */
    static void berries(BlockState state, Level level, Entity entity) {
        if (!(entity instanceof LivingEntity) || entity.getType() == EntityType.FOX || entity.getType() == EntityType.BEE) return;
        entity.makeStuckInBlock(state, new Vec3(0.8F, 0.75, 0.8F));
        if (level.isClientSide || state.getValue(SweetBerryBushBlock.AGE) <= 0) return;
        if (Math.abs(entity.getX() - entity.xOld) >= 0.003F || Math.abs(entity.getZ() - entity.zOld) >= 0.003F) entity.hurt(level.damageSources().sweetBerryBush(), 1.0F);
    }

    static void snow(Block block, BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof LivingEntity) || entity.getInBlockState().is(block)) entity.makeStuckInBlock(state, new Vec3(0.9F, 1.5, 0.9F));
        entity.setIsInPowderSnow(true);
        if (level.isClientSide || block.horizonOther() || !entity.isOnFire()) return;
        if ((entity instanceof Player || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) && entity.mayInteract(level, pos)) level.destroyBlock(pos, false);
        entity.clearFire();
    }

    /** Along its side one slides down slowly. */
    static void honey(Level level, BlockPos pos, Entity entity) {
        Vec3 goes = entity.getDeltaMovement();
        if (entity.onGround() || entity.getY() > pos.getY() + 0.9375 - 1.0E-7 || goes.y >= -0.08) return;
        double reach = 0.4375 + entity.getBbWidth() / 2.0F;
        if (Math.abs(pos.getX() + 0.5 - entity.getX()) + 1.0E-7 <= reach && Math.abs(pos.getZ() + 0.5 - entity.getZ()) + 1.0E-7 <= reach) return;
        double slows = goes.y < -0.13 ? -0.05 / goes.y : 1.0;
        entity.setDeltaMovement(goes.x * slows, -0.05, goes.z * slows);
        entity.resetFallDistance();
        if (!(entity instanceof LivingEntity)) return;
        if (level.random.nextInt(5) == 0) entity.playSound(SoundEvents.HONEY_BLOCK_SLIDE, 1.0F, 1.0F);
        if (!level.isClientSide && level.random.nextInt(5) == 0) level.broadcastEntityEvent(entity, (byte) 53);
    }

    static void bubbles(BlockState state, Level level, BlockPos pos, Entity entity) {
        boolean down = state.getValue(BubbleColumnBlock.DRAG_DOWN);
        if (level.getBlockState(pos.above()).isAir()) entity.onAboveBubbleCol(down);
        else entity.onInsideBubbleColumn(down);
    }

    // ---- under it

    /** One that comes to a stop slides on slime. */
    static void slimed(Entity entity) {
        double high = Math.abs(entity.getDeltaMovement().y);
        if (high >= 0.1 || entity.isSteppingCarefully()) return;
        double slows = 0.4 + high * 0.2;
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(slows, 1.0, slows));
    }

    /** What falls on it goes up again. */
    static void bounces(Entity entity, double much) {
        Vec3 goes = entity.getDeltaMovement();
        if (goes.y < 0.0) entity.setDeltaMovement(goes.x, -goes.y * much * (entity instanceof LivingEntity ? 1.0 : 0.8), goes.z);
    }

    static void softens(Level level, Entity entity, float fell, float much) {
        entity.causeFallDamage(fell, much, level.damageSources().fall());
    }

    static void onHoney(Level level, BlockState state, BlockPos pos, Entity entity, float fell) {
        entity.playSound(SoundEvents.HONEY_BLOCK_SLIDE, 1.0F, 1.0F);
        if (!level.isClientSide) level.broadcastEntityEvent(entity, (byte) 54);
        if (!entity.causeFallDamage(fell, 0.2F, level.damageSources().fall())) return;
        SoundType sound = state.getSoundType(level, pos, entity);
        entity.playSound(sound.getFallSound(), sound.getVolume() * 0.5F, sound.getPitch() * 0.75F);
    }

    static void onSnow(Entity entity, float fell) {
        if (fell < 4.0F || !(entity instanceof LivingEntity living)) return;
        entity.playSound(fell < 7.0F ? living.getFallSounds().small() : living.getFallSounds().big(), 1.0F, 1.0F);
    }

    /** Whether a field is trodden to earth. */
    static boolean treads(Level level, Entity entity, float fell) {
        return !level.isClientSide && level.random.nextFloat() < fell - 0.5F && entity instanceof LivingEntity && (entity instanceof Player || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))
                && entity.getBbWidth() * entity.getBbWidth() * entity.getBbHeight() > 0.512F;
    }

    private static final java.util.Set<EntityType<?>> ZOMBIES = java.util.Set.of(EntityType.ZOMBIE, EntityType.HUSK, EntityType.DROWNED, EntityType.ZOMBIE_VILLAGER, EntityType.ZOMBIFIED_PIGLIN);

    /** Zombies break it otherwise than by falling on it. */
    static boolean spares(Entity entity) {
        return ZOMBIES.contains(entity.getType());
    }

    static void breaksEgg(Level level, BlockState state, BlockPos pos, Entity entity, int chance) {
        if (level.isClientSide || entity.getType() == EntityType.TURTLE || entity.getType() == EntityType.BAT || !(entity instanceof LivingEntity)) return;
        if (!(entity instanceof Player) && !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || level.random.nextInt(chance) != 0) return;
        level.playSound(null, pos, SoundEvents.TURTLE_EGG_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, 0.7F, 0.9F + level.random.nextFloat() * 0.2F);
        int eggs = state.getValue(TurtleEggBlock.EGGS);
        if (eggs <= 1) {
            level.destroyBlock(pos, false);
            return;
        }
        level.setBlock(pos, state.setValue(TurtleEggBlock.EGGS, eggs - 1), 2);
        level.gameEvent(net.minecraft.world.level.gameevent.GameEvent.BLOCK_DESTROY, pos, net.minecraft.world.level.gameevent.GameEvent.Context.of(state));
        level.levelEvent(2001, pos, Block.getId(state));
    }

    /** What stands in one's way of powder snow: all of it for those who walk on it, most of it for who falls fast. */
    static net.minecraft.world.phys.shapes.VoxelShape snowUnder(BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context, Entity entity) {
        if (entity == null) return net.minecraft.world.phys.shapes.Shapes.empty();
        if (entity.horizonField_fallDistance() > 2.5F) return net.minecraft.world.phys.shapes.Shapes.box(0.0, 0.0, 0.0, 1.0, 0.9F, 1.0);
        boolean holds = entity.getType() == EntityType.FALLING_BLOCK
                || PowderSnowBlock.canEntityWalkOnPowderSnow(entity) && context.isAbove(net.minecraft.world.phys.shapes.Shapes.block(), pos, false) && !context.isDescending();
        return holds ? net.minecraft.world.phys.shapes.Shapes.block() : net.minecraft.world.phys.shapes.Shapes.empty();
    }
}
