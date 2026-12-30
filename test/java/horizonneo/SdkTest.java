package horizonneo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * An SDK package's code and its packing (SdkRust, SdkPack, Machines.sdkTypes): the block entity types and their Parts,
 * Horizon's side of the bridge on mod_api, and what Horizon's package rules refuse.
 */
final class SdkTest {
    private SdkTest() {}

    public static void main(String[] args) throws Exception {
        Checks c = new Checks("SDK packages");

        // The types the machines file gives: every block entity type with the blocks that make it, ticking or not; the
        // bridge's block, when it runs the type.
        Map<String, Map<String, Object>> blocks = new TreeMap<>();
        blocks.put("m:press", Map.of("block_entity", "m:press_type", "ticks_on_server", true));
        blocks.put("m:big_press", Map.of("block_entity", "m:press_type", "ticks_on_server", true));
        blocks.put("m:cube", Map.of("block_entity", "m:cube", "ticks_on_server", true));
        blocks.put("m:sign", Map.of("block_entity", "m:sign", "ticks_on_server", false));
        blocks.put("m:stone", Map.of());
        List<SdkRust.Type> types = Machines.sdkTypes(blocks, Map.of("m:cube", List.of("m:cube")));
        c.same("each type with its blocks, in id order", List.of(new SdkRust.Type("m:cube", List.of("m:cube"), List.of("m:cube")),
                new SdkRust.Type("m:press_type", List.of("m:big_press", "m:press"), List.of()), new SdkRust.Type("m:sign", List.of("m:sign"), List.of())), types);

        String table = SdkRust.types(types, List.of(new SdkRust.LeftOut("m:odd", "its block x:y isn't the mod's")), List.of(new SdkRust.Serializer("m:crushing", "m:crushing")));
        c.yes("a ticking type with its block", table.contains("    (\"m:cube\", &[\"m:cube\"], &[\"m:cube\"]),\n"));
        c.yes("a type made by two blocks, which doesn't tick here", table.contains("    (\"m:press_type\", &[\"m:big_press\", \"m:press\"], &[]),\n"));
        c.yes("one left out, with why", table.contains("//   m:odd: its block x:y isn't the mod's\n"));
        c.yes("the table's type", table.contains("pub const TYPES: &[(&str, &[&str], &[&str])] = &[\n"));
        c.yes("each serializer with its recipe type", table.contains("pub const RECIPE_SERIALIZERS: &[(&str, &str)] = &[\n    (\"m:crushing\", \"m:crushing\"),\n];"));

        String lib = SdkRust.lib("m", "Machines", "1.0", "26.3");
        c.yes("the mod's name in its doc", lib.startsWith("//! Machines 1.0 for Horizon, made by horizon-port-neoforge"));
        c.yes("no unsafe code of its own", lib.contains("#![deny(unsafe_code)]"));
        c.yes("its Hooks declare each type for its blocks, with a Part",
                lib.contains("let key = registrar.block_entity_type(id).blocks(blocks).build();") && lib.contains("registrar.block_entity_part(&key, Machine { id, ticks, transmitter, sided })"));
        c.yes("what goes wrong said with the mod's id", lib.contains("eprintln!(\"[m] {id}: its part couldn't be attached: {e:?}\");"));
        c.yes("each recipe type declared once, its serializers registered raw",
                lib.contains("if kinds.insert(kind) {\n                registrar.register_recipe_type(kind);") && lib.contains("registrar.register_raw_recipe_serializer(serializer, kind);"));
        c.yes("the translation private, so that what nothing reaches isn't built", lib.contains("#[allow(dead_code)]\nmod java;"));
        c.yes("a Part that ticks for its own blocks alone, by the one that stands there", lib.contains("if self.ticks.contains(&event.block") && lib.contains("ticks.iter().copied().find(|block| Some(*block) == state"));
        String shares = SharesRust.module("m");
        c.yes("energy and fluids offered to other mods, by side, and asked of theirs", lib.contains("shares::offered(registrar, &key);") && lib.contains("question.strip_prefix(\"power \")")
                && lib.contains("question.strip_prefix(\"tank \")") && shares.contains("registrar.block_entity_capability(&mod_api::ENERGY, key, energy);")
                && shares.contains("registrar.block_entity_capability(&mod_api::FLUIDS, key, fluids);") && shares.contains("namespace: \"m\","));
        c.yes("what others moved done by the Java once no transaction may take it back", shares.contains("host.transaction_current().is_some()") && lib.contains("shares::moved(host);\n        take_handed("));
        c.yes("none offered where the translation hasn't what says it", BridgeRust.shares(Map.of()).contains("pub const SHARES: bool = false;"));
        c.yes("the state there as the game serializes it", lib.contains("host.block_state_string(state)?"));
        c.yes("a property set as Level.setBlock does", lib.contains(".set_block_property_with("));
        String told = ToldRust.module("m");
        c.yes("who plays from another game: two channels, the mod's own messages both ways, what the package tells one way",
                lib.contains(".play_bidirectional(mail(), ") && lib.contains("PayloadId(\"m:java\".to_string())") && lib.contains(".play_to_client(told::channel(), ") && told.contains("PayloadId(\"m:told\".to_string())"));
        c.yes("told as they come: this server's settings, its tags, what others wear; the player of this program is told nothing",
                lib.contains("if !plays_here(&*host, event.player) {") && lib.contains("told::joined(host, event.player);") && lib.contains("told::shown(host, kind, player, entity, shown);")
                && told.contains("bridge::config(&String::from_utf8_lossy(file), &String::from_utf8_lossy(text), true);"));
        c.yes("nothing of the last server stays with who left it", lib.contains("told::gone();") && told.contains("lock(&GEAR).clear();"));
        c.yes("a chunk loaded or not, at chunk coordinates", lib.contains(".chunk_ref(host, [x.parse().ok()?, z.parse().ok()?])"));
        c.yes("the level's key and its game time", lib.contains("[\"dimension\"] => dimension?.to_string(),") && lib.contains("[\"time\"] => level.game_time(host)?.to_string(),"));
        c.yes("whether a block is loaded and in the world's bounds, and the level's heights, as Horizon answers them",
                lib.contains("[\"isloaded\", x, y, z] => level.is_loaded(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).to_string(),")
                && lib.contains("[\"bounds\", x, y, z] => level.in_world_bounds(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?.to_string(),")
                && lib.contains("let (min, height) = level.height(host)?;"));
        c.yes("the comparators beside a block told its output changed, as Horizon's own update_neighbors does it",
                lib.contains("[\"outputsignal\", x, y, z] => {") && lib.contains("level.update_neighbors(&mut *host, pos, state, NeighbourUpdate::OutputSignal).ok()?.to_string()")
                && lib.contains(" NeighbourUpdate,"));
        c.yes("whether a block of the game's has a block entity, as Horizon's has_block_entity answers it for its first state",
                lib.contains("[\"blockentity\", id] => {") && lib.contains("let state = states.states_of(host.block_key(id)?)?.first();")
                && lib.contains("states.has_block_entity(state)?.to_string()") && lib.contains(" HostBlockStates,"));
        c.yes("the biome at a position and a biome's climate, as Horizon's biome_at and biome_properties answer them",
                lib.contains("[\"biome\", x, y, z] => {") && lib.contains("level.biome_at(host, pos).or_else(|| level.client_biome(host, pos)).or_else(|| generated_biome(host, level, pos)).unwrap_or_else(|| \"-\".to_string())")
                && lib.contains("[\"climate\", id] => match level.biome_properties(host, id) {") && lib.contains("climate.temperature.to_bits() as i32,")
                && lib.contains("climate.downfall.to_bits() as i32,"));
        c.yes("a level's dimension type, day time, weather and sky, as Horizon answers them",
                lib.contains("[\"dimensiontype\"] => {") && lib.contains("let kind = level.dimension_type(host)?;") && lib.contains("kind.coordinate_scale.to_bits() as i64,")
                && lib.contains("[\"skydarken\"] => level.get_sky_darken(host)?.to_string(),") && lib.contains("[\"daytime\"] => level.day_time(host)?.to_string(),")
                && lib.contains("let (rain, thunder) = level.weather(host)?;") && lib.contains("level.is_raining(host)?, level.is_thundering(host)?)")
                && lib.contains("[\"cansee\", x, y, z] => match level.can_see_sky(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]) {"));
        c.yes("a block's light checked again at the level's next light update, as Horizon's check_light queues it",
                lib.contains("[\"checklight\", x, y, z] => level.check_light(&mut *host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).to_string(),"));
        c.yes("a level's writes, as Horizon's own Level.setBlock, removeBlock and destroyBlock do them, their flags by name",
                lib.contains("[\"setblock\", x, y, z, state, flags] => {") && lib.contains("let mut state = ours(state);") && lib.contains("(8, BlockUpdateFlags::NONE),")
                && lib.contains("let set = level.set_block(&mut *host, pos, id, flags).ok()?;")
                && lib.contains("level.remove_block(&mut *host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], *moving == \"true\").to_string()")
                && lib.contains(".destroy_block(&mut *host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], *drop == \"true\", None, false)"));
        c.yes("a block that fills a larger one's other cell put there with its shape, and again when that one turns or its chunk comes",
                lib.contains("if types::FILLERS.contains(&block_of(&state)) {\n                        state = in_cell(&state, cell_at(&*host, level, pos));") && lib.contains("if set && types::CELLS.iter().any(|c| c.1.contains(key)) {")
                && lib.contains("pub const CELL: &str = \"horizon_cell\";") && lib.contains("chunks_came(host);"));
        c.yes("such a one broken is the larger one broken, and used, that one used", lib.contains("larger_broken(host, level, event.pos, event.state, event.tool, event.will_harvest);") && lib.contains("larger_broken(host, level, pos, event.state, None, true);")
                && lib.contains("if open(host, level, player, menus, answered.and_then(|a| a.2)) {"));
        c.yes("the blocks around told of a change, all or but one, by the block that changed",
                lib.contains("[\"neighbours\", x, y, z, block, except @ ..] => {") && lib.contains("[] => NeighbourUpdate::Neighbours,") && lib.contains("[face] => NeighbourUpdate::NeighboursExcept(direction(face)?),"));
        c.yes("the redstone that reaches a block, as Horizon's level answers it", lib.contains("[\"powered\", x, y, z] => level.has_neighbor_signal(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).to_string(),")
                && lib.contains("[\"signal\", x, y, z] => level.best_neighbor_signal(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?.to_string(),"));
        c.yes("who placed a block, with its stack", lib.contains("let player = event.placer.map(|p| (p.uuid(), p.name(&*host).unwrap_or_default()));") && lib.contains("bridge::placed(bridge::at(host.dimension(), event.pos), stack, player);"));
        c.yes("a block beside a machine that changed, and where it is", lib.contains("notified.push_back((event.dimension, [event.pos.x, event.pos.y, event.pos.z]));")
                && lib.contains("Some(from) => bridge::beside(bridge::at(event.dimension.key().id(), pos), block, from, event.moved),"));
        c.yes("a container with no menu for each block that has slots alone", lib.contains("for &(block, slots) in types::SLOTS {") && lib.contains("registrar.block_container(&key, ModContainer { slots, ..Default::default() });")
                && lib.contains("let bare = || types::SLOTS.iter().find(|s| s.0 == block).map(|s| s.1);"));
        c.yes("a sound where it is, in its category", lib.contains("[\"sound\", id, source, x, y, z, volume, pitch] => {") && lib.contains("\"block\" => SoundSource::Blocks,")
                && lib.contains("level.play_sound(&mut *host, id, at, source, volume.parse().ok()?, pitch.parse().ok()?).to_string()"));
        c.yes("a statistic of a player's", lib.contains("[\"stat\", uuid, kind, id, amount] => {") && lib.contains(".award_stat("));
        c.yes("whether a block conducts redstone", lib.contains("[\"conductor\", x, y, z] => level.is_redstone_conductor(host, "));
        c.yes("a game event of an entity's or of none, and a game rule", lib.contains("let source_entity = by.and_then(|uuid| host.entity_by_uuid(EntityUuid(")
                && lib.contains("let context = GameEventContext { source_entity, affected_state };") && lib.contains("level.game_event(&mut *host, id, ")
                && lib.contains("[\"gamerule\", name] => match level.game_rule(host, name).ok()?? {"));
        c.yes("a game's block's states and what one is", lib.contains("host.block_states().definition(key)?.iter().filter(|p| p.name != ARMS && p.name != CELL)")
                && lib.contains("states.replaceable(state)?, states.destroy_speed(state)?.to_bits() as i32, states.light_emission(state)?"));
        c.yes("an item as food, from its three components in Minecraft 26.3", lib.contains("host.item_default_component(key, \"minecraft:food\")") && lib.contains("host.item_default_component(key, \"minecraft:consumable\")")
                && lib.contains("host.item_default_component(key, \"minecraft:use_remainder\")"));
        c.yes("a block removed, or its chunk unloaded on the server, lets the bridge's block entity go",
                lib.contains("let pos = bridge::at(event.dimension.key().id(), [event.pos.x, event.pos.y, event.pos.z]);\n        slots_kept().remove(&pos);\n        bridge::removed(pos, event.moved);")
                && lib.contains("if let HostSide::Server(host) = side {\n            let at = bridge::at(host.dimension(), event.pos);\n            slots_kept().remove(&at);\n            bridge::unloaded(at);"));
        c.yes("what the Java saved written back, else nothing changed",
                lib.contains("if let Some(saved) = ticked.nbt {") && lib.contains("event.entity.nbt = saved;\n            changed = true;") && lib.contains("if !changed {\n            *event.reply = BlockEntityTickReply::Unchanged;"));
        c.yes("Horizon's item slots given to the bridge, in Horizon's own form", lib.contains("bridge::tick_slots(block, &id, at, &event.entity.nbt, items, energy, self.transmitter || self.sided, &mut world)")
                && lib.contains("s.as_ref().and_then(|s| s.to_nbt(&*host))"));
        c.yes("one whose compound and slots are as its last tick left them ticked with nothing copied",
                lib.contains("let as_left = slots == 0 || slots_kept().get(&at).is_some_and(|kept| same_slots(kept, &event.entity.items));")
                && lib.contains("if as_left { bridge::tick_again(&id, at, &event.entity.nbt, slots, energy, self.transmitter || self.sided, &mut world) } else { None };")
                && lib.contains("slots_kept().entry(at).or_insert_with(|| event.entity.items.to_vec());"));
        c.yes("the slots the Java changed written, then told to the bridge", lib.contains("ItemStack::from_nbt(&*host, &saved)") && lib.contains("bridge::wrote(at, &now);"));
        c.yes("what the bridge saves at a server's tick's end written, what of it Horizon has kept", lib.contains("let ended = bridge::server_tick(post, running, &mut world);") && lib.contains("            ended\n        };\n        written(host, ended);")
                && lib.contains("for key in write.before.keys() {\n                data.remove(key);\n            }\n            data.extend(write.after.clone());\n            entity.replace_data(&mut *host, data).ok()"));
        c.yes("one that can't be written, its chunk going, kept, and in what the world keeps when the server stops", lib.contains("if put.is_none() && bridge::late(write) {\n            world = Some(bridge::world_kept());"));
        c.yes("what another of the Java's threads asks answered as the server's tick ends", lib.contains("if post {\n                bridge::asides(&mut world);\n            }"));
        c.yes("what the Java asks of entities, players, rays and blasts answered by entities.rs", lib.contains("mod entities;") && lib.contains("if let Ok(told) = entities::answer(&mut *host, level, &question) {"));
        c.yes("a server that starts, stops and has stopped told to the bridge, what its world keeps of the mod's attached to its level",
                lib.contains("fn server_started(&self, host: &mut dyn ServerHost, _: &mut ServerStartedEvent) {") && lib.contains("WORLD_KEEPS.get_existing(host.attachments(), Holder::Level)")
                && lib.contains("bridge::server_started(kept, &mut world);") && lib.contains("bridge::server_stopping(&mut world)") && lib.contains("bridge::server_stopped(&mut |question: &[u16]|")
                && lib.contains("WORLD_KEEPS.set(host.attachments(), Holder::Level, kept)") && lib.contains("name: \"java_world\","));
        List<Drops.Drop> drops = List.of(new Drops.Drop("m:a", "m:t", "m:a", "m:x"), new Drops.Drop("m:b", "m:t", "m:b", "m:x"), new Drops.Drop("m:c", "m:t", "minecraft:dirt", "m:x"));
        c.same("a drop whose item isn't declared isn't named", List.of(drops.get(0), drops.get(2)), SdkPack.named(drops, Set.of("m:a")));
        String later = SdkRust.lib("m", "Machines", "1.0", "26.4.1");
        c.yes("nor on a later Horizon, whose hook gives a host and a handle", later.contains("fn living_breathe(&self, _: &mut dyn ServerHost, event: &mut LivingBreatheEvent) {\n        if !says::breathes(event.entity.id()) {"));
        c.same("the rest is the same", lib.lines().filter(l -> !l.contains("living_breathe") && !l.contains("says::breathes")).toList(), later.lines().filter(l -> !l.contains("living_breathe") && !l.contains("says::breathes")).toList());
        c.yes("nobody breathes in the mod's own fluids", lib.contains("if !says::breathes(event.entity) {\n            event.can_breathe = false;") && lib.contains("says::under(&mut *host);"));
        c.yes("the mod's menu closed with Horizon's over its block, but where another takes its place", lib.contains("fn player_container_close(&self, host: &mut dyn ServerHost, event: &mut PlayerContainerCloseEvent<'_>) {\n"
                + "        if event.pos.is_some() && !here::is_open(event.player) && !OPENING.load("));
        c.yes("each machine's container, with its menu type", lib.contains("let container = ModContainer { slots, menu: Some(menu.to_string()), ..Default::default() };")
                && lib.contains("registrar.block_container(&key, container);"));
        c.yes("each menu type's Part", lib.contains("registrar.menu_part(menu, Slots);"));
        // Mekanism's transmitters, drawn by their block entity from the connections the server sends.
        c.yes("a type whose blocks are transmitters marked so", lib.contains("let transmitter = blocks.iter().any(|b| types::TRANSMITTERS.iter().any(|t| t.0 == *b));"));
        c.yes("the transmitters' pieces registered as standalone models, looked up once each load",
                lib.contains("fn standalone_models(&self, _: &RegistrationContext, event: &mut StandaloneModelsEvent<'_>) {")
                && lib.contains("fn model_baking_completed(&self, host: &mut dyn ClientHost, _: &mut ModelBakingCompletedEvent) {")
                && lib.contains("match Identifier::try_from(name.clone()).map(|id| host.render_assets().model(&id)) {") && lib.contains("models.clear();"));
        c.yes("each side's piece, `<side>_<type>`, and a straight run's face with `#side`",
                lib.contains("all.push(format!(\"{parts}/{side}_{connection}\"));") && lib.contains("all.push(format!(\"{parts}/{side}_none_side\"));")
                && lib.contains("const CONNECTIONS: [&str; 4] = [\"normal\", \"push\", \"pull\", \"none\"];"));
        c.yes("a side's connection as Transmitter.getConnectionType gives it",
                lib.contains("if (transmitters | acceptors) & bit == 0 {\n            continue;\n        }\n        *side = if transmitters & bit != 0 { 0 } else { set[i] };")
                && lib.contains("set[i] = v.rem_euclid(4) as usize;") && lib.contains("let mut sides = [3usize; 6];"));
        c.yes("a straight run's face as getIconStatus gives it, the pairs in its order",
                lib.contains("0 | 1 => [2, 3, 5, 4],\n        2 | 3 => [1, 0, 5, 4],\n        _ => [1, 0, 2, 3],")
                && lib.contains("if (on(a) || on(b)) == (on(c) || on(d)) {\n        None\n    } else if on(a) && on(b) {\n        Some(false)\n    } else if on(c) && on(d) {\n        Some(true)"));
        c.yes("never for the diversion transporter", lib.contains("let straight = if connection == 3 && !diversion { straight_face(i, &sides) } else { None };"));
        c.yes("the second pair's face turned 270 degrees about the side's opposite direction, through the centre",
                lib.contains("draw.rotate_about([-n[0], -n[1], -n[2]], 270.0, [0.5; 3]);") && lib.contains("if straight == Some(true) {"));
        c.yes("cut out, shaded as the model is, kept once whole",
                lib.contains("options.material = TerrainMaterial::Cutout;") && lib.contains("options.shade = TerrainShade::Model;") && lib.contains("if whole {\n        draw.keep();"));
        c.yes("clients get a transmitter's connections, nothing of the others",
                lib.contains("fn block_entity_update_tag(&self, event: &mut BlockEntityUpdateTagEvent<'_>) -> Option<Compound> {")
                && lib.contains("for name in [\"connections\", \"acceptors\", \"connection\", \"horizon:tint\"] {") && lib.contains("if !self.transmitter {\n            return None;"));
        c.yes("sent again when they change in a tick", lib.contains("look = self.transmitter && transmitter_look(&event.entity.nbt) != transmitter_look(&saved)"
                + " || self.sided && looks::look(&event.entity.nbt) != looks::look(&saved);")
                && lib.contains("if look {\n            host.block_entity_sync(event.pos);"));
        c.yes("drawn by the transmitters, the others kept empty",
                lib.contains("if let Some(&(_, parts, diversion, glass)) = types::TRANSMITTERS.iter().find(|t| t.0 == event.block) {")
                && lib.contains("} else if own == Some(false) {\n            event.draw.keep();"));
        // A block drawn as its renderer draws an entity model layer (Mekanism's personal chest).
        c.yes("the layers baked once each load", lib.contains("match host.bake_layer(layer) {") && lib.contains("layers.clear();")
                && lib.contains("None => bridge::said(format!(\"{layer}: no such entity model layer, its blocks aren't drawn\")),"));
        c.yes("turned by its facing", lib.contains("let facing = event.state.property(&states, \"facing\").ok().flatten();")
                && lib.contains("\"south\" => Some(0.0),\n        \"west\" => Some(90.0),\n        \"north\" => Some(180.0),\n        \"east\" => Some(270.0),")
                && lib.contains("draw.rotate_about([0.0, 1.0, 0.0], -degrees, [0.5; 3]);"));
        c.yes("its parts in the renderer's order, untinted, kept once whole", lib.contains("Some(part) => whole &= draw.model_part(part, sprite, 0xFFFFFF),")
                && lib.contains("for &name in parts {"));
        c.yes("seen as far as the game's longest render distance", lib.contains("event.distance = 512.0;"));
        c.yes("the mod's component types registered", lib.contains("fn component_types(&self, _: &RegistrationContext, event: &mut ComponentTypesEvent<'_>) {")
                && lib.contains("event.types.push(id.to_string());"));
        c.yes("its tabs' stacks pushed in order, each read as saved", lib.contains("match host.item_from_snbt(snbt) {") && lib.contains("Some(stack) => event.items.push(stack),"));
        c.yes("a placed stack handed to the bridge", lib.contains("impl ItemPart for Stacks {") && lib.contains("bridge::placed(bridge::at(host.dimension(), event.pos), stack, player);")
                && lib.contains("registrar.item_part(key, part);") && lib.contains("placed: types::PLACED_ITEMS.contains(&item),"));
        c.yes("one part for each item the package answers for", lib.contains("types::PLACED_ITEMS.iter().chain(types::BAR_ITEMS).chain(types::TOOLTIP_ITEMS).copied().chain(types::USED_ITEMS.iter().map(|u| u.0)).collect();")
                && lib.contains("items.dedup();"));
        c.yes("an item's own use, by the ways its code says: before the block, on it, in the air", lib.contains("uses: types::USED_ITEMS.iter().find(|u| u.0 == item).map_or(0, |u| u.1),")
                && lib.contains("fn on_item_use_first(&self, host: &mut dyn ServerHost, event: &mut OnItemUseFirstEvent<'_>)") && lib.contains("fn use_on(&self, side: HostSide<'_>, event: &mut UseOnEvent<'_>)")
                && lib.contains("fn use_item(&self, side: HostSide<'_>, event: &mut UseItemEvent<'_>)"));
        c.yes("a block's own answer to what is used on it", lib.contains("fn use_item_on(&self, host: &mut dyn ServerHost, event: &mut UseItemOnEvent<'_>) -> Option<InteractionResult> {")
                && lib.contains("item_used(host, 0, event.click.player, event.click.hand, event.click.pos, Some(&event.click.hit))"));
        c.yes("who uses it as they are: where, how they look, all they have; what changed of it written back", lib.contains("(\"eyes\", Tag::Float((eyes as f32).to_bits())),")
                && lib.contains("who.set_inventory_slot(&mut *host, slot, stack)"));
        c.yes("a block used by one who crouches with an item that says so", lib.contains("types::USED_ITEMS.iter().filter(|u| u.1 & 8 != 0).map(|u| registrar.item_key(u.0)).collect();")
                && lib.contains("*event.use_block = TriState::True;"));
        c.yes("the other hand of a click the Java took does nothing", lib.contains("if event.click.hand == Hand::Off && took(&*host, event.click.player) {"));
        c.yes("an item's own bar, from its Java, kept for the stack", lib.contains("fn item_bar(&self, host: &dyn ClientHost, event: &mut ItemBarEvent<'_>) {")
                && lib.contains("if let Some(bar) = BARS.get(format!(\"{stack:?}\"), || bridge::item_bar(&stack, &mut texts(host))) {") && lib.contains("*event.bar = bar;"));
        c.yes("its tooltip's own lines, read as the game's JSON texts", lib.contains("fn tooltip(&self, host: &dyn ClientHost, event: &mut TooltipEvent<'_>) {")
                && lib.contains("bridge::item_tooltip(&stack, advanced, &mut screens::client(host))") && lib.contains("if let Ok(Some(text)) = host.text_from_json(&line) {")
                && lib.contains("event.lines.push((text, u32::MAX));") && lib.contains("format!(\"{language} {} {stack:?}\", screens::held(host))"));
        c.yes("kept, at most 4096", lib.contains("struct Looked<T>(std::sync::Mutex<Option<std::collections::HashMap<String, T>>>);") && lib.contains("if map.len() >= 4096 {"));
        c.yes("the client's texts, for the gauge's text and the tooltip alike", lib.contains("fn texts(host: &dyn ClientHost) -> impl FnMut(&[u16]) -> Option<Vec<u16>> + '_ {")
                && lib.contains("let text = bridge::energy_text(stored, max, &mut texts(host));"));
        c.yes("using the block opens its menu, as the mod's own code does (Horizon's world opens only the game's containers')",
                lib.contains("let opened = player.open_menu(&mut *host, entity);") && lib.contains("if open(host, level, player, menus, answered.and_then(|a| a.2)) {\n            takes(&*host, uuid);\n            return Some(InteractionResult::Consume);"));
        c.yes("asked of the mod's Java first, which may open its own", lib.contains("let answered = used(&mut *host, level, player, event.click);") && lib.contains("Some((true, false, _)) => {\n                takes(&*host, uuid);\n                return Some(InteractionResult::Consume);\n            }")
                && lib.contains("screens::opens(&block, screen);"));
        c.yes("a click the block took isn't the item's in the hand too", lib.contains("if took(&*host, event.click.player) {\n                *event.cancellation_result = InteractionResult::Consume;"));
        c.yes("a block entity the Java asks for before it ticks: what the world has of it, without Horizon's own copy of its slots", lib.contains("bridge::found(state.split('[').next()?.to_string(), id, own_data(entity.data(&*host)));")
                && lib.contains("filter(|(key, _)| String::from_utf16_lossy(&key.0) != \"Items\")"));
        c.yes("a crafting kind of the mod's own: its Java says what a grid gives, asked when it holds as many stacks as the pattern has symbols", lib.contains("registrar.register_crafting_recipe_serializer(serializer, Crafting(serializer));")
                && lib.contains("if held == 0 || bridge::waiting() || symbols(recipe).is_some_and(|n| n != held) {") && lib.contains("bridge::craft(kind, recipe, grid.width as i32, grid.height as i32, cells)")
                && lib.contains("name_items(&*host, keys);"));
        c.yes("a player who joins is known by name", lib.contains("bridge::joined(event.player, event.name);"));
        c.yes("when it can't say, not while the player sneaks", lib.contains("None if player.is_secondary_use_active(&*host) == Some(true) => return Some(InteractionResult::Pass),"));
        c.yes("a click on a slot Horizon's menu has none of, done by the mod's menu", lib.contains("fn menu_button(&self, host: &mut dyn ServerHost, event: &mut MenuButtonEvent<'_>) {")
                && lib.contains("bridge::menu_clicked(uuid, number, carried, ") && lib.contains("*event.carried = if on_cursor.is_empty() { None } else { ItemStack::from_nbt(&*host, &on_cursor) };")
                && lib.contains("player.give_stack(&mut *host, stack)"));
        c.yes("for a block whose container names a menu type, or whose block entity ticks here", lib.contains("if !has && self.ticks.is_empty() && !fills {"));
        c.yes("a slot that takes none, or as many as the mod's menu slot holds", lib.contains("Some(0) => event.may_place = false,") && lib.contains("Some(n) => event.max_stack = n,"));
        c.yes("its screen as types.rs lays it out", lib.contains("let &(_, size, slots, inventory) = types::SCREENS.iter().find(|s| s.0 == event.block)?;"));
        c.yes("a gauge's energy read back from 8 data slots", lib.contains("if data.len() < 8 {") && lib.contains("Some((read(0), read(4)))"));
        c.yes("Mekanism's gauge level: Java's (int), at least 1", lib.contains("std::cmp::max(1, (height as f64 * level) as i32)"));
        c.yes("the gauge's text while the cursor is over its 66 by 50 pixels",
                lib.contains("fn screen_tooltip(&self, host: &dyn ClientHost, event: &mut ScreenTooltipEvent<'_>) {")
                && lib.contains("if x < at[0] || y < at[1] || x >= at[0] + 66.0 || y >= at[1] + 50.0 {")
                && lib.contains("event.lines.push(text);") && lib.contains("ScreenTooltipEvent, ServerHost,"));
        c.yes("made by the mod's Java, each text in the player's language",
                lib.contains("let text = bridge::energy_text(stored, max, &mut texts(host));") && lib.contains("let Some(key) = text.strip_prefix(\"text \") else {\n            return asked(host, question);\n        };")
                && lib.contains("let answer = match host.translate(key) {") && lib.contains("Some(text) => format!(\"={text}\"),") && lib.contains("None => \"-\".to_string(),"));
        c.yes("kept while the energy, the most and the language stay", lib.contains("let language = host.translate(\"language.code\");")
                && lib.contains("if *s == stored && *m == max && *l == language {"));

        // The game's data for the mod's Java, on either side: its recipes, its tags, its items (`data`, `item`).
        c.yes("the data read, as the world opens and on /reload, handed to the bridge", lib.contains("fn tags_updated(&self, side: HostSide<'_>, event: &mut TagsUpdatedEvent) {")
                && lib.contains("if let (HostSide::Server(host), TagsUpdateCause::ServerDataLoad { reload }) = (side, event.cause) {")
                && lib.contains("bridge::data_loaded(reload, &mut world);"));
        c.yes("a level's ticks, the server's alone, asked of that level", lib.contains("fn level_tick_pre(&self, side: HostSide<'_>, event: &mut LevelTickPreEvent) {")
                && lib.contains("fn level_tick_post(&self, side: HostSide<'_>, event: &mut LevelTickPostEvent) {")
                && lib.contains("answer(&mut *host, Some(level), dimension.as_deref(), question, false);\n    bridge::level_tick(post, &mut world);"));
        c.yes("a type's recipes in force, each its id then its JSON", lib.contains("for recipe in host.recipes_of_type(kind).iter() {")
                && lib.contains("text.push_str(&format!(\"{}\\n{}\\n\", recipe.id, recipe.json));"));
        c.yes("a tag's members, of the three registries Horizon answers for, in its order", lib.contains("[\"tag\", registry @ (\"item\" | \"block\" | \"fluid\"), id] =>")
                && lib.contains("\"item\" => tags.items(key)?") && lib.contains("\"block\" => tags.blocks(key)?") && lib.contains("_ => tags.fluids(key)?"));
        c.yes("which Horizon answers nothing of while its data loads", lib.contains("if of_other_registry(question) { None } else {") && lib.contains("read_burning(&*host);"));
        c.yes("of another, each entry asked", lib.contains("host.registry_entries(&registry)?") && lib.contains("host.registry_entry_in_tag(&e, id)) == Some(true)"));
        c.yes("whether the world is hardcore, of its level.dat", lib.contains("[\"hardcore\"] => leveldat::hardcore(&host.world_dir()?)?.to_string(),"));
        c.yes("asked in a tick and on the client's calls alike", lib.contains("[\"tag\" | \"tagnames\" | \"entries\" | \"registered\" | \"recipes\" |")
                && lib.contains("bridge::takes(at, event.slot, &stack, &mut |question: &[u16]| asked(host, question))"));
        c.yes("an item as dump writes one: its block, its burn time, what it leaves, its components", lib.contains("Some(format!(\"{block} {burns} {left} {}\", parts.join(\",\")))")
                && lib.contains("== \"#minecraft:is_fire\" => parts.push(\"fire_resistant\".to_string()),"));

        // Horizon's side of the bridge, on mod_api: JavaString reached as Compound's key type; the retired format's unchanged.
        Map<String, String> f = new TreeMap<>();
        for (String[] m : BridgeRust.NEEDED) f.put(m[0], "f_" + m[0]);
        String sdk = BridgeRust.module("crate::java", MachinesTest.info("m"), f, Map.of(), false, BridgeRust.SDK_NBT);
        c.yes("its NBT from mod_api", sdk.contains("use mod_api::{Compound, Tag};") && !sdk.contains("horizon_world"));
        c.yes("JavaString as Compound's key type", sdk.contains("type JavaString = <Compound as Keyed>::Key;"));
        c.yes("and its constructor", sdk.contains("fn JavaString(units: Vec<u16>) -> JavaString {"));
        c.yes("the translation at crate::java", sdk.contains("use crate::java as j;"));
        c.yes("its configs loaded new", sdk.contains("const CONFIG_FILES: bool = false;"));
        c.yes("then as their files say, each of its kind, but one read before the mod loads", lib.contains("event.configs.push(Config::new(\"m\", kind, &text).file(&file));") && lib.contains("\"server\" => ConfigKind::Server,\n")
                && lib.contains("                            _ => continue,") == false && lib.contains("_ => continue,"));
        c.yes("read again as the game runs", lib.contains("bridge::config(&event.config.file, &event.config.text, false);") && lib.contains("bridge::config(&event.config.file, &event.config.text, true);"));
        c.yes("written again by the mod's own code, inside config/ alone", sdk.contains("fn config_saved(question: &[u16]) -> Option<bool> {") && sdk.contains("matches!(c, std::path::Component::Normal(_))"));
        c.yes("no placeholder left", !sdk.contains("{NBT}") && !sdk.contains("{JAVA}") && !sdk.contains("{dataLoaded}") && !sdk.contains("{levelTick}"));
        c.yes("the data's reading and a level's ticks run the mod's Java, once it is loaded", sdk.contains("pub fn data_loaded(reload: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {")
                && sdk.contains("j::f_dataLoaded(reload)") && sdk.contains("pub fn level_tick(post: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {") && sdk.contains("j::f_levelTick(post)"));
        String game = BridgeRust.module("super::java", MachinesTest.info("m"), f, Map.of(), false);
        c.yes("the retired format's from the game's crate", game.contains("use horizon_world::nbt::{Compound, JavaString, Tag};") && !game.contains("mod_api"));

        // Without Mekanism's API (HorizonMekanism), the bridge knows no slot rule nor energy; with it, it asks them.
        c.yes("without the glue, no slot rule nor energy known", BridgeRust.glue(Map.of()).contains("Ok(None)"));
        Map<String, String> g = new TreeMap<>(f);
        for (String[] x : BridgeRust.GLUE) g.put(x[0], "g_" + x[1]);
        String withGlue = BridgeRust.module("crate::java", MachinesTest.info("m"), g, Map.of(), false, BridgeRust.SDK_NBT);
        c.yes("with it, the mod's menu slot asked", withGlue.contains("Ok(Some(j::g_slotTakes(object.clone(), slot as i32, stack)?))"));
        c.yes("and its energy", withGlue.contains("let (stored, max) = (j::g_energy(object.clone())?, j::g_maxEnergy(object.clone())?);"));
        c.yes("no placeholder left in either", !withGlue.contains("{GLUE}") && !sdk.contains("{GLUE}") && !withGlue.contains("{glue"));
        c.yes("an energy gauge's text: none without its glue", withGlue.contains("fn energy_text_of(energy: i64, max: i64) -> j::JR<Option<String>> {\n    let _ = (energy, max);\n    Ok(None)")
                && sdk.contains("pub fn energy_text(energy: i64, max: i64, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<String> {"));
        g.put(BridgeRust.GLUE_TEXT[0], "g_" + BridgeRust.GLUE_TEXT[1]);
        String withText = BridgeRust.module("crate::java", MachinesTest.info("m"), g, Map.of(), false, BridgeRust.SDK_NBT);
        c.yes("with it, the mod's own text, read back", withText.contains("let text = j::g_energyText(energy, max)?;")
                && withText.contains("Ok(j::jbridge_units(&text).map(|u| String::from_utf16_lossy(&u)))") && !withText.contains("{glue"));
        c.yes("no item looks without HorizonBridge's", withText.contains("fn item_bar_of(tag: j::Ref) -> j::JR<Option<Option<(i32, u32)>>> {\n    let _ = tag;\n    Ok(None)")
                && withText.contains("fn item_tooltip_of(tag: j::Ref, _: bool) -> j::JR<Option<String>> {\n    let _ = tag;\n    Ok(None)") && !withText.contains("{LOOKS}"));
        for (String[] l : BridgeRust.LOOKS) g.put(l[0], "b_" + l[0]);
        String withLooks = BridgeRust.module("crate::java", MachinesTest.info("m"), g, Map.of(), false, BridgeRust.SDK_NBT);
        c.yes("with them, the item's own bar asked", withLooks.contains("let bar = j::b_itemBar(tag)?;")
                && withLooks.contains("Ok(Some(if bar < 0 { None } else { Some(((bar >> 32) as i32, (bar & 0xFFFFFF) as u32)) }))"));
        c.yes("and its tooltip's lines, what stopped it said", withLooks.contains("j::b_itemTooltipOver(tag, advanced)")
                && withLooks.contains("Some(stopped) => said(format!(\"{}: its tooltip stopped: {}\", item_id(stack), stopped)),")
                && withLooks.contains("for line in text.split('\\n').filter(|l| !l.is_empty()) {")
                && withLooks.contains("pub fn item_bar(stack: &Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Option<(i32, u32)>> {")
                && withLooks.contains("pub fn item_tooltip(stack: &Compound, advanced: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Vec<String>> {"));
        // The glue is in Mekanism's translation alone: any other mod's model goes without it.
        Map<String, ClassData> model = new TreeMap<>();
        model.put(BridgeRust.MEKANISM, null);
        model.put("java/lang/Object", null);
        c.same("the glue left out of another mod's model", Set.of("java/lang/Object"), Library.glue(model, Map.of()).keySet());
        Map<String, ClassData> mekanismJar = new TreeMap<>();
        for (String api : Library.GLUE.get(BridgeRust.MEKANISM)) mekanismJar.put(api, null);
        c.same("and kept in Mekanism's", 2, Library.glue(model, mekanismJar).size());

        // The machines' menus (Menus): laid out as NeoForge's menu lays them out, each slot the handler slot it shows.
        List<Object> player = new java.util.ArrayList<>();
        for (int i = 0; i < 36; i++) player.add(List.of(i, 8 + (i % 9) * 18, i < 9 ? 142 : 84 + (i / 9 - 1) * 18));
        // With an armour slot beside it (Mekanism's cubes and tanks).
        List<Object> beside = new java.util.ArrayList<>(player);
        beside.add(List.of(39, 180, 41));
        Map<String, Object> mblocks = new TreeMap<>();
        mblocks.put("m:side", Map.of("items", Map.of("slots", 2), "menu", Map.of("type", "m:side", "slots", List.of(Map.of("x", 17, "y", 35, "handler", 0)), "player", beside)));
        mblocks.put("m:cube", Map.of("items", Map.of("slots", 2), "menu", Map.of("type", "m:cube_menu",
                "slots", List.of(Map.of("x", 17, "y", 35, "handler", 0), Map.of("x", 143, "y", 35, "handler", 1), Map.of("x", 60, "y", 60)), "player", player)));
        mblocks.put("m:press", Map.of("items", Map.of("slots", 3), "menu", Map.of("type", "m:factory", "slots", List.of(Map.of("x", 10, "y", 10, "handler", 2)), "player", player)));
        mblocks.put("m:big_press", Map.of("items", Map.of("slots", 5), "menu", Map.of("type", "m:factory", "slots", List.of(Map.of("x", 10, "y", 10, "handler", 0)), "player", player)));
        mblocks.put("m:battery", Map.of("items", Map.of("slots", 1), "menu", Map.of("type", "mekanism:energy_cube", "slots", List.of(Map.of("x", 17, "y", 35, "handler", 0)), "player", player)));
        mblocks.put("m:wide", Map.of("items", Map.of("slots", 1), "menu", Map.of("type", "m:wide", "slots", List.of(Map.of("x", 179, "y", 13, "handler", 0)), "player", player)));
        mblocks.put("m:tank", Map.of("menu", Map.of("type", "m:tank", "slots", List.of(), "player", player)));
        // Its block entity's own slots (own_slots): one no side shows any of, and one that has none.
        mblocks.put("m:miner", Map.of("menu", Map.of("type", "m:miner", "own_slots", 2, "slots", List.of(Map.of("x", 0, "y", 0), Map.of("x", 8, "y", 92, "handler", 1)), "player", player)));
        mblocks.put("m:desk", Map.of("menu", Map.of("type", "m:desk", "own_slots", 0, "slots", List.of(Map.of("x", 0, "y", 0)), "player", player)));
        mblocks.put("m:bin", Map.of("items", Map.of("slots", 1)));
        // Its slots are its windows', all in one place.
        mblocks.put("m:windows", Map.of("items", Map.of("slots", 2), "menu", Map.of("type", "m:windows", "slots", List.of(Map.of("x", 0, "y", 0, "handler", 0), Map.of("x", 0, "y", 0, "handler", 1)), "player", player)));
        mblocks.put("m:odd", Map.of("items", Map.of("slots", 1), "menu", Map.of("type", "m:odd", "slots", List.of(Map.of("x", 10, "y", 10, "handler", 0)), "player", List.of(List.of(9, 8, 84)))));
        Menus.Read read = Menus.fromMachines(Map.of("blocks", mblocks));
        Map<String, Menus.Menu> byBlock = new TreeMap<>();
        for (Menus.Menu m : read.menus()) byBlock.put(m.block(), m);
        Menus.Menu cube = byBlock.get("m:cube");
        c.same("each slot of the container where the menu shows it", List.of("17,35", "143,35"), cube.places().stream().map(at -> at[0] + "," + at[1]).toList());
        c.same("the inventory where the menu puts it, and vanilla's screen size", "8 84 176 166", cube.inventory()[0] + " " + cube.inventory()[1] + " " + cube.size()[0] + " " + cube.size()[1]);
        c.same("a menu slot showing none of the handler's, said", 1, cube.notes().size());
        c.yes("an armour side bar, which Horizon's menus haven't: left to the mod's own", String.valueOf(read.leftOut().get("m:side")).contains("armour and off hand slots (a side bar)"));
        c.same("a type whose blocks have different slot counts: one for each", List.of("m:factory_3", "m:factory_5"), List.of(byBlock.get("m:press").type(), byBlock.get("m:big_press").type()));
        c.same("a slot its menu doesn't show: none", null, byBlock.get("m:press").places().get(0));
        c.same("the gauge the tool knows of Mekanism's energy cube", "55 18", byBlock.get("m:battery").gauge().x() + " " + byBlock.get("m:battery").gauge().y());
        c.same("no gauge where it knows none", null, cube.gauge());
        c.same("a screen with a slot past the game's 176: as wide as it needs", "202 166", byBlock.get("m:wide").size()[0] + " " + byBlock.get("m:wide").size()[1]);
        c.same("a block entity's own slots, though no side shows any", "2 null 8", byBlock.get("m:miner").slots() + " " + byBlock.get("m:miner").places().get(0) + " " + byBlock.get("m:miner").places().get(1)[0]);
        c.same("a menu whose block entity has none: one, hidden, as Horizon's menu types have one at least", "1 [null]", byBlock.get("m:desk").slots() + " " + byBlock.get("m:desk").places());
        c.yes("no item handler slots: left out", String.valueOf(read.leftOut().get("m:tank")).contains("no item handler slots"));
        c.yes("a player's inventory Horizon's screens can't lay out: left out", String.valueOf(read.leftOut().get("m:odd")).contains("player's inventory where Horizon's screens can't"));
        c.yes("slots on top of one another, windows of the mod's: left out", String.valueOf(read.leftOut().get("m:windows")).contains("on top of one another"));
        c.same("the item slots of those without such a menu", Map.of("m:odd", 1, "m:bin", 1, "m:windows", 2, "m:side", 2), read.bare());
        c.same("kept where the block entity ticks here", Map.of("m:bin", 1), SdkPack.menus(read, List.of(new SdkRust.Type("m:bin_type", List.of("m:bin"), List.of("m:bin")), new SdkRust.Type("m:odd_type", List.of("m:odd"), List.of())), Set.of("m")).bare());
        String withMenus = SdkRust.types(types, List.of(), List.of(), read.menus());
        c.yes("each container: its block, slot count and menu type", withMenus.contains("    (\"m:cube\", 2, \"m:cube_menu\"),\n"));
        c.yes("item slots without a menu: how many", SdkRust.types(types, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), SdkPack.ItemLooks.NONE, List.of(), List.of(), List.of(), Map.of("m:bin", 1))
                .contains("pub const SLOTS: &[(&str, usize)] = &[\n    (\"m:bin\", 1),\n];"));
        c.yes("each screen: its size, its slots' places, its inventory", withMenus.contains("    (\"m:cube\", [176.0, 166.0], &[Some([17.0, 35.0]), Some([143.0, 35.0])], [8.0, 84.0]),\n"));
        c.yes("a slot not shown: None", withMenus.contains("&[None, None, Some([10.0, 10.0])]"));
        c.yes("the gauges", withMenus.contains("pub const GAUGES: &[(&str, [f32; 2])] = &[\n    (\"m:battery\", [55.0, 18.0]),\n];"));
        c.yes("each menu type once", withMenus.contains("pub const MENU_TYPES: &[&str] = &[\n    \"m:cube_menu\",\n    \"m:desk\",\n    \"m:factory_3\",\n    \"m:factory_5\",\n    \"m:miner\",\n    \"m:wide\",\n    \"mekanism:energy_cube\",\n];"));
        SdkPack.Kept menusKept = SdkPack.menus(read, List.of(new SdkRust.Type("m:cube_type", List.of("m:cube"), List.of("m:cube")), new SdkRust.Type("m:press_type", List.of("m:big_press", "m:press"), List.of())), Set.of("m"));
        c.same("the menus of the blocks that tick here", List.of("m:cube"), menusKept.menus().stream().map(Menus.Menu::block).toList());
        c.yes("one that doesn't tick here: left out", String.valueOf(menusKept.leftOut().get("m:press")).contains("doesn't tick here"));
        c.yes("one whose type isn't declared: left out", String.valueOf(menusKept.leftOut().get("m:battery")).contains("isn't declared"));
        c.same("a menu type's file", "data/m/horizon/menu/cube_menu.json", Menus.typeFile("m:cube_menu"));
        c.yes("its slots, and a gauge's 8 data slots", Menus.typeText(2, true).contains("\"slots\": 2") && Menus.typeText(2, true).contains("\"data_slots\": 8") && Menus.typeText(1, false).contains("\"data_slots\": 0"));

