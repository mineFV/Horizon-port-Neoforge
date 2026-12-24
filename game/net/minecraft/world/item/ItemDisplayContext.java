package net.minecraft.world.item;

/** The stand-in for the game's ItemDisplayContext: where an item is shown, by the names a model file has for them. */
public enum ItemDisplayContext implements net.minecraft.util.StringRepresentable, net.neoforged.fml.common.asm.enumextension.IExtensibleEnum {
    NONE("none"), THIRD_PERSON_LEFT_HAND("thirdperson_lefthand"), THIRD_PERSON_RIGHT_HAND("thirdperson_righthand"), FIRST_PERSON_LEFT_HAND("firstperson_lefthand"),
    FIRST_PERSON_RIGHT_HAND("firstperson_righthand"), HEAD("head"), GUI("gui"), GROUND("ground"), FIXED("fixed");

    private final String name;

    ItemDisplayContext(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public byte getId() {
        return (byte) ordinal();
    }

    public boolean firstPerson() {
        return this == FIRST_PERSON_LEFT_HAND || this == FIRST_PERSON_RIGHT_HAND;
    }
}
