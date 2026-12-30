# horizon-port-neoforge

Turns a NeoForge mod into a native mod for [Horizon](https://playhorizon.dev), the rewrite of Minecraft: Java Edition
in Rust. Its blocks and items are carried over and its own code is translated from Java bytecode to Rust, so that it
behaves as it does on NeoForge.

<!-- progress -->
```
████░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   9.8 %  18,878 of 193,370 methods

The game and its client  █████░░░░░░░░░░░░░░░  23.5 %  10,947 of  46,485
NeoForge                 ██████░░░░░░░░░░░░░░  29.7 %   1,771 of   5,961
Open libraries           █░░░░░░░░░░░░░░░░░░░   4.4 %   6,160 of 140,924
```

Measured on 2026-12-30, it counts every public or protected method a NeoForge 1.21.1 mod can call, in the game, NeoForge
and the eight open libraries shipped with them, and whether this repository's own version of it answers; 1,434 more are
there but say they aren't modelled yet, and aren't counted. A mod calls few of them, which is why it can be played long
before 100 %: Mekanism calls 3,137 different ones, 97 % written, Iron Furnaces 340, 98 %. A mod's own methods are
translated from its bytecode and not counted here (Mekanism's 24,149: all of them).
<!-- /progress -->

## Mods tried

- **Mekanism 10.7.19.** Played in Horizon: machines with their recipes, menus and screens; cables, pipes and
  transporters, with the game's chests and hoppers; QIO, digital miner, and the multiblocks (boiler, evaporation plant,
  induction matrix, SPS, dynamic tank); Meka-Tool, MekaSuit, jetpack, Robit; ores, advancements, `/mek`. Not working
  yet: swimming in its own fluids, its ore settings (`world.toml`). Waiting for Horizon's API: portals framed with
  refined obsidian, walking on powder snow, gear on armour stands. Multiplayer barely tried: two players on one machine.
- **Iron Furnaces 4.3.2.** Its furnaces, their screens and hoppers.

## Roadmap

- Done: content, the mod's code, machines, screens, tools, armour and entities, each played piece by piece; a second
  player; a second mod.
- Now: the last differences from NeoForge, one by one.
- Next: multiplayer for real (a server, a network, hours of play), then more mods, towards a whole pack: All the Mods 10.

## Using it

With a JDK 21, Python 3.11, Rust and Horizon's launcher installed:

```bash
git clone https://github.com/mineFV/Horizon-port-Neoforge && cd Horizon-port-Neoforge
scripts/port.sh path/to/Mod.jar
```

Several jars make one package, named by the first: a mod with the libraries it needs, or small mods together.

It fetches Horizon's source and a NeoForge server into `work/`, converts the mod and says where its package is. It asks
whether you accept Minecraft's EULA, and whether to build the mod into the game: native code, not sandboxed. Mekanism
takes some five minutes to convert, then some twenty and 11 GB of memory to build.

Tests: `bash test/run-test.sh`. How it works: [CLAUDE.md](CLAUDE.md).

## What it keeps to

- None of Mojang's or NeoForge's code is translated, copied or committed: the game's classes are stand-ins written here,
  checked against the real game's answers.
- Nothing is guessed: what isn't certain is left out, and each report says so.
- What comes out is a changed copy of the mod: its licence is yours to respect if you share it.

## Licence

MIT (`LICENSE`). `src/horizonneo/fdlibm.rs` is fdlibm 5.3, by Sun Microsystems, its notice kept. `apis/` declares the
signatures of a few methods of Mekanism's API (MIT).