        // What the package can claim: its own namespaces, and blocks its content declares.
        Set<String> owned = Set.of("m"), declared = Set.of("m:press", "m:cube");
        c.same("a type of its own, its block declared", null, SdkPack.claim("m:cube", List.of("m:cube"), owned, declared));
        c.yes("a type in another namespace", String.valueOf(SdkPack.claim("x:cube", List.of("m:cube"), owned, declared)).contains("isn't in a namespace the package owns"));
        c.yes("another's block", String.valueOf(SdkPack.claim("m:cube", List.of("minecraft:furnace"), owned, declared)).contains("isn't the mod's"));
        c.yes("a block the content doesn't declare", String.valueOf(SdkPack.claim("m:cube", List.of("m:other"), owned, declared)).contains("isn't declared in the content"));
        c.yes("no block", String.valueOf(SdkPack.claim("m:cube", List.of(), owned, declared)).contains("no block makes it"));

        // Horizon's entry names (manifest.rs at f1bb66f).
        for (String yes : List.of("src/lib.rs", "assets/m/textures/block/a-b_c.png", "data/m/horizon/block/x.json")) c.same("taken: " + yes, null, SdkPack.pathProblem(yes));
        Map<String, String> refused = Map.of("assets/m/é.png", "ASCII", "/abs.rs", "relative", "a\\b", "relative", "a//b", "empty", "a/./b", "empty",
                "a~1/b", "`~`", "data/m/con.json", "device name", "data/m/lpt3", "device name", "data/m/trailing.", "dot or space", "x/" + "a".repeat(256), "255 bytes");
        refused.forEach((name, part) -> c.yes("refused: " + name + " (" + part + ")", String.valueOf(SdkPack.pathProblem(name)).contains(part)));
        c.same("com0 isn't a device", null, SdkPack.pathProblem("data/m/com0.json"));
        // A content file's path: vanilla's resource characters (horizon-mods' content.rs, check_path).
        for (String no : List.of("assets/m/models/block/downNONE.json", "assets/M/x.json", "data/m/a b.json", "data/m", "assets/m/x+y.png")) {
            c.yes("refused, not a resource's path: " + no, String.valueOf(SdkPack.pathProblem(no)).contains("check_path"));
        }
        c.same("a source's isn't one", null, SdkPack.pathProblem("src/Upper.rs"));

