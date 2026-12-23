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

    /** A dispenser with shears: the game's own, on a hive, isn't modelled. */
    public static boolean tryDispenseShearsHarvestBlock(net.minecraft.core.dispenser.BlockSource source, net.minecraft.world.item.ItemStack stack, net.minecraft.server.level.ServerLevel level,
            net.minecraft.core.BlockPos pos) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.CommonHooks.tryDispenseShearsHarvestBlock");
    }
}
