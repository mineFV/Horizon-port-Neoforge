package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The pictures the mod's own renderers draw in the world (DrawsRust), where Horizon's atlas has them: each by the name its Java gives
 * it, without `textures/` nor `.png`. Those it keeps outside of the folders of the blocks' atlas are put again in one of them: the
 * ones of its renderers (Mekanism's `assets/<ns>/render/`, any other folder's where it has entities Horizon draws nothing of), the
 * sprites it adds to the atlas one by one, its particles'. The sprites
 * of the blocks' folder that no model names are drawn by its code too; and the game's fluids.
 */
final class WorldTextures {
    private WorldTextures() {}

    /** The package's files, each from which of the content's; and each picture by the name the mod's code gives it, with its sprite. */
    record Read(Map<String, Path> files, Map<String, String> pictures) {}

    /** Where they are put again, in the mod's textures. */
    static final String FOLDER = "block/horizon_port/";
    private static final Pattern RENDERED = Pattern.compile("assets/([a-z0-9_.-]+)/(render/.+)\\.png"), PARTICLES = Pattern.compile("assets/([a-z0-9_.-]+)/particles/.+\\.json"),
            ARMOUR = Pattern.compile("assets/([a-z0-9_.-]+)/textures/entity/equipment/humanoid(|_leggings)/([a-z0-9_.-]+)\\.png"), ATLASES = Pattern.compile("assets/([a-z0-9_.-]+)/atlases/.+\\.json"),
            BLOCKS = Pattern.compile("assets/([a-z0-9_.-]+)/textures/((?:block|item)/.+)\\.png"), MODELS = Pattern.compile("assets/[a-z0-9_.-]+/models/.+\\.(?:json|mtl)"),
            NAMED = Pattern.compile("([a-z0-9_.-]+):((?:block|item)/[a-z0-9_./-]+)");
    private static final List<String> GAME = List.of("minecraft:block/water_still", "minecraft:block/water_flow", "minecraft:block/water_overlay", "minecraft:block/lava_still", "minecraft:block/lava_flow");

    static Read none() {
        return new Read(Map.of(), Map.of());
    }

    /** The folders of a mod's pictures that something else draws: the atlases' own, the screens', what is worn. */
    private static final Pattern ELSEWHERE = Pattern.compile("(?:block|item|gui|particle|painting|mob_effect|font|colormap|trims|map|entity/equipment|models/armor)/.*"),
            OTHERS = Pattern.compile("assets/([a-z0-9_.-]+)/textures/(.+/.+)\\.png");

