package net.minecraft.network.protocol.game;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

/** The stand-in for the game's ClientboundUpdateMobEffectPacket: an effect an entity has, which Horizon tells its clients itself. */
public class ClientboundUpdateMobEffectPacket implements net.minecraft.network.protocol.Packet<ClientGamePacketListener> {
    private final int entityId;
    private final MobEffectInstance effect;
    private final boolean blend;

    public ClientboundUpdateMobEffectPacket(int entityId, MobEffectInstance effect, boolean blend) {
        this.entityId = entityId;
        this.effect = effect;
        this.blend = blend;
    }

    public int getEntityId() {
        return entityId;
    }

    public Holder<MobEffect> getEffect() {
        return effect.getEffect();
    }

    public int getEffectAmplifier() {
        return effect.getAmplifier();
    }

    public int getEffectDurationTicks() {
        return effect.getDuration();
    }

    public boolean shouldBlend() {
        return blend;
    }
}