        // The content's namespaces (content.rs at f1bb66f).
        c.yes("its own", SdkPack.allowedNamespace("data", "m", "recipe/x.json", owned));
        c.yes("tags of the shared namespaces", SdkPack.allowedNamespace("data", "c", "tags/item/ingots.json", owned) && SdkPack.allowedNamespace("data", "minecraft", "tags/block/x.json", owned));
        c.yes("vanilla's atlases", SdkPack.allowedNamespace("assets", "minecraft", "atlases/blocks.json", owned));
        c.yes("not vanilla's other files", !SdkPack.allowedNamespace("data", "minecraft", "recipe/x.json", owned) && !SdkPack.allowedNamespace("assets", "minecraft", "textures/x.png", owned));
        c.yes("not another mod's", !SdkPack.allowedNamespace("data", "other", "tags/x.json", owned));
        c.yes("villagers' work blocks", SdkPack.allowedNamespace("data", "horizon", "tags/block/villager_secondary_poi/farmer.json", owned)
                && !SdkPack.allowedNamespace("data", "horizon", "tags/block/villager_secondary_poi/a/b.json", owned));
        Path dir = Files.createTempDirectory("sdk-test");
        try {
            Path small = Files.writeString(dir.resolve("small.json"), "{}");
            Map<String, Path> files = new TreeMap<>(Map.of("data/m/recipe/a.json", small, "data/other/recipe/b.json", small, "data/m/Recipe/C.json", small));
            List<String> why = SdkPack.contentProblems(files, owned);
            c.yes("another mod's file refused", why.stream().anyMatch(w -> w.contains("data/other/recipe/b.json is in the namespace other")));
            c.yes("upper case refused", why.stream().anyMatch(w -> w.contains("data/m/Recipe/C.json is not a plain assets/ or data/ path")));
            c.same("nothing else", 2, why.size());
        } finally {
            Port.delete(dir);
        }

