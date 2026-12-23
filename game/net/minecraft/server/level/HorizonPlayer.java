package net.minecraft.server.level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Not the game's: a player of Horizon's world as its hooks tell of one: who they are (their UUID and name), one object for each;
 * as they use a block, whether they crouch, their game mode and what is in their hands (now). Where they are and what else they have
 * isn't modelled, and refuses.
 */
public final class HorizonPlayer extends ServerPlayer {
    private static final Map<UUID, HorizonPlayer> PLAYERS = new HashMap<>();

    private final com.mojang.authlib.GameProfile profile;
    private boolean shift;
    private boolean creative;
    private boolean spectator;
    private net.minecraft.world.item.ItemStack mainHand;
    private net.minecraft.world.item.ItemStack offHand;

    private HorizonPlayer(com.mojang.authlib.GameProfile profile) {
        this.profile = profile;
    }

    /** The player of that UUID, named so now. */
    public static synchronized HorizonPlayer of(UUID uuid, String name) {
        HorizonPlayer player = PLAYERS.get(uuid);
        if (player == null || !player.profile.getName().equals(name)) {
            player = new HorizonPlayer(new com.mojang.authlib.GameProfile(uuid, name));
            PLAYERS.put(uuid, player);
        }
        return player;
    }

    /** The player of that UUID, when Horizon has told of them; null otherwise. */
    public static synchronized HorizonPlayer known(UUID uuid) {
        return PLAYERS.get(uuid);
    }

    /** The name of the player of that UUID, when Horizon has told of them; null otherwise (NeoForge's UsernameCache). */
    public static synchronized String name(UUID uuid) {
        HorizonPlayer player = PLAYERS.get(uuid);
        return player == null ? null : player.profile.getName();
    }

    /** As they use a block now: crouching or not, their game mode, what is in their hands (null: not told). */
    public void now(boolean shift, boolean creative, boolean spectator, net.minecraft.world.item.ItemStack mainHand, net.minecraft.world.item.ItemStack offHand) {
        this.shift = shift;
        this.creative = creative;
        this.spectator = spectator;
        this.mainHand = mainHand;
        this.offHand = offHand;
        getAbilities().instabuild = creative;
        getAbilities().mayfly = creative || spectator;
        getAbilities().invulnerable = creative || spectator;
    }

    @Override
    public net.minecraft.world.level.Level level() {
        return net.minecraft.world.level.block.entity.HorizonBridge.level();
    }

    @Override
    public boolean isShiftKeyDown() {
        return shift;
    }

    @Override
    public boolean isCreative() {
        return creative;
    }

    @Override
    public boolean isSpectator() {
        return spectator;
    }

    @Override
    public net.minecraft.world.item.ItemStack getItemBySlot(net.minecraft.world.entity.EquipmentSlot slot) {
        if (slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND && mainHand != null) return mainHand;
        if (slot == net.minecraft.world.entity.EquipmentSlot.OFFHAND && offHand != null) return offHand;
        return super.getItemBySlot(slot);
    }

    /** A statistic of theirs goes up, which Horizon keeps ("stat"). */
    @Override
    public void awardStat(net.minecraft.stats.Stat<?> stat, int increment) {
        net.minecraft.world.level.HorizonAsk.ask("stat " + getUUID() + " " + net.minecraft.stats.StatType.horizonName(stat) + " " + increment);
    }

    /** A line for them alone: over their hotbar, or in their chat ("tell"). */
    @Override
    public void displayClientMessage(net.minecraft.network.chat.Component chatComponent, boolean actionBar) {
        net.minecraft.world.level.HorizonAsk.ask("tell " + getUUID() + (actionBar ? " bar " : " chat ") + net.minecraft.network.chat.HorizonText.json(chatComponent));
    }

    @Override
    public void sendSystemMessage(net.minecraft.network.chat.Component component) {
        displayClientMessage(component, false);
    }

    @Override
    public UUID getUUID() {
        return profile.getId();
    }

    @Override
    public com.mojang.authlib.GameProfile getGameProfile() {
        return profile;
    }

    @Override
    public net.minecraft.network.chat.Component getName() {
        return net.minecraft.network.chat.Component.literal(profile.getName());
    }

    /** Not modelled: a player is saved by Horizon. */
    @Override
    public net.minecraft.nbt.CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
        throw new UnsupportedOperationException("saving a player isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, net.minecraft.nbt.CompoundTag nbt) {
        throw new UnsupportedOperationException("loading a player isn't modelled (horizon-port-neoforge)");
    }

    /** One object for each player: equal to itself alone (the game's compares their entities' numbers). */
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
        return "HorizonPlayer[" + profile.getName() + "]";
    }
}
