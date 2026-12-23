package net.minecraft.world.damagesource;

/** The stand-in for the game's DeathMessageType (names observed: EntityEventProbe). */
public enum DeathMessageType implements net.minecraft.util.StringRepresentable, net.neoforged.fml.common.asm.enumextension.IExtensibleEnum {
    DEFAULT("default"),
    FALL_VARIANTS("fall_variants"),
    INTENTIONAL_GAME_DESIGN("intentional_game_design");

    public static final com.mojang.serialization.Codec<DeathMessageType> CODEC = net.minecraft.util.StringRepresentable.fromEnum(DeathMessageType::values);
    private final String id;

    DeathMessageType(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