        // What of the content the package carries: recipes of the game's serializers, and of the mod's when their type is
        // the mod's (registered raw) or the game's crafting; not one whose type is another of the game's, nor kinds of data only NeoForge or the mod registers.
        Path data = Files.createTempDirectory("sdk-filter");
        try {
            Map<String, Path> files = new TreeMap<>();
            String[][] made = {
                    {"data/m/recipe/plain.json", "{\"type\": \"minecraft:crafting_shaped\"}"},
                    {"data/m/recipe/crush.json", "{\"type\": \"m:crushing\", \"input\": {}}"},
                    {"data/m/recipe/kit.json", "{\"type\": \"m:mek_data\"}"},
                    {"data/m/recipe/melt.json", "{\"type\": \"m:melting\"}"},
                    {"data/m/recipe/odd.json", "{\"type\": \"m:unknown\"}"},
                    {"data/m/loot_table/blocks/a.json", "{\"pools\": [{\"entries\": [{\"type\": \"minecraft:item\", \"functions\": [{\"function\": \"minecraft:copy_components\"}]}]}]}"},
                    {"data/m/loot_table/blocks/b.json", "{\"pools\": [{\"entries\": [{\"type\": \"m:contents\"}]}]}"},
                    {"data/m/worldgen/noise/ore.json", "{}"}, {"data/m/enchantment/sharp.json", "{}"},
                    // Its structures: one of the game's types with all it is made of; one of a type of the mod's, and the set that is made of it alone; one whose template isn't there.
                    {"data/m/worldgen/structure/camp.json", "{\"type\": \"minecraft:jigsaw\", \"start_pool\": \"m:camp\"}"},
                    {"data/m/worldgen/structure_set/camp.json", "{\"structures\": [{\"structure\": \"m:camp\"}], \"placement\": {\"type\": \"minecraft:random_spread\"}}"},
                    {"data/m/worldgen/template_pool/camp.json", "{\"fallback\": \"minecraft:empty\", \"elements\": [{\"element\": {\"element_type\": \"minecraft:single_pool_element\", \"location\": \"m:camp/tent\", \"processors\": \"m:old\"}}]}"},
                    {"data/m/worldgen/processor_list/old.json", "{\"processors\": [{\"processor_type\": \"minecraft:rule\"}]}"}, {"data/m/structure/camp/tent.nbt", ""},
                    {"data/m/worldgen/structure/tower.json", "{\"type\": \"m:level_jigsaw\", \"start_pool\": \"m:camp\"}"},
                    {"data/m/worldgen/structure_set/tower.json", "{\"structures\": [{\"structure\": \"m:tower\"}]}"},
                    {"data/m/worldgen/template_pool/lost.json", "{\"elements\": [{\"element\": {\"element_type\": \"minecraft:single_pool_element\", \"location\": \"m:lost\"}}]}"},
                    // A registry of its own that a data pack fills, and what a reload listener of its reads.
                    {"data/m/m/wood/oak.json", "{}"}, {"data/m/rituals/rain.json", "{}"},
                    {"data/m/advancement/x.json", "{}"},
                    {"data/c/tags/item/ingots.json", "{}"},
                    {"data/m/horizon/block/cube.json", "{}"},
                    {"data/m/damage_type/rad.json", "{}"},
                    {"assets/m/lang/en_us.json", "{}"}};
            for (String[] one : made) {
                Path file = data.resolve(one[0]);
                Files.createDirectories(file.getParent());
                files.put(one[0], Files.writeString(file, one[1]));
            }
            SdkPack.Filtered kept = SdkPack.filter(files, Set.of("m"), Map.of("m:crushing", "m:crushing", "m:mek_data", "minecraft:crafting", "m:melting", "minecraft:smelting"));
            c.same("kept", Set.of("data/m/recipe/plain.json", "data/m/recipe/crush.json", "data/m/recipe/kit.json", "data/m/loot_table/blocks/a.json", "data/c/tags/item/ingots.json",
                    "data/m/horizon/block/cube.json", "data/m/damage_type/rad.json", "assets/m/lang/en_us.json", "data/m/worldgen/structure/camp.json", "data/m/worldgen/structure_set/camp.json",
                    "data/m/worldgen/template_pool/camp.json", "data/m/worldgen/processor_list/old.json", "data/m/structure/camp/tent.nbt", "data/m/m/wood/oak.json", "data/m/rituals/rain.json"), kept.kept().keySet());
            c.same("the serializers registered, each with its type", List.of(new SdkRust.Serializer("m:crushing", "m:crushing"), new SdkRust.Serializer("m:mek_data", "minecraft:crafting")), kept.serializers());
            c.same("left out, by why", Map.of(
                    "recipes of m:melting, whose type is minecraft:smelting: a kind of the mod's own for a type of the game's, not ported", List.of("data/m/recipe/melt.json"),
                    "recipes of m:unknown, whose recipe type the facts don't give", List.of("data/m/recipe/odd.json"),
                    "loot tables naming m:contents, which only the mod registers", List.of("data/m/loot_table/blocks/b.json"),
                    "data/<namespace>/worldgen/: its types are NeoForge's or the mod's, which nothing registers in Horizon yet", List.of("data/m/worldgen/noise/ore.json"),
                    "data/<namespace>/enchantment/: its types are NeoForge's or the mod's, which nothing registers in Horizon yet", List.of("data/m/enchantment/sharp.json"),
                    "structures naming m:level_jigsaw, which only the mod registers", List.of("data/m/worldgen/structure/tower.json"),
                    "sets of structures made of what is left out or isn't there (m:tower)", List.of("data/m/worldgen/structure_set/tower.json"),
                    "pools of structures made of what is left out or isn't there (m:lost)", List.of("data/m/worldgen/template_pool/lost.json"),
                    "advancements without criteria", List.of("data/m/advancement/x.json")),
                    kept.leftOut());
            String readme = SdkPack.readme("m", kept, List.of(), List.of());
            c.yes("README.md lists each left out, under why", readme.contains("- 1 file: recipes of m:unknown, whose recipe type the facts don't give.\n  - `data/m/recipe/odd.json`\n"));

            // The serializers' types from the facts: the game's left alone, one with two types not written.
            Path facts = Files.writeString(data.resolve("facts.json"), "{\"recipes\": {"
                    + "\"m:a\": {\"type\": \"m:crushing\", \"serializer\": \"m:crushing\"},"
                    + "\"m:b\": {\"type\": \"minecraft:crafting\", \"serializer\": \"m:mek_data\"},"
                    + "\"m:c\": {\"type\": \"minecraft:crafting\", \"serializer\": \"minecraft:crafting_shaped\"},"
                    + "\"m:d\": {\"type\": \"m:one\", \"serializer\": \"m:both\"}, \"m:e\": {\"type\": \"m:two\", \"serializer\": \"m:both\"}}}");
            SdkPack.writeRecipeTypes(data, facts);
            c.same("each serializer of the mod's, with its one type", Map.of("m:crushing", "m:crushing", "m:mek_data", "minecraft:crafting"), SdkPack.recipeTypes(data.resolve(SdkPack.RECIPES)));
            c.same("none without the file", Map.of(), SdkPack.recipeTypes(data.resolve("none.json")));
        } finally {
            Port.delete(data);
        }

