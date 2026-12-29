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
    /** How long a stack burns, as those who listen say (observed: StorageProbe). */
    public static int getItemBurnTime(net.minecraft.world.item.ItemStack itemStack, int burnTime, net.minecraft.world.item.crafting.RecipeType<?> recipeType) {
        net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent event = new net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent(itemStack, burnTime, recipeType);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        return event.getBurnTime();
    }

    public static void firePlayerSmeltedEvent(net.minecraft.world.entity.player.Player player, net.minecraft.world.item.ItemStack smelted) {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemSmeltedEvent(player, smelted));
    }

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
        return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.ProjectileImpactEvent(projectile, ray)).isCanceled();
    }

    public static net.neoforged.neoforge.event.tick.EntityTickEvent.Pre fireEntityTickPre(Entity entity) {
        return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.EntityTickEvent.Pre(entity));
    }

    public static void fireEntityTickPost(Entity entity) {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(entity));
    }

    /** What a tool makes of a block, as those who listen say: null when one stopped it; the same state when none said anything. */
    public static net.minecraft.world.level.block.state.BlockState onToolUse(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.item.context.UseOnContext context,
            net.neoforged.neoforge.common.ItemAbility itemAbility, boolean simulate) {
        net.neoforged.neoforge.event.level.BlockEvent.BlockToolModificationEvent event = new net.neoforged.neoforge.event.level.BlockEvent.BlockToolModificationEvent(state, context, itemAbility, simulate);
        return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event).isCanceled() ? null : event.getFinalState();
    }

    /** What the mod's listeners make of a bow about to be drawn: their answer, one who has none; null when they say nothing. */
    public static net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> onArrowNock(net.minecraft.world.item.ItemStack item, net.minecraft.world.level.Level level,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, boolean hasAmmo) {
        net.neoforged.neoforge.event.entity.player.ArrowNockEvent event = new net.neoforged.neoforge.event.entity.player.ArrowNockEvent(player, item, hand, level, hasAmmo);
        if (net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event).isCanceled()) return new net.minecraft.world.InteractionResultHolder<>(net.minecraft.world.InteractionResult.FAIL, item);
        return event.getAction();
    }

    /** What they make of one let go: how long it was drawn, -1 when it isn't to shoot. */
    public static int onArrowLoose(net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, int charge, boolean hasAmmo) {
        net.neoforged.neoforge.event.entity.player.ArrowLooseEvent event = new net.neoforged.neoforge.event.entity.player.ArrowLooseEvent(player, stack, level, charge, hasAmmo);
        return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event).isCanceled() ? -1 : event.getCharge();
    }

    /** Whether a mod's listener kept a player from having it. */
    public static boolean onAnimalTame(net.minecraft.world.entity.animal.Animal animal, net.minecraft.world.entity.player.Player tamer) {
        return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.AnimalTameEvent(animal, tamer)).isCanceled();
    }

    /** How much experience a dead one leaves, as those who listen say: none where one keeps it. */
    public static int getExperienceDrop(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.player.Player attackingPlayer, int originalExperience) {
        net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent event = net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent(entity, attackingPlayer, originalExperience));
        return event.isCanceled() ? 0 : event.getDroppedExperience();
    }

    /** Whether one may change the world's blocks: by the game's rule for no one in particular. */
    public static boolean canEntityGrief(net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity entity) {
        if (entity == null) return level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
        return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.EntityMobGriefingEvent(level, entity)).canGrief();
    }
}
