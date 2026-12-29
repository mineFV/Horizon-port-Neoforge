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
 * A mod's machines' menus on Horizon (`port` writes them in the bundle's sdk/, `pack --sdk` declares them): each block
 * whose block entity keeps item slots and whose use opens a menu in NeoForge (`dump`'s machines file: the menu the mod
 * hands a player who uses the block, and which of the block's item handler slots each of the menu's slots shows) gets
 * in Horizon a container of those slots, a mod menu type and a screen laid out as NeoForge's menu lays it out: each
 * slot where it is, the player's inventory where it is. Horizon's screen is a plain panel with its slots' frames; what
 * the mod's own GUI draws runs on the client, outside the translation: what this tool knows of it is drawn as the mod
 * draws it (GAUGES).
 */
final class Menus {
    private Menus() {}

    /** The file, in the bundle's sdk/, that `port` writes from the machines file. */
    static final String FILE = "menus.json";

    /**
     * A block's menu: its block, the mod menu type the package declares for it, how many slots its container has (its
     * block entity's own, or its item handler's with no side; one more hidden, where it has none: Horizon's menu types have one at
     * least), where its screen shows each one (null: the menu doesn't show it), the player
     * inventory's first row and column, the screen's size, the energy gauge the tool knows it draws (null: none), and
     * what of NeoForge's menu isn't there.
     */
    record Menu(String block, String type, int slots, List<int[]> places, int[] inventory, int[] size, Gauge gauge, List<String> notes) {}

    /** An energy gauge on a screen, drawn as the mod's GUI draws it: its top left. */
    record Gauge(int x, int y) {}

    /**
     * The screens whose drawing this tool knows, by the menu type NeoForge has (the mod's GUI code read with javap):
     * Mekanism's energy cubes' (GuiEnergyCube, 10.7.19), a wide energy gauge at (55, 18) (GuiEnergyGauge, GaugeType.WIDE).
     */
    static final Map<String, Gauge> GAUGES = Map.of("mekanism:energy_cube", new Gauge(55, 18));

    /**
     * The mod's textures a gauge draws, where the package puts them for Horizon, whose screens draw a mod's GUI textures
     * from textures/gui/ (by the path the mod has them at): the gauge's frame and window (Mekanism's gui/gauge/, its
     * GaugeInfo.STANDARD and GaugeOverlay.WIDE) and the energy's texture (its liquid/energy, which its gauges tile).
     */
    static final Map<String, String> GAUGE_TEXTURES = Map.of(
            "assets/mekanism/textures/gui/gauge/normal.png", "assets/mekanism/gui/gauge/normal.png",
            "assets/mekanism/textures/gui/gauge/wide.png", "assets/mekanism/gui/gauge/wide.png",
            "assets/mekanism/textures/gui/liquid/energy.png", "assets/mekanism/textures/liquid/energy.png");

    /** The data slots a menu with a gauge shows: its energy and the most, 16 bits at a time (as the game sends data slots). */
    static final int GAUGE_DATA_SLOTS = 8;

    /** Vanilla's container screens: 176 wide; the player's inventory 82 above the bottom, its hotbar 58 below its first row. */
    static final int WIDTH = 176, BELOW = 82, HOTBAR = 58;

    /**
     * The menus read from the machines file, the blocks with a menu left out, each with why, and those whose block entity
     * keeps item slots without one of these menus: how many each has (`bare`).
     */
    record Read(List<Menu> menus, Map<String, String> leftOut, Map<String, Integer> bare) {}

    /**
     * Writes sdk/menus.json from the machines file. A menu type whose blocks' containers have different slot counts
     * (Mekanism's factories) is declared once for each count, `<type>_<count>`: Horizon's menu type has one count.
     */
    static void write(Path folder, Map<String, Object> machines) throws IOException {
        Read read = fromMachines(machines);
        Map<String, Object> menus = new LinkedHashMap<>();
        for (Menu m : read.menus()) {
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("type", m.type());
            o.put("slots", m.slots());
            List<Object> places = new ArrayList<>();
            for (int[] p : m.places()) places.add(p == null ? null : List.of(p[0], p[1]));
            o.put("places", places);
            o.put("inventory", List.of(m.inventory()[0], m.inventory()[1]));
            o.put("size", List.of(m.size()[0], m.size()[1]));
            if (m.gauge() != null) o.put("gauge", List.of(m.gauge().x(), m.gauge().y()));
            o.put("notes", new ArrayList<Object>(m.notes()));
            menus.put(m.block(), o);
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schema", 1);
        root.put("menus", menus);
        root.put("left_out", new TreeMap<String, Object>(read.leftOut()));
        root.put("without_menu", new TreeMap<String, Object>(read.bare()));
        Files.writeString(folder.resolve(FILE), Json.write(root) + "\n", StandardCharsets.UTF_8);
    }

    /** The menus of the machines file's blocks, as `write` writes them. */
    static Read fromMachines(Map<String, Object> machines) {
        Map<String, Map<String, Object>> found = new TreeMap<>();
        Map<String, String> leftOut = new TreeMap<>();
        if (machines.get("blocks") instanceof Map<?, ?> blocks) {
            for (Map.Entry<?, ?> e : blocks.entrySet()) {
                if (!(e.getKey() instanceof String block) || !(e.getValue() instanceof Map<?, ?> b)) continue;
                if (!(b.get("menu") instanceof Map<?, ?> menu)) continue;
                Map<String, Object> m = Json.object(menu);
                String why = problem(Json.object(b), m);
                if (why != null) leftOut.put(block, why);
                else found.put(block, m);
            }
        }
        // A type whose blocks have different slot counts: one type for each count.
        Map<String, java.util.Set<Integer>> counts = new TreeMap<>();
        found.forEach((block, m) -> counts.computeIfAbsent(Json.text(m, "type"), k -> new java.util.TreeSet<>()).add(handlerSlots(machines, block)));
        List<Menu> out = new ArrayList<>();
        found.forEach((block, m) -> {
            String type = Json.text(m, "type");
            int n = handlerSlots(machines, block);
            List<int[]> places = new ArrayList<>();
            for (int k = 0; k < n; k++) places.add(null);
            for (Object s : Json.array(m.get("slots"))) {
                Map<String, Object> slot = Json.object(s);
                if (slot.get("handler") instanceof Number h && h.intValue() >= 0 && h.intValue() < n && places.get(h.intValue()) == null) {
                    places.set(h.intValue(), new int[] {number(slot, "x"), number(slot, "y")});
                }
            }
            int[] inventory = inventory(m);
            List<String> notes = new ArrayList<>();
            long unmapped = Json.array(m.get("slots")).stream().filter(s -> !(Json.object(s).get("handler") instanceof Number)).count();
            if (unmapped > 0) notes.add(unmapped + " of its menu's slots show none of its item handler's slots (Mekanism's virtual slots, a window's): the mod's own screen has them alone");
            String declared = counts.get(type).size() == 1 ? type : type + "_" + n;
            // The game's screens are 176 wide; one with slots further is as wide as they need, with the game's margin.
            int width = WIDTH;
            for (int[] p : places) if (p != null) width = Math.max(width, p[0] + 16 + 7);
            width = Math.max(width, inventory[0] + 9 * 18 + 6);
            if (n == 0) places.add(null);
            out.add(new Menu(block, declared, Math.max(1, n), places, inventory, new int[] {width, inventory[1] + BELOW}, GAUGES.get(type), notes));
        });
        Map<String, Integer> bare = new TreeMap<>();
        if (machines.get("blocks") instanceof Map<?, ?> blocks) {
            for (Object key : blocks.keySet()) {
                int n = key instanceof String block && !found.containsKey(block) ? handlerSlots(machines, block) : 0;
                if (n > 0 && n <= 256) bare.put((String) key, n);
            }
        }
        return new Read(out, leftOut, bare);
    }

    /** Why a block's menu can't be declared: none of its slots shows one of its item handler's, or its screen isn't one Horizon lays out. */
    static String problem(Map<String, Object> block, Map<String, Object> menu) {
        String type = Json.text(menu, "type");
        if (type == null) return "its menu has no type";
        int n = slots(block);
        // Without its block entity's own slots (a machines file made before 2026-12-23), a menu with none may be one whose slots weren't found.
        boolean own = menu.get("own_slots") instanceof Number;
        if (n < 1 && !own) return "its block entity has no item handler slots with no side";
        if (n > 256) return "its container would have " + n + " slots: Horizon's menus have 256 at most";
        boolean shown = false;
        java.util.Set<Long> there = new java.util.HashSet<>();
        for (Object s : Json.array(menu.get("slots"))) {
            Map<String, Object> slot = Json.object(s);
            if (!(slot.get("handler") instanceof Number)) continue;
            shown = true;
            int x = number(slot, "x"), y = number(slot, "y");
            if (x < 0 || y < 0) return "its slot at " + x + " " + y + " is outside its screen";
            // Slots of the mod's own windows (Mekanism's QIO dashboard, its crafting ones), which its screen lays out and its menu alone moves stacks in and out of.
            if (!there.add((long) x << 32 | y)) return "its slots at " + x + " " + y + " are on top of one another: the mod's own menu is open over none of Horizon's";
        }
        if (!shown && !own) return "none of its menu's slots shows one of its item handler's";
        Map<Integer, int[]> player = playerSlots(menu);
        int[] first = player.get(9);
        if (first == null) return "its menu has no player inventory";
        for (int i = 0; i < 36; i++) {
            int[] at = player.get(i);
            int x = first[0] + (i % 9) * 18, y = i < 9 ? first[1] + HOTBAR : first[1] + (i / 9 - 1) * 18;
            if (at == null || at[0] != x || at[1] != y) return "its menu puts the player's inventory where Horizon's screens can't (slot " + i + ")";
        }
        if (player.keySet().stream().anyMatch(i -> i >= 36)) return "its armour and off hand slots (a side bar) are in none of Horizon's menus: the mod's own menu is open over none of Horizon's";
        return null;
    }

    /** The player's slots of a menu, by their index in the player's inventory: where the menu puts each. */
    static Map<Integer, int[]> playerSlots(Map<String, Object> menu) {
        Map<Integer, int[]> out = new TreeMap<>();
        for (Object p : Json.array(menu.get("player"))) {
            List<Object> l = Json.array(p);
            if (l.size() == 3 && l.get(0) instanceof Number i && l.get(1) instanceof Number x && l.get(2) instanceof Number y) out.put(i.intValue(), new int[] {x.intValue(), y.intValue()});
        }
        return out;
    }

    /** The player inventory's first row and column: where the menu puts its slot 9. */
    static int[] inventory(Map<String, Object> menu) {
        int[] at = playerSlots(menu).get(9);
        return new int[] {at[0], at[1]};
    }

    /** How many slots the block's block entity has (`dump`). */
    static int handlerSlots(Map<String, Object> machines, String block) {
        return slots(Json.object(Json.object(machines.get("blocks")).get(block)));
    }

    /** Its own where it is an item handler itself or one of the game's containers (what the bridge asks, its menu read since 2026-12-23), else its item handler's with no side. */
    private static int slots(Map<String, Object> block) {
        if (block.get("menu") instanceof Map<?, ?> menu && menu.get("own_slots") instanceof Number own) return own.intValue();
        return block.get("items") instanceof Map<?, ?> items && items.get("slots") instanceof Number n ? n.intValue() : 0;
    }

    private static int number(Map<String, Object> m, String key) {
        return m.get(key) instanceof Number n ? n.intValue() : -1;
    }

    /** sdk/menus.json, as `write` wrote it; no menus when there is no such file (a bundle made before 2026-12-04). */
    static Read read(Path file) throws IOException {
        List<Menu> out = new ArrayList<>();
        Map<String, String> leftOut = new TreeMap<>();
        Map<String, Integer> bare = new TreeMap<>();
        if (!Files.isRegularFile(file)) return new Read(out, leftOut, bare);
        Map<String, Object> root;
        try {
            root = Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8)));
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        Json.object(root.get("menus")).forEach((block, value) -> {
            Map<String, Object> m = Json.object(value);
            List<int[]> places = new ArrayList<>();
            for (Object p : Json.array(m.get("places"))) places.add(p == null ? null : pair(p));
            Gauge gauge = m.get("gauge") == null ? null : new Gauge(pair(m.get("gauge"))[0], pair(m.get("gauge"))[1]);
            List<String> notes = new ArrayList<>();
            for (Object n : Json.array(m.get("notes"))) if (n instanceof String s) notes.add(s);
            out.add(new Menu(block, Json.text(m, "type"), m.get("slots") instanceof Number n ? n.intValue() : 0, places, pair(m.get("inventory")), pair(m.get("size")), gauge, notes));
        });
        Json.object(root.get("left_out")).forEach((block, why) -> leftOut.put(block, String.valueOf(why)));
        Json.object(root.get("without_menu")).forEach((block, n) -> bare.put(block, ((Number) n).intValue()));
        return new Read(out, leftOut, bare);
    }

    private static int[] pair(Object o) {
        List<Object> l = Json.array(o);
        return new int[] {((Number) l.get(0)).intValue(), ((Number) l.get(1)).intValue()};
    }

    /**
     * A menu type's file in the package (data/<ns>/horizon/menu/<path>.json): its container's slot count, and the data
     * slots its screen reads (a gauge's).
     */
    static String typeFile(String type) {
        int colon = type.indexOf(':');
        return "data/" + type.substring(0, colon) + "/horizon/menu/" + type.substring(colon + 1) + ".json";
    }

    static String typeText(int slots, boolean gauge) {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("slots", slots);
        o.put("data_slots", gauge ? GAUGE_DATA_SLOTS : 0);
        return Json.write(o) + "\n";
    }
}
