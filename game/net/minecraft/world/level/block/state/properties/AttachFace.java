package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's AttachFace: its values and their names (observed). */
public enum AttachFace implements net.minecraft.util.StringRepresentable {
    FLOOR("floor"),
    WALL("wall"),
    CEILING("ceiling");

    private final String name;

    AttachFace(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