    /** `alone`: the mod has entities that Horizon draws nothing of (Entities), whose renderers take any picture of its. */
    static Read of(Map<String, Path> resources, Set<String> owned, boolean alone) throws IOException {
        Map<String, Path> files = new TreeMap<>();
        Map<String, String> pictures = new TreeMap<>();
        Set<String> named = new HashSet<>();
        for (Map.Entry<String, Path> e : resources.entrySet()) {
            if (MODELS.matcher(e.getKey()).matches()) {
                Matcher m = NAMED.matcher(Files.readString(e.getValue(), StandardCharsets.UTF_8));
                while (m.find()) named.add(m.group());
            }
        }
        for (Map.Entry<String, Path> e : resources.entrySet()) {
            Matcher m = RENDERED.matcher(e.getKey());
            if (m.matches() && owned.contains(m.group(1))) again(resources, files, pictures, m.group(1), m.group(2), e.getKey());
            m = BLOCKS.matcher(e.getKey());
            if (m.matches() && owned.contains(m.group(1)) && !named.contains(m.group(1) + ":" + m.group(2))) {
                pictures.put(m.group(1) + ":" + m.group(2), m.group(1) + ":" + m.group(2));
            }
            // Its plain armour, by the name the mod's code has for each of its two pictures (ArmorMaterial.Layer), where the content has them since 1.21.2.
            m = ARMOUR.matcher(e.getKey());
            if (m.matches() && owned.contains(m.group(1))) again(resources, files, pictures, m.group(1), "models/armor/" + m.group(3) + (m.group(2).isEmpty() ? "_layer_1" : "_layer_2"), e.getKey());
            m = OTHERS.matcher(e.getKey());
            if (alone && m.matches() && owned.contains(m.group(1)) && !ELSEWHERE.matcher(m.group(2)).matches()) again(resources, files, pictures, m.group(1), m.group(2), e.getKey());
            m = PARTICLES.matcher(e.getKey());
            if (m.matches() && owned.contains(m.group(1))) {
                for (String id : listed(e.getValue(), "textures")) {
                    String space = space(id), path = "particle/" + path(id);
                    if (owned.contains(space)) again(resources, files, pictures, space, path, "assets/" + space + "/textures/" + path + ".png");
                    else pictures.put(space + ":" + path, space + ":" + path);
                }
            }
        }
        Path atlas = resources.get(ScreenTextures.ATLAS);
        if (atlas != null) {
            for (String id : singles(atlas)) {
                String space = space(id), path = path(id);
                if (owned.contains(space) && !path.startsWith("block/") && !path.startsWith("item/")) again(resources, files, pictures, space, path, "assets/" + space + "/textures/" + path + ".png");
            }
        }
        for (Map.Entry<String, Path> e : resources.entrySet()) {
            Matcher m = ATLASES.matcher(e.getKey());
            if (m.matches() && owned.contains(m.group(1))) folder(resources, files, pictures, owned, e.getValue());
        }
        if (!pictures.isEmpty()) for (String id : GAME) pictures.put(id, id);
        return new Read(files, pictures);
    }

    /** An atlas of the mod's own (Mekanism's Robits'): each picture of the folders it is made of, by the name it has there. */
    private static void folder(Map<String, Path> resources, Map<String, Path> files, Map<String, String> pictures, Set<String> owned, Path atlas) throws IOException {
        try {
            for (Object s : Json.array(Json.object(Json.parse(Files.readString(atlas, StandardCharsets.UTF_8))).get("sources"))) {
                Map<String, Object> source = Json.object(s);
                String type = Json.text(source, "type"), of = Json.text(source, "source"), prefix = Json.text(source, "prefix");
                if (type == null || of == null || prefix == null || !type.replace("minecraft:", "").equals("directory")) continue;
                for (String space : owned) {
                    String in = "assets/" + space + "/textures/" + of + "/";
                    for (String file : resources.keySet()) {
                        if (!file.startsWith(in) || !file.endsWith(".png")) continue;
                        String path = file.substring(in.length(), file.length() - ".png".length());
                        again(resources, files, pictures, space, of + "/" + path, file);
                        pictures.put(space + ":" + prefix + path, space + ":" + FOLDER + of + "/" + path);
                    }
                }
            }
        } catch (Json.Invalid e) {
            throw new IOException(atlas + " can't be read: " + e.getMessage());
        }
    }

    /** One put in the blocks' folder too, with how it is animated. */
    private static void again(Map<String, Path> resources, Map<String, Path> files, Map<String, String> pictures, String space, String path, String from) {
        Path picture = resources.get(from), animated = resources.get(from + ".mcmeta");
        if (picture == null) return;
        String to = "assets/" + space + "/textures/" + FOLDER + path + ".png";
        files.put(to, picture);
        if (animated != null) files.put(to + ".mcmeta", animated);
        pictures.put(space + ":" + path, space + ":" + FOLDER + path);
    }

    private static String space(String id) {
        int colon = id.indexOf(':');
        return colon < 0 ? "minecraft" : id.substring(0, colon);
    }

    private static String path(String id) {
        return id.substring(id.indexOf(':') + 1);
    }

    /** The texts of a list of a file's. */
    private static Set<String> listed(Path file, String key) throws IOException {
        Set<String> out = new TreeSet<>();
        try {
            for (Object o : Json.array(Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).get(key))) if (o instanceof String s) out.add(s);
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        return out;
    }

