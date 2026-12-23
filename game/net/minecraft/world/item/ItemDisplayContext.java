package net.minecraft.world.item;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public enum ItemDisplayContext implements net.minecraft.util.StringRepresentable, net.neoforged.fml.common.asm.enumextension.IExtensibleEnum {
    NONE, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, HEAD, GUI, GROUND, FIXED;

    public boolean firstPerson() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ItemDisplayContext.firstPerson");
    }
    public java.lang.String getSerializedName() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ItemDisplayContext.getSerializedName");
    }
}
