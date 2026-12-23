package net.minecraft.world.entity;

/** The stand-in for the game's HumanoidArm. */
public enum HumanoidArm implements net.minecraft.util.OptionEnum, net.minecraft.util.StringRepresentable {
    LEFT("left"), RIGHT("right");

    private final String name;

    HumanoidArm(String name) {
        this.name = name;
    }

    @Override
    public int getId() {
        return ordinal();
    }

    /** Observed (probe/PlacingProbe). */
    @Override
    public String getKey() {
        return "options.mainHand." + name;
    }

    public HumanoidArm getOpposite() {
        return this == LEFT ? RIGHT : LEFT;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
