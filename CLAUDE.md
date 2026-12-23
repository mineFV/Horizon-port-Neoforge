# CLAUDE.md

Notes for AI coding agents working in this repository: what to know before changing anything. The README
explains the project to its readers (the maintainer's request, 2026-12-04), with a progress bar at its top: the share
of Mekanism's methods translated with nothing that refuses, from `translate --server --refuse-when-run` ("X of Y
methods translated", "Z instructions in W translated methods": (X - W) / Y), and a table of where Mekanism stands.
Update both, with the date, at each new measure. What a command does is in `--help`; the figures of trials on real
mods are kept in `essais/`, out of git.

## What this is

`horizon-port-neoforge` turns a **NeoForge** mod jar into a [Horizon](https://github.com/horizon-rust/horizon)
native-mod bundle, in the format Horizon-Translator's Fabric converter (`horizon-port`) writes. Horizon retired that
format around 2026-11-18 (its launcher leaves a `.hnmod` out, "made for the old native mod format"): `pack --sdk` makes
the current one from the bundle, an SDK package (below, "Found the hard way").

**The goal is the whole mod** (decided by the maintainer, 2026-11-14): its content with its real properties,
its machines (block entities, menus, screens) and its logic, not only its wiring. The plan, in order:

0. the rules below, and a report that owns up to what it didn't read;
1. `dump`: the mod's real facts, read in NeoForge by Horizon's own oracle (done);
2. the content mod from those facts: `port --facts` runs horizon-port-pack's pipeline on them, then declares
   the blocks it leaves out (no vanilla template with their states) with state properties of their own (done);
3. the machines wired on Horizon's block-entity hook points, from what NeoForge gives of them (`dump`'s machines
   file): type, ticking, item slots and their faces, energy, fluid tanks (done); menus and screens are left (below);
4. **our own translator**, from bytecode to Rust, written from scratch here. It replaces horizon-port's
   translation of the mod's code (2% of Mekanism's methods). horizon-port keeps the licence check, the Mixin
   matching and the Fabric path. Steps (a) and (b) are done: `translate` writes methods of numbers with Java's exact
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
   run as the JDK runs a sequential one. Step (c) is done but for what `lib/README.md` lists. Then (d) the game's API; then its
   output goes into `port`'s bundle. Its flow is rebuilt as loops and labelled blocks.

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
6. **The translation stays out of the bundle for now.** First, one translated method wired on
   `block_entity_tick`: its first run in the game, built by the maintainer (rule 2).

It is separate code that **calls** other programs and never contains theirs:

- `horizon-port.jar` (Horizon-Translator): licence check, decompiling, Mixin matching, Java to Rust (until ours), `hooks`, `check`;
- Horizon's `native-hooks.json`: which hook point stands for which NeoForge event;
- Horizon's `horizon-port-pack` and `cargo-horizon-mod`: the content mod (`.hmod`), and checking a `.hmod` or `.hnmod`;
- Horizon's `tools/neoforge_oracle.py` (Python 3.11+): a NeoForge server with the mod and Horizon's exporter, for `dump`.
  Our own exporter (`exporter/`, carried in the jar as source) goes beside it through the oracle's `--deps`.

Java 21, no dependencies, one jar.

## Folders it expects beside it

```
<parent>/
  horizon-port-neoforge/   this repository
  Horizon-Translator/      an unmodified clone; its jar is built there: bash mod-converter/build.sh
  horizon/                 a clone of horizon-rust/horizon; target/release/ holds its two tools once cargo built them
  essais/                  optional: real mods tried by hand, their bundles and logs. Never in git
```

Elsewhere: `HORIZON_PORT_JAR` (or `--translator`) names the jar, `HORIZON_TOOLS` (or `--horizon-tools`) the tools' folder.

## Commands

```bash
bash build.sh                 # build/horizon-port-neoforge.jar; warnings are errors
bash test/run-test.sh         # builds, writes the fixture, runs everything; ends with "Everything passed."
java -jar build/horizon-port-neoforge.jar --help
```

The tool's commands: `metadata`, `license`, `analyze`, `port`, `check`, `pack`, `dump`, `standins` (the game's stand-ins against a server's classes and answers), `translate` (`--server`: a NeoForge server's libraries, for the game's supertypes; `--blockers`: `blockers.md`, which missing pieces alone would bring the most methods in, an estimate: choose the next stand-ins by it, not by translation.md's first reasons). The tests need
`horizon-port.jar`; the ones that pack a `.hmod` or check a `.hnmod` are skipped, with a note, without Horizon's tools.

## Rules that are not up for interpretation

1. **Horizon-Translator has no licence file.** Never copy, adapt or modify its code, here or in its clone; only
   run its jar. Reading it to learn what it does is fine. Look for a `LICENSE` there at the start of a session:
   if one has appeared, tell the maintainer before doing anything with it.
2. **A converted mod is never compiled or run on your own.** `port`, `check` and `pack` compile nothing.
   `check --compile` (cargo type-checks the bundle) only when the maintainer asks for that run. Never start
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
4. **No guessed correspondence.** Something is switched on only when it is certain (the catalogue names one
   hook point for the event, the target is in the source, ...). Anything else is written commented out with a
   `TODO` and the reason. When unsure whether a case is certain, it isn't.
5. **Decompiled code stays out**: out of the bundle, out of git, deleted when a conversion ends. No mod jar,
   class file, game file or prepared resource is ever committed (`.gitignore` refuses `*.jar`, `*.class`, `*-src/`).
6. **The Fabric path is not ours to change.** A Fabric jar goes to `horizon-port` as it is. The Translator's own
   tests (`bash mod-converter/test/run-test.sh` in its clone) must still pass after any change here.
7. **Git**: small commits that say one thing. Push to origin each time five commits are waiting (the maintainer's
   rule, 2026-12-19), once the tests that came with them passed, and say so; otherwise only when asked.
8. **Language**: code, comments, README and commits are in English. The maintainer writes in French: answer in French.

## Where things are

