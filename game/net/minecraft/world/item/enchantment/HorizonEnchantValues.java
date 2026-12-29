package net.minecraft.world.item.enchantment;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Not the game's: what enchantments make of a number (how hard an arrow hits, how far a bow spreads), from their data's effects, after Horizon's enchant.rs (MIT: `modify_value`, `condition`, `level_value`,
 * `apply_value_effect`). A condition or an effect of a kind that isn't here refuses, rather than count for nothing.
 */
final class HorizonEnchantValues {
    private HorizonEnchantValues() {}

    /** Who and what is about: the one enchanted or struck ("this"), who strikes, what strikes, by which harm; the item asked of; the dice. */
    record About(Entity self, DamageSource source, ItemStack tool, RandomSource random) {}

    static float modify(ItemStack stack, String effect, About about, float value) {
        for (Holder<Enchantment> one : stack.getAllEnchantments(HorizonEnchantments.REGISTRY.asLookup()).keySet()) value = modify(one.value(), stack.getEnchantmentLevel(one), effect, about, value);
        return value;
    }

    private static JsonArray effects(Enchantment enchantment, String effect) {
        JsonObject said = ((HorizonEnchantments.Effects) enchantment.effects()).horizonSaid();
        if (!said.has(effect)) return new JsonArray();
        // Some are one alone.
        if (said.get(effect).isJsonArray()) return said.getAsJsonArray(effect);
        JsonArray one = new JsonArray();
        one.add(said.get(effect));
        return one;
    }

    static float modify(Enchantment enchantment, int level, String effect, About about, float value) {
        for (JsonElement e : effects(enchantment, effect)) {
            JsonObject one = e.getAsJsonObject();
            // One without conditions is the effect itself.
            JsonObject does = one.has("effect") ? one.getAsJsonObject("effect") : one;
            if (one.has("requirements") && !holds(one.get("requirements"), level, about)) continue;
            value = apply(does, level, about.random(), value);
        }
        return value;
    }

    /** What it does to what is there rather than to a number (`projectile_spawned`, `post_attack`): each whose conditions hold, by its own data. */
    static void each(ItemStack stack, String effect, About about, java.util.function.BiConsumer<JsonObject, Integer> does) {
        for (Holder<Enchantment> one : stack.getAllEnchantments(HorizonEnchantments.REGISTRY.asLookup()).keySet()) {
            int level = stack.getEnchantmentLevel(one);
            for (JsonElement e : effects(one.value(), effect)) if (!e.getAsJsonObject().has("requirements") || holds(e.getAsJsonObject().get("requirements"), level, about)) does.accept(e.getAsJsonObject(), level);
        }
    }

    static float number(JsonElement of, int level) {
        if (of.isJsonPrimitive()) return of.getAsFloat();
        JsonObject o = of.getAsJsonObject();
        String type = o.has("type") ? o.get("type").getAsString() : "minecraft:constant";
        return switch (type) {
            case "minecraft:linear" -> o.get("base").getAsFloat() + o.get("per_level_above_first").getAsFloat() * (level - 1);
            case "minecraft:levels_squared" -> level * level + o.get("added").getAsFloat();
            case "minecraft:clamped" -> Mth.clamp(number(o.get("value"), level), o.get("min").getAsFloat(), o.get("max").getAsFloat());
            case "minecraft:fraction" -> {
                float under = number(o.get("denominator"), level);
                yield under == 0.0F ? 0.0F : number(o.get("numerator"), level) / under;
            }
            case "minecraft:lookup" -> {
                JsonArray values = o.getAsJsonArray("values");
                yield level <= values.size() ? values.get(level - 1).getAsFloat() : number(o.get("fallback"), level);
            }
            case "minecraft:constant" -> o.get("value").getAsFloat();
            default -> throw new UnsupportedOperationException("a number of an enchantment's by " + type + " isn't modelled (horizon-port-neoforge)");
        };
    }

    private static float apply(JsonObject effect, int level, RandomSource random, float value) {
        String type = effect.get("type").getAsString();
        switch (type) {
            case "minecraft:add":
                return value + number(effect.get("value"), level);
            case "minecraft:multiply":
                return value * number(effect.get("factor"), level);
            case "minecraft:set":
                return number(effect.get("value"), level);
            case "minecraft:remove_binomial":
                float chance = number(effect.get("chance"), level);
                if (value > 128.0F && value * chance >= 20.0F && value * (1.0F - chance) >= 20.0F) throw new UnsupportedOperationException("so many thrown at once isn't modelled (horizon-port-neoforge)");
                int gone = 0;
                for (int i = 0; i < value; i++) if (random.nextFloat() < chance) gone++;
                return value - gone;
            case "minecraft:all_of":
                for (JsonElement one : effect.getAsJsonArray("effects")) value = apply(one.getAsJsonObject(), level, random, value);
                return value;
            default:
                throw new UnsupportedOperationException("an enchantment's effect on a number by " + type + " isn't modelled (horizon-port-neoforge)");
        }
    }

