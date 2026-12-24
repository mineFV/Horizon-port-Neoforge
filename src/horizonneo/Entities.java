package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The entity types of the mod's own, as NeoForge registered them (`dump`'s machines file, since 2026-12-23): `port` writes them to
 * sdk/entities.json, `pack --sdk` declares them. One whose entities live is a type of the content's on a mob of the game's whose behaviour is all
 * goals (Horizon's docs/mods.md, "A living type copies a mob"), its size the mod's (Hooks::entity_size); its goals go as it comes, the mod's Java
 * having its own. Any other is a general entity type (GeneralTypesRegistrar), which its Java moves. Both tick in Java (bridge.rs, entity_tick).
 */
final class Entities {
    private Entities() {}

    static final String FILE = "entities.json";

    /** The mob a living type copies: the neutral one, all of whose behaviour is goals. */
    static final String TEMPLATE = "minecraft:wandering_trader";

    /**
     * That mob's attributes that 1.21.1 has too, as Horizon names them (its prepared entity-types.json, read 2026-12-23): a type of the content's
     * that sets another stops the game's build of it.
     */
    static final Set<String> ATTRIBUTES = Set.of("armor", "armor_toughness", "attack_knockback", "burning_time", "explosion_knockback_resistance", "fall_damage_multiplier",
            "follow_range", "gravity", "jump_strength", "knockback_resistance", "max_absorption", "max_health", "movement_efficiency", "movement_speed", "oxygen_bonus",
            "safe_fall_distance", "scale", "step_height", "water_movement_efficiency");

    /** One type: its box and how high its eyes are, whether it is saved, summoned and never burns, how far it is seen (chunks) and told of (ticks). */
    record Kind(String id, boolean living, double width, double height, double eyes, boolean saved, boolean summoned, boolean fireproof, int range, int interval,
            Map<String, Double> attributes, Map<String, String> sounds) {}

    /** Writes sdk/entities.json from the machines file; nothing from one older than 2026-12-23, or of a mod without any. */
    static void write(Path folder, Map<String, Object> machines) throws IOException {
        if (!(machines.get("entity_types") instanceof Map<?, ?> types) || types.isEmpty()) return;
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schema", 1);
        root.put("types", types);
        Files.writeString(folder.resolve(FILE), Json.write(root) + "\n", StandardCharsets.UTF_8);
    }

    /** The types of sdk/entities.json in the package's namespaces; none without the file. */
    static List<Kind> read(Path file, Set<String> owned) throws IOException {
        List<Kind> out = new ArrayList<>();
        if (!Files.isRegularFile(file)) return out;
        try {
            for (Map.Entry<String, Object> e : new TreeMap<>(Json.object(Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).get("types"))).entrySet()) {
                String id = e.getKey();
                if (id.indexOf(':') < 0 || !owned.contains(id.substring(0, id.indexOf(':')))) continue;
                Map<String, Object> t = Json.object(e.getValue());
                Map<String, Double> attributes = new TreeMap<>();
                if (t.get("attributes") instanceof Map<?, ?>) {
                    Json.object(t.get("attributes")).forEach((name, value) -> {
                        if (value instanceof Number n) attributes.put(name, n.doubleValue());
                    });
                }
                Map<String, String> sounds = new TreeMap<>();
                if (t.get("sounds") instanceof Map<?, ?>) {
                    Json.object(t.get("sounds")).forEach((when, sound) -> {
                        if (sound instanceof String s && !when.equals("unread")) sounds.put(when, s);
                    });
                }
                out.add(new Kind(id, Boolean.TRUE.equals(t.get("living")), number(t, "width"), number(t, "height"), number(t, "eyes"), Boolean.TRUE.equals(t.get("saved")),
                        Boolean.TRUE.equals(t.get("summoned")), Boolean.TRUE.equals(t.get("fire_immune")), (int) number(t, "tracking_range"), (int) number(t, "update_interval"),
                        attributes, sounds));
            }
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        return out;
    }

    private static double number(Map<String, Object> t, String key) {
        return t.get(key) instanceof Number n ? n.doubleValue() : 0.0;
    }

    /** Where the content declares a living one. */
    static String file(Kind k) {
        int colon = k.id().indexOf(':');
        return "data/" + k.id().substring(0, colon) + "/horizon/entity_type/" + k.id().substring(colon + 1) + ".json";
    }

    /** What the content declares of a living one: the mob it copies, its own attributes under Horizon's names (1.21.1's have "generic." before). */
    static String text(Kind k) {
        Map<String, Object> attributes = new TreeMap<>();
        k.attributes().forEach((id, value) -> {
            String name = attribute(id);
            if (name != null) attributes.put("minecraft:" + name, value);
        });
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("template", TEMPLATE);
        if (!attributes.isEmpty()) root.put("attributes", attributes);
        return Json.write(root) + "\n";
    }

    /** An attribute of 1.21.1's as Horizon names it, without its namespace; null for one the mob copied hasn't. */
    static String attribute(String id) {
        String name = id.startsWith("minecraft:generic.") ? id.substring("minecraft:generic.".length()) : "";
        return ATTRIBUTES.contains(name) ? name : null;
    }

    /** `types.rs`' table of them. */
    static String table(List<Kind> kinds) {
        StringBuilder b = new StringBuilder();
        b.append("/// The entity types of the mod's own, as NeoForge registered them (`dump`): each one's id, whether its entities live (the content\n");
        b.append("/// declares those, on a mob of the game's), its width, height and eyes' height, whether it is saved, summoned and never burns, how\n");
        b.append("/// far it is seen (chunks) and how often told of (ticks).\n");
        b.append("#[allow(clippy::type_complexity)]\n");
        b.append("pub const ENTITIES: &[(&str, bool, [f32; 3], bool, bool, bool, i32, i32)] = &[\n");
        for (Kind k : kinds) {
            b.append("    (").append(Machines.rust(k.id())).append(", ").append(k.living()).append(", [").append(size(k.width())).append(", ").append(size(k.height())).append(", ")
                    .append(size(k.eyes())).append("], ").append(k.saved()).append(", ").append(k.summoned()).append(", ").append(k.fireproof()).append(", ").append(k.range()).append(", ")
                    .append(k.interval()).append("),\n");
        }
        b.append("];\n\n/// What those that live are heard to say, are hurt and die with (\"\": nothing), where the mob they copy makes its own sounds.\n");
        b.append("pub const ENTITY_SOUNDS: &[(&str, [&str; 3])] = &[\n");
        for (Kind k : kinds) {
            if (!k.living()) continue;
            b.append("    (").append(Machines.rust(k.id())).append(", [");
            for (String when : List.of("ambient", "hurt", "death")) b.append(when.equals("ambient") ? "" : ", ").append(Machines.rust(k.sounds().getOrDefault(when, "")));
            b.append("]),\n");
        }
        return b.append("];\n").toString();
    }

    private static String size(double value) {
        return Float.toString((float) value);
    }
}
