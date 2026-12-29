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
    /** The server it plays on. */
    public final net.minecraft.server.MinecraftServer server = net.minecraft.server.HorizonServer.start();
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

    private net.minecraft.stats.ServerRecipeBook recipeBook;

    /** The recipes they know (Horizon's); a player that isn't there knows none. */
    public net.minecraft.stats.ServerRecipeBook getRecipeBook() {
        if (recipeBook == null) recipeBook = new net.minecraft.stats.ServerRecipeBook(horizonThere() ? horizonKey() : null);
        return recipeBook;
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

    /** Not the game's: a menu was opened that Horizon wasn't told of yet (HorizonBridge.menusOpened). */
    public boolean horizonOpened;
    /** Not the game's: what is on the cursor in their menu changed otherwise than by a click Horizon asked of (a screen's message handled), which Horizon wasn't told of yet (HorizonBridge.cursors). */
    public boolean horizonCarries;

    @Override
    public OptionalInt openMenu(MenuProvider menu) {
        return openMenu(menu, (Consumer<RegistryFriendlyByteBuf>) null);
    }

    /** What the menu's opener writes for its client; null when it writes nothing. A menu whose client has one of its own is made there with it (HorizonScreens.own); another's screen is over this very menu. */
    public Consumer<RegistryFriendlyByteBuf> horizonWrites;

    @Override
    public OptionalInt openMenu(MenuProvider menu, Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
        if (menu == null) return OptionalInt.empty();
        if (horizonMenu() != null) closeContainer();
        this.containerCounter = containerCounter % 100 + 1;
        AbstractContainerMenu made = menu.createMenu(containerCounter, getInventory(), this);
        if (made == null) return OptionalInt.empty();
        this.containerMenu = made;
        this.horizonProvider = menu;
        this.horizonWrites = extraDataWriter;
        this.horizonOpened = true;
        net.minecraft.world.level.block.entity.HorizonAfar.opened(this, made, containerCounter, menu.getDisplayName(), extraDataWriter);
        return OptionalInt.of(containerCounter);
    }

    /** What is left to do once its client has closed it: what was on the cursor goes back, the menu is told. */
    public void doCloseContainer() {
        closeContainer();
    }

    @Override
    public void closeContainer() {
        AbstractContainerMenu open = horizonMenu();
        this.containerMenu = inventoryMenu;
        this.horizonProvider = null;
        this.horizonWrites = null;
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

    /** Over their hotbar, or in the chat. */
    public void sendSystemMessage(net.minecraft.network.chat.Component component, boolean bypassHiddenChat) {
        displayClientMessage(component, bypassHiddenChat);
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

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.readAdditionalSaveData(a0);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.addAdditionalSaveData(a0);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void pushEntities() {
        super.pushEntities();
    }

    @Override
    public net.minecraft.world.phys.Vec3 getKnownMovement() {
        return super.getKnownMovement();
    }

    @Override
    public net.minecraft.world.entity.Entity changeDimension(net.minecraft.world.level.portal.DimensionTransition transition) {
        return super.changeDimension(transition);
    }

    @Override
    public void take(net.minecraft.world.entity.Entity entity, int quantity) {
        super.take(entity, quantity);
    }

    @Override
    public void dismountTo(double x, double y, double z) {
        super.dismountTo(x, y, z);
    }

    @Override
    public int awardRecipes(java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<?>> recipes) {
        return super.awardRecipes(recipes);
    }

    @Override
    public void triggerRecipeCrafted(net.minecraft.world.item.crafting.RecipeHolder<?> recipe, java.util.List<net.minecraft.world.item.ItemStack> items) {
        super.triggerRecipeCrafted(recipe, items);
    }

    @Override
    protected int getPermissionLevel() {
        return super.getPermissionLevel();
    }

    public net.minecraft.server.PlayerAdvancements getAdvancements() {
        throw net.minecraft.HorizonRefused.of("the advancements of a player of no one's");
    }

    @Override
    public void giveExperienceLevels(int levels) {
        super.giveExperienceLevels(levels);
    }

    @Override
    public void playNotifySound(net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource source, float volume, float pitch) {
        super.playNotifySound(sound, source, volume, pitch);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void onInsideBlock(net.minecraft.world.level.block.state.BlockState a0) {
        super.onInsideBlock(a0);
    }

    @Override
    protected void checkFallDamage(double a0, boolean a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.core.BlockPos a3) {
        super.checkFallDamage(a0, a1, a2, a3);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void onEquippedItemBroken(net.minecraft.world.item.Item a0, net.minecraft.world.entity.EquipmentSlot a1) {
        super.onEquippedItemBroken(a0, a1);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void onEnterCombat() {
        super.onEnterCombat();
    }

    @Override
    public void onLeaveCombat() {
        super.onLeaveCombat();
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource a0) {
        super.die(a0);
    }

    @Override
    public void travel(net.minecraft.world.phys.Vec3 a0) {
        super.travel(a0);
    }

    @Override
    public boolean mayInteract(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        return level.mayInteract(this, pos);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void onItemPickup(net.minecraft.world.entity.item.ItemEntity a0) {
        super.onItemPickup(a0);
    }
}
