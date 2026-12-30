package horizonneo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Declarations for blocks no vanilla template takes, from made-up facts: nothing here is a real mod's or the game's. */
final class DeclarationsTest {
    static final List<Object> PLAIN = List.of(Declarations.BLOCK, Declarations.BEHAVIOUR);
    static final Map<String, Object> STONE_SOUND = Map.of("volume", 1.0, "pitch", 1.0, "break", "minecraft:block.stone.break");
    static final Map<String, Object> GLASS_SOUND = Map.of("volume", 1.0, "pitch", 1.0, "break", "minecraft:block.glass.break");

    public static void main(String[] args) throws Exception {
        Checks c = new Checks("Declarations");
        Map<String, Object> blocks = new LinkedHashMap<>();
        blocks.put("minecraft:air", vanilla(STONE_SOUND, 1.0));
        blocks.put("minecraft:stone", vanilla(STONE_SOUND, 1.0));
        blocks.put("minecraft:glass", vanilla(GLASS_SOUND, 1.0));
        blocks.put("minecraft:soul_sand", vanilla(STONE_SOUND, 0.4));
        blocks.put("minecraft:oak_stairs", Map.of("class", List.of("net.minecraft.world.level.block.StairBlock", Declarations.BLOCK, Declarations.BEHAVIOUR),
                "properties", Map.of("facing", List.of("north")), "default", "facing=north", "speed_factor", 1.0, "jump_factor", 1.0,
                "states", Map.of("facing=north", state(0, true, STONE_SOUND, CUBE(), CUBE(), false))));

        // A machine: two properties, lit when active, a slab-like shape when facing south, one box too many when active and east.
        Map<String, Object> states = new LinkedHashMap<>();
        for (String active : List.of("true", "false")) {
            for (String facing : List.of("north", "south", "east")) {
                List<Object> outline = facing.equals("south") ? List.of(List.of(0.0, 0.0, 0.0, 1.0, 0.5, 1.0)) : CUBE();
                states.put("active=" + active + ",facing=" + facing, state(active.equals("true") ? 13 : 0, true, GLASS_SOUND, outline, outline, false));
            }
        }
        blocks.put("m:machine", modBlock(List.of("com.example.Machine", Declarations.BLOCK, Declarations.BEHAVIOUR),
                Map.of("active", List.of("true", "false"), "facing", List.of("north", "south", "east")), "active=false,facing=north", states, "m:machine"));
        List<Object> many = new ArrayList<>();
        for (int i = 0; i < 17; i++) many.add(List.of(0.0, 0.0, 0.0, 1.0, (i + 1) / 17.0, 1.0));
        blocks.put("m:crowded", modBlock(PLAIN, Map.of(), "", Map.of("", state(0, false, Map.of("break", "m:own.break"), many, CUBE(), true)), "minecraft:air"));
        // A frame: it occludes in the facts, but its boxes don't fill the cube in any state.
        List<Object> frame = List.of(List.of(0.0, 0.0, 0.0, 1.0, 0.25, 1.0), List.of(0.0, 0.75, 0.0, 1.0, 1.0, 1.0), List.of(0.0, 0.25, 0.0, 0.25, 0.75, 1.0));
        blocks.put("m:frame", modBlock(PLAIN, Map.of(), "", Map.of("", state(0, true, STONE_SOUND, frame, frame, false)), "minecraft:air"));
        blocks.put("m:stair", modBlock(List.of("com.example.Stair", "net.minecraft.world.level.block.StairBlock", Declarations.BLOCK, Declarations.BEHAVIOUR),
                Map.of(), "", Map.of("", state(0, true, STONE_SOUND, CUBE(), CUBE(), false)), "m:stair"));
        Map<String, Object> sticky = new LinkedHashMap<>(modBlock(PLAIN, Map.of(), "", Map.of("", state(0, true, STONE_SOUND, CUBE(), CUBE(), false)), "m:sticky"));
        sticky.put("speed_factor", 0.2);
        blocks.put("m:sticky", sticky);

        for (String name : List.of("Bench", "Orb", "Lamp")) {
            blocks.put("m:" + name.toLowerCase(java.util.Locale.ROOT), modBlock(List.of("com.example." + name, Declarations.BASE_ENTITY, Declarations.BLOCK, Declarations.BEHAVIOUR),
                    Map.of(), "", Map.of("", state(0, true, STONE_SOUND, CUBE(), CUBE(), false)), "minecraft:air"));
        }

        Map<String, Object> items = Map.of(
                "m:machine", Map.of("class", "net.minecraft.world.item.BlockItem", "max_stack_size", 16L, "rarity", "rare", "block", "m:machine",
                        "components", Map.of("minecraft:max_stack_size", 16L, "m:energy", Map.of())),
                // One of another name than the block it puts, as seeds are.
                "m:steps", Map.of("class", "net.minecraft.world.item.ItemNameBlockItem", "max_stack_size", 16L, "rarity", "common", "block", "m:stair"),
                "m:other_steps", Map.of("class", "net.minecraft.world.item.ItemNameBlockItem", "max_stack_size", 64L, "rarity", "common", "block", "m:sticky"));
        Map<String, Object> facts = Map.of("blocks", blocks, "items", items);

        c.same("plain templates: Block itself with no state property, not air", List.of("minecraft:glass", "minecraft:soul_sand", "minecraft:stone"),
                Declarations.plainTemplates(blocks));
        c.same("sounds: the first vanilla block by id with the same events, whatever its class, not air", "minecraft:oak_stairs", Declarations.sounds(STONE_SOUND, blocks));
        c.same("sounds no vanilla block has", null, Declarations.sounds(Map.of("break", "m:own.break"), blocks));

        // How one made on BaseEntityBlock is drawn is read in its class: these are the stand-ins', which answer a model, say nothing, and ask another.
        Map<String, ClassData> model = Library.classes();
        Path dir = Files.createTempDirectory("declarations-test-");
        try {
            Declarations.Made made = Declarations.declare(facts, dir, List.of("m:machine", "m:crowded", "m:frame", "m:stair", "m:sticky", "m:gone", "m:bench", "m:orb", "m:lamp"), Map.of(
                    "com/example/Bench", model.get("net/minecraft/world/level/block/BarrelBlock"), "com/example/Orb", model.get("net/minecraft/world/level/block/Blocks"),
                    "com/example/Lamp", model.get("net/minecraft/world/level/block/state/BlockBehaviour$BlockStateBase")));
            c.same("declared: whatever the game's class above them is", List.of("m:machine", "m:crowded", "m:frame", "m:stair", "m:bench", "m:orb", "m:lamp"), made.declared());
            c.same("with the item of another name that puts one, not one's of a block left out", List.of("m:steps"), made.items());
            c.same("which puts it", Map.of("template", "minecraft:stick", "place_block", "m:stair", "components", Map.of("minecraft:max_stack_size", 16L)), read(dir.resolve("data/m/horizon/item/steps.json")));
            c.same("one made for a block entity, drawn as its model since its class says so", null, shown(dir, "bench"));
            c.same("by its block entity alone when it says nothing", "INVISIBLE", shown(dir, "orb"));
            c.same("one of another class, as its model", null, shown(dir, "stair"));
            c.yes("one whose class chooses is drawn as its model, which is said", shown(dir, "lamp") == null
                    && made.notes().get("m:lamp").stream().anyMatch(n -> n.contains("getRenderShape")));
            c.yes("a block no plain template has the factors of stays left out, with why", String.valueOf(made.left().get("m:sticky")).contains("speed and jump factors"));
            c.same("and one the facts don't have", "not in the facts", made.left().get("m:gone"));

            Map<String, Object> machine = read(dir.resolve("data/m/horizon/block/machine.json"));
            c.same("the template whose sounds are its own", "minecraft:glass", machine.get("template"));
            c.same("its properties, as Horizon names them", 3.5, Json.object(machine.get("properties")).get("hardness"));
            c.same("its sounds", "minecraft:glass", Json.object(machine.get("properties")).get("sounds"));
            c.same("its own state properties: a boolean, and an enum in the facts' order",
                    Map.of("active", Map.of("type", "boolean"), "facing", Map.of("type", "enum", "values", List.of("north", "south", "east"))),
                    machine.get("state_properties"));
            c.same("its default state", Map.of("active", "false", "facing", "north"), machine.get("default_state"));
            c.same("light by state: on a tie, the default state's as default, the others by both properties", Map.of("properties", List.of("active", "facing"),
                    "values", Map.of("true,east", 13L, "true,north", 13L, "true,south", 13L), "default", 0L), machine.get("state_light"));
            c.same("its outline by state", Map.of("properties", List.of("active", "facing"),
                    "values", Map.of("false,south", List.of(List.of(0L, 0L, 0L, 1L, 0.5, 1L)), "true,south", List.of(List.of(0L, 0L, 0L, 1L, 0.5, 1L))),
                    "default", List.of(List.of(0L, 0L, 0L, 1L, 1L, 1L))), roundNumbers(machine.get("shapes")));
            c.same("no collision table when it is the outline", null, machine.get("collision_shapes"));
            c.same("its item's stack size and rarity", Map.of("minecraft:max_stack_size", 16L, "minecraft:rarity", "rare"), machine.get("components"));
            c.same("a shape that fills the cube in some states only: it occludes as its template", null, Json.object(machine.get("properties")).get("occludes"));
            List<String> notes = made.notes().get("m:machine");
            c.yes("said", notes.stream().anyMatch(n -> n.contains("fills the cube in some states and not others")));
            c.yes("its class's code is said", notes.stream().anyMatch(n -> n.contains("com.example.Machine")));
            c.yes("and its item's own components", notes.stream().anyMatch(n -> n.contains("m:energy")));

            Map<String, Object> crowded = read(dir.resolve("data/m/horizon/block/crowded.json"));
            c.same("more than 16 boxes: said in as many", 16, Json.array(Json.object(crowded.get("shapes")).get("default")).size());
            c.yes("said", made.notes().get("m:crowded").stream().anyMatch(n -> n.contains("outline: up to 17 boxes in a state, and Horizon takes 16: said in as many, which differs from it by 0.0 %")));
            c.same("its collision, a full cube, or its outline would be it", Map.of("default", List.of(List.of(0.0, 0.0, 0.0, 1.0, 1.0, 1.0))), crowded.get("collision_shapes"));
            c.same("random ticks in every state", true, Json.object(crowded.get("properties")).get("random_ticks"));
            c.same("occludes nothing", false, Json.object(crowded.get("properties")).get("occludes"));
            c.yes("sounds no vanilla block has: the template's are kept, and said", !Json.object(crowded.get("properties")).containsKey("sounds")
                    && made.notes().get("m:crowded").stream().anyMatch(n -> n.contains("m:own.break")));
            c.same("its item isn't one of the same id: none", false, crowded.get("item"));
            Map<String, Object> framed = read(dir.resolve("data/m/horizon/block/frame.json"));
            c.same("a frame that occludes in the facts but doesn't fill the cube: it occludes nothing in Horizon, its template a full cube",
                    false, Json.object(framed.get("properties")).get("occludes"));
            c.yes("and why", made.notes().get("m:frame").stream().anyMatch(n -> n.contains("doesn't fill the cube in any state")));
            c.same("boxes that fill the cube together: a full cube", false, Declarations.hollow(Map.of("", Map.of("outline", List.of(
                    List.of(0.0, 0.0, 0.0, 1.0, 0.5, 1.0), List.of(0.0, 0.5, 0.0, 0.5, 1.0, 1.0), List.of(0.5, 0.5, 0.0, 1.0, 1.0, 1.0)))), true));
            c.same("seventeen slabs stacked: a full cube too", false, Declarations.hollow(Map.of("", Map.of("outline", many)), true));
            c.same("no box: hollow", true, Declarations.hollow(Map.of("", Map.of("outline", List.of())), true));
            c.yes("no file for a block left out", !Files.exists(dir.resolve("data/m/horizon/block/sticky.json")));

            // What they do: the jar's classes', and the game's above them that the template hasn't, as their stand-ins do it.
            Map<String, ClassData> jar = Map.of("com/example/Flax", model.get("net/minecraft/world/level/block/WebBlock"));
            List<String> flax = List.of("com.example.Flax", "net.minecraft.world.level.block.CropBlock", "net.minecraft.world.level.block.BushBlock", Declarations.BLOCK, Declarations.BEHAVIOUR);
            c.same("a crop on a plain template: what goes through it is its own to say, how it grows, is held and changed the stand-ins'", 1 << 3 | 1 << 1 | 1 << 8 | 1 << 10 | 1 << 15,
                    SdkPack.does(jar, flax, List.of(Declarations.BLOCK, Declarations.BEHAVIOUR)));
            c.same("on a crop of the game's: its own alone", 1 << 3, SdkPack.does(jar, flax, flax.subList(1, 5)));
        } finally {
            Checks.delete(dir);
        }
        // One the carry declared like a door of the game's, which slides: its own shapes, those of its collision apart; another like it left as it is.
        Path shaped = Files.createTempDirectory("reshape-test-");
        try {
            List<Object> thin = List.of(List.of(0.0, 0.0, 0.0, 1.0, 1.0, 0.25)), middle = List.of(List.of(0.0, 0.0, 0.5, 1.0, 1.0, 0.75));
            Map<String, Object> closed = state(0, false, Map.of(), thin, thin, false), open = state(0, false, Map.of(), thin, thin, false);
            Map<String, Object> door = Map.of("properties", Map.of("open", List.of("true", "false")), "default", "open=false", "states", Map.of("open=false", closed, "open=true", open));
            Map<String, Object> slides = Map.of("properties", Map.of("open", List.of("true", "false")), "default", "open=false",
                    "states", Map.of("open=false", state(0, false, Map.of(), middle, middle, false), "open=true", state(0, false, Map.of(), middle, List.of(), false)));
            Path folder = Files.createDirectories(shaped.resolve("data/m/horizon/block"));
            for (String name : List.of("slides", "same")) Files.writeString(folder.resolve(name + ".json"), "{\"template\":\"minecraft:oak_door\"}", StandardCharsets.UTF_8);
            c.same("the one whose shapes are its own", java.util.Set.of("m:slides"),
                    Declarations.reshape(Map.of("blocks", Map.of("minecraft:oak_door", door, "m:slides", slides, "m:same", door)), shaped, List.of()));
            Map<String, Object> written = read(folder.resolve("slides.json"));
            c.same("its outline, one for all its states", "{default=[[0, 0, 0.5, 1, 1, 0.75]]}", String.valueOf(roundNumbers(written.get("shapes"))));
            c.yes("its collision, none once open", String.valueOf(roundNumbers(written.get("collision_shapes"))).contains("true=[]"));
            c.same("the other as it was", "{template=minecraft:oak_door}", String.valueOf(read(folder.resolve("same.json"))));
        } finally {
            Port.delete(shaped);
        }

        System.exit(c.done());
    }

