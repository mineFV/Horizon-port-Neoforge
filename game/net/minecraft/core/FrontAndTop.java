package net.minecraft.core;

/** The stand-in for the game's FrontAndTop: its values and their names (observed). */
public enum FrontAndTop implements net.minecraft.util.StringRepresentable {
    DOWN_EAST("down_east"),
    DOWN_NORTH("down_north"),
    DOWN_SOUTH("down_south"),
    DOWN_WEST("down_west"),
    UP_EAST("up_east"),
    UP_NORTH("up_north"),
    UP_SOUTH("up_south"),
    UP_WEST("up_west"),
    WEST_UP("west_up"),
    EAST_UP("east_up"),
    NORTH_UP("north_up"),
    SOUTH_UP("south_up");

    private final String name;

    FrontAndTop(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
