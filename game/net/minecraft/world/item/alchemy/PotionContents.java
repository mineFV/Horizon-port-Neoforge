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

    public void forEachEffect(java.util.function.Consumer<MobEffectInstance> action) {
        if (potion.isPresent()) for (MobEffectInstance effect : potion.get().value().getEffects()) action.accept(new MobEffectInstance(effect));
        for (MobEffectInstance effect : customEffects) action.accept(new MobEffectInstance(effect));
    }

    public PotionContents withPotion(Holder<Potion> potion) {
        return new PotionContents(Optional.of(potion), customColor, customEffects);
    }

    public PotionContents withEffectAdded(MobEffectInstance effect) {
        List<MobEffectInstance> all = new ArrayList<>(customEffects);
        all.add(effect);
        return new PotionContents(potion, customColor, List.copyOf(all));
    }

    public static net.minecraft.world.item.ItemStack createItemStack(net.minecraft.world.item.Item item, Holder<Potion> potion) {
        net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(item);
        stack.set(net.minecraft.core.component.DataComponents.POTION_CONTENTS, new PotionContents(potion));
        return stack;
    }

    /** What water is coloured. */
    private static final int WATER = 0xFF385DC6;

    public int getColor() {
        return customColor.isPresent() ? customColor.get() : getColor(getAllEffects());
    }

    public static int getColor(Holder<Potion> potion) {
        return getColor(potion.value().getEffects());
    }

    public static int getColor(Iterable<MobEffectInstance> effects) {
        return getColorOptional(effects).orElse(WATER);
    }

    /** The mean of those that show, each as many times as it is strong. */
    public static java.util.OptionalInt getColorOptional(Iterable<MobEffectInstance> effects) {
        int red = 0, green = 0, blue = 0, parts = 0;
        for (MobEffectInstance effect : effects) {
            if (!effect.isVisible()) continue;
            int color = effect.getEffect().value().getColor(), times = effect.getAmplifier() + 1;
            red += times * net.minecraft.util.FastColor.ARGB32.red(color);
            green += times * net.minecraft.util.FastColor.ARGB32.green(color);
            blue += times * net.minecraft.util.FastColor.ARGB32.blue(color);
            parts += times;
        }
        return parts == 0 ? java.util.OptionalInt.empty() : java.util.OptionalInt.of(net.minecraft.util.FastColor.ARGB32.color(red / parts, green / parts, blue / parts));
    }

    public void addPotionTooltip(java.util.function.Consumer<net.minecraft.network.chat.Component> tooltipAdder, float durationFactor, float ticksPerSecond) {
        addPotionTooltip(getAllEffects(), tooltipAdder, durationFactor, ticksPerSecond);
    }

    /** Each effect, how strong and how long; then what they change of whoever drinks it. */
    public static void addPotionTooltip(Iterable<MobEffectInstance> effects, java.util.function.Consumer<net.minecraft.network.chat.Component> tooltipAdder, float durationFactor, float ticksPerSecond) {
        List<net.minecraft.network.chat.Component> changes = new ArrayList<>();
        boolean none = true;
        for (MobEffectInstance effect : effects) {
            none = false;
            net.minecraft.network.chat.MutableComponent text = net.minecraft.network.chat.Component.translatable(effect.getDescriptionId());
            net.minecraft.world.effect.MobEffect kind = effect.getEffect().value();
            kind.createModifiers(effect.getAmplifier(), (attribute, change) -> changes.add(attribute.value().toComponent(change, net.minecraft.world.item.TooltipFlag.NORMAL)));
            if (effect.getAmplifier() > 0) text = net.minecraft.network.chat.Component.translatable("potion.withAmplifier", text, net.minecraft.network.chat.Component.translatable("potion.potency." + effect.getAmplifier()));
            if (effect.isInfiniteDuration() || effect.getDuration() > 20) text = net.minecraft.network.chat.Component.translatable("potion.withDuration", text, net.minecraft.world.effect.MobEffectUtil.formatDuration(effect, durationFactor, ticksPerSecond));
            tooltipAdder.accept(text.withStyle(kind.getCategory().getTooltipFormatting()));
        }
        if (none) tooltipAdder.accept(net.minecraft.network.chat.Component.translatable("effect.none").withStyle(net.minecraft.ChatFormatting.GRAY));
        if (changes.isEmpty()) return;
        tooltipAdder.accept(net.minecraft.network.chat.CommonComponents.EMPTY);
        tooltipAdder.accept(net.minecraft.network.chat.Component.translatable("potion.whenDrank").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
        changes.forEach(tooltipAdder);
    }

    public boolean hasEffects() {
        return getAllEffects().iterator().hasNext();
    }
}
