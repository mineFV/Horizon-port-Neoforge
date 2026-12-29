package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's ComparatorMode: its values and their names (observed). */
public enum ComparatorMode implements net.minecraft.util.StringRepresentable {
    COMPARE("compare"),
    SUBTRACT("subtract");

    private final String name;

    ComparatorMode(String name) {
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