    /** The sprites an atlas's file names one by one. */
    private static Set<String> singles(Path file) throws IOException {
        Set<String> out = new TreeSet<>();
        try {
            for (Object s : Json.array(Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).get("sources"))) {
                Map<String, Object> source = Json.object(s);
                String type = Json.text(source, "type"), id = Json.text(source, "resource");
                if (type != null && id != null && type.replace("minecraft:", "").equals("single")) out.add(id);
            }
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        return out;
    }

    /** NeoForge's own white picture, which it draws a model's faces of no picture with (an OBJ material with no map_Kd: two of Mekanism's MekaSuit). */
    private static final String WHITE = "neoforge:white";

    /** With one like it among the package's own, for a mod whose renderers draw in the world. */
    static Read white(String id, Read read, Map<String, byte[]> made) throws IOException {
        if (read.pictures().isEmpty()) return read;
        java.awt.image.BufferedImage white = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) white.setRGB(x, y, -1);
        java.io.ByteArrayOutputStream png = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(white, "png", png);
        made.put("assets/" + id + "/textures/" + FOLDER + "white.png", png.toByteArray());
        Map<String, String> pictures = new TreeMap<>(read.pictures());
        pictures.put(WHITE, id + ":" + FOLDER + "white");
        return new Read(read.files(), pictures);
    }

    /** The end of the name of a picture put in a square (squared). */
    static final String SQUARE = "_square";

    /**
     * Of a sprite wider than high the blocks' atlas takes the first square alone (seen in the game with Mekanism's jetpack.png, 128 by 64: 2026-12-24): each is written again in a square of its width, at
     * its top. By their sprite, how much of the square they fill; their files are added to `made`.
     */
    static Map<String, Double> squared(Read read, Map<String, byte[]> made) throws IOException {
        Map<String, Double> out = new TreeMap<>();
        for (Map.Entry<String, Path> e : read.files().entrySet()) {
            String file = e.getKey();
            if (!file.endsWith(".png") || read.files().containsKey(file + ".mcmeta")) continue;
            java.awt.image.BufferedImage picture = javax.imageio.ImageIO.read(e.getValue().toFile());
            if (picture == null || picture.getWidth() <= picture.getHeight()) continue;
            java.awt.image.BufferedImage square = new java.awt.image.BufferedImage(picture.getWidth(), picture.getWidth(), java.awt.image.BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < picture.getHeight(); y++) for (int x = 0; x < picture.getWidth(); x++) square.setRGB(x, y, picture.getRGB(x, y));
            java.io.ByteArrayOutputStream png = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(square, "png", png);
            String name = file.substring(0, file.length() - ".png".length());
            made.put(name + SQUARE + ".png", png.toByteArray());
            String[] parts = name.split("/", 4);
            out.put(parts[1] + ":" + parts[3], picture.getHeight() / (double) picture.getWidth());
        }
        return out;
    }

    /** `types.rs`'s table of them. */
    static String table(Read read, Map<String, Double> squared) {
        StringBuilder b = new StringBuilder();
        b.append("/// The pictures the mod's own renderers may draw in the world (draws.rs), by the name its Java gives each, without `textures/`\n");
        b.append("/// nor `.png`, in their order; and the sprite of Horizon's blocks' atlas each is.\n");
        b.append("pub const PAINTED: &[(&str, &str)] = &[\n");
        read.pictures().forEach((name, sprite) -> b.append("    (").append(Machines.rust(name)).append(", ").append(Machines.rust(sprite)).append("),\n"));
        b.append("];\n\n/// The sprites wider than high, of which the atlas has the first square alone: each is there whole too, its name with `").append(SQUARE).append("` after it, at the top of a square;\n");
        b.append("/// and how much of its height it fills.\n");
        b.append("pub const SQUARED: &[(&str, f32)] = &[\n");
        squared.forEach((sprite, high) -> b.append("    (").append(Machines.rust(sprite)).append(", ").append(high).append("),\n"));
        return b.append("];\n").toString();
    }
}
