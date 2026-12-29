package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's StructureMode: its values and their names (observed). */
public enum StructureMode implements net.minecraft.util.StringRepresentable {
    SAVE("save"),
    LOAD("load"),
    CORNER("corner"),
    DATA("data");

    private final String name;

    StructureMode(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
