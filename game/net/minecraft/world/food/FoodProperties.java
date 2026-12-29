package net.minecraft.world.food;

/** The stand-in for the game's FoodProperties: what a stack is as food, its values given (HorizonFoods; observed: FoodProbe). */
public record FoodProperties(int nutrition, float saturation, boolean canAlwaysEat, float eatSeconds, java.util.Optional<net.minecraft.world.item.ItemStack> usingConvertsTo, java.util.List<FoodProperties.PossibleEffect> effects) {
    /** As 1.21.1's data say it (observed: LoadingProbe); 26.3 has how long it takes and what it does apart (HorizonFoods). */
    public static final com.mojang.serialization.Codec<FoodProperties> DIRECT_CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
            net.minecraft.util.ExtraCodecs.NON_NEGATIVE_INT.fieldOf("nutrition").forGetter(FoodProperties::nutrition), com.mojang.serialization.Codec.FLOAT.fieldOf("saturation").forGetter(FoodProperties::saturation),
            com.mojang.serialization.Codec.BOOL.optionalFieldOf("can_always_eat", false).forGetter(FoodProperties::canAlwaysEat), net.minecraft.util.ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("eat_seconds", 1.6F).forGetter(FoodProperties::eatSeconds),
            net.minecraft.world.item.ItemStack.SINGLE_ITEM_CODEC.optionalFieldOf("using_converts_to").forGetter(FoodProperties::usingConvertsTo),
            PossibleEffect.CODEC.listOf().optionalFieldOf("effects", java.util.List.of()).forGetter(FoodProperties::effects)).apply(i, FoodProperties::new));

    /** The stand-in for FoodProperties.PossibleEffect: what eating it may do, and how likely. */
    public record PossibleEffect(java.util.function.Supplier<net.minecraft.world.effect.MobEffectInstance> effectSupplier, float probability) {
        public static final com.mojang.serialization.Codec<PossibleEffect> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
                net.minecraft.world.effect.MobEffectInstance.CODEC.fieldOf("effect").forGetter(PossibleEffect::effect),
                com.mojang.serialization.Codec.floatRange(0.0F, 1.0F).optionalFieldOf("probability", 1.0F).forGetter(PossibleEffect::probability)).apply(i, (effect, probability) -> new PossibleEffect(() -> effect, probability)));

        /** A new one each time. */
        public net.minecraft.world.effect.MobEffectInstance effect() {
            return new net.minecraft.world.effect.MobEffectInstance(effectSupplier.get());
        }
    }

    /** Observed: twenty ticks a second, cut to a whole one. */
    public int eatDurationTicks() {
        return (int) (eatSeconds * 20.0F);
    }

    /** The stand-in for FoodProperties.Builder: what a mod's food is made with (observed: LoadingProbe). */
    public static class Builder {
        private int nutrition;
        private float saturationModifier;
        private boolean canAlwaysEat;
        private float eatSeconds = 1.6F;
        private java.util.Optional<net.minecraft.world.item.ItemStack> usingConvertsTo = java.util.Optional.empty();
        private final java.util.List<PossibleEffect> effects = new java.util.ArrayList<>();

        public Builder nutrition(int nutrition) {
            this.nutrition = nutrition;
            return this;
        }

        public Builder saturationModifier(float saturationModifier) {
            this.saturationModifier = saturationModifier;
            return this;
        }

        public Builder alwaysEdible() {
            this.canAlwaysEat = true;
            return this;
        }

        public Builder fast() {
            this.eatSeconds = 0.8F;
            return this;
        }

        public Builder effect(net.minecraft.world.effect.MobEffectInstance effect, float probability) {
            return effect(() -> effect, probability);
        }

        /** NeoForge's. */
        public Builder effect(java.util.function.Supplier<net.minecraft.world.effect.MobEffectInstance> effectIn, float probability) {
            effects.add(new PossibleEffect(effectIn, probability));
            return this;
        }

        public Builder usingConvertsTo(net.minecraft.world.level.ItemLike item) {
            this.usingConvertsTo = java.util.Optional.of(new net.minecraft.world.item.ItemStack(item));
            return this;
        }

        public FoodProperties build() {
            return new FoodProperties(nutrition, (float) nutrition * saturationModifier * 2.0F, canAlwaysEat, eatSeconds, usingConvertsTo, java.util.List.copyOf(effects));
        }
    }
}
