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
    public net.minecraft.client.multiplayer.ClientPacketListener connection;
    public Input input;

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

    @Override
    public net.minecraft.world.level.Level level() {
        return of.level();
    }

    @Override
    public boolean isShiftKeyDown() {
        return of.isShiftKeyDown();
    }

    @Override
    public ItemStack getItemBySlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return of.getItemBySlot(slot);
    }

    @Override
    public void displayClientMessage(Component chatComponent, boolean actionBar) {
        of.displayClientMessage(chatComponent, actionBar);
    }

    @Override
    public void sendSystemMessage(Component component) {
        of.sendSystemMessage(component);
    }

    @Override
    public boolean isUsingItem() {
        return of.isUsingItem();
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
}
