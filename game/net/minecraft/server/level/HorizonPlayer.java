package net.minecraft.server.level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Not the game's: a player of Horizon's world as its hooks tell of one: who they are (their UUID and name), one object for each.
 * Where they are, what they hold and do isn't modelled, and refuses.
 */
public final class HorizonPlayer extends ServerPlayer {
    private static final Map<UUID, HorizonPlayer> PLAYERS = new HashMap<>();

    private final com.mojang.authlib.GameProfile profile;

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

    /** The name of the player of that UUID, when Horizon has told of them; null otherwise (NeoForge's UsernameCache). */
    public static synchronized String name(UUID uuid) {
        HorizonPlayer player = PLAYERS.get(uuid);
        return player == null ? null : player.profile.getName();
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
