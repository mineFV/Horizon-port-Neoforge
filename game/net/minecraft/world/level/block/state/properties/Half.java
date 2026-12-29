package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's Half: its values and their names (observed). */
public enum Half implements net.minecraft.util.StringRepresentable {
    TOP("top"),
    BOTTOM("bottom");

    private final String name;

    Half(String name) {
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
