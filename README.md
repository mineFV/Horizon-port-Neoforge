# horizon-port-neoforge

**Mekanism, translated for Horizon: 94.2 %**

```
██████████████████████████████████████░░  94.2 %
```

22,747 of the 24,149 methods of Mekanism 10.7.19 (NeoForge 1.21.1) are translated to Rust with nothing left that
refuses (measured 2026-12-20). What the bar counts and what it doesn't: [below](#what-the-bar-measures).

horizon-port-neoforge turns a **NeoForge** mod into a native mod for **Horizon** (playhorizon.dev), the rewrite of
Minecraft: Java Edition in Rust. The goal is the whole mod, running on Horizon as it runs on NeoForge: its content,
its machines and their menus, its logic. Mekanism is the mod it is measured on.

## Where Mekanism stands

| Piece | Where it stands |
|---|---|
| Facts | Read in NeoForge itself (`dump`): 200 blocks, 381 items, 1,578 recipes, 154 block entity types, 98 menus |
| Content | 200 blocks, 199 items, 1,490 recipes, its creative tab, the energy cube's model; left out, each with why: its world generation, advancements, 88 recipes of crafting kinds of its own, and data only NeoForge or Mekanism reads |
| Code | 23,846 of 24,149 methods translated from their bytecode; 22,747 with nothing that refuses (the bar) |
| The game's API | 1,006 classes of the game stood in for by this tool's own, DataFixerUpper's codecs and NbtOps running (and the game's codecs a mod builds a stack's own from: an id's, an item's, a stack's changed components'); their probe gives the game's 24,298 answers, and 25,518 in a NeoForge server, every one the same |
| Machines | 154 block entity types declared, 143 ticked by Mekanism's own Java, translated |
| Menus | 72 machines with their item slots, kept in step with their Java, and a menu laid out as NeoForge's; the energy cubes' gauge drawn as Mekanism draws it, its tooltip Mekanism's own text (the energy and the most, in the configured unit and the player's language) |
| Items' data | Mekanism's data component types registered with Horizon, their values written and read by Mekanism's own codecs (DataFixerUpper's, running); a placed machine takes its stack's components before its first tick, as NeoForge gives them (a charged cube keeps its energy); its creative tab as NeoForge lists it, the filled cubes included; the bar under an item and its tooltip's own lines, where the mod's item draws its own (an energy cube's charge), as its Java gives them; Mekanism attaches its items' energy at NeoForge's RegisterEvent, which the bridge fires since 2026-12-17 as NeoForge does, ModifyDefaultComponentsEvent after it (in the game: below) |
| In the game | The energy cube placed in a world (2026-12-04), and its menu opening on use, drawn as Mekanism's (bundle-v15). Mekanism's own Java loaded in a game for the first time with bundle-v21 (2026-12-09; before, its capability registration stopped on a missing method, then on iterating the game's entity types, then on making its items, read in the game's error output); its cubes then refused their stack's components (a chunk asked as an object, given since bundle-v22), and with bundle-v22 the creative cube, placed on grass, refused at its first tick to say whether the grass has a block entity (Horizon is asked since bundle-v23). With bundle-v23 (2026-12-14), energy went from one machine to another in the game for the first time: a basic cube placed against the creative one fills, its gauge rising; with bundle-v24 (2026-12-16), the gauge's tooltip shows Mekanism's own text. bundle-v25 (2026-12-17), built and played by an agent in a test instance: the same, but a charged cube's bar empty and its tooltip's lines stopping (the bridge didn't fire RegisterEvent then). bundle-v26 (2026-12-17), with those events, didn't load: one of its heat items' listeners refused (a fastutil list of doubles, modelled since), which stops a mod's loading; bundle-v27 passes such a listener by and draws the faces beside a block whose shape never fills the cube (the cubes were seen through): played by an agent (2026-12-18), the items' bars, their tooltip lines and what a cube's slots take as in NeoForge, the floor under the cubes drawn; an item in a machine's slot wasn't charged or emptied (Mekanism saves its slots with a codec the stand-ins lacked). bundle-v28, with those codecs and nothing passed by, played by an agent (2026-12-18): an item in a machine's slot is charged and emptied at 4,000 J a tick, and kept with its energy when the game quits and starts again, as in NeoForge; three empty cubes' tooltip too. bundle-v29d, played by an agent (2026-12-18): energy goes through Mekanism's cables, a creative cube, two basic universal cables and an empty basic cube placed in a row one at a time, the basic cube filling at 16,000 J a tick (its first tick the 8,000 J the first cable held alone), as NeoForge does with the row placed the same way; each cable's connections and acceptors saved as NeoForge saves them. bundle-v31, played by an agent (2026-12-19): Mekanism's transmitters drawn as its transmitter model draws them (each side's piece from its connections, a straight run's faces turned), cables, pipes and tubes with their connections, conductors and logistical transporters as their centres (their Java isn't made yet); the personal chest drawn as its renderer draws the game's chest layer with Mekanism's texture, turned to its facing, its lid closed; the QIO redstone adapter as its model without data. bundle-v32 (2026-12-20), played by an agent: the conductors' and transporters' Java made (a biome's temperature asked of Horizon's world), and the personal chest's (the game's container openers counter); saving each block entity's Java once more when the server stops was tried and dropped, for it saved the energy a cable network carried twice (4,004,000 J of 4,000,000). bundle-v33 (2026-12-21), played by an agent across a restart: Mekanism's transmitters remade from their saves (v32 remade none, so no cable survived a reload), the energy going on through them until the cube is full, each of six saves of their chunk adding up to 4,000,000 J; the factories and the personal chest made, the chest keeping its items; 51 machines then stop at their recipe cache, 11 multiblocks at a sorted map, the fluid tanks at a block state's light |
| Not yet | Fluids, chemicals, heat and items between blocks (Mekanism's other networks: not tried yet), what a cable saves of the energy it carries (its share, 8,000 J, where NeoForge's saves none: the bridge saves a block entity right after its tick, NeoForge after the whole tick, once the network gave it on), Mekanism's fluids (placed by a command they are lava: their blocks are declared on its template, and their buckets are plain items), the personal chest's lid opening, a painted transporter's colour and what a transmitter carries, the slots' faces (hoppers), recipes run by machines, Mekanism's own screens and client code (290 of its methods refuse whole), its other renderers, entities (the Robit), packets to clients |

## What the bar measures

A method counts when the translator wrote its whole body as Rust, with no instruction that refuses when it runs.
Measured with `translate --server --refuse-when-run`: the methods translated, less those with an instruction that
refuses, over all of them.

It doesn't say that the method behaves as on NeoForge: that rests on the game's classes it calls, which are this
tool's stand-ins (each behaviour observed against the game, the rest refusing), and on the pieces not there yet
(above). Math's `sin`, `pow` and their kin give `StrictMath`'s results, where HotSpot's own may differ by an ulp or two. And it
counts methods, not how much each matters: a client screen weighs as much as the energy cube's tick.

## How it works

1. **`dump`**: the mod's facts, read in NeoForge itself by Horizon's own oracle, beside this tool's exporter: every
   block and its states, items, recipes, tags, and each machine's block entity, item slots, energy, tanks and menu.
2. **`port --facts`**: the content (assets, data) through Horizon's own tools, the machines' types, the tags a NeoForge
   server gives the mod beside its own (`--server`), and the mod's code translated.
3. **`translate`**: this tool's own translator, from the mod's bytecode to Rust, with Java's exact semantics (ints
   wrap, NaN, casts, StrictMath's results through fdlibm). Objects follow one uniform model and exceptions are
   results. Java's library is a model of this tool's own (`lib/`), and the game's classes are stand-ins (`game/`),
   their behaviour taken from Horizon's code (MIT) and the game's public API, then observed against the game by
   `standins`. Nothing of Mojang's or NeoForge's code is translated or copied.
4. **The bridge**: Horizon's side. It keeps each block entity as an object of the translation, ticks, loads and
   saves it, and keeps its item slots in step with Horizon's. The mod's Java runs on a thread of its own and asks
   Horizon's world what it reads and changes.
5. **`pack --sdk`**: the result as an SDK package, the native mod format Horizon's launcher builds (a crate on
   `horizon-mod-api` beside the content, with the mod's tags filled as a NeoForge server fills them). This tool never
   builds it nor runs it.

## Using it

It needs:
- a JDK 21 or newer;
- a clone of Horizon-Translator beside it, with its jar built (`bash mod-converter/build.sh` there): this tool runs
  it for the licence check, and a Fabric jar goes to it unchanged;
- a clone of Horizon beside it (its source, and its two tools once cargo built them), and Horizon's launcher, which
  keeps the SDK;
- a NeoForge server installed for the mod's version, and Python 3.11 or newer, for `dump`.

```bash
bash build.sh
java -jar build/horizon-port-neoforge.jar --help
java -jar build/horizon-port-neoforge.jar dump Mod.jar --server SERVER --horizon-src ../horizon --out facts.json
java -jar build/horizon-port-neoforge.jar port Mod.jar --horizon-src ../horizon --facts facts.json --server SERVER --refuse-when-run --out bundle
java -jar build/horizon-port-neoforge.jar pack bundle --sdk ~/.local/share/horizon-launcher/native/sdk/COMMIT
```

`pack --sdk` writes `bundle/sdk/<id>/` and `<id>.hmod`. Building it is yours to start, once you have read the code:
native code isn't sandboxed.

```bash
horizon-launcher native-build bundle/sdk/<id> --instance NAME --trust-native-code
```

The tests: `bash test/run-test.sh`, which ends with "Everything passed.". They use made-up mods only, never a real
one; where `rustc` is, the translation of their own classes is compiled and run beside the Java, and the outputs
must be the same.

## What it keeps to

- **No code of the game's.** Mojang's and NeoForge's code is neither translated nor copied: its classes are stand-ins
  of this tool's own. No jar, class file or decompiled source is ever committed.
- **No guessed correspondence.** What isn't certain is left out and said so, in the reports and in each package's
  README.md.
- **Nothing of the mod is compiled or run by the tool**, but for `dump`, which runs the original mod in a NeoForge
  server of yours. Accepting Minecraft's EULA there is yours.
- **The mod's licence is checked first**, by Horizon-Translator's own rules.

## Licence

MIT (`LICENSE`). `src/horizonneo/fdlibm.rs` is fdlibm 5.3, by Sun Microsystems, freely distributable, its notice
kept. `apis/` declares the signatures of the few methods of Mekanism's API (MIT) that the bridge calls; Mekanism
itself isn't in this repository. Horizon-Translator has no licence: only its jar is run, none of its code is here.
