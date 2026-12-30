package horizonneo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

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
            new String[] {"capabilities", "(Z)V"},
            new String[] {"here", "(Ljava/lang/String;)V"},
            new String[] {"dist", "(Z)V"},
            new String[] {"to", "(Ljava/lang/String;)V"},
            new String[] {"serverTick", "(ZZ)V"},
            new String[] {"levelTick", "(Z)V"},
            new String[] {"turnEnded", "()V"},
            new String[] {"serverStarted", "(Lnet/minecraft/nbt/CompoundTag;)V"},
            new String[] {"serverStopping", "()V"},
            new String[] {"serverStopped", "()V"},
            new String[] {"savedData", "()Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"told", "()Z"},
            new String[] {"dataLoaded", "(Z)V"},
            new String[] {"dataReceived", "()V"},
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
            new String[] {"sideItems", "(Lnet/minecraft/world/level/block/entity/BlockEntity;IIILnet/minecraft/nbt/CompoundTag;I)I"},
            new String[] {"sideMoves", "(Lnet/minecraft/world/level/block/entity/BlockEntity;IIILnet/minecraft/nbt/CompoundTag;I)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"sideHolds", "(Lnet/minecraft/world/level/block/entity/BlockEntity;I)Lnet/minecraft/nbt/CompoundTag;"},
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

    /** HorizonMekanism's method for a machine's tick on the client, called for those near the player when the translation has it. */
    static final String[] GLUE_TICK = {"glueClientTick", "clientTick", "(Lnet/minecraft/world/level/block/entity/BlockEntity;)V"};

    /** And what its client is given of what its server sends. */
    static final String[] GLUE_CLIENT = {"glueClient", "client", "()V"};

    /**
     * HorizonBridge's methods for the mod's items' looks, called when the translation has them, by the placeholder each
     * fills: without one, the module gives none of what it answers.
     */
    static final List<String[]> LOOKS = List.of(
            new String[] {"itemBar", "(Lnet/minecraft/nbt/CompoundTag;)J"},
            new String[] {"itemTooltipOver", "(Lnet/minecraft/nbt/CompoundTag;Z)Ljava/lang/String;"});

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

    /** HorizonBridge's methods for what other mods ask of its energy and its tanks, called when the translation has them all: without them, none is offered. */
    static final List<String[]> SHARES = List.of(
            new String[] {"sideEnergy", "(IIIIII)I"},
            new String[] {"sideTanks", "(IIII)Ljava/lang/String;"},
            new String[] {"sideFluids", "(IIIIIILjava/lang/String;I)I"});

    /** HorizonBridge's methods for what else one does with an item of the mod's, called when the translation has them all. */
    static final List<String[]> CARRIED = List.of(
            new String[] {"stackSays", "(ILnet/minecraft/nbt/CompoundTag;Ljava/lang/String;)I"},
            new String[] {"itemDoes", "(IJJLjava/lang/String;IIILjava/lang/String;III)I"},
            new String[] {"slotNow", "(JJLjava/lang/String;I)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"attributes", "(Lnet/minecraft/nbt/CompoundTag;Ljava/lang/String;)Ljava/lang/String;"},
            new String[] {"enchantments", "(Lnet/minecraft/nbt/CompoundTag;)Ljava/lang/String;"},
            new String[] {"anvil", "(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/nbt/CompoundTag;Ljava/lang/String;Z)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"payload", "(JJLjava/lang/String;Ljava/lang/String;Z)V"},
            new String[] {"clientOf", "(JJLjava/lang/String;Z)V"},
            new String[] {"clientSees", "(III)Z"},
            new String[] {"clientSlots", "(Lnet/minecraft/nbt/CompoundTag;)V"},
            new String[] {"guests", "(I)V"},
            new String[] {"entityShown", "(JJLjava/lang/String;IZ)V"},
            new String[] {"chunkSent", "(JJLjava/lang/String;Ljava/lang/String;)V"},
            new String[] {"dispensed", "()Ljava/lang/String;"},
            new String[] {"dispense", "(Lnet/minecraft/nbt/CompoundTag;III)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"breaking", "(JJLjava/lang/String;III)F"},
            new String[] {"commands", "()Ljava/lang/String;"},
            new String[] {"heard", "()Ljava/lang/String;"},
            new String[] {"event", "(Ljava/lang/String;Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"menusOpened", "()Ljava/lang/String;"},
            new String[] {"menuLayout", "(JJ)Ljava/lang/String;"},
            new String[] {"menuClick", "(JJIIILnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"menuShown", "(JJZ)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"entityInteracts", "(ILnet/minecraft/nbt/CompoundTag;DDD)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"itemDrawn", "(Lnet/minecraft/nbt/CompoundTag;Ljava/lang/String;I)Z"},
            new String[] {"itemMade", "(Lnet/minecraft/nbt/CompoundTag;Ljava/lang/String;ZZII)Z"},
            new String[] {"itemNumbers", "(Lnet/minecraft/nbt/CompoundTag;ZZII)Ljava/lang/String;"},
            new String[] {"ticketControllers", "()Ljava/lang/String;"},
            new String[] {"validateTickets", "(Ljava/lang/String;Ljava/lang/String;)V"},
            new String[] {"command", "(JJLjava/lang/String;IDDDLjava/lang/String;Ljava/lang/String;)Ljava/lang/String;"});

    /** HorizonBridge's methods for the entities of the mod's own types, called when the translation has them all: without them, none ticks. */
    static final List<String[]> ENTITIES = List.of(
            new String[] {"entityTick", "(I)Lnet/minecraft/nbt/CompoundTag;"},
            new String[] {"entityLeft", "(I)V"},
            new String[] {"entitySaves", "()Lnet/minecraft/nbt/CompoundTag;"});

    /** HorizonBridge's methods for what the mod's own renderers draw in the world, called when the translation has them all: without them, nothing of it is drawn. */
    static final List<String[]> DRAWS = List.of(
            new String[] {"clientLoad", "()Ljava/lang/String;"},
            new String[] {"clientFrame", "(JJDDDFFFI)V"},
            new String[] {"clientBlock", "(Lnet/minecraft/world/level/block/entity/BlockEntity;FI)Z"},
            new String[] {"clientAnimate", "(Lnet/minecraft/world/level/block/entity/BlockEntity;)V"},
            new String[] {"clientEntity", "(IFFI)Z"},
            new String[] {"clientStages", "(F)Z"},
            new String[] {"clientKeys", "()Ljava/lang/String;"},
            new String[] {"clientLayers", "()Ljava/lang/String;"},
            new String[] {"clientWorn", "(JJZF)Ljava/lang/String;"},
            new String[] {"clientWornBy", "(JJIZF)Ljava/lang/String;"},
            new String[] {"clientHud", "(JJIIFIII)V"},
            new String[] {"clientKeysNow", "(JJLjava/lang/String;)V"});

    /**
     * The function each needed method is in the translation, and each of the glue's it has; null (with `missing`
     * filled) when a needed one isn't translated.
     */
    static Map<String, String> functions(JarRust.Result translation, List<String> missing) {
        Map<String, String> out = new TreeMap<>();
        if (!translation.rust().contains("pub fn jexport_mod(")) missing.add("the mod's own object (its @Mod class, whose constructor is translated)");
        for (String[] m : NEEDED) {
            String f = translation.functions().get(new JarRust.Id(BRIDGE, m[0], m[1]));
            if (f == null) missing.add("HorizonBridge." + m[0]);
            else out.put(m[0], f);
        }
        for (String[] g : GLUE) {
            String f = translation.functions().get(new JarRust.Id(MEKANISM, g[1], g[2]));
            if (f != null) out.put(g[0], f);
        }
        for (String[] g : List.of(GLUE_TEXT, GLUE_FLUIDS, GLUE_TICK, GLUE_CLIENT)) {
            String found = translation.functions().get(new JarRust.Id(MEKANISM, g[1], g[2]));
            if (found != null) out.put(g[0], found);
        }
        for (List<String[]> optional : List.of(LOOKS, SCREENS, USES, SHARES, CARRIED, ENTITIES, DRAWS)) {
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
        String tooltip = f.containsKey("itemTooltipOver") ? """
                /// The mod's item's own lines in a stack's tooltip (its Java's form: HorizonBridge.itemTooltip), one a line.
                fn item_tooltip_of(tag: j::Ref, advanced: bool) -> j::JR<Option<String>> {
                    let text = {itemTooltipOver}(tag, advanced)?;
                    Ok(j::jbridge_units(&text).map(|u| String::from_utf16_lossy(&u)))
                }""" : """
                /// An item's tooltip lines: none known (the translation has no HorizonBridge.itemTooltip).
                fn item_tooltip_of(tag: j::Ref, _: bool) -> j::JR<Option<String>> {
                    let _ = tag;
                    Ok(None)
                }""";
        return bar + "\n\n" + tooltip;
    }

    /** How the module has the mod's Java tick the entities of its own types, when the translation has it (`f`); else they do nothing. */
    static String entities(Map<String, String> f) {
        return ENTITIES.stream().allMatch(s -> f.containsKey(s[0])) ? """
                fn entity_tick_of(entity: i32) -> j::JR<j::Ref> {
                    {entityTick}(entity)
                }

                fn entity_left_of(entity: i32) -> j::JR<()> {
                    {entityLeft}(entity)
                }

                fn entity_saves_of() -> j::JR<j::Ref> {
                    {entitySaves}()
                }""" : """
                // The translation hasn't what the entities of the mod's own types need: they do nothing.
                fn entity_tick_of(_: i32) -> j::JR<j::Ref> {
                    Ok(None)
                }

                fn entity_left_of(_: i32) -> j::JR<()> {
                    Ok(())
                }

                fn entity_saves_of() -> j::JR<j::Ref> {
                    Ok(None)
                }""";
    }

    /** How the module has the mod's own renderers draw the world, when the translation has them (`f`); else they draw nothing. */
    static String draws(Map<String, String> f) {
        return (DRAWS.stream().allMatch(s -> f.containsKey(s[0])) ? """
                fn client_load_of() -> j::JR<Option<String>> {
                    {CLIENT_GLUE}let text = {clientLoad}()?;
                    Ok(j::jbridge_units(&text).map(|u| String::from_utf16_lossy(&u)))
                }

                fn client_frame_of(player: u128, eye: [f64; 3], turned: [f32; 2], partial: f32, ticks: i32) -> j::JR<()> {
                    let (most, least) = halves(player);
                    {clientFrame}(most, least, eye[0], eye[1], eye[2], turned[0], turned[1], partial, ticks)
                }

                fn client_block_of(object: j::Ref, partial: f32, light: i32) -> j::JR<bool> {
                    {clientBlock}(object, partial, light)
                }

                fn client_animate_of(object: j::Ref) -> j::JR<()> {
                    {clientAnimate}(object)
                }

                fn client_entity_of(entity: i32, turned: f32, partial: f32, light: i32) -> j::JR<bool> {
                    {clientEntity}(entity, turned, partial, light)
                }

                fn client_worn_of(player: u128, slim: bool, partial: f32) -> j::JR<Option<String>> {
                    let told = {clientWorn}((player >> 64) as i64, player as i64, slim, partial)?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn client_worn_by_of(player: u128, id: i32, slim: bool, partial: f32) -> j::JR<Option<String>> {
                    let told = {clientWornBy}((player >> 64) as i64, player as i64, id, slim, partial)?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn client_layers_of() -> j::JR<Option<String>> {
                    let told = {clientLayers}()?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn client_hud_of(player: u128, [width, height]: [i32; 2], partial: f32, [left, right, message]: [i32; 3]) -> j::JR<()> {
                    {clientHud}((player >> 64) as i64, player as i64, width, height, partial, left, right, message)
                }

                fn client_stages_of(partial: f32) -> j::JR<bool> {
                    {clientStages}(partial)
                }

                fn client_keys_of() -> j::JR<Option<String>> {
                    let text = {clientKeys}()?;
                    Ok(j::jbridge_units(&text).map(|u| String::from_utf16_lossy(&u)))
                }

                fn client_keys_now_of(player: u128, told: &str) -> j::JR<()> {
                    let (most, least) = halves(player);
                    {clientKeysNow}(most, least, text(told))
                }""".replace("{CLIENT_GLUE}", f.containsKey(GLUE_CLIENT[0]) ? "{" + GLUE_CLIENT[0] + "}()?;\n    " : "") : """
                // The translation hasn't what the mod's own renderers need: they draw nothing in the world.
                fn client_load_of() -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn client_frame_of(_: u128, _: [f64; 3], _: [f32; 2], _: f32, _: i32) -> j::JR<()> {
                    Ok(())
                }

                fn client_block_of(_: j::Ref, _: f32, _: i32) -> j::JR<bool> {
                    Ok(false)
                }

                fn client_animate_of(_: j::Ref) -> j::JR<()> {
                    Ok(())
                }

                fn client_entity_of(_: i32, _: f32, _: f32, _: i32) -> j::JR<bool> {
                    Ok(false)
                }

                fn client_worn_of(_: u128, _: bool, _: f32) -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn client_worn_by_of(_: u128, _: i32, _: bool, _: f32) -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn client_layers_of() -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn client_hud_of(_: u128, _: [i32; 2], _: f32, _: [i32; 3]) -> j::JR<()> {
                    Ok(())
                }

                fn client_stages_of(_: f32) -> j::JR<bool> {
                    Ok(false)
                }

                fn client_keys_of() -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn client_keys_now_of(_: u128, _: &str) -> j::JR<()> {
                    Ok(())
                }""") + "\n\n" + (f.containsKey(GLUE_TICK[0]) ? """
                /// A machine's tick on the client (HorizonMekanism.clientTick).
                fn client_tick_of(object: j::Ref) -> j::JR<()> {
                    {glueClientTick}(object)
                }""" : """
                /// A block entity's tick on the client: none known (the translation has no glue for the mod's).
                fn client_tick_of(_: j::Ref) -> j::JR<()> {
                    Ok(())
                }""");
    }

    /** How the module has the mod's Java say what else one does with an item of its, when the translation has it (`f`); else it says nothing of it. */
    static String carried(Map<String, String> f) {
        return CARRIED.stream().allMatch(s -> f.containsKey(s[0])) ? """
                fn stack_says_of(what: i32, stack: j::Ref, about: &str) -> j::JR<Option<i32>> {
                    Ok(Some({stackSays}(what, stack, text(about))?))
                }

                fn item_does_of(what: i32, player: &Player, slot: i32, number: i32, entity: i32, state: &str, at: [i32; 3]) -> j::JR<i32> {
                    let (most, least) = halves(player.0);
                    {itemDoes}(what, most, least, text(&player.1), slot, number, entity, text(state), at[0], at[1], at[2])
                }

                fn slot_now_of(player: &Player, slot: i32) -> j::JR<j::Ref> {
                    let (most, least) = halves(player.0);
                    {slotNow}(most, least, text(&player.1), slot)
                }

                fn attributes_of(stack: j::Ref, given: &str) -> j::JR<Option<String>> {
                    let told = {attributes}(stack, text(given))?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn enchantments_of(stack: j::Ref) -> j::JR<Option<String>> {
                    let told = {enchantments}(stack)?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn dispensed_of() -> j::JR<Option<String>> {
                    let told = {dispensed}()?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn anvil_of(left: j::Ref, right: j::Ref, name: Option<&str>, creative: bool) -> j::JR<j::Ref> {
                    {anvil}(left, right, name.and_then(text), creative)
                }

                fn payload_of(player: Option<&Player>, units: &[u16]) -> j::JR<()> {
                    let (most, least) = halves(player.map_or(0, |p| p.0));
                    {payload}(most, least, text(player.map_or("", |p| &p.1)), j::jbridge_string(units), player.is_some())
                }

                fn client_player_of(player: Option<&Player>, away: bool) -> j::JR<()> {
                    let (most, least) = halves(player.map_or(0, |p| p.0));
                    {clientOf}(most, least, player.map_or(None, |p| text(&p.1)), away)
                }

                fn client_sees_of(pos: [i32; 3]) -> j::JR<bool> {
                    {clientSees}(pos[0], pos[1], pos[2])
                }

                fn client_slots_of(held: j::Ref) -> j::JR<()> {
                    {clientSlots}(held)
                }

                fn entity_shown_of(player: &Player, entity: i32, shown: bool) -> j::JR<()> {
                    let (most, least) = halves(player.0);
                    {entityShown}(most, least, text(&player.1), entity, shown)
                }

                fn guests_of(n: i32) -> j::JR<()> {
                    {guests}(n)
                }

                fn chunk_sent_of(player: &Player, places: &str) -> j::JR<()> {
                    let (most, least) = halves(player.0);
                    {chunkSent}(most, least, text(&player.1), text(places))
                }

                fn dispense_of(stack: j::Ref, at: [i32; 3]) -> j::JR<j::Ref> {
                    {dispense}(stack, at[0], at[1], at[2])
                }

                fn breaking_of(player: &Player, at: [i32; 3]) -> j::JR<f32> {
                    let (most, least) = halves(player.0);
                    {breaking}(most, least, text(&player.1), at[0], at[1], at[2])
                }

                fn item_drawn_of(tag: j::Ref, item: &str, height: i32) -> j::JR<bool> {
                    {itemDrawn}(tag, text(item), height)
                }

                fn item_made_of(tag: j::Ref, display: &str, owner: (bool, bool, i32), seed: i32) -> j::JR<bool> {
                    {itemMade}(tag, text(display), owner.0, owner.1, owner.2, seed)
                }

                fn item_numbers_of(tag: j::Ref, owner: (bool, bool, i32), seed: i32) -> j::JR<Option<String>> {
                    let told = {itemNumbers}(tag, owner.0, owner.1, owner.2, seed)?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn menus_opened_of() -> j::JR<Option<String>> {
                    let told = {menusOpened}()?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn menu_layout_of(player: u128) -> j::JR<Option<String>> {
                    let (most, least) = halves(player);
                    let told = {menuLayout}(most, least)?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn menu_click_of(player: u128, slot: i32, how: [i32; 2], carried: j::Ref) -> j::JR<j::Ref> {
                    let (most, least) = halves(player);
                    {menuClick}(most, least, slot, how[0], how[1], carried)
                }

                fn menu_shown_of(player: u128, check: bool) -> j::JR<j::Ref> {
                    let (most, least) = halves(player);
                    {menuShown}(most, least, check)
                }

                fn entity_interacts_of(number: i32, who: j::Ref, at: [f64; 3]) -> j::JR<j::Ref> {
                    {entityInteracts}(number, who, at[0], at[1], at[2])
                }

                fn heard_of() -> j::JR<Option<String>> {
                    let told = {heard}()?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn event_of(name: &str, about: j::Ref) -> j::JR<j::Ref> {
                    {event}(text(name), about)
                }

                fn commands_of() -> j::JR<Option<String>> {
                    let told = {commands}()?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn ticket_controllers_of() -> j::JR<Option<String>> {
                    let told = {ticketControllers}()?;
                    Ok(j::jbridge_units(&told).map(|u| String::from_utf16_lossy(&u)))
                }

                fn validate_tickets_of(controller: &str, tickets: &str) -> j::JR<()> {
                    {validateTickets}(text(controller), text(tickets))
                }

                fn command_of(player: &Player, allowed: i32, at: [f64; 3], words: &str, given: &str) -> j::JR<Option<String>> {
                    let (most, least) = halves(player.0);
                    let why = {command}(most, least, text(&player.1), allowed, at[0], at[1], at[2], text(words), text(given))?;
                    Ok(j::jbridge_units(&why).map(|u| String::from_utf16_lossy(&u)))
                }""" : """
                // The translation hasn't what is done with an item of the mod's: its Java says nothing of it.
                fn stack_says_of(_: i32, _: j::Ref, _: &str) -> j::JR<Option<i32>> {
                    Ok(None)
                }

                fn item_does_of(_: i32, _: &Player, _: i32, _: i32, _: i32, _: &str, _: [i32; 3]) -> j::JR<i32> {
                    Ok(0)
                }

                fn slot_now_of(_: &Player, _: i32) -> j::JR<j::Ref> {
                    Ok(None)
                }

                fn attributes_of(_: j::Ref, _: &str) -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn enchantments_of(_: j::Ref) -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn dispensed_of() -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn anvil_of(_: j::Ref, _: j::Ref, _: Option<&str>, _: bool) -> j::JR<j::Ref> {
                    Ok(None)
                }

                fn payload_of(_: Option<&Player>, _: &[u16]) -> j::JR<()> {
                    Ok(())
                }

                fn client_player_of(_: Option<&Player>, _: bool) -> j::JR<()> {
                    Ok(())
                }

                fn client_sees_of(_: [i32; 3]) -> j::JR<bool> {
                    Ok(false)
                }

                fn client_slots_of(_: j::Ref) -> j::JR<()> {
                    Ok(())
                }

                fn entity_shown_of(_: &Player, _: i32, _: bool) -> j::JR<()> {
                    Ok(())
                }

                fn guests_of(_: i32) -> j::JR<()> {
                    Ok(())
                }

                fn chunk_sent_of(_: &Player, _: &str) -> j::JR<()> {
                    Ok(())
                }

                fn dispense_of(_: j::Ref, _: [i32; 3]) -> j::JR<j::Ref> {
                    Ok(None)
                }

                fn breaking_of(_: &Player, _: [i32; 3]) -> j::JR<f32> {
                    Ok(1.0)
                }

                fn item_drawn_of(_: j::Ref, _: &str, _: i32) -> j::JR<bool> {
                    Ok(false)
                }

                fn item_made_of(_: j::Ref, _: &str, _: (bool, bool, i32), _: i32) -> j::JR<bool> {
                    Ok(false)
                }

                fn item_numbers_of(_: j::Ref, _: (bool, bool, i32), _: i32) -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn menus_opened_of() -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn menu_layout_of(_: u128) -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn menu_click_of(_: u128, _: i32, _: [i32; 2], _: j::Ref) -> j::JR<j::Ref> {
                    Ok(None)
                }

                fn menu_shown_of(_: u128, _: bool) -> j::JR<j::Ref> {
                    Ok(None)
                }

                fn entity_interacts_of(_: i32, _: j::Ref, _: [f64; 3]) -> j::JR<j::Ref> {
                    Ok(None)
                }

                fn heard_of() -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn event_of(_: &str, _: j::Ref) -> j::JR<j::Ref> {
                    Ok(None)
                }

                fn commands_of() -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn ticket_controllers_of() -> j::JR<Option<String>> {
                    Ok(None)
                }

                fn validate_tickets_of(_: &str, _: &str) -> j::JR<()> {
                    Ok(())
                }

                fn command_of(_: &Player, _: i32, _: [f64; 3], _: &str, _: &str) -> j::JR<Option<String>> {
                    Ok(None)
                }""";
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
        String t = TEMPLATE.replace("{CONFIGS}", CONFIGS).replace("{REACH}", REACH + shares(f)).replace("{SAVES}", SAVES).replace("{CRAFTS}", CRAFTS).replace("{FOUND}", FOUND).replace("{LEVELED}", LEVELED).replace("{ENTITIES}", entities(f)).replace("{THREADS}", THREADS).replace("{GLUE}", glue(f)).replace("{LOOKS}", looks(f)).replace("{SCREENS}", screens(f) + "\n\n" + uses(f)).replace("{CARRIED}", CARRYING + carried(f)).replace("{DRAWS}", DRAWN + draws(f)).replace("{CONFIG_FILES}", String.valueOf(configFiles)).replace("{GIVEN}", given).replace("{JAVA}", java).replace("{MOD}", info.id())
                .replace("{MODS}", info.mods().stream().map(m -> "(" + Machines.rust(m.id()) + ", " + Machines.rust(m.version()) + ", " + Machines.rust(m.name()) + ")").collect(Collectors.joining(", ")));
        for (Map.Entry<String, String> e : f.entrySet()) t = t.replace("{" + e.getKey() + "}", "j::" + e.getValue());
        // Last, so that nothing in it is taken for a placeholder.
        return t.replace("{NBT}", nbt);
    }

    /** The part of the module that has the mod's own renderers draw the world (draws.rs), apart too. */
    static final String DRAWN = """
            // ---- what the mod's own renderers draw in the world ----

            /// A piece of what a renderer of the mod's drew (HorizonPainter): `kind` 20 corners (`text` their texture, or "atlas" and a
            /// sprite's name for each four; `places` x, y, z, u, v for each; `numbers` how they are drawn, then a colour and a light for
            /// each), 21 a stack under a matrix (`text` how it is shown; its light, its seed), 22 a text under a matrix (`places` where;
            /// its colour, its flags, what is behind it, its light), 23 how far what is drawn goes (`places`), 25 the colours of its block's faces (`numbers`).
            #[derive(Clone, Debug)]
            pub struct Painted {
                pub kind: i32,
                pub text: String,
                pub stack: Option<Compound>,
                pub matrix: Vec<f32>,
                pub places: Vec<f32>,
                pub numbers: Vec<i32>,
            }

            /// An entity of the mod's own that is in view: Horizon's number, how it is turned, its light.
            #[derive(Clone, Copy, Debug)]
            pub struct Seen {
                pub entity: u32,
                pub turned: f32,
                pub light: u32,
            }

            /// What a frame of the world has of the mod's: each block entity asked for (from its block's corner), each entity (from its
            /// place), and the rest, from the eye: its particles, what it draws once each part of the world is.
            #[derive(Default)]
            pub struct Scene {
                pub blocks: Vec<([i32; 3], Vec<Painted>)>,
                pub entities: Vec<(u32, Vec<Painted>)>,
                pub rest: Vec<Painted>,
            }

            /// How many times each thing that couldn't be drawn stopped, and when it last did: after twenty, it is asked for once in ten seconds (what it lacked may have come: a chunk, an entity).
            static STOPPED: Mutex<BTreeMap<String, (u32, std::time::Instant)>> = Mutex::new(BTreeMap::new());

            fn stopped(what: &str, e: &j::Ref) {
                j::jdrawn();
                let now = std::time::Instant::now();
                let times = lock(&STOPPED).get(what).map_or(1, |known| known.0.saturating_add(1));
                lock(&STOPPED).insert(what.to_string(), (times, now));
                said(format!("{}: left out, the mod's Java stopped: {}", what, j::jdescribe(e)));
            }

            fn gives_up(what: &str) -> bool {
                lock(&STOPPED).get(what).is_some_and(|(times, last)| *times >= 20 && last.elapsed().as_secs() < 10)
            }

            /// The mod's client side made ready to draw the world, once (HorizonBridge.clientLoad): the block entity types it draws, each
            /// with how many blocks away it still is. None when the mod's Java isn't there; empty when it draws none.
            pub fn client_load(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<BTreeMap<String, f32>> {
                run(|| {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(2);
                    let told = match client_load_of() {
                        Ok(told) => told.unwrap_or_default(),
                        Err(e) => {
                            said(format!("the mod's client side couldn't be loaded, it draws nothing in the world: {}", j::jdescribe(&e)));
                            String::new()
                        }
                    };
                    // What it made as it loaded stays: its models, its renderers.
                    j::jsettle();
                    Some(told.lines().filter_map(|line| line.rsplit_once(' ')).filter_map(|(id, far)| Some((id.to_string(), far.parse().ok()?))).collect())
                }, world).flatten()
            }

            /// The mod's keys, as its Java names them (HorizonClient.keys), a line each.
            pub fn keys() -> Vec<String> {
                let told = run(|| {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(2);
                    match client_keys_of() {
                        Ok(told) => told,
                        Err(e) => {
                            said(format!("the mod's keys couldn't be asked: {}", j::jdescribe(&e)));
                            None
                        }
                    }
                }, &mut |_| None);
                told.flatten().unwrap_or_default().lines().map(str::to_string).collect()
            }

            /// What the mod draws over the world (HorizonClient.layers): a line each, its name, "above" or "below", and what (nothing: all of it).
            pub fn layers() -> Vec<String> {
                let told = run(|| {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(2);
                    match client_layers_of() {
                        Ok(told) => told,
                        Err(e) => {
                            said(format!("what the mod draws over the world couldn't be asked: {}", j::jdescribe(&e)));
                            None
                        }
                    }
                }, &mut |_| None);
                told.flatten().unwrap_or_default().lines().map(str::to_string).collect()
            }

            /// What the mod draws over the body of `player`, whose client it is (HorizonWorn): the parts of their own it hides under it, and what it draws, that of each part by itself, far from
            /// the others', and of their arms as they see them, which it draws itself as said. None when it adds nothing.
            #[allow(clippy::type_complexity)]
            ///
            /// `other`: by its number, another player or a mob that wears armour, whose own arms are nobody's to see.
            pub fn worn(player: u128, other: Option<u32>, slim: bool, partial: f32, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<(Vec<String>, Vec<String>, Vec<Painted>)> {
                run(move || {
                    let what = if other.is_none() { "what the mod draws over a player" } else { "what the mod draws over others" };
                    if LOADED.is_err() || gives_up(what) {
                        return None;
                    }
                    let _side = Side::enter(2);
                    j::jdrawn();
                    let hidden = match other {
                        Some(id) => client_worn_by_of(player, id as i32, slim, partial),
                        None => client_worn_of(player, slim, partial),
                    };
                    match hidden {
                        Ok(hidden) => {
                            let drawn = painted();
                            let hidden = hidden?;
                            let (hidden, arms) = hidden.split_once(';').unwrap_or((&hidden, ""));
                            let names = |all: &str| all.split(',').filter(|part| !part.is_empty()).map(str::to_string).collect::<Vec<_>>();
                            Some((names(hidden), names(arms), drawn))
                        }
                        Err(e) => {
                            stopped(what, &e);
                            None
                        }
                    }
                }, world)
                .flatten()
            }

            /// All of it as it is now on `player`'s client, each by its name (HorizonClient.hud): the window that large, how high what is over the hotbar comes on its left and on its
            /// right, for how many ticks more the line over it shows.
            pub fn hud(player: u128, size: [i32; 2], partial: f32, over: [i32; 3], world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Vec<(String, Vec<Drawn>)> {
                let drawn = run(move || {
                    let what = "what the mod draws over the world";
                    if LOADED.is_err() || gives_up(what) {
                        return Vec::new();
                    }
                    let _side = Side::enter(2);
                    j::jdrawn();
                    if let Err(e) = client_hud_of(player, size, partial, over) {
                        stopped(what, &e);
                    }
                    let mut layers: Vec<(String, Vec<j::JDraw>)> = Vec::new();
                    for d in j::jdrawn() {
                        if d.kind == 11 {
                            layers.push((d.text.as_ref().map(|t| String::from_utf16_lossy(t)).unwrap_or_default(), Vec::new()));
                        } else if let Some(layer) = layers.last_mut() {
                            layer.1.push(d);
                        }
                    }
                    layers
                        .into_iter()
                        .map(|(name, drawn)| {
                            let (mut under, over) = ordered(drawn);
                            under.extend(over);
                            (name, under)
                        })
                        .collect()
                }, world);
                drawn.unwrap_or_default()
            }

            /// What became of them on `player`'s client (HorizonClient.keysNow).
            pub fn keys_now(player: u128, told: String, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                run(move || {
                    let _side = Side::enter(2);
                    if let Err(e) = client_keys_now_of(player, &told) {
                        said(format!("what one of the mod's keys does stopped in its Java: {}", j::jdescribe(&e)));
                    }
                }, world);
            }

            /// A frame of the world begins, seen from `eye` by `player`, turned so (degrees: about the vertical, then up or down), `partial` of a tick after
            /// the last, `ticks` of the client's after the last frame: what the mod's own renderers draw of those block entities (with
            /// the light at each, as the game says one) and entities, and what it draws by itself.
            #[allow(clippy::too_many_arguments)]
            pub fn world_frame(player: u128, eye: [f64; 3], turned: [f32; 2], partial: f32, ticks: i32, blocks: BTreeMap<[i32; 3], u32>, entities: Vec<Seen>,
                world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Scene> {
                run(move || scene(player, eye, turned, partial, ticks, blocks, entities), world).flatten()
            }

            /// How far from the eye the mod's block entities do what they do on a client, in blocks: as far as their sounds are heard, and more.
            const NEAR: f64 = 64.0;

            #[allow(clippy::too_many_arguments)]
            fn scene(player: u128, eye: [f64; 3], turned: [f32; 2], partial: f32, ticks: i32, blocks: BTreeMap<[i32; 3], u32>, entities: Vec<Seen>) -> Option<Scene> {
                if LOADED.is_err() {
                    return None;
                }
                let _side = Side::enter(2);
                let here = HERE.with(|h| h.get());
                j::jdrawn();
                if let Err(e) = client_frame_of(player, eye, turned, partial, ticks) {
                    stopped("a frame of the world", &e);
                }
                if ticks > 0 && AWAY.load(Ordering::Relaxed) {
                    meet(&blocks, here);
                }
                if ticks > 0 {
                    let far = |pos: &At| (0..3).map(|k| (f64::from(pos[k]) + 0.5 - eye[k]).powi(2)).sum::<f64>();
                    let mut near: Vec<_> = {
                        let kept = lock(&KEPT);
                        kept.iter().filter(|(pos, k)| pos[3] == here && k.loaded && far(pos) < NEAR * NEAR).map(|(pos, k)| (*pos, k.id.clone(), k.object.clone())).collect()
                    };
                    near.sort_by_key(|n| n.0);
                    for (_, id, object) in near {
                        let what = format!("{id} (what it does on a client)");
                        for _ in 0..ticks.min(5) {
                            if gives_up(&what) {
                                break;
                            }
                            if let Err(e) = client_tick_of(object.clone()).and_then(|()| client_animate_of(object.clone())) {
                                stopped(&what, &e);
                            }
                        }
                    }
                }
                let mut scene = Scene::default();
                let objects: Vec<_> = {
                    let kept = lock(&KEPT);
                    blocks.into_iter().filter_map(|(pos, light)| kept.get(&[pos[0], pos[1], pos[2], here]).filter(|k| k.loaded).map(|k| (pos, k.id.clone(), k.object.clone(), light))).collect()
                };
                for (pos, id, object, light) in objects {
                    if gives_up(&id) {
                        continue;
                    }
                    match client_block_of(object, partial, light as i32) {
                        Ok(_) => scene.blocks.push((pos, painted())),
                        Err(e) => stopped(&id, &e),
                    }
                }
                for seen in entities {
                    match client_entity_of(seen.entity as i32, seen.turned, partial, seen.light as i32) {
                        Ok(_) => scene.entities.push((seen.entity, painted())),
                        Err(e) => stopped("an entity of the mod's", &e),
                    }
                }
                if !gives_up("what the mod draws by itself in the world") {
                    match client_stages_of(partial) {
                        Ok(_) => scene.rest = painted(),
                        Err(e) => stopped("what the mod draws by itself in the world", &e),
                    }
                }
                Some(scene)
            }

            /// What was drawn since it was last asked, in its order.
            fn painted() -> Vec<Painted> {
                j::jdrawn()
                    .into_iter()
                    .filter(|d| (20..=24).contains(&d.kind))
                    .map(|d| Painted {
                        kind: d.kind,
                        text: d.text.as_ref().map(|t| String::from_utf16_lossy(t)).unwrap_or_default(),
                        stack: if d.kind == 21 { from_java(&d.stack).ok().and_then(|t| if let Tag::Compound(c) = t { Some(c) } else { None }) } else { None },
                        matrix: d.matrix,
                        places: d.places,
                        numbers: d.numbers,
                    })
                    .collect()
            }

            """;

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
                pub pos: At,
                pub id: String,
                pub before: Compound,
                pub after: Compound,
            }

            /// What a server's tick, or its stopping, leaves to write: block entities' compounds, what the world keeps of the
            /// mod's (None: as it was), and as it stops what the mod's own entities save of themselves, by their numbers.
            #[derive(Default)]
            pub struct Ended {
                pub writes: Vec<Write>,
                pub world: Option<Compound>,
                pub entities: Vec<(u32, Compound)>,
            }

            /// A block entity whose chunk went while it ticked: its id, its compound as the chunk was saved with it, and its Java's
            /// since, for when it comes back with that compound.
            struct Late {
                id: String,
                before: Compound,
                after: Compound,
            }

            static LATE: LazyLock<Mutex<BTreeMap<At, Late>>> = LazyLock::new(|| Mutex::new(BTreeMap::new()));

            /// The mod's saved data (SavedData) as the world keeps it, by name; and whether that, or what is late, changed since it
            /// was last written.
            static DATA: LazyLock<Mutex<(Compound, bool)>> = LazyLock::new(|| Mutex::new((Compound::new(), false)));

            /// Its Java's compound when its chunk went, if it comes back as that chunk was saved; one placed there since, or
            /// anything else, isn't it.
            fn take_late(id: &str, pos: At, nbt: &Compound, placed: bool) -> Option<Compound> {
                let late = lock(&LATE).remove(&pos)?;
                lock(&DATA).1 = true;
                (!placed && late.id == id && &late.before == nbt).then_some(late.after)
            }

            /// One that couldn't be written, its chunk going or gone: what is kept of it says again that Horizon hasn't that, for its
            /// chunk's next turn, or its unloading (tell). One let go already, as the server stops, waits for its chunk to come back,
            /// kept with the world: true, and the world's compound is another (world_kept).
            pub fn late(write: Write) -> bool {
                if let Some(k) = lock(&KEPT).get_mut(&write.pos) {
                    if k.saved == write.after {
                        k.saved = write.before;
                        k.next.get_or_insert(write.after);
                        k.refused = true;
                    }
                    return false;
                }
                lock(&LATE).insert(write.pos, Late { id: write.id, before: write.before, after: write.after });
                lock(&DATA).1 = true;
                true
            }

            /// Its Java saved, as the game saves a block entity: `k.next`, when that isn't what Horizon has. Its items are
            /// Horizon's slots: what the mod saves of them stays out of its compound.
            fn save_here(pos: At, k: &mut Kept) {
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

            /// Whether the mod's Java asked whom to tell of something since the last tick's end, but as one of the block entities ticked (Kept.told).
            static TOLD: std::sync::atomic::AtomicBool = std::sync::atomic::AtomicBool::new(false);

            /// What is saved of it and not in Horizon's compound yet, to write there now.
            fn write_now(pos: At, k: &mut Kept) -> Option<Write> {
                let after = k.next.take()?;
                k.refused = false;
                let before = std::mem::replace(&mut k.saved, after.clone());
                Some(Write { pos, id: k.id.clone(), before, after })
            }

            /// The end of a server's tick, after the mods heard of it: the block entities whose turn it is saved (`stopping`: all).
            fn save_due(kept: &mut HashMap<At, Kept>, stopping: bool) -> Vec<Write> {
                let now = TICKS.load(Ordering::Relaxed);
                // The mod asked whom to tell of something: what clients draw may have changed. Of what it told as one of them ticked (Kept.told), that one's alone.
                let told = {told}().unwrap_or(true) | TOLD.swap(false, Ordering::Relaxed);
                let mut due: Vec<At> = kept
                    .iter()
                    .filter(|(pos, k)| {
                        let turn = (now + (pos[0] >> 4).wrapping_mul(31).wrapping_add(pos[2] >> 4).rem_euclid(SAVE_EVERY as i32) as u64) % SAVE_EVERY == 0;
                        // One that doesn't tick may still be changed by those that do: its chunk's turn comes for it too.
                        stopping || turn || k.new || k.ticker.is_some() && (k.unsaved && (k.ticked < now || k.drawn && (told || k.told)) || k.next.is_some() && k.ticked < now && !k.refused)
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
                    k.told = false;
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
                let changed = data.1;
                drop(data);
                changed.then(world_kept)
            }

            /// What the world keeps of the mod's, as it is now.
            pub fn world_kept() -> Compound {
                let mut data = lock(&DATA);
                data.1 = false;
                let mut late = Compound::new();
                for (pos, l) in lock(&LATE).iter() {
                    let one = [("id", Tag::String(JavaString::from(l.id.as_str()))), ("before", Tag::Compound(l.before.clone())), ("after", Tag::Compound(l.after.clone()))];
                    late.insert(JavaString::from(format!("{} {} {} {}", pos[0], pos[1], pos[2], dimension(pos[3])).as_str()), Tag::Compound(one.into_iter().map(|(k, v)| (JavaString::from(k), v)).collect()));
                }
                let whole = [("data", Tag::Compound(data.0.clone())), ("late", Tag::Compound(late))];
                whole.into_iter().map(|(k, v)| (JavaString::from(k), v)).collect()
            }

            /// The block entity at `pos` saved now, whatever its turn, and what is left to write: for who reads its compound at once.
            pub fn settled(pos: At, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Write> {
                let settled = move || {
                    let _side = Side::or(1);
                    let mut kept = lock(&KEPT);
                    let k = kept.get_mut(&pos)?;
                    save_here(pos, k);
                    write_now(pos, k)
                };
                run_at(pos[3], settled, world).flatten()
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
                        let place = String::from_utf16_lossy(&place.0);
                        let at: Vec<i32> = place.split(' ').filter_map(|n| n.parse().ok()).collect();
                        // One kept before the levels were told apart is the overworld's.
                        let level = place.split(' ').nth(3).unwrap_or("minecraft:overworld");
                        let Tag::Compound(one) = one else {
                            continue;
                        };
                        let of = |name: &str| one.get(&JavaString::from(name)).cloned();
                        if let (&[x, y, z], Some(Tag::String(id)), Some(Tag::Compound(before)), Some(Tag::Compound(after))) = (at.as_slice(), of("id"), of("before"), of("after")) {
                            waiting.insert(self::at(level, [x, y, z]), Late { id: String::from_utf16_lossy(&id.0), before, after });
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
                    tell(&mut kept, false);
                    if let Err(e) = {serverStopping}() {
                        said(format!("the server's stopping stopped in the mod's Java: {}", j::jdescribe(&e)));
                    }
                    let writes = save_due(&mut kept, true);
                    let entities = entity_saves();
                    let mut places: Vec<At> = kept.drain().map(|(pos, _)| pos).collect();
                    places.sort();
                    for [x, y, z, level] in places {
                        let _there = There::enter(level);
                        if let Err(e) = {unloaded}(x, y, z) {
                            said(format!("the block entity at {:?}: its chunk's unloading stopped in the mod's Java: {}", [x, y, z], j::jdescribe(&e)));
                        }
                    }
                    Ended { writes, world: world_changed(), entities }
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
                    lock(&LEFT).clear();
                    lock(&LATE).clear();
                    *lock(&DATA) = (Compound::new(), false);
                };
                run(stopped, world);
                // Those still asking are answered none, and those that ask from now on.
                *lock(&ASIDE) = None;
            }""";

    /** Where the block entities are: each in its level, which the Java is told. Apart from TEMPLATE, for a constant's size. */
    private static final String LEVELED = """
            /// Where a block entity is: its position, then its level's number here (LEVELS).
            pub type At = [i32; 4];

            /// The dimensions of the levels met so far, each one's number its place.
            static LEVELS: Mutex<Vec<String>> = Mutex::new(Vec::new());

            fn number(dimension: &str) -> i32 {
                let mut all = lock(&LEVELS);
                let known = all.iter().position(|d| d == dimension);
                known.unwrap_or_else(|| {
                    all.push(dimension.to_string());
                    all.len() - 1
                }) as i32
            }

            pub fn at(dimension: &str, [x, y, z]: [i32; 3]) -> At {
                [x, y, z, number(dimension)]
            }

            /// The dimension of a level by its number.
            pub fn dimension(number: i32) -> String {
                usize::try_from(number).ok().and_then(|n| lock(&LEVELS).get(n).cloned()).unwrap_or_default()
            }

            /// The block entity the Java keeps at that position, whatever the level: where a menu's slot isn't told which.
            pub fn somewhere([x, y, z]: [i32; 3]) -> Option<At> {
                let many = lock(&LEVELS).len() as i32;
                let kept = lock(&KEPT);
                (0..many).map(|level| [x, y, z, level]).find(|at| kept.contains_key(at))
            }

            thread_local! {
                /// On the Java thread: the number of the level the world of what runs answers of, and of the one the Java was last told it is about (HorizonBridge.here, to).
                static HERE: std::cell::Cell<i32> = const { std::cell::Cell::new(-1) };
                static NOW: std::cell::Cell<i32> = const { std::cell::Cell::new(-1) };
            }

            /// A turn whose world answers of that level; the one before again once it is over.
            struct Here(i32);

            impl Here {
                fn enter(level: i32) -> Here {
                    let before = HERE.with(|h| h.get());
                    Here::set(level);
                    Here(before)
                }

                fn set(level: i32) {
                    if level < 0 || HERE.with(|h| h.get()) == level && NOW.with(|n| n.get()) == level {
                        return;
                    }
                    if let Err(e) = {here}(text(&dimension(level))) {
                        said(format!("the level {} couldn't be told the mod's Java: {}", dimension(level), j::jdescribe(&e)));
                    }
                    HERE.with(|h| h.set(level));
                    NOW.with(|n| n.set(level));
                }
            }

            impl Drop for Here {
                fn drop(&mut self) {
                    Here::set(self.0);
                }
            }

            /// While it lasts, what the Java is told of is in that position's level, whichever its world answers of.
            struct There(i32);

            impl There {
                fn enter(level: i32) -> There {
                    let before = NOW.with(|n| n.get());
                    There::set(level);
                    There(before)
                }

                fn set(level: i32) {
                    if level < 0 || NOW.with(|n| n.get()) == level {
                        return;
                    }
                    if let Err(e) = {to}(text(&dimension(level))) {
                        said(format!("the level {} couldn't be told the mod's Java: {}", dimension(level), j::jdescribe(&e)));
                    }
                    NOW.with(|n| n.set(level));
                }
            }

            impl Drop for There {
                fn drop(&mut self) {
                    There::set(self.0);
                }
            }
            """;

    /** The block entities the Java asks the world for or takes from it itself, and what happens to players. Apart from TEMPLATE, for a constant's size. */
    private static final String FOUND = """
            /// The block entities the Java made in its turn, between two ticks of theirs (find), and those it let go itself (gone:
            /// None), in order: kept, or not, once it can be written down (adopt).
            static MADE: LazyLock<Mutex<Vec<(At, Option<Kept>)>>> = LazyLock::new(|| Mutex::new(Vec::new()));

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

            // ---- the entities of the mod's own types: their bodies are Horizon's, their Java ticks them (HorizonEntities)

            /// Those Horizon's level has no more since the Java's last turn, by their numbers.
            static LEFT: Mutex<Vec<u32>> = Mutex::new(Vec::new());

            /// Horizon's level has that one no more: killed, taken away, its chunk unloaded. Its Java is told at its next turn.
            pub fn entity_left(entity: u32) {
                lock(&LEFT).push(entity);
            }

            fn entities_left() {
                for entity in std::mem::take(&mut *lock(&LEFT)) {
                    if let Err(e) = entity_left_of(entity as i32) {
                        said(format!("an entity of the mod's went, which stopped in its Java: {}", j::jdescribe(&e)));
                    }
                }
            }

            /// A tick of one of them, by Horizon's number, on the server's thread: its Java's own. What it saves of itself, now and then and when
            /// that changed.
            pub fn entity_tick(entity: u32, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Compound> {
                run(move || {
                    if let Err(e) = &*LOADED {
                        said(format!("the mod couldn't be loaded: {}", e));
                        return None;
                    }
                    let _side = Side::enter(1);
                    entities_left();
                    match entity_tick_of(entity as i32).and_then(|saved| if saved.is_none() { Ok(Tag::End) } else { from_java(&saved) }) {
                        Ok(Tag::Compound(saved)) => Some(saved),
                        Ok(_) => None,
                        Err(e) => {
                            said(format!("an entity of the mod's stopped ticking in its Java: {}", j::jdescribe(&e)));
                            None
                        }
                    }
                }, world)
                .flatten()
            }

            /// What each of them there saves of itself, when that changed since it was last written.
            fn entity_saves() -> Vec<(u32, Compound)> {
                entities_left();
                match entity_saves_of().and_then(|saved| if saved.is_none() { Ok(Tag::End) } else { from_java(&saved) }) {
                    Ok(Tag::Compound(all)) => all
                        .into_iter()
                        .filter_map(|(entity, saved)| match saved {
                            Tag::Compound(saved) => Some((String::from_utf16_lossy(&entity.0).parse().ok()?, saved)),
                            _ => None,
                        })
                        .collect(),
                    Ok(_) => Vec::new(),
                    Err(e) => {
                        said(format!("what the mod's entities save stopped in its Java: {}", j::jdescribe(&e)));
                        Vec::new()
                    }
                }
            }

            {ENTITIES}

            /// Level.getBlockEntity where the Java keeps none yet: the one Horizon's world has there, made now, as a server makes it
            /// with its chunk or as its block is set. Its next tick goes on from it, when it has one.
            fn find(pos: At) -> bool {
                let question: Vec<u16> = format!("{}found {} {} {}", named(pos[3]), pos[0], pos[1], pos[2]).encode_utf16().collect();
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
            fn gone(pos: At) -> bool {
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

            fn adopt(kept: &mut HashMap<At, Kept>) {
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
                Answer(Answered),
                Run(Job),
            }

            /// An answer: what is said, and the tag handed with it (hand).
            pub type Answered = (Option<Vec<u16>>, Option<Tag>);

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
                /// On a thread of Horizon's, the tag it answers a question with (hand); on one of the Java's, the tag it was last answered with. Each its own: a client and its server answer at once.
                static HANDED: RefCell<Option<Tag>> = const { RefCell::new(None) };
            }

            /// The level a question names when it isn't about the one the world answers of ("in id question"), and the question.
            fn within(question: &[u16]) -> (Option<i32>, &[u16]) {
                let space = u16::from(b' ');
                if question.len() < 4 || question[..3] != [u16::from(b'i'), u16::from(b'n'), space] {
                    return (None, question);
                }
                match question[3..].iter().position(|u| *u == space) {
                    Some(end) => (Some(number(&String::from_utf16_lossy(&question[3..3 + end]))), &question[4 + end..]),
                    None => (None, question),
                }
            }

            /// What a question about that level begins with, when the world answers of another.
            fn named(level: i32) -> String {
                if level < 0 || level == HERE.with(|h| h.get()) { String::new() } else { format!("in {} ", dimension(level)) }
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
                handed();
                let said = |yes: bool| Some(yes.to_string().encode_utf16().collect());
                if let Some(done) = config_saved(question) {
                    return said(done);
                }
                let (level, rest) = within(question);
                let there = |[x, y, z]: [i32; 3]| [x, y, z, level.unwrap_or_else(|| HERE.with(|h| h.get()))];
                if let Some(pos) = place(rest, "find ") {
                    return said(find(there(pos)));
                }
                if let Some(pos) = place(rest, "gone ") {
                    return said(gone(there(pos)));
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
                            Reply::Answer(answer) => return told_with(answer),
                            Reply::Run(job) => told.send(Told::Done(job())).ok()?,
                        }
                    }
                })
            }

            /// On the Java's side: an answer's words, the tag that came with it kept for ask_tag.
            fn told_with((said, tag): Answered) -> Option<Vec<u16>> {
                HANDED.with(|h| *h.borrow_mut() = tag);
                said
            }

            /// On Horizon's: the world's answer to a question, with the tag handed.
            fn answered(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>, question: &[u16]) -> Answered {
                handed();
                let said = world(question);
                (said, handed())
            }

            type Aside = (Vec<u16>, Sender<Answered>);

            /// What a thread the mod's Java started asks of the world (Mekanism's digital miner looks for its ores on one): answered as the server ticks
            /// (asides), which holds the world; None once no server ticks.
            static ASIDE: Mutex<Option<Vec<Aside>>> = Mutex::new(None);

            fn aside(question: &[u16]) -> Option<Vec<u16>> {
                let (answer, answered) = channel();
                lock(&ASIDE).as_mut()?.push((question.to_vec(), answer));
                // The stand-ins' own monitors aren't held meanwhile: whose turn it is may need one, and the server's comes after it, or not at all while the game is paused.
                let held = j::jours_let_go();
                let said = answered.recv();
                j::jours_taken_back(held);
                told_with(said.ok()?)
            }

            /// From a thread of Horizon's that has no server's world: what the server's answers at its next tick, or while it waits for its turn (asides, serve). None when it doesn't within a tenth of a
            /// second (the game is paused): then nothing is asked for half a second.
            pub fn elsewhere(question: &[u16]) -> Option<Answered> {
                static PAUSED: Mutex<Option<std::time::Instant>> = Mutex::new(None);
                if lock(&PAUSED).is_some_and(|at| at.elapsed().as_millis() < 500) {
                    return None;
                }
                let (answer, answered) = channel();
                lock(&ASIDE).as_mut()?.push((question.to_vec(), answer));
                let said = answered.recv_timeout(std::time::Duration::from_millis(100)).ok();
                *lock(&PAUSED) = if said.is_none() { Some(std::time::Instant::now()) } else { None };
                said
            }

            /// Answers what the Java's other threads ask, on the thread that ticks: the next question of a thread that got its answer is waited for a
            /// little, and all of it takes three thousandths of a second at most: a tick is fifty.
            pub fn asides(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                let began = std::time::Instant::now();
                let mut heard = None;
                SERVES.with(|s| s.set(true));
                loop {
                    let asked = std::mem::take(lock(&ASIDE).get_or_insert_with(Vec::new));
                    if !asked.is_empty() {
                        for (question, answer) in asked {
                            let _ = answer.send(answered(world, &question));
                        }
                        heard = Some(std::time::Instant::now());
                    }
                    if heard.is_none_or(|at| at.elapsed().as_micros() > 200) || began.elapsed().as_micros() > 3000 {
                        return;
                    }
                    std::hint::spin_loop();
                }
            }

            thread_local! {
                /// Whether this is the thread that ticks (asides).
                static SERVES: std::cell::Cell<bool> = const { std::cell::Cell::new(false) };
            }

            /// Whether a question is about the game's data, which any of Horizon's threads can answer, and not about its world.
            fn of_data(question: &[u16]) -> bool {
                let text = String::from_utf16_lossy(&question[..question.len().min(16)]);
                let kind = text.split(' ').next().unwrap_or("");
                ["tag", "tagnames", "entries", "registered", "recipes", "items", "blocks", "item", "repairs", "solidrender", "states", "stateinfo", "blocksound", "food", "text", "resource", "intag"].contains(&kind)
            }

            /// Answers what the Java's other threads ask while this one waits for its Java thread, which may itself wait for one of those: a monitor that
            /// one holds as it asks. All of it on the thread that ticks, in a call that has a world; what is the game's data on another.
            fn serve(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                let serves = SERVES.with(|s| s.get());
                let asked: Vec<Aside> = {
                    let mut all = lock(&ASIDE);
                    let Some(all) = all.as_mut().filter(|a| !a.is_empty()) else {
                        return;
                    };
                    let (now, later) = std::mem::take(all).into_iter().partition(|a| serves || of_data(&a.0));
                    *all = later;
                    now
                };
                let time: Vec<u16> = "time".encode_utf16().collect();
                let whole = serves && !asked.is_empty() && world(&time).is_some();
                for (question, answer) in asked {
                    match answered(world, &question) {
                        (None, _) if !whole => lock(&ASIDE).get_or_insert_with(Vec::new).push((question, answer)),
                        said => {
                            let _ = answer.send(said);
                        }
                    }
                }
            }

            /// This thread's turn to have the mod's Java run: what its other threads ask is answered meanwhile.
            fn turn(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> MutexGuard<'static, ()> {
                loop {
                    match TURN.try_lock() {
                        Ok(turn) => return turn,
                        Err(TryLockError::Poisoned(e)) => return e.into_inner(),
                        Err(TryLockError::WouldBlock) => {
                            serve(world);
                            std::thread::sleep(std::time::Duration::from_micros(50));
                        }
                    }
                }
            }

            /// What the Java thread says next, as `next`; past a little while, what the others ask is answered meanwhile.
            fn hear(from: &Receiver<Told>, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Told> {
                let until = std::time::Instant::now() + std::time::Duration::from_micros(200);
                loop {
                    for _ in 0..50 {
                        match from.try_recv() {
                            Ok(t) => return Some(t),
                            Err(TryRecvError::Disconnected) => return None,
                            Err(TryRecvError::Empty) => std::hint::spin_loop(),
                        }
                    }
                    if std::time::Instant::now() < until {
                        continue;
                    }
                    match from.recv_timeout(std::time::Duration::from_millis(1)) {
                        Ok(t) => return Some(t),
                        Err(RecvTimeoutError::Disconnected) => return None,
                        Err(RecvTimeoutError::Timeout) => serve(world),
                    }
                }
            }

            /// A tag a thread of Horizon's answers a question with: what HorizonAsk.tag asks.
            pub fn hand(tag: Tag) {
                HANDED.with(|h| *h.borrow_mut() = Some(tag));
            }

            /// HorizonAsk.tag's answer (j::JTAGS): as ask, the tag handed with it as the mod's.
            fn ask_tag(question: &[u16]) -> j::JR<j::Ref> {
                if ask(question).is_none() {
                    return Ok(None);
                }
                handed().map_or(Ok(None), |tag| to_java(&tag))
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

    /** What one does with an item of the mod's, as Horizon calls it. Apart from TEMPLATE, for a constant's size. */
    private static final String CARRYING = """
            // ---- the mod's items, carried, used, hit and dug with (HorizonBridge.itemDoes)

            /// What a player does with a stack of the mod's: `what` of HorizonBridge.itemDoes', the slot it is in, what it is told besides.
            pub struct Does {
                pub what: i32,
                pub slot: i32,
                pub number: i32,
                pub entity: i32,
                pub state: String,
                pub at: [i32; 3],
            }

            /// Its own code does it, on the server's thread. What came of it, and with `after` the stack left in that slot, saved. In the middle of an answer too: what
            /// the Java does to one it hits may bring it about.
            pub fn item_does(player: Player, does: Does, after: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<(i32, Option<Compound>)> {
                run_within(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(1);
                    let told = match item_does_of(does.what, &player, does.slot, does.number, does.entity, &does.state, does.at) {
                        Ok(told) => told,
                        Err(e) => {
                            said(format!("an item of the mod's in {}'s slot {} (HorizonBridge.itemDoes {}) stopped in its Java: {}", player.1, does.slot, does.what, j::jdescribe(&e)));
                            return None;
                        }
                    };
                    let left = if after { slot_now_of(&player, does.slot).ok().and_then(|tag| if tag.is_none() { None } else { from_java(&tag).ok() }) } else { None };
                    Some((told, left.and_then(|tag| if let Tag::Compound(saved) = tag { Some(saved) } else { None })))
                }, world)
                .flatten()
            }

            /// What is asked of a stack of the mod's alone (HorizonBridge.stackSays).
            pub fn stack_says(what: i32, stack: &Compound, about: &str, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<i32> {
                let (stack, about) = (stack.clone(), about.to_string());
                run_within(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::or(1);
                    match to_java(&Tag::Compound(stack.clone())).and_then(|tag| stack_says_of(what, tag, &about)) {
                        Ok(told) => told,
                        Err(e) => {
                            said(format!("{}: what is asked of it (HorizonBridge.stackSays {}) stopped in its Java: {}", item_id(&stack), what, j::jdescribe(&e)));
                            None
                        }
                    }
                }, world)
                .flatten()
            }

            /// A message of the mod's another game sent (HorizonBridge.payload): that player's to this server; without one, that of the server this game's client is on. Its units are no text's.
            pub fn payload(player: Option<Player>, units: Vec<u16>, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                run(move || {
                    if LOADED.is_err() {
                        return;
                    }
                    let _side = Side::enter(if player.is_some() { 1 } else { 2 });
                    if let Err(e) = payload_of(player.as_ref(), &units) {
                        said(format!("a message of the mod's another game sent stopped in its Java: {}", j::jdescribe(&e)));
                    }
                }, world);
            }

            /// Whether this game's client is on the server of another: its Java keeps block entities of its own then, made as they are seen (HorizonAfar).
            static AWAY: std::sync::atomic::AtomicBool = std::sync::atomic::AtomicBool::new(false);

            /// This game's client is in a world, on its own server or on another game's (`away`); or in none.
            pub fn client_of(player: Option<Player>, away: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                AWAY.store(away && player.is_some(), Ordering::Relaxed);
                run(move || {
                    if LOADED.is_err() {
                        return;
                    }
                    let _side = Side::enter(2);
                    if let Err(e) = client_player_of(player.as_ref(), away) {
                        said(format!("the world this client came into stopped in the mod's Java: {}", j::jdescribe(&e)));
                    }
                    adopt(&mut lock(&KEPT));
                }, world);
            }

            /// What Horizon's menu holds in its slots but the player's, by their number, for the client's own over it (HorizonAfar.slots).
            pub fn client_slots(held: Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                run(move || {
                    if LOADED.is_err() {
                        return;
                    }
                    let _side = Side::enter(2);
                    if let Err(e) = to_java(&Tag::Compound(held)).and_then(client_slots_of) {
                        said(format!("what a menu holds couldn't be shown: {}", j::jdescribe(&e)));
                    }
                }, world);
            }

            /// One who plays from another game is shown an entity of the mod's own, or no more (HorizonAfar.entity).
            pub fn entity_shown(player: Player, entity: u32, shown: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                run(move || {
                    if LOADED.is_err() {
                        return;
                    }
                    let _side = Side::enter(1);
                    if let Err(e) = entity_shown_of(&player, entity as i32, shown) {
                        said(format!("an entity of the mod's couldn't be told to who plays from another game: {}", j::jdescribe(&e)));
                    }
                }, world);
            }

            /// So many play on this server from other games.
            pub fn guests(n: i32, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                run(move || {
                    if LOADED.is_ok() {
                        let _side = Side::enter(1);
                        if let Err(e) = guests_of(n) {
                            said(format!("who plays from another game couldn't be told: {}", j::jdescribe(&e)));
                        }
                    }
                }, world);
            }

            /// One of them was sent a chunk with those block entities of the mod's in it ("x y z", spaces between).
            pub fn chunk_sent(player: Player, places: String, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                run(move || {
                    if LOADED.is_err() {
                        return;
                    }
                    let _side = Side::enter(1);
                    if let Err(e) = chunk_sent_of(&player, &places) {
                        said(format!("the block entities of a chunk couldn't be told to who plays from another game: {}", j::jdescribe(&e)));
                    }
                    adopt(&mut lock(&KEPT));
                }, world);
            }

            /// On another game's server: the client's own of the block entities in sight, made as they are met; a block that changed has another.
            fn meet(blocks: &BTreeMap<[i32; 3], u32>, here: i32) {
                for pos in blocks.keys() {
                    if let Err(e) = client_sees_of(*pos) {
                        stopped("a block entity seen", &e);
                    }
                }
                let mut kept = lock(&KEPT);
                adopt(&mut kept);
                let new: Vec<At> = kept.iter().filter(|(at, k)| at[3] == here && !k.loaded).map(|(at, _)| *at).collect();
                for at in new {
                    load(&mut kept, at);
                }
            }

            /// What an anvil makes of a thing of the mod's and another (HorizonBridge.anvil): what comes of it, the levels it costs and how many of the other. None: Horizon's own stays.
            pub fn anvil(left: &Compound, right: &Compound, name: Option<&str>, creative: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<(Option<Compound>, i32, i32)> {
                let (left, right, name) = (left.clone(), right.clone(), name.map(str::to_string));
                run(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(1);
                    let about = item_id(&left);
                    let made = to_java(&Tag::Compound(left)).and_then(|left| anvil_of(left, to_java(&Tag::Compound(right))?, name.as_deref(), creative)).and_then(|made| if made.is_none() { Ok(Tag::End) } else { from_java(&made) });
                    let mut made = match made {
                        Ok(Tag::Compound(made)) => made,
                        Ok(_) => return None,
                        Err(e) => {
                            said(format!("{} on an anvil stopped in its Java, Horizon's own goes on: {}", about, j::jdescribe(&e)));
                            return None;
                        }
                    };
                    let result = if let Some(Tag::Compound(result)) = made.remove(&JavaString::from("result")) { Some(result) } else { None };
                    let number = |key: &str| if let Some(Tag::Int(n)) = made.get(&JavaString::from(key)) { *n } else { 0 };
                    Some((result, number("cost"), number("material")))
                }, world)
                .flatten()
            }

            /// The mod's items a dispenser does something of the mod's with (HorizonBridge.dispensed): asked as the package registers.
            pub fn dispensed() -> Vec<String> {
                let told = run(|| if LOADED.is_err() { None } else { dispensed_of().ok().flatten() }, &mut |_| None);
                told.flatten().unwrap_or_default().lines().map(str::to_string).collect()
            }

            /// A dispenser at `at` is about to give `stack`: what the mod does with it: what is left in its slot (None: nothing) and the sound it makes. None: Horizon's own goes on.
            pub fn dispense(stack: &Compound, at: [i32; 3], world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<(Option<Compound>, i32)> {
                let stack = stack.clone();
                run(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(1);
                    let done = to_java(&Tag::Compound(stack.clone())).and_then(|tag| dispense_of(tag, at)).and_then(|done| if done.is_none() { Ok(Tag::End) } else { from_java(&done) });
                    let done = match done {
                        Ok(Tag::Compound(done)) => done,
                        Ok(_) => return None,
                        Err(e) => {
                            said(format!("a dispenser's {} stopped in its Java, Horizon's own goes on: {}", item_id(&stack), j::jdescribe(&e)));
                            return None;
                        }
                    };
                    let left = match done.get(&JavaString::from("left")) {
                        Some(Tag::Compound(left)) if !left.is_empty() => Some(left.clone()),
                        _ => None,
                    };
                    let event = if let Some(Tag::Int(event)) = done.get(&JavaString::from("event")) { *event } else { 0 };
                    Some((left, event))
                }, world)
                .flatten()
            }

            /// The mod's ticket controllers: each's id, whether it validates its tickets (HorizonTickets.controllers).
            pub fn ticket_controllers() -> Vec<(String, bool)> {
                let told = run(|| if LOADED.is_err() { None } else { ticket_controllers_of().ok().flatten() }, &mut |_| None);
                told.flatten().unwrap_or_default().lines().filter_map(|line| line.split_once(' ')).map(|(id, validates)| (id.to_string(), validates == "true")).collect()
            }

            /// The tickets of one of them a level has loaded, a line each ("owner x z ticking"): the mod validates them.
            pub fn validate_tickets(controller: &str, tickets: String, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                let controller = controller.to_string();
                run(move || {
                    let _side = Side::enter(1);
                    if let Err(e) = validate_tickets_of(&controller, &tickets) {
                        said(format!("the tickets of {} couldn't be validated: {}", controller, j::jdescribe(&e)));
                    }
                }, world);
            }

            /// What the mod's own renderer of items draws of a stack; without one, of `item`'s own, with so much water in it (HorizonBridge.itemDrawn).
            pub fn item_drawn(stack: Option<&Compound>, item: &str, height: i32, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Vec<Painted> {
                let (stack, item) = (stack.cloned(), item.to_string());
                let drawn = run(move || {
                    if LOADED.is_err() {
                        return Vec::new();
                    }
                    let _side = Side::enter(2);
                    j::jdrawn();
                    let what = if item.is_empty() { stack.as_ref().map(item_id).unwrap_or_default() } else { item.clone() };
                    match to_java(&Tag::Compound(stack.unwrap_or_default())).and_then(|tag| item_drawn_of(tag, &item, height)) {
                        Ok(_) => painted(),
                        Err(e) => {
                            j::jdrawn();
                            said(format!("{what}: what its renderer draws stopped in the mod's Java: {}", j::jdescribe(&e)));
                            Vec::new()
                        }
                    }
                }, world);
                drawn.unwrap_or_default()
            }

            /// The faces of the model the mod's own code gives a stack as it is shown there, whoever holds it (HorizonBridge.itemMade); None: its model is its file's, or its Java stopped.
            pub fn item_made(stack: &Compound, display: &str, owner: (bool, bool, i32), seed: i32, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Vec<Painted>> {
                let (stack, display) = (stack.clone(), display.to_string());
                run(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(2);
                    j::jdrawn();
                    match to_java(&Tag::Compound(stack.clone())).and_then(|tag| item_made_of(tag, &display, owner, seed)) {
                        Ok(made) => made.then(painted),
                        Err(e) => {
                            j::jdrawn();
                            said(format!("{}: the model the mod gives it stopped in the mod's Java: {}", item_id(&stack), j::jdescribe(&e)));
                            None
                        }
                    }
                }, world)
                .flatten()
            }

            /// The numbers the model of a stack changes by, by their names; `owner`: whether this client's player holds it, uses it, and for how long still.
            pub fn item_numbers(stack: &Compound, owner: (bool, bool, i32), seed: i32, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Vec<(String, f32)> {
                let stack = stack.clone();
                let told = run(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(2);
                    match to_java(&Tag::Compound(stack.clone())).and_then(|tag| item_numbers_of(tag, owner, seed)) {
                        Ok(told) => told,
                        Err(e) => {
                            said(format!("{}: the numbers its model changes by stopped in the mod's Java: {}", item_id(&stack), j::jdescribe(&e)));
                            None
                        }
                    }
                }, world);
                told.flatten().unwrap_or_default().lines().filter_map(|line| line.split_once(' ')).filter_map(|(name, n)| Some((name.to_string(), n.parse().ok()?))).collect()
            }

            /// The players whose menu the mod's Java opened since this was last asked, but by a use Horizon was answered (HorizonBridge.menusOpened).
            pub fn menus_opened(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Vec<u128> {
                let told = run(|| {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(1);
                    menus_opened_of().ok().flatten()
                }, world);
                let number = |n: &str| n.parse::<i64>().ok().map(|n| u128::from(n as u64));
                told.flatten().unwrap_or_default().lines().filter_map(|line| line.split_once(' ')).filter_map(|(most, least)| Some(number(most)? << 64 | number(least)?)).collect()
            }

            /// How the menu a player has open is laid out (HorizonBridge.menuLayout): its title (JSON), its type, how large its screen is, where its own slots and the player's first row are.
            pub struct Layout {
                pub title: String,
                pub kind: String,
                pub size: [i32; 2],
                pub own: Vec<[i32; 2]>,
                pub rows: Option<[i32; 2]>,
            }

            pub fn menu_layout(player: u128, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Layout> {
                let told = run(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(1);
                    match menu_layout_of(player) {
                        Ok(told) => told,
                        Err(e) => {
                            said(format!("how a menu is laid out couldn't be asked: {}", j::jdescribe(&e)));
                            None
                        }
                    }
                }, world);
                let told = told.flatten()?;
                let mut lines = told.split('\\n');
                let pair = |text: &str, by: char| -> Option<[i32; 2]> {
                    let (x, y) = text.split_once(by)?;
                    Some([x.parse().ok()?, y.parse().ok()?])
                };
                let (title, own, rows, kind, size) = (lines.next()?, lines.next()?, lines.next()?, lines.next()?, lines.next()?);
                let size = pair(size, ' ').filter(|s| s[0] > 0).unwrap_or([176, 166]);
                Some(Layout { title: title.to_string(), kind: kind.to_string(), size, own: own.split(' ').filter_map(|p| pair(p, ',')).collect(), rows: pair(rows, ',') })
            }

            /// `player` clicked in their menu (HorizonBridge.menuClick), `how`: the button, the kind of click. What is on their cursor then; None when nothing was done.
            pub fn menu_click(player: u128, slot: i32, how: [i32; 2], carried: Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Compound> {
                run(move || {
                    let _side = Side::enter(1);
                    let done = to_java(&Tag::Compound(carried)).and_then(|carried| menu_click_of(player, slot, how, carried)).and_then(|done| if done.is_none() { Ok(Tag::End) } else { from_java(&done) });
                    match done {
                        Ok(Tag::Compound(mut done)) => match done.remove(&JavaString::from("carried")) {
                            Some(Tag::Compound(carried)) => Some(carried),
                            _ => Some(Compound::new()),
                        },
                        Ok(_) => None,
                        Err(e) => {
                            said(format!("a click in a menu stopped in the mod's Java: {}", j::jdescribe(&e)));
                            None
                        }
                    }
                }, world)
                .flatten()
            }

            /// What the own slots of `player`'s menu hold, in their order; None when it is to be closed (looked at when `check`), or none is open.
            pub fn menu_shown(player: u128, check: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Vec<Compound>> {
                run(move || {
                    let _side = Side::enter(1);
                    match menu_shown_of(player, check).and_then(|done| if done.is_none() { Ok(Tag::End) } else { from_java(&done) }) {
                        Ok(Tag::Compound(mut done)) => {
                            if done.get(&JavaString::from("closes")).is_some() {
                                return None;
                            }
                            match done.remove(&JavaString::from("own")) {
                                Some(Tag::List(all)) => Some(all.into_iter().map(|t| if let Tag::Compound(c) = t { c } else { Compound::new() }).collect()),
                                _ => Some(Vec::new()),
                            }
                        }
                        Ok(_) => None,
                        Err(e) => {
                            said(format!("what a menu's slots hold couldn't be asked: {}", j::jdescribe(&e)));
                            None
                        }
                    }
                }, world)
                .flatten()
            }

            /// `who` right-clicked one of the mod's own entities, at `at` from its feet (HorizonBridge.entityInteracts): as InteractionResult's (used_item), and whether a menu is open now.
            pub fn entity_interacts(number: i32, who: Compound, at: [f64; 3], world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<(i32, bool)> {
                run(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(1);
                    let done = to_java(&Tag::Compound(who)).and_then(|who| entity_interacts_of(number, who, at)).and_then(|done| if done.is_none() { Ok(Tag::End) } else { from_java(&done) });
                    match done {
                        Ok(Tag::Compound(done)) => {
                            let number = |key: &str| if let Some(Tag::Int(n)) = done.get(&JavaString::from(key)) { *n } else { 0 };
                            Some((number("result"), number("opened") & 2 != 0))
                        }
                        Ok(_) => None,
                        Err(e) => {
                            said(format!("an entity of the mod's right-clicked stopped in its Java: {}", j::jdescribe(&e)));
                            None
                        }
                    }
                }, world)
                .flatten()
            }

            /// The game's events one of the mod's listeners hears (HorizonEvents), by their names there; None when its Java can't say.
            pub fn heard() -> Option<BTreeSet<String>> {
                run(|| if LOADED.is_err() { None } else { heard_of().ok().flatten() }, &mut |_| None).flatten().map(|all| all.split(',').filter(|n| !n.is_empty()).map(str::to_string).collect())
            }

            /// One of them happens, on the server: what the listeners make of it; None when that couldn't be told.
            pub fn event(name: &str, about: Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Compound> {
                event_on(1, name, about, world)
            }

            /// As `event`, of a player's client.
            pub fn client_event(name: &str, about: Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Compound> {
                event_on(2, name, about, world)
            }

            fn event_on(side: i32, name: &str, about: Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Compound> {
                let name = name.to_string();
                // In the middle of an answer too: what the Java does (it hurts one, sends one elsewhere) may bring it about.
                run_within(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(side);
                    match to_java(&Tag::Compound(about)).and_then(|about| event_of(&name, about)).and_then(|done| if done.is_none() { Ok(Tag::End) } else { from_java(&done) }) {
                        Ok(Tag::Compound(done)) => Some(done),
                        Ok(_) => None,
                        Err(e) => {
                            said(format!("the event {name} stopped in the mod's Java: {}", j::jdescribe(&e)));
                            None
                        }
                    }
                }, world)
                .flatten()
            }

            /// What the mod draws over a stack's icon (HorizonClient.decorate), from its corner.
            pub fn decorations(stack: Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Vec<Drawn> {
                run(move || {
                    let what = "what the mod draws over an item";
                    if LOADED.is_err() || gives_up(what) {
                        return Vec::new();
                    }
                    let _side = Side::enter(2);
                    j::jdrawn();
                    let about: Compound = [("stack".into(), Tag::Compound(stack))].into_iter().collect();
                    if let Err(e) = to_java(&Tag::Compound(about)).and_then(|about| event_of("icon_drawn", about)) {
                        stopped(what, &e);
                    }
                    let (mut under, over) = ordered(j::jdrawn());
                    under.extend(over);
                    under
                }, world)
                .unwrap_or_default()
            }

            /// The tag last handed with an answer and not taken yet (hand): none is left.
            pub fn handed() -> Option<Tag> {
                HANDED.with(|h| h.borrow_mut().take())
            }

            /// Whether a question is of the game's data (of_data).
            pub fn of_data_text(question: &str) -> bool {
                of_data(&question.encode_utf16().take(16).collect::<Vec<_>>())
            }

            /// The mod's commands, as Horizon's dispatcher takes them (HorizonCommands.usages): each usage after the level it asks for.
            pub fn commands(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Vec<(u8, String)> {
                let told = run(|| {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(1);
                    match commands_of() {
                        Ok(told) => told,
                        Err(e) => {
                            said(format!("the mod's commands couldn't be asked: {}", j::jdescribe(&e)));
                            None
                        }
                    }
                }, world);
                let told = told.flatten().unwrap_or_default();
                told.lines().filter_map(|line| line.split_once(' ')).filter_map(|(level, usage)| Some((level.parse().ok()?, usage.to_string()))).collect()
            }

            /// One of them run by `player` (an empty name: no player), who may do so much, from there: `words` those of it, `given` its arguments (HorizonCommands.run). Why it failed,
            /// as a text in the game's JSON; empty when it did not.
            pub fn command(player: Player, allowed: i32, at: [f64; 3], words: String, given: String, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> String {
                run(move || {
                    let _side = Side::enter(1);
                    match command_of(&player, allowed, at, &words, &given) {
                        Ok(why) => why.unwrap_or_default(),
                        Err(e) => {
                            let why = format!("the command {} stopped in the mod's Java: {}", words, j::jdescribe(&e));
                            said(why.clone());
                            format!("{{\\"text\\":{:?},\\"color\\":\\"red\\"}}", why)
                        }
                    }
                }, world)
                .unwrap_or_default()
            }

            /// How fast `player` breaks the mod's block at `at` beside what Horizon has of it (HorizonBridge.breaking).
            pub fn breaking(player: Player, at: [i32; 3], side: i32, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<f32> {
                run(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::enter(side);
                    match breaking_of(&player, at) {
                        Ok(share) => Some(share),
                        Err(e) => {
                            said(format!("how fast {} breaks the block at {:?} stopped in the mod's Java: {}", player.1, at, j::jdescribe(&e)));
                            None
                        }
                    }
                }, world)
                .flatten()
            }

            /// The enchantments a stack of the mod's has, those its item gives it by itself too, with their levels (HorizonBridge.enchantments); None when they couldn't be told.
            pub fn enchantments(stack: &Compound) -> Option<Vec<(String, u32)>> {
                let stack = stack.clone();
                let told = run_within(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::or(1);
                    match to_java(&Tag::Compound(stack.clone())).and_then(enchantments_of) {
                        Ok(told) => told,
                        Err(e) => {
                            said(format!("{}: its enchantments stopped in its Java: {}", item_id(&stack), j::jdescribe(&e)));
                            None
                        }
                    }
                }, &mut |_| None)
                .flatten()?;
                Some(told.lines().filter_map(|line| line.split_once(' ')).filter_map(|(id, level)| Some((id.to_string(), level.parse().ok()?))).collect())
            }

            /// What a stack of the mod's changes of whoever has it, as the mod's listeners leave it (HorizonBridge.attributes): None when they leave it as it was.
            pub fn attributes(stack: &Compound, given: &str) -> Option<String> {
                let (stack, given) = (stack.clone(), given.to_string());
                run_within(move || {
                    if LOADED.is_err() {
                        return None;
                    }
                    let _side = Side::or(1);
                    match to_java(&Tag::Compound(stack.clone())).and_then(|tag| attributes_of(tag, &given)) {
                        Ok(told) => told,
                        Err(e) => {
                            said(format!("{}: what it changes of whoever has it stopped in its Java: {}", item_id(&stack), j::jdescribe(&e)));
                            None
                        }
                    }
                }, &mut |_| None)
                .flatten()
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

    /** What the module asks for other mods of the energy and the tanks of the mod's blocks (SHARES). */
    static String shares(Map<String, String> f) {
        return SHARES.stream().allMatch(s -> f.containsKey(s[0])) ? """
                /// Whether other mods are offered the energy and the tanks of the mod's blocks.
                pub const SHARES: bool = true;

                /// What another mod asks of the energy of the mod's block at `pos` through its side (HorizonBridge.sideEnergy): None where it has none, or its Java can't be asked now.
                pub fn side_energy(pos: At, side: i32, what: i32, amount: u32, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<u32> {
                    let amount = amount.min(i32::MAX as u32) as i32;
                    shared(pos, what > 4, move || {sideEnergy}(pos[0], pos[1], pos[2], side, what, amount), world).and_then(|n| u32::try_from(n).ok())
                }

                /// Its tanks there (HorizonBridge.sideTanks), each its fluid ("-", none; "?", one no other mod is told of), how much of it and the most.
                pub fn side_tanks(pos: At, side: i32, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Vec<(String, u32, u32)>> {
                    let ask = move || Ok({sideTanks}(pos[0], pos[1], pos[2], side)?.and_then(|s| j::jbridge_units(&Some(s))).map(|u| String::from_utf16_lossy(&u)));
                    let told = shared(pos, false, ask, world).flatten()?;
                    let tank = |line: &str| {
                        let mut words = line.split(' ');
                        Some((words.next()?.to_string(), words.next()?.parse().ok()?, words.next()?.parse().ok()?))
                    };
                    told.lines().map(tank).collect()
                }

                /// What another mod asks of them (HorizonBridge.sideFluids).
                pub fn side_fluids(pos: At, side: i32, what: i32, tank: usize, fluid: &str, amount: u32, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<u32> {
                    let (fluid, amount) = (fluid.to_string(), amount.min(i32::MAX as u32) as i32);
                    shared(pos, what > 2, move || {sideFluids}(pos[0], pos[1], pos[2], side, what, tank as i32, text(&fluid), amount), world).and_then(|n| u32::try_from(n).ok())
                }

                /// That, asked of the Java where that block is: the block entities it made on its way are kept, and the one there saved once something of it changed (`done`).
                fn shared<T: Send + 'static>(pos: At, done: bool, ask: impl FnOnce() -> j::JR<T> + Send + 'static, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<T> {
                    if waiting() {
                        return None;
                    }
                    let asked = move || {
                        if LOADED.is_err() {
                            return None;
                        }
                        let _side = Side::enter(1);
                        let asked = ask();
                        let mut kept = lock(&KEPT);
                        adopt(&mut kept);
                        if let Some(k) = kept.get_mut(&pos) {
                            k.unsaved |= done;
                        }
                        match asked {
                            Ok(told) => Some(told),
                            Err(e) => {
                                said(format!("at {:?}: what a side of it gives other mods stopped in its Java: {}", pos, j::jdescribe(&e)));
                                None
                            }
                        }
                    };
                    run_at(pos[3], asked, world).flatten()
                }

                """ : """
                /// Other mods are offered neither energy nor tanks of the mod's blocks: the translation hasn't what says them.
                pub const SHARES: bool = false;

                pub fn side_energy(_: At, _: i32, _: i32, _: u32, _: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<u32> {
                    None
                }

                pub fn side_tanks(_: At, _: i32, _: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Vec<(String, u32, u32)>> {
                    None
                }

                pub fn side_fluids(_: At, _: i32, _: i32, _: usize, _: &str, _: u32, _: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<u32> {
                    None
                }

                """;
    }

    /** The part of TEMPLATE about the mod's config files: a constant of its own, each at most 65535 bytes. */
    private static final String REACH = """
            /// What Horizon's hoppers and other mods ask of a side of a block entity of the mod's (HorizonBridge.sideItems).
            pub enum Reach {
                /// What each of its slots holds.
                All,
                /// Whether that stack may be in that one, and how many of it that one holds at most.
                Fits(usize, Compound),
                Room(usize, Compound),
                /// That stack put there, by its Java itself, or only tried: how many of it went in.
                Give(usize, Compound),
                Try(usize, Compound),
                /// So many taken out of it, by its Java itself, or only tried: how many came.
                Draw(usize, u32),
                Show(usize, u32),
                /// What that stack put there would change, or so many taken out of it.
                Put(usize, Compound),
                Take(usize, u32),
            }

            /// What came of it: its number; what its slots hold, one of each and how many; which of the block entity's own slots would change, by how many of what.
            #[derive(Default)]
            pub struct Reached {
                pub number: u32,
                pub holds: Vec<Option<(Compound, u32)>>,
                pub moves: Option<(usize, i32, Compound)>,
            }

            /// The side `side` (in Direction's order; -1, none in particular) of the block entity at `pos`, as its Java's own item handler there has it: `items`, Horizon's slots now, are given to it
            /// first, and stay the truth: what would change of them is for whoever asks to change, in its transaction, its Java given it at its next turn. None where it has no such handler, or isn't
            /// there yet.
            pub fn reach(pos: At, side: i32, items: Vec<Option<Compound>>, what: Reach, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Reached> {
                if waiting() {
                    return None;
                }
                run_at(pos[3], move || reach_here(pos, side, &items, what), world).flatten()
            }

            fn reach_here(pos: At, side: i32, items: &[Option<Compound>], what: Reach) -> Option<Reached> {
                if LOADED.is_err() {
                    return None;
                }
                let _side = Side::enter(1);
                let mut kept = lock(&KEPT);
                let k = kept.get_mut(&pos).filter(|k| k.loaded)?;
                match reached(k, side, items, what) {
                    Ok(done) => done,
                    Err(e) => {
                        said(format!("{} at {:?}: what a side of it takes or gives stopped in its Java: {}", k.id, pos, j::jdescribe(&e)));
                        None
                    }
                }
            }

            fn reached(k: &mut Kept, side: i32, items: &[Option<Compound>], what: Reach) -> j::JR<Option<Reached>> {
                sync_in(k, items)?;
                let (what, slot, stack, amount) = match what {
                    Reach::All => (0, 0, Compound::new(), 0),
                    Reach::Fits(slot, stack) => (1, slot, stack, 0),
                    Reach::Room(slot, stack) => (2, slot, stack, 0),
                    Reach::Put(slot, stack) => (3, slot, stack, 0),
                    Reach::Take(slot, amount) => (4, slot, Compound::new(), amount),
                    Reach::Try(slot, stack) => (5, slot, stack, 0),
                    Reach::Give(slot, stack) => (6, slot, stack, 0),
                    Reach::Show(slot, amount) => (7, slot, Compound::new(), amount),
                    Reach::Draw(slot, amount) => (8, slot, Compound::new(), amount),
                };
                let (stack, amount) = (to_java(&Tag::Compound(stack))?, amount.min(i32::MAX as u32) as i32);
                if what == 3 || what == 4 {
                    let Tag::Compound(moves) = from_java(&{sideMoves}(k.object.clone(), side, what, slot as i32, stack, amount)?)? else {
                        return Ok(None);
                    };
                    let int = |name: &str| if let Some(Tag::Int(n)) = moves.get(&JavaString::from(name)) { *n } else { 0 };
                    let one = if let Some(Tag::Compound(one)) = moves.get(&JavaString::from("one")) { Some((int("slot") as usize, int("by"), one.clone())) } else { None };
                    return Ok(Some(Reached { number: int("number") as u32, moves: one, ..Reached::default() }));
                }
                let number = {sideItems}(k.object.clone(), side, what, slot as i32, stack, amount)?;
                let mut done = Reached { number: number.max(0) as u32, ..Reached::default() };
                if number < 0 {
                    return Ok(None);
                }
                if let (0, Tag::Compound(holds)) = (what, if what == 0 { from_java(&{sideHolds}(k.object.clone(), side)?)? } else { Tag::Compound(Compound::new()) }) {
                    let of = |name: String| holds.get(&JavaString::from(name.as_str()));
                    done.holds = (0..number)
                        .map(|i| match (of(i.to_string()), of(format!("n{i}"))) {
                            (Some(Tag::Compound(one)), Some(Tag::Int(n))) => Some((one.clone(), (*n).max(0) as u32)),
                            _ => None,
                        })
                        .collect();
                }
                k.unsaved |= what == 6 || what == 8;
                Ok(Some(done))
            }

            """;

    private static final String CONFIGS = """
            /// The game's folder, as Horizon says it when the mod registers what it has (lib.rs, register), and the mod's id.
            static FOLDER: Mutex<Option<(std::path::PathBuf, String)>> = Mutex::new(None);

            pub fn configs_in(folder: std::path::PathBuf, of: &str) {
                *lock(&FOLDER) = Some((folder, of.to_string()));
            }

            /// Where Horizon lets the mod keep, in `config/`, what NeoForge keeps in `file` there: in the folder of its id, or beside it in a file its id begins ("Mekanism/client.toml" is
            /// "mekanism/client.toml").
            pub fn config_at(file: &str) -> String {
                let Some(of) = lock(&FOLDER).as_ref().map(|f| f.1.clone()) else {
                    return file.to_string();
                };
                match file.split_once('/') {
                    Some((folder, rest)) if folder.eq_ignore_ascii_case(&of) => format!("{of}/{rest}"),
                    None if file.strip_prefix(of.as_str()).is_some_and(|rest| rest.starts_with(['-', '.'])) => file.to_string(),
                    _ => format!("{of}/{file}"),
                }
            }

            /// "configsave FILE", then its text: values of a config of the mod's own changed as the game runs (what a viewer shows, where a window was left), which NeoForge writes in its file.
            /// None for any other question.
            fn config_saved(question: &[u16]) -> Option<bool> {
                const ASKED: &[u8] = b"configsave ";
                if question.len() <= ASKED.len() || !question.iter().zip(ASKED).all(|(a, b)| *a == u16::from(*b)) {
                    return None;
                }
                let question = String::from_utf16_lossy(&question[ASKED.len()..]);
                let (file, content) = question.split_once('\\n')?;
                let Some((folder, _)) = lock(&FOLDER).clone() else {
                    return Some(false);
                };
                let file = &config_at(file);
                let there = std::path::Path::new(file).components().all(|c| matches!(c, std::path::Component::Normal(_)));
                let written = if there { std::fs::write(folder.join("config").join(file), content).map_err(|e| e.to_string()) } else { Err("it isn't in config/".to_string()) };
                if let Err(e) = &written {
                    said(format!("its config {file} couldn't be written: {e}"));
                }
                Some(written.is_ok())
            }

            /// The configs the mod registers (ModContainer.registerConfig), each its kind ("common", "client", "server",
            /// "startup"), its file in `config/` (config_at) and the text of a new one, as NeoForge writes it: the mod is loaded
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
                        (Some(kind), Some(file), Some(text)) => out.push((kind, config_at(&file), text)),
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
                // By the name the mod gave it.
                let named = (0..{configCount}().unwrap_or(0)).filter_map(|i| {configFile}(i).ok().and_then(|s| j::jbridge_units(&s))).map(|u| String::from_utf16_lossy(&u)).find(|n| config_at(n) == file);
                match {configLoad}(text(named.as_deref().unwrap_or(file)), text(content), reloading) {
                    Ok(found) => found,
                    Err(e) => {
                        said(format!("its config {} couldn't be read: {}", file, j::jdescribe(&e)));
                        false
                    }
                }
            }""";

    static final String TEMPLATE = """
            // Horizon's side of the bridge to the mod's translated Java, written by horizon-port-neoforge (BridgeRust):
            // each block entity of the mod's is an object of the translation, kept for its position, made by its block's
            // newBlockEntity and loaded from the compound Horizon saves; each tick runs the ticker its block gave, then
            // writes what the mod saves back into that compound. The object is made again from the compound when the
            // compound isn't the one written here last (a world loaded, another block in its place).
            use std::cell::RefCell;
            use std::collections::{BTreeMap, BTreeSet, HashMap};
            use std::sync::atomic::{AtomicU64, Ordering};
            use std::sync::mpsc::{Receiver, RecvTimeoutError, Sender, TryRecvError, channel};
            use std::sync::{Arc, LazyLock, Mutex, MutexGuard, TryLockError};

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
                /// Whether Horizon refused to write it last, its chunk going (late).
                refused: bool,
                ticked: u64,
                unsaved: bool,
                new: bool,
                drawn: bool,
                /// Whether its Java asked whom to tell of something as it last ticked: what clients draw of it may have changed.
                told: bool,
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

            {LEVELED}

            static KEPT: LazyLock<Mutex<HashMap<At, Kept>>> = LazyLock::new(|| Mutex::new(HashMap::new()));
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

            /// The package's mods, in the order NeoForge loads them: each its id, its version, its name.
            const MODS: &[(&str, &str, &str)] = &[{MODS}];

            /// The mod, loaded once as NeoForge loads it (its object made, given its event bus), each of them in turn: its
            /// registrations happen then. What went wrong, if anything.
            /// Whether Horizon hands the mod its config files (`native_register_configs` and `native_config_loading`
            /// wired): else its configs are loaded as new ones, each value its default, with the mod.
            const CONFIG_FILES: bool = {CONFIG_FILES};

            /// Whether this process is a player's game, its server in it, not a dedicated server's: said before the mod loads (lib.rs, register).
            pub static ON_CLIENT: std::sync::atomic::AtomicBool = std::sync::atomic::AtomicBool::new(false);

            static LOADED: LazyLock<Result<(), String>> = LazyLock::new(|| {
                // NeoForge loads a mod on its loading threads: the client's side, as EffectiveSide.get says there.
                let _side = Side::enter(2);
                {dist}(ON_CLIENT.load(std::sync::atomic::Ordering::Relaxed)).map_err(|e| j::jdescribe(&e))?;
                {GIVEN}
                for (i, (id, version, name)) in MODS.iter().enumerate() {
                    let bus = {bus}().map_err(|e| j::jdescribe(&e))?;
                    let container = {container}(text(id), text(version), text(name), bus.clone()).map_err(|e| j::jdescribe(&e))?;
                    j::jexport_mod(i, bus, container).map_err(|e| j::jdescribe(&e))?;
                }
                let done = {capabilities}(!CONFIG_FILES).map_err(|e| j::jdescribe(&e));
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

                /// That one where none is yet: what either asks, a stack's bonuses, in the middle of something of the other's.
                fn or(which: i32) -> Side {
                    let before = {side}(which).unwrap_or(0);
                    if before != 0 {
                        let _ = {side}(before);
                    }
                    Side(before)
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
            pub fn tick(block: &str, id: &str, pos: At, nbt: &Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Compound> {
                tick_slots(block, id, pos, nbt, Vec::new(), false, false, world).nbt
            }

            /// As tick, with the block entity's item slots in Horizon, `items` (each Horizon's own form of a saved stack,
            /// None: empty; none when its block has no container): those changed there since they last agreed with the
            /// Java's go to the Java before it ticks, and those it changed come back in what is returned. `energy`:
            /// whether to read its energy too; `drawn`: whether Horizon's clients draw it from its compound.
            pub fn tick_slots(block: &str, id: &str, pos: At, nbt: &Compound, items: Vec<Option<Compound>>, energy: bool, drawn: bool,
                world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Ticked {
                let given = Given { block: block.to_string(), id: id.to_string(), nbt: nbt.clone(), items };
                tick_with(pos, Some(given), energy, drawn, world).unwrap_or_default()
            }

            /// As tick_slots, for a block entity which Horizon holds as its last tick here left it, its slots too (they are
            /// `slots`, and the caller has seen that none changed): nothing of it is copied. None, and nothing ran, when it isn't so.
            pub fn tick_again(id: &str, pos: At, nbt: &Compound, slots: usize, energy: bool, drawn: bool,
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

            fn tick_with(pos: At, given: Option<Given>, energy: bool, drawn: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Ticked> {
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
                run_at(pos[3], tick, world).flatten()
            }

            /// Horizon's item slots of the block entity at `pos`, once the Java's changes were written there, each in
            /// Horizon's own form: what the next tick compares Horizon's slots with.
            pub fn wrote(pos: At, items: &[(usize, Option<Compound>)]) {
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
            static PLACED: LazyLock<Mutex<HashMap<At, (Compound, Option<Player>)>>> = LazyLock::new(|| Mutex::new(HashMap::new()));

            /// The block at `pos` was placed by `player` from `stack` (Horizon's own form of a saved stack): its block entity,
            /// made anew at its next tick, takes the stack's components before it ticks, then its block is told, as the game's
            /// BlockItem.place does once the block is set (applyComponentsFromItemStack, setChanged, Block.setPlacedBy).
            pub fn placed(pos: At, stack: Compound, player: Option<Player>) {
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
            static HAPPENED: LazyLock<Mutex<Vec<(At, Happened)>>> = LazyLock::new(|| Mutex::new(Vec::new()));

            /// The block of the mod's block entity at `pos` was removed from Horizon's world (broken, replaced; `moved`: pushed
            /// by a piston): at the Java's next turn its block and its block entity are told, as the game tells them, and one
            /// placed there again is made anew.
            pub fn removed(pos: At, moved: bool) {
                lock(&PLACED).remove(&pos);
                lock(&HAPPENED).push((pos, Happened::Removed(moved)));
            }

            /// The block at `from`, beside the mod's block entity at `pos`, changed, and says so to its neighbours (`block`: the
            /// block that changed): its block is told at the Java's next turn (HorizonBridge.besideChanged: a machine looks at
            /// its redstone, a cable at that side, a multiblock at its shape).
            pub fn beside(pos: At, block: String, from: [i32; 3], moved: bool) {
                lock(&HAPPENED).push((pos, Happened::Beside(block, from, moved)));
            }

            /// The chunk of the mod's block entity at `pos` was unloaded: it is told so at the Java's next turn, and made again
            /// from its saved compound once the chunk is back.
            pub fn unloaded(pos: At) {
                lock(&HAPPENED).push((pos, Happened::Unloaded));
            }

            /// What the items of the blocks being broken take of their block entity (broken), by position, until they drop
            /// (packed) or the server ticks again.
            static PACKED: LazyLock<Mutex<HashMap<At, Compound>>> = LazyLock::new(|| Mutex::new(HashMap::new()));

            /// The block `block` at `pos` is being broken, and the item its loot table gives, `item`, takes of its block
            /// entity (`id`) what the table copies, `copies` (HorizonBridge.packed): the mod's Java gives it, from the block
            /// entity it keeps there, else from one made of `nbt` (a block that doesn't tick, or hasn't yet). It is kept for
            /// the drop (packed). `items`: the block's slots in Horizon, before they are emptied; what comes back are those whose
            /// items the drop holds, which are to be, or they would spill besides. The others (what the Java can't read, or
            /// what the table doesn't copy) stay there and spill. `items` None: they spill already, and the drop holds none.
            /// None when the Java couldn't tell: nothing is kept for the drop.
            pub fn broken(block: &str, id: &str, pos: At, nbt: &Compound, items: Option<Vec<Option<Compound>>>, item: &str, copies: &str,
                world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Vec<usize>> {
                let (block, id, nbt, item, copies) = (block.to_string(), id.to_string(), nbt.clone(), item.to_string(), copies.to_string());
                run_at(pos[3], move || match broken_here(&block, &id, pos, &nbt, items.as_deref(), &item, &copies) {
                    Ok(taken) => taken,
                    Err(e) => {
                        said(format!("{} at {:?} was broken: what its item takes of it couldn't be read: {}", id, pos, j::jdescribe(&e)));
                        None
                    }
                }, world).flatten()
            }

            /// The components the drop of the block broken at `pos` takes (broken), once: None when its Java gave none.
            pub fn packed(pos: At) -> Option<Compound> {
                lock(&PACKED).remove(&pos)
            }

            fn broken_here(block: &str, id: &str, pos: At, nbt: &Compound, items: Option<&[Option<Compound>]>, item: &str, copies: &str) -> j::JR<Option<Vec<usize>>> {
                if let Err(e) = &*LOADED {
                    said(format!("the mod couldn't be loaded: {}", e));
                    return Ok(None);
                }
                let _side = Side::enter(1);
                let placed = lock(&PLACED).remove(&pos);
                let mut kept = lock(&KEPT);
                tell(&mut kept, true);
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
                // Done by a loot function of the mod's own, it has what that keeps of them, wherever; and none spills, as in NeoForge.
                if copies.contains('\\n') {
                    return Ok(Some(filled));
                }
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
                tell(&mut kept, false);
                if !post {
                    TICKS.fetch_add(1, Ordering::Relaxed);
                    lock(&PACKED).clear();
                    // Those made since the last tick, by what asked for them (find): told they are loaded before any ticks, as a level does.
                    let mut fresh: Vec<At> = kept.iter().filter(|(_, k)| !k.loaded).map(|(pos, _)| *pos).collect();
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
                Ended { writes, world: if TICKS.load(Ordering::Relaxed) % SAVE_EVERY == 0 { world_changed() } else { None }, entities: Vec::new() }
            }

            {CARRIED}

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
                if !post {
                    tell(&mut lock(&KEPT), true);
                }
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

            /// In the game of one who plays on another's server: its data is there (HorizonBridge.dataReceived), its side the client's.
            pub fn data_received(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) {
                run(|| {
                    if LOADED.is_err() {
                        return;
                    }
                    let _side = Side::enter(2);
                    if let Err(e) = {dataReceived}() {
                        said(format!("the server's data stopped in the mod's Java on its client: {}", j::jdescribe(&e)));
                    }
                }, world);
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
            {REACH}
            pub fn takes(pos: At, slot: usize, stack: &Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<u32> {
                let stack = stack.clone();
                run_at(pos[3], move || takes_here(pos, slot, &stack), world).flatten()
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
                let _side = Side::enter(2);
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
            pub fn item_tooltip(stack: &Compound, advanced: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Vec<String>> {
                let stack = stack.clone();
                run(move || item_tooltip_here(&stack, advanced), world).flatten()
            }

            fn item_tooltip_here(stack: &Compound, advanced: bool) -> Option<Vec<String>> {
                if LOADED.is_err() {
                    return None;
                }
                let _side = Side::enter(2);
                let tag = to_java(&Tag::Compound(stack.clone())).ok()?;
                let text = match item_tooltip_of(tag, advanced) {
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
            pub fn used(pos: At, player: Player, flags: i32, main: Compound, off: Compound, hit: [f64; 3], face: i32,
                world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<(bool, bool, Option<[i32; 2]>)> {
                run_at(pos[3], move || used_here(pos, &player, flags, main, off, hit, face), world).flatten()
            }

            fn used_here(pos: At, player: &Player, flags: i32, main: Compound, off: Compound, hit: [f64; 3], face: i32) -> Option<(bool, bool, Option<[i32; 2]>)> {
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
                /// Its block goes there, in that state (`result` 5).
                pub places: Option<([i32; 3], String)>,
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
                            said(format!("an item used ({}) stopped in the mod's Java, Horizon's own goes on: {}", how, j::jdescribe(&e)));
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
                    let places = match done.get(&JavaString::from("state")) {
                        Some(Tag::String(state)) => Some((["px", "py", "pz"].map(|k| number(&done, k)), String::from_utf16_lossy(&state.0))),
                        _ => None,
                    };
                    Some(UsedItem { result, opened, changed, places })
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
                /// Quads of any slant, each its corners in order and its colour.
                Quads(Vec<([[f32; 2]; 4], u32)>),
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

            {DRAWS}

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
                    let slants = turned.abs() > 1.0e-4 || turned_too.abs() > 1.0e-4;
                    // A rectangle and quads can be; of the rest, a texture came as quads (HorizonDrawing.turned).
                    if slants && d.kind != 0 && d.kind != 10 {
                        said(format!("a piece of the mod's screen is turned (HorizonDrawing's kind {}): not drawn", d.kind));
                        continue;
                    }
                    let quad = |c: [[f32; 2]; 4], color: u32| (if slants { c.map(|[a, b]| [sx * a + turned_too * b, turned * a + sy * b]) } else { c }, color);
                    let place = |i: usize| d.places.get(i).copied().unwrap_or(0.0);
                    let color = |i: usize| d.numbers.get(i).copied().unwrap_or(-1) as u32;
                    let text = || d.text.as_ref().map(|t| String::from_utf16_lossy(t)).unwrap_or_default();
                    let rect = [place(0), place(1), place(2), place(3)];
                    let of = [place(5), place(6), place(7), place(8)];
                    let (depth, what) = match d.kind {
                        0 if slants => {
                            let [x0, y0, x1, y1] = rect;
                            // One going from a colour to another is as many bands of one.
                            let bands = if color(0) == color(1) { 1 } else { 16 };
                            let part = |i: usize| y0 + (y1 - y0) * i as f32 / bands as f32;
                            let mixed = |i: usize| (0..4).map(|k| 8 * k).fold(0, |all, k| {
                                let [from, to] = [color(0), color(1)].map(|c| f64::from(c >> k & 255));
                                all | (((from + (to - from) * (i as f64 + 0.5) / bands as f64).round() as u32) << k)
                            });
                            (z + place(4), Piece::Quads((0..bands).map(|i| quad([[x0, part(i)], [x1, part(i)], [x1, part(i + 1)], [x0, part(i + 1)]], mixed(i))).collect()))
                        }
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
                        10 => (z, Piece::Quads(d.places.chunks_exact(8).enumerate().map(|(i, c)| quad([[c[0], c[1]], [c[2], c[3]], [c[4], c[5]], [c[6], c[7]]], color(i))).collect())),
                        _ => continue,
                    };
                    let depth = if d.kind == 0 && d.numbers.get(2) == Some(&1) { depth.max(nearest) } else { depth };
                    nearest = nearest.max(depth);
                    let scale = if slants { [1.0, 1.0] } else { [sx, sy] };
                    parts[part].push((depth, Drawn { scale, at: [x, y], clip: clips.last().copied(), what }));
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
                let _side = Side::enter(2);
                match energy_text_of(energy, max) {
                    Ok(text) => text,
                    Err(e) => {
                        said(format!("the energy gauge's text couldn't be made: {}", j::jdescribe(&e)));
                        None
                    }
                }
            }

            fn takes_here(pos: At, slot: usize, stack: &Compound) -> Option<u32> {
                if LOADED.is_err() {
                    return None;
                }
                let kept = lock(&KEPT);
                let k = kept.get(&pos)?;
                let _side = Side::or(1);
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

            {CONFIGS}

            thread_local! {
                /// Whether this thread is waiting for the mod's Java (run).
                static WAITING: std::cell::Cell<bool> = const { std::cell::Cell::new(false) };
            }

            /// `job` on the mod's Java thread, `world` answering what it asks: its result, or None when the thread stopped, or
            /// when this thread already waits for it (Horizon calling back in the middle of an answer), what it runs keeping block entities.
            /// Whether this thread is answering a question of the Java's now: what Horizon calls back in the middle of it can't ask the Java anything.
            pub fn waiting() -> bool {
                WAITING.with(|w| w.get())
            }

            fn run<R: Send + 'static>(job: impl FnOnce() -> R + Send + 'static, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<R> {
                let here = answers_of(world);
                run_at(here, job, world)
            }

            /// As run, of a world known to answer of that level.
            fn run_at<R: Send + 'static>(here: i32, job: impl FnOnce() -> R + Send + 'static, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<R> {
                if WAITING.with(|w| w.get()) {
                    said("Horizon called the mod's Java while it was answering it: that call isn't run".to_string());
                    return None;
                }
                run_in(here, job, world)
            }

            /// The level a world answers of: what it says of its dimension.
            fn answers_of(world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> i32 {
                static DIMENSION: LazyLock<Vec<u16>> = LazyLock::new(|| "dimension".encode_utf16().collect());
                let said = world(&DIMENSION);
                handed();
                said.map_or(-1, |d| number(&String::from_utf16_lossy(&d)))
            }

            /// As run, in the middle of an answer too: the Java thread runs it there and then (Reply::Run). It may ask of the world, not
            /// take the block entities kept (KEPT), which what it is in the middle of may hold.
            fn run_within<R: Send + 'static>(job: impl FnOnce() -> R + Send + 'static, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<R> {
                let here = answers_of(world);
                run_in(here, job, world)
            }

            /// As run_within, of a world known to answer of that level.
            fn run_in<R: Send + 'static>(here: i32, job: impl FnOnce() -> R + Send + 'static, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<R> {
                struct Waiting(bool);
                impl Drop for Waiting {
                    fn drop(&mut self) {
                        WAITING.with(|w| w.set(self.0));
                    }
                }
                let within = Waiting(WAITING.with(|w| w.replace(true)));
                let _turn = if within.0 { None } else { Some(turn(world)) };
                let thread = {
                    let mut thread = lock(&THREAD);
                    if thread.is_none() {
                        *thread = spawn().map(Arc::new);
                    }
                    thread.clone()
                };
                let nested = within.0;
                let job: Job = Box::new(move || {
                    if nested {
                        let _here = Here::enter(here);
                        return Box::new(job()) as Box<dyn std::any::Any + Send>;
                    }
                    Here::set(here);
                    Box::new(job()) as Box<dyn std::any::Any + Send>
                });
                let result = thread.ok_or(()).and_then(|t| {
                    let sent = if within.0 { t.answers.send(Reply::Run(job)).is_ok() } else { t.jobs.send(job).is_ok() };
                    if !sent {
                        return Err(());
                    }
                    loop {
                        // Not held while it is answered: what it is answered with may run another within.
                        let said = hear(&lock(&t.told), world);
                        match said {
                            Some(Told::Ask(question)) => t.answers.send(Reply::Answer(answered(world, &question))).map_err(|_| ())?,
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
            fn tick_here(pos: At, given: Option<&Given>, energy: bool, drawn: bool) -> Option<Ticked> {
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
                tell(&mut kept, true);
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
                if {told}().unwrap_or(false) {
                    TOLD.store(true, Ordering::Relaxed);
                }
                if let Err(e) = {tickWith}(k.ticker.clone(), k.object.clone()) {
                    // The game would stop the server with a crash report; here the block entity is made again from its
                    // compound at the next tick, and what it threw is said once.
                    said(format!("{} at {:?} threw: {}", id, pos, j::jdescribe(&e)));
                    forget(&mut kept, pos);
                    return Some(out);
                }
                (k.ticked, k.unsaved, k.drawn) = (TICKS.load(Ordering::Relaxed), true, drawn);
                k.told |= {told}().unwrap_or(false);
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
            /// setRemoved); one beside a block that changed is told by its block (HorizonBridge.besideChanged), in a turn of its own level's
            /// alone (`ticks`: this is one): Horizon says the redstone of the level that ticks, and of no other.
            fn tell(kept: &mut HashMap<At, Kept>, ticks: bool) {
                let here = HERE.with(|h| h.get());
                let mut waiting: Vec<(At, Happened)> = Vec::new();
                adopt(kept);
                entities_left();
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
                    let [x, y, z, level] = pos;
                    if matches!(what, Happened::Beside(..)) && !(ticks && level == here) {
                        waiting.push((pos, what));
                        continue;
                    }
                    if matches!(what, Happened::Removed(_)) {
                        waiting.retain(|(at, _)| *at != pos);
                    }
                    let _there = There::enter(level);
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
                        // A block hears what changes beside it whether or not its block entity was made yet.
                        (Happened::Beside(..), None) => "a block of the mod's".to_string(),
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
                if !waiting.is_empty() {
                    // Before what came meanwhile.
                    let mut since = lock(&HAPPENED);
                    waiting.append(&mut since);
                    *since = waiting;
                }
            }

            /// The block entity kept at `pos`, if any, let go here and in its level (HorizonBridge.forget): another is made.
            /// The block entity kept there told it is loaded, and its ticker asked for; let go when it can't be.
            fn load(kept: &mut HashMap<At, Kept>, pos: At) -> bool {
                let Some(k) = kept.get_mut(&pos) else {
                    return false;
                };
                let _there = There::enter(pos[3]);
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

            fn forget(kept: &mut HashMap<At, Kept>, pos: At) {
                if kept.remove(&pos).is_some() {
                    let _there = There::enter(pos[3]);
                    if let Err(e) = {forget}(pos[0], pos[1], pos[2]) {
                        said(format!("the block entity at {:?} couldn't be let go in its level: {}", pos, j::jdescribe(&e)));
                    }
                }
            }

            /// The mod's block entity for this place, as a server makes one: loaded from Horizon's compound when that holds
            /// anything (with its id and position, as the game's saved one has them), then in its level, which finds it there
            /// from now on; the stack its block was just placed from gives it its components (`placed`), what it can't take
            /// said. Its first tick tells it that it is loaded (tick_here).
            fn make(block: &str, id: &str, pos: At, nbt: &Compound, placed: Option<&(Compound, Option<Player>)>) -> j::JR<Option<Kept>> {
                let _there = There::enter(pos[3]);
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
                Ok(Some(Kept { id: id.to_string(), object, ticker: None, loaded: false, saved: nbt.clone(), keys: BTreeSet::new(), next: None, refused: false, ticked: 0, unsaved: true, new: true,
                    drawn: false, told: false, horizon: Vec::new(), java: None, slots: 0 }))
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
