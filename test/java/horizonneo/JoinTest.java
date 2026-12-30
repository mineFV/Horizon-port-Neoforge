package horizonneo;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/** `join`: two mods in one jar, each with its own words; what they both have under one name; what is refused. */
public final class JoinTest {
    public static void main(String[] args) throws Exception {
        Checks c = new Checks("Join");
        Path dir = Files.createTempDirectory("join-test-");
        try {
            Map<String, String> one = new LinkedHashMap<>(), two = new LinkedHashMap<>();
            one.put("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\nImplementation-Version: 1.5\n\n");
            one.put(ModsToml.PATH, """
                    modLoader = "javafml"
                    loaderVersion = "[1,)"
                    license = "MIT"
                    [[mods]]
                    modId = "one"
                    version = "${file.jarVersion}"
                    displayName = "One \\"quoted\\""
                    [[dependencies.one]]
                    modId = "two"
                    type = "required"
                    ordering = "AFTER"
                    """);
            one.put("a/One.class", "one");
            one.put("a/Same.class", "same");
            one.put("LICENSE", "one's");
            one.put("META-INF/accesstransformer.cfg", "public a.X");
            one.put("META-INF/services/a.S", "a.One");
            one.put("data/c/tags/item/t.json", "{\"values\":[\"one:x\",\"c:both\"]}");
            one.put("assets/one/lang/en_us.json", "{\"a\":\"one\"}");
            two.put("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\nImplementation-Version: 2.0\n\n");
            two.put(ModsToml.PATH, """
                    modLoader = "javafml"
                    license = "LGPL-3.0"
                    [[mods]]
                    modId = "two"
                    version = "${file.jarVersion}"
                    [[mixins]]
                    config = "two.mixins.json"
                    """);
            two.put("b/Two.class", "two");
            two.put("a/Same.class", "same");
            two.put("LICENSE", "two's");
            two.put("META-INF/accesstransformer.cfg", "public b.Y");
            two.put("META-INF/services/a.S", "b.Two");
            two.put("META-INF/TWO.SF", "signed");
            two.put("data/c/tags/item/t.json", "{\"values\":[\"two:y\",\"c:both\"]}");
            ModJar first = jar(dir.resolve("one.jar"), one), second = jar(dir.resolve("two.jar"), two);
            Path both = dir.resolve("both.jar");
            ByteArrayOutputStream said = new ByteArrayOutputStream();
            Join.run(List.of(first, second), both, new PrintStream(said, true, StandardCharsets.UTF_8));
            c.yes("said, with their licences", said.toString(StandardCharsets.UTF_8).contains("Joined one, two in ") && said.toString(StandardCharsets.UTF_8).contains("(MIT; LGPL-3.0)"));

            ModJar joined = ModJar.open(both);
            ModsToml toml = ModsToml.read(joined.modsToml(), joined.jarVersion());
            c.same("each with its own version", List.of("one 1.5 One \"quoted\"", "two 2.0 two"), toml.mods().stream().map(m -> m.modId() + " " + m.version() + " " + m.displayName()).toList());
            c.same("the one the other goes after loaded first", List.of("two", "one"), toml.loading().stream().map(ModsToml.Mod::modId).toList());
            c.same("the package's own is the first given", "one", NeoForgeFrontend.read(joined).info().id());
            c.same("what the others say too", List.of("two.mixins.json"), toml.mixins().stream().map(ModsToml.MixinConfig::config).toList());
            c.same("each's access transformers, under a name of its own", List.of("public a.X", "public b.Y"), toml.accessTransformers().stream().map(f -> text(both, f)).toList());
            c.same("services one under the other", "a.One\nb.Two", text(both, "META-INF/services/a.S"));
            c.same("tags joined", "[one:x, c:both, two:y]", String.valueOf(Json.object(Json.parse(text(both, "data/c/tags/item/t.json"))).get("values")));
            c.same("the first's licence at the root, the other's under its name", List.of("one's", "two's"), List.of(text(both, "LICENSE"), text(both, "META-INF/joined/two/LICENSE")));
            c.yes("no signature, and the same class once", text(both, "META-INF/TWO.SF") == null && text(both, "a/Same.class").equals("same") && text(both, "b/Two.class").equals("two"));
            Join.run(List.of(first, second), dir.resolve("again.jar"), new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
            c.yes("the same bytes each time", Files.mismatch(both, dir.resolve("again.jar")) == -1);

            two.put("a/Same.class", "another");
            ModJar other = jar(dir.resolve("other.jar"), two);
            c.yes("a class they don't agree on refused", refused(List.of(first, other), dir.resolve("x.jar")).contains("a/Same.class is in one.jar and in other.jar, and they differ"));
            c.yes("a mod given twice refused", refused(List.of(first, first), dir.resolve("x.jar")).contains("one is given twice"));
            c.yes("nothing written over", refused(List.of(first, second), both).contains("already there"));
        } finally {
            Port.delete(dir);
        }
        System.exit(c.done());
    }

    private static String refused(List<ModJar> jars, Path to) throws Exception {
        try {
            Join.run(jars, to, new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
            return "";
        } catch (IOException e) {
            return e.getMessage();
        }
    }

    private static ModJar jar(Path to, Map<String, String> files) throws IOException {
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(to))) {
            for (Map.Entry<String, String> e : files.entrySet()) {
                zip.putNextEntry(new ZipEntry(e.getKey()));
                zip.write(e.getValue().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return ModJar.open(to);
    }

    private static String text(Path jar, String name) {
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            ZipEntry e = zip.getEntry(name);
            return e == null ? null : new String(zip.getInputStream(e).readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
