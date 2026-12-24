package net.neoforged.fml.loading;

import net.neoforged.api.distmarker.Dist;

/** Not NeoForge's: which process the mod is in, as the bridge says it before the mod loads (HorizonBridge.dist): a client's, its own server with it, or a dedicated server's, which it is until it is told. */
public final class HorizonDist {
    private HorizonDist() {}

    private static Dist now = Dist.DEDICATED_SERVER;

    public static void is(boolean client) {
        now = client ? Dist.CLIENT : Dist.DEDICATED_SERVER;
    }

    static Dist now() {
        return now;
    }
}