| File (`src/horizonneo/`) | What it does |
|---|---|
| `Main` | The command line; a Fabric jar is handed to horizon-port unchanged |
| `ModJar`, `ModsToml`, `NeoForgeFrontend`, `ModInfo`, `ModFrontend` | Reading `META-INF/neoforge.mods.toml`; `ModFrontend` is the seam between a loader and the rest |
| `LicenceCheck` | `license`, by horizon-port's rules, on a stand-in for the metadata |
| `ClassData`, `Analyzer`, `Analysis`, `BusFacts` | `analyze`: listeners, registries, configs, Mixins, read from class files without decompiling |
| `StandIn` | The copy of the jar that horizon-port is given (a `fabric.mod.json`, strict JSON Mixin configs) |
| `Port` | `port`: the whole conversion, in a temporary folder that is always deleted |
| `Bundle` | Goes over horizon-port's bundle: strips decompiled Java, turns off what isn't certain, rewrites `PORTING.md` |
| `EventTable`, `Wiring` | Horizon's catalogue as an event table; listeners put on hook points, or commented out with why |
| `Declarations` | Blocks the carry left out, declared from the facts on a plain template with state properties of their own |
| `Content`, `HorizonTools` | The jar's data and assets as a content mod, through Horizon's own tools |
| `Check`, `RustText` | `check`: a bundle against a Horizon source, by reading; `--compile` hands it to horizon-port's check |
| `Dump` | `dump`: links the maintainer's NeoForge server into Horizon's oracle folder, compiles our machines exporter against its jars, runs Horizon's oracle with it |
| `Machines` | The block entities in the machines file, on Horizon's block-entity hook points; `report/machines.md` |
| `exporter/` (not in `src/`) | The NeoForge mod `dump` compiles at run time: places each block with a block entity and writes `<facts>.machines.json`, with the mod's creative tabs as NeoForge builds them for a player who isn't an operator, and each block's menu, the one it hands a player who uses it when it is no MenuProvider, with the item handler slot each menu slot shows (since 2026-12-04), and the game's ids the stand-ins are given (`game_ids`: the entity types whole, in the registry's order, since 2026-12-08) |
| `lib/` (not in `src/`), `Library` | The translator's model of Java's library: our own Java, from the API specification, compiled by `build.sh` with `--patch-module java.base=lib` into the jar's `model/`; its `native` methods in Rust |
| `StandIns`, `probe/` (not in `src/`) | `standins`: the stand-ins' signatures against a server's classes, and one probe compiled against both and run, their answers compared; with `--horizon-src`, the probe also runs as a mod (`probe/server/`) in a NeoForge server through `dump`'s path, the game's registries filled; with `--client` (a launcher's `libraries` folder with NeoForge's client of the same version, read and run as a library: no window, no game), the client's own classes too, and ClientProbe (`probe/client/`), a canvas on each side saying in the same words what is drawn |
| `game/` (not in `src/`) | The translator's stand-ins for the game's classes (step d): our own Java, from Horizon's code and the game's public API, compiled with `lib/`; checked against the real classes with `--server` (`Library.checkStandIns`). Its README says where each behaviour comes from and what differs |
| `tools/UnicodeTables.java` (not in `src/`) | Run by `build.sh`: Unicode's tables from the JDK that builds the tool, as Rust statics (`unicode.rs` in the jar) that the model's Character and String read |
| `fdlibm.rs` | fdlibm 5.3 in Rust, the module `jfdlibm` (copied into the jar by `build.sh`): StrictMath's results, which the translation gives for Math's and StrictMath's transcendental functions; `test/fdlibm/` compares it with the JDK's |
| `tools/NumberFormats.java` (not in `src/`) | Run by `build.sh`: each locale's number formats from the JDK that builds the tool (`numbers.rs` in the jar), which the model's NumberFormat reads; the keys Java 21 and 25 disagree on refused |
| `Bytecode`, `MethodRust`, `JarRust`, `JavaWorld` | `translate`, our own translator: every opcode decoded; a method's bytecode as a Rust function (its blocks as labelled loops and blocks, or as arms of a `match` in a `loop` when the flow is irreducible) and what it needs; the classes as the JVM resolves them (field slots, call selection, subtypes, class ids); the jar's methods, kept until what each needs is translated, as one module with the object model's runtime, dispatchers, type tests, class initializers and lambda classes, and why for the rest |
| `Tickers` | Which of the mod's methods a block entity's ticker runs: read in the ticker's class as the JVM wrote it during `dump` (else by its class's name), in `report/machines.md` |
| `BridgeRust`, `game/.../HorizonBridge.java` | The bridge (step d, decision 4): HorizonBridge, translated with the mod, makes, ticks, loads and saves its block entities as the game does, and fires the server's ticks; BridgeRust writes Horizon's side, `bridge.rs`, which keeps the objects by position and turns NBT both ways; `jexport_mod` (JarRust) makes the mod's @Mod object first, and HorizonSubscribers registers its @EventBusSubscriber classes |
| `testmod/counter/` (not in `src/`) | A made-up NeoForge mod (MIT) whose block entity counts its ticks and saves them: the end-to-end test, built against NeoForge (`build.sh`) or against the stand-ins (the tests) |
| `Pack` | `pack`: the bundle as a `.hnmod`, written as Horizon's `docs/api/mod-files.md` says |
| `SdkRust`, `SdkPack` | `pack --sdk`: the bundle as an SDK package (a folder and its `.hmod`): the content, `[native]` pinned to an SDK's build, a crate on `horizon-mod-api` whose `impl Hooks` declares each block entity type with a Part that ticks it through the bridge (`lib.rs`, `types.rs`), the bridge on `mod_api` (BridgeRust.SDK_NBT) and the translation, which `port` leaves in `sdk/` and `mixins/<id>/`; the mod's creative tabs (`sdk/creative_tabs.json`, from the machines file) as Horizon's content declares one |
| `Models` | `pack --sdk`: a block model drawn through a model loader of the mod's that the tool knows (Mekanism's energy cube), written with the elements the loader draws without the block entity's data, and the item the mod draws from that block given its model; Mekanism's data-based models as the one drawn without data; its transmitters' OBJ through NeoForge's loader, in pieces their block entity draws from its connections (`SdkRust`'s lib.rs); the blocks a renderer of the mod's draws as an entity model layer (`LAYERED`: the personal chest) |
| `Menus` | `port` writes `sdk/menus.json` from the machines file, `pack --sdk` declares them: each machine's container, its menu type (`data/<ns>/horizon/menu/`), its screen laid out as NeoForge's menu lays it out, and the energy gauge the tool knows (Mekanism's cubes'), drawn as the mod draws it |
| `apis/` (not in `src/`), `game/.../HorizonMekanism.java` | The glue for Mekanism's own API: what its menu slot takes, its energy; compiled against `apis/` (the API's signatures alone, left out of the model by `build.sh`), in Mekanism's translation alone (`Library.glue`) |
| `EntitiesRust`, `game/.../HorizonEntities.java` | `src/entities.rs` of a package (2026-12-23): what the mod's Java asks of Horizon's entities, players, rays, drops, blasts and chunks, answered through Horizon's API; the tags among the answers handed as they are (`bridge::hand`). Type-check it after each change (`essais/tools/counter_api.sh`) |
| `ScreensRust`, `ScreenTextures`, `game/.../HorizonScreens.java`, `HorizonDrawing` | The mod's own screens (2026-12-23): its Java draws a frame on a GuiGraphics that writes down the pieces, `bridge.rs` gives them to the package's `screens.rs`, which paints them through Horizon's API under and over the slots, hands the mouse and the keys to the screen first, and sends its server the clicks on slots Horizon's menu has none of (a menu button's number); the textures they draw, where Horizon's screens find a mod's |
| `Worldgen` | `pack --sdk`: the mod's features and NeoForge's biome modifiers, which Horizon reads where their types are the game's; Mekanism's own types (its ores, its salt), the game's with their numbers in its config, written with that config's defaults (`dump` keeps the mods' config files since 2026-12-23, `port` writes `sdk/configs.json`) |
| `Drops` | What the item of a broken block takes of its block entity, read in the mod's loot tables (`copy_components`, `copy_name`), in 1.21.1's form and in 26.3's, which the carry writes; the tables naming loot functions of the mod's written without them. `SdkRust`'s lib.rs asks the Java for it (`bridge::broken`, `packed`) and puts it on the drop |
| `JarData` | What of the mod's data files the bridge gives the stand-ins: how many recipe files, its own registries' tags and those of the game's registries that have none but the mod's (component types), its data maps' files (`HorizonDataMaps` reads them) |
| `game/.../HorizonCrafting.java`, `SdkRust`'s `Crafting` | The mod's own kinds of crafting recipes (a serializer of its whose type is the game's crafting): kept by Horizon as their files are, what a grid gives asked of the mod's Java (2026-12-23) |
| `ServerTags` | The tags a NeoForge server gives a mod that no file of its own does: NeoForge's convention tags and those Minecraft 26.3 dropped since 1.21.1. `port --server` writes `sdk/tags.json` from the server's jars, `pack --sdk` puts them in the package, in the order a server's tags have |
| `localtime.rs` | The system's local time (its zone files read), for java.time's now(), copied into the jar by `build.sh`; `test/localtime/` |
| `Report` | `report.md` and `report.json` |
| `Toml`, `Json`, `Translator` | Small readers, and the one place that starts `horizon-port.jar` |

## How the code and the tests are written

- Final package-private classes, records for data, no reflection, no third-party library. A comment says why.
  `exporter/` is a NeoForge mod, not the tool: it uses the game's Gson, and reads two private fields of the game
  (`AbstractContainerMenu.dataSlots`, `Level.freshBlockEntities`), each with why.
- What the tool prints is plain and owns up to what it didn't read: `ok:`, `problem:`, `note:`, `not checked:`.
- Unit tests are plain programs (`test/java/horizonneo/*Test.java`, counted by `Checks`). Command-line tests are
  in `test/run-test.sh`, with `exits`, `says`, `lacks`, `is_file`, `no_file`.
- The fixture is written by `test/make-fixture.sh`: made-up mods and stand-ins for NeoForge, the game and
  Horizon's source. Nothing in it comes from a real mod. When a real jar shows a bug, reproduce its shape in
  the fixture, then fix it.
- The tests compile nothing but their own Java: `check --compile` runs against a stand-in for horizon-port. One
  exception: where `rustc` is, the translation of their own made-up class (`test/translate/`) is compiled and run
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
  are written sorted.
- **A call can be checked where it is made**: String.split is modelled for the JDK's fast path only, and the
  translator (`MethodRust.splitWhy`) lets a call in only when a constant separator that takes it is loaded just
  before, with no jump onto the call; a method reference to split isn't translated.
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

- **Run horizon-port with `-Xss512m`** on a real Horizon source: its comment stripper overflows Java's default
  stack on Horizon's long lines. `Port.STACK` does it everywhere.
- **horizon-port's `check` knows one Horizon commit** (`a46ce6898bd72016e061aaec1afc1375b384deac`, in its
  `scripts/get-horizon.sh`). On a newer source it stops before cargo. `git archive` of that commit, from a
  Horizon clone, gives a source it accepts.
- **horizon-port packs only a finished port** (no `TODO`, nothing commented out), so `Pack` writes the `.hnmod`
  itself, from Horizon's documentation, and has `cargo horizon-mod check` read it.
- **The launcher's `native-build` takes `<bundle>/mixins/<id>`**, the folder holding `horizon-mixin.toml`, or the
  folder above it. Not the bundle's root. That was the retired format's; an SDK package's folder is built as it is.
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
- **horizon-port does things a NeoForge mod doesn't mean**: it converts every `@Mixin` class, listed or not; it
  turns a settings page on when a class extends a game screen; it copies decompiled Java into comments; it
  refuses lenient JSON. `StandIn` and `Bundle` are where each is dealt with.
- **Real mods register listeners in more ways than the documentation shows**: a method marked `@SubscribeEvent`
  and also given to `addListener`, `register(FIELD)`, `register(Thing.get())`. Mods that wrap `DeferredRegister`
  in classes of their own (Mekanism) aren't read through the wrapper; the report says so.

## Not verified yet

Say so rather than assume it works:

- the listener helpers this tool writes have never been compiled against Horizon itself;
- no bundle or `.hnmod` it made has been built by the launcher or loaded in the game;
- an SDK package (`pack --sdk`, 2026-12-02) has been type-checked only (`--emit=metadata`, staged as the launcher
  stages it, with the SDK's Rust 1.99.1 against the prebuilt API of nightly-2026-11-22-2b77287): Counter's and
  Mekanism's (`essais/mekanism/bundle-v8/sdk`: 154 block entity types, 143 ticked by the translated Java), no error
  and no warning. The maintainer built bundle-v8 with the launcher (2026-12-02): Mekanism compiled in 987 s at
  `opt-level=3` and the game loaded it, then stopped on its recipes (above). bundle-v9 registers the recipe serializers
  and leaves out what the game can't take: built by the maintainer (2026-12-04): the cube placed in a
  world, without texture (above) and without an interface. bundle-v12 adds the creative tab, the cube's model and six stand-ins (2957 instructions refusing, from 3176), and bundle-v13 Math's transcendental functions as StrictMath's (fdlibm; 2877), both type-checked; not built yet. bundle-v14 (facts-v9) adds 72 machines' menus with their slots kept in step and the cubes' energy gauge: built by the maintainer (2026-12-04, 1142 s), its creative tab and textures seen, its menus not opening (above; every block also seen through, "x-ray", not looked into yet: 21 of Mekanism's blocks don't occlude in NeoForge, `can_occlude` in the facts, which the declarations don't pass on). bundle-v15 opens them on use: built by the maintainer, the menus opening, the cube's drawn right and the others' as plain panels; a creative cube taken from the tab had no energy (Horizon's tab listed ids, NeoForge's lists it filled) and cables are invisible (the `mekanism:transmitter` loader). bundle-v16 (facts-v10, 2026-12-05, `dump` saving each tab stack's SNBT) registers Mekanism's 65 component types (`Hooks::component_types`), lists the tab's 489 stacks in NeoForge's order through `build_creative_mode_tab_contents` (the tab file lists none; the filled cubes, and the creative one with its side configuration, among them), and hands a placed machine's stack to the bridge (an `ItemPart` on the items of the 143 ticking types' blocks, `on_block_placed_by` → `bridge::placed`, applied after `make`, before the first tick: HorizonBridge.applyStack): type-checked with `essais/tools/typecheck.sh` (0 errors, 0 warnings), not built yet. bundle-v16 would have left a placed cube empty all the same: Mekanism's TileEntityMekanism.applyImplicitComponents asks `DataComponents.CUSTOM_NAME` first (a nameable machine), which the stand-ins lacked, so the whole method refused before the energy (read in the translation's "Instructions refusing when they run", the way to check such a path without running the mod). bundle-v17 has it: type-checked, not built yet. bundle-v18 (2026-12-05) lets a machine find its neighbours (block entities kept by position, capabilities asked through the level: above, "the bridge"), for the cube's energy to reach a machine beside it: built and played by the maintainer (2026-12-08), every gauge empty, the creative cube's too. No run of Mekanism's package had loaded its Java (below, "the game's error output"): from bundle-v12's first game on 2026-12-04 to v18's, each stopped at RegisterCapabilitiesEvent, `[mekanism] the mod couldn't be loaded: ... a virtual call selects no translated method: RegisterCapabilitiesEvent.registerEntity` (Mekanism registers its Robit's capabilities and its radiation for every entity type), so no machine of the Java's was ever made: what was seen (menus, slots, the gauges' frames) was Horizon's own. bundle-v19 has registerEntity (observed): played by the maintainer (2026-12-08), nothing changed, the loading stopped further on (`the whole of the registry minecraft:entity_type isn't modelled`). bundle-v20 (facts-v11: `dump` writes the entity types whole) has the registry's entity types in the game's order: played by the maintainer (2026-12-08), stopped further on, making Mekanism's items (`DataComponentDeferredRegister.lambda$registerResourceKey$8 ... ResourceKey.codec`, below, "making a mod's items"). bundle-v21 makes them all: what that needed is stood in for and observed (armour and elytra items, registered to be dispensed; the tool component, its rules, a registry's tag sets and lookup, NeoForge's AnyHolderSet; a mod's own BaseFlowingFluid and the integer property of its level; the glass sound type and the armour equip sound; the codecs component types are built with, made, not run; fastutil's sorted maps, short map and reference set, made, using them refusing; an unmodifiable sequenced map in the model): played by the maintainer (2026-12-09), Mekanism's Java loaded in a game for the first time, but each cube placed refused its stack's components (`a level's chunks as objects aren't modelled: getChunk(...)`: Mekanism's setChanged marks its chunk to be saved, WorldUtils.markChunkDirty), so no energy. bundle-v22 gives a level's loaded chunk as an object (marking it to be saved is Horizon's saving) and tells the comparators beside a machine its output changed through Horizon's own update_neighbors (Mekanism does it each time a machine's energy changes; missing, the tick would have refused next): played by the maintainer (2026-12-11), the creative cube still empty: at its first tick it asked whether the grass under it has a block entity (its capability caches ask every neighbour it outputs to), which the stand-ins didn't know for a block of the game's, so it threw and was made again from a compound without its stack's energy. bundle-v23 asks Horizon (has_block_entity): played by the maintainer (2026-12-14), the energy goes from the creative cube to a basic one placed against it, which fills, its gauge rising: Mekanism's Java run in a game end to end for the first time. A cube the creative tab lists full is placed full, as in NeoForge (the tab lists each cube empty, then full; Horizon draws neither Mekanism's item tooltip nor its energy bar, so the two look alike, and the maintainer first took the full one). bundle-v24 adds the gauge's tooltip: played by the maintainer (2026-12-16), it shows. bundle-v25 adds the items' bars and tooltip lines: built and played by an agent in `mekanism-test` (2026-12-17, rule 2's second exception; `essais/tools/ingame_cubes.py` drives it, its screenshots in `essais/logs/ingame-v25`): the basic cube against the creative one full (its gauge "1.6 MFE/1.6 MFE"), one alone "Empty", the creative one "Infinite"; a single cube's bar shows but empty, and a charged stack's tooltip stops (`No known containers for item`) where an empty one's lines show (stored energy, capacity). Mekanism attaches each item's containers in a RegisterEvent listener (ItemDeferredRegister's, at LOWEST: attachDefaultContainers, ContainerType.addDefaultCreators, which also registers the items' capabilities at RegisterCapabilitiesEvent; run in NeoForge, trace-v98), and the bridge posts no RegisterEvent: no item knows its containers, so a stack's energy can't be read and no item has the energy capability (the bar's width, 0). bundle-v26 fires RegisterEvent and ModifyDefaultComponentsEvent in NeoForge's order (HorizonBridge.capabilities): built and played by an agent in `mekanism-test` (2026-12-17), Mekanism didn't load (`[mekanism] the mod couldn't be loaded`): a heat item's ModifyDefaultComponentsEvent listener refused (HeatCapacitorsBuilder makes a fastutil DoubleArrayList, which wasn't modelled), and a listener that throws stops the loading. The translation's "Instructions refusing when they run" listed it, and it had been judged a branch not taken: under a listener the bridge has just begun to fire, what that list names runs. bundle-v27 passes such a listener by (HorizonEventBus.postPassingRefusals, said once for each reason, the others run) and declares the 107 blocks of Mekanism's whose shape never fills the cube as occluding nothing (the faces beside a cube were hidden and the ground seen through it): built in `mekanism-test` (2026-12-17, 1357 s) and played there by an agent (2026-12-18, `essais/tools/ingame_items.py` and `ingame_slots.py`, screenshots and answers in `essais/logs/ingame-v27*`). Mekanism loads, one listener passed by (the block items', which stops at the first heat item: the items after it, the energy cubes among them, go without their default components). Against NeoForge (trace-v114), the same: the five hotbar stacks' bars (13, none for three empty cubes, 13, 7; colour 3cfe9a), each single cube's tooltip lines (Infinite; 1.6 MFE/1.6 MFE; 800.0 kFE/1.6 MFE; 0.0 FE/1.6 MFE; then the capacity), and what the creative cube's two slots take, 12 of 12 (six stacks, two slots: Mekanism's own InventoryContainerSlot.mayPlace, asked through `menu_slot_rules`); the floor under the cubes is drawn. Not the same: three empty cubes' tooltip says `0.0 FE` where NeoForge says `0.0 FE/1.6 MFE` (Mekanism reads a stack of several from its default components, which the listener passed by didn't give); a machine with an item in a slot throws at each save (Mekanism saves its slots with SerializerHelper's codec, made with `ItemStack.ITEM_NON_AIR_CODEC`, which the stand-ins lack), so no item was charged or emptied (NeoForge: 4,000 J a tick); the discharge slot's answer for a stack without energy throws too (`ItemStackLinkedSet.TYPE_AND_TAG`, for the cache of Mekanism's conversion recipes), so it takes none, as NeoForge does for the stacks tried, but redstone and the like neither. The fastutil list of doubles is modelled since (DoubleListProbe), and the codecs Mekanism saves a slot's item with since 2026-12-18 (StackCodecProbe): bundle-v28 has both, built in `mekanism-test` (2026-12-18, 1118 s) and played there by an agent (2026-12-18, `essais/tools/ingame_items.py` and `ingame_persist.py`, in `essais/logs/ingame-v28*`). Mekanism loads with no listener passed by. Against NeoForge (trace-v114), the same now: three empty cubes' tooltip (0.0 FE/1.6 MFE); an item in a machine's slot charged (the creative cube's 301) and emptied (a basic cube's 300) at 4,000 J a tick, read between two of the game's tick counts (308,000 J both ways in 58 to 96 ticks, each reading a multiple of 4,000); a half-full cube left in a basic cube's slot is there after the game quits and starts again, with its energy and the machine's (2,332,000 J and 764,000 J when saved; once the machine had given it all, 3,096,000 J in the item). The machine's saved data holds the slot twice: Mekanism's `Items` (`Slot` beside the stack, as SerializerHelper writes it) and Horizon's own copy of its slots (`items`, `{item, slot}`), which the bridge keeps in step; NeoForge's has only the first. Not played again: the slot rules (the discharge slot's answer for a stack without energy still needs `ItemStackLinkedSet.TYPE_AND_TAG`). Cables, in NeoForge (2026-12-17, `essais/mekanism/trace-v115`): a creative cube, two basic universal cables and an empty basic cube in a row make one network at the second tick, and the basic cube takes 16,000 J a tick from the third; the network forms at ServerTickEvent.Post, in a listener of an @EventBusSubscriber class's. The bridge fires the server's ticks and registers those classes since 2026-12-18 (4c98f00); the network then needed fastutil's Object2BooleanOpenHashMap and Guava's HashMultimap, the packets it makes for the players tracking it (none), a chunk's block entity (how its path finder finds the cables) and NeoForge's effective side (it registers a network made without a level on the side EffectiveSide.get gives, the server's on the server's thread, observed in trace-v118), each found by `refusals.py` on the trace's `cables` and `ticks` contexts and read in Mekanism's bytecode. bundle-v29d has them: built in `mekanism-test` (2026-12-18, 1408 s) and played there by an agent (`essais/tools/ingame_cables.py`, in `essais/logs/ingame-v29d-cables`): the row placed one block at a time (creative cube, basic cube, cable 1, cable 2, 30 ticks apart), the basic cube fills through the cables at 16,000 J a tick, every reading 8,000 J more than a multiple of 16,000 (the 8,000 J cable 1 held alone, given at the first tick), until full; each cable saves its connections and acceptors as NeoForge does; a cube placed afterwards south of cable 2, its output face against it, is found by the cable without a neighbour update (acceptors 40b) and takes nothing. NeoForge, the row placed the same way (`essais/mekanism/trace-v119`): the same, the first tick's 8,000 J, then 16,000 J a tick, the south cube's acceptor bit and nothing in it. Not the same: each cable saves `energy: 8000L`, its share of what the network holds when the bridge saves it, right after the cable's tick and before ServerTickEvent.Post empties the network into the cube, where NeoForge saves after its tick (none: Mekanism writes no share of nothing); the tick a network first gives isn't resolved by the in-game readings (each between two of the game's tick counts, 28 ticks apart); the cables aren't drawn (Mekanism's `mekanism:transmitter` model loader). bundle-v31 (2026-12-19) draws them (above, "A transmitter is drawn by its block entity"), with the personal chest (an entity model layer) and the QIO redstone adapter (its data-based model): built in `mekanism-test` (1344 s; bundle-v30, its pieces named in upper case, was refused at the build) and played there by an agent (`essais/tools/ingame_transmitters.py`, in `essais/logs/ingame-v31-looks`): a cable alone, in straight runs along each axis, a column, a corner and a tee, each of the six other kinds in a run of three and alone, the four cable tiers alone, and the v29d row against its cubes, each drawn as the loader's model shows it for the connections it saved (getIconStatus' faces with the tier's icon, arms cut out, a straight run's middle faces in `#side` turned); the conductors and transporters drawn as their centres, their Java not made (a biome's temperature, LogisticalTransporterBase's constructor), so they save no connections; the four personal chests' latches toward their facings; the two QIO adapters lying as their blockstate turns them, both unlit (none emits). Compared with the loader's and the renderer's code as read, not with a picture of NeoForge's client (none was run). Not the same: no smooth light on what a block entity draws (`terrain_model` lights a whole model with the block's own light, its documentation says; NeoForge's chunk lights a baked model's corners), the chest's Java not made (the game's ContainerOpenersCounter isn't modelled), so its lid never opens nor does it keep items. bundle-v32 (2026-12-20) makes the conductors' Java (a biome's temperature, asked of Horizon's world), the transporters' (fastutil's long list and maps) and the chest's (ContainerOpenersCounter, with no openers): built in `mekanism-test` and played there by an agent (`essais/tools/ingame_v32.py`, in `essais/logs/ingame-v32*`). It also saved each block entity's Java once more at `server_stopping` (the bridge saves one right after its tick, NeoForge after the whole tick): dropped, its patch kept in `essais/patches/`. EnergyNetwork.validateSaveShares recomputes the cables' shares only when the game time moved on since it last did, so saving again within the last tick's time wrote the shares the network had already given the cube: 4,004,000 J of 4,000,000 once the game quit, which the world it saved keeps. Without it each save adds up, the cables holding what the network held when each ticked. bundle-v33 (2026-12-20: fastutil's ByteConsumer and IntArraySet, the chest's lid): built (1334 s) and played by an agent across a restart (2026-12-21, `essais/tools/ingame_v33.py load`, then `again`, in `essais/logs/ingame-v33-*`). Every transmitter is remade from its save: v32 lacked ByteConsumer, through which Mekanism reads a transmitter's saved bytes, so no cable survived a reload; v32's row, its cables remade, gave its cube the rest. A new row placed, the game quit and started again: the energy went on through the cables remade until the cube was full, and the region file, read every second, held six saves of their chunk (Horizon's eager saves, every ten seconds while it changes), each adding up to 4,000,000 J. Not explained: the one eager save read in the first game, while the row was being placed, held the giving cube as it was one save before (3,568,000 J beside the other cube's 1,232,000: 804,000 J too much), the rest of the chunk current. A guess, not checked: block_entity_tick's documentation says a save leaves the block entity out while its tick runs. `/save-all` isn't one of Horizon's commands (what the scripts read "after /save-all" is the last eager save). The factories, the chest (its diamonds kept) and the conductors (their heat saved) are made; of 81 lines in the error output, 51 machines stop at ItemInputCache (the game's `ItemStackLinkedSet.TYPE_AND_TAG`, then a fastutil custom hash map), 11 multiblocks at Structure's sorted map, 5 fluid tanks at a block state's light, 2 at FluidInputCache, and one or two each at the chunk loaders, the chemical fuels' data map, the digital miner, RecipeFormula, AbstractObjectSortedSet, Level.getServer and Level.getBiomeManager. The package's own rules are checked by reading, as
  Horizon's source at f1bb66f has them; its config files, energy, tanks and faces aren't wired yet;
- a content `.hmod` beside a `.hnmod` of the same id hasn't been tried, and the combined `.hmod` isn't made;
- `analyze --neoforge-jar` has only seen stand-ins, never NeoForge's own jars;
- `dump` and `port --facts` have run on one real mod (Mekanism 10.7.19, NeoForge 21.1.266, Java 25, 2026-11-14):
  200 blocks, 381 items, 1578 recipes; 64 blocks and 199 items declared, 136 blocks left out with why. The tests
  run `dump` against a stand-in for the oracle, never a server;
- a block declared with state properties of its own, a state light table or shape tables has passed
  `cargo horizon-mod check`, never Horizon's loader: Mekanism's 136 such blocks haven't been loaded in the game;
- the bridge: the Counter test mod was built by the launcher into Horizon and played by the maintainer (2026-11-17):
  its block blinks lit every 20 ticks and its count goes on, its own Java translated and run through the bridge. That
  is one made-up mod: no real mod has run through the bridge yet. Its config file (2026-11-18: `config/counter-common.toml`, ticks_per_second) goes through Horizon's API 397 hook points: played by the maintainer (2026-11-18), the file written new, and an edit while playing read again at once (ModConfigEvent.Reloading). Its bundle is in
  `essais/counter/bundle` (dump, port --facts, pack). The mod's Java runs on a thread of its own: what it asks of the world
  (HorizonWorld.ask: a position's state as "id[key=value,...]" for Level.getBlockState; a property set for
  Level.setBlock; since 2026-11-25 the level's key and the game time) goes to the ticking thread, which answers from
  `game` (no `unsafe`, which Horizon forbids). Since
  2026-12-22 whole blocks are written too (LevelRef::set_block, remove_block, destroy_block; HorizonGameBlocks): the native
  path's hook points set only properties of the block already there. Since 2026-12-02 a
  block entity is told it is loaded (onLoad) once loaded, before its first tick, as NeoForge does. Since 2026-12-05 a
  level finds its neighbours: the Java keeps each block entity the bridge made, by position (HorizonBridge.keep, and
  forget wherever bridge.rs lets one go), and Level.getBlockEntity gives it while Horizon's block there is still its
  block (so not before its first tick in Horizon: a neighbour is found one tick late); BlockCapability.getCapability
  finds a state and block entity not given, ILevelExtension.getCapability asks it, and BlockCapabilityCache asks the
  level each time (nothing in Horizon's world invalidates a capability when a plain block changes, so a kept one
  could go stale); Level.isLoaded, isInWorldBounds and LevelReader's heights are Horizon's own answers ("isloaded",
  "bounds", "height": LevelRef::is_loaded, in_world_bounds, height), LevelHeightAccessor's defaults observed. Since
  2026-12-10 a level's loaded chunk is an object (getChunk, FULL, not made: one for each position, its level and
  position, marked to be saved with nothing more to do, observed in a server), and Level.updateNeighbourForOutputSignal
  is Horizon's own update_neighbors with OutputSignal ("outputsignal x y z"); since 2026-12-11 whether a block of the
  game's has a block entity (NeoForge's capability lookup asks it of every neighbour) is Horizon's has_block_entity
  ("blockentity id", asked once for each block); since 2026-12-14 a translation's text the stand-ins weren't given is
  asked of whoever runs the Java ("text key": a screen's tooltip asks Horizon's client; a tick, nothing). One that comes
  or goes invalidates the capabilities at its position, as NeoForge does when a block entity is created or removed
  (its documentation): Mekanism's own caches (BlockEnergyCapabilityCache) keep an answer, even none, until then, so
  without it a cube that asked before its neighbour's first tick would never see it. Horizon says when a mod's block
  is removed (BlockPart::affect_neighbors_after_removal) or a mod block entity's chunk unloads on the server
  (BlockEntityPart::on_chunk_unloaded): bridge::removed and bridge::unloaded queue the position, told at the next tick
  on the Java thread (never waited for: Horizon may say it in the middle of a tick), which then does what a server does,
  in its order (2026-12-22, game/README.md, "A block entity comes and goes"): the state's onRemove, setRemoved,
  onChunkUnloaded. Kept positions don't know their dimension. The native path's
  bridged tick (Machines.bridgedTick, retired with `.hnmod`) doesn't answer the three new questions. Tested by
  Counter's Pusher in bridge_check.rs (a neighbour there, gone, unloaded, back, removed, placed again, with the
  invalidations its cache is told), and by the counters at x of 1000 and more, which note what they are told when they
  come and go: word for word what they note in a NeoForge server (essais' explore CounterGoings). Since 2026-12-18 the bridge fires the server's ticks, NeoForge's ServerTickEvent.Pre
  and Post at the start and end of Horizon's (Hooks::server_tick, which says whether the world runs: the server's tick
  rate manager), on NeoForge.EVENT_BUS, the bus now registering objects and classes as bus 8.0.5 does (trace-v116), and
  registers the mod's @EventBusSubscriber classes once its constructor has run, as FML does (HorizonSubscribers, from
  tables the translator writes, JarRust.subscriberTables: each class's sides, mod and bus, and its @SubscribeEvent
  methods' events, priorities and calls); a listener that refuses is passed by, named, and said once. What a listener
  asks of the world there is answered from the level the mod's block entities tick in (none before the first has
  ticked, nor once they tick in two dimensions: the Java keeps one level). Tested by Counter's ServerTicks in
  bridge_check.rs (priorities, an object registered twice, another mod's and the client's subscribers, two of one class
  on one event, a refusing listener, the frozen world); Mekanism's bundle
  with its cube on the bridge (`essais/mekanism/bundle-v7`: dump, `port --facts --server --refuse-when-run`, pack) hasn't
  been built nor played;
