package net.neoforged.neoforge.common.util;

import java.util.OptionalInt;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;

/**
 * The stand-in for NeoForge's FakePlayer (observed: essais' explore Entities): one a mod acts as, who isn't in the world: where it
 * is put, what it holds is its own. Not in Horizon's: what it does there is done by no one.
 */
public class FakePlayer extends net.minecraft.server.level.ServerPlayer {
    private final com.mojang.authlib.GameProfile profile;

    public FakePlayer(ServerLevel level, com.mojang.authlib.GameProfile name) {
        super(level);
        this.profile = name;
    }

    @Override
    public com.mojang.authlib.GameProfile getGameProfile() {
        return profile;
    }

    @Override
    public java.util.UUID getUUID() {
        return profile.getId();
    }

    @Override
    public Component getName() {
        return Component.literal(profile.getName());
    }

    @Override
    public void displayClientMessage(Component chatComponent, boolean actionBar) {}

    @Override
    public void sendSystemMessage(Component component) {}

    @Override
    public void awardStat(net.minecraft.stats.Stat<?> stat, int increment) {}

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    public boolean canHarmPlayer(Player other) {
        return false;
    }

    @Override
    public OptionalInt openMenu(net.minecraft.world.MenuProvider menuProvider, java.util.function.Consumer<net.minecraft.network.RegistryFriendlyByteBuf> extraDataWriter) {
        return OptionalInt.empty();
    }

    @Override
    public net.minecraft.server.MinecraftServer getServer() {
        return net.minecraft.server.HorizonServer.start();
    }

    @Override
    public boolean isFakePlayer() {
        return true;
    }

    @Override
    public boolean isShiftKeyDown() {
        return false;
    }

    /** Observed: nothing: it isn't there. */
    @Override
    public void tick() {}

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource a0) {
        super.die(a0);
    }
}
