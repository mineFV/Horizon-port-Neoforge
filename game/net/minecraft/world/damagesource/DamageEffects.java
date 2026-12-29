package net.minecraft.world.damagesource;

/** The stand-in for the game's DamageEffects (names observed: EntityEventProbe; sounds: essais' explore Says). */
public enum DamageEffects implements net.minecraft.util.StringRepresentable, net.neoforged.fml.common.asm.enumextension.IExtensibleEnum {
    HURT("hurt", net.minecraft.sounds.SoundEvents.PLAYER_HURT),
    THORNS("thorns", net.minecraft.sounds.SoundEvents.THORNS_HIT),
    DROWNING("drowning", net.minecraft.sounds.SoundEvents.PLAYER_HURT_DROWN),
    BURNING("burning", net.minecraft.sounds.SoundEvents.PLAYER_HURT_ON_FIRE),
    POKING("poking", net.minecraft.sounds.SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH),
    FREEZING("freezing", net.minecraft.sounds.SoundEvents.PLAYER_HURT_FREEZE);

    public static final com.mojang.serialization.Codec<DamageEffects> CODEC = net.minecraft.util.StringRepresentable.fromEnum(DamageEffects::values);
    private final String id;
    private final net.minecraft.sounds.SoundEvent sound;

    DamageEffects(String id, net.minecraft.sounds.SoundEvent sound) {
        this.id = id;
        this.sound = sound;
    }

    public net.minecraft.sounds.SoundEvent sound() {
        return sound;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
