package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's RedstoneSide: its values and their names (observed). */
public enum RedstoneSide implements net.minecraft.util.StringRepresentable {
    UP("up"),
    SIDE("side"),
    NONE("none");

    private final String name;

    RedstoneSide(String name) {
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

    public boolean isConnected() {
        return switch (this) {
            case NONE -> false;
            default -> true;
        };
    }
}
