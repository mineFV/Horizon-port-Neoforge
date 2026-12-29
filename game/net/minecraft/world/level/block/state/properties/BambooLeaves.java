package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's BambooLeaves: its values and their names (observed). */
public enum BambooLeaves implements net.minecraft.util.StringRepresentable {
    NONE("none"),
    SMALL("small"),
    LARGE("large");

    private final String name;

    BambooLeaves(String name) {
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
