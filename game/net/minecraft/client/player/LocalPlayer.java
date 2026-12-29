package net.minecraft.client.player;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.HorizonPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's LocalPlayer: the player whose client this is, the same as its server's (HorizonPlayer), of whom it
 * says what that one does. The mod's screen and its server are one program, whose menu is the one the server opened.
 */
public class LocalPlayer extends AbstractClientPlayer {
    public net.minecraft.client.multiplayer.ClientPacketListener connection = new net.minecraft.client.multiplayer.ClientPacketListener();
    public Input input = new Input();

    private final HorizonPlayer of;

    /** Not the game's: the client's own player, of that of its server's. */
    public LocalPlayer(HorizonPlayer of) {
        this.of = of;
        this.containerMenu = of.containerMenu;
        getAbilities().instabuild = of.isCreative();
        getAbilities().mayfly = of.getAbilities().mayfly;
        getAbilities().invulnerable = of.getAbilities().invulnerable;
    }

    /** Not the game's: whom its server knows. */
    public HorizonPlayer horizonServers() {
        return of;
    }

    private net.minecraft.world.entity.player.Inventory has;

    /** What their server's has, theirs here: a menu of the client's own is over it (HorizonScreens.own). */
    @Override
    public net.minecraft.world.entity.player.Inventory getInventory() {
        net.minecraft.world.entity.player.Inventory theirs = of.getInventory();
        if (has == null) has = net.minecraft.world.entity.player.Inventory.horizonOver(this, theirs);
        has.selected = theirs.selected;
        return has;
    }

    @Override
    public String horizonKey() {
        return of.horizonKey();
    }

    @Override
    public boolean horizonThere() {
        return true;
    }

    @Override
    public UUID getUUID() {
        return of.getUUID();
    }

    @Override
    public com.mojang.authlib.GameProfile getGameProfile() {
        return of.getGameProfile();
    }

    @Override
    public Component getName() {
        return of.getName();
    }

    /** The one their client shows. */
    @Override
    public net.minecraft.world.level.Level level() {
        return net.minecraft.client.multiplayer.ClientLevel.HORIZON;
    }

    @Override
    public boolean isShiftKeyDown() {
        return of.isShiftKeyDown();
    }

