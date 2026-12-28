package horizonneo;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import javax.imageio.ImageIO;

/**
 * The mod's own fluids. `port` keeps what `dump` read of each (its numbers, its bucket and block, its pictures and colour) in sdk/fluids.json, and beside it the pictures of NeoForge's that go with
 * them (the shape of a bucket's fluid, its milk); `pack` declares them to Horizon (data/&lt;mod&gt;/horizon/fluid/), which makes the block and the bucket of each itself, and draws each bucket with
 * its fluid in it, as NeoForge's `neoforge:fluid_container` does, whose fluid Horizon doesn't draw.
 */
final class Fluids {
    private Fluids() {}

    static final String FILE = "fluids.json", FOLDER = "fluids";
    private static final String MASK = "item/mask/bucket_fluid", CONTAINER = "neoforge:fluid_container";
    /** NeoForge's pictures kept: its milk's are drawn in the mod's tanks. */
    private static final List<String> PICTURES = List.of(MASK, "block/milk_still", "block/milk_flowing");
    /** The fluids by their ids, as read; where NeoForge's pictures are. */
    record Read(Map<String, Object> types, Path pictures) {
        /** Their still pictures, by the names the mod gives them. */
        Set<String> stills() {
            Set<String> out = new TreeSet<>();
            for (Object f : types.values()) {
                String still = Json.text(Json.object(Json.object(f).get("fields")), "stillTexture");
                if (still != null) out.add(still);
            }
            if (Files.isRegularFile(pictures.resolve(file("block/milk_still")))) out.add("neoforge:block/milk_still");
            return out;
        }
    }

    private static String file(String picture) {
        return picture.replace('/', '-') + ".png";
    }

    /** Nothing when the mod has no fluid; NeoForge's pictures when the server's jars are at hand. */
    static void write(Path folder, Map<String, Object> machines, Path server) throws IOException {
        if (!(machines.get("fluid_types") instanceof Map<?, ?> types) || types.isEmpty()) return;
        Files.writeString(folder.resolve(FILE), Json.write(Json.object(types)) + "\n", StandardCharsets.UTF_8);
        if (server == null) return;
        Path loader = null;
        try (Stream<Path> s = Files.walk(server.resolve("libraries"))) {
            for (Path p : s.sorted().toList()) if (p.getFileName().toString().matches("neoforge-.*-universal\\.jar")) loader = p;
        }
        if (loader == null) return;
        Files.createDirectories(folder.resolve(FOLDER));
        try (FileSystem jar = FileSystems.newFileSystem(loader)) {
            for (String picture : PICTURES) {
                for (String end : new String[] {"", ".mcmeta"}) {
                    Path from = jar.getPath("assets/neoforge/textures/" + picture + ".png" + end);
                    if (Files.isRegularFile(from)) Files.write(folder.resolve(FOLDER).resolve(file(picture) + end), Files.readAllBytes(from));
                }
            }
        }
    }

