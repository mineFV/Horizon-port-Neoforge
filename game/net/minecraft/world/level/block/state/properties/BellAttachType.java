package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's BellAttachType: its values and their names (observed). */
public enum BellAttachType implements net.minecraft.util.StringRepresentable {
    FLOOR("floor"),
    CEILING("ceiling"),
    SINGLE_WALL("single_wall"),
    DOUBLE_WALL("double_wall");

    private final String name;

    BellAttachType(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
