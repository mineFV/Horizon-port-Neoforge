package net.minecraft.world.effect;

/** The stand-in for the game's MobEffect: what kind of effect it is; what it does is Horizon's (observed: essais' explore Slots, probe/EffectProbe). */
public class MobEffect implements net.minecraft.world.flag.FeatureElement, net.neoforged.neoforge.common.extensions.IMobEffectExtension {
    private net.minecraft.world.flag.FeatureFlagSet requiredFeatures = net.minecraft.world.flag.FeatureFlags.VANILLA_SET;

    public MobEffect requiredFeatures(net.minecraft.world.flag.FeatureFlag... flags) {
        requiredFeatures = net.minecraft.world.flag.FeatureFlags.REGISTRY.subset(flags);
        return this;
    }

    @Override
    public net.minecraft.world.flag.FeatureFlagSet requiredFeatures() {
        return requiredFeatures;
    }

    /** Its holder by its id, among the game's and the mods'. */
    public static final com.mojang.serialization.Codec<net.minecraft.core.Holder<MobEffect>> CODEC = com.mojang.serialization.Codec.lazyInitialized(() -> net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.holderByNameCodec());
    public static final net.minecraft.network.codec.StreamCodec<Object, net.minecraft.core.Holder<MobEffect>> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("MobEffect.STREAM_CODEC");

    private final MobEffectCategory category;
    private final int color;
    private String descriptionId;

    protected MobEffect(MobEffectCategory category, int color) {
        this.category = category;
        this.color = color;
    }

    public MobEffectCategory getCategory() {
        return category;
    }

    public int getColor() {
        return color;
    }

    public boolean isBeneficial() {
        return category == MobEffectCategory.BENEFICIAL;
    }

    /** Whether it is over as it begins: a potion of healing's, of harming's, what feeds. */
    public boolean isInstantenous() {
        return false;
    }

    protected String getOrCreateDescriptionId() {
        if (descriptionId == null) {
            net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getKey(this);
            descriptionId = net.minecraft.Util.makeDescriptionId("effect", id);
        }
        return descriptionId;
    }

    public String getDescriptionId() {
        return getOrCreateDescriptionId();
    }

    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable(getDescriptionId());
    }

    /** What it changes of one's attributes, by how strong it is. */
    private final java.util.Map<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, java.util.function.IntFunction<net.minecraft.world.entity.ai.attributes.AttributeModifier>> attributeModifiers = new java.util.LinkedHashMap<>();

    public MobEffect addAttributeModifier(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, net.minecraft.resources.ResourceLocation id, double amount,
            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation operation) {
        attributeModifiers.put(attribute, amplifier -> new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, amount * (amplifier + 1), operation));
        return this;
    }

    public void createModifiers(int amplifier, java.util.function.BiConsumer<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> output) {
        attributeModifiers.forEach((attribute, template) -> output.accept(attribute, template.apply(amplifier)));
    }

    /** What it does at a tick of its (shouldApplyEffectTickThisTick), one of the mod's own; false: it is over. The game's are Horizon's. */
    public boolean applyEffectTick(net.minecraft.world.entity.LivingEntity livingEntity, int amplifier) {
        return true;
    }

    public void applyInstantenousEffect(net.minecraft.world.entity.Entity source, net.minecraft.world.entity.Entity indirectSource, net.minecraft.world.entity.LivingEntity livingEntity, int amplifier, double health) {
        applyEffectTick(livingEntity, amplifier);
    }

    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return false;
    }

    public void onEffectStarted(net.minecraft.world.entity.LivingEntity livingEntity, int amplifier) {}

    /** With the sound it was given (withSoundOnAdded). */
    public void onEffectAdded(net.minecraft.world.entity.LivingEntity livingEntity, int amplifier) {
        if (soundOnAdded != null) livingEntity.level().playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), soundOnAdded, livingEntity.getSoundSource(), 1.0F, 1.0F);
    }

    public void onMobRemoved(net.minecraft.world.entity.LivingEntity livingEntity, int amplifier, net.minecraft.world.entity.Entity.RemovalReason reason) {}

    public void onMobHurt(net.minecraft.world.entity.LivingEntity livingEntity, int amplifier, net.minecraft.world.damagesource.DamageSource damageSource, float amount) {}

    private net.minecraft.sounds.SoundEvent soundOnAdded;
    private int blendDurationTicks;

    public MobEffect withSoundOnAdded(net.minecraft.sounds.SoundEvent sound) {
        soundOnAdded = sound;
        return this;
    }

    public int getBlendDurationTicks() {
        return blendDurationTicks;
    }

    public MobEffect setBlendDuration(int blendDuration) {
        blendDurationTicks = blendDuration;
        return this;
    }

    /** What it does to one's attributes is Horizon's, as it comes and goes: one the mod changed goes back to it as another (HorizonEffects.horizonGivesBack). */
    public void removeAttributeModifiers(net.minecraft.world.entity.ai.attributes.AttributeMap attributeMap) {}

    /** As removeAttributeModifiers. */
    public void addAttributeModifiers(net.minecraft.world.entity.ai.attributes.AttributeMap attributeMap, int amplifier) {}
}