    /** How a declared block is drawn; null as its model. */
    private static Object shown(Path dir, String name) throws Exception {
        return Json.object(read(dir.resolve("data/m/horizon/block/" + name + ".json")).get("properties")).get("render_shape");
    }

    static List<Object> CUBE() {
        return List.of(List.of(0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    }

    static Map<String, Object> vanilla(Map<String, Object> sound, double speed) {
        return Map.of("class", PLAIN, "properties", Map.of(), "default", "", "speed_factor", speed, "jump_factor", 1.0,
                "states", Map.of("", state(0, true, sound, CUBE(), CUBE(), false)));
    }

    static Map<String, Object> modBlock(List<Object> classes, Map<String, Object> properties, String def, Map<String, Object> states, String item) {
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("class", classes);
        b.put("properties", properties);
        b.put("default", def);
        b.put("item", item);
        b.put("explosion_resistance", 6.0);
        b.put("friction", 0.6);
        b.put("speed_factor", 1.0);
        b.put("jump_factor", 1.0);
        b.put("states", states);
        return b;
    }

    static Map<String, Object> state(int light, boolean occludes, Map<String, Object> sound, List<Object> outline, List<Object> collision, boolean ticks) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("hardness", 3.5);
        s.put("emission", (long) light);
        s.put("requires_tool", true);
        s.put("can_occlude", occludes);
        s.put("random_ticks", ticks);
        s.put("map_color_id", 11L);
        s.put("sound", sound);
        s.put("outline", outline);
        s.put("collision", collision);
        return s;
    }

    static Map<String, Object> read(Path file) throws Exception {
        return Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8)));
    }

    /** JSON reads 1.0 back as 1: numbers that are whole compare as Long. */
    static Object roundNumbers(Object o) {
        if (o instanceof Double d && d == Math.rint(d)) return d.longValue();
        if (o instanceof Map<?, ?> m) {
            Map<String, Object> out = new LinkedHashMap<>();
            m.forEach((k, v) -> out.put(String.valueOf(k), roundNumbers(v)));
            return out;
        }
        if (o instanceof List<?> l) return l.stream().map(DeclarationsTest::roundNumbers).toList();
        return o;
    }
}
