package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's Tilt: its values and their names (observed). */
public enum Tilt implements net.minecraft.util.StringRepresentable {
    NONE("none"),
    UNSTABLE("unstable"),
    PARTIAL("partial"),
    FULL("full");

    private final String name;

    Tilt(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public boolean causesVibration() {
        return switch (this) {
            case UNSTABLE -> false;
            default -> true;
        };
    }
}
