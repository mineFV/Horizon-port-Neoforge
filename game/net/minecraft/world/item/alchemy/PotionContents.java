package net.minecraft.world.item.alchemy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;

/** The stand-in for the game's PotionContents: the potion in a bottle, its colour, and what was put in it besides (observed: essais' explore Potions, probe/EffectProbe). */
public record PotionContents(Optional<Holder<Potion>> potion, Optional<Integer> customColor, List<MobEffectInstance> customEffects) {
    public static final PotionContents EMPTY = new PotionContents(Optional.empty(), Optional.empty(), List.of());
    private static final Codec<PotionContents> FULL = RecordCodecBuilder.create(instance -> instance.group(BuiltInRegistries.POTION.holderByNameCodec().optionalFieldOf("potion").forGetter(PotionContents::potion),
            Codec.INT.optionalFieldOf("custom_color").forGetter(PotionContents::customColor),
            MobEffectInstance.CODEC.listOf().optionalFieldOf("custom_effects", List.of()).forGetter(PotionContents::customEffects)).apply(instance, PotionContents::new));
    /** Whole, or the potion's name alone. */
    public static final Codec<PotionContents> CODEC = Codec.withAlternative(FULL, BuiltInRegistries.POTION.holderByNameCodec(), PotionContents::new);

    public PotionContents(Holder<Potion> potion) {
        this(Optional.of(potion), Optional.empty(), List.of());
    }

    public boolean is(Holder<Potion> potion) {
        return this.potion.isPresent() && this.potion.get().is(potion) && customEffects.isEmpty();
    }

    /** The potion's first. */
    public Iterable<MobEffectInstance> getAllEffects() {
        if (potion.isEmpty()) return customEffects;
        if (customEffects.isEmpty()) return potion.get().value().getEffects();
        List<MobEffectInstance> all = new ArrayList<>(potion.get().value().getEffects());
        all.addAll(customEffects);
        return all;
    }

    public boolean hasEffects() {
        return getAllEffects().iterator().hasNext();
    }
}
