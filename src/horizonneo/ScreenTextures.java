package horizonneo;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The textures the mod's own screens draw (ScreensRust), where Horizon's screens find a mod's: under `textures/gui/`. The mod's
 * interface textures, which it keeps in `assets/<ns>/gui/` (Mekanism's, by their name with it), and the sprites it adds to the
 * blocks' atlas one by one for no model (its fluids', its chemicals': `assets/minecraft/atlases/blocks.json`), which its gauges draw.
 */
final class ScreenTextures {
    private ScreenTextures() {}

    /** A sprite of the blocks' atlas: its name, the texture Horizon draws for it, its frames one under the other and how many ticks each is shown. */
    record Sprite(String id, String texture, int frames, int time) {}

    /** The package's files, each from which of the content's, the atlas's sprites, and the size of each interface texture, by the name the mod's code gives it. */
    record Read(Map<String, Path> files, List<Sprite> atlas, Map<String, int[]> sizes) {}

    private static final Pattern INTERFACE = Pattern.compile("assets/([a-z0-9_.-]+)/gui/(.+\\.png)");
    private static final String ATLAS = "assets/minecraft/atlases/blocks.json";

    static Read of(Map<String, Path> resources, Set<String> owned) throws IOException {
        Map<String, Path> files = new TreeMap<>();
        List<Sprite> atlas = new ArrayList<>();
        Map<String, int[]> sizes = new TreeMap<>();
        for (Map.Entry<String, Path> e : resources.entrySet()) {
            Matcher m = INTERFACE.matcher(e.getKey());
            if (!m.matches() || !owned.contains(m.group(1))) continue;
            files.put("assets/" + m.group(1) + "/textures/gui/" + m.group(2), e.getValue());
            sizes.put(m.group(1) + ":gui/" + m.group(2), size(e.getValue()));
        }
        Path listed = resources.get(ATLAS);
        if (listed == null) return new Read(files, atlas, sizes);
        try {
            for (Object s : Json.array(Json.object(Json.parse(Files.readString(listed, StandardCharsets.UTF_8))).get("sources"))) {
                Map<String, Object> source = Json.object(s);
                String type = Json.text(source, "type"), id = Json.text(source, "resource");
                if (type == null || id == null || !type.replace("minecraft:", "").equals("single")) continue;
                int colon = id.indexOf(':');
                String space = colon < 0 ? "minecraft" : id.substring(0, colon), path = id.substring(colon + 1);
                Path texture = resources.get("assets/" + space + "/textures/" + path + ".png");
                if (!owned.contains(space) || texture == null || path.startsWith("entity/")) continue;
                String to = path.startsWith("gui/") ? path : "gui/" + path;
                files.put("assets/" + space + "/textures/" + to + ".png", texture);
                atlas.add(sprite(space + ":" + path, space + ":" + to, texture, resources.get("assets/" + space + "/textures/" + path + ".png.mcmeta")));
            }
        } catch (Json.Invalid e) {
            throw new IOException(listed + " can't be read: " + e.getMessage());
        }
        return new Read(files, atlas, sizes);
    }

    /** An animated texture (its .mcmeta says so) is its frames one under the other, each as high as it is wide unless it says so. */
    private static Sprite sprite(String id, String texture, Path png, Path meta) throws IOException {
        if (meta == null) return new Sprite(id, texture, 1, 1);
        int[] size = size(png);
        try {
            Object animation = Json.object(Json.parse(Files.readString(meta, StandardCharsets.UTF_8))).get("animation");
            if (!(animation instanceof Map<?, ?> a)) return new Sprite(id, texture, 1, 1);
            int height = a.get("height") instanceof Number n ? n.intValue() : size[0];
            int time = a.get("frametime") instanceof Number n ? n.intValue() : 1;
            return new Sprite(id, texture, Math.max(1, height == 0 ? 1 : size[1] / height), Math.max(1, time));
        } catch (Json.Invalid e) {
            throw new IOException(meta + " can't be read: " + e.getMessage());
        }
    }

    /** A PNG's width and height, from its first chunk. */
    static int[] size(Path png) throws IOException {
        byte[] head;
        try (InputStream in = Files.newInputStream(png)) {
            head = in.readNBytes(24);
        }
        if (head.length < 24 || head[1] != 'P' || head[2] != 'N' || head[3] != 'G') throw new IOException(png + " isn't a PNG");
        return new int[] {number(head, 16), number(head, 20)};
    }

    private static int number(byte[] b, int at) {
        return (b[at] & 255) << 24 | (b[at + 1] & 255) << 16 | (b[at + 2] & 255) << 8 | b[at + 3] & 255;
    }
}
