package net.minecraft.server.level;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.HorizonPackets;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.HorizonAsk;

/**
 * The stand-in for the game's ServerBossEvent: a bar some players see, one of Horizon's own named after it ("bossbar"), there while someone is told of it. Horizon keeps such bars with the
 * world, where a mod's are gone with the server: what is left of an earlier one goes as a world opens (lib.rs).
 */
public class ServerBossEvent extends BossEvent {
    /** How finely Horizon keeps how full it is. */
    private static final int MOST = 100000;
    private final Set<ServerPlayer> players = new LinkedHashSet<>();
    private boolean visible = true;
    private boolean made;

    public ServerBossEvent(Component name, BossEvent.BossBarColor color, BossEvent.BossBarOverlay overlay) {
        super(net.minecraft.util.Mth.createInsecureUUID(), name, color, overlay);
    }

    private void tell(String what) {
        if (made) HorizonAsk.ask("bossbar " + getId() + " " + what);
    }

    private int filled() {
        return Math.round(Math.max(0.0F, Math.min(1.0F, progress)) * MOST);
    }

    @Override
    public void setProgress(float progress) {
        if (progress == this.progress) return;
        super.setProgress(progress);
        tell("value " + filled());
    }

    @Override
    public void setColor(BossEvent.BossBarColor color) {
        if (color == this.color) return;
        super.setColor(color);
        tell("color " + color.getName());
    }

    @Override
    public void setOverlay(BossEvent.BossBarOverlay overlay) {
        if (overlay == this.overlay) return;
        super.setOverlay(overlay);
        tell("overlay " + overlay.getName());
    }

    @Override
    public BossEvent setDarkenScreen(boolean darkenSky) {
        if (darkenSky != darkenScreen) {
            super.setDarkenScreen(darkenSky);
            tell("darken " + darkenSky);
        }
        return this;
    }

    @Override
    public BossEvent setPlayBossMusic(boolean playEndBossMusic) {
        if (playEndBossMusic != playBossMusic) {
            super.setPlayBossMusic(playEndBossMusic);
            tell("music " + playEndBossMusic);
        }
        return this;
    }

    @Override
    public BossEvent setCreateWorldFog(boolean createFog) {
        if (createFog != createWorldFog) {
            super.setCreateWorldFog(createFog);
            tell("fog " + createFog);
        }
        return this;
    }

    @Override
    public void setName(Component name) {
        if (java.util.Objects.equals(name, this.name)) return;
        super.setName(name);
        tell("name " + HorizonPackets.text(name));
    }

    public void addPlayer(ServerPlayer player) {
        if (!players.add(player)) return;
        if (!made) {
            made = true;
            tell("new " + HorizonPackets.text(name));
            tell("value " + filled());
            tell("color " + color.getName());
            tell("overlay " + overlay.getName());
            if (darkenScreen) tell("darken true");
            if (playBossMusic) tell("music true");
            if (createWorldFog) tell("fog true");
            if (!visible) tell("visible false");
        }
        tell("add " + player.horizonKey());
    }

    public void removePlayer(ServerPlayer player) {
        if (!players.remove(player)) return;
        tell("drop " + player.horizonKey());
        if (players.isEmpty()) {
            tell("remove");
            made = false;
        }
    }

    public void removeAllPlayers() {
        for (ServerPlayer player : new java.util.ArrayList<>(players)) removePlayer(player);
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        if (visible == this.visible) return;
        this.visible = visible;
        tell("visible " + visible);
    }

    public Collection<ServerPlayer> getPlayers() {
        return Collections.unmodifiableSet(players);
    }
}