- the exporter's `ticker` and `ticker_class` ran in `dump` on Mekanism once (2026-11-16, facts-v3): all 143 ticking blocks
  certain, 121 on TileEntityMekanism.tickServer and 22 on TileEntityTransmitter.tickServer. Neither method is
  translated yet, and no tick is wired;
- the machines exporter has run on Mekanism only (2026-11-14): 154 block entity types, 103 with item slots,
  82 with energy, 16 with tanks; since 2026-12-04 (facts-v9), 98 menus read by using each block. The tests run `Machines` on a made-up
  machines file; the exporter itself only compiles and runs against a real server;
- the machine helpers passed `check` (by reading) on Mekanism's bundle, never cargo nor the game;
- the library model leaves out reflection on members, hexadecimal floats, regular expressions, limit and skip: a
  method that uses them isn't translated. Where its
  collections differ from the JDK's is in `lib/README.md` (a HashMap bin the JDK makes a tree, Set.of's order);
- Mekanism (2026-11-15, afternoon): 9058 of 24149 methods without `--server`, 9075 with it (NeoForge 21.1.266's
  libraries), in about 35 s and 1 GB, the same output run after run. The steps, each type-checked: 6414 (the
  collections), 8154 (no object whose supertypes aren't all known), 7302 (class objects; static methods initializing
  their class, which rightly dropped those whose initializer isn't translated), 7668 (`revive`), 8967 (the makers of
  an object a call can't run on drop, not the callers), 9067 (the rest of the library model: streams, UUID, atomics,
  threads and executors, Unicode, TreeMap, ConcurrentHashMap...), 9075 (arraycopy, BitSet, UUID.fromString, split by a plain separator...), 9143 (2026-11-16: the first stand-ins of the game, BlockPos's packed form), 9166 (the positions and directions Mekanism uses, observed in the game by `standins`), 9244 (NBT), 9303 (ids, ByIdMap), 9346 (Mth), 9360 (Vec3), 9366 (EquipmentSlot), 10327 (registries, blocks, levels, block entities: the bridge's stand-ins), 10333 (block state properties), 10338 (the event bus), 10357 (the mod's container, ModList, Maven's versions), 10655 (items and fluids, observed in a server), 10768 (stacks' holders, saving and parsing, observed in a server; the game's item ids given from the facts), 10791 (data components: types, maps, patches, a stack's and an item's, their NBT for the number types, observed in a server; the game's items' components given from `dump`'s machines file, `game_ids`: Mekanism's dump of 2026-11-17, `essais/mekanism/facts-v6`, has 1333 items' components (911 with a block's name, 13 fire resistant), of which 116 have a type that isn't modelled, and 33 fluid tags; between two dumps, the 74 items of eight components or more list them in another order, as the game's identity hashes order them, 122 component types and 43 fluids, the mod's and milk among them), 10896 (capabilities: NeoForge's and a mod's, their providers for blocks, block entity types and items, observed in a server; the mod's bus fires RegisterCapabilitiesEvent once it is loaded, a listener given as a method reference having its lambda's event class; ItemStack.is), 10905 (texts: Component, MutableComponent, Style, TextColor, ChatFormatting, translations from given texts; items' and blocks' names; more of Item.Properties), 10958 (tags, as `dump`'s facts list them, and Holder's members; data maps say they aren't modelled), 10971 (slf4j's logger, writing to Horizon's output, and its formatting; Util; authlib's GameProfile). 11045 (DataFixerUpper's codecs built as the game builds them, with their texts, DataResult and Lifecycle, observed; the network's codecs as objects that don't run; the game's codec fields). Codecs don't encode or decode yet. 11087 (the game's registries: BuiltInRegistries' ids, values, defaults and holders, observed; every block's id given from the facts); the mod's own registries, RegistryBuilder, NewRegistryEvent fired by the bridge: the same count, their methods held back by what follows: ModConfigSpec, DyeColor, MapColor, enchantments, the network's payloads); 11114 (the mod's config, decision 3: ModConfigSpec's values their defaults once the bridge loads the configs the mod registered and fires ModConfigEvent.Loading; the player's values: their file, `config/<modid>-<kind>.toml`, written new and read as NeoForge writes and reads it, through Horizon's API 397 hook points, decided 2026-11-18 in place of decision 3's settings store); 11118 (MapColor, DyeColor, FastColor, SectionPos' arithmetic, Mth.lerpInt, observed: little each, the methods they held back stop further on); 11172 (fastutil's ObjectOpenHashSet and Object2ObjectOpenHashMap, their open hash tables exactly fastutil's, orders and removals while iterating included, observed against fastutil: decision 5). 11428 (AABB, observed; NeoForge's FluidType, its properties, sounds and the game's fluids' types, observed in a server, what it does in a world refusing; Player, SoundEvent, FluidState, FlowingFluid as types; TextColor without an EnumMap, which asked every enum of the mod for its constants and held Style, and every text, back). 11522 (EntityType, its Builder and MobCategory, the game's types a mod names, observed in a server; Style's click and hover events, ClickEvent; FluidStack's name: a stand-in the mod makes needs every method the mod calls on it, else its makers drop, see `poisonable`). 11853 (2026-11-18: burn times, NeoForge's furnace fuels data map given whole from `dump` (`game_ids.furnace_fuels`) and FurnaceFuelBurnTimeEvent posted, cancellable events on the bus; the game's items' crafting remainders given from `dump` (`game_ids.remainders`); Item.getCreatorModId, a changed stack of the game's refused; DataResult.apply2 and apply2stable, every `and` of Products, DataMapType.Builder.synced, the block properties Mekanism sets, kept not read, NoteBlockInstrument and PushReaction, observed; Block.asItem refused until BlockItem is modelled. A dump older than this one has neither fuels nor remainders: asking them says so). 11899 (2026-11-19: BlockItem, Item.BY_BLOCK and Block.asItem, the mod's items all made before a block's is looked up, as the game has made them by then; the game's block items and its blocks' items given whole from `dump` (`game_ids.item_blocks`, `block_items`), a game item made without them refused; a block state's holder, tags, air, block entity, destroy speed, liquid, occlusion, replaceable and fluid, from the mod's own block's properties, of the game's blocks only air's (air, cave_air and void_air, observed to be all of them), the others refused; what a state is in the world (shapes, signals, survival) refused; fluid states: the empty fluid's, source water's and lava's, `falling` first true as in the game, flowing water and lava refused (their level). Each of these first lowered the count, a stand-in the mod makes needing every method it calls on it). 11955 (JOML's Vector3f and Matrix3f, shipped with the game: their elements, plain arithmetic, a matrix times a vector as JOML runs it without `joml.useMathFma`, equality and hash, observed against JOML; their text, written with a locale's NumberFormat, refused; Vec3.toVector3f: Mekanism's Pos3D extends Vec3, so every maker of a Vec3 dropped while one Vector3f method a client renderer calls was missing). 11964 (2026-11-19: ServiceLoader and class loaders in the library model, the providers from the jar's META-INF/services as a table (`JarRust.serviceTables`), only those of services there may be a class object of; the model's own classes poisonable as the mod's are, but those the runtime makes (without it, 9528: ServiceLoader's iterator, whose next can't be translated while a provider can't, kept every Iterator.next out); NeoForge's intrusive holders (Mekanism's chemicals), DeferredRegister.getEntries; DataFixerUpper's Pair; encode, decode, parse and keys declared on the codecs, refused: missing, they dropped every codec's makers). 11969 (the network's payload types, CustomPacketPayload.Type, observed; ServerPlayer as a type). 11998 (payloads to clients dropped, the maintainer's decision of 2026-11-19: Horizon's clients don't run the mod's client side, so they have no receiver, and refusing them stopped every machine that syncs its state; sendToServer refused; the network's buffers, Netty's ByteBuf, FriendlyByteBuf and RegistryFriendlyByteBuf, as types whose reads and writes refuse, since nothing is encoded; more of the network codecs' builders, which don't run). 12019 (fastutil's char collections: CharOpenHashSet, the object set's open table for chars, '\0' apart, removals while iterating included; Char2ObjectArrayMap, its two arrays in insertion order; their abstract classes and views with fastutil's nested classes, observed against fastutil: getEnumConstants needs every enum's values(), and Mekanism's QIO search enum makes one). 12023 (2026-11-20: the game's entity attributes a mod names, Attribute, RangedAttribute and NeoForge's PercentageAttribute, their ids, defaults, bounds, sync and sentiment observed in a server; ArmorItem.Type, ArmorMaterial and the game's netherite material, observed; Guava's ImmutableList and its builder, Guava 20's errors included (an index outside a list is the array's error, but for one element), observed against Guava. Mekanism's config, which holds much back, now stops at TextUtils: NumberFormat, whose texts depend on a locale). With `--server` there were fewer for a while:
  objects of classes implementing NeoForge's interfaces can then be made, and calls that may reach them must be
  certain. The game holds the rest back: `essais/mekanism/phase-d-notes.md` measures what each part of it is worth;
- our translator's output has been compiled and run on the test's made-up classes only. Mekanism's translation was
  type-checked by rustc (`--emit=metadata`): 4363 methods at the maintainer's request (2026-11-14), then every
  version up to 9075 on 2026-11-15, while the maintainer was away and had left the decisions to the agent: no
  error, no warning. Never run. Nothing calls them yet: the world of
  objects is closed, and a translated method called from the game with an object of the game's would break that;
- the facts read blocks without a level: what a block decides from its neighbours or its block entity (a cable's
  connections, in Mekanism) isn't in them.
