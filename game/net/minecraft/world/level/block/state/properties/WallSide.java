package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's WallSide: its values and their names (observed). */
public enum WallSide implements net.minecraft.util.StringRepresentable {
    NONE("none"),
    LOW("low"),
    TALL("tall");

    private final String name;

    WallSide(String name) {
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
