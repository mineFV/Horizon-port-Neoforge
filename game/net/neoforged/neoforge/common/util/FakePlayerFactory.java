package net.neoforged.neoforge.common.util;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;

/** The stand-in for NeoForge's FakePlayerFactory: the players a mod has do things for it, one for each level and each profile (observed: probe/BeingProbe). */
public class FakePlayerFactory {
    private static final GameProfile MINECRAFT = new GameProfile(UUID.fromString("41C82C87-7AfB-4024-BA57-13D2C99CAE77"), "[Minecraft]");
    private static final Map<ServerLevel, Map<GameProfile, FakePlayer>> MADE = new HashMap<>();

    private FakePlayerFactory() {}

    public static FakePlayer getMinecraft(ServerLevel level) {
        return get(level, MINECRAFT);
    }

    public static FakePlayer get(ServerLevel level, GameProfile username) {
        return MADE.computeIfAbsent(level, l -> new HashMap<>()).computeIfAbsent(username, name -> new FakePlayer(level, name));
    }

    public static void unloadLevel(ServerLevel level) {
        MADE.remove(level);
    }
}
