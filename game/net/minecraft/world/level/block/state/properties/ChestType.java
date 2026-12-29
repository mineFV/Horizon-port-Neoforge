package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's ChestType: its values and their names (observed). */
public enum ChestType implements net.minecraft.util.StringRepresentable {
    SINGLE("single"),
    LEFT("left"),
    RIGHT("right");

    private final String name;

    ChestType(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
