package net.minecraft.world.damagesource;

/** The stand-in for the game's DamageEffects (names observed: EntityEventProbe); its sound isn't modelled. */
public enum DamageEffects implements net.minecraft.util.StringRepresentable, net.neoforged.fml.common.asm.enumextension.IExtensibleEnum {
    HURT("hurt"),
    THORNS("thorns"),
    DROWNING("drowning"),
    BURNING("burning"),
    POKING("poking"),
    FREEZING("freezing");

    public static final com.mojang.serialization.Codec<DamageEffects> CODEC = net.minecraft.util.StringRepresentable.fromEnum(DamageEffects::values);
    private final String id;

    DamageEffects(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
