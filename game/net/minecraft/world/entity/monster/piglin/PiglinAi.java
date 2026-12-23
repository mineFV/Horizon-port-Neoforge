package net.minecraft.world.entity.monster.piglin;

/** The stand-in for the game's PiglinAi: the piglins near who see a player open a chest: Horizon tells its mods of no way to anger them, so they stay calm, which is said once. */
public class PiglinAi {
    private static boolean said;

    private PiglinAi() {}

    public static void angerNearbyPiglins(net.minecraft.world.entity.player.Player player, boolean requireLineOfSight) {
        if (said) return;
        said = true;
        com.mojang.logging.LogUtils.getLogger().warn("piglins near aren't angered by what a player does: Horizon has no way for a mod to (horizon-port-neoforge)");
    }
}
