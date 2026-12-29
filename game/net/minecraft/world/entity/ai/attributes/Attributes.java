package net.minecraft.world.entity.ai.attributes;

/** The stand-in for the game's Attributes: the game's attributes, in its registry's order, with their ids and values (observed in a server, `standins --horizon-src`). */
public class Attributes {
    public static final net.minecraft.core.Holder<Attribute> ARMOR = game("generic.armor", new RangedAttribute("attribute.name.generic.armor", 0.0, 0.0, 30.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> ARMOR_TOUGHNESS = game("generic.armor_toughness", new RangedAttribute("attribute.name.generic.armor_toughness", 0.0, 0.0, 20.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> ATTACK_DAMAGE = game("generic.attack_damage", new RangedAttribute("attribute.name.generic.attack_damage", 2.0, 0.0, 2048.0));
    public static final net.minecraft.core.Holder<Attribute> ATTACK_KNOCKBACK = game("generic.attack_knockback", new RangedAttribute("attribute.name.generic.attack_knockback", 0.0, 0.0, 5.0));
    public static final net.minecraft.core.Holder<Attribute> ATTACK_SPEED = game("generic.attack_speed", new RangedAttribute("attribute.name.generic.attack_speed", 4.0, 0.0, 1024.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> BLOCK_BREAK_SPEED = game("player.block_break_speed", new RangedAttribute("attribute.name.player.block_break_speed", 1.0, 0.0, 1024.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> BLOCK_INTERACTION_RANGE = game("player.block_interaction_range", new RangedAttribute("attribute.name.player.block_interaction_range", 4.5, 0.0, 64.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> BURNING_TIME = game("generic.burning_time", new RangedAttribute("attribute.name.generic.burning_time", 1.0, 0.0, 1024.0).setSyncable(true).setSentiment(Attribute.Sentiment.NEGATIVE));
    public static final net.minecraft.core.Holder<Attribute> EXPLOSION_KNOCKBACK_RESISTANCE = game("generic.explosion_knockback_resistance", new RangedAttribute("attribute.name.generic.explosion_knockback_resistance", 0.0, 0.0, 1.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> ENTITY_INTERACTION_RANGE = game("player.entity_interaction_range", new RangedAttribute("attribute.name.player.entity_interaction_range", 3.0, 0.0, 64.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> FALL_DAMAGE_MULTIPLIER = game("generic.fall_damage_multiplier", new RangedAttribute("attribute.name.generic.fall_damage_multiplier", 1.0, 0.0, 100.0).setSyncable(true).setSentiment(Attribute.Sentiment.NEGATIVE));
    public static final net.minecraft.core.Holder<Attribute> FLYING_SPEED = game("generic.flying_speed", new RangedAttribute("attribute.name.generic.flying_speed", 0.4, 0.0, 1024.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> FOLLOW_RANGE = game("generic.follow_range", new RangedAttribute("attribute.name.generic.follow_range", 32.0, 0.0, 2048.0));
    public static final net.minecraft.core.Holder<Attribute> GRAVITY = game("generic.gravity", new RangedAttribute("attribute.name.generic.gravity", 0.08, -1.0, 1.0).setSyncable(true).setSentiment(Attribute.Sentiment.NEUTRAL));
    public static final net.minecraft.core.Holder<Attribute> JUMP_STRENGTH = game("generic.jump_strength", new RangedAttribute("attribute.name.generic.jump_strength", 0.42F, 0.0, 32.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> KNOCKBACK_RESISTANCE = game("generic.knockback_resistance", new net.neoforged.neoforge.common.PercentageAttribute("attribute.name.generic.knockback_resistance", 0.0, 0.0, 1.0));
    public static final net.minecraft.core.Holder<Attribute> LUCK = game("generic.luck", new RangedAttribute("attribute.name.generic.luck", 0.0, -1024.0, 1024.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> MAX_ABSORPTION = game("generic.max_absorption", new RangedAttribute("attribute.name.generic.max_absorption", 0.0, 0.0, 2048.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> MAX_HEALTH = game("generic.max_health", new RangedAttribute("attribute.name.generic.max_health", 20.0, 1.0, 1024.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> MINING_EFFICIENCY = game("player.mining_efficiency", new RangedAttribute("attribute.name.player.mining_efficiency", 0.0, 0.0, 1024.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> MOVEMENT_EFFICIENCY = game("generic.movement_efficiency", new RangedAttribute("attribute.name.generic.movement_efficiency", 0.0, 0.0, 1.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> MOVEMENT_SPEED = game("generic.movement_speed", new net.neoforged.neoforge.common.PercentageAttribute("attribute.name.generic.movement_speed", 0.7, 0.0, 1024.0, 1000.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> OXYGEN_BONUS = game("generic.oxygen_bonus", new RangedAttribute("attribute.name.generic.oxygen_bonus", 0.0, 0.0, 1024.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> SAFE_FALL_DISTANCE = game("generic.safe_fall_distance", new RangedAttribute("attribute.name.generic.safe_fall_distance", 3.0, -1024.0, 1024.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> SCALE = game("generic.scale", new RangedAttribute("attribute.name.generic.scale", 1.0, 0.0625, 16.0).setSyncable(true).setSentiment(Attribute.Sentiment.NEUTRAL));
    public static final net.minecraft.core.Holder<Attribute> SNEAKING_SPEED = game("player.sneaking_speed", new RangedAttribute("attribute.name.player.sneaking_speed", 0.3, 0.0, 1.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> SPAWN_REINFORCEMENTS_CHANCE = game("zombie.spawn_reinforcements", new RangedAttribute("attribute.name.zombie.spawn_reinforcements", 0.0, 0.0, 1.0));
    public static final net.minecraft.core.Holder<Attribute> STEP_HEIGHT = game("generic.step_height", new RangedAttribute("attribute.name.generic.step_height", 0.6, 0.0, 10.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> SUBMERGED_MINING_SPEED = game("player.submerged_mining_speed", new RangedAttribute("attribute.name.player.submerged_mining_speed", 0.2, 0.0, 20.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> SWEEPING_DAMAGE_RATIO = game("player.sweeping_damage_ratio", new RangedAttribute("attribute.name.player.sweeping_damage_ratio", 0.0, 0.0, 1.0).setSyncable(true));
    public static final net.minecraft.core.Holder<Attribute> WATER_MOVEMENT_EFFICIENCY = game("generic.water_movement_efficiency", new RangedAttribute("attribute.name.generic.water_movement_efficiency", 0.0, 0.0, 1.0).setSyncable(true));

    public Attributes() {}

    @SuppressWarnings("unchecked")
    /** Not the game's: one of its own by its id, or of NeoForge's three; null for none. */
    public static Attribute horizonOf(net.minecraft.resources.ResourceLocation id) {
        for (net.minecraft.core.Holder<Attribute> one : java.util.List.of(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED, net.neoforged.neoforge.common.NeoForgeMod.NAMETAG_DISTANCE, net.neoforged.neoforge.common.NeoForgeMod.CREATIVE_FLIGHT)) {
            if (one.is(id)) return one.value();
        }
        return (Attribute) net.neoforged.neoforge.registries.HorizonRegistries.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ATTRIBUTE, id));
    }

    private static net.minecraft.core.Holder<Attribute> game(String name, Attribute attribute) {
        return (net.minecraft.core.Holder<Attribute>) (Object) net.neoforged.neoforge.registries.HorizonRegistries.bind(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.ATTRIBUTE, net.minecraft.resources.ResourceLocation.withDefaultNamespace(name)), (Object) attribute);
    }
}
