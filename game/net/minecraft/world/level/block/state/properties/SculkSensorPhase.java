package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's SculkSensorPhase: its values and their names (observed). */
public enum SculkSensorPhase implements net.minecraft.util.StringRepresentable {
    INACTIVE("inactive"),
    ACTIVE("active"),
    COOLDOWN("cooldown");

    private final String name;

    SculkSensorPhase(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
