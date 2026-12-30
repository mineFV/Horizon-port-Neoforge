package horizonneo;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * `pack --sdk <folder>`: a bundle as an SDK package, the native mod format Horizon's launcher builds since about
 * 2026-11-18 (it leaves a `.hnmod` out: "Made for the old native mod format"). One folder, and the same files as
 * `<mod id>.hmod`, flat (docs/modding/src/how-to/native-mods/02-the-package.md at f1bb66f): the content's manifest with
 * `[native]` pinned to the SDK's build, its assets/ and data/, a Cargo crate on `horizon-mod-api`, and the code
 * (`port`'s sdk/java.rs, the translation, bridge.rs and types.json; lib.rs and types.rs written here, SdkRust).
 *
 * The pins are the SDK's own (`sdk.json`, as the launcher keeps it: `native/sdk/<commit>/` in its folder): the build's
 * commit and game, the mixins' revision; its content API must be the content's. A type whose id or blocks the package
 * can't claim is left out, with why: the game refuses such a declaration and then doesn't start. Horizon's package rules
 * (crates/horizon-mod-package at f1bb66f) are checked here, by reading. No `uses.json` is written: the package says
 * nothing of what it uses, so the launcher builds it on its pinned build alone. Nothing is compiled or installed.
 */
final class SdkPack {
    /** sdk: the SDK's folder (its sdk.json). out: where the package's folder and file go, null for the bundle's sdk/. */
    record Options(Path sdk, Path out) {}

    /** Horizon's limits (crates/horizon-mod-package at f1bb66f): the sources, and the content's files. */
    static final int MAX_SOURCES = 511, MAX_CONTENT_FILES = 65_536;
    static final long MAX_SOURCE_BYTES = 64L << 20, MAX_CONTENT_FILE = 16L << 20, MAX_CONTENT_BYTES = 512L << 20;

    /** The dependency the launcher recognizes as its own SDK (launcher/src/native_mods/api.rs, E_SDK_SOURCE). */
    static final String SDK_DEPENDENCY = "horizon-mod-api = { path = \".horizon/sdk/api/crates/horizon-mod-api\" }";

    private static final Pattern COMMIT = Pattern.compile("[0-9a-f]{40}");
    private static final Pattern ID = Pattern.compile("[a-z0-9_]{1,64}");
    private static final Pattern SEMVER = Pattern.compile("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)");

    private SdkPack() {}

    static int run(Path bundle, Options o, PrintStream out) throws IOException {
        List<String> why = new ArrayList<>();

        // The SDK: the build the package is pinned to.
        Path sdkFile = o.sdk().resolve("sdk.json");
        Map<String, Object> sdk = null;
        if (!Files.isRegularFile(sdkFile)) {
            why.add(o.sdk() + " has no sdk.json: give the SDK's folder, as the launcher keeps it (native/sdk/<commit>/ in its folder, empty until it first builds a native mod for that version)");
        } else {
            try {
                sdk = Json.object(Json.parse(Files.readString(sdkFile, StandardCharsets.UTF_8)));
            } catch (Json.Invalid e) {
                why.add(sdkFile + " can't be read: " + e.getMessage());
            }
        }
        String commit = null, game = null, mixins = null, contentApi = null;
        if (sdk != null) {
            Map<String, Object> build = Json.object(sdk.get("build")), mixin = Json.object(sdk.get("mixins"));
            commit = Json.text(build, "commit");
            game = Json.text(build, "game");
            mixins = Json.text(mixin, "rev");
            contentApi = Json.text(sdk, "content_api");
            if (!(sdk.get("schema") instanceof Number n) || n.intValue() != 1) why.add("sdk.json isn't of schema 1, the one this tool reads");
            if (commit == null || !COMMIT.matcher(commit).matches()) why.add("sdk.json names no build commit (`build.commit`)");
            if (game == null || game.isEmpty()) why.add("sdk.json names no game version (`build.game`)");
            if (mixins == null || !COMMIT.matcher(mixins).matches()) why.add("sdk.json names no mixins revision (`mixins.rev`)");
            if (contentApi == null) why.add("sdk.json names no content API (`content_api`)");
        }

        // The content, and the code `port` wrote.
        Path content = bundle.resolve(Content.FOLDER);
        Path manifestFile = content.resolve("horizon-mod.toml");
        String manifest = null, id = null, name = null, version = null;
        Set<String> owned = new TreeSet<>();
        if (!Files.isRegularFile(manifestFile)) {
            why.add("the bundle has no " + Content.FOLDER + "/horizon-mod.toml: `port` writes the content there when it is packed (a content mod left in "
                    + Content.TODO_FOLDER + "/ isn't)");
        } else {
            manifest = Files.readString(manifestFile, StandardCharsets.UTF_8);
            try {
                Map<String, Object> root = Toml.parse(manifest).root();
                id = Toml.text(root, "id");
                name = Toml.text(root, "name");
                version = Toml.text(root, "version");
                String api = Toml.text(root, "api");
                if (id == null || !ID.matcher(id).matches()) why.add("the content's id isn't one Horizon takes: a-z, 0-9 and _, 64 characters at most");
                if (version == null || version.isEmpty()) why.add("the content's manifest has no version");
                if (contentApi != null && !contentApi.equals(api)) why.add("the content is for the content API " + api + " and this SDK's is " + contentApi);
                if (root.containsKey("native") || root.containsKey("wasm")) why.add("the content's manifest already has a [native] or [wasm] table");
                if (id != null) owned.add(id);
                if (root.get("namespaces") != null) owned.addAll(Toml.texts(root.get("namespaces")));
            } catch (Toml.Problem e) {
                why.add(manifestFile + " can't be read: " + e.getMessage());
            }
        }
        Path code = bundle.resolve(Machines.SDK_FOLDER);
        Path bridge = code.resolve("bridge.rs"), typesFile = code.resolve("types.json"), translation = code.resolve(Machines.JAVA);
        if (!Files.isRegularFile(bridge) || !Files.isRegularFile(typesFile) || !Files.isRegularFile(translation)) {
            why.add("the bundle hasn't the mod's code, " + Machines.SDK_FOLDER + "/" + Machines.JAVA + ", bridge.rs and types.json: `port` writes them when it is given --facts with dump's "
                    + "machines file, and can translate the mod's own object");
        }
        if (!why.isEmpty()) return refused(why, out);

        // The types the package can claim: its own namespaces, and blocks its content declares.
        Set<String> declared = declaredBlocks(content);
        List<SdkRust.Type> types = new ArrayList<>();
        List<SdkRust.LeftOut> leftOut = new ArrayList<>();
        try {
            for (Object t : Json.array(Json.object(Json.parse(Files.readString(typesFile, StandardCharsets.UTF_8))).get("types"))) {
                Map<String, Object> m = Json.object(t);
                String type = Json.text(m, "id");
                List<String> blocks = strings(m.get("blocks"));
                String problem = claim(type, blocks, owned, declared);
                if (problem == null) types.add(new SdkRust.Type(type, blocks, strings(m.get("ticking"))));
                else leftOut.add(new SdkRust.LeftOut(type, problem));
            }
        } catch (Json.Invalid e) {
            throw new IOException(typesFile + " can't be read: " + e.getMessage());
        }

        // The package's files, by their path in it.
        Map<String, byte[]> sources = new TreeMap<>();
        String pinned = manifest.stripTrailing() + "\n\n# The code: the mod's Java, translated, and Horizon's side of the bridge, pinned to the SDK of this build\n"
                + "# (horizon-port-neoforge's pack --sdk).\n[native]\ngame = \"" + game + "\"\nhorizon = \"" + commit + "\"\nmixins = \"" + mixins + "\"\n";
        sources.put("Cargo.toml", cargo(id, version).getBytes(StandardCharsets.UTF_8));
        sources.put(SdkRust.LIB, SdkRust.lib(id, oneLine(name == null ? id : name), oneLine(version), game).getBytes(StandardCharsets.UTF_8));
        Map<String, Path> copied = new TreeMap<>();
        sources.put(ScreensRust.FILE, ScreensRust.module(id).getBytes(StandardCharsets.UTF_8));
        sources.put(DrawsRust.FILE, DrawsRust.module(id).getBytes(StandardCharsets.UTF_8));
        sources.put(HereRust.FILE, HereRust.module(id).getBytes(StandardCharsets.UTF_8));
        sources.put(LooksRust.FILE, LooksRust.module(id).getBytes(StandardCharsets.UTF_8));
        sources.put(ToldRust.FILE, ToldRust.module(id).getBytes(StandardCharsets.UTF_8));
        sources.put(SharesRust.FILE, SharesRust.module(id).getBytes(StandardCharsets.UTF_8));
        sources.put(EntitiesRust.FILE, EntitiesRust.text(id).getBytes(StandardCharsets.UTF_8));
        sources.put(SdkRust.LEVEL_DAT, SdkRust.levelDat().getBytes(StandardCharsets.UTF_8));
        copied.put(SdkRust.BRIDGE, bridge);
        // Horizon takes 64 MiB of sources, and a large mod's translation comes near it: without its comments and its indents.
        sources.put(SdkRust.JAVA, compact(translation));
        Map<String, Path> whole = resources(content, why);
        Filtered content2 = filter(whole, owned, recipeTypes(code.resolve(RECIPES)), Worldgen.configs(code.resolve(Worldgen.CONFIGS)));
        Map<String, Path> resources = content2.kept();
        sources.put(EventsRust.FILE, EventsRust.module().getBytes(StandardCharsets.UTF_8));
        sources.put(SaysRust.FILE, SaysRust.module(id).getBytes(StandardCharsets.UTF_8));
        sources.put(BlocksRust.FILE, BlocksRust.module(id).getBytes(StandardCharsets.UTF_8));
        List<Tab> tabs = creativeTabs(code.resolve(TABS), owned, knownItems(resources));
        Map<String, byte[]> made = new TreeMap<>();
        for (Tab t : tabs) made.put(t.file(), t.text().getBytes(StandardCharsets.UTF_8));
        content2.rewritten().forEach((file, text) -> made.put(file, text.getBytes(StandardCharsets.UTF_8)));
        String advancements = advancements(resources, made);
        // The tags the mod finds in a NeoForge server that its own files don't give (ServerTags).
        ServerTags.Carried tags = ServerTags.carried(code, resources, ServerTags.gameJar(o.sdk(), game));
        tags.files().forEach((file, text) -> made.put(file, text.getBytes(StandardCharsets.UTF_8)));
        // The entity types of the mod's own (Entities): the content declares those that live.
        List<Entities.Kind> kinds = Entities.read(code.resolve(Entities.FILE), owned);
        for (Entities.Kind k : kinds) if (k.living()) made.put(Entities.file(k), Entities.text(k).getBytes(StandardCharsets.UTF_8));
        // Models drawn through a loader of the mod's that the tool knows: their static elements (Models); and the coloured faces of the blocks with a block entity.
        Set<String> entities = new TreeSet<>();
        for (SdkRust.Type t : types) entities.addAll(t.blocks());
        Models.Rewritten models = Models.rewrite(resources, entities);
        made.putAll(models.files());
        // The transmitters' shape, their arms by their state (Arms).
        List<String> armless = new ArrayList<>();
        made.putAll(Arms.files(models.transmitters().stream().map(Models.Transmitter::block).toList(), resources, made, armless));
        List<String> modelNotes = new ArrayList<>(models.notes());
        if (!armless.isEmpty()) modelNotes.add("the arms of " + String.join(", ", armless) + " can't be aimed at or stood on: their shape isn't a box in the middle");
        // The items as NeoForge has them where their template isn't: what burns, elytras (ItemContent).
        made.putAll(ItemContent.rewrite(code.resolve(ItemContent.FILE), resources));
        // The machines' menus (Menus): for the blocks whose type ticks here, whose Java keeps their slots.
        Kept kept = menus(Menus.read(code.resolve(Menus.FILE)), types, owned);
        for (Menus.Menu m : kept.menus()) made.putIfAbsent(Menus.typeFile(m.type()), Menus.typeText(m.slots(), m.gauge() != null).getBytes(StandardCharsets.UTF_8));
        // Those of the mod's menus that have no block of Horizon's under them (here.rs).
        if (kept.menus().stream().anyMatch(m -> m.gauge() != null)) {
            for (Map.Entry<String, String> e : new TreeMap<>(Menus.GAUGE_TEXTURES).entrySet()) {
                Path from = resources.get(e.getValue());
                if (from == null) why.add("the content has no " + e.getValue() + ", which an energy gauge draws");
                else made.put(e.getKey(), Files.readAllBytes(from));
            }
        }
        // What the mod's own screens draw, where Horizon's find it (ScreenTextures).
        ScreenTextures.Read drawn = kept.menus().isEmpty() ? new ScreenTextures.Read(Map.of(), List.of(), Map.of()) : ScreenTextures.of(resources, owned);
        for (Map.Entry<String, Path> e : drawn.files().entrySet()) made.putIfAbsent(e.getKey(), Files.readAllBytes(e.getValue()));
        // What the mod's own renderers draw in the world, where Horizon's atlas has it (WorldTextures), and how it is drawn (DrawsRust).
        Fluids.Read fluidTypes = Fluids.read(code);
        WorldTextures.Read world = WorldTextures.white(id, Fluids.pictures(id, fluidTypes, WorldTextures.of(resources, owned, kinds.stream().anyMatch(k -> !k.living()))), made);
        for (Map.Entry<String, Path> e : world.files().entrySet()) made.putIfAbsent(e.getKey(), Files.readAllBytes(e.getValue()));
        Map<String, Double> squared = WorldTextures.squared(world, made);
        // The words NeoForge's own language file adds to those a mod's code names (KeyModifier), as its 21.1's English one has them.
        String words = "assets/" + id + "/lang/en_us.json";
        if (resources.containsKey(words)) {
            try {
                Map<String, Object> lang = new LinkedHashMap<>(Json.object(Json.parse(Files.readString(resources.get(words), StandardCharsets.UTF_8))));
                NEOFORGE_WORDS.forEach(lang::putIfAbsent);
                for (Attribute a : itemLooks(code.resolve(ITEM_LOOKS), Set.of()).attributes()) lang.putIfAbsent("attribute.name." + id + "." + a.own(), a.word());
                made.put(words, (Json.write(lang) + "\n").getBytes(StandardCharsets.UTF_8));
            } catch (Json.Invalid e) {
                why.add(words + " can't be read: " + e.getMessage());
            }
        }
        // How the mod's items look where Minecraft 1.21.1 and NeoForge have a way Minecraft 26.3 hasn't (ItemModels).
        Set<String> stills = fluidTypes.stills();
        stills.addAll(List.of("minecraft:block/water_still", "minecraft:block/lava_still"));
        ItemModels.Made items = ItemModels.of(id, resources, whole, made, world, squared.keySet(), stills, owned);
        made.putAll(items.files());
        // The mod's own fluids, and their buckets (Fluids).
        Fluids.Made fluids = Fluids.of(fluidTypes, resources, made, world, owned);
        made.putAll(fluids.files());
        for (String file : fluids.without()) {
            resources.remove(file);
            made.remove(file);
        }
        Moved.models(resources, made);
        for (String[] shader : DrawsRust.SHADERS) made.put("assets/" + id + "/shaders/pipeline/" + shader[0] + ".wgsl", shader[1].getBytes(StandardCharsets.UTF_8));
        List<String> components = componentTypes(code.resolve(COMPONENTS), owned);
        Set<String> known = knownItems(resources);
        List<String> placed = placedItems(types, blockItems(code.resolve(BLOCK_ITEMS)), known);
        ItemLooks read = itemLooks(code.resolve(ITEM_LOOKS), known);
        // Its blocks as their own code has them (Adjusted), those the content declares.
        Map<String, Integer> own = new TreeMap<>(read.blocks());
        own.keySet().retainAll(declared);
        ItemLooks looks = new ItemLooks(read.bars(), read.tooltips(), read.uses(), own, read.attributes(), read.does());
        List<String> logged = new ArrayList<>();
        made.putAll(Adjusted.files(own, resources, made, logged));
        // The blocks that fill the other cells of its larger ones, with the shape of theirs (Cells).
        Set<String> held = new TreeSet<>();
        for (SdkRust.Type t : types) held.addAll(t.blocks());
        Cells.Made cells = Cells.of(resources, made, held);
        made.putAll(cells.files());
        // Its texts in English, which a server has (HorizonLanguage).
        String english = "assets/" + id + "/lang/en_us.json";
        String lang = "/// The mod's texts in English: what its Java reads of them on a server.\npub const LANG: &str = " + (resources.containsKey(english) || made.containsKey(english) ? "include_str!(\"../" + english + "\")" : "\"{}\"") + ";\n";
        List<Drops.Drop> drops = named(drops(types, content2), known);
        content2 = content2.done(drops);
        sources.put(SdkRust.TYPES, (SdkRust.types(types, leftOut, content2.serializers(), kept.menus(), tabs, components, placed, looks, models.transmitters(), models.layered(),
                drops, kept.bare(), drawn) + "\n" + Entities.table(kinds) + "\n" + WorldTextures.table(world, squared) + "\n" + Models.table(models.sided(), models.tinted(), items.fluidItem()) + "\n" + logged(logged) + "\n" + cells.table() + "\n" + Vibrations.table(Vibrations.read(code, owned, modelNotes)) + "\n" + Endermen.table(Endermen.read(code, owned, modelNotes)) + "\n" + lang + "\n" + advancements + "\n" + fluids.table()).getBytes(StandardCharsets.UTF_8));
        sources.put("README.md", readme(id, content2, tabs, modelNotes, kept, tags, libraries(code.resolve(LIBRARIES))).getBytes(StandardCharsets.UTF_8));
        long sourceBytes = 0;
        for (byte[] b : sources.values()) sourceBytes += b.length;
        for (Path p : copied.values()) sourceBytes += Files.size(p);
        if (sources.size() + copied.size() > MAX_SOURCES || sourceBytes > MAX_SOURCE_BYTES) {
            why.add("its sources take " + (sourceBytes >> 20) + " MiB in " + (sources.size() + copied.size()) + " files: Horizon takes 64 MiB in " + MAX_SOURCES + " at most");
        }
        Set<String> tagged = new TreeSet<>(resources.keySet());
        tagged.addAll(made.keySet());
        tagged.removeIf(n -> !n.matches("data/[^/]+/tags/.+\\.json"));
        for (String n : tagged) {
            try {
                String text = ServerTags.optional(made.containsKey(n) ? new String(made.get(n), StandardCharsets.UTF_8) : Files.readString(resources.get(n), StandardCharsets.UTF_8));
                if (text != null) made.put(n, text.getBytes(StandardCharsets.UTF_8));
            } catch (Json.Invalid e) {
                why.add(n + " can't be read: " + e.getMessage());
            }
        }
        // What a block or an item is declared like is named as Horizon's game names it: one it hasn't would keep the game from starting.
        Set<String> declaring = new TreeSet<>(resources.keySet());
        declaring.addAll(made.keySet());
        declaring.removeIf(n -> !n.matches("data/[^/]+/horizon/(block|item)/.+\\.json"));
        for (String n : declaring) {
            String text = made.containsKey(n) ? new String(made.get(n), StandardCharsets.UTF_8) : Files.readString(resources.get(n), StandardCharsets.UTF_8), now = ServerTags.renamed(text);
            if (!now.equals(text)) made.put(n, now.getBytes(StandardCharsets.UTF_8));
        }
        why.addAll(contentProblems(resources, owned));
        Set<String> folded = new HashSet<>();
        Set<String> names = new LinkedHashSet<>();
        names.add("horizon-mod.toml");
        names.addAll(sources.keySet());
        names.addAll(copied.keySet());
        names.addAll(resources.keySet());
        names.addAll(made.keySet());
        for (String n : names) {
            String problem = pathProblem(n);
            if (problem != null) why.add(n + ": " + problem);
            if (!folded.add(n.toLowerCase(Locale.ROOT))) why.add(n + ": another entry has the same name but for case");
        }
        if (!why.isEmpty()) return refused(why, out);

        // Written: the folder, then the file, each first under a name of its own and then put in place.
        Path dest = (o.out() != null ? o.out() : code).toAbsolutePath();
        Path folder = dest.resolve(id), file = dest.resolve(id + ".hmod");
        if (Files.exists(folder) && !ours(folder)) {
            why.add(folder + " is there and isn't a package this tool wrote: remove it, or name another folder with --out");
            return refused(why, out);
        }
        Files.createDirectories(dest);
        Path partFolder = dest.resolve(id + ".part"), partFile = dest.resolve(id + ".hmod.part");
        try {
            Port.delete(partFolder);
            Files.createDirectories(partFolder);
            Map<String, byte[]> entries = new LinkedHashMap<>();
            entries.put("horizon-mod.toml", pinned.getBytes(StandardCharsets.UTF_8));
            entries.putAll(sources);
            for (Map.Entry<String, Path> e : copied.entrySet()) entries.put(e.getKey(), null);
            for (Map.Entry<String, Path> e : resources.entrySet()) entries.put(e.getKey(), null);
            entries.putAll(made);
            try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(partFile))) {
                for (String n : entries.keySet().stream().sorted(SdkPack::order).toList()) {
                    byte[] bytes = entries.get(n);
                    Path from = copied.containsKey(n) ? copied.get(n) : resources.get(n);
                    if (bytes == null) bytes = Files.readAllBytes(from);
                    Path to = partFolder.resolve(n);
                    Files.createDirectories(to.getParent());
                    Files.write(to, bytes);
                    ZipEntry entry = new ZipEntry(n);
                    // The same bundle gives the same file, whenever it is packed.
                    entry.setTime(315_619_200_000L);
                    zip.putNextEntry(entry);
                    zip.write(bytes);
                    zip.closeEntry();
                }
            }
            Port.delete(folder);
            Files.move(partFolder, folder);
            Files.move(partFile, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Port.delete(partFolder);
            Files.deleteIfExists(partFile);
        }

        long ticking = types.stream().filter(t -> !t.ticking().isEmpty()).count();
        out.println("Packed " + file + " and its folder " + folder + ": an SDK package for Horizon " + commit + " (game " + game + ").");
        out.println("  " + types.size() + " block entity type" + (types.size() == 1 ? "" : "s") + " declared, " + ticking + " ticked by the mod's own Java, translated"
                + (leftOut.isEmpty() ? "" : "; " + leftOut.size() + " left out (src/types.rs says why)") + "; " + (resources.size() + content2.rewritten().size()) + " content files.");
        for (SdkRust.LeftOut l : leftOut) out.println("  note: " + l.id() + " left out: " + l.why() + ".");
        long crafting = content2.serializers().stream().filter(s -> s.type().equals(CRAFTING)).count(), raw = content2.serializers().size() - crafting;
        out.println("  " + raw + " recipe serializer" + (raw == 1 ? "" : "s") + " of the mod's registered raw (their recipes kept as JSON for the mod)"
                + (crafting == 0 ? "" : "; " + crafting + " crafting kind" + (crafting == 1 ? "" : "s") + " of its own, whose recipes its Java crafts") + ".");
        content2.lacking().forEach((what, files) -> out.println("  note: " + files.size() + " content file" + (files.size() == 1 ? "" : "s") + ": " + what + " (README.md lists them)."));
        content2.leftOut().forEach((reason, files) -> out.println("  note: " + files.size() + " content file" + (files.size() == 1 ? "" : "s") + " left out: " + reason + " (README.md lists them)."));
        if (tags.loader() > 0) out.println("  Tags: " + tags.loader() + " of NeoForge's convention tags, as its own files and the mod's fill them" + (tags.dropped().isEmpty() ? "" : "; " + tags.dropped().size()
                + " of the mod's Minecraft that " + game + " has no more") + ".");
        if (tags.missing() != null) out.println("  note: " + tags.missing() + ".");
        if (!tags.removing().isEmpty()) out.println("  note: " + tags.removing().size() + " content file" + (tags.removing().size() == 1 ? "" : "s") + ": " + REMOVING + " (README.md lists them).");
        for (Entities.Kind k : kinds) {
            List<String> lacking = k.living() ? k.attributes().keySet().stream().filter(a -> Entities.attribute(a) == null).sorted().toList() : List.of();
            out.println("  Entity type " + k.id() + ": " + (k.living() ? "a mob of Horizon's with the mod's size, attributes and Java" : "its Java's alone, which moves and draws it: Horizon's commands don't see it, and it goes with its chunk")
                    + (lacking.isEmpty() ? "" : "; without its " + String.join(", ", lacking)) + ".");
        }
        for (String n : modelNotes) out.println("  Models: " + n + ".");
        for (String n : items.notes()) out.println("  Items: " + n + ".");
        for (String n : fluids.notes()) out.println("  Fluids: " + n + ".");
        for (Tab t : tabs) {
            out.println("  Creative tab " + t.file() + ", as NeoForge builds it" + (t.id() == null ? "" : ", its " + t.stacks().size() + " stack" + (t.stacks().size() == 1 ? "" : "s")
                    + " listed in order by the package's hook, components and all")
                    + (t.leftOut().isEmpty() ? "" : "; " + t.leftOut().size() + " item" + (t.leftOut().size() == 1 ? "" : "s") + " the content doesn't declare left out")
                    + (t.variants() == 0 ? "" : "; " + t.variants() + " variant" + (t.variants() == 1 ? "" : "s") + " with components of their own left out (a tab lists ids)") + ".");
        }
        out.println("  It says nothing of what it uses (no uses.json): the launcher builds it on that build alone.");
        if (!kept.menus().isEmpty()) {
            long gauges = kept.menus().stream().filter(m -> m.gauge() != null).count();
            out.println("  " + kept.menus().size() + " machine" + (kept.menus().size() == 1 ? "" : "s") + " with item slots in Horizon and a menu laid out as NeoForge's, in "
                    + kept.menus().stream().map(Menus.Menu::type).distinct().count() + " menu types" + (gauges == 0 ? "" : "; " + gauges + " with an energy gauge drawn as the mod draws it")
                    + (kept.leftOut().isEmpty() ? "" : "; " + kept.leftOut().size() + " menu" + (kept.leftOut().size() == 1 ? "" : "s") + " left out (README.md says why)") + ".");
        }
        out.println("  Its config files are Horizon's to keep: config/" + id + "/, made as the game first starts with it.");
        out.println("To try it: an instance on that build, with no other " + id + ".hmod (this one carries the content too): put the file in its");
        out.println("horizon-native-mods/ folder and press Build on the launcher's Mods page, or build the folder itself:");
        out.println("  horizon-launcher native-build \"" + folder + "\" --instance <name> --trust-native-code");
        out.println("Native code isn't sandboxed: that build is yours to start, once you have read the code. Nothing was compiled or installed here.");
        return Main.DONE;
    }

    /** A key held with another, in the names of keys. */
    static final Map<String, String> NEOFORGE_WORDS = new TreeMap<>(Map.of("neoforge.controlsgui.shift", "SHIFT + %s", "neoforge.controlsgui.control", "CTRL + %s", "neoforge.controlsgui.control.mac", "CMD + %s",
            "neoforge.controlsgui.alt", "ALT + %s"));

    /** The menus the package declares, and those left out, by block, with why. */
    record Kept(List<Menus.Menu> menus, Map<String, String> leftOut, Map<String, Integer> bare) {}

    /**
     * The menus of sdk/menus.json the package declares: a block's whose block entity type is declared and ticks here
     * (the mod's Java keeps its slots in step), its menu type in the package's namespaces. The others left out, with why.
     */
    static Kept menus(Menus.Read read, List<SdkRust.Type> types, Set<String> owned) {
        Set<String> ticking = new TreeSet<>(), declared = new TreeSet<>();
        for (SdkRust.Type t : types) {
            declared.addAll(t.blocks());
            ticking.addAll(t.ticking());
        }
        List<Menus.Menu> menus = new ArrayList<>();
        Map<String, String> leftOut = new TreeMap<>();
        read.leftOut().forEach((block, why) -> {
            if (owned.contains(namespace(block))) leftOut.put(block, why);
        });
        for (Menus.Menu m : read.menus()) {
            if (!owned.contains(namespace(m.block()))) continue;
            if (!declared.contains(m.block())) leftOut.put(m.block(), "its block entity type isn't declared");
            else if (!ticking.contains(m.block())) leftOut.put(m.block(), "its block entity doesn't tick here, so no Java keeps its slots");
            else if (!owned.contains(namespace(m.type()))) leftOut.put(m.block(), "its menu type " + m.type() + " isn't in the package's namespaces");
            else menus.add(m);
        }
        // Item slots without a menu of these: those whose block entity ticks here.
        Map<String, Integer> bare = new TreeMap<>();
        read.bare().forEach((block, n) -> {
            if (owned.contains(namespace(block)) && ticking.contains(block)) bare.put(block, n);
        });
        return new Kept(menus, leftOut, bare);
    }

    /** The file, in the bundle's sdk/, that `port` writes: the open libraries translated with the mod, and their licences. */
    static final String LIBRARIES = "libraries.json";

    static void writeLibraries(Path folder, List<OpenLibraries.Translated> libraries) throws IOException {
        List<Object> list = new ArrayList<>();
        for (OpenLibraries.Translated lib : libraries) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("jar", lib.jar());
            m.put("licence", lib.licence());
            list.add(m);
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schema", 1);
        root.put("libraries", list);
        Files.writeString(folder.resolve(LIBRARIES), Json.write(root) + "\n", StandardCharsets.UTF_8);
    }

    static List<OpenLibraries.Summary> libraries(Path file) throws IOException {
        List<OpenLibraries.Summary> out = new ArrayList<>();
        if (!Files.isRegularFile(file)) return out;
        try {
            for (Object o : Json.array(Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).get("libraries"))) {
                Map<String, Object> m = Json.object(o);
                String jar = Json.text(m, "jar"), licence = Json.text(m, "licence");
                if (jar != null && licence != null) out.add(new OpenLibraries.Summary(jar, licence));
            }
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        return out;
    }

    /** The file, in the bundle's sdk/, that `port` writes: each recipe serializer of the mod's, with its recipe type, from the facts. */
    static final String RECIPES = "recipes.json";

    /** The file, in the bundle's sdk/, that `port` writes: the mod's creative tabs as NeoForge built them (`dump`'s machines file). */
    static final String TABS = "creative_tabs.json";

    /**
     * Writes sdk/creative_tabs.json from the machines file: each creative tab of the mod's with its title (its text as
     * the server had it, else its translation key), its icon's item and its items, each once, in the order NeoForge
     * built them; how many of its entries were variants carrying components of their own (a filled energy cube); and,
     * when `dump` saved each entry (a machines file of 2026-12-05 or later), its stacks in order, each as the game saves
     * it (SNBT), variants and all. Nothing when the machines file has no tabs (a dump older than 2026-12-04).
     */
    static void writeCreativeTabs(Path folder, Map<String, Object> machines) throws IOException {
        if (!(machines.get("creative_tabs") instanceof Map<?, ?>)) return;
        Map<String, Object> tabs = new LinkedHashMap<>();
        Json.object(machines.get("creative_tabs")).forEach((id, value) -> {
            Map<String, Object> t = Json.object(value);
            if (t.get("items") == null) return;
            Map<String, Object> out = new LinkedHashMap<>();
            String title = Json.text(t, "title"), key = Json.text(t, "title_key");
            out.put("title", title != null && !title.equals(key) ? title : key);
            out.put("icon", Json.text(t, "icon"));
            Set<String> items = new LinkedHashSet<>();
            List<Object> stacks = new ArrayList<>();
            boolean saved = true;
            int variants = 0;
            for (Object i : Json.array(t.get("items"))) {
                Map<String, Object> m = Json.object(i);
                if (Boolean.TRUE.equals(m.get("patched"))) variants++;
                if (Json.text(m, "id") != null) items.add(Json.text(m, "id"));
                String snbt = Json.text(m, "snbt");
                if (snbt == null || Json.text(m, "id") == null) {
                    saved = false;
                } else {
                    Map<String, Object> stack = new LinkedHashMap<>();
                    stack.put("id", Json.text(m, "id"));
                    stack.put("snbt", snbt);
                    stacks.add(stack);
                }
            }
            out.put("items", new ArrayList<Object>(items));
            out.put("variants", variants);
            if (saved) out.put("stacks", stacks);
            tabs.put(id, out);
        });
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schema", 1);
        root.put("tabs", tabs);
        Files.writeString(folder.resolve(TABS), Json.write(root) + "\n", StandardCharsets.UTF_8);
    }

    /** The file, in the bundle's sdk/, that `port` writes: the mod's data component types (`dump`'s machines file). */
    static final String COMPONENTS = "components.json";

    /**
     * Writes sdk/components.json from the machines file: the data component types of the mod's namespaces, as the
     * server registered them (game_ids.component), sorted. Nothing when the machines file has none.
     */
    static void writeComponentTypes(Path folder, Map<String, Object> machines) throws IOException {
        if (!(machines.get("game_ids") instanceof Map<?, ?>) || Json.text(Json.object(machines.get("game_ids")), "component") == null) return;
        Set<String> namespaces = new TreeSet<>();
        for (Object n : Json.array(machines.get("namespaces"))) if (n instanceof String ns) namespaces.add(ns);
        Set<String> types = new TreeSet<>();
        for (String id : Json.text(Json.object(machines.get("game_ids")), "component").split(",")) {
            if (!id.isBlank() && namespaces.contains(namespace(id.strip()))) types.add(id.strip());
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schema", 1);
        root.put("types", new ArrayList<Object>(types));
        Files.writeString(folder.resolve(COMPONENTS), Json.write(root) + "\n", StandardCharsets.UTF_8);
    }

    /** The component types of sdk/components.json in the package's namespaces; none without the file. */
    static List<String> componentTypes(Path file, Set<String> owned) throws IOException {
        List<String> out = new ArrayList<>();
        if (!Files.isRegularFile(file)) return out;
        try {
            for (Object t : Json.array(Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).get("types"))) {
                if (t instanceof String id && owned.contains(namespace(id))) out.add(id);
            }
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        return out;
    }

    /**
     * A creative tab as the package declares it: its file's path in the package, its text, what of it was left out, how
     * many variants with components of their own a tab of ids lost, and its tab's id with its stacks (SNBT, in NeoForge's
     * order) when the package's hook lists them (lib.rs, build_creative_mode_tab_contents): then the file lists no item.
     */
    record Tab(String file, String text, List<String> leftOut, int variants, String id, List<String> stacks) {
        Tab(String file, String text, List<String> leftOut, int variants) {
            this(file, text, leftOut, variants, null, List.of());
        }
    }

    /**
     * The creative tabs of sdk/creative_tabs.json in the package's namespaces, as Horizon's content declares one
     * (data/<namespace>/horizon/creative_tab/<path>.json: a title, an icon, the items): each with the items the game
     * knows, its own (`known`) or vanilla's, in order; the others left out, named. A tab whose stacks `dump` saved lists
     * no item in its file: its stacks of known items, variants and all, are the hook's, in order.
     */
    static List<Tab> creativeTabs(Path file, Set<String> owned, Set<String> known) throws IOException {
        List<Tab> out = new ArrayList<>();
        if (!Files.isRegularFile(file)) return out;
        Map<String, Object> tabs;
        try {
            tabs = Json.object(Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).get("tabs"));
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        for (Map.Entry<String, Object> e : tabs.entrySet()) {
            String id = e.getKey();
            if (!owned.contains(namespace(id))) continue;
            Map<String, Object> t = Json.object(e.getValue());
            List<Object> items = new ArrayList<>();
            List<String> left = new ArrayList<>();
            for (Object i : Json.array(t.get("items"))) {
                if (!(i instanceof String item)) continue;
                if (known.contains(item) || namespace(item).equals("minecraft")) items.add(item);
                else left.add(item);
            }
            List<String> stacks = new ArrayList<>();
            if (t.get("stacks") != null) {
                for (Object i : Json.array(t.get("stacks"))) {
                    Map<String, Object> m = Json.object(i);
                    String item = Json.text(m, "id");
                    if (item != null && (known.contains(item) || namespace(item).equals("minecraft"))) stacks.add(Json.text(m, "snbt"));
                }
            }
            boolean hooked = t.get("stacks") != null;
            String icon = Json.text(t, "icon");
            Map<String, Object> json = new LinkedHashMap<>();
            json.put("title", Json.text(t, "title"));
            json.put("icon", icon != null && (known.contains(icon) || namespace(icon).equals("minecraft")) ? icon : items.isEmpty() ? "minecraft:barrier" : items.get(0));
            json.put("items", hooked ? List.of() : items);
            String path = id.substring(id.indexOf(':') + 1);
            out.add(new Tab("data/" + namespace(id) + "/horizon/creative_tab/" + path + ".json", Json.write(json) + "\n", left,
                    hooked ? 0 : t.get("variants") instanceof Number n ? n.intValue() : 0, hooked ? id : null, stacks));
        }
        return out;
    }

    /** The items the content declares: data/<ns>/horizon/item/<path>.json, and the blocks of data/<ns>/horizon/block/ whose `item` isn't false. */
    static Set<String> knownItems(Map<String, Path> content) throws IOException {
        Set<String> out = new TreeSet<>();
        for (Map.Entry<String, Path> e : content.entrySet()) {
            String[] parts = e.getKey().split("/", 5);
            if (parts.length != 5 || !parts[0].equals("data") || !parts[2].equals("horizon") || !parts[4].endsWith(".json")) continue;
            String id = parts[1] + ":" + parts[4].substring(0, parts[4].length() - ".json".length());
            if (parts[3].equals("item")) out.add(id);
            else if (parts[3].equals("block") && !(read(e.getValue()) instanceof Map<?, ?> m && Boolean.FALSE.equals(m.get("item")))) out.add(id);
        }
        return out;
    }

    /**
     * Writes sdk/recipes.json from `dump`'s facts: each recipe serializer that isn't the game's, and the recipe type
     * its recipes have in NeoForge. A serializer whose recipes have two types isn't written (none is certain).
     */
    static void writeRecipeTypes(Path folder, Path facts) throws IOException {
        Map<String, Object> recipes;
        try {
            recipes = Json.object(Json.object(Json.parse(Files.readString(facts, StandardCharsets.UTF_8))).get("recipes"));
        } catch (Json.Invalid e) {
            throw new IOException(facts + " can't be read: " + e.getMessage());
        }
        Map<String, String> types = new TreeMap<>();
        Set<String> twice = new TreeSet<>();
        for (Object r : recipes.values()) {
            Map<String, Object> m = Json.object(r);
            String serializer = Json.text(m, "serializer"), type = Json.text(m, "type");
            if (serializer == null || type == null || namespace(serializer).equals("minecraft")) continue;
            String before = types.putIfAbsent(serializer, type);
            if (before != null && !before.equals(type)) twice.add(serializer);
        }
        types.keySet().removeAll(twice);
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schema", 1);
        root.put("serializers", new TreeMap<String, Object>(types));
        Files.writeString(folder.resolve(RECIPES), Json.write(root) + "\n", StandardCharsets.UTF_8);
    }

    /** The file, in the bundle's sdk/, that `port` writes: the mod's blocks' items (`dump`'s facts). */
    static final String BLOCK_ITEMS = "block_items.json";

    /**
     * Writes sdk/block_items.json from the facts: each block of the mod's namespaces (those of its items) with its item,
     * as the server's Block.asItem gave it; a block whose item is air has none.
     */
    static void writeBlockItems(Path folder, Path facts) throws IOException {
        Map<String, Object> blocks;
        try {
            blocks = Json.object(Json.object(Json.parse(Files.readString(facts, StandardCharsets.UTF_8))).get("blocks"));
        } catch (Json.Invalid e) {
            throw new IOException(facts + " can't be read: " + e.getMessage());
        }
        Map<String, Object> items = new TreeMap<>();
        blocks.forEach((block, value) -> {
            if (namespace(block).equals("minecraft") || !(value instanceof Map<?, ?>)) return;
            String item = Json.text(Json.object(value), "item");
            if (item != null && !item.equals("minecraft:air")) items.put(block, item);
        });
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schema", 1);
        root.put("items", items);
        Files.writeString(folder.resolve(BLOCK_ITEMS), Json.write(root) + "\n", StandardCharsets.UTF_8);
    }

    /** The file, in the bundle's sdk/, that `port` writes: the mod's items whose own code draws their bar or tooltip. */
    static final String ITEM_LOOKS = "item_looks.json";

    /** Item.isBarVisible's and Item.appendHoverText's descriptors: what an item of the mod's overrides to draw its own. */
    static final String BAR = "(Lnet/minecraft/world/item/ItemStack;)Z";
    static final String TOOLTIP = "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Ljava/util/List;Lnet/minecraft/world/item/TooltipFlag;)V";

    /** What an item of the mod's overrides of what one does with it: used on a block, in the air, before the block, by one who crouches, over time, carried, hit and dug with; each a bit of ItemLooks.uses. */
    static final List<String[]> USES = List.of(
            new String[] {"useOn", "(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"},
            new String[] {"use", "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;"},
            new String[] {"onItemUseFirst", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"},
            new String[] {"doesSneakBypassUse", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)Z"},
            new String[] {"getUseDuration", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)I"},
            new String[] {"getUseAnimation", "(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/UseAnim;"},
            new String[] {"onUseTick", "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;I)V"},
            new String[] {"releaseUsing", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V"},
            new String[] {"finishUsingItem", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"},
            new String[] {"inventoryTick", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;IZ)V"},
            new String[] {"hurtEnemy", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)Z"},
            new String[] {"mineBlock", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/LivingEntity;)Z"},
            new String[] {"interactLivingEntity", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"},
            new String[] {"canPerformAction", "(Lnet/minecraft/world/item/ItemStack;Lnet/neoforged/neoforge/common/ItemAbility;)Z"},
            new String[] {"postHurtEnemy", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)V"},
            new String[] {"getAllEnchantments", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/HolderLookup$RegistryLookup;)Lnet/minecraft/world/item/enchantment/ItemEnchantments;"},
            new String[] {"getDestroySpeed", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;)F"},
            new String[] {"shouldCauseReequipAnimation", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Z)Z"},
            new String[] {"shouldCauseBlockBreakReset", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"},
            new String[] {"isNotReplaceableByPickAction", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;I)Z"},
            new String[] {"isPiglinCurrency", "(Lnet/minecraft/world/item/ItemStack;)Z"},
            new String[] {"makesPiglinsNeutral", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)Z"},
            new String[] {"isEnderMask", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/monster/EnderMan;)Z"},
            new String[] {"damageItem", "(Lnet/minecraft/world/item/ItemStack;ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)I"},
            new String[] {"isCorrectToolForDrops", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;)Z"},
            new String[] {"canElytraFly", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)Z"},
            new String[] {"supportsEnchantment", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Holder;)Z"},
            new String[] {"isPrimaryItemFor", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Holder;)Z"});

    /** The one before the last of USES, also for an item whose tool component has a rule for a set of blocks Horizon doesn't read (NeoForge's own). */
    static final int HARVESTS = 1 << 24;

    /** What a block of the mod's overrides of what the game asks of it (says.rs); each a bit of ItemLooks.blocks. */
    static final List<String[]> BLOCK_USES = List.of(
            new String[] {"attack", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)V"},
            new String[] {"hasAnalogOutputSignal", "(Lnet/minecraft/world/level/block/state/BlockState;)Z"},
            new String[] {"canConnectRedstone", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"},
            new String[] {"isSignalSource", "(Lnet/minecraft/world/level/block/state/BlockState;)Z"},
            new String[] {"skipRendering", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"},
            new String[] {"getCloneItemStack", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/phys/HitResult;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/item/ItemStack;"},
            new String[] {"getExplosionResistance", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/Explosion;)F"},
            new String[] {"getLightEmission", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)I"},
            new String[] {"isPathfindable", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/pathfinder/PathComputationType;)Z"},
            new String[] {"getBlockPathType", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Mob;)Lnet/minecraft/world/level/pathfinder/PathType;"},
            new String[] {"getExpDrop", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)I"},
            new String[] {"rotate", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/Rotation;)Lnet/minecraft/world/level/block/state/BlockState;"},
            new String[] {"canSurvive", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"},
            // (which way it faces as it is put down: says.rs, state_for_placement)
            new String[] {"getStateForPlacement", "(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/level/block/state/BlockState;"});
    /** The last but one, for every block of the mod's: how it burns is its Java's to say (says.rs, fire_odds), or it would burn as its template does. */
    static final int BURNS = 1 << 14;
    static final int SKIPS = 1 << 4, SHINES = 1 << 7;

    /** What a block of the mod's does when the game has it do something (blocks.rs); each a bit of ItemLooks.does, by any of its methods. */
    static final List<List<String[]>> BLOCK_DOES = List.of(
            List.<String[]>of(new String[] {"useItemOn", "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/ItemInteractionResult;"}, new String[] {"useWithoutItem", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"}),
            List.<String[]>of(new String[] {"randomTick", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"}),
            List.<String[]>of(new String[] {"tick", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"}),
            List.<String[]>of(new String[] {"entityInside", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)V"}),
            List.<String[]>of(new String[] {"fallOn", "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;F)V"}),
            List.<String[]>of(new String[] {"stepOn", "(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V"}),
            List.<String[]>of(new String[] {"onPlace", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)V"}),
            List.<String[]>of(new String[] {"neighborChanged", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/BlockPos;Z)V"}),
            List.<String[]>of(new String[] {"updateShape", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"}),
            List.<String[]>of(new String[] {"setPlacedBy", "(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V"}),
            List.<String[]>of(new String[] {"isValidBonemealTarget", "(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"}),
            List.<String[]>of(new String[] {"playerWillDestroy", "(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/level/block/state/BlockState;"}),
            List.<String[]>of(new String[] {"onRemove", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)V"}),
            List.<String[]>of(new String[] {"onProjectileHit", "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/phys/BlockHitResult;Lnet/minecraft/world/entity/projectile/Projectile;)V"}),
            List.<String[]>of(new String[] {"animateTick", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"}),
            List.<String[]>of(new String[] {"canSurvive", "(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"}));

    /**
     * What a block does, by the classes above it (`chain`, the nearest first): those of the jar's, and those of the game's that its template hasn't (`template`'s own chain): what these do is
     * their stand-ins' then, a crop's growth among it.
     */
    static int does(Map<String, ClassData> classes, List<?> chain, List<?> template) throws IOException {
        int does = 0;
        for (Object above : chain) {
            String cls = String.valueOf(above);
            if (cls.equals(Declarations.BLOCK) || cls.equals(Declarations.BASE_ENTITY)) break;
            String name = cls.replace('.', '/');
            ClassData there = classes.containsKey(name) ? classes.get(name) : template.contains(cls) ? null : Library.classes().get(name);
            if (there == null) continue;
            for (int i = 0; i < BLOCK_DOES.size(); i++) {
                for (String[] method : BLOCK_DOES.get(i)) {
                    if (there.methods.stream().anyMatch(m -> m.name().equals(method[0]) && m.descriptor().equals(method[1]) && (m.access() & 0x0400) == 0)) does |= 1 << i;
                }
            }
        }
        return does;
    }

    /** The classes above the template a block is declared on, in the content; none where it isn't declared, or the template isn't one of the facts'. */
    private static List<?> template(Path content, String id, Map<String, Object> all) throws IOException {
        int colon = id.indexOf(':');
        Path file = content.resolve("data").resolve(id.substring(0, colon)).resolve("horizon/block").resolve(id.substring(colon + 1) + ".json");
        if (!Files.isRegularFile(file)) return List.of();
        try {
            Object template = Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).get("template");
            return Json.array(Json.object(all.get(String.valueOf(template))).get("class"));
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
    }

    /**
     * An attribute of NeoForge's that Minecraft hasn't (NeoForgeMod), by its field there: its name in either's registry, its default, its bounds, how its lines read (0 as numbers, 1 as shares, 2 on
     * or off) and the word NeoForge has for it.
     */
    record Attribute(String field, String name, double base, double least, double most, int reads, String word) {
        /** Its name among the package's own, without its namespace: Horizon has none of them. */
        String own() {
            return "neoforge_" + name;
        }
    }

    /** Those the package gives the game's player, with what they do there (entities.rs, flies and swims). */
    static final List<Attribute> ATTRIBUTES = List.of(new Attribute("CREATIVE_FLIGHT", "creative_flight", 0, 0, 1, 2, "Creative Flight"),
            new Attribute("SWIM_SPEED", "swim_speed", 1, 0, 1024, 1, "Swim Speed"));

    /** The mod's items whose own code draws their bar (`bars`), their tooltip's own lines (`tooltips`), or says what using them does (`uses`, USES' bits); its blocks whose own code says what the game asks (`blocks`, BLOCK_USES'). */
    record ItemLooks(List<String> bars, List<String> tooltips, Map<String, Integer> uses, Map<String, Integer> blocks, List<Attribute> attributes, Map<String, Integer> does) {
        static final ItemLooks NONE = new ItemLooks(List.of(), List.of());

        ItemLooks(List<String> bars, List<String> tooltips, Map<String, Integer> uses, Map<String, Integer> blocks, List<Attribute> attributes) {
            this(bars, tooltips, uses, blocks, attributes, Map.of());
        }

        ItemLooks(List<String> bars, List<String> tooltips) {
            this(bars, tooltips, Map.of());
        }

        ItemLooks(List<String> bars, List<String> tooltips, Map<String, Integer> uses) {
            this(bars, tooltips, uses, Map.of(), List.of());
        }
    }

    /**
     * Writes sdk/item_looks.json from the facts (each item's class, as NeoForge made it) and the jar's classes: the items
     * of the mod's namespaces whose class, or a class of the jar above it, declares isBarVisible (its bar),
     * appendHoverText (its tooltip's own lines) or one of USES, not abstract; the game's own are Horizon's. And which of ATTRIBUTES a class of the jar names. What its blocks do (`does`), by
     * the content they are declared in.
     */
    static void writeItemLooks(Path folder, Path facts, Map<String, ClassData> classes, Path content) throws IOException {
        Map<String, Object> items, all;
        try {
            Map<String, Object> read = Json.object(Json.parse(Files.readString(facts, StandardCharsets.UTF_8)));
            items = Json.object(read.get("items"));
            all = Json.object(read.get("blocks"));
        } catch (Json.Invalid e) {
            throw new IOException(facts + " can't be read: " + e.getMessage());
        }
        List<String> bars = new ArrayList<>(), tooltips = new ArrayList<>();
        Map<String, Object> uses = new TreeMap<>();
        for (Map.Entry<String, Object> e : new TreeMap<>(items).entrySet()) {
            if (namespace(e.getKey()).equals("minecraft") || !(e.getValue() instanceof Map<?, ?>)) continue;
            String cls = Json.text(Json.object(e.getValue()), "class");
            if (cls == null) continue;
            if (declares(classes, cls.replace('.', '/'), "isBarVisible", BAR)) bars.add(e.getKey());
            if (declares(classes, cls.replace('.', '/'), "appendHoverText", TOOLTIP)) tooltips.add(e.getKey());
            int used = 0;
            for (int i = 0; i < USES.size(); i++) if (declares(classes, cls.replace('.', '/'), USES.get(i)[0], USES.get(i)[1])) used |= 1 << i;
            String above = games(classes, cls.replace('.', '/'));
            for (int i = 0; STOOD_FOR.contains(above) && i < USES.size(); i++) if (declares(Map.of(above, Library.classes().get(above)), above, USES.get(i)[0], USES.get(i)[1])) used |= 1 << i;
            // A block's item: which way its block faces, and whether there is room for it, are its code's to say.
            if (blockItem(classes, cls.replace('.', '/'))) used |= 1;
            if (toolBeyondHorizon(Json.object(Json.object(e.getValue()).get("components")).get("minecraft:tool"))) used |= HARVESTS;
            if (used != 0) uses.put(e.getKey(), used);
        }
        Map<String, Object> blocks = new TreeMap<>(), does = new TreeMap<>();
        for (Map.Entry<String, Object> e : new TreeMap<>(all).entrySet()) {
            if (namespace(e.getKey()).equals("minecraft") || !(e.getValue() instanceof Map<?, ?> b) || !(b.get("class") instanceof List<?> chain) || chain.isEmpty()) continue;
            int used = 0;
            for (int i = 0; i < BLOCK_USES.size(); i++) if (declares(classes, String.valueOf(chain.get(0)).replace('.', '/'), BLOCK_USES.get(i)[0], BLOCK_USES.get(i)[1])) used |= 1 << i;
            blocks.put(e.getKey(), used | BURNS);
            int done = does(classes, chain, template(content, e.getKey(), all));
            if (done != 0) does.put(e.getKey(), done);
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schema", 1);
        root.put("bars", bars);
        root.put("tooltips", tooltips);
        root.put("uses", uses);
        root.put("blocks", blocks);
        root.put("does", does);
        root.put("attributes", ATTRIBUTES.stream().filter(a -> classes.values().stream().anyMatch(c -> c.methods.stream().anyMatch(m -> m.code().stream().anyMatch(op -> op.kind() == ClassData.Kind.GET_STATIC
                && op.owner().equals("net/neoforged/neoforge/common/NeoForgeMod") && op.name().equals(a.field()))))).map(Attribute::name).toList());
        Files.writeString(folder.resolve(ITEM_LOOKS), Json.write(root) + "\n", StandardCharsets.UTF_8);
    }

    /** The first of the game's classes above one of the jar's. */
    private static String games(Map<String, ClassData> classes, String cls) {
        String up = cls;
        while (classes.get(up) != null && classes.get(up).superName != null) up = classes.get(up).superName;
        return up;
    }

    /** Whether the class is a block's item's, by the classes of the jar above it. */
    private static boolean blockItem(Map<String, ClassData> classes, String cls) {
        String games = games(classes, cls);
        return games.equals("net/minecraft/world/item/BlockItem") || games.equals("net/minecraft/world/item/ItemNameBlockItem");
    }

    /**
     * The game's classes of items whose doings no template of Horizon's gives an item of the mod's (a bow drawn and let go): their stand-in's are its Java's, as if the mod's class had them. The
     * others' are Horizon's by the item's components and content (armour put on, a bucket emptied).
     */
    private static final Set<String> STOOD_FOR = Set.of("net/minecraft/world/item/BowItem");

    /** `types.rs`: the blocks that hold water by the game's property, which hold a fluid by the mod's own in its Java (Adjusted). */
    private static String logged(List<String> blocks) {
        StringBuilder b = new StringBuilder("/// The mod's blocks that hold a fluid by a property of its own: water by the game's here (lib.rs, without_arms and ours).\npub const LOGS: &[&str] = &[\n");
        for (String block : new TreeSet<>(blocks)) b.append("    ").append(Machines.rust(block)).append(",\n");
        return b.append("];\n").toString();
    }

    /** The advancements the package gives by itself (Advancements.given), taken out of its content: a Rust table of types.rs. */
    private static String advancements(Map<String, Path> resources, Map<String, byte[]> made) throws IOException {
        Map<String, String> all = new TreeMap<>();
        for (Map.Entry<String, Path> e : resources.entrySet()) if (e.getKey().matches("data/[^/]+/advancement/.+\\.json")) all.put(e.getKey(), Files.readString(e.getValue(), StandardCharsets.UTF_8));
        made.forEach((file, text) -> {
            if (file.matches("data/[^/]+/advancement/.+\\.json")) all.put(file, new String(text, StandardCharsets.UTF_8));
        });
        StringBuilder b = new StringBuilder("/// The mod's advancements with a trigger of its own, and those under them: given as the world's data is read (lib.rs, data_pack_files).\npub const ADVANCEMENTS: &[(&str, &str)] = &[\n");
        try {
            for (String file : Advancements.given(all)) {
                b.append("    (").append(Machines.rust(Advancements.key(file))).append(", ").append(Machines.rust(Json.write(Json.parse(all.get(file))))).append("),\n");
                resources.remove(file);
                made.remove(file);
            }
        } catch (Json.Invalid e) {
            throw new IOException("an advancement can't be read: " + e.getMessage(), e);
        }
        return b.append("];\n").toString();
    }

    /** Whether a rule of a tool's component is for a set of blocks that is neither a block, a list of them nor a tag. */
    private static boolean toolBeyondHorizon(Object tool) {
        if (!(tool instanceof Map<?, ?> t) || !(t.get("rules") instanceof List<?> rules)) return false;
        return rules.stream().anyMatch(rule -> rule instanceof Map<?, ?> r && r.get("blocks") instanceof Map<?, ?>);
    }

    /** Whether the class, or a class of the jar's above it, declares the method, not abstract. */
    static boolean declares(Map<String, ClassData> classes, String cls, String name, String descriptor) {
        for (ClassData c = classes.get(cls); c != null; c = c.superName == null ? null : classes.get(c.superName)) {
            for (ClassData.Method m : c.methods) {
                if (m.name().equals(name) && m.descriptor().equals(descriptor) && (m.access() & 0x0400) == 0) return true;
            }
        }
        return false;
    }

    /** The items of sdk/item_looks.json that the content declares; none without the file. */
    static ItemLooks itemLooks(Path file, Set<String> known) throws IOException {
        if (!Files.isRegularFile(file)) return ItemLooks.NONE;
        try {
            Map<String, Object> root = Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8)));
            List<String> bars = new ArrayList<>(), tooltips = new ArrayList<>();
            for (Object o : Json.array(root.get("bars"))) if (o instanceof String i && known.contains(i)) bars.add(i);
            for (Object o : Json.array(root.get("tooltips"))) if (o instanceof String i && known.contains(i)) tooltips.add(i);
            Map<String, Integer> uses = new TreeMap<>();
            Json.object(root.get("uses")).forEach((item, bits) -> {
                if (bits instanceof Number n && known.contains(item)) uses.put(item, n.intValue());
            });
            Map<String, Integer> blocks = new TreeMap<>();
            Json.object(root.get("blocks")).forEach((block, bits) -> {
                if (bits instanceof Number n) blocks.put(block, n.intValue());
            });
            Map<String, Integer> does = new TreeMap<>();
            Json.object(root.get("does")).forEach((block, bits) -> {
                if (bits instanceof Number n) does.put(block, n.intValue());
            });
            return new ItemLooks(bars, tooltips, uses, blocks, ATTRIBUTES.stream().filter(a -> Json.array(root.get("attributes")).contains(a.name())).toList(), does);
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
    }

    /** Each block's item, from sdk/block_items.json; none without the file. */
    static Map<String, String> blockItems(Path file) throws IOException {
        Map<String, String> out = new TreeMap<>();
        if (!Files.isRegularFile(file)) return out;
        try {
            Json.object(Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).get("items")).forEach((block, item) -> {
                if (item instanceof String i) out.put(block, i);
            });
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        return out;
    }

    private static List<String> strings(Object array) {
        List<String> out = new ArrayList<>();
        for (Object o : Json.array(array)) if (o instanceof String s) out.add(s);
        return out;
    }

    /**
     * The items whose placing hands their stack to the block entity they make (lib.rs's Placed part): the items, by
     * sdk/block_items.json, of the blocks of the types that tick here, that the content declares.
     */
    static List<String> placedItems(List<SdkRust.Type> types, Map<String, String> blockItems, Set<String> known) {
        Set<String> out = new TreeSet<>();
        for (SdkRust.Type t : types) {
            for (String block : t.ticking()) {
                String item = blockItems.get(block);
                if (item != null && known.contains(item)) out.add(item);
            }
        }
        return new ArrayList<>(out);
    }

    /** The game's type of a recipe matched against a crafting grid. */
    static final String CRAFTING = "minecraft:crafting";

    /** Each serializer's recipe type, from sdk/recipes.json; none when `port` had no facts. */
    static Map<String, String> recipeTypes(Path file) throws IOException {
        Map<String, String> out = new TreeMap<>();
        if (!Files.isRegularFile(file)) return out;
        try {
            Json.object(Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).get("serializers")).forEach((k, v) -> {
                if (v instanceof String t) out.put(k, t);
            });
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        return out;
    }

    /**
     * The content the package carries, what it leaves out (files by reason), the serializers it registers, and the files it
     * writes in another form than the mod's (each its text), with those files by what their form lacks, and what to say of its features.
     * The loot tables among them written without the mod's own functions, as the mod has them (`whole`).
     */
    record Filtered(Map<String, Path> kept, Map<String, List<String>> leftOut, List<SdkRust.Serializer> serializers, Map<String, String> rewritten,
            Map<String, List<String>> lacking, List<String> worldgen, Map<String, Path> whole) {
        /** The same, the tables that lack nothing any more left unsaid: those whose every function of the mod's own its Java does to the item (`drops`). */
        Filtered done(List<Drops.Drop> drops) throws IOException {
            Map<String, Integer> done = new TreeMap<>();
            for (Drops.Drop d : drops) done.merge(Drops.file(d.block()), Drops.own(d), Integer::sum);
            Set<String> all = new TreeSet<>();
            for (Map.Entry<String, Path> e : whole.entrySet()) if (done.getOrDefault(e.getKey(), 0) == Drops.own(read(e.getValue()))) all.add(e.getKey());
            Map<String, List<String>> left = new TreeMap<>();
            lacking.forEach((what, files) -> {
                List<String> still = files.stream().filter(f -> !all.contains(f)).toList();
                if (!still.isEmpty()) left.put(what, still);
            });
            return new Filtered(kept, leftOut, serializers, rewritten, left, worldgen, whole);
        }
    }

    /**
     * What of the content the game takes from a mod, as far as it is known: the game refuses a recipe whose serializer
     * no one registered, and stops (observed on 2b77287, 2026-12-02). Kept: assets/, and of data/ the declarations
     * (horizon/), tags, damage types, structures of the game's types (Structures), what no registry of the game's reads (the mod's own do), loot tables naming the game's types only, and recipes of the game's serializers
     * or of the mod's whose recipe type is the mod's (registered raw) or the game's crafting (its Java crafts them). A loot table that names nothing of the mod's but loot
     * functions is written without them (Mekanism's personal chest's: the chest drops, its contents apart), a block left
     * without one dropping nothing. Its advancements, as Horizon takes them (Advancements). Its features and NeoForge's biome modifiers, those whose types are the game's or known (Worldgen).
     * Left out, with why: recipes of the mod's
     * serializers whose type is another of the game's (a smelting kind of the mod's own, not ported), the data maps of the mod's types,
     * which its Java is given (HorizonDataMaps), and every other kind of data of the game's or NeoForge's (the rest of worldgen, enchantments, NeoForge's own
     * data maps, other mods' data...), whose types only NeoForge or the mod registers.
     */
    static Filtered filter(Map<String, Path> resources, Set<String> owned, Map<String, String> recipeTypes) throws IOException {
        return filter(resources, owned, recipeTypes, Map.of());
    }

    /** With the mod's config files, by their path under config/ (Worldgen.configs). */
    static Filtered filter(Map<String, Path> resources, Set<String> owned, Map<String, String> recipeTypes, Map<String, String> configs) throws IOException {
        Worldgen.Carried worldgen = Worldgen.of(resources, owned, configs);
        Structures.Carried structures = Structures.of(resources, owned);
        Map<String, Path> kept = new TreeMap<>();
        Map<String, List<String>> leftOut = new TreeMap<>();
        Map<String, String> used = new TreeMap<>(), rewritten = new TreeMap<>();
        Map<String, Path> whole = new TreeMap<>();
        Map<String, List<String>> lacking = new TreeMap<>();
        for (Map.Entry<String, Path> e : resources.entrySet()) {
            String n = e.getKey();
            String[] parts = n.split("/");
            if (!parts[0].equals("data") || parts.length < 4) {
                kept.put(n, e.getValue());
                continue;
            }
            if (!worldgen.leftOut().containsKey(n) && worldgen.files().containsKey(Worldgen.place(n))) {
                rewritten.put(Worldgen.place(n), worldgen.files().get(Worldgen.place(n)));
                continue;
            }
            String kind = parts[2];
            String why = worldgen.leftOut().containsKey(n) ? worldgen.leftOut().get(n) : structures.leftOut().containsKey(n) ? structures.leftOut().get(n) : structures.kept().contains(n) ? null : switch (kind) {
                case "horizon", "tags", "damage_type" -> null;
                case "loot_table" -> {
                    Object json = read(e.getValue());
                    if (modType(json, LOOT_KINDS) == null) yield null;
                    Set<String> functions = new TreeSet<>();
                    Object without = Drops.withoutModFunctions(json, functions);
                    String named = modType(without, LOOT_KINDS);
                    if (named != null) yield "loot tables naming " + named + ", which only the mod registers";
                    rewritten.put(n, Json.write(without));
                    whole.put(n, e.getValue());
                    lacking.computeIfAbsent("loot tables written without " + Drops.named(functions) + ", which only the mod registers: what they drop lacks what it does", k -> new ArrayList<>()).add(n);
                    yield null;
                }
                case "recipe" -> {
                    Object json = read(e.getValue());
                    String serializer = json instanceof Map<?, ?> m && m.get("type") instanceof String t ? t : null;
                    if (serializer == null) yield "recipes that name no serializer";
                    if (namespace(serializer).equals("minecraft")) yield null;
                    String type = recipeTypes.get(serializer);
                    if (type == null) yield "recipes of " + serializer + ", whose recipe type the facts don't give";
                    // A crafting kind of the mod's own: its Java says what a grid gives by it (SdkRust, Crafting).
                    if (!owned.contains(namespace(type)) && !type.equals(CRAFTING)) yield "recipes of " + serializer + ", whose type is " + type + ": a kind of the mod's own for a type of the game's, not ported";
                    used.put(serializer, type);
                    yield null;
                }
                case "advancement" -> {
                    Object json = read(e.getValue());
                    String refused = Advancements.refused(json, owned);
                    if (refused != null) yield refused;
                    Object written = Advancements.written(json);
                    if (written != json) rewritten.put(n, Json.write(written));
                    yield null;
                }
                case "data_maps" -> parts[1].equals("neoforge") ? unregistered(kind) : "data maps of the mod's own types, which its Java reads itself (src/bridge.rs has them)";
                // Those of the game's own registries that Horizon takes nothing of a mod's for; any other folder is the mod's to read: the registries it declares (HorizonDataRegistries),
                // what its reload listeners take.
                default -> GAMES.contains(kind) ? unregistered(kind) : null;
            };
            if (rewritten.containsKey(n)) continue;
            if (why == null) kept.put(n, e.getValue());
            else leftOut.computeIfAbsent(why, k -> new ArrayList<>()).add(n);
        }
        List<SdkRust.Serializer> serializers = new ArrayList<>();
        used.forEach((k, v) -> serializers.add(new SdkRust.Serializer(k, v)));
        return new Filtered(kept, leftOut, serializers, rewritten, lacking, worldgen.notes(), whole);
    }

    /** The folders of the game's own registries and lists, 1.21.1's and 26.3's, that no mod of Horizon's adds to, and NeoForge's. */
    private static final Set<String> GAMES = Set.of("worldgen", "structure", "enchantment", "enchantment_provider", "dimension", "dimension_type", "chat_type", "trim_material", "trim_pattern", "painting_variant", "wolf_variant",
            "banner_pattern", "jukebox_song", "instrument", "item_modifier", "predicate", "function", "neoforge", "forge", "loot_modifiers", "data_maps", "timeline", "dialog", "villager_trade", "trade_set");

    private static String unregistered(String kind) {
        return "data/<namespace>/" + kind + "/: its types are NeoForge's or the mod's, which nothing registers in Horizon yet";
    }

    /** The keys that name a kind of loot in a loot table. */
    private static final Set<String> LOOT_KINDS = Set.of("type", "function", "condition");

    /** Those whose item the content declares (`known`) or the game has: Horizon refuses to start on another one's name since Minecraft 26.4. */
    static List<Drops.Drop> named(List<Drops.Drop> drops, Set<String> known) {
        return drops.stream().filter(d -> known.contains(d.item()) || d.item().startsWith("minecraft:")).toList();
    }

    /** What the items of these types' blocks take of their block entity (Drops), by the loot tables the package carries. */
    static List<Drops.Drop> drops(List<SdkRust.Type> types, Filtered content) throws IOException {
        Map<String, Object> tables = new TreeMap<>();
        for (SdkRust.Type t : types) {
            for (String block : t.blocks()) {
                String file = Drops.file(block), text = content.rewritten().get(file);
                Path from = content.kept().getOrDefault(file, content.whole().get(file));
                if (from != null) tables.put(block, read(from));
                else if (text != null) {
                    try {
                        tables.put(block, Json.parse(text));
                    } catch (Json.Invalid e) {
                        throw new IOException(file + " can't be read: " + e.getMessage());
                    }
                }
            }
        }
        return Drops.of(types, tables);
    }

    /** The first string value of those keys, anywhere in it, in a namespace other than the game's; null when none. */
    static String modType(Object json, Set<String> keys) {
        if (json instanceof Map<?, ?> m) {
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (keys.contains(e.getKey()) && e.getValue() instanceof String v && v.contains(":") && !namespace(v).equals("minecraft")) return v;
                String inner = modType(e.getValue(), keys);
                if (inner != null) return inner;
            }
        } else if (json instanceof List<?> l) {
            for (Object o : l) {
                String inner = modType(o, keys);
                if (inner != null) return inner;
            }
        }
        return null;
    }

    private static Object read(Path file) throws IOException {
        try {
            return Json.parse(Files.readString(file, StandardCharsets.UTF_8));
        } catch (Json.Invalid e) {
            return null;
        }
    }

    /** What of a mod's tag files Horizon doesn't do. */
    private static final String REMOVING = "tags that take members out (`remove`, NeoForge's), which Horizon's tag loader doesn't read, of members the game itself puts there: they stay in";

    /** README.md: what of the mod's content the package leaves out, and why. */
    static String readme(String id, Filtered f, List<Tab> tabs, List<String> models) {
        return readme(id, f, tabs, models, new Kept(List.of(), Map.of(), Map.of()));
    }

    static String readme(String id, Filtered f, List<Tab> tabs, List<String> models, Kept menus) {
        return readme(id, f, tabs, models, menus, new ServerTags.Carried(Map.of(), 0, List.of(), List.of(), Map.of(), null));
    }

    static String readme(String id, Filtered f, List<Tab> tabs, List<String> models, Kept menus, ServerTags.Carried tags) {
        return readme(id, f, tabs, models, menus, tags, List.of());
    }

    static String readme(String id, Filtered f, List<Tab> tabs, List<String> models, Kept menus, ServerTags.Carried tags, List<OpenLibraries.Summary> libraries) {
        StringBuilder b = new StringBuilder("# " + id + ", an SDK package written by horizon-port-neoforge\n\n");
        b.append("The mod's own Java, translated, runs its block entities (src/). Its recipe serializers are registered raw: the game keeps\n");
        b.append("their recipes as JSON for the mod to read.\n");
        if (!libraries.isEmpty()) {
            b.append("\n## Libraries\n\nOpen libraries translated from their own jars with the mod's Java:\n\n");
            for (OpenLibraries.Summary lib : libraries) b.append("- `").append(lib.jar()).append("` (").append(lib.licence()).append(")\n");
        }
        for (String n : models) b.append("\nModels: ").append(n).append(".\n");
        for (String n : f.worldgen()) b.append("\nWorld generation: ").append(n).append(".\n");
        if (!menus.menus().isEmpty() || !menus.leftOut().isEmpty()) {
            b.append("\n## Menus\n\n");
            b.append("A machine whose use opens a menu in NeoForge keeps its item slots in Horizon, in step with its Java's each tick, and\n");
            b.append("opens that menu: its slots where NeoForge's menu puts them, each taking what the mod's menu slot takes (asked of its\n");
            b.append("Java on the server), under the mod's own screen, which its Java draws (src/screens.rs). What a hopper or another machine puts\n");
            b.append("in or takes out by a side goes through its Java's own handler of that side.\n\n");
            Map<String, List<String>> byType = new TreeMap<>();
            for (Menus.Menu m : menus.menus()) byType.computeIfAbsent(m.type(), k -> new ArrayList<>()).add(m.block());
            byType.forEach((type, blocks) -> b.append("- `").append(type).append("`: ").append(String.join(", ", blocks)).append('\n'));
            Set<String> notes = new TreeSet<>();
            for (Menus.Menu m : menus.menus()) notes.addAll(m.notes());
            if (!notes.isEmpty()) {
                b.append("\nNot there, of NeoForge's menus:\n\n");
                for (String n : notes) b.append("- ").append(n).append('\n');
            }
            if (!menus.leftOut().isEmpty()) {
                b.append("\nMenus left out:\n\n");
                menus.leftOut().forEach((block, why) -> b.append("- ").append(block).append(": ").append(why).append('\n'));
            }
        }
        for (Tab t : tabs) {
            b.append("\nCreative tab `").append(t.file()).append("`, as NeoForge builds it.");
            if (t.variants() > 0) b.append(" Its ").append(t.variants()).append(" variants carrying components of their own (a filled or charged item) are left out: a tab of Horizon's lists items by id.");
            if (!t.leftOut().isEmpty()) b.append(" Left out, not declared in the content: ").append(String.join(", ", t.leftOut())).append('.');
            b.append('\n');
        }
        if (tags.loader() > 0 || tags.missing() != null || !tags.removing().isEmpty()) b.append("\n## Tags\n\n");
        if (tags.loader() > 0) {
            b.append("NeoForge's convention tags (`data/c/tags/`) hold what they hold in a NeoForge server: the mod's entries, then those of NeoForge's\n");
            b.append("own files (LGPL 2.1), read in the server's jars. The game Horizon follows has none of them.\n");
        }
        if (!tags.dropped().isEmpty()) {
            b.append("\nTags of the mod's Minecraft that the game Horizon follows has no more, with what they held: ").append(String.join(", ", tags.dropped())).append(".\n");
        }
        if (tags.missing() != null) b.append("\nNot there: ").append(tags.missing()).append(".\n");
        if (!tags.lost().isEmpty()) {
            b.append("\nWhat the mod takes out of a tag (`remove`, NeoForge's, which Horizon's loader doesn't read) isn't in it: it is out of the tags it came in by, and named by itself in\n");
            b.append("the others that had it by them. So these hold less than in NeoForge: ").append(TagRemovals.told(tags.lost())).append(".\n");
        }
        if (!tags.removing().isEmpty()) {
            b.append("\n").append(tags.removing().size()).append(tags.removing().size() == 1 ? " file of " : " files of ").append(REMOVING).append(".\n");
            for (String file : tags.removing()) b.append("  - `").append(file).append("`\n");
        }
        f.lacking().forEach((what, files) -> {
            b.append("\n").append(files.size()).append(files.size() == 1 ? " file of " : " files of ").append(what).append(".\n");
            for (String file : files) b.append("  - `").append(file).append("`\n");
        });
        if (f.leftOut().isEmpty()) return b.append("\nNothing of the mod's content is left out.\n").toString();
        b.append("\n## Left out of the content\n");
        f.leftOut().forEach((reason, files) -> {
            b.append("\n- ").append(files.size()).append(" file").append(files.size() == 1 ? "" : "s").append(": ").append(reason).append(".\n");
            for (String file : files) b.append("  - `").append(file).append("`\n");
        });
        return b.toString();
    }

    /** Why a type can't be declared by the package, or null: its id and blocks in the package's namespaces, its blocks declared. */
    static String claim(String type, List<String> blocks, Set<String> owned, Set<String> declared) {
        if (type == null || !owned.contains(namespace(type))) return "its id isn't in a namespace the package owns (" + String.join(", ", owned) + ")";
        if (blocks.isEmpty()) return "no block makes it";
        for (String b : blocks) {
            if (!owned.contains(namespace(b))) return "its block " + b + " isn't the mod's, and the game refuses a type that claims another's block";
            if (!declared.contains(b)) return "its block " + b + " isn't declared in the content";
        }
        return null;
    }

    private static String namespace(String id) {
        int colon = id.indexOf(':');
        return colon < 0 ? "minecraft" : id.substring(0, colon);
    }

    /** The blocks the content declares: data/<namespace>/horizon/block/<path>.json. */
    static Set<String> declaredBlocks(Path content) throws IOException {
        Set<String> out = new TreeSet<>();
        Path data = content.resolve("data");
        if (!Files.isDirectory(data)) return out;
        try (Stream<Path> namespaces = Files.list(data)) {
            for (Path ns : namespaces.toList()) {
                Path blocks = ns.resolve("horizon").resolve("block");
                if (!Files.isDirectory(blocks)) continue;
                try (Stream<Path> s = Files.walk(blocks)) {
                    for (Path f : s.filter(Files::isRegularFile).toList()) {
                        String rest = blocks.relativize(f).toString().replace('\\', '/');
                        if (rest.endsWith(".json")) out.add(ns.getFileName() + ":" + rest.substring(0, rest.length() - ".json".length()));
                    }
                }
            }
        }
        return out;
    }

    /** The content's assets/ and data/ files, by their path in the package; anything else of the content's folder goes to `why`. */
    private static Map<String, Path> resources(Path content, List<String> why) throws IOException {
        Map<String, Path> out = new TreeMap<>();
        List<Path> all;
        try (Stream<Path> s = Files.walk(content)) {
            all = s.filter(p -> !Files.isDirectory(p, LinkOption.NOFOLLOW_LINKS)).sorted().toList();
        }
        for (Path f : all) {
            String rest = content.relativize(f).toString().replace('\\', '/');
            if (rest.equals("horizon-mod.toml")) continue;
            if (!Files.isRegularFile(f, LinkOption.NOFOLLOW_LINKS) || !(rest.startsWith("assets/") || rest.startsWith("data/"))) {
                why.add(Content.FOLDER + "/" + rest + " isn't a file of assets/ or data/, the content a package carries");
                continue;
            }
            out.put(rest, f);
        }
        return out;
    }

    /** What Horizon refuses in the content (content.rs at f1bb66f: check_path, check_namespace, the limits). */
    static List<String> contentProblems(Map<String, Path> resources, Set<String> owned) throws IOException {
        List<String> why = new ArrayList<>();
        long total = 0;
        for (Map.Entry<String, Path> e : resources.entrySet()) {
            String n = e.getKey();
            String[] parts = n.split("/", -1);
            boolean plain = parts.length >= 3;
            for (int i = 1; i < parts.length; i++) {
                String p = parts[i];
                if (p.isEmpty() || p.endsWith(".") || !p.chars().allMatch(c -> (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '.' || c == '-')) plain = false;
            }
            if (!plain) why.add(n + " is not a plain assets/ or data/ path (a-z, 0-9, _, . and - only)");
            else if (!allowedNamespace(parts[0], parts[1], n.substring(parts[0].length() + parts[1].length() + 2), owned)) {
                why.add(n + " is in the namespace " + parts[1] + ", which the package doesn't own");
            }
            long size = Files.size(e.getValue());
            if (size > MAX_CONTENT_FILE) why.add(n + " takes " + (size >> 20) + " MiB: a content file takes 16 MiB at most");
            total += size;
        }
        if (resources.size() > MAX_CONTENT_FILES || total > MAX_CONTENT_BYTES) {
            why.add("the content takes " + (total >> 20) + " MiB in " + resources.size() + " files: Horizon takes 512 MiB in " + MAX_CONTENT_FILES + " at most");
        }
        return why;
    }

    /** Whether a mod may carry that file: its own namespaces, tags of the shared ones, vanilla's atlases, villagers' work blocks. */
    static boolean allowedNamespace(String top, String namespace, String rest, Set<String> owned) {
        if (owned.contains(namespace)) return true;
        if (top.equals("data") && (namespace.equals("minecraft") || namespace.equals("c")) && rest.startsWith("tags/")) return true;
        if (top.equals("assets") && namespace.equals("minecraft") && rest.startsWith("atlases/")) return true;
        if (top.equals("data") && namespace.equals("horizon") && rest.startsWith("tags/block/villager_secondary_poi/") && rest.endsWith(".json")) {
            String job = rest.substring("tags/block/villager_secondary_poi/".length(), rest.length() - ".json".length());
            return !job.isEmpty() && job.chars().allMatch(c -> (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_');
        }
        return false;
    }

    /** Why Horizon refuses that entry name (manifest.rs at f1bb66f: path_problem, part_problem), or null. */
    static String pathProblem(String name) {
        if (!name.chars().allMatch(c -> c < 128)) return "entry names must be ASCII";
        if (name.startsWith("/") || name.contains("\\") || name.contains(":")) return "entry names are relative and separated by `/`";
        for (String part : name.split("/", -1)) {
            if (part.isEmpty() || part.equals(".") || part.equals("..")) return "entry names have no empty, `.` or `..` parts";
            String stem = part.split("\\.", -1)[0].replaceAll(" +$", "").toLowerCase(Locale.ROOT);
            if (part.endsWith(".") || part.endsWith(" ")) return "no part of an entry name may end in a dot or space, which Windows drops";
            if (part.contains("~")) return "entry names may not hold `~`, which Windows short names use";
            if (Set.of("con", "prn", "aux", "nul").contains(stem) || (stem.length() == 4 && (stem.startsWith("com") || stem.startsWith("lpt")) && stem.charAt(3) >= '1' && stem.charAt(3) <= '9')) {
                return "no part of an entry name may be a Windows device name";
            }
            if (part.getBytes(StandardCharsets.UTF_8).length > 255) return "no part of an entry name may be longer than 255 bytes";
        }
        if ((name.startsWith("assets/") || name.startsWith("data/")) && !CONTENT_PATH.matcher(name).matches()) {
            return "a content file's path is `assets/` or `data/` then a namespace and a path of `[a-z0-9_.-]` (Horizon's check_path), as a resource's is";
        }
        return null;
    }

    /** A content file's path as Horizon takes one (horizon-mods' content.rs, check_path): vanilla's resource characters. */
    private static final java.util.regex.Pattern CONTENT_PATH = java.util.regex.Pattern.compile("(assets|data)(/[a-z0-9_.-]+){2,}");

    /** The crate's manifest: the dependency on the SDK, as the launcher wants it, and nothing else. */
    static String cargo(String id, String version) {
        return "# The mod's crate. Its id and version are horizon-mod.toml's, not Cargo's. Written by horizon-port-neoforge.\n"
                + "[package]\nname = \"" + id + "\"\nversion = \"" + (SEMVER.matcher(version).matches() ? version : "0.0.0") + "\"\nedition = \"2024\"\npublish = false\n\n"
                + "[dependencies]\n# The pinned SDK's API crate: the launcher builds against its own copy of the same build.\n" + SDK_DEPENDENCY + "\n";
    }

    /** Whether a folder is a package this tool wrote: its manifest pinned by `pack --sdk`, a crate and its code. */
    private static boolean ours(Path folder) throws IOException {
        Path manifest = folder.resolve("horizon-mod.toml");
        return Files.isRegularFile(manifest) && Files.readString(manifest, StandardCharsets.UTF_8).contains("(horizon-port-neoforge's pack --sdk)")
                && Files.isRegularFile(folder.resolve(SdkRust.LIB));
    }

    /** The manifest first, then the crate's manifest, the sources, then the content. */
    private static int order(String a, String b) {
        return Integer.compare(rank(a), rank(b)) != 0 ? Integer.compare(rank(a), rank(b)) : a.compareTo(b);
    }

    private static int rank(String name) {
        return name.equals("horizon-mod.toml") ? 0 : name.equals("Cargo.toml") ? 1 : name.startsWith("src/") ? 2 : 3;
    }

    private static String oneLine(String text) {
        return text.replaceAll("[\\r\\n]+", " ");
    }

    /** A source of the translation's as the package has it: no line that is only a comment, no indent. Its texts are never cut over lines. */
    static byte[] compact(Path source) throws IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream((int) Math.min(Files.size(source), 1 << 26));
        try (java.io.InputStream in = new java.io.BufferedInputStream(Files.newInputStream(source), 1 << 16)) {
            boolean start = true, comment = false;
            for (int c = in.read(); c >= 0; ) {
                int next = in.read();
                if (start && c != ' ') {
                    start = false;
                    comment = c == '/' && next == '/';
                }
                if (!start && !comment) out.write(c);
                if (c == '\n') {
                    start = true;
                    comment = false;
                }
                c = next;
            }
        }
        return out.toByteArray();
    }

    private static int refused(List<String> why, PrintStream out) {
        out.println("Not packed:");
        for (String w : why) out.println("  - " + w + ".");
        return Main.FAILED;
    }
}
