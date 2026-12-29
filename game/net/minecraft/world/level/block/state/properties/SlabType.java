package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's SlabType: its values and their names (observed). */
public enum SlabType implements net.minecraft.util.StringRepresentable {
    TOP("top"),
    BOTTOM("bottom"),
    DOUBLE("double");

    private final String name;

    SlabType(String name) {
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
