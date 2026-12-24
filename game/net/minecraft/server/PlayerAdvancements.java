package net.minecraft.server;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.HorizonAsk;

/** The stand-in for the game's PlayerAdvancements: a player's, which Horizon keeps: whether one is done is all that is asked of it. */
public class PlayerAdvancements {
    private final ServerPlayer player;

    private PlayerAdvancements(ServerPlayer player) {
        this.player = player;
    }

    /** Not the game's: that player's. */
    public static PlayerAdvancements horizonOf(ServerPlayer player) {
        return new PlayerAdvancements(player);
    }

    /** How far they are, as it is now: what is asked of it later is not asked again. */
    public AdvancementProgress getOrStartProgress(AdvancementHolder advancement) {
        String done = HorizonAsk.ask("advancementdone " + player.horizonKey() + " " + advancement.id());
        if (done == null) throw new IllegalStateException("no world says whether " + player.getGameProfile().getName() + " has the advancement " + advancement.id());
        return AdvancementProgress.horizonOf(done.equals("true"));
    }
}
