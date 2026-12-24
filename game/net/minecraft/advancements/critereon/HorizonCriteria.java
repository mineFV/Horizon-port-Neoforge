package net.minecraft.advancements.critereon;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.util.function.Predicate;
import net.minecraft.core.HorizonAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.HorizonAsk;
import net.neoforged.neoforge.registries.HorizonRegistries;

/**
 * Not the game's: what a trigger grants when a mod fires it. Horizon keeps the players' criteria, tests each one's `player` itself and grants it, with its advancement's toast, line and rewards
 * (PlayerRef::trigger_criterion); the rest of what a criterion asks for is tested here, on the instance the trigger's own codec makes of it.
 */
public final class HorizonCriteria {
    /**
     * Where a mod fires the triggers of the game's: Horizon takes those (minecraft:...) from nobody, so a package's advancements name both, the game's or this one (src/horizonneo/Advancements.java).
     * An advancement of the game's or of a data pack's hears the game's own events alone.
     */
    private static final String GAMES = "horizon_port:";

    private HorizonCriteria() {}

    static <T extends SimpleCriterionTrigger.SimpleInstance> void trigger(SimpleCriterionTrigger<T> trigger, ServerPlayer player, Predicate<T> predicate) {
        ResourceLocation id = HorizonRegistries.idOf(trigger);
        // Of no registry: no file can name it.
        if (id == null) return;
        fire(player, id.toString(), conditions -> {
            DataResult<T> read = trigger.codec().parse(HorizonAccess.INSTANCE.createSerializationContext(JsonOps.INSTANCE), conditions);
            T instance = read.result().orElse(null);
            if (instance == null) System.err.println("horizon-port-neoforge: a criterion of " + id + " asks for what the mod can't read: " + conditions);
            return instance != null && predicate.test(instance);
        });
    }

    /** Grants the criteria that name a trigger and whose conditions (without `player`, Horizon's to test) pass. */
    static void fire(ServerPlayer player, String trigger, Predicate<JsonObject> test) {
        String open = HorizonAsk.ask("criteria " + player.horizonKey() + " " + trigger);
        if (open == null || open.isEmpty()) return;
        StringBuilder passing = new StringBuilder();
        for (String conditions : open.split("\n")) {
            JsonElement json = JsonParser.parseString(conditions);
            JsonObject asked = json.isJsonObject() ? json.getAsJsonObject() : new JsonObject();
            asked.remove("player");
            if (test.test(asked)) passing.append(passing.isEmpty() ? "" : "\n").append(conditions);
        }
        if (!passing.isEmpty()) HorizonAsk.ask("grant " + player.horizonKey() + " " + trigger + " " + passing);
    }

    /** One of the game's about an item, its criteria asking for it as `item`. */
    static void item(ServerPlayer player, String trigger, ItemStack stack) {
        if (stack.isEmpty()) return;
        HorizonAsk.ask("grantitem " + player.horizonKey() + " " + GAMES + trigger + " item " + stack.save(HorizonAccess.INSTANCE));
    }

    /** One of the game's about an entity, its criteria asking for it as `entity`: conditions of a loot table's, each to be met. */
    static void entity(ServerPlayer player, String trigger, Entity entity) {
        fire(player, GAMES + trigger, conditions -> !conditions.has("entity") || is(conditions.get("entity"), entity));
    }

    /** Whether an entity meets conditions on its kind; any other isn't known here, and isn't met. */
    private static boolean is(JsonElement conditions, Entity entity) {
        if (conditions instanceof JsonArray all) {
            for (JsonElement one : all) {
                JsonObject asked = one.isJsonObject() ? one.getAsJsonObject() : new JsonObject();
                if (!kind(asked, entity)) return false;
            }
            return true;
        }
        return unknown(conditions);
    }

    private static boolean kind(JsonObject asked, Entity entity) {
        for (String key : asked.keySet()) {
            boolean known = switch (key) {
                case "condition" -> asked.get(key).getAsString().equals("minecraft:entity_properties");
                case "entity" -> asked.get(key).getAsString().equals("this");
                case "predicate" -> asked.get(key) instanceof JsonObject predicate && predicate.has("type") && predicate.size() == 1;
                default -> false;
            };
            if (!known) return unknown(asked);
        }
        if (!asked.has("condition") || !asked.has("entity") || !asked.has("predicate")) return unknown(asked);
        EntityTypePredicate type = EntityTypePredicate.CODEC.parse(HorizonAccess.INSTANCE.createSerializationContext(JsonOps.INSTANCE), asked.getAsJsonObject("predicate").get("type")).result().orElse(null);
        return type == null ? unknown(asked) : type.matches(entity.getType());
    }

    private static boolean unknown(JsonElement asked) {
        System.err.println("horizon-port-neoforge: a criterion asks for what isn't known here, and isn't met: " + asked);
        return false;
    }
}
