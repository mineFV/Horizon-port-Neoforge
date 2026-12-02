package horizonneo;

import java.util.List;

/**
 * The code of an SDK package, Horizon's native mod format since about 2026-11-18 (its docs: docs/modding/src/how-to/
 * native-mods/02-the-package.md): one crate on `horizon-mod-api` (lib `mod_api`), never on the game, whose `impl Hooks`
 * attaches the mod's parts. Here: `lib.rs` declares each block entity type of the mod's for the blocks that make it in
 * NeoForge, with a Part (`types.rs`, the types `dump` found); a type whose ticker one block gives ticks on the server,
 * where the mod's own Java, translated (`java.rs`), ticks it through the bridge (`bridge.rs`, BridgeRust.SDK_NBT), and
 * what that Java asks of the world is answered from the level. Every call into the API was type-checked against the
 * SDK of nightly-2026-11-22-2b77287 with its Rust, 1.99.1.
 */
final class SdkRust {
    private SdkRust() {}

    /** The package's sources, by their path in it. */
    static final String LIB = "src/lib.rs", BRIDGE = "src/bridge.rs", TYPES = "src/types.rs", JAVA = "src/java.rs";

    /** One block entity type: its id, the blocks that make it, the block the mod's Java makes it with when it ticks (null: it doesn't tick here). */
    record Type(String id, List<String> blocks, String ticker) {}

    /** A type left out of the package, and why. */
    record LeftOut(String id, String why) {}

    /** A recipe serializer of the mod's that the package registers raw (the game keeps its recipes as JSON), and its recipe type. */
    record Serializer(String id, String type) {}

    /**
     * `types.rs`: the block entity types declared, and in a comment the ones left out with why; the recipe serializers
     * registered raw, each with its recipe type.
     */
    static String types(List<Type> types, List<LeftOut> leftOut, List<Serializer> serializers) {
        StringBuilder b = new StringBuilder();
        b.append("// Each block entity type of the mod's, as NeoForge made them in a server (`dump`'s machines file): its id, the\n");
        b.append("// blocks whose newBlockEntity makes it, and the block the mod's Java makes it with when it ticks on the server (one\n");
        b.append("// block makes the type, and its ticker runs there); None: it doesn't tick here. Written by horizon-port-neoforge.\n");
        if (!leftOut.isEmpty()) {
            b.append("//\n// Left out, each with why (the game refuses a declaration it can't take, and then doesn't start):\n");
            for (LeftOut l : leftOut) b.append("//   ").append(l.id()).append(": ").append(l.why()).append('\n');
        }
        b.append("pub const TYPES: &[(&str, &[&str], Option<&str>)] = &[\n");
        for (Type t : types) {
            b.append("    (").append(Machines.rust(t.id())).append(", &[");
            for (int i = 0; i < t.blocks().size(); i++) b.append(i == 0 ? "" : ", ").append(Machines.rust(t.blocks().get(i)));
            b.append("], ").append(t.ticker() == null ? "None" : "Some(" + Machines.rust(t.ticker()) + ")").append("),\n");
        }
        b.append("];\n\n");
        b.append("/// Each recipe serializer of the mod's whose recipes the package carries, with its recipe type, as NeoForge had them\n");
        b.append("/// (`dump`'s facts): registered raw, the game keeps their recipes as JSON for the mod to read.\n");
        b.append("pub const RECIPE_SERIALIZERS: &[(&str, &str)] = &[\n");
        for (Serializer r : serializers) b.append("    (").append(Machines.rust(r.id())).append(", ").append(Machines.rust(r.type())).append("),\n");
        return b.append("];\n").toString();
    }

    /** `lib.rs`, for the mod `id` (`name` and `version` as its manifest gives them). */
    static String lib(String id, String name, String version) {
        return LIB_TEMPLATE.replace("{NAME}", name + " " + version).replace("{MOD}", id);
    }

