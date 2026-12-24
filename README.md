# horizon-port-neoforge

Turns a **NeoForge** mod into a native mod for [**Horizon**](https://playhorizon.dev), the rewrite of Minecraft: Java
Edition in Rust: its blocks and items, and its own code, translated from Java bytecode to Rust. The goal is the whole
mod, behaving as it does on NeoForge.

**Mekanism 10.7.19, the mod it is measured on: 99.99 % translated**

```
███████████████████████████████████████▉  99.99 %
```

That is 24,147 of its 24,149 methods, written in Rust with nothing left that refuses to run (2026-12-24); the two others
only help other mods' authors generate files. It counts code, not behaviour: what has really been played is just below.

## Where Mekanism stands

| | |
|---|---|
| **Played in Horizon** | Machines, their recipes, menus and own screens; cables, pipes, tubes and transporters; tanks and energy cubes; boiler, evaporation plant, induction matrix, SPS and dynamic tank; Meka-Tool, MekaSuit, jetpack, scuba gear, flamethrower, Robit; ores, advancements, `/mek` |
| **Tried outside the game only** | QIO storage with items in it, formulaic assemblicator, chunk loading, dispensers, machines in the Nether and the End, blocks under water |
| **Missing** | Gear drawn on other players and mobs, two hidden advancements; multiplayer was never tried |
| **Waiting for Horizon's API** | Nether portals framed with refined obsidian, walking on powder snow, gear on armour stands |

## Roadmap

- [x] Content: blocks, items, fluids, recipes, loot, tags, world generation
- [x] The mod's code: its methods translated, the game's classes stood in for
- [x] Machines, networks and multiblocks
- [x] The mod's own screens, models, sounds and commands
- [x] Tools, armour and entities
- [ ] **Now:** play what was only tried outside the game (the table's second row)
- [ ] The last differences from NeoForge, one by one
- [ ] Multiplayer
- [ ] A second mod

## Using it

You need a JDK 21, Python 3.11, Horizon's launcher, and beside this repository a clone of Horizon and one of
Horizon-Translator with its jar built; for `dump`, a NeoForge server of the mod's version.

```bash
bash build.sh
P="java -jar build/horizon-port-neoforge.jar"
$P dump Mod.jar --server SERVER --horizon-src ../horizon --out facts.json
$P port Mod.jar --horizon-src ../horizon --facts facts.json --server SERVER --refuse-when-run --out bundle
$P pack bundle --sdk ~/.local/share/horizon-launcher/native/sdk/COMMIT
```

The package is in `bundle/sdk/`. Building it is yours to start, once you have read the code: native code isn't
sandboxed.

```bash
horizon-launcher native-build bundle/sdk/MOD_ID --instance NAME --trust-native-code
```

Tests: `bash test/run-test.sh`. How it works and why: [CLAUDE.md](CLAUDE.md), and [game/README.md](game/README.md) for
the game's classes.

## What it keeps to

- None of Mojang's or NeoForge's code is translated, copied or committed: the game's classes are stand-ins written
  here, checked against the real game's answers.
- Nothing is guessed: what isn't certain is left out, and each report says so.
- The mod's licence is checked first. `dump` alone runs the original mod, in a server of yours whose EULA is yours to
  accept.

## Licence

MIT (`LICENSE`). `src/horizonneo/fdlibm.rs` is fdlibm 5.3, by Sun Microsystems, its notice kept. `apis/` declares the
signatures of a few methods of Mekanism's API (MIT). Horizon-Translator has no licence: only its jar is run.
