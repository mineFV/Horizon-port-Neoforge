package net.minecraft.world.scores.criteria;

/** The stand-in for the game's ObjectiveCriteria: what a statistic is too, by its name. A scoreboard's objectives are Horizon's. */
public class ObjectiveCriteria {
    private final String name;

    protected ObjectiveCriteria(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
