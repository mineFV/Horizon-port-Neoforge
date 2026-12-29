package net.minecraft.world.effect;

import java.util.Set;
import net.minecraft.core.Holder;

/** The stand-in for the game's MobEffectInstance: an effect one has: for how long, how strong, how it shows (observed: probe/EffectProbe). */
public class MobEffectInstance implements Comparable<MobEffectInstance> {
    public static final int INFINITE_DURATION = -1;

    /** How strong, how long and how it shows; what it hides, the same. */
    private record Details(int amplifier, int duration, boolean ambient, boolean showParticles, java.util.Optional<Boolean> showIcon, java.util.Optional<Set<net.neoforged.neoforge.common.EffectCure>> cures,
            java.util.Optional<Details> hiddenEffect) {
        static final com.mojang.serialization.MapCodec<Details> MAP_CODEC = com.mojang.serialization.MapCodec.recursive("MobEffectInstance.Details", codec -> com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(
                instance -> instance.group(net.minecraft.util.ExtraCodecs.UNSIGNED_BYTE.optionalFieldOf("amplifier", 0).forGetter(Details::amplifier), com.mojang.serialization.Codec.INT.optionalFieldOf("duration", 0).forGetter(Details::duration),
                        com.mojang.serialization.Codec.BOOL.optionalFieldOf("ambient", false).forGetter(Details::ambient), com.mojang.serialization.Codec.BOOL.optionalFieldOf("show_particles", true).forGetter(Details::showParticles),
                        com.mojang.serialization.Codec.BOOL.optionalFieldOf("show_icon").forGetter(Details::showIcon),
                        net.neoforged.neoforge.common.util.NeoForgeExtraCodecs.setOf(net.neoforged.neoforge.common.EffectCure.CODEC).optionalFieldOf("neoforge:cures").forGetter(Details::cures),
                        codec.optionalFieldOf("hidden_effect").forGetter(Details::hiddenEffect)).apply(instance, Details::new)));
    }

    public static final com.mojang.serialization.Codec<MobEffectInstance> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(
            instance -> instance.group(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf("id").forGetter(MobEffectInstance::getEffect), Details.MAP_CODEC.forGetter(MobEffectInstance::details))
                    .apply(instance, MobEffectInstance::of));

    private Details details() {
        return new Details(amplifier, duration, ambient, visible, java.util.Optional.of(showIcon), java.util.Optional.of(cures), java.util.Optional.ofNullable(hiddenEffect).map(MobEffectInstance::details));
    }

    private static MobEffectInstance of(Holder<MobEffect> effect, Details details) {
        MobEffectInstance made = new MobEffectInstance(effect, details.duration(), details.amplifier(), details.ambient(), details.showParticles(), details.showIcon().orElse(details.showParticles()),
                details.hiddenEffect().map(hidden -> of(effect, hidden)).orElse(null));
        // Observed: one written without them has none.
        made.cures.clear();
        details.cures().ifPresent(made.cures::addAll);
        return made;
    }

    private final Holder<MobEffect> effect;
    private int duration;
    private int amplifier;
    private boolean ambient;
    private boolean visible;
    private boolean showIcon;
    /** A weaker one that lasts longer, which shows once this is over; Horizon tells a mod of none. */
    public MobEffectInstance hiddenEffect;
    private final Set<net.neoforged.neoforge.common.EffectCure> cures;

    /** Another like it, without the one it hides (observed: LoadingProbe). */
    public MobEffectInstance(MobEffectInstance other) {
        this(other.effect, other.duration, other.amplifier, other.ambient, other.visible, other.showIcon);
        cures.clear();
        cures.addAll(other.cures);
    }

    public MobEffectInstance(Holder<MobEffect> effect) {
        this(effect, 0, 0);
    }

    public MobEffectInstance(Holder<MobEffect> effect, int duration) {
        this(effect, duration, 0);
    }

    public MobEffectInstance(Holder<MobEffect> effect, int duration, int amplifier) {
        this(effect, duration, amplifier, false, true);
    }

    public MobEffectInstance(Holder<MobEffect> effect, int duration, int amplifier, boolean ambient, boolean visible) {
        this(effect, duration, amplifier, ambient, visible, visible);
    }

    public MobEffectInstance(Holder<MobEffect> effect, int duration, int amplifier, boolean ambient, boolean visible, boolean showIcon) {
        this(effect, duration, amplifier, ambient, visible, showIcon, null);
    }

    public MobEffectInstance(Holder<MobEffect> effect, int duration, int amplifier, boolean ambient, boolean visible, boolean showIcon, MobEffectInstance hiddenEffect) {
        this.effect = effect;
        this.duration = duration;
        this.amplifier = net.minecraft.util.Mth.clamp(amplifier, 0, 255);
        this.ambient = ambient;
        this.visible = visible;
        this.showIcon = showIcon;
        this.hiddenEffect = hiddenEffect;
        this.cures = HorizonEffects.cures(effect);
    }

    /** How strong, how long and how it shows, that one's. */
    public void setDetailsFrom(MobEffectInstance other) {
        duration = other.duration;
        amplifier = other.amplifier;
        ambient = other.ambient;
        visible = other.visible;
        showIcon = other.showIcon;
    }

    public boolean isInfiniteDuration() {
        return duration == INFINITE_DURATION;
    }

    public Holder<MobEffect> getEffect() {
        return effect;
    }

    public int getDuration() {
        return duration;
    }

    public int getAmplifier() {
        return amplifier;
    }

    public boolean isAmbient() {
        return ambient;
    }

    public boolean isVisible() {
        return visible;
    }

    public boolean showIcon() {
        return showIcon;
    }

    public boolean is(Holder<MobEffect> effect) {
        return this.effect.equals(effect);
    }

    /** A tick less of it and of what it hides; none of one without end. What is left. */
    public int tickDownDuration() {
        if (hiddenEffect != null) hiddenEffect.tickDownDuration();
        if (duration != INFINITE_DURATION && duration != 0) duration--;
        return duration;
    }

    public String getDescriptionId() {
        return effect.value().getDescriptionId();
    }

    /** What takes it off. */
    public Set<net.neoforged.neoforge.common.EffectCure> getCures() {
        return cures;
    }

    /** The order a player's inventory lists them in isn't modelled. */
    @Override
    public int compareTo(MobEffectInstance other) {
        throw new UnsupportedOperationException("the order of effects isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof MobEffectInstance m && duration == m.duration && amplifier == m.amplifier && ambient == m.ambient && visible == m.visible && showIcon == m.showIcon && effect.equals(m.effect);
    }

    @Override
    public int hashCode() {
        int hash = 31 * effect.hashCode() + duration;
        hash = 31 * hash + amplifier;
        hash = 31 * hash + (ambient ? 1 : 0);
        hash = 31 * hash + (visible ? 1 : 0);
        return 31 * hash + (showIcon ? 1 : 0);
    }

    @Override
    public String toString() {
        return getDescriptionId() + (amplifier > 0 ? " x " + (amplifier + 1) : "") + ", Duration: " + (isInfiniteDuration() ? "infinite" : Integer.toString(duration)) + (visible ? "" : ", Particles: false")
                + (showIcon ? "" : ", Show Icon: false");
    }
}
