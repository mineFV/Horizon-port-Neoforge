package net.minecraft.world.item.alchemy;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's Potions: its potions' holders (observed: probe/ConstantProbe). */
public class Potions {
    public static final Holder<Potion> WATER = named("water");
    public static final Holder<Potion> MUNDANE = named("mundane");
    public static final Holder<Potion> THICK = named("thick");
    public static final Holder<Potion> AWKWARD = named("awkward");
    public static final Holder<Potion> NIGHT_VISION = named("night_vision");
    public static final Holder<Potion> LONG_NIGHT_VISION = named("long_night_vision");
    public static final Holder<Potion> INVISIBILITY = named("invisibility");
    public static final Holder<Potion> LONG_INVISIBILITY = named("long_invisibility");
    public static final Holder<Potion> LEAPING = named("leaping");
    public static final Holder<Potion> LONG_LEAPING = named("long_leaping");
    public static final Holder<Potion> STRONG_LEAPING = named("strong_leaping");
    public static final Holder<Potion> FIRE_RESISTANCE = named("fire_resistance");
    public static final Holder<Potion> LONG_FIRE_RESISTANCE = named("long_fire_resistance");
    public static final Holder<Potion> SWIFTNESS = named("swiftness");
    public static final Holder<Potion> LONG_SWIFTNESS = named("long_swiftness");
    public static final Holder<Potion> STRONG_SWIFTNESS = named("strong_swiftness");
    public static final Holder<Potion> SLOWNESS = named("slowness");
    public static final Holder<Potion> LONG_SLOWNESS = named("long_slowness");
    public static final Holder<Potion> STRONG_SLOWNESS = named("strong_slowness");
    public static final Holder<Potion> TURTLE_MASTER = named("turtle_master");
    public static final Holder<Potion> LONG_TURTLE_MASTER = named("long_turtle_master");
    public static final Holder<Potion> STRONG_TURTLE_MASTER = named("strong_turtle_master");
    public static final Holder<Potion> WATER_BREATHING = named("water_breathing");
    public static final Holder<Potion> LONG_WATER_BREATHING = named("long_water_breathing");
    public static final Holder<Potion> HEALING = named("healing");
    public static final Holder<Potion> STRONG_HEALING = named("strong_healing");
    public static final Holder<Potion> HARMING = named("harming");
    public static final Holder<Potion> STRONG_HARMING = named("strong_harming");
    public static final Holder<Potion> POISON = named("poison");
    public static final Holder<Potion> LONG_POISON = named("long_poison");
    public static final Holder<Potion> STRONG_POISON = named("strong_poison");
    public static final Holder<Potion> REGENERATION = named("regeneration");
    public static final Holder<Potion> LONG_REGENERATION = named("long_regeneration");
    public static final Holder<Potion> STRONG_REGENERATION = named("strong_regeneration");
    public static final Holder<Potion> STRENGTH = named("strength");
    public static final Holder<Potion> LONG_STRENGTH = named("long_strength");
    public static final Holder<Potion> STRONG_STRENGTH = named("strong_strength");
    public static final Holder<Potion> WEAKNESS = named("weakness");
    public static final Holder<Potion> LONG_WEAKNESS = named("long_weakness");
    public static final Holder<Potion> LUCK = named("luck");
    public static final Holder<Potion> SLOW_FALLING = named("slow_falling");
    public static final Holder<Potion> LONG_SLOW_FALLING = named("long_slow_falling");
    public static final Holder<Potion> WIND_CHARGED = named("wind_charged");
    public static final Holder<Potion> WEAVING = named("weaving");
    public static final Holder<Potion> OOZING = named("oozing");
    public static final Holder<Potion> INFESTED = named("infested");

    public Potions() {}

    private static Holder<Potion> named(String id) {
        return BuiltInRegistries.POTION.getHolder(ResourceLocation.withDefaultNamespace(id)).orElseThrow();
    }
}
