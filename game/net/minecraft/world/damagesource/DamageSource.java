package net.minecraft.world.damagesource;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's DamageSource: what harms, of which type, by whom and from where (observed, EntityEventProbe). What it says of a death isn't modelled. */
public class DamageSource {
    private final Holder<DamageType> type;
    private final Entity causingEntity;
    private final Entity directEntity;
    private final Vec3 damageSourcePosition;

    public DamageSource(Holder<DamageType> type, Entity directEntity, Entity causingEntity, Vec3 damageSourcePosition) {
        this.type = type;
        this.causingEntity = causingEntity;
        this.directEntity = directEntity;
        this.damageSourcePosition = damageSourcePosition;
    }

    public DamageSource(Holder<DamageType> type, Entity directEntity, Entity causingEntity) {
        this(type, directEntity, causingEntity, null);
    }

    public DamageSource(Holder<DamageType> type, Vec3 damageSourcePosition) {
        this(type, null, null, damageSourcePosition);
    }

    public DamageSource(Holder<DamageType> type, Entity entity) {
        this(type, entity, entity);
    }

    public DamageSource(Holder<DamageType> type) {
        this(type, null, null, null);
    }

    @Override
    public String toString() {
        return "DamageSource (" + type().msgId() + ")";
    }

    public float getFoodExhaustion() {
        return type().exhaustion();
    }

    public boolean isDirect() {
        return causingEntity == directEntity;
    }

    public Entity getDirectEntity() {
        return directEntity;
    }

    public Entity getEntity() {
        return causingEntity;
    }

    public net.minecraft.network.chat.Component getLocalizedDeathMessage(LivingEntity livingEntity) {
        String key = "death.attack." + type().msgId();
        net.minecraft.network.chat.Component dead = livingEntity.getDisplayName();
        Entity by = causingEntity != null ? causingEntity : directEntity;
        if (by == null) {
            LivingEntity last = livingEntity.getKillCredit();
            return last == null ? net.minecraft.network.chat.Component.translatable(key, dead) : net.minecraft.network.chat.Component.translatable(key + ".player", dead, last.getDisplayName());
        }
        net.minecraft.world.item.ItemStack held = causingEntity instanceof LivingEntity living ? living.getMainHandItem() : net.minecraft.world.item.ItemStack.EMPTY;
        return !held.isEmpty() && held.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME) ? net.minecraft.network.chat.Component.translatable(key + ".item", dead, by.getDisplayName(), held.getDisplayName())
                : net.minecraft.network.chat.Component.translatable(key, dead, by.getDisplayName());
    }

    public String getMsgId() {
        return type().msgId();
    }

    public boolean scalesWithDifficulty() {
        return switch (type().scaling()) {
            case NEVER -> false;
            case WHEN_CAUSED_BY_LIVING_NON_PLAYER -> causingEntity instanceof LivingEntity && !(causingEntity instanceof Player);
            case ALWAYS -> true;
        };
    }

    public boolean isCreativePlayer() {
        return getEntity() instanceof Player player && player.getAbilities().instabuild;
    }

    public Vec3 getSourcePosition() {
        if (damageSourcePosition != null) return damageSourcePosition;
        return directEntity != null ? directEntity.position() : null;
    }

    public Vec3 sourcePositionRaw() {
        return damageSourcePosition;
    }

    public boolean is(net.minecraft.tags.TagKey<DamageType> damageTypeKey) {
        return type.is(damageTypeKey);
    }

    public boolean is(net.minecraft.resources.ResourceKey<DamageType> damageTypeKey) {
        return type.is(damageTypeKey);
    }

    /** Not the game's: its type's id, by which Horizon knows it. */
    public String horizonType() {
        return type.unwrapKey().orElseThrow(() -> new UnsupportedOperationException("a damage type of no registry isn't Horizon's (horizon-port-neoforge)")).location().toString();
    }

    public DamageType type() {
        return type.value();
    }

    public Holder<DamageType> typeHolder() {
        return type;
    }
}
