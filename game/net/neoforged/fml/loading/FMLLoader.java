package net.neoforged.fml.loading;

import java.nio.file.Path;
import net.neoforged.api.distmarker.Dist;

/** The stand-in for FML's FMLLoader, for what a mod asks as it loads: which process this is, whether it is a game that is played or one being worked on, where it runs, which mods there are. */
public class FMLLoader {
    public FMLLoader() {}

    public static Dist getDist() {
        return FMLEnvironment.dist;
    }

    public static boolean isProduction() {
        return true;
    }

    public static Path getGamePath() {
        return FMLPaths.GAMEDIR.get();
    }

    public static LoadingModList getLoadingModList() {
        return LoadingModList.get();
    }
}
