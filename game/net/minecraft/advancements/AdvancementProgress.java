package net.minecraft.advancements;

/** The stand-in for the game's AdvancementProgress: whether an advancement is done, as Horizon said (PlayerAdvancements); what each part of it is isn't modelled. */
public class AdvancementProgress implements Comparable<AdvancementProgress> {
    private final boolean done;

    private AdvancementProgress(boolean done) {
        this.done = done;
    }

    /** Not the game's. */
    public static AdvancementProgress horizonOf(boolean done) {
        return new AdvancementProgress(done);
    }

    public boolean isDone() {
        return done;
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.AdvancementProgress.toString");
    }

    @Override
    public int compareTo(AdvancementProgress other) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.AdvancementProgress.compareTo");
    }
}
