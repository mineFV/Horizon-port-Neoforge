package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's PistonType: its values and their names (observed). */
public enum PistonType implements net.minecraft.util.StringRepresentable {
    DEFAULT("normal"),
    STICKY("sticky");

    private final String name;

    PistonType(String name) {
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
