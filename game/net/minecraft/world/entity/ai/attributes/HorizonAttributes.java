package net.minecraft.world.entity.ai.attributes;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

/** Not the game's: its attributes by the names Minecraft 26.3 gives them: 1.21.1's without its first part (generic., player., zombie.). */
public final class HorizonAttributes {
    private HorizonAttributes() {}

    private static java.util.Map<String, Holder<Attribute>> known;

    public static String name(Holder<Attribute> attribute) {
        ResourceLocation id = attribute.unwrapKey().orElseThrow().location();
        String path = id.getNamespace().equals("minecraft") ? id.getPath().substring(id.getPath().indexOf('.') + 1) : id.getPath();
        return id.getNamespace() + ":" + path;
    }

    /** The one of that name among those modelled; null for another. */
    public static synchronized Holder<Attribute> named(String name) {
        if (known == null) {
            known = new java.util.HashMap<>();
            for (Holder<Attribute> a : java.util.List.of(Attributes.ATTACK_DAMAGE, Attributes.ATTACK_SPEED, Attributes.BLOCK_INTERACTION_RANGE, Attributes.BURNING_TIME, Attributes.FALL_DAMAGE_MULTIPLIER,
                    Attributes.MAX_HEALTH, Attributes.MOVEMENT_EFFICIENCY, Attributes.MOVEMENT_SPEED, Attributes.SAFE_FALL_DISTANCE, Attributes.SNEAKING_SPEED, Attributes.STEP_HEIGHT,
                    Attributes.SUBMERGED_MINING_SPEED, Attributes.WATER_MOVEMENT_EFFICIENCY, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, Attributes.ATTACK_KNOCKBACK, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE,
                    Attributes.FOLLOW_RANGE, Attributes.GRAVITY, Attributes.JUMP_STRENGTH, Attributes.KNOCKBACK_RESISTANCE, Attributes.MAX_ABSORPTION, Attributes.OXYGEN_BONUS, Attributes.MINING_EFFICIENCY,
                    Attributes.SWEEPING_DAMAGE_RATIO, Attributes.SCALE, Attributes.BLOCK_BREAK_SPEED, Attributes.ENTITY_INTERACTION_RANGE, Attributes.FLYING_SPEED, Attributes.LUCK,
                    Attributes.SPAWN_REINFORCEMENTS_CHANCE)) known.put(name(a), a);
        }
        return known.get(name);
    }
}
