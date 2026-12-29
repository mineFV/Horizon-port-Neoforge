package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The items the content declares, as NeoForge has them where the vanilla item they are declared from (their template) isn't: what a furnace burns,
 * and for how long, which Minecraft 26.3 says in an item's components, so that a template hands it on (a stick's to every item declared from one, a
 * coal block's to a block of steel), and what lets an elytra be worn and flown with. An item that says itself whether one flies with it (canElytraFly) is a glider
 * too, which its stacks are not while it says no (says.rs, glides): Horizon heeds a glider its item is and a stack says it isn't, not one that a stack alone says it is
 * (tried in the game at 2b77287). `port` writes what NeoForge has in sdk/item_content.json, from `dump`'s facts; `pack` writes the items so.
 */
final class ItemContent {
    private ItemContent() {}

    static final String FILE = "item_content.json";
    static final String ELYTRA = "net/minecraft/world/item/ElytraItem";
    /** The template of an item that has none of its own, and one of the same components that doesn't burn (Horizon's items.json, 2026-12-24). */
    static final String STICK = "minecraft:stick", PLAIN = "minecraft:flint";
    static final String FUEL = "minecraft:cooking_fuel";

    /** Writes sdk/item_content.json: the furnace's fuels, the game's too, by how many ticks each burns, and the mod's items whose class is an elytra's. */
    static void write(Path folder, Path facts, Map<String, Object> machines, Map<String, ClassData> classes) throws IOException {
        Map<String, Object> fuels = new TreeMap<>();
        if (machines != null && Json.object(machines.get("game_ids")).get("furnace_fuels") instanceof String text) {
            for (String one : text.split(";")) {
                int eq = one.lastIndexOf('=');
                if (eq > 0) fuels.put(one.substring(0, eq), Integer.parseInt(one.substring(eq + 1).trim()));
            }
        }
        List<Object> elytras = new ArrayList<>(), gliders = new ArrayList<>();
        try {
            for (Map.Entry<String, Object> e : new TreeMap<>(Json.object(Json.object(Json.parse(Files.readString(facts, StandardCharsets.UTF_8))).get("items"))).entrySet()) {
                if (e.getKey().startsWith("minecraft:") || !(e.getValue() instanceof Map<?, ?>)) continue;
                String cls = Json.text(Json.object(e.getValue()), "class");
                if (cls != null && under(classes, cls.replace('.', '/'), ELYTRA)) elytras.add(e.getKey());
                else if (cls != null && glides(classes, cls.replace('.', '/'))) gliders.add(e.getKey());
            }
        } catch (Json.Invalid e) {
            throw new IOException(facts + " can't be read: " + e.getMessage());
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schema", 1);
        root.put("fuels", fuels);
        root.put("elytras", elytras);
        root.put("gliders", gliders);
        Files.writeString(folder.resolve(FILE), Json.write(root) + "\n", StandardCharsets.UTF_8);
    }

    /** Whether a class of the jar's is that one of the game's, or below it. */
    private static boolean under(Map<String, ClassData> classes, String cls, String of) {
        for (String c = cls; c != null; ) {
            if (c.equals(of)) return true;
            ClassData data = classes.get(c);
            c = data == null ? null : data.superName;
        }
        return false;
    }

    /** Whether a class of the jar's, or one it extends there, says whether one flies with its items (IItemExtension.canElytraFly). */
    private static boolean glides(Map<String, ClassData> classes, String cls) {
        for (ClassData c = classes.get(cls); c != null; c = classes.get(c.superName)) {
            for (ClassData.Method m : c.methods) if (m.name().equals("canElytraFly") && m.descriptor().equals("(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)Z")) return true;
        }
        return false;
    }

    /** The content's declarations that aren't as NeoForge has them, each written as it is, and the files an elytra is drawn with; none without the file. */
    static Map<String, byte[]> rewrite(Path file, Map<String, Path> content) throws IOException {
        Map<String, byte[]> out = new TreeMap<>();
        if (!Files.isRegularFile(file)) return out;
        Map<String, Object> fuels;
        List<Object> elytras, gliders;
        try {
            Map<String, Object> root = Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8)));
            fuels = Json.object(root.get("fuels"));
            elytras = Json.array(root.get("elytras"));
            gliders = root.get("gliders") == null ? List.of() : Json.array(root.get("gliders"));
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        for (Map.Entry<String, Path> e : content.entrySet()) {
            String[] parts = e.getKey().split("/", 5);
            if (parts.length != 5 || !parts[0].equals("data") || !parts[2].equals("horizon") || !parts[4].endsWith(".json") || !(parts[3].equals("item") || parts[3].equals("block"))) continue;
            String path = parts[4].substring(0, parts[4].length() - ".json".length()), id = parts[1] + ":" + path;
            Map<String, Object> declared;
            try {
                if (!(Json.parse(Files.readString(e.getValue(), StandardCharsets.UTF_8)) instanceof Map<?, ?> m)) continue;
                declared = new LinkedHashMap<>(Json.object(m));
            } catch (Json.Invalid x) {
                continue;
            }
            if (Boolean.FALSE.equals(declared.get("item"))) continue;
            Map<String, Object> components = new LinkedHashMap<>(declared.get("components") instanceof Map<?, ?> c ? Json.object(c) : Map.of());
            String template = String.valueOf(declared.get("template"));
            boolean changed = false;
            // The block an item of another name puts (Declarations: seeds): the content's tools know it by that name, the current Horizon by this one.
            if (parts[3].equals("item") && declared.remove("place_block") instanceof String puts) {
                declared.put("block", puts);
                changed = true;
            }
            if (parts[3].equals("item") && template.equals(STICK)) {
                declared.put("template", template = PLAIN);
                changed = true;
            }
            // Without the fuels a dump gives, nothing is known of what burns.
            if (!fuels.isEmpty() && !components.containsKey(FUEL)) {
                Object ticks = fuels.get(id);
                if (ticks != null || fuels.containsKey(template)) {
                    Map<String, Object> fuel = new LinkedHashMap<>();
                    fuel.put("burn_time", ticks == null ? 0 : ticks);
                    fuel.put("speed_multiplier", 1.0);
                    components.put(FUEL, fuel);
                    changed = true;
                }
            }
            if (elytras.contains(id)) {
                Map<String, Object> worn = new LinkedHashMap<>();
                worn.put("slot", "chest");
                worn.put("equip_sound", "minecraft:item.armor.equip_elytra");
                worn.put("damage_on_hurt", false);
                // Drawn on its wearer's back with the mod's own picture, where Horizon looks for one.
                String picture = "assets/" + parts[1] + "/textures/entity/" + path + ".png";
                if (content.containsKey(picture)) {
                    worn.put("asset_id", id);
                    out.put("assets/" + parts[1] + "/textures/entity/equipment/wings/" + path + ".png", Files.readAllBytes(content.get(picture)));
                    out.put("assets/" + parts[1] + "/equipment/" + path + ".json", ("{\"layers\": {\"wings\": [{\"texture\": \"" + id + "\"}]}}\n").getBytes(StandardCharsets.UTF_8));
                } else {
                    worn.put("asset_id", "minecraft:elytra");
                }
                components.put("minecraft:equippable", worn);
                components.put("minecraft:glider", new LinkedHashMap<String, Object>());
                changed = true;
            }
            if (gliders.contains(id)) {
                components.put("minecraft:glider", new LinkedHashMap<String, Object>());
                changed = true;
            }
            if (!changed) continue;
            if (!components.isEmpty()) declared.put("components", components);
            out.put(e.getKey(), (Json.write(declared) + "\n").getBytes(StandardCharsets.UTF_8));
        }
        return out;
    }
}