        // The mod's creative tabs as NeoForge built them (the machines file): each item once, in order; its variants counted;
        // in the package, the items the content declares or vanilla's, the others named.
        Path tabsDir = Files.createTempDirectory("sdk-tabs");
        try {
            Map<String, Object> machines = Json.object(Json.parse("{\"creative_tabs\": {\"m:main\": {\"title_key\": \"itemGroup.m\", \"title\": \"Machines\", "
                    + "\"icon\": \"m:cube\", \"items\": [{\"id\": \"m:cube\"}, {\"id\": \"m:cube\", \"patched\": true}, {\"id\": \"m:odd\"}, {\"id\": \"minecraft:stick\"}]},"
                    + "\"x:other\": {\"title\": \"x.key\", \"title_key\": \"x.key\", \"icon\": \"x:a\", \"items\": [{\"id\": \"x:a\"}]}}}"));
            SdkPack.writeCreativeTabs(tabsDir, machines);
            String written = Files.readString(tabsDir.resolve(SdkPack.TABS));
            c.yes("each item once, in order, the variants counted", written.contains("\"items\": [\n        \"m:cube\",\n        \"m:odd\",\n        \"minecraft:stick\"\n      ],\n      \"variants\": 1"));
            c.yes("a title the server had as its key kept as the key", written.contains("\"title\": \"x.key\""));
            List<SdkPack.Tab> made = SdkPack.creativeTabs(tabsDir.resolve(SdkPack.TABS), Set.of("m"), Set.of("m:cube"));
            c.same("only the package's own tabs", 1, made.size());
            c.same("its file", "data/m/horizon/creative_tab/main.json", made.get(0).file());
            c.yes("its title, icon and known items", made.get(0).text().contains("\"title\": \"Machines\"") && made.get(0).text().contains("\"icon\": \"m:cube\"")
                    && made.get(0).text().contains("\"m:cube\",\n    \"minecraft:stick\""));
            c.same("the item the content doesn't declare named", List.of("m:odd"), made.get(0).leftOut());
            c.same("no tabs without the file", List.of(), SdkPack.creativeTabs(tabsDir.resolve("none.json"), Set.of("m"), Set.of()));

            // With each entry's saved stack (a dump of 2026-12-05 or later): the package's file lists no item, its hook the
            // known items' stacks in order, the variant with its components too.
            Map<String, Object> saved = Json.object(Json.parse("{\"creative_tabs\": {\"m:main\": {\"title\": \"Machines\", \"icon\": \"m:cube\", \"items\": ["
                    + "{\"id\": \"m:cube\", \"snbt\": \"{count:1,id:\\\"m:cube\\\"}\"}, "
                    + "{\"id\": \"m:cube\", \"patched\": true, \"snbt\": \"{components:{e:[L;5L]},count:1,id:\\\"m:cube\\\"}\"}, "
                    + "{\"id\": \"m:odd\", \"snbt\": \"{count:1,id:\\\"m:odd\\\"}\"}]}}}"));
            Path savedDir = Files.createDirectories(tabsDir.resolve("saved"));
            SdkPack.writeCreativeTabs(savedDir, saved);
            List<SdkPack.Tab> hooked = SdkPack.creativeTabs(savedDir.resolve(SdkPack.TABS), Set.of("m"), Set.of("m:cube"));
            c.same("the tab's id, for its hook", "m:main", hooked.get(0).id());
            c.same("its known items' stacks, in order, the variant too", List.of("{count:1,id:\"m:cube\"}", "{components:{e:[L;5L]},count:1,id:\"m:cube\"}"),
                    hooked.get(0).stacks());
            c.yes("its file lists no item", hooked.get(0).text().contains("\"items\": []"));
            c.same("no variant left out", 0, hooked.get(0).variants());
            c.same("the unknown item named", List.of("m:odd"), hooked.get(0).leftOut());
            c.same("a tab of ids has no hook", null, made.get(0).id());
            String withTabs = SdkRust.types(List.of(), List.of(), List.of(), List.of(), hooked, List.of("m:energy"), List.of("m:cube"));
            c.yes("the stacks in types.rs", withTabs.contains("pub const TAB_STACKS: &[(&str, &[&str])] = &[\n    (\"m:main\", &[\n        \"{count:1,id:\\\"m:cube\\\"}\",\n"));
            c.yes("the component types in types.rs", withTabs.contains("pub const COMPONENT_TYPES: &[&str] = &[\n    \"m:energy\",\n];"));
            c.yes("the placed items in types.rs", withTabs.contains("pub const PLACED_ITEMS: &[&str] = &[\n    \"m:cube\",\n];"));
            c.yes("no item looks without them", withTabs.contains("pub const BAR_ITEMS: &[&str] = &[\n];") && withTabs.contains("pub const TOOLTIP_ITEMS: &[&str] = &[\n];"));
            String typesWithLooks = SdkRust.types(List.of(), List.of(), List.of(), List.of(), hooked, List.of(), List.of(), new SdkPack.ItemLooks(List.of("m:cube"), List.of("m:cube", "m:tool")));
            c.yes("the items with their own bar and tooltip in types.rs", typesWithLooks.contains("pub const BAR_ITEMS: &[&str] = &[\n    \"m:cube\",\n];")
                    && typesWithLooks.contains("pub const TOOLTIP_ITEMS: &[&str] = &[\n    \"m:cube\",\n    \"m:tool\",\n];"));
            String typesWithUses = SdkRust.types(List.of(), List.of(), List.of(), List.of(), hooked, List.of(), List.of(), new SdkPack.ItemLooks(List.of(), List.of(), Map.of("m:wrench", 9)));
            c.yes("the items whose code says what using them does, by which ways, in types.rs", typesWithUses.contains("pub const USED_ITEMS: &[(&str, u32)] = &[\n    (\"m:wrench\", 9),\n];")
                    && typesWithLooks.contains("pub const USED_ITEMS: &[(&str, u32)] = &[\n];"));
            c.yes("no transmitters without them", typesWithLooks.contains("pub const TRANSMITTERS: &[(&str, &str, bool, &str)] = &[\n];"));
            String typesWithTransmitters = SdkRust.types(List.of(), List.of(), List.of(), List.of(), hooked, List.of(), List.of(), SdkPack.ItemLooks.NONE,
                    List.of(new Models.Transmitter("m:pipe", "m:horizon_port/block/pipe/basic", false, "m:horizon_port/g"), new Models.Transmitter("mekanism:diversion_transporter", "mekanism:horizon_port/d", true, null)));
            c.yes("each transmitter with its pieces' folder, whether it is the diversion transporter, and its glass'",
                    typesWithTransmitters.contains("pub const TRANSMITTERS: &[(&str, &str, bool, &str)] = &[\n    (\"m:pipe\", \"m:horizon_port/block/pipe/basic\", false, \"m:horizon_port/g\"),\n"
                            + "    (\"mekanism:diversion_transporter\", \"mekanism:horizon_port/d\", true, \"\"),\n];"));
            c.yes("no block drawn as a model layer without them", typesWithTransmitters.contains("pub const LAYERED: &[(&str, &str, &str, &[&str])] = &[\n];"));
            String typesWithLayers = SdkRust.types(List.of(), List.of(), List.of(), List.of(), hooked, List.of(), List.of(), SdkPack.ItemLooks.NONE, List.of(), Models.LAYERED);
            c.yes("each block drawn as a model layer, with its layer, texture and parts", typesWithLayers.contains("pub const LAYERED: &[(&str, &str, &str, &[&str])] = &[\n"
                    + "    (\"mekanism:personal_chest\", \"minecraft:chest#main\", \"mekanism:block/models/personal_chest\", &[\"lid\", \"lock\", \"bottom\"]),\n];"));

            // The items whose class, or one of the jar's above it, declares their own bar or tooltip lines, not abstract.
            Map<String, ClassData> standIns = Library.classes();
            c.yes("a class declaring the method", SdkPack.declares(standIns, "net/minecraft/world/item/Item", "isBarVisible", SdkPack.BAR));
            c.yes("one above it declaring it", SdkPack.declares(standIns, "net/minecraft/world/item/BlockItem", "isBarVisible", SdkPack.BAR));
            c.yes("not an abstract one", !SdkPack.declares(standIns, "java/util/AbstractList", "get", "(I)Ljava/lang/Object;")
                    && SdkPack.declares(standIns, "java/util/ArrayList", "get", "(I)Ljava/lang/Object;"));
            c.yes("nor a class that isn't there", !SdkPack.declares(standIns, "m/Nowhere", "isBarVisible", SdkPack.BAR));
            Path lookFacts = Files.writeString(savedDir.resolve("look-facts.json"), "{\"items\": {\"m:block\": {\"class\": \"net.minecraft.world.item.BlockItem\"}, "
                    + "\"m:plain\": {\"class\": \"java.lang.Object\"}, \"minecraft:stick\": {\"class\": \"net.minecraft.world.item.Item\"}, \"m:nameless\": {}}}");
            SdkPack.writeItemLooks(savedDir, lookFacts, standIns, savedDir);
            SdkPack.ItemLooks itemLooks = SdkPack.itemLooks(savedDir.resolve(SdkPack.ITEM_LOOKS), Set.of("m:block", "m:plain"));
            // Item's own but NeoForge's: useOn, use; how long, how, its ticks, let go, its end; carried, hit, dug with, on a living thing, after a hit; how fast it digs, what it harvests.
            int own = 1 | 2 | 16 | 32 | 64 | 128 | 256 | 512 | 1024 | 2048 | 4096 | 16384 | 1 << 16 | 1 << 24;
            c.same("which ways of using it their code says, by their bits", Map.of("m:block", own), itemLooks.uses());
            // A bow's: what the stand-in of the game's class does of it, which no template of Horizon's gives a mod's (seen in the game: it wasn't drawn at all, 2026-12-25).
            ClassData bow = ClassData.parse(empty("m/Bow", "net/minecraft/world/item/BowItem"));
            SdkPack.writeItemLooks(savedDir, Files.writeString(savedDir.resolve("bow-facts.json"), "{\"items\": {\"m:bow\": {\"class\": \"m.Bow\"}}}"), Map.of("m/Bow", bow), savedDir);
            c.same("a bow used, for how long, how, and let go", Map.of("m:bow", 2 | 16 | 32 | 128), SdkPack.itemLooks(savedDir.resolve(SdkPack.ITEM_LOOKS), Set.of("m:bow")).uses());
            // What its blocks do, by the template the content declares them on: a crop on a crop does nothing more, on a plain block all that its stand-in does.
            Files.createDirectories(savedDir.resolve("data/m/horizon/block"));
            Files.writeString(savedDir.resolve("data/m/horizon/block/flax.json"), "{\"template\": \"minecraft:dirt\"}");
            Files.writeString(savedDir.resolve("data/m/horizon/block/corn.json"), "{\"template\": \"minecraft:wheat\"}");
            String crop = "[\"net.minecraft.world.level.block.CropBlock\", \"net.minecraft.world.level.block.BushBlock\", \"" + Declarations.BLOCK + "\"]";
            Path blockFacts = Files.writeString(savedDir.resolve("block-facts.json"), "{\"blocks\": {\"m:flax\": {\"class\": " + crop + "}, \"m:corn\": {\"class\": " + crop + "}, \"minecraft:wheat\": {\"class\": " + crop
                    + "}, \"minecraft:dirt\": {\"class\": [\"" + Declarations.BLOCK + "\"]}}}");
            SdkPack.writeItemLooks(savedDir, blockFacts, Map.of(), savedDir);
            Map<String, Integer> does = SdkPack.itemLooks(savedDir.resolve(SdkPack.ITEM_LOOKS), Set.of()).does();
            c.same("what a block does that its template doesn't", Map.of("m:flax", 1 << 1 | 1 << 3 | 1 << 8 | 1 << 10 | 1 << 15), does);
            c.yes("in the types' table", SdkRust.types(List.of(), List.of(), List.of(), List.of(), hooked, List.of(), List.of(), new SdkPack.ItemLooks(List.of(), List.of(), Map.of(), Map.of(), List.of(), does), List.of(),
                    List.of()).contains("pub const DOES: &[(&str, u32)] = &[\n    (\"m:flax\", 34058),\n];"));
            c.same("the mod's items with their own bar", List.of("m:block"), itemLooks.bars());
            c.same("and with their own tooltip lines", List.of("m:block"), itemLooks.tooltips());
            c.same("only those the content declares", List.of(), SdkPack.itemLooks(savedDir.resolve(SdkPack.ITEM_LOOKS), Set.of()).bars());
            c.same("none without the file", SdkPack.ItemLooks.NONE, SdkPack.itemLooks(savedDir.resolve("none.json"), Set.of("m:block")));

            // The mod's data component types (the machines file's game_ids), of its namespaces.
            SdkPack.writeComponentTypes(savedDir, Json.object(Json.parse("{\"namespaces\": [\"m\"], \"game_ids\": {\"component\": \"m:energy,minecraft:damage,m:config,x:other\"}}")));
            c.same("the mod's component types, sorted", List.of("m:config", "m:energy"), SdkPack.componentTypes(savedDir.resolve(SdkPack.COMPONENTS), Set.of("m")));
            c.same("no component types without the file", List.of(), SdkPack.componentTypes(savedDir.resolve("none.json"), Set.of("m")));

            // Its blocks' items (the facts), and the items of the blocks whose type ticks here that the content declares.
            Path facts = Files.writeString(savedDir.resolve("facts.json"), "{\"blocks\": {\"m:cube\": {\"item\": \"m:cube\"}, \"m:bounding\": {\"item\": \"minecraft:air\"}, "
                    + "\"minecraft:stone\": {\"item\": \"minecraft:stone\"}, \"m:pipe\": {\"item\": \"m:pipe_item\"}}}");
            SdkPack.writeBlockItems(savedDir, facts);
            Map<String, String> blockItems = SdkPack.blockItems(savedDir.resolve(SdkPack.BLOCK_ITEMS));
            c.same("the mod's blocks' items, air's none", Map.of("m:cube", "m:cube", "m:pipe", "m:pipe_item"), blockItems);
            c.same("the items of ticking types' blocks the content declares", List.of("m:cube"), SdkPack.placedItems(List.of(new SdkRust.Type("m:cube", List.of("m:cube", "m:pipe"), List.of("m:cube")),
                    new SdkRust.Type("m:idle", List.of("m:pipe"), List.of())), blockItems, Set.of("m:cube")));

            // The items the content declares: its items, and its blocks but those whose `item` is false.
            Map<String, Path> declaring = new TreeMap<>();
            for (String[] one : new String[][] {{"data/m/horizon/item/tool.json", "{}"}, {"data/m/horizon/block/cube.json", "{\"template\": \"minecraft:stone\"}"},
                    {"data/m/horizon/block/bounding.json", "{\"item\": false}"}, {"data/m/recipe/x.json", "{}"}}) {
                Path file = tabsDir.resolve(one[0]);
                Files.createDirectories(file.getParent());
                declaring.put(one[0], Files.writeString(file, one[1]));
            }
            c.same("items declared", Set.of("m:tool", "m:cube"), SdkPack.knownItems(declaring));

            // A model drawn through Mekanism's energy cube loader: its frame as elements, the loader gone; each side's LEDs and port, lit and
            // not, a model of their own, which its block entity draws as its sides are set.
            Map<String, Path> assets = new TreeMap<>();
            String[][] files = {
                    {"assets/m/models/block/cube/base.json", "{\"parent\": \"block/block\", \"loader\": \"mekanism:energy_cube\", \"textures\": {\"1\": \"m:block/x\"}, "
                            + "\"frame\": [{\"from\": [0, 0, 0], \"to\": [1, 1, 1]}], \"topLEDs\": [{\"from\": [2, 2, 2], \"to\": [3, 3, 3]}], "
                            + "\"topPort\": [{\"from\": [4, 4, 4], \"to\": [5, 5, 5]}], \"bottomLEDs\": [], \"frontLEDs\": [], \"backLEDs\": [], \"rightLEDs\": [], \"leftLEDs\": []}"},
                    {"assets/m/models/block/cube/basic.json", "{\"parent\": \"m:block/cube/base\", \"textures\": {\"corner\": \"m:block/c\"}}"},
                    {"assets/m/blockstates/basic_cube.json", "{\"variants\": {\"facing=north\": {\"model\": \"m:block/cube/basic\"}, \"facing=up\": {\"model\": \"m:block/cube/basic\", \"x\": -90}}}"},
                    {"assets/m/models/item/basic_cube.json", "{\"parent\": \"builtin/entity\", \"display\": {\"gui\": {\"scale\": [0.6, 0.6, 0.6]}}}"},
                    {"assets/m/models/item/tank.json", "{\"parent\": \"builtin/entity\"}"},
                    {"assets/m/models/block/pipe.json", "{\"parent\": \"block/block\", \"loader\": \"mekanism:transmitter\", \"model\": \"m:models/block/pipe.obj\", "
                            + "\"flip_v\": true, \"glass\": {\"model\": \"m:models/block/pipe.obj\"}, \"textures\": {\"particle\": \"#center_down\", \"center_up\": \"#center_down\"}}"},
                    {"assets/m/models/block/pipe/basic.json", "{\"parent\": \"m:block/pipe\", \"textures\": {\"side\": \"m:block/s\", \"center_down\": \"m:block/c\", \"side_opaque\": \"m:block/so\", \"center_opaque\": \"m:block/co\"}}"},
                    {"assets/m/blockstates/basic_pipe.json", "{\"variants\": {\"\": {\"model\": \"m:block/pipe/basic\"}}}"},
                    {"assets/m/blockstates/turned_pipe.json", "{\"variants\": {\"\": {\"model\": \"m:block/pipe/basic\", \"y\": 90}}}"},
                    {"assets/mekanism/blockstates/diversion_transporter.json", "{\"variants\": {\"\": {\"model\": \"m:block/pipe/basic\"}}}"},
                    {"assets/m/models/item/basic_pipe.json", "{\"parent\": \"m:block/pipe/basic\"}"},
                    {"assets/m/models/block/adapter.json", "{\"loader\": \"mekanism:data_based\", \"no_data\": \"m:block/adapter_unlit\", \"emitting\": \"m:block/adapter_lit\"}"},
                    {"assets/mekanism/blockstates/personal_chest.json", "{\"variants\": {\"facing=north\": {\"model\": \"mekanism:block/nothing\"}}}"},
                    {"assets/mekanism/textures/block/models/personal_chest.png", "not read"}};
            for (String[] one : files) {
                Path file = tabsDir.resolve(one[0]);
                Files.createDirectories(file.getParent());
                assets.put(one[0], Files.writeString(file, one[1]));
            }
            Models.Rewritten rewritten = Models.rewrite(assets, java.util.Set.of());
            Set<String> cubeFiles = Set.of("assets/m/models/block/cube/base.json");
            c.yes("the cube's base rewritten", rewritten.files().keySet().containsAll(cubeFiles));
            c.same("its sides' pieces, four each", 24L, rewritten.files().keySet().stream().filter(n -> n.startsWith("assets/m/models/horizon_port/block/cube/basic/")).count());
            c.same("besides, the transmitter's model, its two blockstates drawn by their block entity and its pieces, nothing else",
                    Set.of("assets/m/models/block/pipe.json", "assets/m/blockstates/basic_pipe.json", "assets/mekanism/blockstates/diversion_transporter.json",
                            "assets/m/models/block/adapter.json"),
                    rewritten.files().keySet().stream().filter(n -> !cubeFiles.contains(n) && !n.startsWith("assets/m/models/horizon_port/")).collect(java.util.stream.Collectors.toSet()));
            String base = new String(rewritten.files().get("assets/m/models/block/cube/base.json"));
            c.yes("its frame as elements", base.contains("\"elements\": [\n    {\n      \"from\": [\n        0,"));
            c.yes("not its LEDs nor its port, nor the loader and the groups", !base.contains("\"from\": [\n        2,") && !base.contains("\"from\": [\n        4,") && !base.contains("loader") && !base.contains("topPort")
                    && !base.contains("frame"));
            String leds = new String(rewritten.files().get("assets/m/models/horizon_port/block/cube/basic/top_leds.json"));
            c.yes("its top's LEDs over the block's own model, for its textures", leds.contains("\"parent\": \"m:block/cube/basic\"") && leds.contains("\"from\": [\n        2,"));
            c.yes("and its port", new String(rewritten.files().get("assets/m/models/horizon_port/block/cube/basic/top_port.json")).contains("\"from\": [\n        4,"));
            c.yes("its textures kept", base.contains("\"1\": \"m:block/x\""));
            // A transmitter: its model the OBJ through NeoForge's loader, cut out, showing the centre; each piece a model of its own.
            String pipe = new String(rewritten.files().get("assets/m/models/block/pipe.json"));
            c.yes("the transmitter's model read by NeoForge's obj loader, its OBJ and textures kept, its glass dropped",
                    pipe.contains("\"loader\": \"neoforge:obj\"") && pipe.contains("\"model\": \"m:models/block/pipe.obj\"") && pipe.contains("\"flip_v\": true")
                    && pipe.contains("\"center_up\": \"#center_down\"") && !pipe.contains("glass") && pipe.contains("\"render_type\": \"minecraft:cutout\""));
            c.yes("showing the six centre faces alone, every object named",
                    pipe.contains("\"downNORMAL\": false,\n    \"downPUSH\": false,\n    \"downPULL\": false,\n    \"downNONE\": true,") && pipe.contains("\"eastNONE\": true\n"));
            Set<String> pieces = rewritten.files().keySet().stream().filter(n -> n.startsWith("assets/m/models/horizon_port/block/pipe/basic/")).collect(java.util.stream.Collectors.toSet());
            c.same("24 pieces and six straight run's faces, twice (what nothing shows through), and an empty model", 61, pieces.size());
            String opaque = new String(rewritten.files().get("assets/m/models/horizon_port/block/pipe/basic/opaque/west_none_side.json"));
            c.yes("the second time with the model's opaque textures", opaque.contains("\"center_west\": \"#side_opaque\"") && opaque.contains("\"center_up\": \"#center_opaque\"") && opaque.contains("\"side\": \"#side_opaque\""));
            c.yes("each a path Horizon takes", pieces.stream().allMatch(n -> SdkPack.pathProblem(n) == null));
            String north = new String(rewritten.files().get("assets/m/models/horizon_port/block/pipe/basic/north_push.json"));
            c.yes("a piece shows its object alone", north.contains("\"parent\": \"m:block/pipe/basic\"") && north.contains("\"northPUSH\": true")
                    && north.contains("\"northNONE\": false") && !north.contains("textures"));
            String straight = new String(rewritten.files().get("assets/m/models/horizon_port/block/pipe/basic/west_none_side.json"));
            c.yes("a straight run's face shows the centre face with the texture #side", straight.contains("\"center_west\": \"#side\"") && straight.contains("\"westNONE\": true")
                    && straight.contains("\"westNORMAL\": false"));
            String empty = new String(rewritten.files().get("assets/m/models/horizon_port/block/pipe/basic/empty.json"));
            c.yes("the empty model shows nothing", empty.contains("\"parent\": \"m:block/pipe/basic\"") && !empty.contains("true"));
            String state = new String(rewritten.files().get("assets/m/blockstates/basic_pipe.json"));
            c.yes("the block names the empty model", state.contains("\"model\": \"m:horizon_port/block/pipe/basic/empty\""));
            c.same("the blocks drawn by their block entity, the diversion transporter's model data said, a turned one not",
                    List.of(new Models.Transmitter("m:basic_pipe", "m:horizon_port/block/pipe/basic", false, "m:horizon_port/block/pipe/glass"),
                            new Models.Transmitter("mekanism:diversion_transporter", "m:horizon_port/block/pipe/basic", true, "m:horizon_port/block/pipe/glass")), rewritten.transmitters());
            String glass = new String(rewritten.files().get("assets/m/models/horizon_port/block/pipe/glass/west_none_side.json"));
            c.yes("a painted one's glass, the same objects with its own materials, translucent", glass.contains("\"loader\": \"neoforge:obj\"") && glass.contains("\"minecraft:translucent\"")
                    && glass.contains("\"westNONE\": true") && glass.contains("\"center_glass_west\": \"#side_glass\"") && !glass.contains("parent"));
            c.yes("the turned one said", rewritten.notes().stream().anyMatch(n -> n.contains("drawn as the model without data (m:turned_pipe)")));
            c.same("a data-based model written as the one drawn without data", "{\n  \"parent\": \"m:block/adapter_unlit\"\n}",
                    new String(rewritten.files().get("assets/m/models/block/adapter.json")).strip());
            c.same("the personal chest drawn as its renderer draws the chest layer", Models.LAYERED, rewritten.layered());
            c.same("what was done, said", 6, rewritten.notes().size());
            Files.delete(assets.remove("assets/mekanism/textures/block/models/personal_chest.png"));
            c.same("not without its texture", List.of(), Models.rewrite(assets, java.util.Set.of()).layered());
        } finally {
            Port.delete(tabsDir);
        }

