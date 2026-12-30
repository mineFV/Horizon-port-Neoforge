# CLAUDE.md

Notes for AI coding agents working in this repository: what to know before changing anything. The README
explains the project to its readers (the maintainer's request, 2026-12-04), with a progress bar near its top: of every
public or protected method a NeoForge 1.21.1 mod can call (the game, its client, NeoForge, eight open libraries), the
share whose stand-in here answers ("refuse" isn't counted as written), with a small bar for the game and its client,
NeoForge and the libraries; a mod's own translated methods aren't in it. Its figures are in `progress.json`;
`python3 tools/progress.py` writes the bar into the README (`--check`, run by the tests, fails when it is stale). At
each new measure, bring both files up to date, with the date. What a command does is in `--help`; the figures of trials on real
mods are kept in `essais/`, out of git.

## What this is

`horizon-port-neoforge` turns a **NeoForge** mod jar into a native mod for [Horizon](https://github.com/horizon-rust/horizon):
an SDK package, the format its launcher builds since about 2026-11-18 (below, "Found the hard way"). `port` writes all it
is made of in one folder, the bundle, and `pack` makes the package.

Until 2026-12-28 `port` went through Horizon-Translator's Fabric converter (`horizon-port`), for the licence check, the
Mixins and a bundle in the format Horizon had retired. The maintainer had it taken out, nothing of it reaching the package,
and with it Fabric mods and the licence check ("for those who use it, I find it too much").

**The goal is the whole mod** (decided by the maintainer, 2026-11-14): its content with its real properties,
its machines (block entities, menus, screens) and its logic, not only its wiring. The plan, in order:

0. the rules below, and a report that owns up to what it didn't read;
1. `dump`: the mod's real facts, read in NeoForge by Horizon's own oracle (done);
2. the content mod from those facts: `port --facts` runs horizon-port-pack's pipeline on them, then declares
   the blocks it leaves out (no vanilla template with their states) with state properties of their own (done);
3. the machines, from what NeoForge gives of them (`dump`'s machines file): types, ticking, menus (done);
4. **our own translator**, from bytecode to Rust, written from scratch here. Steps (a) and (b) are done: `translate`
   writes methods of numbers with Java's exact
   semantics, and objects in a uniform model chosen by the maintainer (2026-11-14): every object is an
   `Arc<Obj>` with a class id and its fields in slots, `null` is `None`, a virtual or interface call matches on
   the class, lambdas and arrays are objects too. Step (c) has begun: a method returns a `Result` (what Java throws is
   an `Err` holding the exception), try/catch/finally and class initializers that throw are translated, and Java's
   library is a model of our own (`lib/`), translated with the mod: Object, String (texts and their joins),
   Throwable and the JVM's exceptions, Record (its ObjectMethods), Enum, the boxes with their caches, Objects,
   java.util.function, the collections (ArrayList, HashMap and LinkedHashMap in the JDK's order, the sets, List.of
   and kin, Collections, Arrays, Comparator), Optional, StringBuilder, and Class objects (one for each type, class
   constants, getClass, isInstance, names, getEnumConstants, Enum.valueOf, Integer.TYPE and kin); lambdas box, unbox and widen as
   LambdaMetafactory does; EnumMap and EnumSet; streams (Stream, IntStream, LongStream, Collectors, spliterators),
   run as the JDK runs a sequential one. Step (c) is done but for what `lib/README.md` lists. Then (d) the game's API, done for
   all of Mekanism's methods (2026-12-25). Its flow is rebuilt as loops and labelled blocks.

### Step (d), the game's API: the maintainer's decisions (2026-11-16)

Nothing of the game's own code (Mojang's, NeoForge's) is translated or copied into the bundle: its classes become
stand-ins of our own, each behaviour certain (rule 4) or left out with a `TODO`.

1. **An object of the game is an `Obj` of a stand-in class in `lib/`** (ItemStack, FluidStack...), converted from
   and to Horizon's own type at a hook point. Horizon's are values it copies, so what the mod changed in place is
   written back when the hook point returns. Type tests and dispatch stay as they are.
2. **Value classes first** (Direction, BlockPos, ResourceLocation, Mth's constants, ItemStack's and FluidStack's
   plain accessors): their behaviour is taken from Horizon's own code (MIT) and public documentation, never from
   Mojang's bytecode. What isn't certain stays out.
3. **A mod's config** (`ModConfigSpec`): its defaults as `dump` reads them in NeoForge, then the player's values in
   Horizon's settings store (`horizon-hooks`' `settings.rs`, a file `horizon-<modid>.txt`).
4. **The mod's block entities are made by the translation**: at the `block_entity` hook point, its translated
   constructor runs, and the game's part is a stand-in `BlockEntity` in `lib/` (level, position, state), so the
   object is in the closed world. Screens come later.
5. **Libraries shipped with the game**: stand-ins in `lib/`, from their public API, for the classes the mod uses
   (Guava's HashBasedTable, fastutil's maps and sets), an iteration order exactly theirs or the class stays out;
   slf4j's Logger writes to Horizon's output.
6. **The translation stays out of the bundle for now** (it is the package's code since 2026-12-02). First, one translated
   method wired on `block_entity_tick`: its first run in the game, built by the maintainer (rule 2).

It is separate code that **calls** other programs and never contains theirs:

- Horizon's `horizon-port-pack` and `cargo-horizon-mod`: the content mod (`.hmod`), and checking it;
- Horizon's `tools/neoforge_oracle.py` (Python 3.11+): a NeoForge server with the mod and Horizon's exporter, for `dump`.
  Our own exporter (`exporter/`, carried in the jar as source) goes beside it through the oracle's `--deps`.

Java 21, no dependencies, one jar.

## Folders it expects beside it

```
<parent>/
  horizon-port-neoforge/   this repository
  horizon/                 a clone of horizon-rust/horizon, at a21f8a3947; target/release/ holds its two tools once cargo built them
  essais/                  optional: real mods tried by hand, their bundles and logs. Never in git
```

Elsewhere: `HORIZON_TOOLS` (or `--horizon-tools`) names the tools' folder.

## Commands

```bash
bash build.sh                 # build/horizon-port-neoforge.jar; warnings are errors
bash test/run-test.sh         # builds, writes the fixture, runs everything; ends with "Everything passed."
java -jar build/horizon-port-neoforge.jar --help
scripts/port.sh Mod.jar [Library.jar ...]   # what a person runs: fetches Horizon's source and a NeoForge server into work/, then dump, port and pack
```

The tool's commands: `metadata`, `analyze`, `dump`, `port`, `pack`, `standins` (the game's stand-ins against a server's classes and answers), `translate` (`--server`: a NeoForge server's libraries, for the game's supertypes; `--blockers`: `blockers.md`, which missing pieces alone would bring the most methods in, an estimate: choose the next stand-ins by it, not by translation.md's first reasons). The tests that
carry a mod's content over are skipped, with a note, without Horizon's tools.

## Rules that are not up for interpretation

1. **Horizon-Translator has no licence file.** Nothing of its code (`horizon-port`) may come in here, copied or adapted.
   Its clone isn't used any more.
2. **A converted mod is never compiled or run on your own.** `port` and `pack` compile nothing. Never start
   `horizon-launcher native-build` or pass `--trust-native-code`: Horizon's docs make that the player's decision.
   One exception, decided by the maintainer (2026-11-14): `dump` has Horizon's oracle load the original NeoForge
   mod in a NeoForge server (the one the maintainer installed, linked into Horizon's `.local/neoforge-oracle/`
   so the oracle downloads nothing) to read its registries. Run it only when the maintainer asks for that mod;
   `dump` itself never accepts Minecraft's EULA: it stops when the server's eula.txt doesn't say eula=true.
   The maintainer has read the EULA and accepts it (2026-11-14): for a NeoForge server of theirs that `dump`
   uses, an agent may write eula=true in its eula.txt, and says so.
   A second exception, decided by the maintainer (2026-12-17: "build, launch the game and run the tests yourself"):
   an agent may build the SDK packages this tool makes with the launcher (`native-build --trust-native-code`) into
   the test instance `mekanism-test`, play them there (`horizon-launcher play`) and drive the game with Horizon's own
   agent control (`horizon-ctl`, beside the installed version; the launcher's `mcp`) to check them. Only this tool's
   packages, only that instance: the maintainer's own instances and worlds aren't touched.
3. **Ask before downloading anything**: mods, NeoForge's installer or jars, the game, tools. Each time.
4. **No guessed correspondence.** Something is done only when it is certain: observed in the game, or read in Horizon's
   code, the public API or documentation. Anything else is left out, or left with a `TODO`, and the reason said. When
   unsure whether a case is certain, it isn't.
5. **Decompiled code stays out**: nothing here decompiles a mod. No mod jar,
   class file, game file or prepared resource is ever committed (`.gitignore` refuses `*.jar`, `*.class`, `*-src/`).
6. **NeoForge's mods alone, whatever their licence** (the maintainer, 2026-12-28). A jar made for Fabric is refused in plain
   words. A mod's licence isn't checked: `port` says which it is, and whoever shares the result answers for it.
7. **Git**: small commits that say one thing. Push to origin each time five commits are waiting (the maintainer's
   rule, 2026-12-19), once the tests that came with them passed, and say so; otherwise only when asked.
8. **Language**: code, comments, README and commits are in English. The maintainer writes in French: answer in French.

## Where things are

| File (`src/horizonneo/`) | What it does |
|---|---|
| `Main` | The command line |
| `ModJar`, `ModsToml`, `NeoForgeFrontend`, `ModInfo` | Reading `META-INF/neoforge.mods.toml` |
| `ClassData`, `Analyzer`, `Analysis`, `BusFacts` | `analyze`: listeners, registries, configs, Mixins, read from class files without decompiling |
| `Join` | `join`: several mods in one jar, as NeoForge lets a jar hold several, which `dump`, `port` and `pack` then take as any other (2026-12-30). Each is loaded in its turn (`ModsToml.loading`; `jexport_mod`; HorizonBridge.capabilities goes over ModList.horizonMods), its content carried apart (`Join.apart`: Horizon's tool takes one mod's) and put together under the package's `namespaces`. A mod can call the libraries joined with it; small mods carry the library model once. Three in one package answer as NeoForge's, block by block; eight of 2,183 blocks make one |
| `Port`, `Porting` | `port`: the whole conversion, in a temporary folder that is always deleted; PORTING.md, what the bundle says of itself |
| `Declarations` | Blocks the carry left out, declared from the facts on a plain template with state properties of their own |
| `Content`, `HorizonTools` | The jar's data and assets as a content mod, through Horizon's own tools |
| `Dump` | `dump`: links the maintainer's NeoForge server into Horizon's oracle folder, compiles our machines exporter against its jars, runs Horizon's oracle with it |
| `Machines` | The machines file: the package's code written from it (`sdk/`: the translation, the bridge, the block entity types), what the bridge gives the stand-ins of the server's; `report/machines.md` |
| `exporter/` (not in `src/`) | The NeoForge mod `dump` compiles at run time: places each block with a block entity and writes `<facts>.machines.json`, with the mod's creative tabs as NeoForge builds them for a player who isn't an operator, and each block's menu, the one it hands a player who uses it when it is no MenuProvider, with the item handler slot each menu slot shows (since 2026-12-04), and the game's ids the stand-ins are given (`game_ids`: the entity types whole, in the registry's order, since 2026-12-08) |
| `lib/` (not in `src/`), `Library` | The translator's model of Java's library: our own Java, from the API specification, compiled by `build.sh` with `--patch-module java.base=lib` into the jar's `model/`; its `native` methods in Rust. `Library.named`: of the game's constants (`game/`'s Blocks, Items, tags...), those alone that something reads go with a translation; `Library.kinds`: of the classes its blocks and items are of, those that something tells from a plain one |
| `OpenLibraries` | Which libraries outside the mod and the model may be translated from their own jars on demand (fastutil, JOML, Guava, Gson, commons, Brigadier, DataFixerUpper, Netty, ASM, SLF4J, and jars the mod carries in `META-INF/jarjar/` recursively, highest version winning; never the game's, NeoForge's or FML's), with their licences and licence files (`licenses/<jar>/`) |
| `StandIns`, `probe/` (not in `src/`) | `standins`: the stand-ins' signatures against a server's classes, and one probe compiled against both and run, their answers compared; with `--horizon-src`, the probe also runs as a mod (`probe/server/`) in a NeoForge server through `dump`'s path, the game's registries filled; with `--client` (a launcher's `libraries` folder with NeoForge's client of the same version, read and run as a library: no window, no game), the client's own classes too, and ClientProbe (`probe/client/`), a canvas on each side saying in the same words what is drawn |
| `game/` (not in `src/`) | The translator's stand-ins for the game's classes (step d): our own Java, from Horizon's code and the game's public API, compiled with `lib/`; checked against the real classes with `--server` (`Library.checkStandIns`). Its README says where each behaviour comes from and what differs |
| `tools/UnicodeTables.java` (not in `src/`) | Run by `build.sh`: Unicode's tables from the JDK that builds the tool, as Rust statics (`unicode.rs` in the jar) that the model's Character and String read |
| `fdlibm.rs` | fdlibm 5.3 in Rust, the module `jfdlibm` (copied into the jar by `build.sh`): StrictMath's results, which the translation gives for Math's and StrictMath's transcendental functions; `test/fdlibm/` compares it with the JDK's |
| `tools/NumberFormats.java` (not in `src/`) | Run by `build.sh`: each locale's number formats from the JDK that builds the tool (`numbers.rs` in the jar), which the model's NumberFormat reads; the keys Java 21 and 25 disagree on refused |
| `Bytecode`, `MethodRust`, `JarRust`, `JavaWorld` | `translate`, our own translator: every opcode decoded; a method's bytecode as a Rust function (its blocks as labelled loops and blocks, or as arms of a `match` in a `loop` when the flow is irreducible) and what it needs; the classes as the JVM resolves them (field slots, call selection, subtypes, class ids); the jar's methods, kept until what each needs is translated, as one module with the object model's runtime, dispatchers, type tests, class initializers and lambda classes, and why for the rest |
| `Tickers` | Which of the mod's methods a block entity's ticker runs: read in the ticker's class as the JVM wrote it during `dump` (else by its class's name), in `report/machines.md` |
| `BridgeRust`, `game/.../HorizonBridge.java` | The bridge (step d, decision 4): HorizonBridge, translated with the mod, makes, ticks, loads and saves its block entities as the game does, and fires the server's ticks; BridgeRust writes Horizon's side, `bridge.rs`, which keeps the objects by position and turns NBT both ways; `jexport_mod` (JarRust) makes the mod's @Mod object first, and HorizonSubscribers registers its @EventBusSubscriber classes |
| `testmod/counter/` (not in `src/`) | A made-up NeoForge mod (MIT) whose block entity counts its ticks and saves them: the end-to-end test, built against NeoForge (`build.sh`) or against the stand-ins (the tests) |
| `SdkRust`, `SdkPack` | `pack`: the bundle as an SDK package (a folder and its `.hmod`): the content, `[native]` pinned to an SDK's build, a crate on `horizon-mod-api` whose `impl Hooks` declares each block entity type with a Part that ticks it through the bridge (`lib.rs`, `types.rs`), the bridge on `mod_api` (BridgeRust.SDK_NBT) and the translation, which `port` leaves in `sdk/`; the mod's creative tabs (`sdk/creative_tabs.json`, from the machines file) as Horizon's content declares one |
| `Models` | `pack`: a block model drawn through a model loader of the mod's that the tool knows (Mekanism's energy cube), written with the elements the loader draws without the block entity's data, and the item the mod draws from that block given its model; Mekanism's data-based models as the one drawn without data; its transmitters' OBJ through NeoForge's loader, in pieces their block entity draws from its connections (`SdkRust`'s lib.rs); the blocks a renderer of the mod's draws as an entity model layer (`LAYERED`: the personal chest) |
| `Menus` | `port` writes `sdk/menus.json` from the machines file, `pack` declares them: each machine's container, its menu type (`data/<ns>/horizon/menu/`), its screen laid out as NeoForge's menu lays it out, and the energy gauge the tool knows (Mekanism's cubes'), drawn as the mod draws it |
| `apis/` (not in `src/`), `game/.../HorizonMekanism.java` | The glue for Mekanism's own API: what its menu slot takes, its energy; compiled against `apis/` (the API's signatures alone, left out of the model by `build.sh`), in Mekanism's translation alone (`Library.glue`) |
| `EntitiesRust`, `game/.../HorizonEntities.java` | `src/entities.rs` of a package (2026-12-23): what the mod's Java asks of Horizon's entities, players, rays, drops, blasts and chunks, answered through Horizon's API; the tags among the answers handed as they are (`bridge::hand`). Type-check it after each change (`essais/tools/counter_api.sh`) |
| `ScreensRust`, `ScreenTextures`, `game/.../HorizonScreens.java`, `HorizonDrawing` | The mod's own screens (2026-12-23): its Java draws a frame on a GuiGraphics that writes down the pieces, `bridge.rs` gives them to the package's `screens.rs`, which paints them through Horizon's API under and over the slots, hands the mouse and the keys to the screen first, and sends its server the clicks on slots Horizon's menu has none of (a menu button's number); the textures they draw, where Horizon's screens find a mod's |
| `Entities` | The mod's own entity types, as `dump` read them: a living one is a content type on a mob of the game's whose behaviour is all goals (they go as it comes, the mod's Java having its own), any other its Java's alone (below); both tick in Java (`HorizonOwnEntity`) |
| `DrawsRust`, `WorldTextures`, `game/.../HorizonPainter.java`, `HorizonClient.java` | `src/draws.rs` of a package: what the mod's own renderers draw in the world once a frame, block entities, entities, particles, its laser and lightning, drawn through Horizon's API (what lets nothing through as the block's faces, the rest by a render pipeline for each picture); the pictures they draw, put where Horizon's atlas has them |
| `LooksRust`, `ItemModels`, `game/.../HorizonItemLooks.java`, `HorizonWorn.java` | `src/looks.rs`: items drawn by the mod's own code or changed by numbers of its (`<mod>:drawn`, `<mod>:overrides`), the sides a block entity's data draws (`Models.Sided`: Mekanism's energy cubes), its worn gear, its arm in first person. An item whose model is read by a loader of the mod's own (`<mod>:made`, 2026-12-29) has its faces made by the mod's Java for each way it is shown, and again each frame while it is used (`<mod>:used`) |
| `EventsRust`, `game/.../HorizonEvents.java` | `src/events.rs`: what happens in the game, told as NeoForge's events when a listener of the mod's hears them, what they make of it given back. `essais/tools/events.py` says which of those a mod listens to are never sent |
| `BlocksRust`, `game/.../HorizonSays.java` | `src/blocks.rs` (2026-12-29): what the game does to the mod's blocks and has them do: neighbours that change, ticks by chance and at a time, bonemeal, who stands on them, falls on them or shoots them. What a hook waits for is asked of the Java at once, where a level alone can answer; the rest is told as the level's turn ends (`turn_ends`) |
| `SaysRust`, `game/.../HorizonSays.java`, `Adjusted` | `src/says.rs` (2026-12-24): what the game asks of the mod's items, blocks and entities besides its events, when their classes override it (comparators, redstone, a tool's speed and what it harvests, turning in a structure, light, blasts, paths, placing); `Adjusted` changes the content's blocks for it. `essais/tools/overrides.py` lists the game's methods the mod overrides that nothing asks |
| `HereRust` | `src/here.rs`: the mod's menus over none of Horizon's: an item's, an entity's, a second one of a machine's, one whose slots are windows of the mod's own (Mekanism's QIO dashboard). The mod's Java has the whole menu, Horizon a chest whose clicks do nothing by themselves |
| `SharesRust`, `game/.../HorizonBlockEnergy.java`, `HorizonBlockFluids.java` | `src/shares.rs`: energy and fluids between mods, each package a program of its own (2026-12-30). What a side of the mod's block gives (its IEnergyStorage, its IFluidHandler: HorizonBridge.sideEnergy, sideTanks, sideFluids) is offered as Horizon's ENERGY and FLUIDS; what its Java asks of another mod's block is asked of Horizon's ("power", "tank"). Horizon's go by transactions, which the Java can't take back: what others move is tried on the Java, noted in the transaction (an attachment), and done by the Java once none is open, before it ticks |
| `ToldRust`, `game/.../HorizonAfar.java`, `HorizonWire.java` | One who plays from another game (2026-12-28). Their client has no server of the mod's in its program: what its Java needs is sent by the package's own two channels. `<mod>:java`: the mod's payloads and what NeoForge itself tells a client (the update tags of the block entities in its chunks, the menu it opens and what it was opened with, the synched data of the mod's entities, what one that isn't alive is made of), a buffer's values as a text of units (HorizonWire). `<mod>:told`, `src/told.rs`: what others wear of the mod's, the server's settings, the names of its tags. `lib.rs` says who plays here (`plays_here`: the world's owner) and whether this client's server is another game's (`away`) |
| `Moved` | The game's pictures that Minecraft keeps under another name since 1.21.1 (2026-12-29): one table, which the package's screens, its drawing in the world and its models read. Found by comparing the two versions' pictures (essais' `moved_pictures.py`) |
| `Fluids`, `ItemContent` | The mod's fluids as Horizon declares them (`data/<ns>/horizon/fluid/`), buckets drawn with their fluid; what a furnace burns and what glides, where an item's template says otherwise than NeoForge |
| `Advancements`, `game/.../HorizonCriteria.java` | The mod's advancements in 26.3's form, its own triggers fired by its Java |
| `Arms` | The shape of the mod's transmitters, arms and all, as one more property of the block's state (`horizon_arms`), which the Java never sees |
| `Boxes`, `Cells` | A block's shape in the sixteen boxes Horizon takes for one, as near to the whole as may be; the blocks that fill the other cells of a larger one (Mekanism's bounding blocks) with its shape there, by one more property of their state (`horizon_cell`), which the Java never sees. A click, a tool or a break on one is the machine's (lib.rs, `larger_at`) |
| `Reflection`, `game/.../HorizonScan.java` | What of the mod's classes its code finds at run time by a name, and what FML's scan of its jar gives: listed as it is translated, only they are found |
| `AccessOpener` | The game's classes with what NeoForge's access transformer opens, for `standins` to run them as a library |
| `leveldat.rs` | Whether a world is hardcore, read in its level.dat: Horizon's API doesn't say it |
| `Worldgen` | `pack`: the mod's features and NeoForge's biome modifiers, which Horizon reads where their types are the game's; Mekanism's own types (its ores, its salt), the game's with their numbers in its config, written with that config's defaults (`dump` keeps the mods' config files since 2026-12-23, `port` writes `sdk/configs.json`) |
| `Structures` | `pack`: the mod's structures, their sets, pools, lists of processors and templates, which Horizon reads as they are where their types are the game's (2026-12-29); one of a type of the mod's own is left out, and what is made of it |
| `game/.../HorizonDataRegistries.java` | The mod's own registries that a world's data packs fill (NeoForge's DataPackRegistryEvent, 2026-12-29): read as the world opens, by the mod's codecs, from the files the package has under `data/<ns>/<registry's namespace>/` |
| `Drops` | What the item of a broken block takes of its block entity, read in the mod's loot tables (`copy_components`, `copy_name`), in 1.21.1's form and in 26.3's, which the carry writes; the tables naming loot functions of the mod's written without them, those its Java does to what a block drops (HorizonLoot). `SdkRust`'s lib.rs asks the Java for it (`bridge::broken`, `packed`) and puts it on the drop |
| `JarData` | What of the mod's data files the bridge gives the stand-ins: how many recipe files, its own registries' tags and those of the game's registries that have none but the mod's (component types), its data maps' files (`HorizonDataMaps` reads them) |
| `game/.../HorizonCrafting.java`, `SdkRust`'s `Crafting` | The mod's own kinds of crafting recipes (a serializer of its whose type is the game's crafting): kept by Horizon as their files are, what a grid gives asked of the mod's Java (2026-12-23) |
| `ServerTags` | The tags a NeoForge server gives a mod that no file of its own does: NeoForge's convention tags and those Minecraft 26.3 dropped since 1.21.1. `port --server` writes `sdk/tags.json` from the server's jars, `pack` puts them in the package, in the order a server's tags have |
| `localtime.rs` | The system's local time (its zone files read), for java.time's now(), copied into the jar by `build.sh`; `test/localtime/` |
| `scripts/port.sh` (not in `src/`) | The whole conversion from the jar alone, for whoever uses the tool (2026-12-28, the maintainer's idea). It downloads into `work/`, and asks before Minecraft's EULA and before building into the game: an agent runs it on made-up commands, as the tests do, or with `HORIZON`, `HORIZON_URL` and `SERVER` naming what is here already |
| `Report` | `report.md` and `report.json`: what the mod does and what became of each part, how much of each class is translated, which events it listens to that nothing here sends |
| `Toml`, `Json` | Small readers |

## How the code and the tests are written

- Final package-private classes, records for data, no reflection, no third-party library. A comment says why.
  `exporter/` is a NeoForge mod, not the tool: it uses the game's Gson, and reads two private fields of the game
  (`AbstractContainerMenu.dataSlots`, `Level.freshBlockEntities`), each with why.
- What the tool prints is plain and owns up to what it didn't read (`note:`).
- Unit tests are plain programs (`test/java/horizonneo/*Test.java`, counted by `Checks`). Command-line tests are
  in `test/run-test.sh`, with `exits`, `says`, `lacks`, `is_file`, `no_file`.
- The fixture is written by `test/make-fixture.sh`: made-up mods and stand-ins for NeoForge, the game and
  Horizon's source. Nothing in it comes from a real mod. When a real jar shows a bug, reproduce its shape in
  the fixture, then fix it.
- The tests compile nothing but their own Java. One exception: where `rustc` is, the translation of their own made-up class (`test/translate/`) is compiled and run
  beside the Java, on the same inputs, and the outputs must be the same. Never a real mod's translation.
- Every change comes with its test, and `--help` says what a command does and what it doesn't.

## Found the hard way

- **A stand-in that lacks one of its class's overrides is left out whole, with all that uses it** (2026-12-23): the translator drops a
  stand-in that would inherit a method the game's own class declares again (rightly: it would run another's), so declaring one more
  method in Entity, Item or Block takes out every subclass that doesn't declare it too. The count then falls for no visible reason: a
  wave of a hundred new classes took Mekanism from 705 methods left to 920. `essais/tools/left_out.sh` lists them in twenty seconds;
  run it after each change to a class others extend.
- **Write the probe before believing a draft** (2026-12-23): of the first draft of the enchantments, effects and placed blocks, 186
  answers of the 1000 asked were the server's otherwise, half of them for what no one would have thought of (a book takes any
  enchantment from a table; an effect written without its cures has none, not the usual ones). The loop (write, `standins_bg.sh`,
  `standin_diff.py`) takes a minute; a rule fitted on many random cases (RecipeMatcher's order, the table of angles) needs no reading of
  anyone's code.
- **A thread the mod starts has no one to answer it** (2026-12-23): the bridge answers the one thread it calls. Mekanism's digital
  miner searches on another: it got no answer at all, so it never found an ore. Such questions are queued and answered as the server's tick ends.
- **Horizon's API isn't all in its prelude, and its enums are open** (2026-12-23): name each type from the crate's root, and end each
  `match` on one with `_`.
- **A mod's own screens can be tried in seconds out of the game** (2026-12-23): `essais/harness/jvm` runs the mod's own
  bytecode over the stand-ins on the JVM, refusing where the translation refuses, where the translation itself takes twelve
  minutes to build; both benches read the same scripts and print the same lines, so comparing them checks the translator on
  Mekanism. Its `monkey` hovers and clicks everywhere on every machine's screen (30 000 presses): each reason a screen stopped
  was found there. A bench more lenient than the translator hides what stops a game: it made lazily a lambda the translator
  refused at once, and the package didn't load.
- **FML gives an @EventBusSubscriber's methods to the bus of their event, whatever bus the annotation names** (2026-12-22,
  observed on FML 4.0.45): Mekanism's client classes name none and listen to the mod's. Read as the annotation says, none of
  their events came.
- **The client's classes can be observed without a client** (2026-12-22): NeoForge's client jar and its libraries, read from a
  launcher's folder and run as a library, objects made without their constructors where these need a window, answer what a
  screen asks and does (essais' explore_client.sh, ClientProbe). A first draft written from what one thinks the game does
  differed in 22 of 330 answers.
- **Counting references frees no cycle, and Java makes them all the time** (2026-12-23): a LinkedHashMap's entries, an
  exception that is its own cause, an inner class and its outer. In the game, Mekanism's package grew by 65 MB a second, to
  17 GB in four minutes. The runtime looks for them since (JarRust's CYCLES: the objects that may close one are noted, and a look
  between two calls takes out what only itself holds, as CPython does), only while no other Java thread runs. An executor's
  thread that waits doesn't count as running, or it never looks. After fourteen minutes: 1.1 GB, steady.
- **Test what a game does once it is started again, in a new process** (2026-12-23): both benches made a machine again from its save in
  the process that had placed it, where its owner was known. In the game, started again, each of the 99 machines with an owner
  asked their name, which refused, and none was made any more: their data stayed as it was, so comparing the region files
  showed nothing. `essais/harness/harness.py --fresh` does it in four seconds.
- **Place the machines as a player does** (2026-12-23): a machine with an owner tells its neighbours through solid blocks, which one
  placed by no one never does; that refused, and each machine placed in the game was made anew, empty, at its first tick. The
  benches place them by a FakePlayer since (trace-v38).
- **Horizon's own copy of a block entity's slots is `Items`; Mekanism's own save says `items`** (2026-12-23): two keys, one letter's
  case apart. A filter of the wrong one had passed every test.
- **Horizon's documentation says where it looks, the version at hand may not** (2026-12-23): its docs/mods.md takes 1.21.1's
  `worldgen/configured_feature`, and 2b77287 doesn't read it: "11 placed features cannot run", at the head of stderr.log, and no
  ore. Read that log's first page at each first game of a package.
- **A Java constant is at most 65535 bytes** (2026-12-22): a Rust template in one text block stops compiling past it: split it.
- **The translator's fixed point asked the same virtual call from thousands of methods** (2026-12-23): with a screen's classes
  among the objects there are, Counter's strict translation took minutes; the answer for each call kept for one set of
  objects, seconds. The output is compared before and after such a change (essais/tools/translator_same.sh).
- **The mod's own object is one of the objects there are, though no instruction of the mod's makes it** (2026-12-22): the
  bridge does (`jexport_mod`). The translator didn't count its class, so a call on it had no arm of its own: Mekanism's
  listeners bound to the mod's object (`this::...`) panicked ("entered unreachable code") the first time one ran, and its
  recipes, tags and reload listeners never came. Neither rustc nor the tests saw it, no made-up mod having one: Counter
  has since. Found by running Mekanism's package out of the game, on a made-up world (`essais/harness`, about five
  minutes to build, two to run its 154 machines), before any 25-minute build for the game.
- **The tests read lib.rs, they don't type it** (2026-12-22): only rustc against the SDK the launcher keeps does. A
  package with a type error in it had been pushed. After each change to `SdkRust` or `BridgeRust`, type-check the package
  of Counter that way (`essais/tools/counter_api.sh`, half a minute).
- **The carry writes a mod's data in Minecraft 26.3's form** (2026-12-22): in a loot table, `functions` is `modifier`, one
  function or a list of them, each with `type` and `condition` where 1.21.1 has `function` and `conditions`. A first
  version of `Drops` read the jar's form alone, and found nothing in Mekanism's bundle: its test's tables were in the
  form its author had read. Read the bundle's own files before writing a reader of them.
- **A mod's tags aren't all in its jar** (2026-12-22): NeoForge's own jar names what `c:ingots`, `c:gems` or `c:ores` hold of
  the game's (iron, diamonds, ores), and every package up to v35 lacked them: a recipe on such a tag took the mod's items
  alone. A server reads a tag's files the game's first, then the mods', then NeoForge's, a tag in it replaced by what that
  one holds: 1226 of the 1236 tags of a server with Mekanism, to the last member and in order (essais' explore
  TagOrders); the other ten are those its files take members out of (`remove`), which Horizon's loader doesn't read: said
  by `pack`. Minecraft 26.3 dropped 26 of 1.21.1's tags. And a tag no one defines is empty in Horizon, as in the game:
  the bench, which answered that it wasn't known, had made a bug of it.
- **DataMapsUpdatedEvent comes after TagsUpdatedEvent, for the registries that have a file** (2026-12-22): a note here had
  it the other way round, and a first version sent it for every registry with a type. Both were guesses from what one
  server showed: a question asked with the cases that could differ (a type without a file, a wrong file, a file without a
  type: essais' explore DataMapEvents) settled it in a minute.

- **The game's error output is kept by the launcher, and the bridge's errors are there**: each run's stderr in
  `~/.local/share/horizon-launcher/run-records/<id>/stderr.log` (its `launch.json` names the version run), not in the
  instance's `logs/latest.log`. A mod that couldn't be loaded says so there (`[mekanism] the mod couldn't be loaded:
  ...`) and the game goes on without its Java: read it after every game the maintainer reports on (2026-12-08: no run
  of Mekanism's package had loaded its Java, below).
- **A trace with air around a machine misses what its neighbours are asked** (2026-12-11): trace-v113 placed the cubes
  at y = 120, so NeoForge's capability lookup never asked a block of the game's anything; in the maintainer's world the
  creative cube sat on grass, and its first tick asked whether the grass has a block entity, which refused. And a check
  by reading is only as good as its patterns: `refusals.py` and `reach.py` looked for `new UnsupportedOperationException`
  by a class id that had shifted (282, then 293 in translated-v113r), so every refusal a stand-in throws that way was
  missed, that one among them. They read `JID_UNSUPPORTED` from the translation now; run on the cube's emit path, it is
  the only refusal there on a game block (the trace's results were in the scratchpad, wiped: keep them in `essais/`).
- **A trace runs in one game tick unless it moves the time on** (2026-12-10): phase 1's steps ran in the server's
  ServerStartedEvent, at game time 0, and Mekanism's setChanged marks its chunk only when the time moved on since it
  last did (TileEntityUpdateable.setChanged): the trace never saw markChunkDirty, which every placed cube ran first in
  Horizon. `essais/mekanism/trace-v113` runs the maintainer's own test (the creative tab's full creative cube, its
  stack's components given as HorizonBridge.applyStack gives them; a basic cube from its tab stack against its front;
  both ticked 40 times, the time moving on each tick; saved, loaded): in NeoForge the basic cube fills (1,600,000 FE).
  Placed without its stack, a basic cube has no face configured (its item's defaults give them) and takes nothing.
- **Making a mod's items is part of loading it in Horizon** (2026-12-08): NeoForge makes every registered object at
  RegisterEvent, before RegisterCapabilitiesEvent; Horizon makes one when it is first asked (HorizonRegistries), and
  Mekanism's capability registration asks every item of its own (ItemRegistryObject.registerCapabilities calls get()),
  so its items, their blocks, fluids (a bucket's), component types and armour materials are all made there, and one that
  can't be made stops the mod's loading. What that runs is what NeoForge ran registering those registries: in the
  trace (each method once, at its first run, in order), the RegisterEvent entries before the menus' (component types,
  armour materials, sounds, fluids, blocks, entity types, items, their blocks' items and buckets); menus, recipe
  serializers, features and the rest aren't made unless asked. Checked as the other contexts are (refusals.py on that
  part of entries.tsv).
- **A virtual call can refuse when no instruction is listed as refusing** (2026-12-08): a call whose object may be of a
  class that selects no translated method for it (a stand-in lacking the method: RegisterCapabilitiesEvent.registerEntity)
  refuses in its dispatcher, not at the call. translation.md listed the refusing instructions only, so reading it said
  the cube's path was clear while the mod's capability registration stopped every game. It now lists these calls too
  ("Virtual calls refusing on some classes", with the mod's methods that make them), and the check by reading crosses
  what a mod ran in NeoForge (`essais/mekanism/trace-v98/entries.tsv`) with both lists, a few calls deep into the
  stand-ins (`essais/tools/refusals.py translated.rs translation.md entries.tsv [phase[/event]...]`), through the
  virtual calls made on the game's types into every stand-in method they may select: a stand-in that refuses on some
  path is only a candidate, read in the mod's bytecode for the branch it takes. The first version of the check didn't
  follow those calls and missed the next stop (Mekanism iterates BuiltInRegistries.ENTITY_TYPE, whose whole the stand-in
  registry refused: bundle-v19, played 2026-12-08). With them, what the bridge runs (construction, configs,
  capabilities, the cube's steps) has nothing refusing left but branches the cube doesn't take (read: a custom name's
  JSON, the ServiceLoader of a service with no provider, a chunk asked of a reader that isn't a level, a game block's
  air, players tracking a chunk (there are none), a block's item for an item-like that isn't an item).

- **horizon-port-pack's `check` never reads the oracle's facts**; its pipeline does (`import`, `inventory --offline`,
  `carry <work> <key>`, with `<work>/oracle/facts.json`). And `carry` without a key takes only the mods the
  inventory classed as content: a mod it doesn't know (`unknown`) is carried only when named.
- **horizon-port-pack's carry declares a block only when a vanilla template has exactly its state properties**:
  Mekanism's machines (`active`, `facing`, `fluid_logged`) are all left out, though Horizon takes declared ones.
- **Horizon's oracle stops the server in its `ServerStartedEvent` listener**: the machines exporter listens at
  `HIGHEST` to run first. And NeoForge calls a block entity's `onLoad` only at the level's next tick, which never
  comes: the exporter calls it, then takes it off `freshBlockEntities`. Mekanism sets up its sides there.
- **Java's Double.toString and Float.toString pick the shortest digits as Rust does, but not always the same ones**:
  a value with one shortest digit is written with the closest two (4.9E-324), and between two shortest decimals as
  close as each other Java takes the one ending in an even digit, where Rust takes the higher. `Library` does both.
- **A type outside the jar and the model is still known when it is the JDK's**: `JavaWorld` reads its supertypes
  from the JDK the tool runs on (`jrt:/`). Without that, one class implementing `IntSupplier` made every question
  about `CharSequence` uncertain.
- **A lambda's class extends Object**: a call on it selects Object's methods first, even where its interface
  redeclares one (Comparator's `equals`); and of two default methods, the one a subinterface overrides isn't a
  candidate (List's `getFirst` over SequencedCollection's). A constructor reference (`Foo::new`) makes objects as
  `new` does: one whose superclass is outside the jar can't be made, and isn't counted among the objects there are.
- **An object whose supertypes aren't all known isn't made**: one of the mod's classes implementing another mod's
  interface (JEI's) would leave every "is it a List?" about the objects there are without an answer, and kept
  thousands of methods out. `translate --server` reads the supertypes (and the declared methods, for selection) of
  the game's, NeoForge's and their libraries' classes from a server's libraries; the client's classes and other
  mods' stay unknown. A default method of an interface read that way is the game's code: a call that may select it
  isn't translated. Type tests are answered once per set of objects: asking them per method took minutes.
- **Calling a static method initializes its class** (invokestatic, JVMS 5.5), from wherever it is called: each
  translated static method of a class with an initializer (or a superclass with one) starts with it. Without it,
  one called from outside the class (the game, the test's harness) ran with its statics unset (an `assert` fired:
  `$assertionsDisabled` is set by the initializer). Mekanism went from 8160 to 7302: the methods that left were
  static ones of classes whose initializer isn't translated, which Java would have run first.
- **Class objects come from tables the translator writes**: a type's superclass, interfaces, array component and
  flags (walked by `jinstance_of`), simple and canonical names (from the InnerClasses attribute, which `ClassData`
  now reads), and each enum's `values()`. A call to getEnumConstants needs the `values()` of every enum whose class
  object there may be (a class constant, or the class of an object there is).
- **Dropping a method is for good, though what dropped it may go later**: Enum.valueOf drops while an enum whose
  `values()` isn't translated has a class constant (in its own `valueOf`), and stayed dropped once that `valueOf`
  dropped in turn. So the translator checks every method again over the objects that the methods the mod's reach
  make, frozen; a method that would make one more stays out, so each method reached still has what it needs
  (`revive`). Two ways are run and the one leaving more of the mod's methods is kept: dropping first what drops
  whatever the objects are (a call, an initializer), or not; neither is always the larger (on Mekanism, not first:
  7668 against 7572; the test's `Tagged.pick` needs it first). Letting the objects grow with what comes back, until
  they cover it, brought fewer back (7497): the objects some methods make cost many others.
- **javac compiles an enum's `values()` with System.arraycopy when Object has no `clone`** (the patched java.base
  of `lib/`): the model's Object declares `clone`, so that values() clones `$VALUES` as against the JDK.
- **Dropping the callers of a method that can't be translated is one choice; dropping the makers of its objects
  is another**, and both leave each method with what it needs. A virtual call (Consumer.accept from
  Iterable.forEach) may reach every object of its type there is: one class of the mod, made in one place, whose
  method calls the game, kept every method that iterates out. Where a virtual call may reach a class (or a lambda)
  of the mod whose method isn't translated, its makers drop instead (`poisonable`): on Mekanism, 8967 methods
  against 7594; 8871 when it was done for calls on types outside the jar alone. A report gives one missing method
  for each class whose makers dropped; `HORIZONNEO_ALL_POISON=1` prints every one to the error stream, so that a
  stand-in newly reached (a world question, 2026-11-22: BlockState, Block, Level) gets them all in one pass.
- **A lambda whose method isn't translated is made all the same, and refuses when run** (the maintainer's choice,
  2026-11-23): making one needed its method, so a lambda nothing may ever call held its maker back, a class
  initializer most often (Mekanism's blocks make their loot tables' lambdas in theirs, which only the game runs),
  and with it every static method of the class. Its call throws an UnsupportedOperationException naming the method,
  as a method left out refuses; a constructor's reference refuses the same way while its class's initializer isn't
  translated, and so does one to a class that can't be made here, its superclass outside the jar or a supertype
  unknown (2026-11-25): Mekanism makes its menu types with their menus' constructors (ModuleTweakerContainer's, a
  menu of the game's AbstractContainerMenu), and MekanismContainerTypes' initializer held its items and the mod's
  constructor back. And a constructor's reference makes its object only where the constructor is translated: one that
  isn't refuses when run and makes none, so its class's methods aren't asked of the calls that may reach it (once
  AbstractContainerMenu had a refusing stand-in, Mekanism's menus counted as made, and their methods held the same
  initializer back). `translation.md` lists them under their own heading.
- **The runtime makes the JVM's own exceptions without a constructor**: their fields are the class's layout
  (`jthrown_layout`), not message and cause alone, or a field Throwable gained (the suppressed exceptions) would
  be read past the object's slots.
- **Monitors are by object, in one table**: the thread that holds each and how many times (reentrant), waited for
  on a Condvar; a synchronized method's body runs in a closure, so that its monitor is let go however it ends. Not
  modelled: Object.wait and notify, Thread.holdsLock.
- **The flow is rebuilt as Rust's own loops and labelled blocks** (`MethodRust.Structure`, after Ramsey's "Beyond
  Relooper"): a block a back edge reaches is a `'lN: loop` its back edges continue, one two forward edges reach
  follows a `'bN: { ... }` they break out of, any other is written inside its one predecessor's branch. A block in
  a try range still runs in its closure, which sets where it went. A loop entered at two places (an irreducible
  flow) keeps the `loop { match block ... }`.
- **A native can call the model back**: `Library.NATIVE_CALLS` names the methods a native's text calls
  (`{CALL0}`...), translated and reached with it; Thread.start's native runs `Thread.jRunThread` on a new thread
  of the system's.
- **A final sigma depends on the JDK's word boundaries, as its isBoundary gives them**: the legacy rules of its
  RuleBasedBreakIterator, read forwards, except that isBoundary backs up first, and from a pair of surrogates'
  low half reads on as if the pair were cut (a boundary right after any pair but the first thing in the text).
  `lib/java/lang/WordBreaks.java` was fitted on texts made at random until 600 000 of them gave the JDK's
  decisions; the test keeps 5 200.
- **DecimalFormat doesn't write Double.toString's digits from 1e16 up** (it keeps an older algorithm's, in Java 21
  and 25 alike): below, Double.toString's digits rounded half-even, a final 5 by the exact value, give its texts
  (6 million values). Its locale isn't the system's name read plainly: glibc must load every category's locale or
  all are "C" (one LC_PAPER naming a missing locale gives en_US), and the format locale borrows LC_MESSAGES's parts
  it lacks (C.UTF-8 under de_DE is en_DE). Observed with locales built by `localedef` into a folder and LOCPATH,
  no root needed. And Java 21 and 25 format 20 languages and 12 locales differently (en_FR): refused.
- **"It makes an object no other translated method makes" can name the wrong piece**: the revive pass admits only
  the objects that the methods reached from the mod's entry points make. A class initializer whose chain up to them
  breaks elsewhere can't bring a new kind of object (Guava's HashBasedTable in MekanismTags), however complete its
  stand-in: the piece to add is further up the chain (MekanismBlocks' sound types, 2026-11-23).
- **A model class outside java.* is Java's library's too** (`Library.library`: java, javax, jdk, sun): a Path's class
  is sun.nio.fs.UnixPath, which a program sees by its name. Counted as a stand-in of the game's, it was checked
  against the server's classes and failed `standins`.
- **Unicode's data comes from the JDK that builds the tool** (`tools/UnicodeTables.java`, run by build.sh): its
  version is the one the tests compare with. A mod's own JVM may have another Unicode version.
- **No class outside java.* extends a class of the model's that isn't public** (a nested one of java.util's): the
  JVM puts none but the JDK's in java.*. Without it, a cast to ConcurrentHashMap's Node[] over an array of a game
  class without `--server` dropped 1188 of Mekanism's methods.
- **The JDK the tests run on is 25, and its ConcurrentHashMap isn't 21's** where it shows: a map's constructor
  sizes the table for the map, putAll doesn't size it first. Probed with reflection on its table.
- **Remembering every "is a a t?" answer filled the heap**: a pair of strings per answer, millions of them (Mekanism
  ran out of 2 GB, Guava and fastutil with it out of 8). Each type's supertypes are found once instead (its chain
  of superclasses, all of them, whether one wasn't read): Mekanism translates in 1 GB, the same methods.
- **The output is the same run after run**: the natives, kept in a Map.ofEntries (whose order is salted per JVM),
  are written sorted. A `new LinkedHashMap<>(Map.of(...))` keeps that salted order: a bucket's model came out otherwise at
  each `pack` (2026-12-28). What is written as JSON goes through a TreeMap, or is put in one by one.
- **Every short input beats many random ones** (2026-12-28; java.util.regex): 600 000 answers on random patterns agreed with the JDK's, and then 10 401 of the 111 150 patterns of one to four signs didn't, nearly all
  for a `{` where no one would write one. Both judges are worth having: the random one finds what takes a long pattern. And judge against the Java the mods run on, 21: 25 answers otherwise here and there.
- **A final class has no subclass**: whether an object is an Integer (a cast the model's IntStream makes) has an
  answer even for an object of a class whose superclass is outside the jar.
- **javac casts a generic array to its bound**: `T[] universe = c.getEnumConstants()` with `T extends Enum` is a
  checkcast to `Enum[]`, a type test over every array there may be, which an array of a class whose superclass is
  outside the jar leaves without an answer. The model's Enum.valueOf, EnumMap and EnumSet take the constants as
  `Enum<?>[]` from `Class.jEnumUniverse`, which isn't the JDK's API (a mod, built against the JDK, can't call it).
- **HotSpot drops the message of a JVM exception it throws often at one place** (OmitStackTraceInFastThrow): the
  Java reference of `test/translate/` runs with it off.
- **Rust's `as` from a float to an int is Java's cast** (saturating, NaN to 0), but `f64::min`/`max` and `signum`
  aren't Java's on NaN and negative zero: the translator writes helpers of its own.
- **`Math.sin` and its kin have no exact counterpart in Rust, and HotSpot's aren't StrictMath's**: Java defines
  StrictMath's transcendental functions as fdlibm 5.3's results and lets Math's differ by an ulp; HotSpot computes
  Math's with intrinsics of its own. The translation gives StrictMath's for both (the maintainer's choice,
  2026-12-04): fdlibm 5.3 ported by hand to `src/horizonneo/fdlibm.rs` (the same double operations in the same
  order; Sun's notices kept), written once into a translated module whose methods call one. `test/fdlibm/` compares
  it with the JDK's StrictMath bit for bit on 778362 inputs (NaNs as one, as Java's equality takes them), and it was
  compared once on 108 million (three seeds of 2 million inputs a function, 2026-12-04): all the same. Measured
  2026-12-04 (JDK 25, x86-64): HotSpot's Math differs from StrictMath on 3 to 10% of inputs, by one ulp (two for
  log10 and tanh), and on none of the test's inputs for asin, acos, atan, atan2, sinh, cosh, expm1, log1p and hypot.
  Math.random stays refused (its generator's seed is the clock's).
- **A stand-in's anonymous class is named as one of the game's**: javac numbers them (`Codec$3`), and the game's own
  `Codec$3` has other supertypes, so `standins` refuses the stand-in (and one numbered past the game's isn't a class
  of the server's). Codecs run since 2026-12-05 (game/README.md, "Codecs"): their compositions are anonymous classes
  in DataFixerUpper, made here by HorizonCodecs' factories (a Horizon* class isn't checked against the game), and a
  helper class of a stand-in's is a Horizon* class of its own (HorizonRecords, HorizonListCollectors), not a nested
  one. NbtOps keeps its one anonymous class, a MapLike, as the game's `NbtOps$1` is. DataFixerUpper's behaviour is
  MIT's to read, but each one here is also observed (CodecRunProbe: about 650 answers through NbtOps, records of one
  to sixteen fields among them); NbtOps' (game code) only observed. Mekanism, measured: 2849 instructions refusing in
  1252 methods (from 3176 in 1356 with the inert codecs): 22594 of 24149 with nothing that refuses. The game's codecs
  a mod builds a stack's own codec from run since 2026-12-18 (Mekanism saves the items in a machine's slots with
  SerializerHelper's): ResourceLocation.CODEC, ItemStack.ITEM_NON_AIR_CODEC, DataComponentPatch.CODEC (DataFixerUpper's
  dispatched map, modelled for it) and ExtraCodecs' two int codecs (their own messages; `Codec.intRange` had been
  guessed), each observed in a server (StackCodecProbe).
- **A stack's components are written through RegistryOps, whose record builder isn't NbtOps'**: DelegatingOps hands
  everything to NbtOps but its builders, which are DataFixerUpper's own on the RegistryOps (observed: OpsProbe), so
  several components' errors come in the patch's order (DataFixerUpper's MapBuilder joins them first to last; NbtOps'
  own builder, last to first). A probe that saves a stack with null registries in the stand-ins (GameProbe.REGISTRIES
  is the server's only) took NbtOps' path and showed the reverse: the probe asks GameProbe.registries(), the bridge's
  in the stand-ins, and HorizonComponentCodecs, like the game, throws on null registries. A mod's component types
  run their own codecs (ComponentProbe.own, BlockItemProbe.applied: a type of the probe's like Mekanism's energy).
- **The translator's world is closed, and a type outside the jar hides its own supertypes**: a type test or a
  virtual call that would need them isn't translated. A type outside the jar can't be a subtype of one of the
  jar's (the game doesn't know the mod), so questions about the jar's own types stay certain. The fixed point
  only drops methods: one dropped for an uncertain question asked about an object another dropped method made
  stays dropped, which is sound but keeps out some that could be translated.
- **A face's item handler may be a proxy with its own slot numbers** (Mekanism's): where a face slot is in the
  container is measured by putting an item through it. Slots no item goes into (outputs only a machine fills)
  stay unmapped, and said.
- **Horizon opens a mod container's menu only on a block whose template opens one** (`storage.rs`: chest,
  barrel, furnace...). The declared machines are on plain templates, so no menu is wired yet. Mekanism's block
  entities aren't `MenuProvider`s either: the mod opens its menus in its own code.

- **A stand-in of the game is useless until Object's methods are modelled on it**: the world is closed, and some
  method always calls `hashCode`, `equals`, `toString` or `compareTo` on an Object (a HashMap, a text joined with
  one, a sort): an object whose own isn't translated can't be made. Unmodelled, Vec3i's hashCode took Mekanism from
  9075 to 7955 (every HashMap user dropped) until a stand-in's makers drop instead (`poisonable`); BlockPos and
  Direction couldn't be made until Vec3i.compareTo and Direction.toString were (observed in the game, `standins`).
  The same holds for every member a mod calls: one missing (Mekanism's Direction.getClockWise) keeps every Direction
  out, so a stand-in counts only once it covers the API the mod uses.

- **The translation runs on the server's side, and that decides branches** (`MethodRust.sides`, 2026-11-22):
  FMLEnvironment.dist is DEDICATED_SERVER and every level it sees is a server's (the stand-ins' Level can't be a
  client's), so a jump on `level.isClientSide`, `isClientSide()` (when no class of the jar declares its own) or
  `FMLEnvironment.dist.isClient()` just before it goes one way; the test still runs, and what only the client's way
  reaches isn't needed. Mekanism's machines were held back through `world.isClientSide()` in PlayerState. A test on a
  parameter (`clearPlayer(uuid, isRemote)`) isn't folded.
- **NeoForge's "server" jar holds 384 classes of the client** (`net/minecraft/client/Minecraft` among them), marked
  `@OnlyIn(Dist.CLIENT)`: on a dedicated server NeoForge refuses to load them, and an instruction naming one throws,
  when it runs, `RuntimeException: Attempted to load class X for invalid dist DEDICATED_SERVER` (observed in the
  server, by Class.forName and by a direct call alike). A class of the game absent from the server's libraries throws
  NoClassDefFoundError there instead (the JVM resolves lazily). The translator writes both (`MethodRust.absentAt`),
  with --server only (another mod's classes too, below). Making that client code
  translatable first lowered Mekanism's count (12110 to 11578): it reaches stand-in methods the client calls
  (Component.getVisualOrderText, Vector3f.cross), whose objects' makers drop until they are declared; declared (the first refusing, cross and normalize observed against JOML), and an array of such a class (anewarray, multianewarray, which resolve its element's class) refused too, Mekanism reached 12318 (2026-11-22). An array of a class of the mod's whose supertype is the client's (Mekanism's PlayerSound) isn't translated: what loading such a class does on a server isn't observed, and the array among the objects there are left every "is it an Enum[]?" without an answer. With fastutil's long hash set and map (Long2ObjectOpenHashMap, LongOpenHashSet, their interfaces and views, observed against fastutil): 12337. Math.log10 where Java's specification fixes it (10^n is n, zeros, below zero, NaN, infinity), else refused at run time (HotSpot's intrinsic has no exact counterpart): 12342. 2026-11-22: the game's random generator (RandomSource, LegacyRandomSource, after Horizon's horizon_core::random, observed; nextGaussian refused), whether a chunk is loaded asked of Horizon's world (hasChunk, as Horizon answers it in game/raids.rs; ChunkStatus.FULL and getChunk's null observed in a server), and the block methods that code then reached (getCloneItemStack, handleNeighborChanged, onNeighborChange, observed with recording blocks; BlockGetter's members, a level's block entities and fluids refused): each one missing had dropped every maker of a block, a state or a level (12096): 12392. 2026-11-23: NumberFormat and DecimalFormat on the system's locale (the maintainer's choice), the JDK's data for every locale, the default locale as the JDK makes it from the environment on Linux, observed: Mekanism's TextUtils.<clinit> translates: 12405. Paths (java.nio.file.Path as the JDK's UnixPath, Files.isDirectory and createDirectories), FMLPaths (the game's folders under the current one) and DimensionType's height limits, observed: MekanismConfigHelper.<clinit> translates: 12410. NeoForge's common tags Mekanism names, Guava's HashBasedTable (Guava 20's classes and views), particles, blocks' sound types and sounds, custom stats' ids, Properties.ofLegacyCopy, observed: the config's chain reaches ore anchors (WorldGenerationContext) and BlockShapes (VoxelShape's algebra): 12423. VoxelShape's algebra after Horizon's horizon_core::geometry::shape (MIT): shapes, joins, optimize, boxes, observed on 1351 shapes and joins; Rotation; a state's shapes asked with a CollisionContext refused (missing, they dropped every maker of a state, 12136): BlockShapes and the config's chain reach Mekanism's lambdas of loot tables: 12432. A lambda whose method isn't translated made all the same, refusing when run (the maintainer's choice): the blocks' initializers that make loot tables' lambdas translate (BlockPersonalStorage), 951 lambdas refuse: 12495. Another mod's class that isn't there throwing where it is named, as the JVM does (the maintainer's decision; NoClassDefFoundError and its cause observed in a server): ComputerCraft's helpers translate, 238 places throw: 12643. DeferredRegister's register by a function, NonNullList, ModelProperty, BowItem and ProjectileWeaponItem, BlockCapabilityCache (made; asking it refuses), observed in a server, and the server's libraries as it runs them (Guava 32, not its installer's 20): MekanismSounds' and AttachedEnergy's initializers translate; the chain then stops at fastutil's Reference2ObjectOpenHashMap (ContainerType) and IntArrayList, and Vec3.yRot: 12694. fastutil's map by identity and IntArrayList (with the JDK's ListIterator, PrimitiveIterator and Spliterator.OfInt in the model), the game's sine table as 1.21.1 indexes it and Vec3's rotations, observed (2026-11-24): ExtendedFluidHandlerUtils.insert and ContainerType's constructor translate; the cube's chain then stops at fastutil's Object2ObjectArrayMap (TileEntityMekanism's frequencies, so every block entity's constructor), the game's Enchantments.SILK_TOUCH and RecipeType.CRAFTING, TranslatableEnum's default getTranslatedName, Block.getDestroyProgress and Vector3f.rotate: 12713. fastutil's Object2ObjectArrayMap and empty set, the game's enchantments' keys and recipe types (in BuiltInRegistries.RECIPE_TYPE), a state's destroy progress (its block's; the game's refusing), Vector3f.rotate refusing, observed, and a mod's default method selected over the game's it overrides (TranslatableEnum's): VoxelShapeUtils' and Upgrade's initializers translate; the cube's chain then stops at DeferredRegister.addAlias, Block.shouldCheckWeakPower, ChunkPos.asLong, Items.CRAFTING_TABLE, BlockStateProperties.OPEN, InteractionResult.PASS, fastutil's BooleanConsumer (the cube's constructor), a biome's temperature (TileEntityMekanism's) and BucketItem: 12824. ChunkPos (Horizon's packing; hash, text, bounds observed), InteractionResult, the bed's and door's halves and their properties, fastutil's BooleanConsumer, the game's items Mekanism names, BucketItem, addAlias (lookups don't follow it, observed), a biome's temperature and weak redstone power refusing: 12895 (12749 while BlockStateProperties made its enum properties by their class, below). The chain then stops at NeoForge's Lazy, fastutil's IntSet and Int2ObjectMap, NbtOps.INSTANCE, NeoForgeRegistries.Keys.ATTACHMENT_TYPES and FluidDeferredRegister's anonymous fluid. fastutil's IntOpenHashSet and Int2ObjectArrayMap, NeoForge's Lazy, NbtOps.INSTANCE, NeoForgeRegistries.Keys, a dispenser's behaviours and a block entity's saveWithId and saveWithFullMetadata, observed (2026-11-25): MekanismAttachmentTypes' initializer translates: 12980. Every block entity's constructor then stops at HolderLookup.Provider.createSerializationContext (RegistryOps); the rest of the chain at a menu's superclass (ModuleTweakerContainer), DataComponentPatch.Builder.set, Holder.Kind.DIRECT, collectComponents, Executors.newSingleThreadScheduledExecutor, ItemAbilities.AXE_STRIP and SoundEvents.BUCKET_FILL. createSerializationContext and RegistryOps, Holder.Kind, DataComponentPatch.Builder (a patch holds the map of its builder, of its stack and the stack's copies, in fastutil's Reference2ObjectArrayMap: observed), a block entity's components, NeoForge's item abilities and 21 more of the game's sounds, observed; a single-thread scheduled executor whose tasks refuse; a constructor's reference to a class that can't be made, refusing when run (2026-11-25): 13046. Every block entity's constructor, and MekanismBlocks' initializer, then stop at ItemStack.listMatches (AttachedItems' equals, through ContainerType's initializer), then at NbtOps' own DynamicOps methods (TileComponentFrequency's saves); the rest of the chain at ArmorItem.getEquipmentSlot (MekanismItems, MekanismContainerTypes), Netty's DecoderException (Mekanism's initializer), Registries.TRIGGER_TYPE (its constructor), BlockEntity.triggerEvent (MekanismTileEntityTypes), java.time's Month (HolidayManager), UseOnContext.getPlayer (MekanismModules) and NeoForge's BaseFlowingFluid.Properties (MekanismFluids). The missing members that drop the most makers (`HORIZONNEO_ALL_POISON=1`): ItemStack.applyComponents(DataComponentMap) (120 classes, the inventory slots among them), Nameable.hasCustomName (76, the block entities), LinkedHashMap.firstEntry (73, the fluid tanks). Refusing stand-ins for what the cube never runs (below): 13171, and 95 pieces left for the cube's five methods (make, tick, load, save, and the mod's constructor), 66 of them named by code the bridge runs. A constructor's reference making its object only where the constructor is translated; Netty's codec exceptions, the registries' and levels' keys, an item's default stack, a block entity's block events, loading, model refresh and capabilities' invalidation, a level's capability listeners, Nameable's defaults, lists of stacks, GlobalPos, fluids' pickup sounds, NeoForge's fluid properties, observed; a SequencedMap's first and last entries; a level's key and game time asked of Horizon's world; more refusing stand-ins (HolderSet's tag sets, UseOnContext, LiquidBlock): 13237. The chain then stops at ItemStack.canEquip and Registry.getTag (missing on stand-ins the mod makes), the game's advancements' triggers (CriteriaTriggers, PlayerTrigger), Util.getRegisteredName, Component.Serializer.toJson (a block entity's custom name, saved), java.time's Month (HolidayManager), a bucket item's DispensibleContainerItem methods, and a class of the mod implementing another mod's interface (GrandPower's, behind its isLoaded). java.time's Month and a date's fields (today's date refusing: the system's time zone isn't modelled), the advancements' PlayerTrigger and SimpleCriterionTrigger (made as the game makes them; triggering them refuses) with refusing stand-ins for CriteriaTriggers and its triggers, Util.getRegisteredName, a stack's canEquip (its item's say) and a bucket's emptying methods, observed; Registry.getTag and Component.Serializer's JSON refusing (a renamed machine can't be saved yet); a class of the jar whose supertype isn't there throwing where it is named, as the JVM does (2026-11-26): 15027. The cube's chain then stops at ItemStack.canPerformAction (missing on ItemStack: its makers drop, every block entity's tick, load and save among them, and Mekanism's and its registries' initializers), SoundSource.BLOCKS (MekanismItems, MekanismContainerTypes, MekanismModules), BlockEntity.getUpdateTag (MekanismTileEntityTypes), Item.TooltipContext.of (the cube's constructor), LootContextParams.BLOCK_ENTITY (the mod's constructor) and Util.getRandom (HolidayManager).

- **What a mod runs is observed, and what it never runs refuses** (the first block's plan, phases 1 and 2,
  2026-11-25): Mekanism's energy cube was run in the maintainer's NeoForge server under the JDK's debugger (JDI: a
  one-shot breakpoint at the entry of every method of the mod's, set again at chosen marks, the event each ran under
  read from the stack; a scratch mod runs the cube as the bridge does). 7649 of its methods ran, 5714 in what the bridge
  runs: the mod's construction and registration (5465), its configs, its capabilities, and the cube's own steps (262).
  Of the 200 pieces that kept the cube's methods out, 145 never ran there: refusing stand-ins stand for them, made from
  the real classes' signatures by a helper (`game/README.md`). A refusing stand-in mustn't stand for a class that what
  ran names, or the code would translate and fail when run: those are left out. The observer, the trace mod, the
  analysis and the helper are kept with the results in `essais/mekanism/trace-v98`, out of git.

- **A class that isn't there throws where it is named, and only there** (the maintainer's decision, 2026-11-23, for
  another mod's classes): with --server, a class that isn't the jar's, the model's, one of the server's libraries, one
  the jar carries (META-INF/jarjar) nor the JDK's isn't there when the mod runs: a mod's translation runs alone on
  Horizon, even where a modpack would have the other mod. The JVM resolves a class the first time an instruction
  naming it runs, and each such instruction throws NoClassDefFoundError there, its message the name the instruction
  gives (an array's descriptor for `new X[2][3]` and `X[].class`), caused by the class loader's ClassNotFoundException
  with the binary name; a cast or an instanceof of null resolves nothing (observed in a server: the probe's
  AbsentProbe names a class deleted once compiled). Mekanism names ComputerCraft's classes behind
  `Mekanism.hooks.computerCraft.isLoaded()`, which held MekanismTileEntityTypes' initializer back. A class of the jar
  whose supertype isn't there (another mod's plugin: Mekanism's GPIntegration implements GrandPower's
  ILongEnergyStorage) can't be loaded (2026-11-26): each instruction naming it throws what loading that supertype
  throws, NoClassDefFoundError with the supertype's name caused by ClassNotFoundException, whatever the instruction (an
  array's class too); the JVM loads a class's interfaces first, in their order, then its superclass, each failing on
  its own supertypes alike (`JavaWorld.absentSupertype`; observed on Java 21 and 25, and in a server: AbsentProbe's
  classes implementing and extending ones deleted once compiled). Not modelled: the JVM's verifier may load such a
  class to check a type, and then the whole class naming it fails to link, earlier than the translation throws.

- **What can't be translated refuses when it runs, with `--refuse-when-run`** (`translate`, `port`; the first working
  block's plan, 2026-12-01, the maintainer having asked to measure first): under the translation's own rule (a method is
  translated only if all it may reach is), 1079 of the 1304 refused methods that Mekanism's cube ran in NeoForge waited
  on 17 pieces that no code it ran names (ItemStack.canPerformAction alone: 700), and each series of stand-ins showed
  the next layer (`essais/mekanism/trace-v98/measure-v102.md`). With the option, an instruction whose need can't be met
  throws an UnsupportedOperationException saying why when it runs, and only then; what only it leads to isn't needed
  (`MethodRust.refusingWhenRun`, as `absentAt` does). A method none of whose body can be (its bytecode, catching another
  library's exception, a type test that can't be told over the objects there are, initializing a class whose
  superclass is outside the jar) is written all the same, refusing when called (`MethodRust.writeRefusing`); a virtual
  call that selects no translated method on a class refuses on an object of that class (`Writing.dispatch`). Nothing
  is dropped for what it calls, initializes or makes (`JarRust.settleWhenRun`): no poison. Mekanism: 23846 of 24149
  methods translated, 303 refusing whole, 3176 instructions refusing in 1356 methods, type-checked by rustc; of what
  the cube ran, its construction (1011 methods), configs, capabilities and own steps (220) have none left, registration
  has (76 methods, 8 whole), which Horizon runs only for the entries asked for. Without the option, as before.

- **A mod may have a @Mod class for the client alone** (Mekanism's MekanismClient, `dist = CLIENT`): NeoForge doesn't
  make it on a dedicated server, so the mod's object the bridge makes first (`jexport_mod`) is the other one. Counting
  both, the translation found no single mod class and wrote no bridge for Mekanism (2026-12-02). The Counter test mod
  has one such class too.

- **A default method of the game's that a mod's interface overrides isn't the one a call selects** (2026-11-24): the
  translator stopped at the first interface read from outside declaring the default (NeoForge's
  TranslatableEnum.getTranslatedName) and refused the call, though Mekanism's IHasEnumNameTranslationKey, a
  subinterface, overrides it: the JVM selects the maximally-specific default (JVMS 5.4.3.3), the mod's. A default read
  from outside is a candidate like the others, refused only when it is the one left. It held Mekanism's Upgrade back,
  and with it MekanismBlockTypes.

- **A mod sees the game's classes as NeoForge patches them, and as its own access transformer opens them** (2026-11-24):
  the patched classes are in `libraries/net/neoforged/neoforge/<v>/neoforge-<v>-server.jar` (BucketItem's `content`
  is public there, private in the game's own jar), which `Dump.classpath` puts first; and Mekanism's
  META-INF/accesstransformer.cfg makes Biome.getTemperature public, private in both jars. A stand-in declares a member
  as the mod calls it. Read a class's API with javap from the patched jar first.
- **NeoForge's registry aliases aren't followed by lookups** (observed, 2026-11-24): after DeferredRegister.addAlias, the
  old id gives the items' registry's default (air), and containsKey, getOptional, getHolder find nothing.

- **A stand-in's class initializer that many reach must not ask a class for its enum constants** (2026-11-24):
  BlockStateProperties made DOUBLE_BLOCK_HALF with EnumProperty.create(name, class), whose getEnumConstants needs the
  values() of every enum whose class object there may be; BlockStateProperties is initialized by FlowingFluid, Fluids
  and FluidStack, so 145 of Mekanism's methods dropped (12824 to 12749). Given the constants in their order instead
  (the same property), they came back with the rest (12895).

- **Horizon follows Minecraft 26.3, and 1.21.1 doesn't always compute as it does** (2026-11-24): Horizon's sine
  table (horizon_core::geometry::trig) is 1.21.1's, all 65536 entries, but which entry an angle reads isn't: 26.3 takes
  a double angle, multiplies in doubles and cuts to a long; 1.21.1's `Mth.sin(float)` multiplies by 10430.378F in
  floats and cuts to an int, which reads another entry at the entries' edges and past the ints' range. Found by the
  probe, the index then fitted on 2 million angles run through the game's Mth as a library (none off), and observed. A
  behaviour taken from Horizon is a candidate until the probe has seen the game give it.

- **A server's libraries/ folder holds its installer's jars too** (NeoForge 21.1.266's: 94 jars, of which the server
  runs 75 and the game's own): Guava 20 beside the game's Guava 32.1.2, a Gson 2.8.9, commons-lang3 3.8.1, ASM 9.3.
  Read whole and sorted, Guava 20 came first: the probe ran the game as a library on it (NeoForge's ModelProperty
  then failed: Guava 20's Predicate isn't Java's), the stand-ins of Guava's ImmutableList.Builder were made in its
  shape, and `translate --server` read its supertypes. `Dump.classpath` now takes the jars the server's launch
  arguments name (NeoForge's unix_args.txt) and NeoForge's own (2026-11-23).

- **A ticker's method isn't readable at run time, but the JVM writes it down**: getTicker gives a lambda, whose class
  (`Owner$$Lambda/0x...`) only names where it was made. Mekanism makes all its tickers in one class, for four
  methods. `dump` passes `-Djdk.invoke.LambdaMetafactory.dumpProxyClassFiles=true` through JAVA_TOOL_OPTIONS (the
  oracle runs `java` itself), the JVM writes each lambda's class to `DUMP_LAMBDA_PROXY_CLASS_FILES/a/b/Owner$$Lambda.0x...class`
  where the server runs, the exporter puts the ticker's in the machines file, and its code is one call: the method.

- **Horizon's native mods are SDK packages since about 2026-11-18** (mod-API merge #16941, `[[inject]]` removed in
  #19576; launcher 0.2.103 and 0.2.108 leave a `.hnmod` out). Read in its source at f1bb66f (the mirror's signed
  horizon-source.tar.gz, 2026-12-02) and in the SDK the launcher keeps (`native/sdk/<commit>/sdk.json` and
  `surface.json`, every hook, type and method with its doc and signature; `native/prebuilt/<commit>-<target>/api/`):
  one flat package, `horizon-mod.toml` (the content's fields, `api = "0.2"`, and `[native]`: `game`, `horizon` the
  build's commit, `mixins` the SDK's `mixins.rev`; unknown fields refused), `Cargo.toml` whose one dependency is
  exactly `horizon-mod-api = { path = ".horizon/sdk/api/crates/horizon-mod-api" }` (E_SDK_SOURCE otherwise), `src/`,
  `assets/`, `data/`. At most 511 sources and 64 MiB of them, no limit per source file (Mekanism's 44.6 MB java.rs
  fits); content files 16 MiB each, 512 MiB in all. No build script, no features, no `#![forbid(unsafe_code)]` at the
  crate root (the launcher's entry module needs unsafe; `deny` is fine). The launcher compiles each mod alone as a
  dylib against the prebuilt SDK with its own Rust (1.99.1 for 2b77287) at `opt-level=3`, after appending its entry
  module to `lib.rs`, which calls `crate::hooks` (made by `#[mod_api::horizon_mod]` on `impl Hooks`). Without a
  `uses.json` (made by `cargo horizon-mod build` from a parse the 44 MB file wouldn't pass) a package works on its
  pinned build only. A block entity type is declared in `Hooks::register` (`block_entity_type(id).blocks(..)`) for
  blocks the package declares in its own namespace (an unknown block or another's stops the game at load), with a
  `BlockEntityPart` (which needs `BlockPart` too, each impl under `#[mod_api::horizon_part]`); its server tick works
  on the saved compound `nbt`, as the bridge does. The API doesn't name horizon-core's `JavaString`: the bridge reaches
  it as `Compound`'s key type. Its `nbt` holds no `Items`: a saved list of slots is moved into the item slots when a
  world loads, which the bridge keeps in step with the Java's where the block declares a container (below).
- **The game stops on a recipe whose serializer no one registered** (observed 2026-12-02 on 2b77287, Mekanism's
  first package built: "Fatal error: recipe data/mekanism/recipe/atomic_disassembler.json, unregistered recipe
  serializer mekanism:mek_data", while it loads the world's resources), where vanilla would skip the recipe. `pack
  --sdk` registers each serializer of the mod's raw (`register_recipe_type`, `register_raw_recipe_serializer`: the game
  keeps the recipes as JSON for the mod to read), its recipe type from `dump`'s facts (`port` writes sdk/recipes.json).
  A serializer whose type is the game's (`mek_data`, `bin_insert`... are `minecraft:crafting`) can't be raw: its
  recipes are left out, as is every kind of data whose types only NeoForge or the mod registers (worldgen on the mod's
  features, advancements on its triggers, NeoForge's biome modifiers and data maps, other mods' data) and loot tables
  naming the mod's types. The package's README.md lists each file left out and why.
- **A model drawn through a mod's own model loader is drawn empty** (Horizon: "unknown loader ...; only its elements
  are drawn", and such a model keeps its parts elsewhere): Mekanism's energy cubes had no texture, block or item
  (observed 2026-12-04). Its loader (EnergyCubeModelLoader, EnergyCubeBakedModel, read with javap) reads the groups
  `frame`, `<side>LEDs` and `<side>Port`, and draws the frame, each side's unlit LEDs, its port when the side is
  configured, its lit LEDs when energy goes out there; without the block entity's model data every side is inactive.
  `Models` writes that no-data model as plain elements, and gives the mod's `builtin/entity` cube items (drawn by
  RenderEnergyCubeItem from that block model, with their stored side configuration and an energy core) the block's
  model. Its `mekanism:data_based` loader (DataBasedModelLoader, DataBasedBakedModel) draws the model `no_data` names
  unless the block entity's model data has a property another key names (an active QIO redstone adapter emitting: its
  lit one): written as the `no_data` one (2026-12-19). Not done: NeoForge's `fluid_container` buckets.
- **A transmitter is drawn by its block entity** (2026-12-19): Mekanism's cables, pipes, tubes, conductors and
  transporters are drawn through its `mekanism:transmitter` loader (TransmitterLoader, TransmitterBakedModel,
  TransmitterModelConfiguration, read with javap), an OBJ of 24 objects (`<side><TYPE>`, ConnectionType's NORMAL,
  PUSH, PULL, NONE) of which the baked model shows, for each side, the one its connection names
  (Transmitter.getConnectionType: NONE where neither a transmitter nor an acceptor connects), a NONE face on a straight
  run with the texture `#side` (getIconStatus: the second pair turned 270 degrees about the side's normal times -1),
  cut out. Horizon reads NeoForge's `neoforge:obj` (`visibility` merged along the chain, `map_Kd #slot` from the
  chain's textures), so `Models` writes each such model as one showing the centre (the model without data: items),
  and for each tier model a piece model per object, a straight run's face per side and an empty model, the block's;
  the pieces are baked as standalone models and drawn by `block_entity_submit` (`terrain_model`, cut out), from
  `connections`, `acceptors` and `connection` as the server sends them (`block_entity_update_tag`, synced when a tick
  changes them), as far as 512 blocks (the game's longest render distance: in NeoForge they are the chunk's blocks).
  Not drawn: a painted logistical transporter's glass (its colour), what a transmitter carries, `opaqueTransmitters`'
  textures (a client option, false by default).
- **Horizon takes a content path only in lower case** (horizon-mods' content.rs, `check_path`: `assets/` or `data/`,
  a namespace, then parts of `[a-z0-9_.-]`): the launcher refused bundle-v30 at the build, its transmitter pieces named
  `downNONE.json` ("is not a plain assets/ or data/ path"). `pack` refuses such a path first.
- **A block entity renderer may draw an entity model layer** (2026-12-19): Mekanism's personal chest's block model
  draws nothing; RenderPersonalChest (read with javap) bakes the game's chest layer (`ModelLayers.CHEST`), turns it by
  minus its direction's `toYRot` about the centre, sets the lid's and lock's x rotation from the lid's openness, and
  draws the lid, the lock and the bottom with Mekanism's texture, `entityCutout`. Horizon bakes a layer by its
  `entity-models.json` name (`bake_layer("minecraft:chest#main")`) and draws a part tree (`model_part`) in a block
  entity's draw: `Models.LAYERED` lists the renderers of that kind the tool knows. The lid doesn't open: the client's
  openness comes from block events no client code of the mod's receives here.
- **Mekanism's fluid blocks are lava** (seen 2026-12-19): horizon-port-pack's carry declares its 18 fluid blocks on
  the `minecraft:lava` template, so one placed (by a command: their buckets are plain items, on `minecraft:stick`) is
  drawn and burns as lava; the first photo run of every block set the test world's forest on fire. Horizon declares a
  content mod's fluid in `data/<id>/horizon/fluid/<name>.json` (a water or lava template, NeoForge's FluidType and
  BaseFlowingFluid.Properties numbers, its bucket and block, its textures), drawn as its template still (docs/mods.md
  at a21f8a and in the launcher's source 9f42064): not done yet.
- **A mod's creative tab is a content file in Horizon** (`data/<ns>/horizon/creative_tab/<path>.json`: `title`, `icon`,
  `items` by id): the exporter reads the mod's tabs in NeoForge (`buildContents`, which fires
  BuildCreativeModeTabContentsEvent), `port` writes `sdk/creative_tabs.json`, `pack --sdk` the tab with the items the
  content declares. Mekanism's: 489 entries, 380 items, 110 variants carrying components (charged, filled), which a
  tab of ids can't hold.
- **A mod block's menu in Horizon is a menu type of the package's over the block entity's item slots** (2026-12-04,
  read in the SDK's surface.json and Horizon's docs at a21f8a3): the block's container (`ModContainer` via
  `block_container`: its slot count, faces, and `menu`, a vanilla menu or a mod menu type the content declares in
  `data/<id>/horizon/menu/<name>.json` with as many slots and its data slots); the block entity's tick reads and writes
  its slots (`event.entity.items`, Horizon's) and its menu's 16-bit data slots (`data`); a `BlockEntityPart` lays the
  screen out (`screen`: size, each slot's place, the inventory's) and draws on it (`screen_draw`, with the mod's GUI
  textures from `assets/<ns>/textures/gui/`, named `<ns>:gui/...`); a `MenuPart` says what a slot takes
  (`menu_slot_rules`, asked on the server and for the client's guess). Mekanism's machines open their menus in their
  own code, not as MenuProviders: the exporter uses the block with a player of its own that keeps the menu it is
  handed (NeoForge's FakePlayer opens none), makes it as NeoForge does, and finds which item handler slot each menu
  slot shows by setting an item in it (Mekanism's menu slots are all index 0 of an empty SimpleContainer). 98 of
  Mekanism's 154 blocks with a block entity have one; 72 are declared (`Menus`; the others: slots on a side panel
  outside a screen 176 wide, none of the handler's shown, no item handler with no side), in 40 menu types (a type
  whose blocks have different slot counts, Mekanism's factories, is one type per count). The bridge keeps Horizon's
  slots and the Java's in step each tick (`tick_slots`): a slot of Horizon's that changed since they last agreed goes
  to the Java (IItemHandlerModifiable.setStackInSlot), one the Java changed comes back, Horizon's own form recorded
  (`wrote`), so nothing goes twice; the Java's "Items" stay out of the compound. What a slot takes is Mekanism's menu
  slot's answer (`IInventorySlot.createContainerSlot().mayPlace`, through HorizonMekanism, glue compiled against
  `apis/`): what the Java can't answer it takes none of (its conversion recipes, the game's recipes not modelled).
  Not there yet: the faces (hoppers), Mekanism's own panel, tabs and buttons, the armour side bar, the slots'
  overlays, a client's guess on a server of its own (it is corrected), a shift-click's order as Mekanism's menu has it.
- **Using a mod block opens no menu by itself, even when its container names one** (the maintainer's game, 2026-12-04:
  bundle-v14's machines opened nothing): Horizon's world opens a menu on use only for the game's container classes
  (`horizon-world`'s `interact.rs`: chest, barrel, furnace, hopper...), and a mod block is on a plain template. The
  block's own use does it, as Mekanism's own code does: `BlockPart::use_without_item` (the machine's Part) opens its
  block entity's menu with `PlayerRef::open_menu`, not while the player sneaks, CONSUME once opened (BlockTile.useWithoutItem
  and TileEntityMekanism.openGui, read with javap); its security and a configurator or card in hand aren't asked.
- **Mekanism's GUI textures aren't in `textures/gui/`** but in `assets/mekanism/gui/` (MekanismUtils.ResourceType):
  the package copies the ones a screen draws where Horizon reads them. Its energy gauge (GuiEnergyGauge, GaugeType.WIDE
  on the cubes' screen at 55,18, read with javap) is drawn as GuiGauge draws it: gui/gauge/normal.png nine-sliced over
  66 by 50, the energy texture (liquid/energy, its first frame) tiled up from the bottom as GuiUtils.drawTiledSprite
  tiles it, gui/gauge/wide.png over it; its level is Java's `(int)` of 48 times MathUtils.divideToLevel, at least 1.
  The energy and the most go in 8 data slots, 16 bits each. Its tooltip (2026-12-14, the maintainer's request: "the
  number of RF under the mouse") is Mekanism's own text, made by its translated Java on the client's call
  (`BlockEntityPart::screen_tooltip` over the gauge's 66 by 50 pixels, `bridge::energy_text`, HorizonMekanism.energyText:
  GuiEnergyGauge.getTooltipText's MekanismLang.EMPTY or EnergyDisplay.of(energy, max), read with javap), each of its
  translations asked of Horizon's client in the player's language ("text key", ClientHost::translate); kept while the
  energy, the most and the language stay, Horizon asking for it each frame.
- **An item's bar and tooltip lines are its own code's** (2026-12-16, the maintainer's request after taking a full
  cube for an empty one): `port` lists in `sdk/item_looks.json` the mod's items whose class, or one of the jar's above
  it, overrides Item.isBarVisible (the bar) or appendHoverText (the tooltip's own lines), as `dump`'s facts name each
  item's class; `pack --sdk` attaches one `ItemPart` to each item it answers for (`Stacks`: placed, bar, tooltip;
  whether an item takes two Parts isn't documented), whose `item_bar` and `tooltip` ask the Java on the client's call
  (`bridge::item_bar`, `item_tooltip`; HorizonBridge.itemBar and itemTooltip), kept for each stack's saved form (and the
  language), Horizon asking each frame. The lines come as the game's JSON texts (HorizonText.json), which Horizon reads
  (TextHost::text_from_json), so it translates them in the player's language and draws the mod's colours. Mekanism's
  energy cube's bar shows for a single stack only (its own isBarVisible); its tooltip's first lines (stored energy,
  capacity) come before ItemBlockTooltip's, which ask the client's keys (MekanismKeyHandler, a client class): the item's
  code stops there, its lines before kept and what stopped it said once.
- **Real mods register listeners in more ways than the documentation shows**: a method marked `@SubscribeEvent`
  and also given to `addListener`, `register(FIELD)`, `register(Thing.get())`. Mods that wrap `DeferredRegister`
  in classes of their own (Mekanism) aren't read through the wrapper; the report says so.
- **What the game asks of a mod's classes, besides its events, is found by a list, not by playing** (2026-12-24): the count of translated methods doesn't see
  what nobody asks. Three measures do (`essais/tools`): `refused_calls.py` (the stand-ins' methods that only refuse and that the mod calls, `--below=1` those reached through a type above),
  `events.py` (the events it listens to that nothing sends) and `overrides.py` (the game's methods its classes override that nothing here asks: 118 of 426 at first, a Meka-Tool that dropped
  nothing among them, 91 after `says.rs`, most of them a client's own or worldgen's). `synced.py` is a fourth: what Mekanism's menus sync whose setter writes elsewhere than its getter reads.
- **A block of the mod's holds water in Horizon by its template's class, not by a property it declares** (seen in the game, 2026-12-24): what a bucket or a flow does of a block asks whether its class is a
  SimpleWaterloggedBlock (horizon-world's fluids.rs and buckets.rs), so the content declares those with Mekanism's `fluid_logged` on `minecraft:heavy_core`, the game's one plain block of that class, whose
  `waterlogged` the Java reads and writes as `fluid_logged` (`Adjusted`, lib.rs `ours` and `without_arms`). Lava logging isn't there.
- **A machine is put down in the state its own block says** (BlockItem.useOn run dry, `state_for_placement`): on the plain template it always faced north, and a large one put its other blocks over what was there.
  Its size is checked by the mod's own canSurvive and updateShape, asked at that moment.
- **Each of Horizon's levels is one object of the Java's** (2026-12-24): with a single level, a second dimension's machines stopped every network of the mod's. A position is four numbers in the bridge, the fourth its
  level's (`At`); a turn runs in one level (`here`), a question about another one begins with "in DIMENSION " (HorizonWorld.in), always from a thread the mod made; what the mod saves of a level goes with its name.
- **One program, but not always one menu**: Mekanism's client has the server's own machines and menus here, so what a menu tells its client (PacketUpdateContainer) mostly says what it already sees. Seven pairs of
  `Syncable` write a client's own field, though (the frequencies to choose from, what a QIO redstone adapter counts, a portable teleporter's status, the Robit's skins, whether a crafting output may be taken):
  HorizonMekanism.menuTold writes those, and those alone, since a decoded copy of the machine's frequency would take the server's place. And a QIO viewer's client keeps a sorted, searched list the server's menu can't hold (its
  lists are empty immutable ones): HorizonScreens.own has the client make a menu of its own, by its type and what the opener wrote, as the game's client does.
- **A network buffer holds values, not bytes** (HorizonValues): no network is between a server and its client in one program, but a mod writes in buffers by itself. Codecs made of others run part by part, in the game's
  order (observed by StreamCodecProbe), so that a codec may read what plain writes wrote.
- **FMLEnvironment.dist is the process's, as Horizon says it at registration** (RegistrationContext::dist, 2026-12-24): a client's in a world played alone. The translator folds a test on it, or on `isClientSide`, only
  without `--refuse-when-run`.
- **Horizon says what a tag holds, not which tags there are**: Mekanism's QIO files each item under all its tags. A server reload listener over `tags/item`, `tags/block` and `tags/fluid` gives their names
  (ServerReloadContext::list), which HorizonTags turns round once until the data is read again.
- **A slot's stack stays the same object from one turn to the next** while it holds the same item (HorizonPlayer.same): the game keeps it, and a menu made over the item in hand (a portable teleporter's) keeps it too.
- **Horizon says a menu closed after the one that took its place is open** (`menu_closed`, for menus a mod opened): closing the Java's then closed the new one (a back arrow shut the screen).
- **What is on the cursor may change without a click** (a stack taken out of a QIO, a gauge dropper): HorizonPayloads notes it, `here.rs` writes it on Horizon's as the tick ends.
- **A class of Java's library the model hasn't stops the whole mod when the bridge itself uses it** (2026-12-24, a version of half an hour lost to a ConcurrentSkipListMap): the JVM bench can't tell, its library is the
  JVM's own. `essais/tools/modeled.sh` translates the tree and lists what of the stand-ins isn't, in three minutes; `ported.sh` stops before the build when there is any.
- **What Horizon's API doesn't let a mod do** (read in its surface at 2b77287, 2026-12-24): a portal's frame of another block than obsidian (`IBlockExtension.isPortalFrame`: Mekanism's refined obsidian), walking on powder
  snow with other boots than leather's (`canWalkOnPowderedSnow`), doing something when an item entity is destroyed (`onDestroyed`: a burnt personal chest drops nothing).

- **Horizon says the redstone of the level that ticks, and of no other** (2026-12-24, seen in the game with machines in two levels): `signal` and its kin answer None
  for another level's, `has_neighbor_signal` false. What a block hears of its neighbours (Happened::Beside) waits for a turn of its own level's, `level_tick_pre` or
  one of its block entities'; its removal and its chunk's unloading don't.
- **A glider is one its item is, less what its stack says** (2026-12-24, tried at 2b77287): `minecraft:glider` put on a stack does nothing there, whoever puts it (a
  diamond chestplate's by a command too), and `!minecraft:glider` takes an item's own away. An item whose class says itself whether one flies with it
  (canElytraFly) is declared a glider, and its stack says it isn't one while its Java says no (ItemContent, says.rs `glides`).
- **A stack put on a player's cursor from the server isn't told their client** (2026-12-24, seen at 2b77287): it is there (closing the menu gives it back), and
  `MenuRef::carried` gives none on the client. For the menus of here.rs the screen is given what the server's last tick left there (`here::carried`).
- **One language for the client and its server** (2026-12-24): in one process NeoForge has one (Language.getInstance): a QIO sorts its items by their names on
  the server. A tick of the client's hands its language's files to HorizonLanguage, which reads them when a server's turn first asks for a text.
- **A block's colour from its block entity** (Mekanism's fluid tanks by their tier, its QIO blocks by their frequency; 2026-12-24): Horizon asks a tint on its
  meshing workers, where no Java can be asked, and nothing tells them it changed. The faces with a `tintindex` are drawn by the block entity
  instead (Models.Tinted), in the colour its data has (`horizon:tint`, HorizonBridge.save).
- **What a client draws is saved as its Java tells of it** (2026-12-24): a block entity's compound goes to Horizon a chunk at a time, a hundred ticks apart; one whose data draws it goes the tick
  its own Java asked whom to tell (Kept.told), and its clients are sent it when what draws it changed.
- **Horizon's general entities stay where they are put** (2026-12-25, tried at 2b77287 on ones in a running game): `EntityRef::teleport_to` and `discard` answer true and do
  nothing, `kind` says nothing, no renderer draws them. Mekanism's flames, declared so, piled up without ever ticking, and nothing said it. A mod's entity that doesn't live is its
  Java's alone (Entity.horizonAlone, HorizonEntities.tickAlone, HorizonClient.entities): Horizon's commands don't see it, and it goes with its chunk instead of being saved with it.
- **A picture isn't a check** (2026-12-25): a flamethrower that burnt nothing, an electric bow that wasn't drawn and a suit that let a monster's first blow through had been "played"
  for days, their pictures looked at. What a test in the game says is right or wrong by what became of the world (essais/tools/ingame_checks.py).
- **surface.json hides the parameters' names; rustdoc has them**: run over the launcher's prebuilt `mod_api` (essais/tools/apidoc.sh, two seconds). Two of one type side by side are
  easily given the wrong way round: `EntityRef::hurt` takes what deals the harm, then whose it is.
- **A screen of the mod's may close without Horizon saying whose it was** (2026-12-25): a menu with no block is closed by its server first, and `screen_closing` names the chest it was
  shown as. The Java kept its screen open, and Mekanism does nothing of a key while one is (its jetpack, its wheel of modes). `screens.rs` keeps whether the Java has one (SHOWN), and
  tells it none is open as soon as Horizon plays with nothing over the world.
- **The mod's client is set up once** (HorizonBridge.clientLoad): by the first who needs it, an icon drawn or a frame of the world. Each time again added its listeners again: the
  jetpack pushed four times.
- **Horizon tells a player's client of a value when it isn't the one it told last**, and that client goes on counting by itself: air held at 300 by a scuba tank ran out on the screen
  alone (`entities.rs`, set_air).
- **Who harms a player is a number, where no world can be asked** (`living_incoming_damage`): HorizonEntities.whoever gives one that says nothing of itself rather than stop the
  listener, which most often looks at the kind of harm alone. Those kinds, their tags and their numbers are read as a server's tick begins (HorizonDamageTypes.ahead).
- **A server's turn has none of the client's files** (2026-12-25): particles the mod's server sends are made at the client's next tick (HorizonParticles.come), as a packet comes. Made at once,
  a laser's stopped on the picture it looked for, and with it the laser, each tick. A line `[mod] … threw` in the game's log is a machine that doesn't work: read them all after each play.
- **What the mod's own code takes down gives what a player breaking it gets** (Block.getDrops, HorizonBridge.takes): the item takes what the loot table copies, and Horizon's container
  gives up the slots that went into it before the block goes, or it would spill them besides.
- **A block's item may let the click through** (a fluid tank used as a bucket): Horizon puts the block down after any answer but one that ends the click, so its use in the air is run there
  and then (lib.rs, use_on), and its client is told not to show the block (HorizonBridge.THROUGH).
- **An item over one of the game's own classes with doings of its own** (a bow): none of Horizon's templates gives them to a mod's item; the stand-in's count as the mod's (SdkPack.STOOD_FOR).
- **Some of what a host answers ends the game while it reads its configs** (2026-12-25, v51 never started): `ConfigHost::instance_dir` panics then ("unavailable during Config"), and neither
  the API's types nor the tests' stand-ins for it say so. What is needed is taken when the mod registers (RegistrationContext). A small package (testmod/counter) started in the real game
  shows it in four minutes, before a large one is built for twenty-five (essais/tools/smoke.sh).
- **Of a picture wider than high the atlas keeps the first square alone**, for an item's own model as for what is drawn in the world (WorldTextures.squared, ItemModels, looks.rs): a jetpack's
  icon had lost its body, and nothing said it.
- **A mod asks NeoForge for the game's blocks too** (2026-12-25): a chest beside a machine has an item handler no mod registered. Every test of the transporters, the sorter and the ejectors had
  been between Mekanism's own blocks, and with a chest none of them had ever moved anything. HorizonCapabilities.neoForges gives what NeoForge itself does: a container of the game's (or
  another mod's) through Horizon's own handler of it ("store", HorizonBlockItems), a cauldron's fluid by the bucket (HorizonCauldronFluids). Try each thing with the game's blocks too.
- **And the game's hoppers ask for the mod's** (2026-12-25): Horizon's reach a mod's block entity through its ITEMS capability; declared as a plain container it lets nothing through any
  side. The package answers with the Java's own handler of that side (lib.rs, SideItems; bridge.rs, reach). Horizon's slots stay the truth: the Java is given them first, what it changes is
  written there in the transaction, and one taken back undoes the Java at its next turn. One without slots of Horizon's (a transporter) is handed its stack at its next tick, and gives what is
  taken of it then.
- **What gives something is announced, not only there** (2026-12-25): NeoForge tells a level's capability listeners when a block with a block entity comes or goes, when a chest turns or
  becomes half of two, of cauldrons and composters, and when a chunk comes or goes (observed: essais' explore Invalid). Mekanism's transporters learn of a chest by that alone: one put
  down after them was joined to in the picture and never served. ServerLevel.horizonChanged says it as a neighbour is told (HorizonBridge.besideChanged).
- **A click a block takes is taken from the hand too** (2026-12-25; lib.rs, `takes`): Horizon's client doesn't know that a block of the mod's took it, and uses what is held as well.
  Every machine opened with an ender pearl in the hand threw it, and emptied a bundle. Nobody had opened one holding anything: try each thing with something in the hand.
- **What is worn is drawn over whoever wears it** (2026-12-25; HorizonWorn, draws.rs `Over`): another player, or one of the game's twelve mobs that wear armour, each by a layer of its own.
  26.3's young are shaped otherwise than 1.21.1's: what is over a grown part is fitted to theirs. The armour stand takes no layer of a mod's.
- **Horizon's reader of OBJs passes over the colour a material's faces take** (`forge_TintIndex`): a painted transporter's glass was there, and grey. Obj writes its rectangles as a plain
  model's elements, whose faces say it themselves.
- **A picture of the game's is named, never copied** (Fluids.shaped): the bucket of a fluid that is drawn as water had no icon, for want of a picture to cut. It is a model now, a box for each line
  of the shape, over the game's own sprite. All the mod's icons side by side show such a hole at once (essais/tools/ingame_icons.py).
- **A client doesn't know all of its own player** (2026-12-25; entities.rs, facts_known): whether they sprint, stand on something or are in the water is None there, and None was read as no. In a
  world played alone the server's answer is taken for those.
- **What may still refuse can be listed** (essais/tools/may_refuse.py): the stand-ins' methods with a refusal somewhere in them that the mod calls by name. Seventy-three for Mekanism; most
  are of files it generates or of other mods. An item on its way in a transporter was one: its renderer asks for the game's own of a dropped stack (ItemEntityRenderer).
- **A rule nobody may read can be observed until none is left unexplained** (2026-12-25; HorizonFocus): where Tab and the arrows take the focus was found from five hundred layouts drawn by
  chance, asked of the client's own classes (essais' client explore Focus): each guess was counted against all 16,422 answers, and kept once none differed. Then the stand-ins were asked the same.
- **A part that can't be drawn mustn't take the rest with it** (2026-12-25; HorizonDrawing.unseen): the picture in a tooltip, a bundle's, refused, and stopped the whole screen it was over.
  It is left out, and the log says so once.
- **What the package itself says it leaves out is a list of things to try** (2026-12-25): its README.md named, for weeks, tags whose removals weren't done, an armour side bar that wasn't there and a
  data map "nothing registers". Each was a difference in the game: a suit that took Protection from a book, a cube's empty side bar, sculk deaf to a jetpack. Read it again after each change.
- **The content a package is made of hasn't all of the jar** (2026-12-25): horizon-port-pack carries the mod's namespaces, not NeoForge's: what a jar says there (`data/neoforge/`: how loud its game events
  are, where endermen put nothing) was missing, and nothing said it. `port` reads those files itself (Vibrations, Endermen). To compare: every file of the jar's that is neither in the package nor
  named in its README.md; for Mekanism, other mods' recipes alone are left.
- **A mod's own game event is told as the game's of its frequency** (Vibrations): Horizon's registry has the game's alone, and one it doesn't know reaches nobody. `minecraft:resonate_1` to 15 are
  heard by the same beings, at that frequency.
- **What a mod takes out of a tag is out of those it came in by** (TagRemovals): Horizon's loader reads no `remove`. The member is named by itself in the other tags that had it so.
- **On an anvil and at an enchanting table a thing of the mod's says what it takes** (`anvil_update`, `is_primary_item_for`; HorizonAnvil): Horizon goes by its data alone, and gave Efficiency to a
  disassembler that takes no enchantment, and no sheet to a worn elytra. NeoForge's own answers for each of Mekanism's items: essais' explore Enchants and BookOf.
- **An attribute of NeoForge's that Horizon hasn't is declared as the package's own** (2026-12-25; SdkPack.ATTRIBUTES, entities.rs): the MekaSuit flies by `neoforge:creative_flight`, which
  nobody applied, so nobody flew. Horizon sums the items' modifiers and writes their tooltip lines; `flies` gives those who have it the ability to take off, `swims` and `living_speed`
  make water travel as many times as fast.
- **What `/data` reads of a machine may be a hundred ticks old**: its compound is saved a chunk at a time, and `/data merge` puts back the machine as it was then. Seen in Horizon's log or by a
  command, look again five seconds later.
- **The mod's config files are Horizon's to keep** (2026-12-25; `register_configs`, `config_loading`, `config_reloading`): the mod loads with each value its default, then takes what
  the files say; what its own code changes and saves is written there (`configsave`). Horizon takes none outside `config/<the mod's id>/`, so Mekanism's folder has no capital there
  (`config_at`; its log says "is not one of its files", in no line of the mod's). One of the "startup" kind isn't offered: the content was made with what it says by default, as
  the ores were with the world's.
- **What a mod names of the game may be private there** (2026-12-24): NeoForge opens fields to mods as it loads the game (its access
  transformers), CreativeModeTabs' keys among them: a probe that names one compiles against the stand-ins, not against the server's jar.
  It reads it by reflection.
- **What an iterator names, every iteration may reach** (2026-12-24): a list made on the way in HorizonRegistry.iterator took Iterable.forEach away from
  any mod whose items or blocks couldn't be made (without `--refuse-when-run`; the made-up mod of the tests, whose server lacks Vec3i).
  What makes objects for a registry is behind an object of its own (HorizonWhole), which only the bridge makes: then its maker drops, not its callers.
- **An event nobody sends is silence, not an error** (2026-12-24): a mod's listener registered for an event the bridge never posts just never
  runs. Mekanism's items were in its own creative tab and in none of the game's. What a mod listens to is in its bytecode: list the
  events its methods take, and look for each in what the bridge posts.

- **Horizon still reads the block entities of a chunk that goes, and writes them no more** (2026-12-28; lib.rs, `written`): it refuses with Stale. What a machine's Java had become since its last save was
  taken for written, and lost with the chunk. It is kept, for the next turn or with the world.
- **A block's menu is closed by another hook than a mod's own** (2026-12-28): `menu_closed` tells of a window a mod opened by itself, `player_container_close` of every other. The mod's menus over its blocks
  never heard they were closed: a personal chest's lid stayed up, and each menu was kept in step for nobody.
- **A loot function of the mod's own has to be done by its Java** (2026-12-28; Drops, HorizonLoot): a personal chest keeps what it holds in the world's data, under a number its item has by one. Without it
  the chest spilled it all.
- **A shape too fine for Horizon isn't one to give up** (2026-12-28; Boxes): blocks of more than sixteen boxes kept their template's shape, a small cube: the lower middle of a machine alone could be aimed
  at, the rest walked through. "The template's full cube is kept", said the package, and nobody read it. In sixteen boxes they are within a few hundredths of what they were.
- **A check that fails may be wrong itself** (2026-12-28): of eighteen that failed in the game on 2026-12-25, most were: a chest that is put down by one who crouches, a floor laid after the fall,
  a block out of reach; and two of those hid a true one. Read what the mod does (its own classes say) before calling it a defect, and again before saying it to anyone.
- **A click beside the frame isn't always a click outside** (2026-12-28; AbstractContainerScreen): a helmet taken from a cube's side bar was thrown to the ground, the slot being past the screen's edge. The
  bar had been drawn, and looked at; nobody had taken anything from it. What a screen shows and what it does are two checks.
- **What aims at a block may do nothing to it** (2026-12-28; `larger_at`): with their shapes right, a digital miner's upper cells could be aimed at, and neither opened its screen nor gave it back when broken.
- **A monitor held while the world is asked can stop the game for good** (2026-12-28; JarRust, `jours_let_go`): the digital miner's thread asked what a tag holds inside a synchronized stand-in, the client's turn wanted
  the same class as its world loaded, and the server, which answers such a thread, waited for that turn. A thread that isn't the one whose turn it is lets go of the stand-ins' own monitors while it waits (never the
  mod's), so whatever makes something after asking looks again whether another thread has made it. `essais/tools/held` lists where one is held as the world is asked. A frozen game is told by `gdb -p`.
- **What another game sends is read on its connection's thread, and handled at the next frame** (2026-12-28; lib.rs, `came`, `from_server`): on the game's own thread, Horizon reads the next message once
  the last is handled, a frame for each: before a hall of a hundred and fifty machines a guest saw nothing move for ten seconds, and was thrown out once. `ss -tin` shows the messages waiting.
- **The game of a guest has none of the server's memory** (2026-12-28): two games on one machine, one hosting (essais/tools: play_two.sh, play_guest.sh, ingame_two.py), showed in a minute what no bench had. What
  the package keeps in a static on the server's side (which blocks have a screen of the mod's, who has a menu open) is empty there: the mod's own buttons took no click. Ask `crate::away()` before reading one.
  `essais/tools/questions_guest.py` lists the questions such a client has no arm for; a reader of the server's alone (`biome_at`) answers nothing there, its client's twin does (`client_biome`).
- **An event may bring another one** (2026-12-28; HorizonEvents.heard): the level a client is in was told with the player's coming, which nobody listened to; the mod listens to the level's alone, and what it
  keeps of its client's players had none. What is asked for before an event is sent must know all that goes with it.
- **What fails twenty times may work the next** (2026-12-28; bridge.rs, `gives_up`): a chunk on its way, an entity just gone. What the client's side can't do is tried again after ten seconds.
- **A tag file that names what isn't there is refused whole** (2026-12-28, on 26.4; ServerTags): a mod's own game event in minecraft:vibrations made it empty, and the sculk deaf. Each member of a package's tags is
  written as one that may be missing. And an advancement whose trigger is the mod's is read before the mod has registered it: such files are given as the world's data is read (`data_pack_files`).
- **On the current Horizon the server runs beside the client** (2026-12-28, 26.4.1): its tick on a thread of its own, the client's frame on another, the mod's Java on a third that serves one at a time. What a screen
  asks for long is what a tick waits for: measure both (`/tick query`; essais/v40/rythme.py).
- **A second mod shows what was Mekanism's alone** (2026-12-29, Iron Furnaces: 911 methods of 911 translated, and no furnace lit). Its machines are containers of the game's, not item handlers (HorizonBridge.own); its
  constructor registers its screens on the mod's bus, where the client's events weren't sent; its blocks copy the properties of the game's. None of it refused: nothing happened, and nothing said so. Such a mod has to
  be played, or run on the bench out of the game, which takes any mod since (`essais/harness/jvm/build.sh OUT MOD.jar BUNDLE`, `BENCH_JAR`, `BENCH_MOD`): it showed each of the three in seconds.
- **What a mod sets up as a player places its block, a command doesn't** (2026-12-29): Iron Furnaces' faces are closed to hoppers until setPlacedBy opens them. Of a block put down by `/setblock`, a check says nothing.
- **Java's library here is written in a clean room** (2026-12-28; lib/README.md): what followed OpenJDK's sources was taken out and written anew by one that was given the specification and no source, then judged against
  the JDK on thousands of random runs. `essais/tools/jdk_same.py MODEL` tells the methods compiled to the same instructions as the JDK's for long. The mods run on Java 21, not on the 25 that builds the tool: judge there.
- **A small thing done at each instruction is most of the time** (2026-12-29): a reference copied for each call, a lock taken for each number read, two allocations for an object. Lent, kept in atomics and made in one
  piece (MethodRust.moveRefs, JarRust's JData), the same Java takes a third of the time, a tick of Mekanism's 16 ms where it took 26.

- **A class added to the stand-ins can make a wrong answer where there was a refusal** (2026-12-29): with PickaxeItem there, `instanceof PickaxeItem` was false of the game's own pickaxe, a plain Item here, and with DataComponents'
  constants there, a stack's colour was null, its data being kept under another object of the same id. Before, both refused. What a new class or constant is asked about must be made of it too: OwnKindProbe and ConstantProbe ask it of
  every item, block and constant at once.
- **Unreached classes of a server's libraries cost both time and module size unless discovery stops at reached methods** (2026-12-29; `OpenLibraries`, `JarRust.discoverOpen`): parsing every class of a server's jars up front scales with all 40 000 classes, and putting unreached classes into `JavaWorld.classes` gives every concrete one an id in `jclass_name` and lets its unreached methods poison the mod's in strict mode. Reading only zip central directories and loading classes and methods on demand keeps 5 000 unused classes free; and an open library's `native` method refuses at its call instruction under `--refuse-when-run`, or `settleWhenRun` would refuse its whole caller.

- **A living being of the mod's is moved by its Java, and drawn by a copy of it** (2026-12-29; Entity, LivingEntity, HorizonCopies): Horizon has a body without a mind, put where the Java has its own; a client's copy is told by its
  server's object what shows of it (`horizonLook`). What a copy asks of itself in a client's turn may have no answer there: its health was 0, so each animal was drawn lying and red. It is kept from the server's last turn.
- **What a mod's data are for may be only its Java's to know** (2026-12-29; HorizonDataRegistries, SdkPack.filter): 56 files of a mod's own registry were left out of its package as "a kind nothing registers", as the package's README.md said:
  every piece it made was of the default material, and nothing refused. A folder that isn't one of the game's own registries is kept: the mod reads it.
- **A class of the game's that isn't there stops all that names it, not one call** (2026-12-29): the game's Button missing, no screen of a mod's opened, for an instruction that names it throws. Before a new mod is played, list what it
  calls that isn't here (essais/tools: every_method.py lists the 193 370 methods a mod can call, mod_methods.py those a jar does; Mekanism calls 3 137, 97 % of them here).
- **What NeoForge says to a listener, Horizon says in a hook whose documentation names the event** (2026-12-29): `counterparts` in surface.json gives 716 of NeoForge's events and methods with their hooks: look there before writing one.
- **A mod names the game's pictures as 1.21.1 did** (2026-12-29; Moved): the empty slots of an armour bar were black and magenta squares, their pictures being the interface's own since. The maintainer saw it in their game; I had taken pictures of that
  screen for weeks. Of 1.21.1's 3 070 pictures, 249 have no such name any more, and 175 of those are there under another. What a version of the game renamed is one table, for every mod, found by comparing what the two hold.
- **What the mods of a pack call says what to write next** (2026-12-29; essais/tools: pack_survey.py): of the 194 000 methods a mod may call, a hundred and fifty written in an evening (configs made in every way there is, creative tabs, what is asked as a
  mod loads) brought 178 of 483 mods past nine tenths of what they call, from 138. A count by names alone is too harsh: what a class inherits, and what an object of a class of ours answers in its stead, is there too.
- **Play one plan in both games** (2026-12-30; essais/tools: same.sh, same.py): each block of a mod put down every way, in rows and corners, used, powered, its support taken, then its machines at work tick for tick, first in a NeoForge server by a
  fake player, then in Horizon by the player, their answers compared. Two minutes a mod, nothing written for it; the first three mods of a pack showed that a block entity type made by seven blocks never ticked, which no test had. A server's level with nobody in it stops
  its block entities after 300 ticks, and mods' networks live by the server's own tick events: the plan's keeps it awake and fires them. Only near the spawn does a block get the ticks it asks for (scheduled ones):
  the plan's keeps each place's own chunks forced. Until it did, a torch stood on nothing in NeoForge alone, and the package was thought wrong: ask NeoForge again, in another place, before believing a lone difference.
- **A block's own state as it is put down is asked more than once** (2026-12-30; says.rs, state_for_placement): Horizon asks it to see whether the block may go there, then as it goes. Answered the first time alone, every block of eight mods faced north. What answers a hook
  once must hold for as long as the thing asked about lasts. Nor does it ask at all where a fluid flows (level 1 to 15; a source is fine): what flows there goes just before the block comes (`places`), and is put back if none came. Found by 24 placings of 7,921, always the same: each had
  water left by the cell next to it. When the same few answers differ each time, look at what is next to them.
- **A block on the game's own template keeps the game's shapes unless told** (Declarations.reshape): the carry says "shapes differ" and leaves them; a door that slides couldn't be clicked shut. What one of the game's classes does beside (how a door stands as it is placed) is Horizon's own to say
  for a mod's class above it (HorizonGameBlocks.stands).
- **Two mods in one game are two programs**: what one asks of the other goes through Horizon. Anything NeoForge lets mods share (energy, fluids, items, tags, recipes) needs both its ways written, and a test with two packages.
- **What a mod's report says is left may be its author's alone** (2026-12-30): of what refused in eight small mods of a pack, nearly all was the making of their own files (GatherDataEvent, recipes' and models' builders), which no game runs. Without it, 43 of 483
  mods lacked nothing, and 211 a tenth at most. Translate the closest and read why each instruction refuses (essais/tools: pack_try.sh, pack_why.py) before writing what a count of names asks for.
- **A test's own number may be the mistake** (2026-12-29): an arrow that never reached its target was shot by a bow the test had tuned to 0, five times slower to draw. The bench said how fast it flew; the mod's own code, why.
- **A class of the game's left out of a translation is missed by what it answers, not only by its name** (2026-12-29; Library.kinds, BlockStateBase.nothing): the mod's animals hopped as they walked, one step in two in the air. Nothing
  tests the class of the game's air, so a plain block stood for it, whose shape fills its place, and what is caught in it jumps to get out. The bench has every class: there they walked flat. An anvil too was a block one walks through. What
  the mod asks of any block or item keeps the classes that answer it for themselves. Where the bench and the game differ, write down each question and answer of both, and compare.
- **What Guava's cache is made of reached every `forEach`** (2026-12-29): a LoadingCache is a Function, so each call of one may run it, down to a cast to `Throwable[]` that can't be told of the arrays of another program's classes. A class
  added to the stand-ins is tried without `--refuse-when-run` too (test/translate's made-up mod): there, one such cast costs methods that have nothing to do with it.
- **A stand-in may have neither a supertype nor a nested class that the game's hasn't** (2026-12-29): `Library.checkStandIns` leaves the first out whole, `standins` refuses the second. A helper is a class of its own, `Horizon...`.

## Not verified yet

Say so rather than assume it works. As of 2026-12-29, with Mekanism 10.7.19 (NeoForge 21.1.266), which went all the way (`dump`, `port`, `pack --sdk`, the launcher's
build, the game) on nightly-2026-11-22-2b77287, then on nightly-2026-12-28-a397cae; Iron Furnaces 4.3.2 after it, whose furnaces, screens and hoppers alone were played; and a third mod on the maintainer's machine alone, for what neither
has (animals, bows and arrows assembled of a data pack's materials, plants, ropes, commands, structures): its blocks, its four beings, its screens, its commands and a camp of its were tried once each:

- played in the game, in the test instance alone, each by what became of the world (essais/tools: ingame_checks.py to ingame_checks5.py, some two hundred checks), or looked at: the machines, their menus and
  screens (98 open), their work beside NeoForge's own (saved data after 0 and 260 ticks: 7 machines of 154 differ at rest, 28 once they work, their owner and the room's warmth left aside); cables, pipes, tubes
  and transporters, with the game's chests, hoppers and cauldrons, across a restart; QIO, the formulaic assemblicator, the digital miner, dispensers, chunk loading, the Nether, blocks under water; the
  multiblocks formed; the tools, armours, jetpack and Robit; the gear over mobs; ores in a new world; advancements; config files; `/mek`;
- tried on the bench alone (essais' harness: the translated classes' Java on the JVM, over a made-up world), not in a game since it was written: what the mod adds to the game's creative tabs;
- nobody has looked at a screen or a model beside NeoForge's client: they are drawn by the mod's own code, whose
  answers were compared piece by piece (`standins --client`);
- several players: played by two games of one machine alone (2026-12-28), one of them hosting (Open to LAN, both offline), some thirty checks and pictures; never on a dedicated server, over a real network, with
  more than two, with data packs that change the mod's own, nor for hours;
- Horizon's API has no place for: a Nether portal framed with another block than obsidian, powder snow a mod's item
  walks on, layers drawn over an armour stand, Item.onDestroyed, a mod's own enchantments (it reads the game's alone);
- not here yet, and said by the package or the log: a mod's trades with villagers, its loot modifiers, its own effects' doings, its own kinds of structures and features, what it adds to the game's villages, its data registries
  in another game than the server's;
- known and left: lava beside a block (its fluid log's third state), a key's name on another keyboard layout, the shape of a transporter's end that pushes or pulls (a pixel wider), the
  slanted rim of a painted one's glass, the bounding blocks' own particles;
- the tests run `dump` against a stand-in for the oracle, never a server, and the machines exporter only compiles and
  runs against a real one: a change to either needs a `dump` by hand;
- the facts read blocks without a level: what a block decides from its neighbours or its block entity isn't in them;
- the library model (`lib/README.md`) leaves out hexadecimal floats, and differs from the JDK
  where a HashMap's bin becomes a tree and in Set.of's order.
