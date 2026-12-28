package horizonneo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * The report, on the first made-up mod's jar (the program's second argument): the status each part
 * gets, and the two files.
 */
final class ReportTest {
    private ReportTest() {}

    public static void main(String[] args) throws Exception {
        Checks c = new Checks("report");
        ModJar jar = ModJar.open(Path.of(args[1]));
        NeoForgeFrontend frontend = NeoForgeFrontend.read(jar);
        Analysis a = Analyzer.analyze(jar, frontend, BusFacts.documented());

        Report analysed = new Report(jar, frontend, a, null);

        // What becomes of each part, before it is converted: never more than what is known.
        List<Report.Feature> features = analysed.features();
        c.same("the block whose class has behaviour: content, and its class's Java", "content", feature(features, "ModRegistry.SPINNING_BLOCK").status());
        c.yes("with what it does", feature(features, "ModRegistry.SPINNING_BLOCK").note().contains("Its class has behaviour of its own (stepOn"));
        c.same("a block of the game's own class is content", "content", feature(features, "ModRegistry.COMPASS_BLOCK").status());
        c.same("something else it registers is its Java's", "translated", feature(features, "ModRegistry.DING").status());
        Report.Feature tick = feature(features, "ClientEvents.onClientTick");
        c.yes("a listener whose event the stand-ins send runs", tick.status().equals("translated"));
        Report.Feature unheard = feature(features, "ServerEvents.onLogin");
        c.yes("one whose event nothing sends doesn't, and that is said", unheard.status().equals("left-out") == analysed.unsent().contains("PlayerEvent.PlayerLoggedInEvent"));
        c.same("a listener NeoForge never calls is nothing to convert", "info", feature(features, "ClientEvents.notStatic").status());
        c.yes("one that only looks unregistered still counts", feature(features, "Orphan.onTick").note().startsWith("No registration that covers it was found"));
        c.same("a screen of its own is its Java's", "translated", feature(features, "com.example.pocketcompass.CompassScreen").status());
        c.same("a Mixin class no config lists is nothing to convert", "info", feature(features, "com.example.pocketcompass.mixin.UnlistedMixin").status());
        Report.Feature injector = feature(features, "com.example.pocketcompass.mixin.MinecraftMixin.pocketcompass$onTick");
        c.yes("one into the game's code is left out, with why", injector.status().equals("left-out") && injector.note().contains("which Horizon doesn't have"));
        c.same("an access transformer is nothing to convert", "info", feature(features, "META-INF/accesstransformer.cfg").status());
        c.same("a config is its Java's", "translated", feature(features, "Config.SPEC").status());
        c.same("the jar's resources are content", "1 asset file, 1 data file", feature(features, "the jar's resources").detail());

        // The same once converted, by a made-up outcome: one class translated in part, one not at all, a content that declares one block.
        String client = "com/example/pocketcompass/ClientEvents", mod = "com/example/pocketcompass/PocketCompass";
        JarRust.Id translated = new JarRust.Id(client, "onClientTick", "()V");
        JarRust.Result java = new JarRust.Result(3, Map.of(translated, "f_1"), Map.of(new JarRust.Id(client, "other", "()V"), "why", new JarRust.Id(mod, "<init>", "()V"), "why"), "", Map.of(), Map.of(),
                Map.of(), Map.of(translated, Map.of(4, "refuses")), Map.of());
        Content.Result content = new Content.Result("packed", "pocketcompass.hmod", "content", 2, null, List.of(), List.of(),
                List.of(new Content.Declared("block", "pocketcompass:compass_block", "minecraft:stone", true)), List.of(), Map.of(), "packed", new Content.Oracle(Map.of(), Map.of()));
        Report converted = new Report(jar, frontend, a, new Port.Outcome(content, java, null));
        List<Report.Feature> after = converted.features();
        c.yes("how much of a class is translated", feature(after, "ClientEvents.onClientTick").note().contains("1 of its 2 methods is translated, 1 instruction of which refuses when run"));
        c.same("a class none of whose methods is: left out", "left-out", feature(after, "com.example.pocketcompass.PocketCompass").status());
        c.yes("a block the content declares, with the mod's numbers", feature(after, "ModRegistry.COMPASS_BLOCK").note().startsWith("Declared in `pocketcompass.hmod`, on `minecraft:stone`, with the mod's own numbers"));
        c.same("one it doesn't: left out", "left-out", feature(after, "ModRegistry.SPINNING_BLOCK").status());
        c.yes("the conversion in the report", converted.markdown().contains("- Java: 1 of 3 methods translated to Rust; 1 instruction of theirs refuses when run (`translation.md` lists each).\n"));
        c.same("and in its JSON", "{methods=3, translated=1, refusingInstructions=1}", Json.object(converted.json().get("conversion")).get("java").toString());

        Map<String, Integer> counts = Report.counts(features);
        c.same("every part has one of the four statuses", features.size(), counts.values().stream().mapToInt(Integer::intValue).sum());
        c.same("the line for the terminal", "Pocket Compass 1.2.3: 13 classes, 2 @Mod classes, 14 event listeners, 6 registrations, 2 Mixin classes "
                + "(" + counts.get("translated") + " translated, " + counts.get("content") + " content, " + counts.get("left-out") + " left-out, " + counts.get("info") + " info)", analysed.summary());

        // report.json: what it writes reads back as JSON, with every part in it.
        Map<String, Object> json = Json.object(Json.parse(Json.write(analysed.json())));
        c.same("the tool and the schema", List.of("horizon-port-neoforge", 1L), List.of(json.get("tool"), json.get("schema")));
        c.same("the mod", List.of("pocketcompass", "Pocket Compass", "1.2.3", "MIT"), List.of(Json.text(Json.object(json.get("mod")), "id"),
                Json.text(Json.object(json.get("mod")), "name"), Json.text(Json.object(json.get("mod")), "version"), Json.text(Json.object(json.get("mod")), "license")));
        c.same("its sections' sizes", List.of(2, 14, 3, 1, 2, 1, 2, 1, 3),
                List.of(size(json, "entryPoints"), size(json, "listeners"), size(json, "registries"), size(json, "configs"), size(json, "mixins"),
                        size(json, "accessTransformers"), size(json, "gameClasses"), size(json, "apiAreas"), size(json, "dependencies")));
        c.same("one row for each part", features.size(), size(json, "features"));
        Map<String, Object> first = Json.object(Json.array(json.get("listeners")).get(0));
        c.same("a listener's event, as Java tools name classes", "net.neoforged.neoforge.client.event.ClientTickEvent$Post", first.get("event"));
        c.same("whether something sends it", true, first.get("sent"));
        c.same("the counts", counts.toString(), json.get("counts").toString());

        // report.md
        String markdown = analysed.markdown();
        c.yes("it says how the jar was read", markdown.contains("Nothing was decompiled, and nothing of the mod was run."));
        c.yes("a listener that isn't registered says so in its row",
                markdown.contains("| `ClientEvents.notStatic` | not registered (@EventBusSubscriber on ClientEvents) | info |"));
        c.yes("it says why some buses aren't known, and how to have them read", markdown.contains("The bus of 5 listeners isn't known.") && markdown.contains("`--neoforge-jar`"));
        c.yes("no warnings, no Warnings section", !markdown.contains("## Warnings"));

        // Both files, in a folder that doesn't exist yet.
        Path dir = Files.createTempDirectory("report-test-");
        try {
            analysed.write(dir.resolve("deep/er"));
            c.yes("report.md and report.json are written", Files.isRegularFile(dir.resolve("deep/er/report.md")) && Files.isRegularFile(dir.resolve("deep/er/report.json")));
            c.same("report.md is the markdown", markdown, Files.readString(dir.resolve("deep/er/report.md")));
        } finally {
            Files.deleteIfExists(dir.resolve("deep/er/report.md"));
            Files.deleteIfExists(dir.resolve("deep/er/report.json"));
            Files.deleteIfExists(dir.resolve("deep/er"));
            Files.deleteIfExists(dir.resolve("deep"));
            Files.deleteIfExists(dir);
        }

        // A mod with no code to speak of: every section still says something.
        Analysis empty = new Analysis(new Analysis.Census(0, 0, 0), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), false, List.of(), List.of());
        Report nothing = new Report(jar, frontend, empty, null);
        String bare = nothing.markdown();
        c.yes("no @Mod class", bare.contains("No class has `@Mod`"));
        c.yes("no listener, registry, config or Mixin", bare.contains("## Event listeners\n\nNone.\n") && bare.contains("No `DeferredRegister`.")
                && bare.contains("None registered.") && bare.contains("## Mixins\n\nNone.\n") && bare.contains("## Access transformers\n\nNone.\n"));
        c.same("its line for the terminal", "Pocket Compass 1.2.3: 0 classes, 0 @Mod classes, 0 event listeners, 0 registrations, 0 Mixin classes", nothing.summary());
        c.same("no part at all", List.of(), nothing.features());

        System.exit(c.done());
    }

    private static Report.Feature feature(List<Report.Feature> features, String source) {
        return features.stream().filter(f -> f.source().equals(source)).findFirst().orElseThrow();
    }

    private static int size(Map<String, Object> json, String key) {
        return Json.array(json.get(key)).size();
    }
}
