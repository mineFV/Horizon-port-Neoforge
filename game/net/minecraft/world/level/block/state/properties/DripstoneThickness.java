package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's DripstoneThickness: its values and their names (observed). */
public enum DripstoneThickness implements net.minecraft.util.StringRepresentable {
    TIP_MERGE("tip_merge"),
    TIP("tip"),
    FRUSTUM("frustum"),
    MIDDLE("middle"),
    BASE("base");

    private final String name;

    DripstoneThickness(String name) {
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
