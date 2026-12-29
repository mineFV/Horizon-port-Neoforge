package net.minecraft.world.level.block.entity.trialspawner;

/** The stand-in for the game's TrialSpawnerState: its values and their names (observed). */
public enum TrialSpawnerState implements net.minecraft.util.StringRepresentable {
    INACTIVE("inactive"),
    WAITING_FOR_PLAYERS("waiting_for_players"),
    ACTIVE("active"),
    WAITING_FOR_REWARD_EJECTION("waiting_for_reward_ejection"),
    EJECTING_REWARD("ejecting_reward"),
    COOLDOWN("cooldown");

    private final String name;

    TrialSpawnerState(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public int lightLevel() {
        return switch (this) {
            case INACTIVE, COOLDOWN -> 0;
            case WAITING_FOR_PLAYERS -> 4;
            default -> 8;
        };
    }

    public boolean isCapableOfSpawning() {
        return switch (this) {
            case WAITING_FOR_PLAYERS, ACTIVE -> true;
            default -> false;
        };
    }

    public boolean hasSpinningMob() {
        return switch (this) {
            case WAITING_FOR_PLAYERS, ACTIVE -> true;
            default -> false;
        };
    }
}
