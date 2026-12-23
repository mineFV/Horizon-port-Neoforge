package net.minecraft.world.damagesource;

/** The stand-in for the game's DamageScaling (names observed: EntityEventProbe). */
public enum DamageScaling implements net.minecraft.util.StringRepresentable, net.neoforged.fml.common.asm.enumextension.IExtensibleEnum {
    NEVER("never"),
    WHEN_CAUSED_BY_LIVING_NON_PLAYER("when_caused_by_living_non_player"),
    ALWAYS("always");

    public static final com.mojang.serialization.Codec<DamageScaling> CODEC = net.minecraft.util.StringRepresentable.fromEnum(DamageScaling::values);
    private final String id;

    DamageScaling(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
