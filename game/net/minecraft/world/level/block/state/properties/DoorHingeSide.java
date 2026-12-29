package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's DoorHingeSide: its values and their names (observed). */
public enum DoorHingeSide implements net.minecraft.util.StringRepresentable {
    LEFT("left"),
    RIGHT("right");

    private final String name;

    DoorHingeSide(String name) {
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
