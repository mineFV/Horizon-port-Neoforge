package net.minecraft.world.effect;

/** The stand-in for the game's MobEffect: what kind of effect it is; what it does is Horizon's (observed: essais' explore Slots, probe/EffectProbe). */
public class MobEffect implements net.minecraft.world.flag.FeatureElement, net.neoforged.neoforge.common.extensions.IMobEffectExtension {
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

    /** What it does to one's attributes is Horizon's, as it comes and goes. */
    public void removeAttributeModifiers(net.minecraft.world.entity.ai.attributes.AttributeMap attributeMap) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.effect.MobEffect.removeAttributeModifiers");
    }

    public void addAttributeModifiers(net.minecraft.world.entity.ai.attributes.AttributeMap attributeMap, int amplifier) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.effect.MobEffect.addAttributeModifiers");
    }
}
