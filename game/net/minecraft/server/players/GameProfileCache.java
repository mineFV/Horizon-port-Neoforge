package net.minecraft.server.players;

import com.mojang.authlib.GameProfile;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.HorizonPlayer;

/**
 * The stand-in for the game's GameProfileCache: the players Horizon has told of, in this world or since the game began (HorizonPlayer), by
 * their UUID or their name, whatever its case; none for any other (observed for a UUID; the game asks the authentication service for a name, which isn't asked here).
 */
public class GameProfileCache {
    protected GameProfileCache() {}

    /** Not the game's: the server's (MinecraftServer.getProfileCache). */
    public static GameProfileCache horizon() {
        return new GameProfileCache();
    }

    public Optional<GameProfile> get(String name) {
        UUID uuid = HorizonPlayer.named(name);
        return uuid == null ? Optional.empty() : get(uuid);
    }

    public Optional<GameProfile> get(UUID uuid) {
        String name = HorizonPlayer.name(uuid);
        return name == null ? Optional.empty() : Optional.of(new GameProfile(uuid, name));
    }

    /** At once: no authentication service is asked. */
    public java.util.concurrent.CompletableFuture<Optional<GameProfile>> getAsync(String name) {
        return java.util.concurrent.CompletableFuture.completedFuture(get(name));
    }
}