    /** Whether its conditions hold: those the game's own enchantments have. */
    private static boolean holds(JsonElement of, int level, About about) {
        if (of.isJsonArray()) {
            for (JsonElement one : of.getAsJsonArray()) if (!holds(one, level, about)) return false;
            return true;
        }
        JsonObject c = of.getAsJsonObject();
        String type = (c.has("type") ? c.get("type") : c.get("condition")).getAsString();
        switch (type) {
            case "minecraft:inverted":
                return !holds(c.get("term"), level, about);
            case "minecraft:all_of":
                for (JsonElement one : c.getAsJsonArray("terms")) if (!holds(one, level, about)) return false;
                return true;
            case "minecraft:any_of":
                for (JsonElement one : c.getAsJsonArray("terms")) if (holds(one, level, about)) return true;
                return false;
            case "minecraft:match_tool":
                if (about.tool() == null) return false;
                JsonObject asked = c.getAsJsonObject("predicate");
                for (String key : asked.keySet()) if (!key.equals("items")) throw unknown("an item's " + key);
                return !asked.has("items") || among(asked.get("items"), Registries.ITEM, about.tool().getItemHolder());
            case "minecraft:damage_source_properties":
                return source(c.getAsJsonObject("predicate"), about.source());
            case "minecraft:entity_properties":
                String who = c.has("entity") ? c.get("entity").getAsString() : "this";
                Entity one = switch (who) {
                    case "this" -> about.self();
                    case "attacker" -> about.source() == null ? null : about.source().getEntity();
                    case "direct_attacker" -> about.source() == null ? null : about.source().getDirectEntity();
                    default -> throw unknown("the entity " + who);
                };
                return entity(c.getAsJsonObject("predicate"), one);
            case "minecraft:random_chance":
                JsonElement chance = c.get("chance");
                float of1 = chance.isJsonObject() && chance.getAsJsonObject().has("type") && chance.getAsJsonObject().get("type").getAsString().equals("minecraft:enchantment_level")
                        ? number(chance.getAsJsonObject().get("amount"), level) : number(chance, level);
                return about.random().nextFloat() < of1;
            default:
                throw unknown(type);
        }
    }

    private static UnsupportedOperationException unknown(String what) {
        return new UnsupportedOperationException("an enchantment that depends on " + what + " isn't modelled (horizon-port-neoforge)");
    }

    /** Whether it is one of those: a tag's, one, or several. */
    private static <T> boolean among(JsonElement named, net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> registry, Holder<T> one) {
        if (named.isJsonArray()) {
            for (JsonElement each : named.getAsJsonArray()) if (among(each, registry, one)) return true;
            return false;
        }
        String id = named.getAsString();
        return id.startsWith("#") ? one.is(TagKey.create(registry, ResourceLocation.parse(id.substring(1)))) : one.is(ResourceLocation.parse(id));
    }

    private static boolean source(JsonObject asked, DamageSource source) {
        if (source == null) return false;
        for (String key : asked.keySet()) {
            switch (key) {
                case "is_direct":
                    if (asked.get(key).getAsBoolean() != source.isDirect()) return false;
                    break;
                case "tags":
                    for (JsonElement t : asked.getAsJsonArray(key)) {
                        JsonObject tag = t.getAsJsonObject();
                        if (source.is(TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse(tag.get("id").getAsString().replace("#", "")))) != tag.get("expected").getAsBoolean()) return false;
                    }
                    break;
                default:
                    throw unknown("a harm's " + key);
            }
        }
        return true;
    }

    private static boolean entity(JsonObject asked, Entity one) {
        if (one == null) return false;
        for (String key : asked.keySet()) {
            JsonElement of = asked.get(key);
            switch (key.replace("minecraft:", "")) {
                case "type", "entity_type":
                    if (!among(of, Registries.ENTITY_TYPE, BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(one.getType()))) return false;
                    break;
                case "flags":
                    for (String flag : of.getAsJsonObject().keySet()) {
                        boolean is = switch (flag) {
                            case "is_on_fire" -> one.isOnFire();
                            case "is_sneaking" -> one.isCrouching();
                            case "is_sprinting" -> one.isSprinting();
                            case "is_swimming" -> one.isSwimming();
                            case "is_baby" -> one instanceof LivingEntity living && living.isBaby();
                            case "is_on_ground" -> one.onGround();
                            case "is_flying" -> one instanceof LivingEntity living && (living.isFallFlying() || living instanceof net.minecraft.world.entity.player.Player player && player.getAbilities().flying);
                            default -> throw unknown("an entity's " + flag);
                        };
                        if (is != of.getAsJsonObject().get(flag).getAsBoolean()) return false;
                    }
                    break;
                default:
                    throw unknown("an entity's " + key);
            }
        }
        return true;
    }
}