    static Read read(Path code) throws IOException {
        Path file = code.resolve(FILE);
        if (!Files.isRegularFile(file)) return new Read(Map.of(), code.resolve(FOLDER));
        try {
            return new Read(Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))), code.resolve(FOLDER));
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
    }

    /** The mod's pictures of the world, with NeoForge's milk among them. */
    static WorldTextures.Read pictures(String mod, Read fluids, WorldTextures.Read world) {
        Map<String, Path> files = new TreeMap<>(world.files());
        Map<String, String> pictures = new TreeMap<>(world.pictures());
        for (String picture : PICTURES) {
            Path from = fluids.pictures().resolve(file(picture)), animated = fluids.pictures().resolve(file(picture) + ".mcmeta");
            if (!picture.startsWith("block/") || !Files.isRegularFile(from)) continue;
            String to = WorldTextures.FOLDER + "neoforge/" + picture.substring("block/".length());
            files.put("assets/" + mod + "/textures/" + to + ".png", from);
            if (Files.isRegularFile(animated)) files.put("assets/" + mod + "/textures/" + to + ".png.mcmeta", animated);
            pictures.put("neoforge:" + picture, mod + ":" + to);
        }
        return new WorldTextures.Read(files, pictures);
    }

    /** The files to add; those of the content's to leave out, whose blocks and items are Horizon's own to make; how each looks, for the package's code (types.rs, FLUIDS). */
    record Made(Map<String, byte[]> files, Set<String> without, String table, List<String> notes) {}

    /** A number of a fluid's within what Horizon takes. */
    private static int number(Map<String, Object> f, String name, int otherwise, int least, int most) {
        return Math.clamp(f.get(name) instanceof Number n ? n.intValue() : otherwise, least, most);
    }

    /** What the package declares of them, over the content's own files and what was made of them (`made`). */
    static Made of(Read fluids, Map<String, Path> content, Map<String, byte[]> made, WorldTextures.Read world, Set<String> owned) throws IOException {
        Map<String, byte[]> files = new TreeMap<>();
        List<String> declared = new ArrayList<>(), plain = new ArrayList<>(), notes = new ArrayList<>(), looks = new ArrayList<>(), drowns = new ArrayList<>();
        Set<String> without = new TreeSet<>();
        Path mask = fluids.pictures().resolve(file(MASK));
        int buckets = 0;
        for (Map.Entry<String, Object> e : new TreeMap<>(fluids.types()).entrySet()) {
            String id = e.getKey(), space = id.substring(0, id.indexOf(':')), name = id.substring(id.indexOf(':') + 1);
            if (!owned.contains(space)) continue;
            Map<String, Object> f = Json.object(e.getValue()), held = Json.object(f.get("fields"));
            Map<String, Object> to = new LinkedHashMap<>(), flows = new LinkedHashMap<>();
            flows.put("tick_delay", number(f, "tick_rate", 5, 1, 1000));
            flows.put("drop_off", number(f, "level_decrease_per_block", 1, 1, 7));
            flows.put("slope_find_distance", number(f, "slope_find_distance", 4, 1, 4));
            flows.put("source_conversion", Boolean.TRUE.equals(f.get("can_convert_to_source")));
            // Horizon makes a fluid's block and bucket itself, under the names NeoForge's mods give them.
            String block = Json.text(f, "block"), bucket = Json.text(f, "bucket");
            flows.put("bucket", id.concat("_bucket").equals(bucket));
            if (id.equals(block)) without.add(declaration("block", block));
            else if (block != null) notes.add("TODO: " + id + ": Horizon calls its block " + id + ", the mod " + block);
            if (id.concat("_bucket").equals(bucket)) without.add(declaration("item", bucket));
            else if (bucket != null) notes.add("TODO: " + id + ": no bucket holds it: Horizon would call it " + id + "_bucket, the mod's is " + bucket);
            String still = Json.text(held, "stillTexture"), flowing = Json.text(held, "flowingTexture"), overlay = Json.text(held, "overlayTexture");
            if (still == null || flowing == null) {
                plain.add(id);
                still = "minecraft:block/water_still";
                flowing = "minecraft:block/water_flow";
            }
            to.put("sprite", world.pictures().getOrDefault(still, still));
            int tint = held.get("color") instanceof Number n ? n.intValue() : -1;
            if (tint != -1) to.put("tint", Integer.toUnsignedLong(tint));
            to.put("world", flows);
            looks.add("(" + Machines.rust(id) + ", " + Machines.rust(world.pictures().getOrDefault(still, still)) + ", " + Machines.rust(world.pictures().getOrDefault(flowing, flowing)) + ", "
                    + (overlay == null ? "None" : "Some(" + Machines.rust(world.pictures().getOrDefault(overlay, overlay)) + ")") + ")");
            files.put("data/" + space + "/horizon/fluid/" + name + ".json", text(to));
            declared.add(id);
            if (Boolean.TRUE.equals(f.get("can_drown"))) drowns.add(Machines.rust(id));
            if (bucket != null && Files.isRegularFile(mask) && bucket(bucket, still, tint, mask, content, made, files)) buckets++;
        }
        if (!declared.isEmpty()) notes.add(declared.size() + " fluid" + (declared.size() == 1 ? "" : "s") + " of the mod's own (" + String.join(", ", declared) + "): declared, with their own numbers and pictures"
                + (buckets == 0 ? "" : "; " + buckets + " bucket" + (buckets == 1 ? "" : "s") + " drawn with the fluid in it"));
        if (!plain.isEmpty()) notes.add("TODO: " + String.join(", ", plain) + ": their class of FluidType shows no pictures (stillTexture, flowingTexture): drawn as water");
        String table = "/// The mod's own fluids: each with its pictures, at rest, flowing, and beside glass.\npub const FLUIDS: &[(&str, &str, &str, Option<&str>)] = &[" + String.join(", ", looks) + "];\n"
                + "/// Those one drowns in (NeoForge's FluidType.canDrownIn), by their block, which Horizon names as them.\npub const DROWNS: &[&str] = &[" + String.join(", ", drowns) + "];\n";
        return new Made(files, without, table, notes);
    }

    private static String declaration(String kind, String id) {
        int colon = id.indexOf(':');
        return "data/" + id.substring(0, colon) + "/horizon/" + kind + "/" + id.substring(colon + 1) + ".json";
    }

    /** A bucket whose model is NeoForge's container of fluid: the game's bucket, and the fluid's own picture, in its colour, where NeoForge's shape of it is. */
    private static boolean bucket(String id, String still, int tint, Path mask, Map<String, Path> content, Map<String, byte[]> made, Map<String, byte[]> files) throws IOException {
        String space = id.substring(0, id.indexOf(':')), name = id.substring(id.indexOf(':') + 1);
        Map<String, Object> model = json(Models.modelFile(space + ":item/" + name), content, made);
        if (model == null || !CONTAINER.equals(Json.text(model, "loader"))) return false;
        String from = "assets/" + still.substring(0, still.indexOf(':')) + "/textures/" + still.substring(still.indexOf(':') + 1) + ".png";
        if (!content.containsKey(from)) {
            if (!still.startsWith("minecraft:")) return false;
            shaped(space, name, still, tint, mask, files);
            return true;
        }
        BufferedImage shape = ImageIO.read(mask.toFile()), picture = ImageIO.read(content.get(from).toFile());
        if (shape == null || picture == null) return false;
        int size = Math.max(shape.getWidth(), picture.getWidth()), frames = Math.max(1, picture.getHeight() / picture.getWidth());
        BufferedImage out = new BufferedImage(size, size * frames, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size * frames; y++) {
            for (int x = 0; x < size; x++) {
                if (shape.getRGB(x * shape.getWidth() / size, y % size * shape.getHeight() / size) >>> 24 == 0) continue;
                out.setRGB(x, y, tinted(picture.getRGB(x * picture.getWidth() / size, y * picture.getWidth() / size), tint));
            }
        }
        String own = space + ":item/horizon_port/" + name, at = "assets/" + space + "/textures/item/horizon_port/" + name + "_fluid.png";
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(out, "png", png);
        files.put(at, png.toByteArray());
        if (frames > 1 && content.containsKey(from + ".mcmeta")) files.put(at + ".mcmeta", Files.readAllBytes(content.get(from + ".mcmeta")));
        Map<String, Object> textures = new LinkedHashMap<>();
        textures.put("layer0", "minecraft:item/bucket");
        textures.put("layer1", space + ":item/horizon_port/" + name + "_fluid");
        Map<String, Object> flat = new LinkedHashMap<>();
        flat.put("parent", "minecraft:item/generated");
        flat.put("textures", textures);
        files.put(Models.modelFile(own), text(flat));
        files.put("assets/" + space + "/items/" + name + ".json", text(new LinkedHashMap<>(Map.of("model", new TreeMap<>(Map.of("type", "minecraft:model", "model", own))))));
        return true;
    }

    /** How the game places a flat item each way it is shown (26.3's item/generated.json). */
    private static final String DISPLAY = "{\"ground\": {\"translation\": [0, 2, 0], \"scale\": [0.5, 0.5, 0.5]}, \"head\": {\"rotation\": [0, 180, 0], \"translation\": [0, 13, 7]}, "
            + "\"thirdperson_righthand\": {\"translation\": [0, 3, 1], \"scale\": [0.55, 0.55, 0.55]}, "
            + "\"firstperson_righthand\": {\"rotation\": [0, -90, 25], \"translation\": [1.13, 3.2, 1.13], \"scale\": [0.68, 0.68, 0.68]}, \"fixed\": {\"rotation\": [0, 180, 0]}}";

    /**
     * That bucket of a fluid whose picture is the game's, which is named and never copied: the game's bucket, and over it the fluid's own picture where NeoForge's shape of it is, a box for each
     * line of its pixels, a little thicker than the bucket, in its colour (as NeoForge makes an item's faces of a shape).
     */
    private static void shaped(String space, String name, String still, int tint, Path mask, Map<String, byte[]> files) throws IOException {
        BufferedImage shape = ImageIO.read(mask.toFile());
        double one = 16.0 / shape.getWidth();
        List<Object> elements = new ArrayList<>();
        for (int y = 0; y < shape.getHeight(); y++) {
            for (int x = 0; x < shape.getWidth(); x++) {
                int from = x;
                while (x < shape.getWidth() && shape.getRGB(x, y) >>> 24 != 0) x++;
                if (x == from) continue;
                double left = from * one, right = x * one, top = y * one, bottom = (y + 1) * one;
                Map<String, Object> front = new LinkedHashMap<>(Map.of("uv", List.of(left, top, right, bottom), "texture", "#fluid", "tintindex", 0));
                Map<String, Object> back = new LinkedHashMap<>(Map.of("uv", List.of(right, top, left, bottom), "texture", "#fluid", "tintindex", 0));
                elements.add(new TreeMap<>(Map.of("from", List.of(left, 16 - bottom, 7.498), "to", List.of(right, 16 - top, 8.502), "faces", new TreeMap<>(Map.of("south", front, "north", back)))));
            }
        }
        String own = space + ":item/horizon_port/" + name + "_fluid";
        Map<String, Object> model = new LinkedHashMap<>();
        model.put("gui_light", "front");
        model.put("textures", new TreeMap<>(Map.of("fluid", still, "particle", still)));
        try {
            model.put("display", Json.parse(DISPLAY));
        } catch (Json.Invalid e) {
            throw new IllegalStateException(e);
        }
        model.put("elements", elements);
        files.put(Models.modelFile(own), text(model));
        Map<String, Object> bucket = new TreeMap<>(Map.of("type", "minecraft:model", "model", "minecraft:item/bucket"));
        Map<String, Object> fluid = new TreeMap<>(Map.of("type", "minecraft:model", "model", own, "tints", List.of(new TreeMap<>(Map.of("type", "minecraft:constant", "value", tint)))));
        files.put("assets/" + space + "/items/" + name + ".json", text(new LinkedHashMap<>(Map.of("model", new TreeMap<>(Map.of("type", "minecraft:composite", "models", List.of(bucket, fluid)))))));
    }

    /** A pixel (ARGB) in a colour (ARGB): each part of one by the other's. */
    static int tinted(int pixel, int tint) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) out |= (pixel >>> shift & 255) * (tint >>> shift & 255) / 255 << shift;
        return out;
    }

    private static Map<String, Object> json(String file, Map<String, Path> content, Map<String, byte[]> made) throws IOException {
        String read = made.containsKey(file) ? new String(made.get(file), StandardCharsets.UTF_8) : content.containsKey(file) ? Files.readString(content.get(file), StandardCharsets.UTF_8) : null;
        if (read == null) return null;
        try {
            return Json.object(Json.parse(read));
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
    }

    private static byte[] text(Map<String, Object> json) {
        return (Json.write(json) + "\n").getBytes(StandardCharsets.UTF_8);
    }
}
