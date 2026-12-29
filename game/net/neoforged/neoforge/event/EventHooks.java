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
}
