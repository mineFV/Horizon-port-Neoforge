# horizon-port-neoforge

Turns a **NeoForge** mod into a native mod for [**Horizon**](https://playhorizon.dev), the rewrite of Minecraft: Java
Edition in Rust: its blocks and items, and its own code, translated from Java bytecode to Rust. The goal is the whole
mod, behaving as it does on NeoForge.

**Mekanism 10.7.19, the mod it is measured on: 100 % translated**

```
████████████████████████████████████████  100 %
```

That is its 24,149 methods, all written in Rust (2026-12-25). It counts code, not behaviour: what has really been played
is just below.

## Where Mekanism stands

| | |
|---|---|
| **Played in Horizon** | Machines, their recipes, menus and own screens; cables, pipes, tubes and transporters, with the game's own chests and hoppers; tanks, bins and energy cubes; QIO, formulaic assemblicator, digital miner; boiler, evaporation plant, induction matrix, SPS and dynamic tank; dispensers, chunk loading, the Nether, blocks under water; Meka-Tool, MekaSuit, jetpack, scuba gear, flamethrower, Robit; ores, advancements, `/mek` |
| **Known not to work yet** | Swimming and floating in the mod's own fluids; its settings for ores (`world.toml`) |
| **Never tried** | Multiplayer |
| **Waiting for Horizon's API** | Nether portals framed with refined obsidian, walking on powder snow, gear on armour stands |

## Roadmap

- [x] Content: blocks, items, fluids, recipes, loot, tags, world generation
- [x] The mod's code: its methods translated, the game's classes stood in for
- [x] Machines, networks and multiblocks
- [x] The mod's own screens, models, sounds and commands
- [x] Tools, armour and entities
- [x] Played piece by piece, each effect checked in the game
- [ ] **Now:** the last differences from NeoForge, one by one (the table's second row, among others)
- [ ] Multiplayer
- [ ] A second mod

## Using it

Once, with a JDK 21, Python 3.11, Rust and Horizon's launcher installed:

```bash
git clone https://github.com/horizon-rust/horizon && git -C horizon checkout a21f8a3947
git clone https://github.com/mineFV/Horizon-port-Neoforge horizon-port-neoforge
(cd horizon && cargo build --release -p horizon-port-pack -p cargo-horizon-mod)
cd horizon-port-neoforge && bash build.sh
```

Then for a mod. Its jar may be anywhere: give its path. `SERVER` is the folder of a NeoForge server of the mod's version
(NeoForge's installer makes one), with `eula=true` in its `eula.txt`, which is yours to write.

```bash
P="java -Xmx5g -jar build/horizon-port-neoforge.jar"
$P dump Mod.jar --server SERVER --horizon-src ../horizon --out facts.json
$P port Mod.jar --server SERVER --horizon-src ../horizon --facts facts.json --refuse-when-run --out bundle
$P pack bundle --sdk ~/.local/share/horizon-launcher/native/sdk/COMMIT
horizon-launcher native-build bundle/sdk/MOD_ID --instance NAME --trust-native-code
```

`COMMIT` is the build of Horizon you play; that folder is empty until the launcher first builds a native mod for it. The
last line builds the mod into the game: native code isn't sandboxed, so read it first. Mekanism takes some five minutes
to port, then half an hour and 11 GB of memory to build.

Tests: `bash test/run-test.sh`. How it works and why: [CLAUDE.md](CLAUDE.md), and [game/README.md](game/README.md) for
the game's classes.

## What it keeps to

- None of Mojang's or NeoForge's code is translated, copied or committed: the game's classes are stand-ins written
  here, checked against the real game's answers.
- Nothing is guessed: what isn't certain is left out, and each report says so.
- `dump` alone runs the original mod, in a server of yours. What comes out is a changed copy of that mod: its licence is
  yours to respect if you share it.

## Licence

MIT (`LICENSE`). `src/horizonneo/fdlibm.rs` is fdlibm 5.3, by Sun Microsystems, its notice kept. `apis/` declares the
signatures of a few methods of Mekanism's API (MIT).
