package horizonneo;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** The mod's own screens in an SDK package: where Horizon finds the textures they draw (ScreenTextures), and `screens.rs` (ScreensRust). */
final class ScreensTest {
    private ScreensTest() {}

    /** A PNG's first chunk, all that is read of one: its size. */
    static byte[] png(int width, int height) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeLong(0x89504E470D0A1A0AL);
        out.writeInt(13);
        out.writeBytes("IHDR");
        out.writeInt(width);
        out.writeInt(height);
        out.write(new byte[] {8, 6, 0, 0, 0});
        return bytes.toByteArray();
    }

    public static void main(String[] args) throws IOException {
        Checks c = new Checks("the mod's own screens");
        Path dir = Files.createTempDirectory("screens-test");
        try {
            Map<String, Path> resources = new TreeMap<>();
            Map<String, byte[]> files = new TreeMap<>();
            files.put("assets/m/gui/button/power.png", png(16, 32));
            files.put("assets/other/gui/theirs.png", png(16, 16));
            files.put("assets/m/textures/liquid/energy.png", png(16, 64));
            files.put("assets/m/textures/liquid/energy.png.mcmeta", "{\"animation\": {\"frametime\": 3}}".getBytes());
            files.put("assets/m/textures/liquid/wide.png", png(32, 64));
            files.put("assets/m/textures/liquid/wide.png.mcmeta", "{\"animation\": {\"height\": 16}}".getBytes());
            files.put("assets/m/textures/liquid/still.png", png(16, 16));
            files.put("assets/m/textures/gui/inside.png", png(16, 16));
            files.put("assets/m/textures/entity/robot.png", png(64, 64));
            files.put("assets/other/textures/liquid/theirs.png", png(16, 16));
            files.put("assets/minecraft/atlases/blocks.json", ("{\"sources\": [{\"type\": \"minecraft:single\", \"resource\": \"m:liquid/energy\"}, {\"type\": \"single\", \"resource\": \"m:liquid/wide\"},"
                    + "{\"type\": \"single\", \"resource\": \"m:liquid/still\"}, {\"type\": \"single\", \"resource\": \"m:gui/inside\"}, {\"type\": \"single\", \"resource\": \"m:entity/robot\"},"
                    + "{\"type\": \"single\", \"resource\": \"other:liquid/theirs\"}, {\"type\": \"single\", \"resource\": \"m:liquid/missing\"}, {\"type\": \"directory\", \"source\": \"liquid\", \"prefix\": \"liquid/\"}]}").getBytes());
            for (Map.Entry<String, byte[]> e : files.entrySet()) {
                Path file = dir.resolve(e.getKey());
                Files.createDirectories(file.getParent());
                Files.write(file, e.getValue());
                resources.put(e.getKey(), file);
            }
            ScreenTextures.Read read = ScreenTextures.of(resources, Set.of("m"));
            c.same("the mod's interface textures and its atlas's sprites, where Horizon's screens find a mod's; no other mod's, none of an entity's",
                    List.of("assets/m/textures/gui/button/power.png", "assets/m/textures/gui/inside.png", "assets/m/textures/gui/liquid/energy.png", "assets/m/textures/gui/liquid/still.png", "assets/m/textures/gui/liquid/wide.png"),
                    List.copyOf(read.files().keySet()));
            c.same("each from the content's own file", dir.resolve("assets/m/textures/liquid/energy.png"), read.files().get("assets/m/textures/gui/liquid/energy.png"));
            c.same("each sprite with its frames, as high as wide unless its file says otherwise, and their time", List.of(new ScreenTextures.Sprite("m:liquid/energy", "m:gui/liquid/energy", 4, 3),
                    new ScreenTextures.Sprite("m:liquid/wide", "m:gui/liquid/wide", 4, 1), new ScreenTextures.Sprite("m:liquid/still", "m:gui/liquid/still", 1, 1),
                    new ScreenTextures.Sprite("m:gui/inside", "m:gui/inside", 1, 1)), read.atlas());
            c.same("the size of each interface texture, by the name the mod's code gives it", "m:gui/button/power.png 16x32", read.sizes().entrySet().stream()
                    .map(e -> e.getKey() + " " + e.getValue()[0] + "x" + e.getValue()[1]).collect(java.util.stream.Collectors.joining(", ")));
            String table = SdkRust.types(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), new SdkPack.ItemLooks(List.of(), List.of()), List.of(), List.of(), List.of(), Map.of(), read);
            c.yes("both written for screens.rs", table.contains("pub const TEXTURES: &[(&str, u32, u32)] = &[\n    (\"m:gui/button/power.png\", 16, 32),\n];\n")
                    && table.contains("    (\"m:liquid/energy\", \"m:gui/liquid/energy\", 4, 3),\n"));
            resources.remove("assets/minecraft/atlases/blocks.json");
            c.same("a mod that adds none to the atlas", List.of(), ScreenTextures.of(resources, Set.of("m")).atlas());
        } finally {
            Checks.delete(dir);
        }

        String rs = ScreensRust.module("m");
            c.yes("in another game, a menu laid out before its server's word of it is read is the mod's own too: its title once", rs.contains("return now.or_else(|| lock(&SIZES).get(block).copied()).or(Some([0, 0]));"));
        c.yes("no placeholder left", !rs.contains("{MOD}"));
        c.yes("a frame asked of the mod's Java once, with the stack on the cursor, painted on both sides of the slots", rs.contains("bridge::screen(")
                && rs.contains("paint(host, &mut *event.draw, &made.under, shift);") && rs.contains("open.over = made.over;"));
        c.yes("the plain panel when it can't draw", rs.contains("lock(&OPEN).over.clear();") && rs.contains("plain(host, event);"));
        c.yes("a click on a slot of the mod's own, sent to its server at the client's next tick", rs.contains("\"menubutton\" => {") && rs.contains("lock(&BUTTONS).push(about.parse().ok()?);")
                && rs.contains("menu.click_button(host, number)"));
        c.yes("tiles of one texel side by side painted as one", rs.contains("for (i, joined) in joined(pieces) {") && rs.contains("types::TEXTURES.binary_search_by(|t| t.0.cmp(id))"));
        c.yes("the game's own sprites (water, lava) by their names in the atlas", rs.contains("GuiDraw::AtlasSprite {") && rs.contains("types::moved(id.strip_prefix(\"minecraft:\").unwrap_or(id))"));
        c.yes("one that is the interface's now, as such", rs.contains("Some(sprite) => GuiDraw::Sprite {") && rs.contains("is.strip_prefix(\"gui/sprites/\")"));
        System.exit(c.done());
    }
}
