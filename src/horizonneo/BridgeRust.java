package horizonneo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Horizon's side of the bridge (CLAUDE.md "Step (d)", decision 4): the Rust module a bundle's block-entity tick calls.
 * It keeps the mod's translated object for each position (made by the block's newBlockEntity, loaded from Horizon's
 * saved compound, given its ticker once), ticks it, and writes what the mod saves back into the compound. The object
 * is made again from the compound whenever the compound isn't the one this module last wrote (the world was
 * reloaded, another block took the place, something else changed it): Horizon's save stays the truth.
 *
 * Everything Java goes through HorizonBridge's functions in the translation (`functions` names them), one value at a
 * time; the NBT types are Horizon's: `horizon_world::nbt` in the game's crate (the retired mixin format), `mod_api`'s
 * in an SDK package's crate (SDK_NBT).
 */
final class BridgeRust {
    private BridgeRust() {}

    static final String BRIDGE = "net/minecraft/world/level/block/entity/HorizonBridge";

    /** HorizonBridge's methods the module calls, by name and descriptor. */
    static final List<String[]> NEEDED = List.of(
            new String[] {"bus", "()Lnet/neoforged/bus/api/IEventBus;"},
            new String[] {"container", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lnet/neoforged/bus/api/IEventBus;)Lnet/neoforged/fml/ModContainer;"},
            new String[] {"known", "(Ljava/lang/String;Ljava/lang/String;)V"},
            new String[] {"capabilities", "(Lnet/neoforged/bus/api/IEventBus;Z)V"},
            new String[] {"serverTick", "(ZZ)V"},
            new String[] {"levelTick", "(Z)V"},
            new String[] {"turnEnded", "()V"},
            new String[] {"serverStarted", "(Lnet/minecraft/nbt/CompoundTag;)V"},
            new String[] {"serverStopping", "()V"},
            new String[] {"serverStopped", "()V"},
            new String[] {"savedData", "()Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"told", "()Z"},
            new String[] {"dataLoaded", "(Z)V"},
            new String[] {"side", "(I)I"},
            new String[] {"configCount", "()I"},
            new String[] {"configKind", "(I)Ljava/lang/String;"},
            new String[] {"configFile", "(I)Ljava/lang/String;"},
            new String[] {"configText", "(I)Ljava/lang/String;"},
            new String[] {"configLoad", "(Ljava/lang/String;Ljava/lang/String;Z)Z"},
            new String[] {"make", "(Ljava/lang/String;IIILnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/world/level/block/entity/BlockEntity;"},
            new String[] {"onLoad", "(Lnet/minecraft/world/level/block/entity/BlockEntity;)V"},
            new String[] {"keep", "(Lnet/minecraft/world/level/block/entity/BlockEntity;)V"},
            new String[] {"forget", "(III)V"},
            new String[] {"placedBy", "(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/nbt/CompoundTag;ZJJLjava/lang/String;)V"},
            new String[] {"besideChanged", "(IIILjava/lang/String;IIIZ)V"},
            new String[] {"removed", "(IIIZ)V"},
            new String[] {"unloaded", "(III)V"},
            new String[] {"packed", "(Lnet/minecraft/world/level/block/entity/BlockEntity;Ljava/lang/String;Ljava/lang/String;)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"applyStack", "(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/nbt/CompoundTag;)V"},
            new String[] {"ticker", "(Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;"},
            new String[] {"tickWith", "(Lnet/minecraft/world/level/block/entity/BlockEntityTicker;Lnet/minecraft/world/level/block/entity/BlockEntity;)V"},
            new String[] {"save", "(Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"slots", "(Lnet/minecraft/world/level/block/entity/BlockEntity;)I"},
            new String[] {"slotItem", "(Lnet/minecraft/world/level/block/entity/BlockEntity;I)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"setSlotItem", "(Lnet/minecraft/world/level/block/entity/BlockEntity;ILnet/minecraft/nbt/CompoundTag;)Z"},
            new String[] {"slotsSeen", "(I)[Lnet/minecraft/world/item/ItemStack;"},
            new String[] {"craftingRead", "(Ljava/lang/String;Ljava/lang/String;)V"},
            new String[] {"craft", "(Ljava/lang/String;Ljava/lang/String;IILnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"joined", "(JJLjava/lang/String;)V"},
            new String[] {"cloned", "(JJZ)V"},
            new String[] {"slotChanged", "(Lnet/minecraft/world/level/block/entity/BlockEntity;[Lnet/minecraft/world/item/ItemStack;ILnet/minecraft/nbt/CompoundTag;Lnet/minecraft/nbt/CompoundTag;)V"},
            new String[] {"slotsBack", "(Lnet/minecraft/world/level/block/entity/BlockEntity;[Lnet/minecraft/world/item/ItemStack;)V"},
            new String[] {"changedSlot", "(Lnet/minecraft/world/level/block/entity/BlockEntity;[Lnet/minecraft/world/item/ItemStack;I)I"},
            new String[] {"sawSlot", "(Lnet/minecraft/world/level/block/entity/BlockEntity;[Lnet/minecraft/world/item/ItemStack;I)V"},
            new String[] {"compound", "()Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"put", "(Lnet/minecraft/nbt/CompoundTag;Ljava/lang/String;Lnet/minecraft/nbt/Tag;)V"},
            new String[] {"byteTag", "(I)Lnet/minecraft/nbt/Tag;"},
            new String[] {"shortTag", "(I)Lnet/minecraft/nbt/Tag;"},
            new String[] {"intTag", "(I)Lnet/minecraft/nbt/Tag;"},
            new String[] {"longTag", "(J)Lnet/minecraft/nbt/Tag;"},
            new String[] {"floatTag", "(F)Lnet/minecraft/nbt/Tag;"},
            new String[] {"doubleTag", "(D)Lnet/minecraft/nbt/Tag;"},
            new String[] {"stringTag", "(Ljava/lang/String;)Lnet/minecraft/nbt/Tag;"},
            new String[] {"list", "()Lnet/minecraft/nbt/ListTag;"},
            new String[] {"add", "(Lnet/minecraft/nbt/ListTag;Lnet/minecraft/nbt/Tag;)Z"},
            new String[] {"bytes", "(I)[B"},
            new String[] {"setByte", "([BII)V"},
            new String[] {"byteArray", "([B)Lnet/minecraft/nbt/Tag;"},
            new String[] {"ints", "(I)[I"},
            new String[] {"setInt", "([III)V"},
            new String[] {"intArray", "([I)Lnet/minecraft/nbt/Tag;"},
            new String[] {"longs", "(I)[J"},
            new String[] {"setLong", "([JIJ)V"},
            new String[] {"longArray", "([J)Lnet/minecraft/nbt/Tag;"},
            new String[] {"kind", "(Lnet/minecraft/nbt/Tag;)I"},
            new String[] {"asInt", "(Lnet/minecraft/nbt/Tag;)I"},
            new String[] {"asLong", "(Lnet/minecraft/nbt/Tag;)J"},
            new String[] {"asFloat", "(Lnet/minecraft/nbt/Tag;)F"},
            new String[] {"asDouble", "(Lnet/minecraft/nbt/Tag;)D"},
            new String[] {"text", "(Lnet/minecraft/nbt/Tag;)Ljava/lang/String;"},
            new String[] {"size", "(Lnet/minecraft/nbt/Tag;)I"},
            new String[] {"keyAt", "(Lnet/minecraft/nbt/CompoundTag;I)Ljava/lang/String;"},
            new String[] {"get", "(Lnet/minecraft/nbt/CompoundTag;Ljava/lang/String;)Lnet/minecraft/nbt/Tag;"},
            new String[] {"at", "(Lnet/minecraft/nbt/Tag;I)Lnet/minecraft/nbt/Tag;"});

    /** The glue for Mekanism's own API (HorizonMekanism, Library.GLUE): in Mekanism's translation alone. */
    static final String MEKANISM = "net/minecraft/world/level/block/entity/HorizonMekanism";

    /** HorizonMekanism's methods the module calls when the translation has them, by the placeholder each fills. */
    static final List<String[]> GLUE = List.of(
            new String[] {"glueSlotTakes", "slotTakes", "(Lnet/minecraft/world/level/block/entity/BlockEntity;ILnet/minecraft/nbt/CompoundTag;)I"},
            new String[] {"glueEnergy", "energy", "(Lnet/minecraft/world/level/block/entity/BlockEntity;)J"},
            new String[] {"glueMaxEnergy", "maxEnergy", "(Lnet/minecraft/world/level/block/entity/BlockEntity;)J"});

    /**
     * HorizonMekanism's method for the text its energy gauge shows, called when the translation has it, apart from the
     * rest of the glue: without it, the gauge shows no text and the rest is as it was.
     */
    static final String[] GLUE_TEXT = {"glueEnergyText", "energyText", "(JJ)Ljava/lang/String;"};

    /** HorizonMekanism's method for how its fluids look, asked before a frame of its screens when the translation has it. */
    static final String[] GLUE_FLUIDS = {"glueFluidLooks", "fluidLooks", "()V"};

    /**
     * HorizonBridge's methods for the mod's items' looks, called when the translation has them, by the placeholder each
     * fills: without one, the module gives none of what it answers.
     */
    static final List<String[]> LOOKS = List.of(
            new String[] {"itemBar", "(Lnet/minecraft/nbt/CompoundTag;)J"},
            new String[] {"itemTooltip", "(Lnet/minecraft/nbt/CompoundTag;)Ljava/lang/String;"});

    /**
     * HorizonBridge's methods for the mod's own screens and for a machine used, called when the translation has them all, by the
     * placeholder each fills: without them, Horizon opens the machine's menu itself and draws the screen the tool lays out.
     */
    static final List<String[]> SCREENS = List.of(
            new String[] {"used", "(Lnet/minecraft/world/level/block/entity/BlockEntity;JJLjava/lang/String;ILnet/minecraft/nbt/CompoundTag;Lnet/minecraft/nbt/CompoundTag;DDDI)I"},
            new String[] {"menuClosed", "(JJ)V"},
            new String[] {"menuClicked", "(JJILnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"screenSize", "(JJ)I"},
            new String[] {"screenFrame", "(JJIIIIFIILnet/minecraft/nbt/CompoundTag;)Z"},
            new String[] {"screenInput", "(IDDIIDDI)Z"},
            new String[] {"screenWantsClosing", "()Z"},
            new String[] {"screenClosed", "()V"});

    /** HorizonBridge's method for an item used, on a block or in the air, called when the translation has it and SCREENS: without it, Horizon's own goes on. */
    static final List<String[]> USES = List.of(new String[][] {
            {"usedItem", "(ILnet/minecraft/nbt/CompoundTag;IIIDDDIZ)Lnet/minecraft/nbt/CompoundTag;"}});

    /**
     * The function each needed method is in the translation, and each of the glue's it has; null (with `missing`
     * filled) when a needed one isn't translated.
     */
    static Map<String, String> functions(JarRust.Result translation, List<String> missing) {
        Map<String, String> out = new TreeMap<>();
        if (!translation.rust().contains("pub fn jexport_mod(")) missing.add("the mod's own object (its one @Mod class, whose constructor is translated)");
        for (String[] m : NEEDED) {
            String f = translation.functions().get(new JarRust.Id(BRIDGE, m[0], m[1]));
            if (f == null) missing.add("HorizonBridge." + m[0]);
            else out.put(m[0], f);
        }
        for (String[] g : GLUE) {
            String f = translation.functions().get(new JarRust.Id(MEKANISM, g[1], g[2]));
            if (f != null) out.put(g[0], f);
        }
        for (String[] g : List.of(GLUE_TEXT, GLUE_FLUIDS)) {
            String found = translation.functions().get(new JarRust.Id(MEKANISM, g[1], g[2]));
            if (found != null) out.put(g[0], found);
        }
        for (List<String[]> optional : List.of(LOOKS, SCREENS, USES)) {
            for (String[] l : optional) {
                String f = translation.functions().get(new JarRust.Id(BRIDGE, l[0], l[1]));
                if (f != null) out.put(l[0], f);
            }
        }
        return missing.isEmpty() ? out : null;
    }

    /**
     * What the module asks of the mod's own API: a slot's rule as the mod's menu has it, and an energy container's
     * energy, through HorizonMekanism when the translation has all of those functions (`f`), else none answers; and its
     * energy gauge's text, through HorizonMekanism.energyText when the translation has it, else none.
     */
    static String glue(Map<String, String> f) {
        String text = f.containsKey(GLUE_TEXT[0]) ? """
                /// The text the mod's energy gauge shows while the cursor is over it, for `energy` of `max` (Mekanism's
                /// GuiEnergyGauge, through HorizonMekanism.energyText), in the language of whoever asked for it: None when
                /// the Java gives no text.
                fn energy_text_of(energy: i64, max: i64) -> j::JR<Option<String>> {
                    let text = {glueEnergyText}(energy, max)?;
                    Ok(j::jbridge_units(&text).map(|u| String::from_utf16_lossy(&u)))
                }""" : """
                /// An energy gauge's text: none known (the translation has no glue for the mod's own GUI's text).
                fn energy_text_of(energy: i64, max: i64) -> j::JR<Option<String>> {
                    let _ = (energy, max);
                    Ok(None)
                }""";
        return api(f) + "\n\n" + text;
    }

    /**
     * How the module asks the mod's Java for its items' looks (HorizonBridge.itemBar and itemTooltip), when the
     * translation has them (`f`); else it gives none.
     */
    static String looks(Map<String, String> f) {
        String bar = f.containsKey("itemBar") ? """
                /// The bar the mod's item draws under a stack (its Java's form: HorizonBridge.itemBar): -1 for none, else
                /// its width in the high 32 bits and its colour (RGB) in the low.
                fn item_bar_of(tag: j::Ref) -> j::JR<Option<Option<(i32, u32)>>> {
                    let bar = {itemBar}(tag)?;
                    Ok(Some(if bar < 0 { None } else { Some(((bar >> 32) as i32, (bar & 0xFFFFFF) as u32)) }))
                }""" : """
                /// An item's bar: none known (the translation has no HorizonBridge.itemBar).
                fn item_bar_of(tag: j::Ref) -> j::JR<Option<Option<(i32, u32)>>> {
                    let _ = tag;
                    Ok(None)
                }""";
        String tooltip = f.containsKey("itemTooltip") ? """
                /// The mod's item's own lines in a stack's tooltip (its Java's form: HorizonBridge.itemTooltip), one a line.
                fn item_tooltip_of(tag: j::Ref) -> j::JR<Option<String>> {
                    let text = {itemTooltip}(tag)?;
                    Ok(j::jbridge_units(&text).map(|u| String::from_utf16_lossy(&u)))
                }""" : """
                /// An item's tooltip lines: none known (the translation has no HorizonBridge.itemTooltip).
                fn item_tooltip_of(tag: j::Ref) -> j::JR<Option<String>> {
                    let _ = tag;
                    Ok(None)
                }""";
        return bar + "\n\n" + tooltip;
    }

    /** How the module has the mod's Java say what an item used does, when the translation has it (`f`); else it says nothing of it. */
    static String uses(Map<String, String> f) {
        return f.containsKey("usedItem") && SCREENS.stream().allMatch(s -> f.containsKey(s[0])) ? """
                fn used_item_of(how: i32, who: j::Ref, at: [i32; 3], hit: [f64; 3], face: i32, inside: bool) -> j::JR<j::Ref> {
                    {usedItem}(how, who, at[0], at[1], at[2], hit[0], hit[1], hit[2], face, inside)
                }""" : """
                fn used_item_of(_: i32, _: j::Ref, _: [i32; 3], _: [f64; 3], _: i32, _: bool) -> j::JR<j::Ref> {
                    Ok(None)
                }""";
    }

    /** How the module has the mod's Java answer a machine's use and draw its own screens, when the translation has it (`f`); else it does neither. */
    static String screens(Map<String, String> f) {
        return SCREENS.stream().allMatch(s -> f.containsKey(s[0])) ? """
                fn used_of(object: j::Ref, player: &Player, flags: i32, main: j::Ref, off: j::Ref, hit: [f64; 3], face: i32) -> j::JR<Option<i32>> {
                    let (most, least) = halves(player.0);
                    Ok(Some({used}(object, most, least, text(&player.1), flags, main, off, hit[0], hit[1], hit[2], face)?))
                }

                fn menu_closed_of(player: u128) -> j::JR<()> {
                    let (most, least) = halves(player);
                    {menuClosed}(most, least)
                }

                fn menu_clicked_of(player: u128, number: i32, carried: j::Ref) -> j::JR<j::Ref> {
                    let (most, least) = halves(player);
                    {menuClicked}(most, least, number, carried)
                }

                fn size_of(player: u128) -> j::JR<[i32; 2]> {
                    let (most, least) = halves(player);
                    let size = {screenSize}(most, least)?;
                    Ok([size >> 16, size & 0xFFFF])
                }

                fn frame_of(player: u128, size: [i32; 2], mouse: [i32; 2], partial: f32, ticks: i32, held: i32, carried: j::Ref) -> j::JR<Option<bool>> {
                    let (most, least) = halves(player);{FLUIDS}
                    if !{screenFrame}(most, least, size[0], size[1], mouse[0], mouse[1], partial, ticks, held, carried)? {
                        return Ok(None);
                    }
                    Ok(Some({screenWantsClosing}()?))
                }

                fn input_of(kind: i32, mouse: [f64; 2], which: i32, scan: i32, delta: [f64; 2], held: i32) -> j::JR<bool> {
                    {screenInput}(kind, mouse[0], mouse[1], which, scan, delta[0], delta[1], held)
                }

                fn screen_closed_of() -> j::JR<()> {
                    {screenClosed}()
                }""".replace("{FLUIDS}", f.containsKey(GLUE_FLUIDS[0]) ? "\n    // How the mod's fluids look, once.\n    {" + GLUE_FLUIDS[0] + "}()?;" : "") : """
                // The translation hasn't what a machine's use and the mod's own screens need: Horizon opens its menu and draws it.
                fn used_of(_: j::Ref, _: &Player, _: i32, _: j::Ref, _: j::Ref, _: [f64; 3], _: i32) -> j::JR<Option<i32>> {
                    Ok(None)
                }

                fn menu_closed_of(_: u128) -> j::JR<()> {
                    Ok(())
                }

                fn menu_clicked_of(_: u128, _: i32, _: j::Ref) -> j::JR<j::Ref> {
                    Ok(None)
                }

                fn size_of(_: u128) -> j::JR<[i32; 2]> {
                    Ok([0, 0])
                }

                fn frame_of(_: u128, _: [i32; 2], _: [i32; 2], _: f32, _: i32, _: i32, _: j::Ref) -> j::JR<Option<bool>> {
                    Ok(None)
                }

                fn input_of(_: i32, _: [f64; 2], _: i32, _: i32, _: [f64; 2], _: i32) -> j::JR<bool> {
                    Ok(false)
                }

                fn screen_closed_of() -> j::JR<()> {
                    Ok(())
                }""";
    }

    /** The slot rule and energy part of the glue (glue). */
    private static String api(Map<String, String> f) {
        if (GLUE.stream().allMatch(g -> f.containsKey(g[0]))) {
            return """
                    /// How many of the stack (the mod's form of it) its slot `slot` takes, as the mod's menu asks the slot
                    /// (Mekanism's, HorizonMekanism.slotTakes): 0 for none.
                    fn takes_of(object: &j::Ref, slot: usize, stack: j::Ref) -> j::JR<Option<i32>> {
                        Ok(Some({glueSlotTakes}(object.clone(), slot as i32, stack)?))
                    }

                    /// The energy of its first energy container and the most that holds (Mekanism's API, HorizonMekanism):
                    /// None when it has none.
                    fn energy_of(object: &j::Ref) -> j::JR<Option<(i64, i64)>> {
                        let (stored, max) = ({glueEnergy}(object.clone())?, {glueMaxEnergy}(object.clone())?);
                        Ok(if stored < 0 || max < 0 { None } else { Some((stored, max)) })
                    }""";
        }
        return """
                /// The mod's menu's rule for a slot: none known (the translation has no glue for the mod's API).
                fn takes_of(object: &j::Ref, slot: usize, stack: j::Ref) -> j::JR<Option<i32>> {
                    let _ = (object, slot, stack);
                    Ok(None)
                }

                /// An energy container's energy: none known (the translation has no glue for the mod's API).
                fn energy_of(object: &j::Ref) -> j::JR<Option<(i64, i64)>> {
                    let _ = object;
                    Ok(None)
                }""";
    }

    /**
     * The game's fluid ids, observed in NeoForge 21.1.266's fluid registry (`standins --horizon-src`, horizon-ids.txt):
     * `dump`'s facts don't have them.
     */
    static final String FLUIDS = "minecraft:empty,minecraft:flowing_lava,minecraft:flowing_water,minecraft:lava,minecraft:water";

    /** As module(java, info, f, given), the game's ids not given but its fluids': what needs them (ItemStack.parse) throws. */
    static String module(String java, ModInfo info, Map<String, String> f) {
        return module(java, info, f, Map.of(), false);
    }

    /** The NBT types of the game's crate, which a bundle of the retired mixin format is a module of. */
    static final String GAME_NBT = "use horizon_world::nbt::{Compound, JavaString, Tag};";

    /**
     * The NBT types of an SDK package's crate, which reaches the game through `mod_api` alone: Compound and Tag by
     * name. horizon-core's JavaString isn't named by the API, so it is reached as Compound's key type, and its tuple
     * constructor as a function of the same name (its one field is public). Type-checked against the SDK of
     * nightly-2026-11-22-2b77287 with its Rust, 1.99.1.
     */
    static final String SDK_NBT = """
            use mod_api::{Compound, Tag};

            /// What a map's keys are: how JavaString, horizon-core's NBT text, is reached, the API naming Compound only.
            pub trait Keyed {
                type Key;
            }
            impl<K, V> Keyed for std::collections::BTreeMap<K, V> {
                type Key = K;
            }
            type JavaString = <Compound as Keyed>::Key;

            /// A JavaString of these UTF-16 units, as its tuple constructor makes one.
            #[allow(non_snake_case)]
            fn JavaString(units: Vec<u16>) -> JavaString {
                let mut text: JavaString = "".into();
                text.0 = units;
                text
            }""";

    /** As module(java, info, f, ids, configFiles), for a module of the game's crate (GAME_NBT). */
    static String module(String java, ModInfo info, Map<String, String> f, Map<String, String> ids, boolean configFiles) {
        return module(java, info, f, ids, configFiles, GAME_NBT);
    }

    /**
     * The module's text. java: the translation's module, as the bridge module names it (`super::port_x_java`); info:
     * the mod's metadata; given: the game's ids, by registry, as `dump` read them (Machines.given); its fluids are
     * these observed (FLUIDS) when not given. nbt: where its NBT types come from (GAME_NBT or SDK_NBT).
     */
    static String module(String java, ModInfo info, Map<String, String> f, Map<String, String> ids, boolean configFiles, String nbt) {
        Map<String, String> all = new java.util.LinkedHashMap<>();
        all.put("fluid", FLUIDS);
        all.putAll(ids);
        StringBuilder given = new StringBuilder();
        for (Map.Entry<String, String> e : all.entrySet()) {
            if (given.length() > 0) given.append("\n    ");
            given.append("{known}(text(").append(Machines.rust(e.getKey())).append("), text(").append(Machines.rust(e.getValue())).append(")).map_err(|e| j::jdescribe(&e))?;");
        }
        String t = TEMPLATE.replace("{SAVES}", SAVES).replace("{CRAFTS}", CRAFTS).replace("{FOUND}", FOUND).replace("{THREADS}", THREADS).replace("{GLUE}", glue(f)).replace("{LOOKS}", looks(f)).replace("{SCREENS}", screens(f) + "\n\n" + uses(f)).replace("{CONFIG_FILES}", String.valueOf(configFiles)).replace("{GIVEN}", given).replace("{JAVA}", java).replace("{MOD}", info.id())
                .replace("{MOD_ID_TEXT}", Machines.rust(info.id())).replace("{MOD_VERSION_TEXT}", Machines.rust(info.version()))
                .replace("{MOD_NAME_TEXT}", Machines.rust(info.name()));
        for (Map.Entry<String, String> e : f.entrySet()) t = t.replace("{" + e.getKey() + "}", "j::" + e.getValue());
        // Last, so that nothing in it is taken for a placeholder.
        return t.replace("{NBT}", nbt);
    }

    /** The part of the module that saves block entities and what the world keeps of the mod's, apart: a constant of Java's holds 65535 bytes. */
    static final String SAVES = """
            // ---- the mod's block entities saved ----
            //
            // Horizon saves a chunk with each block entity's compound, and no hook tells before it does. Saving the Java into it at
            // each tick cost most of a machine's: as the game saves a chunk now and then, each chunk's block entities are saved
            // together, at the end of a server's tick (what they gave one another in it with them), each tick that comes round for
            // it, and written at each one's next tick. One that no longer ticks, its chunk still there, is saved then and written at
            // once; one whose chunk goes, kept until it comes back (LATE); all of them, as the server stops.

            /// How many server ticks go by between two saves of a chunk's block entities.
            const SAVE_EVERY: u64 = 100;

            /// The server's ticks so far.
            static TICKS: AtomicU64 = AtomicU64::new(0);

            /// What a block entity's Java is now, for Horizon's compound of it at `pos`: that compound as written last, whose keys go,
            /// and the one to put in its place.
            pub struct Write {
                pub pos: [i32; 3],
                pub id: String,
                pub before: Compound,
                pub after: Compound,
            }

            /// What a server's tick, or its stopping, leaves to write: block entities' compounds, and what the world keeps of the
            /// mod's (None: as it was).
            #[derive(Default)]
            pub struct Ended {
                pub writes: Vec<Write>,
                pub world: Option<Compound>,
            }

            /// A block entity whose chunk went while it ticked: its id, its compound as the chunk was saved with it, and its Java's
            /// since, for when it comes back with that compound.
            struct Late {
                id: String,
                before: Compound,
                after: Compound,
            }

            static LATE: LazyLock<Mutex<BTreeMap<[i32; 3], Late>>> = LazyLock::new(|| Mutex::new(BTreeMap::new()));

            /// The mod's saved data (SavedData) as the world keeps it, by name; and whether that, or what is late, changed since it
            /// was last written.
            static DATA: LazyLock<Mutex<(Compound, bool)>> = LazyLock::new(|| Mutex::new((Compound::new(), false)));

            /// Its Java's compound when its chunk went, if it comes back as that chunk was saved; one placed there since, or
            /// anything else, isn't it.
            fn take_late(id: &str, pos: [i32; 3], nbt: &Compound, placed: bool) -> Option<Compound> {
                let late = lock(&LATE).remove(&pos)?;
                lock(&DATA).1 = true;
                (!placed && late.id == id && &late.before == nbt).then_some(late.after)
            }

            /// One written nowhere, its chunk gone meanwhile: kept until it comes back.
            pub fn late(write: Write) {
                lock(&LATE).insert(write.pos, Late { id: write.id, before: write.before, after: write.after });
                lock(&DATA).1 = true;
            }

            /// Its Java saved, as the game saves a block entity: `k.next`, when that isn't what Horizon has. Its items are
            /// Horizon's slots: what the mod saves of them stays out of its compound.
            fn save_here(pos: [i32; 3], k: &mut Kept) {
                (k.unsaved, k.new) = (false, false);
                let mut saved = match {save}(k.object.clone()).and_then(|tag| from_java(&tag)) {
                    Ok(Tag::Compound(c)) => c,
                    Ok(_) => return,
                    Err(e) => {
                        said(format!("{} at {:?} couldn't be saved: {}", k.id, pos, j::jdescribe(&e)));
                        return;
                    }
                };
                if !k.horizon.is_empty() {
                    saved.remove(&JavaString::from("Items"));
                    saved.insert(JavaString::from(SLOTS_SHARED), Tag::Byte(1));
                }
                let mut next = k.next.take().unwrap_or_else(|| k.saved.clone());
                for key in &k.keys {
                    if !saved.contains_key(key) {
                        next.remove(key);
                    }
                }
                k.keys = saved.keys().cloned().collect();
                next.extend(saved);
                k.next = (next != k.saved).then_some(next);
            }

            /// What is saved of it and not in Horizon's compound yet, to write there now.
            fn write_now(pos: [i32; 3], k: &mut Kept) -> Option<Write> {
                let after = k.next.take()?;
                let before = std::mem::replace(&mut k.saved, after.clone());
                Some(Write { pos, id: k.id.clone(), before, after })
            }

            /// The end of a server's tick, after the mods heard of it: the block entities whose turn it is saved (`stopping`: all).
            fn save_due(kept: &mut HashMap<[i32; 3], Kept>, stopping: bool) -> Vec<Write> {
                let now = TICKS.load(Ordering::Relaxed);
                // The mod asked whom to tell of something: what clients draw may have changed.
                let told = {told}().unwrap_or(true);
                let mut due: Vec<[i32; 3]> = kept
                    .iter()
                    .filter(|(pos, k)| {
                        let turn = (now + (pos[0] >> 4).wrapping_mul(31).wrapping_add(pos[2] >> 4).rem_euclid(SAVE_EVERY as i32) as u64) % SAVE_EVERY == 0;
                        // One that doesn't tick may still be changed by those that do: its chunk's turn comes for it too.
                        stopping || turn || k.new || k.ticker.is_some() && (k.unsaved && (k.ticked < now || told && k.drawn) || k.next.is_some() && k.ticked < now)
                    })
                    .map(|(pos, _)| *pos)
                    .collect();
                due.sort();
                let mut writes = Vec::new();
                for pos in due {
                    let Some(k) = kept.get_mut(&pos) else {
                        continue;
                    };
                    save_here(pos, k);
                    if stopping || k.ticked < now {
                        writes.extend(write_now(pos, k));
                    }
                }
                writes
            }

            /// What the world keeps of the mod's, when it changed: its saved data by name, and what is late.
            fn world_changed() -> Option<Compound> {
                let saved = {savedData}().and_then(|tag| from_java(&tag));
                let mut data = lock(&DATA);
                match saved {
                    Ok(Tag::Compound(c)) if !c.is_empty() => {
                        data.0.extend(c);
                        data.1 = true;
                    }
                    Ok(_) => {}
                    Err(e) => said(format!("the mod's saved data couldn't be saved: {}", j::jdescribe(&e))),
                }
                if !std::mem::replace(&mut data.1, false) {
                    return None;
                }
                let mut late = Compound::new();
                for (pos, l) in lock(&LATE).iter() {
                    let one = [("id", Tag::String(JavaString::from(l.id.as_str()))), ("before", Tag::Compound(l.before.clone())), ("after", Tag::Compound(l.after.clone()))];
                    late.insert(JavaString::from(format!("{} {} {}", pos[0], pos[1], pos[2]).as_str()), Tag::Compound(one.into_iter().map(|(k, v)| (JavaString::from(k), v)).collect()));
                }
                let whole = [("data", Tag::Compound(data.0.clone())), ("late", Tag::Compound(late))];
                Some(whole.into_iter().map(|(k, v)| (JavaString::from(k), v)).collect())
            }

            /// The block entity at `pos` saved now, whatever its turn, and what is left to write: for who reads its compound at once.
            pub fn settled(pos: [i32; 3], world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Write> {
                let settled = move || {
                    let mut kept = lock(&KEPT);
                    let k = kept.get_mut(&pos)?;
                    save_here(pos, k);
                    write_now(pos, k)
                };
                run(settled, world).flatten()
            }

            /// Horizon's server has opened its world, `kept` what that keeps of the mod's (Ended.world, None: nothing yet): the
            /// mod's saved data given back, and the mod told of a server that starts (HorizonBridge.serverStarted).
            pub fn server_started(kept: Option<Compound>, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                // The threads the mod's Java starts have who answers them from now on (asides).
                *lock(&ASIDE) = Some(Vec::new());
                let started = move || {
                    if let Err(e) = &*LOADED {
                        said(format!("the mod couldn't be loaded: {}", e));
                        return;
                    }
                    let _side = Side::enter(1);
                    let part = |name: &str| match kept.as_ref().and_then(|c| c.get(&JavaString::from(name))) {
                        Some(Tag::Compound(c)) => c.clone(),
                        _ => Compound::new(),
                    };
                    let (data, late) = (part("data"), part("late"));
                    let mut waiting = lock(&LATE);
                    waiting.clear();
                    for (place, one) in &late {
                        let at: Vec<i32> = String::from_utf16_lossy(&place.0).split(' ').filter_map(|n| n.parse().ok()).collect();
                        let Tag::Compound(one) = one else {
                            continue;
                        };
                        let of = |name: &str| one.get(&JavaString::from(name)).cloned();
                        if let (&[x, y, z], Some(Tag::String(id)), Some(Tag::Compound(before)), Some(Tag::Compound(after))) = (at.as_slice(), of("id"), of("before"), of("after")) {
                            waiting.insert([x, y, z], Late { id: String::from_utf16_lossy(&id.0), before, after });
                        }
                    }
                    drop(waiting);
                    *lock(&DATA) = (data.clone(), false);
                    if let Err(e) = to_java(&Tag::Compound(data)).and_then(|tag| {serverStarted}(tag)) {
                        said(format!("the server's start stopped in the mod's Java: {}", j::jdescribe(&e)));
                    }
                };
                run(started, world);
            }

            /// Horizon's server is about to stop, its world still open: the mod told, every block entity saved a last time, then
            /// told that its chunk goes, as the game does it; what is left to write there.
            pub fn server_stopping(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Ended {
                let stopping = || {
                    if LOADED.is_err() {
                        return Ended::default();
                    }
                    let _side = Side::enter(1);
                    let mut kept = lock(&KEPT);
                    tell(&mut kept);
                    if let Err(e) = {serverStopping}() {
                        said(format!("the server's stopping stopped in the mod's Java: {}", j::jdescribe(&e)));
                    }
                    let writes = save_due(&mut kept, true);
                    let mut places: Vec<[i32; 3]> = kept.drain().map(|(pos, _)| pos).collect();
                    places.sort();
                    for [x, y, z] in places {
                        if let Err(e) = {unloaded}(x, y, z) {
                            said(format!("the block entity at {:?}: its chunk's unloading stopped in the mod's Java: {}", [x, y, z], j::jdescribe(&e)));
                        }
                    }
                    Ended { writes, world: world_changed() }
                };
                run(stopping, world).unwrap_or_default()
            }

            /// It has stopped: the mod told, and nothing of that world left here for the next one opened.
            pub fn server_stopped(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                let stopped = || {
                    if LOADED.is_err() {
                        return;
                    }
                    let _side = Side::enter(1);
                    if let Err(e) = {serverStopped}() {
                        said(format!("the server's stop stopped in the mod's Java: {}", j::jdescribe(&e)));
                    }
                    lock(&KEPT).clear();
                    lock(&PLACED).clear();
                    lock(&HAPPENED).clear();
                    lock(&PACKED).clear();
                    lock(&LATE).clear();
                    *lock(&DATA) = (Compound::new(), false);
                };
                run(stopped, world);
                // Those still asking are answered none, and those that ask from now on.
                *lock(&ASIDE) = None;
            }""";

    /** The block entities the Java asks the world for or takes from it itself, and what happens to players. Apart from TEMPLATE, for a constant's size. */
    private static final String FOUND = """
            /// The block entities the Java made in its turn, between two ticks of theirs (find), and those it let go itself (gone:
            /// None), in order: kept, or not, once it can be written down (adopt).
            static MADE: LazyLock<Mutex<Vec<([i32; 3], Option<Kept>)>>> = LazyLock::new(|| Mutex::new(Vec::new()));

            /// What the ticking thread found where it was asked ("found x y z"): the block there, its block entity's type and compound.
            static FOUND: Mutex<Option<(String, String, Compound)>> = Mutex::new(None);

            /// A player joined the game: their name known from the Java's next turn on, as it asks it of a machine's owner.
            pub fn joined(player: u128, name: &str) {
                lock(&PLAYERS).push((player, Ok(name.to_string())));
            }

            /// A player died (`death`) or left the End, in another body since: what was attached to them goes with it as NeoForge has it.
            pub fn cloned(player: u128, death: bool) {
                lock(&PLAYERS).push((player, Err(death)));
            }

            /// What happened to players since the Java's last turn, in order.
            static PLAYERS: Mutex<Vec<(u128, Result<String, bool>)>> = Mutex::new(Vec::new());

            pub fn found(block: String, id: String, nbt: Compound) {
                *lock(&FOUND) = Some((block, id, nbt));
            }

            /// Level.getBlockEntity where the Java keeps none yet: the one Horizon's world has there, made now, as a server makes it
            /// with its chunk or as its block is set. Its next tick goes on from it, when it has one.
            fn find(pos: [i32; 3]) -> bool {
                let question: Vec<u16> = format!("found {} {} {}", pos[0], pos[1], pos[2]).encode_utf16().collect();
                if ask(&question).is_none() {
                    return false;
                }
                let Some((block, id, nbt)) = lock(&FOUND).take() else {
                    return false;
                };
                let placed = lock(&PLACED).remove(&pos);
                let late = take_late(&id, pos, &nbt, placed.is_some());
                match make(&block, &id, pos, late.as_ref().unwrap_or(&nbt), placed.as_ref()) {
                    Ok(Some(mut k)) => {
                        k.saved = nbt;
                        k.next = late;
                        lock(&MADE).push((pos, Some(k)));
                        true
                    }
                    Ok(None) => false,
                    Err(e) => {
                        said(format!("{} at {:?} couldn't be made: {}", id, pos, j::jdescribe(&e)));
                        false
                    }
                }
            }

            /// Whether what the Java just asked of the world removed the block at `pos`: it tells its block and block entity itself, then
            /// and there, as a level does (HorizonWorld.gone), and not at its next turn.
            fn gone(pos: [i32; 3]) -> bool {
                let mut all = lock(&HAPPENED);
                let before = all.len();
                all.retain(|(at, what)| *at != pos || !matches!(what, Happened::Removed(_)));
                let gone = all.len() < before;
                drop(all);
                if gone {
                    lock(&MADE).push((pos, None));
                    if lock(&LATE).remove(&pos).is_some() {
                        lock(&DATA).1 = true;
                    }
                }
                gone
            }

            fn adopt(kept: &mut HashMap<[i32; 3], Kept>) {
                for (pos, made) in std::mem::take(&mut *lock(&MADE)) {
                    match made {
                        Some(k) => kept.insert(pos, k),
                        None => kept.remove(&pos),
                    };
                }
            }
            """;

    /** The thread the mod's Java runs on, and how it asks. Apart from TEMPLATE, for a constant's size. */
    private static final String THREADS = """
            // The mod's Java runs on a thread of its own. What it asks of the world (HorizonAsk.ask) goes to the thread
            // that ticks, which holds Horizon's world and answers, until the tick is done: no world is shared.

            /// What the Java thread tells the ticking thread: a question to the world, or the tick's end.
            enum Told {
                Ask(Vec<u16>),
                Done(Box<dyn std::any::Any + Send>),
            }

            type Job = Box<dyn FnOnce() -> Box<dyn std::any::Any + Send> + Send>;

            /// What the ticking thread tells the Java thread while that waits for an answer: the answer, or first a job of its own
            /// (run_within): what Horizon calls back in the middle of it (the harm the Java does is about to be done), run there and
            /// then, as Java runs a listener within the call that brings it about.
            enum Reply {
                Answer(Option<Vec<u16>>),
                Run(Job),
            }

            struct Thread {
                jobs: Sender<Job>,
                told: Mutex<Receiver<Told>>,
                answers: Sender<Reply>,
            }

            static THREAD: LazyLock<Mutex<Option<Arc<Thread>>>> = LazyLock::new(|| Mutex::new(None));

            /// One of Horizon's threads at a time has the mod's Java run.
            static TURN: Mutex<()> = Mutex::new(());

            thread_local! {
                /// On the Java thread: where its questions go, and where their answers come from.
                static ASKING: RefCell<Option<(Sender<Told>, Receiver<Reply>)>> = const { RefCell::new(None) };
                /// On the Java thread, while a block entity ticks: the questions whose answers came with it.
                static KNOWN: RefCell<Vec<(Vec<u16>, Vec<u16>)>> = const { RefCell::new(Vec::new()) };
            }

            /// The position a question of that kind is about.
            fn place(question: &[u16], kind: &str) -> Option<[i32; 3]> {
                let text = String::from_utf16(question.get(..64.min(question.len()))?).ok()?;
                let mut words = text.strip_prefix(kind)?.split(' ').map(|w| w.parse().ok());
                let pos = [words.next()??, words.next()??, words.next()??];
                words.next().is_none().then_some(pos)
            }

            /// HorizonAsk.ask's answer (j::JWORLD): asked of the ticking thread; None on any other thread. Two are answered here, with
            /// it: a block entity not kept yet, made now ("find x y z"), and whether what was just asked removed a block ("gone x y z").
            fn ask(question: &[u16]) -> Option<Vec<u16>> {
                let said = |yes: bool| Some(yes.to_string().encode_utf16().collect());
                if let Some(pos) = place(question, "find ") {
                    return said(find(pos));
                }
                if let Some(pos) = place(question, "gone ") {
                    return said(gone(pos));
                }
                let known = KNOWN.with(|k| {
                    let mut k = k.borrow_mut();
                    // What writes blocks may change the one known.
                    let starts = |text: &str| question.len() > text.len() && text.bytes().zip(question).all(|(a, b)| a as u16 == *b);
                    if ["set", "remove", "destroy"].iter().any(|w| starts(w)) {
                        k.retain(|(q, _)| q.first() == Some(&(b't' as u16)));
                    }
                    k.iter().find(|(q, _)| q == question).map(|(_, answer)| answer.clone())
                });
                if known.is_some() {
                    return known;
                }
                if ASKING.with(|asking| asking.borrow().is_none()) {
                    return aside(question);
                }
                ASKING.with(|asking| {
                    let asking = asking.borrow();
                    let (told, answers) = asking.as_ref()?;
                    told.send(Told::Ask(question.to_vec())).ok()?;
                    loop {
                        match next(answers, 100)? {
                            Reply::Answer(answer) => return answer,
                            Reply::Run(job) => told.send(Told::Done(job())).ok()?,
                        }
                    }
                })
            }

            type Aside = (Vec<u16>, Sender<Option<Vec<u16>>>);

            /// What a thread the mod's Java started asks of the world (Mekanism's digital miner looks for its ores on one): answered as the server ticks
            /// (asides), which holds the world; None once no server ticks.
            static ASIDE: Mutex<Option<Vec<Aside>>> = Mutex::new(None);

            fn aside(question: &[u16]) -> Option<Vec<u16>> {
                let (answer, answered) = channel();
                lock(&ASIDE).as_mut()?.push((question.to_vec(), answer));
                answered.recv().ok()?
            }

            /// Answers what the Java's other threads ask, on the thread that ticks: the next question of a thread that got its answer is waited for a
            /// little, and all of it takes three thousandths of a second at most: a tick is fifty.
            pub fn asides(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                let began = std::time::Instant::now();
                let mut heard = None;
                loop {
                    let asked = std::mem::take(lock(&ASIDE).get_or_insert_with(Vec::new));
                    if !asked.is_empty() {
                        for (question, answer) in asked {
                            let _ = answer.send(world(&question));
                        }
                        heard = Some(std::time::Instant::now());
                    }
                    if heard.is_none_or(|at| at.elapsed().as_micros() > 200) || began.elapsed().as_micros() > 3000 {
                        return;
                    }
                    std::hint::spin_loop();
                }
            }

            /// A tag the ticking thread answers a question with (hand): what HorizonAsk.tag asks.
            static HANDED: Mutex<Option<Tag>> = Mutex::new(None);

            pub fn hand(tag: Tag) {
                *lock(&HANDED) = Some(tag);
            }

            /// HorizonAsk.tag's answer (j::JTAGS): as ask, the tag handed with it as the mod's.
            fn ask_tag(question: &[u16]) -> j::JR<j::Ref> {
                if ask(question).is_none() {
                    return Ok(None);
                }
                let handed = lock(&HANDED).take();
                handed.map_or(Ok(None), |tag| to_java(&tag))
            }

            /// What the other thread gives next, None once it is gone: looked for during some microseconds before sleeping. Each
            /// tick of a block entity goes there and back, and being woken by the system costs as much as the tick itself.
            fn next<T>(from: &Receiver<T>, micros: u64) -> Option<T> {
                let mut until = None;
                loop {
                    for _ in 0..50 {
                        match from.try_recv() {
                            Ok(t) => return Some(t),
                            Err(TryRecvError::Disconnected) => return None,
                            Err(TryRecvError::Empty) => std::hint::spin_loop(),
                        }
                    }
                    let now = std::time::Instant::now();
                    if now >= *until.get_or_insert(now + std::time::Duration::from_micros(micros)) {
                        return from.recv().ok();
                    }
                }
            }

            /// The Java thread's stack: memory it only takes as it goes that deep. Where Java throws a StackOverflowError, the
            /// whole game would stop.
            const STACK: usize = 256 << 20;

            fn spawn() -> Option<Thread> {
                let (jobs, waiting) = channel::<Job>();
                let (telling, told) = channel::<Told>();
                let (answers, answered) = channel::<Reply>();
                let _ = j::JWORLD.set(ask);
                let _ = j::JTAGS.set(ask_tag);
                std::thread::Builder::new()
                    .name("{MOD} java".to_string())
                    .stack_size(STACK)
                    .spawn(move || {
                        ASKING.with(|asking| *asking.borrow_mut() = Some((telling.clone(), answered)));
                        j::jcollector();
                        while let Some(job) = next(&waiting, 50) {
                            let done = job();
                            // What it changed of the stacks Horizon lent it goes back while it still answers.
                            if let Err(e) = {turnEnded}() {
                                said(format!("what the mod's Java changed of what players and entities have couldn't go back: {}", j::jdescribe(&e)));
                            }
                            adopt(&mut lock(&KEPT));
                            if telling.send(Told::Done(done)).is_err() {
                                break;
                            }
                            // Once the game goes on: what the mod's Java left that only holds itself.
                            j::jcollect(false);
                        }
                    })
                    .ok()?;
                Some(Thread { jobs, told: Mutex::new(told), answers })
            }
            """;

    /** The crafting recipes of the mod's own kinds, asked by Horizon's grids. Apart from TEMPLATE: a Java constant is at most 65535 bytes. */
    private static final String CRAFTS = """
            /// The crafting recipes of the mod's own kinds, as Horizon read them: each its serializer and its file.
            static CRAFTING: Mutex<BTreeSet<(String, String)>> = Mutex::new(BTreeSet::new());

            pub fn crafting(kind: &str, recipe: &str) {
                lock(&CRAFTING).insert((kind.to_string(), recipe.to_string()));
            }

            /// What a crafting grid gives by one of them: the stack, and what is left in the cells that leave something.
            #[derive(Clone)]
            pub struct Crafted {
                pub result: Compound,
                pub remains: Vec<(usize, Compound)>,
            }

            type Grid = (String, String, i32, i32, Compound);

            /// The last grid asked about and its answer: whether it matches, what it gives and what it leaves are three questions of Horizon's.
            static CRAFTED: Mutex<Option<(Grid, Option<Crafted>)>> = Mutex::new(None);

            /// What a grid gives by a crafting recipe of the mod's own kind, as its Java says (HorizonBridge.craft); None when it isn't that recipe's.
            /// `cells`: what each holds, by its place, row by row. The world isn't at hand there: what the recipe takes was read before (data_loaded).
            pub fn craft(kind: &str, recipe: &str, width: i32, height: i32, cells: Compound) -> Option<Crafted> {
                let grid: Grid = (kind.to_string(), recipe.to_string(), width, height, cells);
                if let Some((before, done)) = &*lock(&CRAFTED) {
                    if *before == grid {
                        return done.clone();
                    }
                }
                let asked = grid.clone();
                let done = run(move || craft_here(asked), &mut |_| None)?;
                *lock(&CRAFTED) = Some((grid, done.clone()));
                done
            }

            fn craft_here((kind, recipe, width, height, cells): Grid) -> Option<Crafted> {
                if LOADED.is_err() {
                    return None;
                }
                let _side = Side::enter(1);
                let done = to_java(&Tag::Compound(cells)).and_then(|cells| {craft}(text(&kind), text(&recipe), width, height, cells)).and_then(|done| if done.is_none() { Ok(Tag::End) } else { from_java(&done) });
                let mut done = match done {
                    Ok(Tag::Compound(done)) => done,
                    Ok(_) => return None,
                    Err(e) => {
                        said(format!("a crafting grid couldn't be asked of a recipe of {}: {} ({})", kind, j::jdescribe(&e), recipe));
                        return None;
                    }
                };
                let result = match done.remove(&JavaString::from("result")) {
                    Some(Tag::Compound(c)) if !c.is_empty() => c,
                    _ => return None,
                };
                let remains = match done.remove(&JavaString::from("remains")) {
                    Some(Tag::Compound(all)) => all
                        .into_iter()
                        .filter_map(|(place, stack)| Some((String::from_utf16_lossy(&place.0).parse().ok()?, if let Tag::Compound(c) = stack { c } else { return None })))
                        .collect(),
                    _ => Vec::new(),
                };
                Some(Crafted { result, remains })
            }
            """;

    static final String TEMPLATE = """
            // Horizon's side of the bridge to the mod's translated Java, written by horizon-port-neoforge (BridgeRust):
            // each block entity of the mod's is an object of the translation, kept for its position, made by its block's
            // newBlockEntity and loaded from the compound Horizon saves; each tick runs the ticker its block gave, then
            // writes what the mod saves back into that compound. The object is made again from the compound when the
            // compound isn't the one written here last (a world loaded, another block in its place).
            use std::cell::RefCell;
            use std::collections::{BTreeMap, BTreeSet, HashMap};
            use std::sync::atomic::{AtomicU64, Ordering};
            use std::sync::mpsc::{Receiver, Sender, TryRecvError, channel};
            use std::sync::{Arc, LazyLock, Mutex, MutexGuard};

            {NBT}

            use {JAVA} as j;

            struct Kept {
                id: String,
                object: j::Ref,
                ticker: j::Ref,
                /// Whether it was told it is loaded (NeoForge's onLoad), and its ticker asked for: at its first tick.
                loaded: bool,
                /// The compound as Horizon has it, written here last, and the keys the mod's own save gave.
                saved: Compound,
                keys: BTreeSet<JavaString>,
                /// Its Java as saved since (save_due), for its next tick to write; the server's tick it ticked in last; whether its
                /// Java has run since it was saved, and whether it has been saved at all; whether Horizon's clients draw it from
                /// its compound.
                next: Option<Compound>,
                ticked: u64,
                unsaved: bool,
                new: bool,
                drawn: bool,
                /// Horizon's item slots as they stood when they last agreed with the Java's, each in Horizon's own form
                /// of a saved stack (None: empty), and the Java's, a copy of each stack (HorizonBridge.slotsSeen's array): a slot of
                /// Horizon's that isn't what it was was changed there (a click, a hopper) and goes to the Java before it ticks;
                /// one of the Java's that isn't, the Java changed, and it goes to Horizon. Horizon's slots stay the truth.
                horizon: Vec<Option<Compound>>,
                java: j::Ref,
                /// How many slots Horizon's block had at its last tick.
                slots: usize,
            }

            /// What a tick changed: the compound to save in the block entity's place (None: as it was), the item slots
            /// the mod's Java changed (each its stack saved as the game saves one, None: empty), and the energy of its
            /// first energy container and the most that holds, when asked for and the mod has them.
            #[derive(Default)]
            pub struct Ticked {
                pub nbt: Option<Compound>,
                pub items: Vec<(usize, Option<Compound>)>,
                pub energy: Option<(i64, i64)>,
            }

            static KEPT: LazyLock<Mutex<HashMap<[i32; 3], Kept>>> = LazyLock::new(|| Mutex::new(HashMap::new()));
            static SAID: LazyLock<Mutex<BTreeSet<String>>> = LazyLock::new(|| Mutex::new(BTreeSet::new()));

            fn lock<T>(m: &Mutex<T>) -> MutexGuard<'_, T> {
                m.lock().unwrap_or_else(|e| e.into_inner())
            }

            /// A problem, said once.
            pub fn said(text: String) {
                if lock(&SAID).insert(text.clone()) {
                    eprintln!("[{MOD}] {}", text);
                }
            }

            fn text(s: &str) -> j::Ref {
                j::jbridge_string(&s.encode_utf16().collect::<Vec<u16>>())
            }

            /// The mod, loaded once as NeoForge loads it (its object made, given its event bus): its registrations
            /// happen then. What went wrong, if anything.
            /// Whether Horizon hands the mod its config files (`native_register_configs` and `native_config_loading`
            /// wired): else its configs are loaded as new ones, each value its default, with the mod.
            const CONFIG_FILES: bool = {CONFIG_FILES};

            static LOADED: LazyLock<Result<(), String>> = LazyLock::new(|| {
                // NeoForge loads a mod on its loading threads: the client's side, as EffectiveSide.get says there.
                let _side = Side::enter(2);
                {GIVEN}
                let bus = {bus}().map_err(|e| j::jdescribe(&e))?;
                let container = {container}(text({MOD_ID_TEXT}), text({MOD_VERSION_TEXT}), text({MOD_NAME_TEXT}), bus.clone()).map_err(|e| j::jdescribe(&e))?;
                j::jexport_mod(bus.clone(), container).map_err(|e| j::jdescribe(&e))?;
                let done = {capabilities}(bus, !CONFIG_FILES).map_err(|e| j::jdescribe(&e));
                // What the mod made as it loaded stays: its registries, its blocks, its codecs.
                j::jsettle();
                done
            });

            /// The side the Java's calls stand for while this lives, as NeoForge's EffectiveSide.get gives it there
            /// (HorizonBridge.side: 1 the server's, 2 the client's while the mod loads); the one before put back when it goes.
            struct Side(i32);

            impl Side {
                fn enter(which: i32) -> Side {
                    Side({side}(which).unwrap_or(0))
                }
            }

            impl Drop for Side {
                fn drop(&mut self) {
                    let _ = {side}(self.0);
                }
            }

            {THREADS}

            /// One server tick of the block entity `id` at `pos`, which block `block` makes, saved as `nbt`: the compound
            /// to save in its place when the mod changed it. `world` answers what the mod's Java asks of the world.
            #[allow(dead_code)]
            pub fn tick(block: &str, id: &str, pos: [i32; 3], nbt: &Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Compound> {
                tick_slots(block, id, pos, nbt, Vec::new(), false, false, world).nbt
            }

            /// As tick, with the block entity's item slots in Horizon, `items` (each Horizon's own form of a saved stack,
            /// None: empty; none when its block has no container): those changed there since they last agreed with the
            /// Java's go to the Java before it ticks, and those it changed come back in what is returned. `energy`:
            /// whether to read its energy too; `drawn`: whether Horizon's clients draw it from its compound.
            pub fn tick_slots(block: &str, id: &str, pos: [i32; 3], nbt: &Compound, items: Vec<Option<Compound>>, energy: bool, drawn: bool,
                world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Ticked {
                let given = Given { block: block.to_string(), id: id.to_string(), nbt: nbt.clone(), items };
                tick_with(pos, Some(given), energy, drawn, world).unwrap_or_default()
            }

            /// As tick_slots, for a block entity which Horizon holds as its last tick here left it, its slots too (they are
            /// `slots`, and the caller has seen that none changed): nothing of it is copied. None, and nothing ran, when it isn't so.
            pub fn tick_again(id: &str, pos: [i32; 3], nbt: &Compound, slots: usize, energy: bool, drawn: bool,
                world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Ticked> {
                let as_left = lock(&KEPT).get(&pos).is_some_and(|k| k.loaded && k.slots == slots && k.id == id && &k.saved == nbt);
                if as_left { tick_with(pos, None, energy, drawn, world) } else { None }
            }

            /// What Horizon holds of a block entity that ticks: its block and id, its compound, its slots.
            struct Given {
                block: String,
                id: String,
                nbt: Compound,
                items: Vec<Option<Compound>>,
            }

            fn tick_with(pos: [i32; 3], given: Option<Given>, energy: bool, drawn: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Ticked> {
                // What nearly every tick asks, asked here, on the thread that answers.
                let known: Vec<(Vec<u16>, Vec<u16>)> = ["time".to_string(), format!("block {} {} {}", pos[0], pos[1], pos[2])]
                    .iter()
                    .filter_map(|q| {
                        let q: Vec<u16> = q.encode_utf16().collect();
                        let answer = world(&q)?;
                        Some((q, answer))
                    })
                    .collect();
                let tick = move || {
                    KNOWN.with(|k| *k.borrow_mut() = known);
                    let ticked = tick_here(pos, given.as_ref(), energy, drawn);
                    KNOWN.with(|k| k.borrow_mut().clear());
                    ticked
                };
                run(tick, world).flatten()
            }

            /// Horizon's item slots of the block entity at `pos`, once the Java's changes were written there, each in
            /// Horizon's own form: what the next tick compares Horizon's slots with.
            pub fn wrote(pos: [i32; 3], items: &[(usize, Option<Compound>)]) {
                let mut kept = lock(&KEPT);
                if let Some(k) = kept.get_mut(&pos) {
                    for (i, item) in items {
                        if let Some(slot) = k.horizon.get_mut(*i) {
                            *slot = item.clone();
                        }
                    }
                }
            }

            /// A player: their UUID and name.
            pub type Player = (u128, String);

            /// The stacks the blocks at these places were just placed from (each Horizon's own form of a saved stack), and who
            /// placed them: the mod's block entity there takes its stack's components at its next tick, made anew.
            static PLACED: LazyLock<Mutex<HashMap<[i32; 3], (Compound, Option<Player>)>>> = LazyLock::new(|| Mutex::new(HashMap::new()));

            /// The block at `pos` was placed by `player` from `stack` (Horizon's own form of a saved stack): its block entity,
            /// made anew at its next tick, takes the stack's components before it ticks, then its block is told, as the game's
            /// BlockItem.place does once the block is set (applyComponentsFromItemStack, setChanged, Block.setPlacedBy).
            pub fn placed(pos: [i32; 3], stack: Compound, player: Option<Player>) {
                lock(&PLACED).insert(pos, (stack, player));
            }

            {FOUND}

            /// What happens in the world at a block entity's place, which its Java is told.
            enum Happened {
                /// Its block was removed; whether a piston pushed it.
                Removed(bool),
                /// Its chunk was unloaded.
                Unloaded,
                /// A block beside it changed: which block, where, whether a piston moved it.
                Beside(String, [i32; 3], bool),
            }

            /// What happened since the Java's last turn, in order: told at its next one, before anything else (tell). Never
            /// waited for, Horizon may say so in the middle of a tick.
            static HAPPENED: LazyLock<Mutex<Vec<([i32; 3], Happened)>>> = LazyLock::new(|| Mutex::new(Vec::new()));

            /// The block of the mod's block entity at `pos` was removed from Horizon's world (broken, replaced; `moved`: pushed
            /// by a piston): at the Java's next turn its block and its block entity are told, as the game tells them, and one
            /// placed there again is made anew.
            pub fn removed(pos: [i32; 3], moved: bool) {
                lock(&PLACED).remove(&pos);
                lock(&HAPPENED).push((pos, Happened::Removed(moved)));
            }

            /// The block at `from`, beside the mod's block entity at `pos`, changed, and says so to its neighbours (`block`: the
            /// block that changed): its block is told at the Java's next turn (HorizonBridge.besideChanged: a machine looks at
            /// its redstone, a cable at that side, a multiblock at its shape).
            pub fn beside(pos: [i32; 3], block: String, from: [i32; 3], moved: bool) {
                lock(&HAPPENED).push((pos, Happened::Beside(block, from, moved)));
            }

            /// The chunk of the mod's block entity at `pos` was unloaded: it is told so at the Java's next turn, and made again
            /// from its saved compound once the chunk is back.
            pub fn unloaded(pos: [i32; 3]) {
                lock(&HAPPENED).push((pos, Happened::Unloaded));
            }

            /// What the items of the blocks being broken take of their block entity (broken), by position, until they drop
            /// (packed) or the server ticks again.
            static PACKED: LazyLock<Mutex<HashMap<[i32; 3], Compound>>> = LazyLock::new(|| Mutex::new(HashMap::new()));

            /// The block `block` at `pos` is being broken, and the item its loot table gives, `item`, takes of its block
            /// entity (`id`) what the table copies, `copies` (HorizonBridge.packed): the mod's Java gives it, from the block
            /// entity it keeps there, else from one made of `nbt` (a block that doesn't tick, or hasn't yet). It is kept for
            /// the drop (packed). `items`: the block's slots in Horizon, before they are emptied; what comes back are those whose
            /// items the drop holds, which are to be, or they would spill besides. The others (what the Java can't read, or
            /// what the table doesn't copy) stay there and spill. `items` None: they spill already, and the drop holds none.
            /// None when the Java couldn't tell: nothing is kept for the drop.
            pub fn broken(block: &str, id: &str, pos: [i32; 3], nbt: &Compound, items: Option<Vec<Option<Compound>>>, item: &str, copies: &str,
                world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Vec<usize>> {
                let (block, id, nbt, item, copies) = (block.to_string(), id.to_string(), nbt.clone(), item.to_string(), copies.to_string());
                run(move || match broken_here(&block, &id, pos, &nbt, items.as_deref(), &item, &copies) {
                    Ok(taken) => taken,
                    Err(e) => {
                        said(format!("{} at {:?} was broken: what its item takes of it couldn't be read: {}", id, pos, j::jdescribe(&e)));
                        None
                    }
                }, world).flatten()
            }

            /// The components the drop of the block broken at `pos` takes (broken), once: None when its Java gave none.
            pub fn packed(pos: [i32; 3]) -> Option<Compound> {
                lock(&PACKED).remove(&pos)
            }

            fn broken_here(block: &str, id: &str, pos: [i32; 3], nbt: &Compound, items: Option<&[Option<Compound>]>, item: &str, copies: &str) -> j::JR<Option<Vec<usize>>> {
                if let Err(e) = &*LOADED {
                    said(format!("the mod couldn't be loaded: {}", e));
                    return Ok(None);
                }
                let _side = Side::enter(1);
                let placed = lock(&PLACED).remove(&pos);
                let mut kept = lock(&KEPT);
                tell(&mut kept);
                if placed.is_some() || kept.get(&pos).is_none_or(|k| k.id != id || (!k.loaded && &k.saved != nbt)) {
                    forget(&mut kept, pos);
                    if let Some(k) = make(block, id, pos, nbt, placed.as_ref())? {
                        kept.insert(pos, k);
                    }
                }
                let Some(k) = kept.get_mut(&pos) else {
                    return Ok(None);
                };
                // Its slots as Horizon has them now; one its Java can't take stays in Horizon, and isn't in the drop.
                let object = k.object.clone();
                // Without them, its slots spill by themselves: none is in the item.
                let there = match items {
                    Some(items) => items.to_vec(),
                    None => vec![None; {slots}(object.clone())?.max(0) as usize],
                };
                let n = agreed(k, &there, true)?;
                let mut filled = Vec::new();
                for i in 0..n {
                    match slot_in(k, i, &there[i]) {
                        Ok(()) if there[i].is_some() => filled.push(i),
                        Ok(()) => {}
                        Err(e) => {
                            said(format!("{} at {:?} was broken: its slot {} couldn't be given to it, and isn't in its item: {}", id, pos, i, j::jdescribe(&e)));
                            {setSlotItem}(object.clone(), i as i32, {compound}()?)?;
                        }
                    }
                }
                let held = packed_of(&object, item, copies)?;
                lock(&PACKED).insert(pos, held.clone());
                // A slot is in the item when emptying it changes that; each is given back what it held.
                let whole = {slotsSeen}(n as i32)?;
                for i in 0..n {
                    {sawSlot}(object.clone(), whole.clone(), i as i32)?;
                }
                let taken = in_item(&object, filled, held, item, copies);
                {slotsBack}(object, whole)?;
                Ok(Some(taken?))
            }

            fn in_item(object: &j::Ref, filled: Vec<usize>, mut held: Compound, item: &str, copies: &str) -> j::JR<Vec<usize>> {
                let mut taken = Vec::new();
                for i in filled {
                    {setSlotItem}(object.clone(), i as i32, {compound}()?)?;
                    let without = packed_of(object, item, copies)?;
                    if without != held {
                        taken.push(i);
                        held = without;
                    }
                }
                Ok(taken)
            }

            /// The components of the item a block drops, as its Java's block entity gives them now (HorizonBridge.packed).
            fn packed_of(object: &j::Ref, item: &str, copies: &str) -> j::JR<Compound> {
                Ok(match from_java(&{packed}(object.clone(), text(item), text(copies))?)? {
                    Tag::Compound(mut stack) => match stack.remove(&JavaString::from("components")) {
                        Some(Tag::Compound(components)) => components,
                        _ => Compound::new(),
                    },
                    _ => Compound::new(),
                })
            }

            {SAVES}

            /// Horizon's server tick, its start (`post` false: NeoForge's ServerTickEvent.Pre, before any level ticks) or
            /// its end (`post`: .Post, after the last), `running` whether the world runs this tick (Horizon's
            /// `world_running`): the mod's listeners on the game's bus run (HorizonBridge.serverTick), `world` answering
            /// what they ask. The mod is loaded at the first, as it is before a server starts; the block entities
            /// Horizon dropped are let go first, as at a block entity's tick. At its end, what is left to write.
            pub fn server_tick(post: bool, running: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Ended {
                run(move || server_tick_here(post, running), world).unwrap_or_default()
            }

            fn server_tick_here(post: bool, running: bool) -> Ended {
                if let Err(e) = &*LOADED {
                    said(format!("the mod couldn't be loaded: {}", e));
                    return Ended::default();
                }
                // The server's tick events run on its thread.
                let _side = Side::enter(1);
                let mut kept = lock(&KEPT);
                tell(&mut kept);
                if !post {
                    TICKS.fetch_add(1, Ordering::Relaxed);
                    lock(&PACKED).clear();
                    // Those made since the last tick, by what asked for them (find): told they are loaded before any ticks, as a level does.
                    let mut fresh: Vec<[i32; 3]> = kept.iter().filter(|(_, k)| !k.loaded).map(|(pos, _)| *pos).collect();
                    fresh.sort();
                    for pos in fresh {
                        load(&mut kept, pos);
                    }
                }
                drop(kept);
                if let Err(e) = {serverTick}(post, running) {
                    said(format!("the server tick's {} stopped in the mod's Java: {}", if post { "end" } else { "start" }, j::jdescribe(&e)));
                }
                if !post {
                    return Ended::default();
                }
                let writes = save_due(&mut lock(&KEPT), false);
                Ended { writes, world: if TICKS.load(Ordering::Relaxed) % SAVE_EVERY == 0 { world_changed() } else { None } }
            }

            /// A level of Horizon's ticks: before it does (`post` false: NeoForge's LevelTickEvent.Pre) or after (.Post), the
            /// mod's listeners on the game's bus run (HorizonBridge.levelTick), `world` answering what they ask of that level.
            pub fn level_tick(post: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                run(move || level_tick_here(post), world);
            }

            fn level_tick_here(post: bool) {
                if let Err(e) = &*LOADED {
                    said(format!("the mod couldn't be loaded: {}", e));
                    return;
                }
                // A level ticks on the server's thread.
                let _side = Side::enter(1);
                if let Err(e) = {levelTick}(post) {
                    said(format!("the level tick's {} stopped in the mod's Java: {}", if post { "end" } else { "start" }, j::jdescribe(&e)));
                }
            }

            /// Horizon's data packs were read, as its world opens (`reload` false, before its chunks and players) or on
            /// /reload: the mod's Java takes from them, through `world`, what it had taken before (its recipes, its tags;
            /// the game's items the stand-ins weren't given), and the mod's listeners to that on the game's bus run
            /// (HorizonBridge.dataLoaded). The mod is loaded first, as it is before a server reads its data.
            pub fn data_loaded(reload: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                run(move || data_loaded_here(reload), world);
            }

            fn data_loaded_here(reload: bool) {
                if let Err(e) = &*LOADED {
                    said(format!("the mod couldn't be loaded: {}", e));
                    return;
                }
                if let Err(e) = {dataLoaded}(reload) {
                    said(format!("the data packs' reading stopped in the mod's Java: {}", j::jdescribe(&e)));
                }
                // The crafting recipes of the mod's own kinds, read while the world can say what its tags hold.
                *lock(&CRAFTED) = None;
                for (kind, recipe) in lock(&CRAFTING).iter() {
                    if let Err(e) = {craftingRead}(text(kind), text(recipe)) {
                        said(format!("a recipe of {} couldn't be read: {} ({})", kind, j::jdescribe(&e), recipe));
                    }
                }
            }

            {CRAFTS}

            /// How many of the stack saved as `stack` the item slot `slot` of the block entity at `pos` takes, as the
            /// mod's menu asks its slot: 0 for none; `world` answers what the Java asks (a tag's items). None when no block
            /// entity is kept there or the mod's API gives no answer. What the Java can't answer it takes none of.
            pub fn takes(pos: [i32; 3], slot: usize, stack: &Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<u32> {
                let stack = stack.clone();
                run(move || takes_here(pos, slot, &stack), world).flatten()
            }

            /// The bar the mod's item draws under the stack saved as `stack` (Horizon's own form), as its Java gives it
            /// (Item.isBarVisible, getBarWidth, getBarColor, which the item overrides): Some(None) when it draws none,
            /// Some(Some((width, colour))) when it does; `world` answers what the Java asks. None when its Java couldn't say
            /// (said once).
            pub fn item_bar(stack: &Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Option<(i32, u32)>> {
                let stack = stack.clone();
                run(move || item_bar_here(&stack), world).flatten()
            }

            fn item_bar_here(stack: &Compound) -> Option<Option<(i32, u32)>> {
                if LOADED.is_err() {
                    return None;
                }
                let tag = to_java(&Tag::Compound(stack.clone())).ok()?;
                match item_bar_of(tag) {
                    Ok(bar) => bar,
                    Err(e) => {
                        said(format!("{}: its bar couldn't be drawn: {}", item_id(stack), j::jdescribe(&e)));
                        None
                    }
                }
            }

            /// The mod's item's own lines in the tooltip of the stack saved as `stack` (Horizon's own form), each in the
            /// game's JSON text form, as its Java adds them (Item.appendHoverText, which the item overrides); `world`
            /// answers what the Java asks. Lines its code added before it threw are kept, and what it threw is said once.
            /// None when its Java couldn't give them.
            pub fn item_tooltip(stack: &Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Vec<String>> {
                let stack = stack.clone();
                run(move || item_tooltip_here(&stack), world).flatten()
            }

            fn item_tooltip_here(stack: &Compound) -> Option<Vec<String>> {
                if LOADED.is_err() {
                    return None;
                }
                let tag = to_java(&Tag::Compound(stack.clone())).ok()?;
                let text = match item_tooltip_of(tag) {
                    Ok(text) => text?,
                    Err(e) => {
                        said(format!("{}: its tooltip couldn't be made: {}", item_id(stack), j::jdescribe(&e)));
                        return None;
                    }
                };
                let mut lines = Vec::new();
                for line in text.split('\\n').filter(|l| !l.is_empty()) {
                    match line.strip_prefix('!') {
                        Some(stopped) => said(format!("{}: its tooltip stopped: {}", item_id(stack), stopped)),
                        None => lines.push(line.to_string()),
                    }
                }
                Some(lines)
            }

            /// A saved stack's item id, for what is said of it.
            fn item_id(stack: &Compound) -> String {
                match stack.get(&JavaString::from("id")) {
                    Some(Tag::String(id)) => String::from_utf16_lossy(&id.0),
                    _ => "an item".to_string(),
                }
            }

            {LOOKS}

            // ---- a machine used, its menu and the mod's own screen over it

            /// A UUID's two halves, as Java has them.
            fn halves(uuid: u128) -> (i64, i64) {
                ((uuid >> 64) as u64 as i64, uuid as u64 as i64)
            }

            {SCREENS}

            /// `player` uses the block of the mod's block entity at `pos`, nothing in their hand taking the use: what the mod's
            /// own code does with it (HorizonBridge.used), `flags` 1 they crouch, 2 their game mode is creative, 4 spectator;
            /// what is in their hands (each Horizon's own form of a saved stack, empty: nothing), where on it and on which face
            /// (Direction's number). Whether it took the use, whether a menu of the mod's is open now, for Horizon to open, and
            /// whether the mod has a screen of its own for it, how large (0 by 0: not known).
            /// None when no block entity is kept there or its Java couldn't say (said once): Horizon then does as it knows.
            #[allow(clippy::too_many_arguments)]
            pub fn used(pos: [i32; 3], player: Player, flags: i32, main: Compound, off: Compound, hit: [f64; 3], face: i32,
                world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<(bool, bool, Option<[i32; 2]>)> {
                run(move || used_here(pos, &player, flags, main, off, hit, face), world).flatten()
            }

            fn used_here(pos: [i32; 3], player: &Player, flags: i32, main: Compound, off: Compound, hit: [f64; 3], face: i32) -> Option<(bool, bool, Option<[i32; 2]>)> {
                if LOADED.is_err() {
                    return None;
                }
                let _side = Side::enter(1);
                let kept = lock(&KEPT);
                let k = kept.get(&pos)?;
                let (main, off) = (to_java(&Tag::Compound(main)).ok()?, to_java(&Tag::Compound(off)).ok()?);
                match used_of(k.object.clone(), player, flags, main, off, hit, face) {
                    Ok(answer) => answer.map(|a| {
                        let size = if a & 4 != 0 { Some(size_of(player.0).unwrap_or_default()) } else { None };
                        (a & 1 != 0, a & 2 != 0, size)
                    }),
                    Err(e) => {
                        said(format!("{} at {:?}: its use stopped in the mod's Java, Horizon opens its menu: {}", k.id, pos, j::jdescribe(&e)));
                        None
                    }
                }
            }

            /// What came of an item used (HorizonBridge.usedItem): its `result`; whether it opened a menu, and that menu's own screen's size
            /// when the mod has one; the slots of the player's inventory that hold something else now (None: nothing).
            pub struct UsedItem {
                pub result: i32,
                pub opened: Option<Option<[i32; 2]>>,
                pub changed: Vec<(u32, Option<Compound>)>,
            }

            /// A player uses what a hand holds, on the block at `at` or in the air, as `how` says, `who` them as they are with all they have (both
            /// HorizonBridge.usedItem's). None when the mod's Java can't say: Horizon's own goes on.
            pub fn used_item(how: i32, who: Compound, player: u128, at: [i32; 3], hit: [f64; 3], face: i32, inside: bool,
                world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<UsedItem> {
                run(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(1);
                    let done = to_java(&Tag::Compound(who)).and_then(|who| used_item_of(how, who, at, hit, face, inside)).and_then(|done| if done.is_none() { Ok(Tag::End) } else { from_java(&done) });
                    let mut done = match done {
                        Ok(Tag::Compound(done)) => done,
                        Ok(_) => return None,
                        Err(e) => {
                            said(format!("an item used at {:?} ({}) stopped in the mod's Java, Horizon's own goes on: {}", at, how, j::jdescribe(&e)));
                            return None;
                        }
                    };
                    let number = |c: &Compound, key: &str| if let Some(Tag::Int(n)) = c.get(&JavaString::from(key)) { *n } else { 0 };
                    let (result, opened) = (number(&done, "result"), number(&done, "opened"));
                    let changed = match done.remove(&JavaString::from("changed")) {
                        Some(Tag::Compound(all)) => all
                            .into_iter()
                            .filter_map(|(slot, stack)| {
                                let slot = String::from_utf16_lossy(&slot.0).parse().ok()?;
                                Some((slot, if let Tag::Compound(c) = stack { Some(c).filter(|c| !c.is_empty()) } else { None }))
                            })
                            .collect(),
                        _ => Vec::new(),
                    };
                    let opened = (opened & 2 != 0).then(|| (opened & 4 != 0).then(|| size_of(player).unwrap_or_default()));
                    Some(UsedItem { result, opened, changed })
                }, world)
                .flatten()
            }

            /// `player` clicked a slot of the mod's own menu that Horizon's has none of (a window's), told by a menu button's
            /// `number` (HorizonScreens.click's), `carried` on their cursor (Horizon's own form of a saved stack, empty: nothing): what
            /// is on it once the mod's menu did it, and what goes to their inventory. None when it is no such click.
            pub fn menu_clicked(player: u128, number: i32, carried: Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<(Compound, Vec<Compound>)> {
                run(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(1);
                    match to_java(&Tag::Compound(carried)).and_then(|carried| menu_clicked_of(player, number, carried)).and_then(|done| if done.is_none() { Ok(Tag::End) } else { from_java(&done) }) {
                        Ok(Tag::Compound(mut done)) => {
                            let on_cursor = match done.remove(&JavaString::from("carried")) {
                                Some(Tag::Compound(c)) => c,
                                _ => Compound::new(),
                            };
                            let given = match done.remove(&JavaString::from("given")) {
                                Some(Tag::List(all)) => all.into_iter().filter_map(|t| if let Tag::Compound(c) = t { Some(c) } else { None }).collect(),
                                _ => Vec::new(),
                            };
                            Some((on_cursor, given))
                        }
                        Ok(_) => None,
                        Err(e) => {
                            said(format!("a click on a slot stopped in the mod's Java: {}", j::jdescribe(&e)));
                            None
                        }
                    }
                }, world)
                .flatten()
            }

            /// `player` closed the menu of the mod's they had open, or Horizon couldn't open it.
            pub fn menu_closed(player: u128, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                run(move || {
                    if LOADED.is_err() {
                        return;
                    }
                    let _side = Side::enter(1);
                    if let Err(e) = menu_closed_of(player) {
                        said(format!("closing a menu stopped in the mod's Java: {}", j::jdescribe(&e)));
                    }
                }, world);
            }

            /// A piece of what the mod's screen draws, under its matrix (`scale`, then `at`), cut to `clip` (x0, y0, x1, y1).
            #[derive(Clone, Debug)]
            pub struct Drawn {
                pub scale: [f32; 2],
                pub at: [f32; 2],
                pub clip: Option<[i32; 4]>,
                pub what: Piece,
            }

            /// What it is, in the interface's pixels, its colours ARGB.
            #[derive(Clone, Debug)]
            pub enum Piece {
                /// A rectangle (x0, y0, x1, y1), from one colour at its top to another at its bottom.
                Fill([f32; 4], u32, u32),
                /// A texture's part, `mod:path.png` as the mod names it: where, then which (u0, v0, u1, v1, from 0 to 1).
                Texture(String, [f32; 4], [f32; 4], u32),
                /// A part of a sprite of the blocks' atlas (a fluid's), as the texture's.
                Atlas(String, [f32; 4], [f32; 4], u32),
                /// A sprite of the interface's atlas (x0, y0, x1, y1).
                Sprite(String, [f32; 4], u32),
                /// A text in the game's JSON form, its place, its colour, whether it has a shadow.
                Text(String, [f32; 2], u32, bool),
                /// A stack (as the game saves one): its place, whether its icon, whether what is over it, a text in place of its count.
                Item(Compound, [f32; 2], bool, bool, Option<String>),
                /// A tooltip's lines (JSON), its top left, its size.
                Tooltip(Vec<String>, [f32; 2], [i32; 2]),
            }

            /// A frame of the mod's own screen: what is under the slots of the menu and what is over them, in the order to draw it,
            /// where the Java puts the screen's corner, and whether it asks to be closed.
            #[derive(Default)]
            pub struct Frame {
                pub corner: [i32; 2],
                pub under: Vec<Drawn>,
                pub over: Vec<Drawn>,
                pub closes: bool,
            }

            /// Whether the screen open now couldn't be drawn: not asked again until it closes.
            static UNDRAWN: Mutex<bool> = Mutex::new(false);

            /// A frame of the mod's own screen over the menu `player` has open (HorizonBridge.screenFrame): the window's size and
            /// the mouse in the interface's pixels, the part of a tick gone, the client's ticks since the last frame, the keys held
            /// (GLFW's bits: shift 1, control 2, alt 4), the stack on the cursor (as Horizon saves one, empty: none); `world` answers
            /// what the Java asks (a text's width, a translation). None when the mod has no screen for it, or its Java couldn't draw it (said once).
            #[allow(clippy::too_many_arguments)]
            pub fn screen(player: u128, size: [i32; 2], mouse: [i32; 2], partial: f32, ticks: i32, held: i32, carried: Compound,
                world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Frame> {
                if *lock(&UNDRAWN) {
                    return None;
                }
                run(move || screen_here(player, size, mouse, partial, ticks, held, carried), world).flatten()
            }

            fn screen_here(player: u128, size: [i32; 2], mouse: [i32; 2], partial: f32, ticks: i32, held: i32, carried: Compound) -> Option<Frame> {
                if LOADED.is_err() {
                    return None;
                }
                // A screen is the client's.
                let _side = Side::enter(2);
                j::jdrawn();
                match to_java(&Tag::Compound(carried)).and_then(|carried| frame_of(player, size, mouse, partial, ticks, held, carried)) {
                    Ok(None) => None,
                    Ok(Some(closes)) => {
                        let drawn = j::jdrawn();
                        let corner = drawn.iter().find(|d| d.kind == 8).and_then(|d| d.numbers.first_chunk::<2>().copied()).unwrap_or_default();
                        let (under, over) = ordered(drawn);
                        Some(Frame { corner, under, over, closes })
                    }
                    Err(e) => {
                        j::jdrawn();
                        *lock(&UNDRAWN) = true;
                        said(format!("the mod's own screen stopped, the plain one is drawn: {}", j::jdescribe(&e)));
                        None
                    }
                }
            }

            /// What the player does over the mod's screen: `kind` 0 a button pressed (`which`), 1 let go, 2 the mouse moved with it
            /// held (`delta`), 3 the wheel (`delta`), 4 a key pressed (GLFW's number, and its scan code), 5 a character typed.
            /// Whether the screen took it: else it is Horizon's (a slot of the menu, Escape).
            pub fn input(kind: i32, mouse: [f64; 2], which: i32, scan: i32, delta: [f64; 2], held: i32, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> bool {
                if *lock(&UNDRAWN) {
                    return false;
                }
                run(move || {
                    if LOADED.is_err() {
                        return false;
                    }
                    let _side = Side::enter(2);
                    let took = input_of(kind, mouse, which, scan, delta, held);
                    j::jdrawn();
                    took.unwrap_or_else(|e| {
                        said(format!("what the player did over the mod's screen stopped in its Java: {}", j::jdescribe(&e)));
                        false
                    })
                }, world).unwrap_or(false)
            }

            /// Horizon closed the screen.
            pub fn screen_closed(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                *lock(&UNDRAWN) = false;
                run(|| {
                    if LOADED.is_err() {
                        return;
                    }
                    let _side = Side::enter(2);
                    if let Err(e) = screen_closed_of() {
                        said(format!("closing the mod's screen stopped in its Java: {}", j::jdescribe(&e)));
                    }
                }, world);
            }

            /// A quad of any slant as rectangles half a pixel high, each as wide as it is there: Horizon's interface draws nothing turned.
            fn bands(corners: [[f32; 2]; 4]) -> Vec<[f32; 4]> {
                const HIGH: f32 = 0.5;
                let (top, bottom) = corners.iter().fold((f32::MAX, f32::MIN), |(t, b), c| (t.min(c[1]), b.max(c[1])));
                let mut out = Vec::new();
                let mut y = (top / HIGH).floor() * HIGH;
                // A screen is at most some thousands of pixels high: what is further isn't drawn.
                while y < bottom && out.len() < 4096 {
                    let (above, below) = (y.max(top), (y + HIGH).min(bottom));
                    let (mut left, mut right) = (f32::MAX, f32::MIN);
                    for i in 0..4 {
                        let ([x0, y0], [x1, y1]) = (corners[i], corners[(i + 1) % 4]);
                        for at in [above, below] {
                            if (y0 - at) * (y1 - at) <= 0.0 && y0 != y1 {
                                let x = x0 + (x1 - x0) * (at - y0) / (y1 - y0);
                                (left, right) = (left.min(x), right.max(x));
                            }
                        }
                        if y0 >= above && y0 <= below {
                            (left, right) = (left.min(x0), right.max(x0));
                        }
                    }
                    if left < right {
                        out.push([left, above, right, below]);
                    }
                    y += HIGH;
                }
                out
            }

            /// What was drawn before the slots and after them, each from the furthest to the nearest (its depth, kept in the order
            /// drawn among equals), as the graphics card shows them: what is drawn over all that is there already comes then.
            fn ordered(drawn: Vec<j::JDraw>) -> (Vec<Drawn>, Vec<Drawn>) {
                let mut parts: [Vec<(f32, Drawn)>; 2] = [Vec::new(), Vec::new()];
                let (mut part, mut clips, mut nearest) = (0, Vec::new(), f32::MIN);
                for d in drawn {
                    match d.kind {
                        5 => {
                            clips.push([0, 1, 2, 3].map(|i| d.numbers.get(i).copied().unwrap_or(0)));
                            continue;
                        }
                        6 => {
                            clips.pop();
                            continue;
                        }
                        8 => {
                            part = 1;
                            nearest = f32::MIN;
                            continue;
                        }
                        _ => {}
                    }
                    let Some(&[sx, turned, turned_too, sy, x, y, z]) = d.matrix.first_chunk::<7>() else {
                        continue;
                    };
                    if turned != 0.0 || turned_too != 0.0 {
                        said("a piece of the mod's screen is turned: not drawn".to_string());
                        continue;
                    }
                    let place = |i: usize| d.places.get(i).copied().unwrap_or(0.0);
                    let color = |i: usize| d.numbers.get(i).copied().unwrap_or(-1) as u32;
                    let text = || d.text.as_ref().map(|t| String::from_utf16_lossy(t)).unwrap_or_default();
                    let rect = [place(0), place(1), place(2), place(3)];
                    let of = [place(5), place(6), place(7), place(8)];
                    let (depth, what) = match d.kind {
                        0 => (z + place(4), Piece::Fill(rect, color(0), color(1))),
                        1 => (z + place(4), Piece::Texture(text(), rect, of, color(0))),
                        2 => (z, Piece::Text(text(), [rect[0], rect[1]], color(0), color(1) == 1)),
                        3 => {
                            let Ok(Tag::Compound(stack)) = from_java(&d.stack) else {
                                continue;
                            };
                            let given = d.text.as_ref().map(|t| String::from_utf16_lossy(t));
                            (z, Piece::Item(stack, [rect[0], rect[1]], color(0) & 1 != 0, color(0) & 2 != 0, given))
                        }
                        4 => (z + 400.0, Piece::Tooltip(text().lines().map(str::to_string).collect(), [rect[0], rect[1]], [color(0) as i32, color(1) as i32])),
                        7 => (z + place(4), Piece::Sprite(text(), rect, color(0))),
                        9 => (z + place(4), Piece::Atlas(text(), rect, of, color(0))),
                        10 => {
                            let depth = z + place(8);
                            nearest = nearest.max(depth);
                            let corners = [0, 2, 4, 6].map(|i| [place(i), place(i + 1)]);
                            for rect in bands(corners) {
                                parts[part].push((depth, Drawn { scale: [sx, sy], at: [x, y], clip: clips.last().copied(), what: Piece::Fill(rect, color(0), color(0)) }));
                            }
                            continue;
                        }
                        _ => continue,
                    };
                    let depth = if d.kind == 0 && d.numbers.get(2) == Some(&1) { depth.max(nearest) } else { depth };
                    nearest = nearest.max(depth);
                    parts[part].push((depth, Drawn { scale: [sx, sy], at: [x, y], clip: clips.last().copied(), what }));
                }
                let [mut under, mut over] = parts;
                under.sort_by(|a, b| a.0.total_cmp(&b.0));
                over.sort_by(|a, b| a.0.total_cmp(&b.0));
                (under.into_iter().map(|d| d.1).collect(), over.into_iter().map(|d| d.1).collect())
            }

            /// The text the mod's energy gauge shows while the cursor is over it, for `energy` of `max` (the mod's own GUI's,
            /// through the glue for its API), in the language `world` gives texts in (the mod's Java asks "text key" for
            /// each one it wasn't given: "=" and the text, or "-" when that language has none). None when the mod has no
            /// such text or its Java couldn't give it.
            pub fn energy_text(energy: i64, max: i64, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<String> {
                run(move || energy_text_here(energy, max), world).flatten()
            }

            fn energy_text_here(energy: i64, max: i64) -> Option<String> {
                if LOADED.is_err() {
                    return None;
                }
                match energy_text_of(energy, max) {
                    Ok(text) => text,
                    Err(e) => {
                        said(format!("the energy gauge's text couldn't be made: {}", j::jdescribe(&e)));
                        None
                    }
                }
            }

            fn takes_here(pos: [i32; 3], slot: usize, stack: &Compound) -> Option<u32> {
                if LOADED.is_err() {
                    return None;
                }
                let kept = lock(&KEPT);
                let k = kept.get(&pos)?;
                let tag = to_java(&Tag::Compound(stack.clone())).ok()?;
                match takes_of(&k.object, slot, tag) {
                    Ok(n) => n.map(|n| n.max(0) as u32),
                    Err(e) => {
                        said(format!("{} at {:?}: whether its slot {} takes a stack couldn't be answered: {}", k.id, pos, slot, j::jdescribe(&e)));
                        Some(0)
                    }
                }
            }

            {GLUE}

            /// Horizon's slots changed there since they last agreed with the Java's, given to the Java (HorizonBridge.slotChanged):
            /// how many slots the two share.
            fn sync_in(k: &mut Kept, items: &[Option<Compound>]) -> j::JR<usize> {
                let n = agreed(k, items, false)?;
                for i in 0..n {
                    slot_in(k, i, &items[i])?;
                }
                Ok(n)
            }

            /// The key a compound has once Horizon's slots and the Java's have agreed: Horizon's are then the truth as it is loaded, empty ones
            /// too. A compound without it (another game's world, `/setblock` with data) may hold what Horizon has none of yet.
            const SLOTS_SHARED: &str = "horizon:slots";

            /// How many slots Horizon and the Java share. Made just now, its Java may hold its slots already, from its compound:
            /// Horizon's then say what changed since (`all`: those it has nothing in too); or from the stack it was placed from, and
            /// Horizon has none of them yet.
            fn agreed(k: &mut Kept, items: &[Option<Compound>], all: bool) -> j::JR<usize> {
                if items.is_empty() {
                    return Ok(0);
                }
                let n = ({slots}(k.object.clone())?.max(0) as usize).min(items.len());
                if k.java.is_none() || k.horizon.len() != n {
                    k.java = {slotsSeen}(n as i32)?;
                    k.horizon = vec![None; n];
                    let all = all || k.saved.contains_key(&JavaString::from(SLOTS_SHARED));
                    for i in 0..n {
                        if all || items[i].is_some() {
                            k.horizon[i] = java_item(&k.object, i)?;
                            if items[i] == k.horizon[i] {
                                {sawSlot}(k.object.clone(), k.java.clone(), i as i32)?;
                            }
                        }
                    }
                }
                Ok(n)
            }

            /// Horizon's slot `i`, given to the Java where it isn't what they agreed on.
            fn slot_in(k: &mut Kept, i: usize, item: &Option<Compound>) -> j::JR<()> {
                if item != &k.horizon[i] {
                    let tag = |c: &Option<Compound>| to_java(&Tag::Compound(c.clone().unwrap_or_default()));
                    {slotChanged}(k.object.clone(), k.java.clone(), i as i32, tag(&k.horizon[i])?, tag(item)?)?;
                    k.horizon[i] = item.clone();
                }
                Ok(())
            }

            /// The Java's slots it changed since they last agreed with Horizon's, each its stack as it saves it.
            fn sync_out(k: &mut Kept, n: usize) -> j::JR<Vec<(usize, Option<Compound>)>> {
                let mut changed = Vec::new();
                if n == 0 {
                    return Ok(changed);
                }
                let mut i = {changedSlot}(k.object.clone(), k.java.clone(), 0)?;
                while i >= 0 {
                    changed.push((i as usize, java_item(&k.object, i as usize)?));
                    i = {changedSlot}(k.object.clone(), k.java.clone(), i + 1)?;
                }
                Ok(changed)
            }

            /// The Java's slot `i`, its stack saved as the game saves one (ItemStack.saveOptional): None when empty.
            fn java_item(object: &j::Ref, i: usize) -> j::JR<Option<Compound>> {
                Ok(match from_java(&{slotItem}(object.clone(), i as i32)?)? {
                    Tag::Compound(c) if !c.is_empty() => Some(c),
                    _ => None,
                })
            }

            /// The configs the mod registers (ModContainer.registerConfig), each its kind ("common", "client", "server",
            /// "startup"), its file in `config/` and the text of a new one, as NeoForge writes it: the mod is loaded
            /// first, as when the game starts.
            pub fn configs() -> Vec<(String, String, String)> {
                run(configs_here, &mut |_| None).unwrap_or_default()
            }

            fn configs_here() -> Vec<(String, String, String)> {
                if let Err(e) = &*LOADED {
                    said(format!("the mod couldn't be loaded: {}", e));
                    return Vec::new();
                }
                let string = |r: j::JR<j::Ref>| r.ok().and_then(|s| j::jbridge_units(&s)).map(|u| String::from_utf16_lossy(&u));
                let n = match {configCount}() {
                    Ok(n) => n,
                    Err(e) => {
                        said(format!("the mod's configs couldn't be listed: {}", j::jdescribe(&e)));
                        return Vec::new();
                    }
                };
                let mut out = Vec::new();
                for i in 0..n {
                    match (string({configKind}(i)), string({configFile}(i)), string({configText}(i))) {
                        (Some(kind), Some(file), Some(text)) => out.push((kind, file, text)),
                        _ => said(format!("the mod's config {} couldn't be written", i)),
                    }
                }
                out
            }

            /// A config file of the mod's read (`reloading`: read again after it changed): the mod's values from its
            /// text, then ModConfigEvent.Loading (or Reloading) on its bus. False when the mod registers no such file.
            pub fn config(file: &str, content: &str, reloading: bool) -> bool {
                let (file, content) = (file.to_string(), content.to_string());
                run(move || config_here(&file, &content, reloading), &mut |_| None).unwrap_or(false)
            }

            fn config_here(file: &str, content: &str, reloading: bool) -> bool {
                if let Err(e) = &*LOADED {
                    said(format!("the mod couldn't be loaded: {}", e));
                    return false;
                }
                match {configLoad}(text(file), text(content), reloading) {
                    Ok(found) => found,
                    Err(e) => {
                        said(format!("its config {} couldn't be read: {}", file, j::jdescribe(&e)));
                        false
                    }
                }
            }

            thread_local! {
                /// Whether this thread is waiting for the mod's Java (run).
                static WAITING: std::cell::Cell<bool> = const { std::cell::Cell::new(false) };
            }

            /// `job` on the mod's Java thread, `world` answering what it asks: its result, or None when the thread stopped, or
            /// when this thread already waits for it (Horizon calling back in the middle of an answer), what it runs keeping block entities.
            fn run<R: Send + 'static>(job: impl FnOnce() -> R + Send + 'static, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<R> {
                if WAITING.with(|w| w.get()) {
                    said("Horizon called the mod's Java while it was answering it: that call isn't run".to_string());
                    return None;
                }
                run_within(job, world)
            }

            /// As run, in the middle of an answer too: the Java thread runs it there and then (Reply::Run). It may ask of the world, not
            /// take the block entities kept (KEPT), which what it is in the middle of may hold.
            fn run_within<R: Send + 'static>(job: impl FnOnce() -> R + Send + 'static, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<R> {
                struct Waiting(bool);
                impl Drop for Waiting {
                    fn drop(&mut self) {
                        WAITING.with(|w| w.set(self.0));
                    }
                }
                let within = Waiting(WAITING.with(|w| w.replace(true)));
                let _turn = if within.0 { None } else { Some(lock(&TURN)) };
                let thread = {
                    let mut thread = lock(&THREAD);
                    if thread.is_none() {
                        *thread = spawn().map(Arc::new);
                    }
                    thread.clone()
                };
                let job: Job = Box::new(move || Box::new(job()) as Box<dyn std::any::Any + Send>);
                let result = thread.ok_or(()).and_then(|t| {
                    let sent = if within.0 { t.answers.send(Reply::Run(job)).is_ok() } else { t.jobs.send(job).is_ok() };
                    if !sent {
                        return Err(());
                    }
                    loop {
                        // Not held while it is answered: what it is answered with may run another within.
                        let said = next(&lock(&t.told), 200);
                        match said {
                            Some(Told::Ask(question)) => t.answers.send(Reply::Answer(world(&question))).map_err(|_| ())?,
                            Some(Told::Done(done)) => return Ok(done),
                            None => return Err(()),
                        }
                    }
                });
                match result {
                    Ok(done) => done.downcast::<R>().ok().map(|r| *r),
                    Err(()) => {
                        said("the mod's Java thread stopped: it is started again at the next call".to_string());
                        *lock(&THREAD) = None;
                        None
                    }
                }
            }

            /// The tick itself, on the Java thread. `given` None: the block entity is as its last tick left it; None comes back when that
            /// isn't enough, its block entity let go since or placed anew.
            fn tick_here(pos: [i32; 3], given: Option<&Given>, energy: bool, drawn: bool) -> Option<Ticked> {
                let mut out = Ticked::default();
                if let Err(e) = &*LOADED {
                    said(format!("the mod couldn't be loaded: {}", e));
                    return Some(out);
                }
                if given.is_none() && lock(&PLACED).contains_key(&pos) {
                    return None;
                }
                // A block entity ticks on the server's thread.
                let _side = Side::enter(1);
                let placed = lock(&PLACED).remove(&pos);
                let mut kept = lock(&KEPT);
                tell(&mut kept);
                let fresh = placed.is_some() || kept.get(&pos).is_none_or(|k| given.is_some_and(|g| k.id != g.id || k.saved != g.nbt));
                let mut late = None;
                if fresh {
                    let Given { block, id, nbt, .. } = given?;
                    // What its Java was once its chunk had been saved, if it went while it still ticked.
                    late = take_late(id, pos, nbt, placed.is_some());
                    forget(&mut kept, pos);
                    match make(block, id, pos, late.as_ref().unwrap_or(nbt), placed.as_ref()) {
                        Ok(Some(k)) => {
                            kept.insert(pos, k);
                        }
                        Ok(None) => {
                            said(format!("{} at {:?}: its block {} made no block entity", id, pos, block));
                            return Some(out);
                        }
                        Err(e) => {
                            said(format!("{} at {:?} couldn't be made: {}", id, pos, j::jdescribe(&e)));
                            return Some(out);
                        }
                    }
                }
                let Some(k) = kept.get_mut(&pos) else {
                    return Some(out);
                };
                if !k.loaded && !load(&mut kept, pos) {
                    return Some(out);
                }
                let Some(k) = kept.get_mut(&pos) else {
                    return Some(out);
                };
                if k.ticker.is_none() {
                    return Some(out);
                }
                let id = k.id.clone();
                let n = match given {
                    Some(given) => match sync_in(k, &given.items) {
                        Ok(n) => {
                            k.slots = given.items.len();
                            n
                        }
                        Err(e) => {
                            said(format!("{} at {:?}: its item slots couldn't be given to it: {}", id, pos, j::jdescribe(&e)));
                            forget(&mut kept, pos);
                            return Some(out);
                        }
                    },
                    // Horizon's are as they were: the Java's own are looked at after its tick.
                    None => {
                        let n = {slots}(k.object.clone()).map_or(0, |n| n.max(0) as usize).min(k.slots);
                        if n != k.horizon.len() {
                            return None;
                        }
                        n
                    }
                };
                if let Err(e) = {tickWith}(k.ticker.clone(), k.object.clone()) {
                    // The game would stop the server with a crash report; here the block entity is made again from its
                    // compound at the next tick, and what it threw is said once.
                    said(format!("{} at {:?} threw: {}", id, pos, j::jdescribe(&e)));
                    forget(&mut kept, pos);
                    return Some(out);
                }
                (k.ticked, k.unsaved, k.drawn) = (TICKS.load(Ordering::Relaxed), true, drawn);
                // Its compound: its Java as the server's last tick left it, when that was saved then (save_due).
                if let Some(next) = k.next.take() {
                    k.saved = next;
                    out.nbt = Some(k.saved.clone());
                } else if late.is_some() {
                    out.nbt = Some(k.saved.clone());
                }
                match sync_out(k, n) {
                    Ok(changed) => out.items = changed,
                    Err(e) => said(format!("{} at {:?}: its item slots couldn't be read: {}", id, pos, j::jdescribe(&e))),
                }
                if energy {
                    match energy_of(&k.object) {
                        Ok(e) => out.energy = e,
                        Err(e) => said(format!("{} at {:?}: its energy couldn't be read: {}", id, pos, j::jdescribe(&e))),
                    }
                }
                Some(out)
            }

            /// What happened since the Java's last turn, told in its order, of the block entities it keeps: one whose block was
            /// removed goes (HorizonBridge.removed: the block's onRemove, then its setRemoved, as the game runs them; a cable
            /// leaves its network), and so does one whose chunk was unloaded (HorizonBridge.unloaded: onChunkUnloaded, then
            /// setRemoved); one beside a block that changed is told by its block (HorizonBridge.besideChanged).
            fn tell(kept: &mut HashMap<[i32; 3], Kept>) {
                adopt(kept);
                for (player, what) in std::mem::take(&mut *lock(&PLAYERS)) {
                    let (most, least) = ((player >> 64) as i64, player as i64);
                    let told = match what {
                        Ok(name) => {joined}(most, least, text(&name)),
                        Err(death) => {cloned}(most, least, death),
                    };
                    if let Err(e) = told {
                        said(format!("what happened to a player couldn't be told: {}", j::jdescribe(&e)));
                    }
                }
                let all = std::mem::take(&mut *lock(&HAPPENED));
                for (pos, what) in all {
                    let [x, y, z] = pos;
                    match (&what, kept.get_mut(&pos)) {
                        // Its chunk was saved before it went: what its Java is since is kept for when it comes back.
                        (Happened::Unloaded, Some(k)) => {
                            save_here(pos, k);
                            if let Some(after) = k.next.take() {
                                lock(&LATE).insert(pos, Late { id: k.id.clone(), before: k.saved.clone(), after });
                                lock(&DATA).1 = true;
                            }
                        }
                        (Happened::Removed(_), _) => {
                            if lock(&LATE).remove(&pos).is_some() {
                                lock(&DATA).1 = true;
                            }
                        }
                        _ => {}
                    }
                    let id = match (&what, kept.get(&pos)) {
                        (_, None) => continue,
                        (Happened::Beside(..), Some(k)) => k.id.clone(),
                        (_, Some(_)) => kept.remove(&pos).map(|k| k.id).unwrap_or_default(),
                    };
                    let (told, how) = match what {
                        Happened::Removed(moved) => ({removed}(x, y, z, moved), "removal"),
                        Happened::Unloaded => ({unloaded}(x, y, z), "chunk's unloading"),
                        Happened::Beside(block, from, moved) => ({besideChanged}(x, y, z, text(&block), from[0], from[1], from[2], moved), "neighbour's change"),
                    };
                    if let Err(e) = told {
                        said(format!("{} at {:?}: its {} stopped in the mod's Java: {}", id, pos, how, j::jdescribe(&e)));
                    }
                    adopt(kept);
                }
            }

            /// The block entity kept at `pos`, if any, let go here and in its level (HorizonBridge.forget): another is made.
            /// The block entity kept there told it is loaded, and its ticker asked for; let go when it can't be.
            fn load(kept: &mut HashMap<[i32; 3], Kept>, pos: [i32; 3]) -> bool {
                let Some(k) = kept.get_mut(&pos) else {
                    return false;
                };
                match {onLoad}(k.object.clone()).and_then(|()| {ticker}(k.object.clone())) {
                    Ok(ticker) => {
                        k.ticker = ticker;
                        k.loaded = true;
                        true
                    }
                    Err(e) => {
                        said(format!("{} at {:?} couldn't be made: {}", k.id, pos, j::jdescribe(&e)));
                        forget(kept, pos);
                        false
                    }
                }
            }

            fn forget(kept: &mut HashMap<[i32; 3], Kept>, pos: [i32; 3]) {
                if kept.remove(&pos).is_some() {
                    if let Err(e) = {forget}(pos[0], pos[1], pos[2]) {
                        said(format!("the block entity at {:?} couldn't be let go in its level: {}", pos, j::jdescribe(&e)));
                    }
                }
            }

            /// The mod's block entity for this place, as a server makes one: loaded from Horizon's compound when that holds
            /// anything (with its id and position, as the game's saved one has them), then in its level, which finds it there
            /// from now on; the stack its block was just placed from gives it its components (`placed`), what it can't take
            /// said. Its first tick tells it that it is loaded (tick_here).
            fn make(block: &str, id: &str, pos: [i32; 3], nbt: &Compound, placed: Option<&(Compound, Option<Player>)>) -> j::JR<Option<Kept>> {
                let mut loaded = None;
                if !nbt.is_empty() {
                    let mut whole = nbt.clone();
                    whole.insert(JavaString::from("id"), Tag::String(JavaString::from(id)));
                    whole.insert(JavaString::from("x"), Tag::Int(pos[0]));
                    whole.insert(JavaString::from("y"), Tag::Int(pos[1]));
                    whole.insert(JavaString::from("z"), Tag::Int(pos[2]));
                    loaded = to_java(&Tag::Compound(whole))?;
                }
                let object = {make}(text(block), pos[0], pos[1], pos[2], loaded)?;
                if object.is_none() {
                    return Ok(None);
                }
                {keep}(object.clone())?;
                if let Some((stack, player)) = placed {
                    let given = to_java(&Tag::Compound(stack.clone())).and_then(|tag| {applyStack}(object.clone(), tag));
                    if let Err(e) = given {
                        said(format!("{} at {:?}: the components of the stack it was placed from couldn't be given to it: {}", id, pos, j::jdescribe(&e)));
                    }
                    let (uuid, name) = player.clone().unwrap_or_default();
                    let told = to_java(&Tag::Compound(stack.clone()))
                        .and_then(|tag| {placedBy}(object.clone(), tag, player.is_some(), (uuid >> 64) as i64, uuid as i64, text(&name)));
                    if let Err(e) = told {
                        said(format!("{} at {:?}: what its block does once placed stopped in the mod's Java: {}", id, pos, j::jdescribe(&e)));
                    }
                }
                Ok(Some(Kept { id: id.to_string(), object, ticker: None, loaded: false, saved: nbt.clone(), keys: BTreeSet::new(), next: None, ticked: 0, unsaved: true, new: true,
                    drawn: false, horizon: Vec::new(), java: None, slots: 0 }))
            }

            /// A tag of Horizon's as the mod's.
            pub fn to_java(tag: &Tag) -> j::JR<j::Ref> {
                Ok(match tag {
                    Tag::End => None,
                    Tag::Byte(v) => {byteTag}(*v as i32)?,
                    Tag::Short(v) => {shortTag}(*v as i32)?,
                    Tag::Int(v) => {intTag}(*v)?,
                    Tag::Long(v) => {longTag}(*v)?,
                    Tag::Float(bits) => {floatTag}(f32::from_bits(*bits))?,
                    Tag::Double(bits) => {doubleTag}(f64::from_bits(*bits))?,
                    Tag::String(s) => {stringTag}(j::jbridge_string(&s.0))?,
                    Tag::ByteArray(v) => {
                        let a = {bytes}(v.len() as i32)?;
                        for (i, b) in v.iter().enumerate() {
                            {setByte}(a.clone(), i as i32, *b as i8 as i32)?;
                        }
                        {byteArray}(a)?
                    }
                    Tag::IntArray(v) => {
                        let a = {ints}(v.len() as i32)?;
                        for (i, x) in v.iter().enumerate() {
                            {setInt}(a.clone(), i as i32, *x)?;
                        }
                        {intArray}(a)?
                    }
                    Tag::LongArray(v) => {
                        let a = {longs}(v.len() as i32)?;
                        for (i, x) in v.iter().enumerate() {
                            {setLong}(a.clone(), i as i32, *x)?;
                        }
                        {longArray}(a)?
                    }
                    Tag::List(items) => {
                        let list = {list}()?;
                        // A list of several kinds, which Minecraft 26.3's NBT has and 1.21.1's hasn't: as 1.21.1 writes one, what
                        // isn't a compound in a compound of its own, under no name.
                        let mixed = items.iter().any(|item| std::mem::discriminant(item) != std::mem::discriminant(&items[0]));
                        for item in items {
                            let mut element = to_java(item)?;
                            if mixed && !matches!(item, Tag::Compound(_)) {
                                let wrapped = {compound}()?;
                                {put}(wrapped.clone(), j::jbridge_string(&[]), element)?;
                                element = wrapped;
                            }
                            {add}(list.clone(), element)?;
                        }
                        list
                    }
                    Tag::Compound(c) => {
                        let compound = {compound}()?;
                        for (key, value) in c {
                            let element = to_java(value)?;
                            {put}(compound.clone(), j::jbridge_string(&key.0), element)?;
                        }
                        compound
                    }
                })
            }

            /// A tag of the mod's as Horizon's.
            pub fn from_java(tag: &j::Ref) -> j::JR<Tag> {
                if tag.is_none() {
                    return Ok(Tag::End);
                }
                let units = |s: j::Ref| JavaString(j::jbridge_units(&s).unwrap_or_default());
                Ok(match {kind}(tag.clone())? {
                    1 => Tag::Byte({asInt}(tag.clone())? as i8),
                    2 => Tag::Short({asInt}(tag.clone())? as i16),
                    3 => Tag::Int({asInt}(tag.clone())?),
                    4 => Tag::Long({asLong}(tag.clone())?),
                    5 => Tag::Float({asFloat}(tag.clone())?.to_bits()),
                    6 => Tag::Double({asDouble}(tag.clone())?.to_bits()),
                    7 => {
                        let n = {size}(tag.clone())?;
                        let mut v = Vec::with_capacity(n as usize);
                        for i in 0..n {
                            v.push({asInt}({at}(tag.clone(), i)?)? as u8);
                        }
                        Tag::ByteArray(v)
                    }
                    8 => Tag::String(units({text}(tag.clone())?)),
                    9 => {
                        let n = {size}(tag.clone())?;
                        let mut v = Vec::with_capacity(n as usize);
                        for i in 0..n {
                            v.push(match from_java(&{at}(tag.clone(), i)?)? {
                                // One of several kinds, as 1.21.1 writes it (to_java).
                                Tag::Compound(mut c) if c.len() == 1 && c.keys().next().is_some_and(|k| k.0.is_empty()) => c.pop_first().map_or(Tag::End, |(_, only)| only),
                                element => element,
                            });
                        }
                        Tag::List(v)
                    }
                    10 => {
                        let n = {size}(tag.clone())?;
                        let mut c = Compound::new();
                        for i in 0..n {
                            let key = {keyAt}(tag.clone(), i)?;
                            let value = from_java(&{get}(tag.clone(), key.clone())?)?;
                            c.insert(units(key), value);
                        }
                        Tag::Compound(c)
                    }
                    11 => {
                        let n = {size}(tag.clone())?;
                        let mut v = Vec::with_capacity(n as usize);
                        for i in 0..n {
                            v.push({asInt}({at}(tag.clone(), i)?)?);
                        }
                        Tag::IntArray(v)
                    }
                    12 => {
                        let n = {size}(tag.clone())?;
                        let mut v = Vec::with_capacity(n as usize);
                        for i in 0..n {
                            v.push({asLong}({at}(tag.clone(), i)?)?);
                        }
                        Tag::LongArray(v)
                    }
                    _ => Tag::End,
                })
            }
            """;
}
