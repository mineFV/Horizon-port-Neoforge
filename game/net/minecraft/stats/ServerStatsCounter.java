package net.minecraft.stats;

/** The stand-in for the game's ServerStatsCounter: what a player's statistics are, Horizon's own (HorizonPlayer); a fake one's are none. */
public class ServerStatsCounter extends StatsCounter {
    private final String key;

    /** Not the game's constructor: that of the player Horizon's questions name so; null for a fake one. */
    public ServerStatsCounter(String key) {
        this.key = key;
    }

    @Override
    public int getValue(Stat<?> stat) {
        if (key == null) return 0;
        String answer = net.minecraft.world.level.HorizonAsk.ask("statistic " + key + " " + StatType.horizonName(stat));
        if (answer == null) throw new IllegalStateException("no world answers for the statistic " + StatType.horizonName(stat));
        return Integer.parseInt(answer);
    }
}
