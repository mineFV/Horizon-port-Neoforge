package net.neoforged.neoforge.client.event;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's ClientPlayerNetworkEvent: the player comes into a world, leaves it, or is made anew in it. */
public abstract class ClientPlayerNetworkEvent extends Event {
    private final MultiPlayerGameMode multiPlayerGameMode;
    private final LocalPlayer player;
    private final Connection connection;

    protected ClientPlayerNetworkEvent(MultiPlayerGameMode multiPlayerGameMode, LocalPlayer player, Connection connection) {
        this.multiPlayerGameMode = multiPlayerGameMode;
        this.player = player;
        this.connection = connection;
    }

    public MultiPlayerGameMode getMultiPlayerGameMode() {
        return multiPlayerGameMode;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public Connection getConnection() {
        return connection;
    }

    /** The stand-in for ClientPlayerNetworkEvent.LoggingIn. */
    public static class LoggingIn extends ClientPlayerNetworkEvent {
        public LoggingIn(MultiPlayerGameMode multiPlayerGameMode, LocalPlayer player, Connection connection) {
            super(multiPlayerGameMode, player, connection);
        }
    }

    /** The stand-in for ClientPlayerNetworkEvent.LoggingOut. */
    public static class LoggingOut extends ClientPlayerNetworkEvent {
        public LoggingOut(MultiPlayerGameMode multiPlayerGameMode, LocalPlayer player, Connection connection) {
            super(multiPlayerGameMode, player, connection);
        }

        @Override
        public MultiPlayerGameMode getMultiPlayerGameMode() {
            return super.getMultiPlayerGameMode();
        }

        @Override
        public LocalPlayer getPlayer() {
            return super.getPlayer();
        }

        @Override
        public Connection getConnection() {
            return super.getConnection();
        }
    }

    /** The stand-in for ClientPlayerNetworkEvent.Clone. */
    public static class Clone extends ClientPlayerNetworkEvent {
        private final LocalPlayer oldPlayer;

        public Clone(MultiPlayerGameMode multiPlayerGameMode, LocalPlayer oldPlayer, LocalPlayer newPlayer, Connection connection) {
            super(multiPlayerGameMode, newPlayer, connection);
            this.oldPlayer = oldPlayer;
        }

        public LocalPlayer getOldPlayer() {
            return oldPlayer;
        }

        public LocalPlayer getNewPlayer() {
            return super.getPlayer();
        }

        @Override
        public LocalPlayer getPlayer() {
            return super.getPlayer();
        }
    }
}