    @Override
    public ItemStack getItemBySlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return of.getItemBySlot(slot);
    }

    /** What the mod attached to them is their server's to keep, and the same here: the mod's client and server are one program. */
    @Override
    protected net.neoforged.neoforge.attachment.AttachmentHolder horizonShares() {
        return of;
    }

    @Override
    public void displayClientMessage(Component chatComponent, boolean actionBar) {
        of.displayClientMessage(chatComponent, actionBar);
    }

    @Override
    public void sendSystemMessage(Component component) {
        of.sendSystemMessage(component);
    }

    /** What they use for as long as their item's model is asked for (HorizonItemLooks.numbers): the very stack it is asked for. */
    private ItemStack uses;
    private boolean usesNow;
    private int usesFor;

    public void horizonUses(ItemStack stack, boolean using, int remaining) {
        uses = stack;
        usesNow = using;
        usesFor = remaining;
    }

    @Override
    public boolean isUsingItem() {
        return uses != null ? usesNow : of.isUsingItem();
    }

    @Override
    public ItemStack getUseItem() {
        return uses != null ? usesNow ? uses : ItemStack.EMPTY : of.getUseItem();
    }

    @Override
    public int getUseItemRemainingTicks() {
        return uses != null ? usesFor : of.getUseItemRemainingTicks();
    }

    @Override
    public net.minecraft.world.InteractionHand getUsedItemHand() {
        return of.getUsedItemHand();
    }

    @Override
    public void startUsingItem(net.minecraft.world.InteractionHand hand) {
        of.startUsingItem(hand);
    }

    @Override
    public boolean isCrouching() {
        return of.isCrouching();
    }

    @Override
    public void swing(net.minecraft.world.InteractionHand hand) {
        of.swing(hand);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return of.hurt(source, amount);
    }

    @Override
    public void heal(float healAmount) {
        of.heal(healAmount);
    }

    @Override
    public void onUpdateAbilities() {
        of.onUpdateAbilities();
    }

    @Override
    public void playNotifySound(net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource source, float volume, float pitch) {
        level().playLocalSound(getX(), getY(), getZ(), sound, source, volume, pitch, false);
    }

    @Override
    public void playSound(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        of.playSound(sound, volume, pitch);
    }

    @Override
    public boolean isLocalPlayer() {
        return true;
    }

    @Override
    public void closeContainer() {
        net.minecraft.client.gui.screens.HorizonScreens.close();
    }

    @Override
    public net.minecraft.nbt.CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
        throw new UnsupportedOperationException("saving a player isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, net.minecraft.nbt.CompoundTag nbt) {
        throw new UnsupportedOperationException("loading a player isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public boolean equals(Object o) {
        return this == o;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }

    @Override
    public String toString() {
        return "LocalPlayer[" + getGameProfile().getName() + "]";
    }

    /** Where its own player looks: as it turns, its head with it. */
    @Override
    public float getViewXRot(float partialTicks) {
        return getXRot();
    }

    @Override
    public float getViewYRot(float partialTick) {
        return getYRot();
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> a0) {
        super.onSyncedDataUpdated(a0);
    }

    @Override
    protected void serverAiStep() {
        super.serverAiStep();
    }

    @Override
    public void aiStep() {
        super.aiStep();
    }

    @Override
    protected int getPermissionLevel() {
        for (int level = 4; level > 0; level--) if (of.hasPermissions(level)) return level;
        return 0;
    }

    // ---- what a client does of itself in the game: how its player moves is its own; the rest its server's too, and here its server's alone (events.rs)

    /** How they go since something of the mod's had them go so, in that turn (HorizonEntities.era). */
    private net.minecraft.world.phys.Vec3 goes;
    private int since;

    @Override
    public net.minecraft.world.phys.Vec3 getDeltaMovement() {
        return goes != null && since == net.minecraft.world.entity.HorizonEntities.era() ? goes : super.getDeltaMovement();
    }

    /** Horizon's client pushes them by what is more or less than they had ("push"). */
    @Override
    public void setDeltaMovement(net.minecraft.world.phys.Vec3 deltaMovement) {
        net.minecraft.world.phys.Vec3 by = deltaMovement.subtract(getDeltaMovement());
        if (by.lengthSqr() > 0.0) net.minecraft.world.level.HorizonAsk.ask("push " + by.x + " " + by.y + " " + by.z);
        this.goes = deltaMovement;
        this.since = net.minecraft.world.entity.HorizonEntities.era();
    }

    @Override
    public void resetFallDistance() {}

    /** Theirs, to look at: changing one does nothing. */
    @Override
    public java.util.Collection<net.minecraft.world.effect.MobEffectInstance> getActiveEffects() {
        java.util.List<net.minecraft.world.effect.MobEffectInstance> copies = new java.util.ArrayList<>();
        for (net.minecraft.world.effect.MobEffectInstance one : super.getActiveEffects()) {
            copies.add(new net.minecraft.world.effect.MobEffectInstance(one.getEffect(), one.getDuration(), one.getAmplifier(), one.isAmbient(), one.isVisible(), one.showIcon()));
        }
        return copies;
    }

    /** An effect only their client would have (a helmet's sight at night): their server gives it. */
    @Override
    public boolean addEffect(net.minecraft.world.effect.MobEffectInstance effectInstance, net.minecraft.world.entity.Entity entity) {
        return "true".equals(net.minecraft.world.level.HorizonAsk.ask("server addeffect " + horizonKey() + " " + effectInstance.getEffect().unwrapKey().orElseThrow().location() + " " + effectInstance.getDuration() + " "
                + effectInstance.getAmplifier() + " " + effectInstance.isAmbient() + " " + effectInstance.isVisible() + " " + effectInstance.showIcon()));
    }

    @Override
    public boolean removeEffect(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect) {
        return "true".equals(net.minecraft.world.level.HorizonAsk.ask("server removeeffect " + horizonKey() + " " + effect.unwrapKey().orElseThrow().location()));
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void move(net.minecraft.world.entity.MoverType a0, net.minecraft.world.phys.Vec3 a1) {
        super.move(a0, a1);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void handleEntityEvent(byte a0) {
        super.handleEntityEvent(a0);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void actuallyHurt(net.minecraft.world.damagesource.DamageSource a0, float a1) {
        super.actuallyHurt(a0, a1);
    }

    @Override
    public boolean isSuppressingSlidingDownLadder() {
        return super.isSuppressingSlidingDownLadder();
    }

    @Override
    public boolean isEffectiveAi() {
        return super.isEffectiveAi();
    }

    @Override
    public void stopUsingItem() {
        super.stopUsingItem();
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
    }

    /** Its own way of looking. */
    @Override
    public float getVisualRotationYInDegrees() {
        return getYRot();
    }
}