        // The crate: the SDK as the launcher wants it named, a version Cargo takes.
        String cargo = SdkPack.cargo("m", "10.7.19");
        c.yes("the SDK's dependency", cargo.contains("\nhorizon-mod-api = { path = \".horizon/sdk/api/crates/horizon-mod-api\" }\n"));
        c.yes("its name and edition", cargo.contains("name = \"m\"\nversion = \"10.7.19\"\nedition = \"2024\""));
        c.yes("a version Cargo wouldn't take replaced", SdkPack.cargo("m", "1.21.1-10.7").contains("version = \"0.0.0\""));

        System.exit(c.done());
    }

    /** A class file of that name with nothing in it. */
    private static byte[] empty(String name, String above) throws java.io.IOException {
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        try (java.io.DataOutputStream out = new java.io.DataOutputStream(bytes)) {
            out.writeInt(0xCAFEBABE);
            out.writeInt(65);
            out.writeShort(5);
            for (int i = 0; i < 2; i++) {
                out.writeByte(1);
                out.writeUTF(i == 0 ? name : above);
                out.writeByte(7);
                out.writeShort(i * 2 + 1);
            }
            for (int number : new int[] {0x21, 2, 4, 0, 0, 0, 0}) out.writeShort(number);
        }
        return bytes.toByteArray();
    }
}
