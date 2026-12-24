package net.neoforged.fml.loading;

import net.neoforged.api.distmarker.Dist;

/** The stand-in for NeoForge's FMLEnvironment: which process this is, a client's (a player's game, its own server in it) or a dedicated server's, as Horizon says (HorizonDist); a production game's. */
public class FMLEnvironment {
    public static final Dist dist = HorizonDist.now();
    public static final boolean production = true;

    private FMLEnvironment() {}
}