    private static final String LIB_TEMPLATE = """
            //! {NAME} for Horizon, made by horizon-port-neoforge from the NeoForge mod: its content (assets/, data/), and its
            //! block entities run by the mod's own Java, translated from its bytecode (java.rs), through the bridge (bridge.rs).
            //! Each block entity type of the mod's is declared for the blocks that make it in NeoForge (types.rs, from `dump`),
            //! with a Part: a type whose ticker one block gives ticks on the server, the mod's Java ticking it; the others are
            //! made empty and do nothing yet. No item slots, energy, tanks or menus are declared yet: the mod's Java keeps its
            //! own in what it saves. The mod's recipes of its own types are kept as JSON (raw serializers); README.md says
            //! what of its content the package leaves out.
            #![deny(unsafe_code)]

            use mod_api::{
                BlockEntityPart, BlockEntityTickEvent, BlockEntityTickReply, BlockEntityTicksEvent, BlockPart, Host, Hooks,
                Registrar, RegistrationContext, ServerHost,
            };

            // The translation is private: what the hooks never reach is left out of the build.
            #[allow(dead_code)]
            mod java;
            #[allow(dead_code)]
            mod bridge;
            mod types;

            #[derive(Default)]
            struct Mod;

            #[mod_api::horizon_mod]
            impl Hooks for Mod {
                /// Each block entity type, declared for its blocks, with its Part; each recipe type of the mod's, and its
                /// serializers registered raw: the game refuses a recipe whose serializer no one registered.
                fn register(&self, registrar: &mut dyn Registrar, _: &RegistrationContext) {
                    let mut kinds = std::collections::BTreeSet::new();
                    for &(serializer, kind) in types::RECIPE_SERIALIZERS {
                        if kinds.insert(kind) {
                            registrar.register_recipe_type(kind);
                        }
                        registrar.register_raw_recipe_serializer(serializer, kind);
                    }
                    for &(id, blocks, ticker) in types::TYPES {
                        let key = registrar.block_entity_type(id).blocks(blocks).build();
                        if let Err(e) = registrar.block_entity_part(&key, Machine { block: ticker }) {
                            eprintln!("[{MOD}] {id}: its part couldn't be attached: {e:?}");
                        }
                    }
                }
            }

            /// A block entity type's Part: the block the mod's Java makes it with, when it ticks on the server.
            struct Machine {
                block: Option<&'static str>,
            }

            #[mod_api::horizon_part]
            impl BlockPart for Machine {}

            #[mod_api::horizon_part]
            impl BlockEntityPart for Machine {
                /// It ticks on the server when its block gives a ticker there (`EntityBlock.getTicker`, as `dump` found it).
                fn block_entity_ticks(&self, _: &dyn Host, event: &mut BlockEntityTicksEvent<'_>) {
                    if self.block.is_some() {
                        event.ticks = true;
                    }
                }

                /// A server tick: the mod's Java ticks the block entity, made from its saved compound, and what it saves is
                /// written back (bridge.rs). What it asks of the world (HorizonWorld) is answered from this level: "block x y
                /// z", the state there as `BlockStateParser.serialize` writes it ("id[key=value,...]"); "set x y z key value
                /// flags", a property of the block there set as Level.setBlock does ("true" when it changed); "loaded x z",
                /// whether the chunk at those chunk coordinates is loaded; "dimension", this level's key; "time", its game time.
                fn block_entity_tick(&self, host: &mut dyn ServerHost, event: &mut BlockEntityTickEvent<'_>) {
                    let Some(block) = self.block else {
                        *event.reply = BlockEntityTickReply::Unchanged;
                        return;
                    };
                    let id = event.entity.id().to_string();
                    let level = host.level(host.dimension());
                    let mut world = |question: &[u16]| -> Option<Vec<u16>> {
                        let question = String::from_utf16_lossy(question);
                        let words: Vec<&str> = question.split(' ').collect();
                        let level = level?;
                        let answer = match words.as_slice() {
                            ["block", x, y, z] => {
                                let state = level.block_state(&*host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?;
                                host.block_state_string(state)?
                            }
                            ["set", x, y, z, key, value, flags] => host
                                .set_block_property_with([x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], key, value, flags.parse().ok()?)
                                .to_string(),
                            ["loaded", x, z] => level
                                .chunk_ref(&*host, [x.parse().ok()?, z.parse().ok()?])
                                .is_some_and(|chunk| chunk.loaded(&*host))
                                .to_string(),
                            ["dimension"] => host.dimension().to_string(),
                            ["time"] => level.game_time(&*host)?.to_string(),
                            _ => return None,
                        };
                        Some(answer.encode_utf16().collect())
                    };
                    match bridge::tick(block, &id, event.pos, &event.entity.nbt, &mut world) {
                        Some(saved) => event.entity.nbt = saved,
                        None => *event.reply = BlockEntityTickReply::Unchanged,
                    }
                }
            }
            """;
}
