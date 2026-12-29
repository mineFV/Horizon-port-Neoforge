package horizonneo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The game's pictures that Minecraft keeps under another name since 1.21.1, by their path under `textures/`: those of 1.21.1 looked for in 26.4.1's, pixel by pixel (essais' tools/moved_pictures.py), each found under
 * one name alone. A mod names them as 1.21.1 does, and a picture under a name that is no more is drawn as black and magenta squares (the empty slots of an armour bar: the maintainer's game, 2026-12-29).
 * Those redrawn since (the beds', the signs') have no counterpart.
 */
final class Moved {
    private Moved() {}

    private static final Map<String, String> PICTURES = new TreeMap<>();

    static {
        for (String line : """
            block/chain block/iron_chain
            block/purpur_pillar block/purpur_pillar_side
            block/quartz_pillar block/quartz_pillar_side
            entity/armadillo entity/armadillo/armadillo
            entity/armorstand/wood entity/armorstand/armorstand
            entity/banner_base entity/banner/banner_base
            entity/bat entity/bat/bat
            entity/beacon_beam entity/beacon/beacon_beam
            entity/cat/all_black entity/cat/cat_all_black
            entity/cat/black entity/cat/cat_black
            entity/cat/british_shorthair entity/cat/cat_british_shorthair
            entity/cat/calico entity/cat/cat_calico
            entity/cat/jellie entity/cat/cat_jellie
            entity/cat/persian entity/cat/cat_persian
            entity/cat/ragdoll entity/cat/cat_ragdoll
            entity/cat/red entity/cat/cat_red
            entity/cat/siamese entity/cat/cat_siamese
            entity/cat/tabby entity/cat/cat_tabby
            entity/cat/white entity/cat/cat_white
            entity/chicken entity/chicken/chicken_temperate
            entity/dolphin entity/dolphin/dolphin
            entity/elytra entity/equipment/wings/elytra
            entity/enchanting_table_book entity/enchantment/enchanting_table_book
            entity/end_gateway_beam entity/end_portal/end_gateway_beam
            entity/end_portal entity/end_portal/end_portal
            entity/endermite entity/endermite/endermite
            entity/experience_orb entity/experience/experience_orb
            entity/fishing_hook entity/fishing/fishing_hook
            entity/fox/snow_fox entity/fox/fox_snow
            entity/fox/snow_fox_sleep entity/fox/fox_snow_sleep
            entity/frog/cold_frog entity/frog/frog_cold
            entity/frog/temperate_frog entity/frog/frog_temperate
            entity/frog/warm_frog entity/frog/frog_warm
            entity/guardian entity/guardian/guardian
            entity/guardian_beam entity/guardian/guardian_beam
            entity/guardian_elder entity/guardian/guardian_elder
            entity/horse/armor/horse_armor_diamond entity/equipment/horse_body/diamond
            entity/horse/armor/horse_armor_gold entity/equipment/horse_body/gold
            entity/horse/armor/horse_armor_iron entity/equipment/horse_body/iron
            entity/lead_knot entity/lead_knot/lead_knot
            entity/llama/brown entity/llama/llama_brown
            entity/llama/creamy entity/llama/llama_creamy
            entity/llama/decor/blue entity/equipment/llama_body/blue
            entity/llama/decor/brown entity/equipment/llama_body/brown
            entity/llama/decor/cyan entity/equipment/llama_body/cyan
            entity/llama/decor/gray entity/equipment/llama_body/gray
            entity/llama/decor/green entity/equipment/llama_body/green
            entity/llama/decor/light_blue entity/equipment/llama_body/light_blue
            entity/llama/decor/light_gray entity/equipment/llama_body/light_gray
            entity/llama/decor/lime entity/equipment/llama_body/lime
            entity/llama/decor/magenta entity/equipment/llama_body/magenta
            entity/llama/decor/orange entity/equipment/llama_body/orange
            entity/llama/decor/pink entity/equipment/llama_body/pink
            entity/llama/decor/purple entity/equipment/llama_body/purple
            entity/llama/decor/red entity/equipment/llama_body/red
            entity/llama/decor/trader_llama entity/equipment/llama_body/trader_llama
            entity/llama/decor/white entity/equipment/llama_body/white
            entity/llama/decor/yellow entity/equipment/llama_body/yellow
            entity/llama/gray entity/llama/llama_gray
            entity/llama/spit entity/llama/llama_spit
            entity/llama/white entity/llama/llama_white
            entity/minecart entity/minecart/minecart
            entity/panda/aggressive_panda entity/panda/panda_aggressive
            entity/panda/brown_panda entity/panda/panda_brown
            entity/panda/lazy_panda entity/panda/panda_lazy
            entity/panda/playful_panda entity/panda/panda_playful
            entity/panda/weak_panda entity/panda/panda_weak
            entity/panda/worried_panda entity/panda/panda_worried
            entity/phantom entity/phantom/phantom
            entity/phantom_eyes entity/phantom/phantom_eyes
            entity/shield_base entity/shield/shield_base
            entity/shield_base_nopattern entity/shield/shield_base_nopattern
            entity/silverfish entity/silverfish/silverfish
            entity/snow_golem entity/snow_golem/snow_golem
            entity/spider_eyes entity/spider/spider_eyes
            entity/strider/strider_saddle entity/equipment/strider_saddle/saddle
            entity/trident entity/trident/trident
            entity/trident_riptide entity/trident/trident_riptide
            entity/turtle/big_sea_turtle entity/turtle/turtle
            entity/wandering_trader entity/wandering_trader/wandering_trader
            entity/witch entity/witch/witch
            entity/wolf/wolf_armor entity/equipment/wolf_body/armadillo_scute
            entity/wolf/wolf_armor_overlay entity/equipment/wolf_body/armadillo_scute_overlay
            environment/sun environment/celestial/sun
            gui/sprites/container/inventory/effect_background_small gui/sprites/container/inventory/effect_background
            gui/sprites/toast/social_interactions gui/sprites/pause_menu/feedback
            item/broken_elytra item/elytra_broken
            item/bundle_filled item/bundle
            item/chain item/iron_chain
            item/empty_armor_slot_boots gui/sprites/container/slot/boots
            item/empty_armor_slot_chestplate gui/sprites/container/slot/chestplate
            item/empty_armor_slot_helmet gui/sprites/container/slot/helmet
            item/empty_armor_slot_leggings gui/sprites/container/slot/leggings
            item/empty_armor_slot_shield gui/sprites/container/slot/shield
            item/empty_slot_amethyst_shard gui/sprites/container/slot/amethyst_shard
            item/empty_slot_axe gui/sprites/container/slot/axe
            item/empty_slot_diamond gui/sprites/container/slot/diamond
            item/empty_slot_emerald gui/sprites/container/slot/emerald
            item/empty_slot_hoe gui/sprites/container/slot/hoe
            item/empty_slot_ingot gui/sprites/container/slot/ingot
            item/empty_slot_lapis_lazuli gui/sprites/container/slot/lapis_lazuli
            item/empty_slot_pickaxe gui/sprites/container/slot/pickaxe
            item/empty_slot_quartz gui/sprites/container/slot/quartz
            item/empty_slot_redstone_dust gui/sprites/container/slot/redstone_dust
            item/empty_slot_shovel gui/sprites/container/slot/shovel
            item/empty_slot_smithing_template_armor_trim gui/sprites/container/slot/smithing_template_armor_trim
            item/empty_slot_smithing_template_netherite_upgrade gui/sprites/container/slot/smithing_template_netherite_upgrade
            item/empty_slot_sword gui/sprites/container/slot/sword
            misc/enchanted_glint_entity misc/enchanted_glint_armor
            models/armor/chainmail_layer_1 entity/equipment/humanoid/chainmail
            models/armor/chainmail_layer_2 entity/equipment/humanoid_leggings/chainmail
            models/armor/diamond_layer_1 entity/equipment/humanoid/diamond
            models/armor/diamond_layer_2 entity/equipment/humanoid_leggings/diamond
            models/armor/gold_layer_1 entity/equipment/humanoid/gold
            models/armor/gold_layer_2 entity/equipment/humanoid_leggings/gold
            models/armor/iron_layer_1 entity/equipment/humanoid/iron
            models/armor/iron_layer_2 entity/equipment/humanoid_leggings/iron
            models/armor/leather_layer_1 entity/equipment/humanoid/leather
            models/armor/leather_layer_1_overlay entity/equipment/humanoid/leather_overlay
            models/armor/leather_layer_2 entity/equipment/humanoid_leggings/leather
            models/armor/leather_layer_2_overlay entity/equipment/humanoid_leggings/leather_overlay
            models/armor/netherite_layer_1 entity/equipment/humanoid/netherite
            models/armor/netherite_layer_2 entity/equipment/humanoid_leggings/netherite
            models/armor/turtle_layer_1 entity/equipment/humanoid/turtle_scute
            trims/color_palettes/amethyst palettes/trim/amethyst
            trims/color_palettes/copper palettes/trim/copper
            trims/color_palettes/diamond palettes/trim/diamond
            trims/color_palettes/diamond_darker palettes/trim/diamond_darker
            trims/color_palettes/emerald palettes/trim/emerald
            trims/color_palettes/gold palettes/trim/gold
            trims/color_palettes/gold_darker palettes/trim/gold_darker
            trims/color_palettes/iron palettes/trim/iron
            trims/color_palettes/iron_darker palettes/trim/iron_darker
            trims/color_palettes/lapis palettes/trim/lapis
            trims/color_palettes/netherite palettes/trim/netherite
            trims/color_palettes/netherite_darker palettes/trim/netherite_darker
            trims/color_palettes/quartz palettes/trim/quartz
            trims/color_palettes/redstone palettes/trim/redstone
            trims/color_palettes/trim_palette palettes/trim_base
            trims/models/armor/bolt trims/entity/humanoid/bolt
            trims/models/armor/bolt_leggings trims/entity/humanoid_leggings/bolt
            trims/models/armor/coast trims/entity/humanoid/coast
            trims/models/armor/coast_leggings trims/entity/humanoid_leggings/coast
            trims/models/armor/dune trims/entity/humanoid/dune
            trims/models/armor/dune_leggings trims/entity/humanoid_leggings/dune
            trims/models/armor/eye trims/entity/humanoid/eye
            trims/models/armor/eye_leggings trims/entity/humanoid_leggings/eye
            trims/models/armor/flow trims/entity/humanoid/flow
            trims/models/armor/flow_leggings trims/entity/humanoid_leggings/flow
            trims/models/armor/host trims/entity/humanoid/host
            trims/models/armor/host_leggings trims/entity/humanoid_leggings/host
            trims/models/armor/raiser trims/entity/humanoid/raiser
            trims/models/armor/raiser_leggings trims/entity/humanoid_leggings/raiser
            trims/models/armor/rib trims/entity/humanoid/rib
            trims/models/armor/rib_leggings trims/entity/humanoid_leggings/rib
            trims/models/armor/sentry trims/entity/humanoid/sentry
            trims/models/armor/sentry_leggings trims/entity/humanoid_leggings/sentry
            trims/models/armor/shaper trims/entity/humanoid/shaper
            trims/models/armor/shaper_leggings trims/entity/humanoid_leggings/shaper
            trims/models/armor/silence trims/entity/humanoid/silence
            trims/models/armor/silence_leggings trims/entity/humanoid_leggings/silence
            trims/models/armor/snout trims/entity/humanoid/snout
            trims/models/armor/snout_leggings trims/entity/humanoid_leggings/snout
            trims/models/armor/spire trims/entity/humanoid/spire
            trims/models/armor/spire_leggings trims/entity/humanoid_leggings/spire
            trims/models/armor/tide trims/entity/humanoid/tide
            trims/models/armor/tide_leggings trims/entity/humanoid_leggings/tide
            trims/models/armor/vex trims/entity/humanoid/vex
            trims/models/armor/vex_leggings trims/entity/humanoid_leggings/vex
            trims/models/armor/ward trims/entity/humanoid/ward
            trims/models/armor/ward_leggings trims/entity/humanoid_leggings/ward
            trims/models/armor/wayfinder trims/entity/humanoid/wayfinder
            trims/models/armor/wayfinder_leggings trims/entity/humanoid_leggings/wayfinder
            trims/models/armor/wild trims/entity/humanoid/wild
            trims/models/armor/wild_leggings trims/entity/humanoid_leggings/wild
            """.split("\n")) {
            String[] pair = line.strip().split(" ");
            PICTURES.put(pair[0], pair[1]);
        }
    }

    /** Where a picture of the game's is now, by its path; the same where it didn't move. */
    static String picture(String path) {
        return PICTURES.getOrDefault(path, path);
    }

    /** The table for the package's code (types.rs), in order. */
    static String rust() {
        StringBuilder b = new StringBuilder("\n/// The game's pictures Minecraft keeps under another name since 1.21.1, by their path under textures/, in order: where each is now.\npub const MOVED: &[(&str, &str)] = &[\n");
        PICTURES.forEach((was, is) -> b.append("    (").append(Machines.rust(was)).append(", ").append(Machines.rust(is)).append("),\n"));
        return b.append("""
                ];

                /// Where a picture of the game's is now.
                #[allow(dead_code)]
                pub fn moved(path: &str) -> &str {
                    MOVED.binary_search_by(|p| p.0.cmp(path)).map_or(path, |i| MOVED[i].1)
                }
                """).toString();
    }

    /** The mod's models that name one of them, naming it where it is now: the files written again go in `made`. */
    static void models(Map<String, Path> resources, Map<String, byte[]> made) throws java.io.IOException {
        java.util.Set<String> files = new java.util.TreeSet<>(resources.keySet());
        files.addAll(made.keySet());
        for (String file : files) {
            String[] parts = file.split("/", 4);
            if (parts.length < 4 || !parts[0].equals("assets") || !parts[2].equals("models") || !file.endsWith(".json")) continue;
            byte[] bytes = made.containsKey(file) ? made.get(file) : Files.readAllBytes(resources.get(file));
            Object json;
            try {
                json = Json.parse(new String(bytes, StandardCharsets.UTF_8));
            } catch (Json.Invalid e) {
                // One Horizon can't read either: said elsewhere.
                continue;
            }
            if (!(json instanceof Map<?, ?> model) || !(model.get("textures") instanceof Map<?, ?> textures)) continue;
            Map<String, Object> now = new TreeMap<>();
            textures.forEach((name, picture) -> now.put(String.valueOf(name), picture instanceof String id ? named(id) : picture));
            if (now.equals(textures)) continue;
            Map<String, Object> written = new java.util.LinkedHashMap<>();
            model.forEach((key, value) -> written.put(String.valueOf(key), key.equals("textures") ? now : value));
            made.put(file, Json.write(written).getBytes(StandardCharsets.UTF_8));
        }
    }

    /** A model's picture, `minecraft:block/x` or `block/x`: only a block's or an item's can take its place there. */
    private static String named(String id) {
        if (id.startsWith("#") || id.indexOf(':') >= 0 && !id.startsWith("minecraft:")) return id;
        String is = picture(id.substring(id.indexOf(':') + 1));
        return is.equals(id.substring(id.indexOf(':') + 1)) || List.of("block/", "item/").stream().noneMatch(is::startsWith) ? id : "minecraft:" + is;
    }
}
