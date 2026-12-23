package net.minecraft.server.level;

import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's ServerPlayer: opening a menu, as a server does (observed: the menu made with the next number, 1 to
 * 100, the player's inventory and the player; the one open before closed). Horizon opens its own for it (HorizonBridge.used).
 */
public abstract class ServerPlayer extends net.minecraft.world.entity.player.Player {
    private int containerCounter;
    /** Not the game's: what opened the menu they have, its title. */
    public MenuProvider horizonProvider;

    /** What their client is told goes nowhere: Horizon's own tells it what it needs. */
    public final net.minecraft.server.network.ServerGamePacketListenerImpl connection = new net.minecraft.server.network.ServerGamePacketListenerImpl(this);
    private ServerLevel level;
    private net.minecraft.stats.ServerStatsCounter stats;
    public final ServerPlayerGameMode gameMode = new ServerPlayerGameMode(this);

    protected ServerPlayer() {}

    /** Not the game's constructor: one of the mod's own, a fake one (FakePlayer). */
    protected ServerPlayer(ServerLevel level) {
        this.level = level;
    }

    @Override
    public net.minecraft.world.level.Level level() {
        return level != null ? level : super.level();
    }

    public void setServerLevel(ServerLevel level) {
        this.level = level;
    }

    public net.minecraft.stats.ServerStatsCounter getStats() {
        if (stats == null) stats = new net.minecraft.stats.ServerStatsCounter(horizonThere() ? horizonKey() : null);
        return stats;
    }

    /** Observed: each use of the shield counts; it wears by a point and what it stopped, from 3 of it on, but in creative; broken, it is no longer held up. */
    @Override
    protected void hurtCurrentlyUsedShield(float damage) {
        ItemStack held = getUseItem();
        if (!held.canPerformAction(net.neoforged.neoforge.common.ItemAbilities.SHIELD_BLOCK)) return;
        awardStat(net.minecraft.stats.Stats.ITEM_USED.get(held.getItem()));
        if (damage < 3.0F) return;
        net.minecraft.world.entity.HorizonEntities.did("wear " + horizonKey() + " " + getSlotForHand(getUsedItemHand()).getName() + " " + (1 + net.minecraft.util.Mth.floor(damage)));
    }

    @Override
    public OptionalInt openMenu(MenuProvider menu) {
        return openMenu(menu, (Consumer<RegistryFriendlyByteBuf>) null);
    }

    /** The bytes its opener writes for its client aren't: its client's screen is over this very menu (HorizonScreens). */
    @Override
    public OptionalInt openMenu(MenuProvider menu, Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
        if (menu == null) return OptionalInt.empty();
        if (horizonMenu() != null) closeContainer();
        this.containerCounter = containerCounter % 100 + 1;
        AbstractContainerMenu made = menu.createMenu(containerCounter, getInventory(), this);
        if (made == null) return OptionalInt.empty();
        this.containerMenu = made;
        this.horizonProvider = menu;
        return OptionalInt.of(containerCounter);
    }

    @Override
    public void closeContainer() {
        AbstractContainerMenu open = horizonMenu();
        this.containerMenu = inventoryMenu;
        this.horizonProvider = null;
        if (open == null) return;
        // The stack on the cursor is Horizon's, which gives it back.
        open.setCarried(net.minecraft.world.item.ItemStack.EMPTY);
        open.removed(this);
    }

    @Override
    public void displayClientMessage(net.minecraft.network.chat.Component chatComponent, boolean actionBar) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerPlayer.displayClientMessage");
    }

    @Override
    public void sendSystemMessage(net.minecraft.network.chat.Component component) {
        displayClientMessage(component, false);
    }

    /** Horizon's player's own (HorizonPlayer). */
    @Override
    public net.minecraft.world.entity.item.ItemEntity drop(net.minecraft.world.item.ItemStack droppedItem, boolean dropAround, boolean traceItem) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerPlayer.drop");
    }

    @Override
    public boolean isSpectator() {
        return getAbilities().mayfly && !getAbilities().instabuild;
    }

    @Override
    public boolean isCreative() {
        return getAbilities().instabuild;
    }

    public ServerLevel serverLevel() {
        return (ServerLevel) level();
    }

    @Override
    public void awardStat(net.minecraft.stats.Stat<?> stat, int increment) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerPlayer.awardStat");
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public void resetFallDistance() {
        super.resetFallDistance();
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    @Override
    public boolean canHarmPlayer(net.minecraft.world.entity.player.Player other) {
        return super.canHarmPlayer(other);
    }

    @Override
    public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source) {
        return super.isInvulnerableTo(source);
    }

    @Override
    public void teleportTo(double x, double y, double z) {
        super.teleportTo(x, y, z);
    }

    @Override
    public void teleportRelative(double dx, double dy, double dz) {
        super.teleportRelative(dx, dy, dz);
    }

    @Override
    public void moveTo(double x, double y, double z) {
        super.moveTo(x, y, z);
    }

    @Override
    public void onUpdateAbilities() {
        super.onUpdateAbilities();
    }

    @Override
    public void swing(net.minecraft.world.InteractionHand hand) {
        super.swing(hand);
    }

    @Override
    public void stopRiding() {
        super.stopRiding();
    }
}
