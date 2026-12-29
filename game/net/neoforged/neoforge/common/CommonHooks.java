package net.neoforged.neoforge.common;

/** The stand-in for NeoForge's CommonHooks: what it asks its listeners, where a mod asks it so. */
public class CommonHooks {
    /** Observed: the listeners' say on what a shield takes of it, the container left as it is. */
    public static net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent onDamageBlock(net.minecraft.world.entity.LivingEntity blocker, net.neoforged.neoforge.common.damagesource.DamageContainer container, boolean originalBlocked) {
        net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent event = new net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent(blocker, container, originalBlocked);
        NeoForge.EVENT_BUS.post(event);
        return event;
    }

    private static final ThreadLocal<net.minecraft.world.entity.player.Player> CRAFTING = new ThreadLocal<>();

    /** Who crafts, for what asks as a recipe is made (observed). */
    public static void setCraftingPlayer(net.minecraft.world.entity.player.Player player) {
        CRAFTING.set(player);
    }

    public static net.minecraft.world.entity.player.Player getCraftingPlayer() {
        return CRAFTING.get();
    }

    /**
     * A player is about to break a block: what the mod's listeners say of it, no to begin with for one who only watches or may not
     * build (observed: probe/PlacingProbe); Horizon asks its own mods as it is broken (HorizonWorld.playerBreaks).
     */
    public static net.neoforged.neoforge.event.level.BlockEvent.BreakEvent fireBlockBreak(net.minecraft.world.level.Level level, net.minecraft.world.level.GameType gameType,
            net.minecraft.server.level.ServerPlayer player, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        net.neoforged.neoforge.event.level.BlockEvent.BreakEvent event = new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level, pos, state, player);
        // What an adventurer's tool may break (its component can_break) isn't modelled: they break nothing here.
        event.setCanceled(gameType == net.minecraft.world.level.GameType.SPECTATOR || gameType == net.minecraft.world.level.GameType.ADVENTURE && !player.mayBuild());
        NeoForge.EVENT_BUS.post(event);
        return event;
    }

    /** Observed (essais' explore Shears): none of the game's blocks, in none of its 15242 states: a hive is the game's own dispenser's to shear. */
    public static boolean tryDispenseShearsHarvestBlock(net.minecraft.core.dispenser.BlockSource source, net.minecraft.world.item.ItemStack stack, net.minecraft.server.level.ServerLevel level,
            net.minecraft.core.BlockPos pos) {
        return false;
    }

    /** What the mod's listeners make of a push. */
    public static net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent onLivingKnockBack(net.minecraft.world.entity.LivingEntity target, float strength, double ratioX, double ratioZ) {
        return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent(target, strength, ratioX, ratioZ));
    }

    /** What the mod's listeners make of what one shoots. */
    public static net.minecraft.world.item.ItemStack getProjectile(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.item.ItemStack projectileWeaponItem, net.minecraft.world.item.ItemStack projectile) {
        return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent(entity, projectileWeaponItem, projectile)).getProjectileItemStack();
    }

    public static net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent onLivingChangeTarget(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.LivingEntity originalTarget,
            net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent.ILivingTargetType targetType) {
        return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent(entity, originalTarget, targetType));
    }

    public static void onLivingJump(net.minecraft.world.entity.LivingEntity entity) {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingEvent.LivingJumpEvent(entity));
    }

    /** How well one is seen, once the mod's listeners have said so: never less than not at all. */
    public static double getEntityVisibilityMultiplier(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.Entity lookingEntity, double originalMultiplier) {
        net.neoforged.neoforge.event.entity.living.LivingEvent.LivingVisibilityEvent event = new net.neoforged.neoforge.event.entity.living.LivingEvent.LivingVisibilityEvent(entity, lookingEntity, originalMultiplier);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        return Math.max(0.0, event.getVisibilityModifier());
    }

    /** One dies: whether a listener keeps it from it. */
    public static boolean onLivingDeath(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.damagesource.DamageSource src) {
        return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(entity, src)).isCanceled();
    }

    // ---- plants (compared: probe/PlantProbe)

    public static boolean canCropGrow(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, boolean def) {
        net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre event = new net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre(level, pos, state);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre.Result result = event.getResult();
        return result == net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre.Result.GROW || result == net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre.Result.DEFAULT && def;
    }

    public static void fireCropGrowPost(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.block.CropGrowEvent.Post(level, pos, state, level.getBlockState(pos)));
    }
}
