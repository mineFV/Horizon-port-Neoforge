package net.minecraft.world.item;

import java.util.HashMap;
import java.util.Map;

/** Not the game's: of which of the game's classes each of its own items is, for a mod that tests it or takes it for one. */
public final class HorizonItemKinds {
    private HorizonItemKinds() {}

    /** Each class, then its own by their ids, with what they are made of (observed: essais' explore KindsOf, tools/kinds_of.py). */
    private static final String SAID =
            "AirItem air;" +
            "DoubleHighBlockItem small_dripleaf sunflower lilac rose_bush peony tall_grass large_fern iron_door oak_door spruce_door birch_door jungle_door acacia_door cherry_door dark_oak_door mangrove_door " +
            "bamboo_door crimson_door warped_door copper_door exposed_copper_door weathered_copper_door oxidized_copper_door waxed_copper_door waxed_exposed_copper_door waxed_weathered_copper_door " +
            "waxed_oxidized_copper_door;" +
            "StandingAndWallBlockItem torch soul_torch tube_coral_fan brain_coral_fan bubble_coral_fan fire_coral_fan horn_coral_fan dead_tube_coral_fan dead_brain_coral_fan dead_bubble_coral_fan " +
            "dead_fire_coral_fan dead_horn_coral_fan redstone_torch skeleton_skull wither_skeleton_skull zombie_head creeper_head dragon_head piglin_head;" +
            "PlaceOnWaterBlockItem lily_pad frogspawn;" +
            "GameMasterBlockItem command_block repeating_command_block chain_command_block structure_block jigsaw;" +
            "ScaffoldingBlockItem scaffolding;" +
            "ItemNameBlockItem redstone string wheat_seeds cocoa_beans pumpkin_seeds melon_seeds nether_wart carrot potato torchflower_seeds pitcher_pod beetroot_seeds sweet_berries glow_berries;" +
            "SaddleItem saddle;" +
            "MinecartItem minecart chest_minecart furnace_minecart tnt_minecart hopper_minecart command_block_minecart;" +
            "FoodOnAStickItem carrot_on_a_stick warped_fungus_on_a_stick;" +
            "ElytraItem elytra;" +
            "BoatItem oak_boat oak_chest_boat spruce_boat spruce_chest_boat birch_boat birch_chest_boat jungle_boat jungle_chest_boat acacia_boat acacia_chest_boat cherry_boat cherry_chest_boat dark_oak_boat " +
            "dark_oak_chest_boat mangrove_boat mangrove_chest_boat bamboo_raft bamboo_chest_raft;" +
            "ArmorItem turtle_helmet=turtle,HELMET leather_helmet=leather,HELMET leather_chestplate=leather,CHESTPLATE leather_leggings=leather,LEGGINGS leather_boots=leather,BOOTS " +
            "chainmail_helmet=chainmail,HELMET chainmail_chestplate=chainmail,CHESTPLATE chainmail_leggings=chainmail,LEGGINGS chainmail_boots=chainmail,BOOTS iron_helmet=iron,HELMET " +
            "iron_chestplate=iron,CHESTPLATE iron_leggings=iron,LEGGINGS iron_boots=iron,BOOTS diamond_helmet=diamond,HELMET diamond_chestplate=diamond,CHESTPLATE diamond_leggings=diamond,LEGGINGS " +
            "diamond_boots=diamond,BOOTS golden_helmet=gold,HELMET golden_chestplate=gold,CHESTPLATE golden_leggings=gold,LEGGINGS golden_boots=gold,BOOTS netherite_helmet=netherite,HELMET " +
            "netherite_chestplate=netherite,CHESTPLATE netherite_leggings=netherite,LEGGINGS netherite_boots=netherite,BOOTS;" +
            "AnimalArmorItem wolf_armor=armadillo,CANINE iron_horse_armor=iron,EQUESTRIAN golden_horse_armor=gold,EQUESTRIAN diamond_horse_armor=diamond,EQUESTRIAN leather_horse_armor=leather,EQUESTRIAN;" +
            "FlintAndSteelItem flint_and_steel;" +
            "BowItem bow;" +
            "ArrowItem arrow;" +
            "SwordItem wooden_sword=WOOD stone_sword=STONE golden_sword=GOLD iron_sword=IRON diamond_sword=DIAMOND netherite_sword=NETHERITE;" +
            "ShovelItem wooden_shovel=WOOD stone_shovel=STONE golden_shovel=GOLD iron_shovel=IRON diamond_shovel=DIAMOND netherite_shovel=NETHERITE;" +
            "PickaxeItem wooden_pickaxe=WOOD stone_pickaxe=STONE golden_pickaxe=GOLD iron_pickaxe=IRON diamond_pickaxe=DIAMOND netherite_pickaxe=NETHERITE;" +
            "AxeItem wooden_axe=WOOD stone_axe=STONE golden_axe=GOLD iron_axe=IRON diamond_axe=DIAMOND netherite_axe=NETHERITE;" +
            "HoeItem wooden_hoe=WOOD stone_hoe=STONE golden_hoe=GOLD iron_hoe=IRON diamond_hoe=DIAMOND netherite_hoe=NETHERITE;" +
            "HangingEntityItem painting;" +
            "SignItem oak_sign spruce_sign birch_sign jungle_sign acacia_sign cherry_sign dark_oak_sign mangrove_sign bamboo_sign crimson_sign warped_sign;" +
            "HangingSignItem oak_hanging_sign spruce_hanging_sign birch_hanging_sign jungle_hanging_sign acacia_hanging_sign cherry_hanging_sign dark_oak_hanging_sign mangrove_hanging_sign bamboo_hanging_sign " +
            "crimson_hanging_sign warped_hanging_sign;" +
            "SolidBucketItem powder_snow_bucket;" +
            "SnowballItem snowball;" +
            "MilkBucketItem milk_bucket;" +
            "MobBucketItem pufferfish_bucket salmon_bucket cod_bucket tropical_fish_bucket axolotl_bucket tadpole_bucket;" +
            "BookItem book;" +
            "EggItem egg;" +
            "CompassItem compass;" +
            "BundleItem bundle;" +
            "FishingRodItem fishing_rod;" +
            "SpyglassItem spyglass;" +
            "InkSacItem ink_sac;" +
            "GlowInkSacItem glow_ink_sac;" +
            "DyeItem white_dye=WHITE orange_dye=ORANGE magenta_dye=MAGENTA light_blue_dye=LIGHT_BLUE yellow_dye=YELLOW lime_dye=LIME pink_dye=PINK gray_dye=GRAY light_gray_dye=LIGHT_GRAY cyan_dye=CYAN " +
            "purple_dye=PURPLE blue_dye=BLUE brown_dye=BROWN green_dye=GREEN red_dye=RED black_dye=BLACK;" +
            "BoneMealItem bone_meal;" +
            "BedItem white_bed orange_bed magenta_bed light_blue_bed yellow_bed lime_bed pink_bed gray_bed light_gray_bed cyan_bed purple_bed blue_bed brown_bed green_bed red_bed black_bed;" +
            "MapItem filled_map;" +
            "ShearsItem shears;" +
            "EnderpearlItem ender_pearl;" +
            "PotionItem potion;" +
            "BottleItem glass_bottle;" +
            "EnderEyeItem ender_eye;" +
            "ExperienceBottleItem experience_bottle;" +
            "FireChargeItem fire_charge;" +
            "WindChargeItem wind_charge;" +
            "WritableBookItem writable_book;" +
            "WrittenBookItem written_book;" +
            "MaceItem mace;" +
            "ItemFrameItem item_frame glow_item_frame;" +
            "EmptyMapItem map;" +
            "PlayerHeadItem player_head;" +
            "FireworkRocketItem firework_rocket;" +
            "FireworkStarItem firework_star;" +
            "EnchantedBookItem enchanted_book;" +
            "ArmorStandItem armor_stand;" +
            "LeadItem lead;" +
            "NameTagItem name_tag;" +
            "BannerItem white_banner orange_banner magenta_banner light_blue_banner yellow_banner lime_banner pink_banner gray_banner light_gray_banner cyan_banner purple_banner blue_banner brown_banner " +
            "green_banner red_banner black_banner;" +
            "EndCrystalItem end_crystal;" +
            "ChorusFruitItem chorus_fruit;" +
            "SplashPotionItem splash_potion;" +
            "SpectralArrowItem spectral_arrow;" +
            "TippedArrowItem tipped_arrow;" +
            "LingeringPotionItem lingering_potion;" +
            "ShieldItem shield;" +
            "KnowledgeBookItem knowledge_book;" +
            "DebugStickItem debug_stick;" +
            "DiscFragmentItem disc_fragment_5;" +
            "TridentItem trident;" +
            "CrossbowItem crossbow;" +
            "SuspiciousStewItem suspicious_stew;" +
            "BannerPatternItem flower_banner_pattern creeper_banner_pattern skull_banner_pattern mojang_banner_pattern globe_banner_pattern piglin_banner_pattern flow_banner_pattern guster_banner_pattern;" +
            "InstrumentItem goat_horn;" +
            "HoneycombItem honeycomb;" +
            "HoneyBottleItem honey_bottle;" +
            "BrushItem brush;" +
            "SmithingTemplateItem netherite_upgrade_smithing_template sentry_armor_trim_smithing_template dune_armor_trim_smithing_template coast_armor_trim_smithing_template wild_armor_trim_smithing_template " +
            "ward_armor_trim_smithing_template eye_armor_trim_smithing_template vex_armor_trim_smithing_template tide_armor_trim_smithing_template snout_armor_trim_smithing_template " +
            "rib_armor_trim_smithing_template spire_armor_trim_smithing_template wayfinder_armor_trim_smithing_template shaper_armor_trim_smithing_template silence_armor_trim_smithing_template " +
            "raiser_armor_trim_smithing_template host_armor_trim_smithing_template flow_armor_trim_smithing_template bolt_armor_trim_smithing_template;" +
            "OminousBottleItem ominous_bottle;";
    private static final Map<String, String> KINDS = new HashMap<>();

    static {
        for (String line : SAID.split(";")) {
            String[] w = line.split(" ");
            for (int i = 1; i < w.length; i++) {
                int at = w[i].indexOf('=');
                KINDS.put("minecraft:" + (at < 0 ? w[i] : w[i].substring(0, at)), at < 0 ? w[0] : w[0] + "=" + w[i].substring(at + 1));
            }
        }
    }

    /** The game's of an id, of its own class; null when it is a plain one, or of a class nothing of the mod's tells from another (Library.kinds). */
    public static Item make(String id, net.minecraft.world.level.block.Block down) {
        String said = KINDS.get(id);
        if (said == null) return null;
        int at = said.indexOf('=');
        String given = at < 0 ? "" : said.substring(at + 1);
        return switch (at < 0 ? said : said.substring(0, at)) {
            case "AirItem" -> kindAirItem(down);
            case "DoubleHighBlockItem" -> kindDoubleHighBlockItem(down);
            case "StandingAndWallBlockItem" -> kindStandingAndWallBlockItem(down);
            case "PlaceOnWaterBlockItem" -> kindPlaceOnWaterBlockItem(down);
            case "GameMasterBlockItem" -> kindGameMasterBlockItem(down);
            case "ScaffoldingBlockItem" -> kindScaffoldingBlockItem(down);
            case "ItemNameBlockItem" -> kindItemNameBlockItem(down);
            case "SaddleItem" -> kindSaddleItem();
            case "MinecartItem" -> kindMinecartItem();
            case "FoodOnAStickItem" -> kindFoodOnAStickItem();
            case "ElytraItem" -> kindElytraItem();
            case "BoatItem" -> kindBoatItem();
            case "ArmorItem" -> kindArmorItem(given);
            case "AnimalArmorItem" -> kindAnimalArmorItem(given);
            case "FlintAndSteelItem" -> kindFlintAndSteelItem();
            case "BowItem" -> kindBowItem();
            case "ArrowItem" -> kindArrowItem();
            case "SwordItem" -> kindSwordItem(given);
            case "ShovelItem" -> kindShovelItem(given);
            case "PickaxeItem" -> kindPickaxeItem(given);
            case "AxeItem" -> kindAxeItem(given);
            case "HoeItem" -> kindHoeItem(given);
            case "HangingEntityItem" -> kindHangingEntityItem();
            case "SignItem" -> kindSignItem(down);
            case "HangingSignItem" -> kindHangingSignItem(down);
            case "SolidBucketItem" -> kindSolidBucketItem(down);
            case "SnowballItem" -> kindSnowballItem();
            case "MilkBucketItem" -> kindMilkBucketItem();
            case "MobBucketItem" -> kindMobBucketItem();
            case "BookItem" -> kindBookItem();
            case "EggItem" -> kindEggItem();
            case "CompassItem" -> kindCompassItem();
            case "BundleItem" -> kindBundleItem();
            case "FishingRodItem" -> kindFishingRodItem();
            case "SpyglassItem" -> kindSpyglassItem();
            case "InkSacItem" -> kindInkSacItem();
            case "GlowInkSacItem" -> kindGlowInkSacItem();
            case "DyeItem" -> kindDyeItem(given);
            case "BoneMealItem" -> kindBoneMealItem();
            case "BedItem" -> kindBedItem(down);
            case "MapItem" -> kindMapItem();
            case "ShearsItem" -> kindShearsItem();
            case "EnderpearlItem" -> kindEnderpearlItem();
            case "PotionItem" -> kindPotionItem();
            case "BottleItem" -> kindBottleItem();
            case "EnderEyeItem" -> kindEnderEyeItem();
            case "ExperienceBottleItem" -> kindExperienceBottleItem();
            case "FireChargeItem" -> kindFireChargeItem();
            case "WindChargeItem" -> kindWindChargeItem();
            case "WritableBookItem" -> kindWritableBookItem();
            case "WrittenBookItem" -> kindWrittenBookItem();
            case "MaceItem" -> kindMaceItem();
            case "ItemFrameItem" -> kindItemFrameItem();
            case "EmptyMapItem" -> kindEmptyMapItem();
            case "PlayerHeadItem" -> kindPlayerHeadItem(down);
            case "FireworkRocketItem" -> kindFireworkRocketItem();
            case "FireworkStarItem" -> kindFireworkStarItem();
            case "EnchantedBookItem" -> kindEnchantedBookItem();
            case "ArmorStandItem" -> kindArmorStandItem();
            case "LeadItem" -> kindLeadItem();
            case "NameTagItem" -> kindNameTagItem();
            case "BannerItem" -> kindBannerItem(down);
            case "EndCrystalItem" -> kindEndCrystalItem();
            case "ChorusFruitItem" -> kindChorusFruitItem();
            case "SplashPotionItem" -> kindSplashPotionItem();
            case "SpectralArrowItem" -> kindSpectralArrowItem();
            case "TippedArrowItem" -> kindTippedArrowItem();
            case "LingeringPotionItem" -> kindLingeringPotionItem();
            case "ShieldItem" -> kindShieldItem();
            case "KnowledgeBookItem" -> kindKnowledgeBookItem();
            case "DebugStickItem" -> kindDebugStickItem();
            case "DiscFragmentItem" -> kindDiscFragmentItem();
            case "TridentItem" -> kindTridentItem();
            case "CrossbowItem" -> kindCrossbowItem();
            case "SuspiciousStewItem" -> kindSuspiciousStewItem();
            case "BannerPatternItem" -> kindBannerPatternItem();
            case "InstrumentItem" -> kindInstrumentItem();
            case "HoneycombItem" -> kindHoneycombItem();
            case "HoneyBottleItem" -> kindHoneyBottleItem();
            case "BrushItem" -> kindBrushItem();
            case "SmithingTemplateItem" -> kindSmithingTemplateItem();
            case "OminousBottleItem" -> kindOminousBottleItem();
            default -> null;
        };
    }

    private static String word(String given, int number) {
        return given.split(",")[number];
    }

    private static Tier tier(String name) {
        for (Tiers tier : Tiers.values()) if (tier.name().equals(name)) return tier;
        throw new IllegalArgumentException(name);
    }

    private static net.minecraft.core.Holder<ArmorMaterial> material(String name) {
        return switch (name) {
            case "leather" -> ArmorMaterials.LEATHER;
            case "chainmail" -> ArmorMaterials.CHAIN;
            case "iron" -> ArmorMaterials.IRON;
            case "gold" -> ArmorMaterials.GOLD;
            case "diamond" -> ArmorMaterials.DIAMOND;
            case "turtle" -> ArmorMaterials.TURTLE;
            case "netherite" -> ArmorMaterials.NETHERITE;
            case "armadillo" -> ArmorMaterials.ARMADILLO;
            default -> throw new IllegalArgumentException(name);
        };
    }

    private static ArmorItem.Type type(String name) {
        for (ArmorItem.Type type : ArmorItem.Type.values()) if (type.name().equals(name)) return type;
        throw new IllegalArgumentException(name);
    }

    private static AnimalArmorItem.BodyType body(String name) {
        for (AnimalArmorItem.BodyType type : AnimalArmorItem.BodyType.values()) if (type.name().equals(name)) return type;
        throw new IllegalArgumentException(name);
    }

    private static net.minecraft.world.item.DyeColor color(String name) {
        for (net.minecraft.world.item.DyeColor color : net.minecraft.world.item.DyeColor.values()) if (color.name().equals(name)) return color;
        // A shulker box without one.
        return null;
    }

    private static Item kindAirItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.AirItem(down, new Item.Properties());
    }

    private static Item kindDoubleHighBlockItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.DoubleHighBlockItem(down, new Item.Properties());
    }

    private static Item kindStandingAndWallBlockItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.StandingAndWallBlockItem(down, (net.minecraft.world.level.block.Block) null, new Item.Properties(), net.minecraft.core.Direction.DOWN);
    }

    private static Item kindPlaceOnWaterBlockItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.PlaceOnWaterBlockItem(down, new Item.Properties());
    }

    private static Item kindGameMasterBlockItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.GameMasterBlockItem(down, new Item.Properties());
    }

    private static Item kindScaffoldingBlockItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.ScaffoldingBlockItem(down, new Item.Properties());
    }

    private static Item kindItemNameBlockItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.ItemNameBlockItem(down, new Item.Properties());
    }

    private static Item kindSaddleItem() {
        return new net.minecraft.world.item.SaddleItem(new Item.Properties());
    }

    private static Item kindMinecartItem() {
        return new net.minecraft.world.item.MinecartItem((net.minecraft.world.entity.vehicle.AbstractMinecart.Type) null, new Item.Properties());
    }

    private static Item kindFoodOnAStickItem() {
        return new net.minecraft.world.item.FoodOnAStickItem(new Item.Properties(), (net.minecraft.world.entity.EntityType) null, 0);
    }

    private static Item kindElytraItem() {
        return new net.minecraft.world.item.ElytraItem(new Item.Properties());
    }

    private static Item kindBoatItem() {
        return new net.minecraft.world.item.BoatItem(false, (net.minecraft.world.entity.vehicle.Boat.Type) null, new Item.Properties());
    }

    private static Item kindArmorItem(String given) {
        return new net.minecraft.world.item.ArmorItem(material(word(given, 0)), type(word(given, 1)), new Item.Properties());
    }

    private static Item kindAnimalArmorItem(String given) {
        return new net.minecraft.world.item.AnimalArmorItem(material(word(given, 0)), body(word(given, 1)), false, new Item.Properties());
    }

    private static Item kindFlintAndSteelItem() {
        return new net.minecraft.world.item.FlintAndSteelItem(new Item.Properties());
    }

    private static Item kindBowItem() {
        return new net.minecraft.world.item.BowItem(new Item.Properties());
    }

    private static Item kindArrowItem() {
        return new net.minecraft.world.item.ArrowItem(new Item.Properties());
    }

    private static Item kindSwordItem(String given) {
        return new net.minecraft.world.item.SwordItem(tier(word(given, 0)), new Item.Properties());
    }

    private static Item kindShovelItem(String given) {
        return new net.minecraft.world.item.ShovelItem(tier(word(given, 0)), new Item.Properties());
    }

    private static Item kindPickaxeItem(String given) {
        return new net.minecraft.world.item.PickaxeItem(tier(word(given, 0)), new Item.Properties());
    }

    private static Item kindAxeItem(String given) {
        return new net.minecraft.world.item.AxeItem(tier(word(given, 0)), new Item.Properties());
    }

    private static Item kindHoeItem(String given) {
        return new net.minecraft.world.item.HoeItem(tier(word(given, 0)), new Item.Properties());
    }

    private static Item kindHangingEntityItem() {
        return new net.minecraft.world.item.HangingEntityItem((net.minecraft.world.entity.EntityType) null, new Item.Properties());
    }

    private static Item kindSignItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.SignItem(new Item.Properties(), down, (net.minecraft.world.level.block.Block) null);
    }

    private static Item kindHangingSignItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.HangingSignItem(down, (net.minecraft.world.level.block.Block) null, new Item.Properties());
    }

    private static Item kindSolidBucketItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.SolidBucketItem(down, (net.minecraft.sounds.SoundEvent) null, new Item.Properties());
    }

    private static Item kindSnowballItem() {
        return new net.minecraft.world.item.SnowballItem(new Item.Properties());
    }

    private static Item kindMilkBucketItem() {
        return new net.minecraft.world.item.MilkBucketItem(new Item.Properties());
    }

    private static Item kindMobBucketItem() {
        return new net.minecraft.world.item.MobBucketItem((net.minecraft.world.entity.EntityType) null, net.neoforged.neoforge.registries.HorizonRegistries.fluid("minecraft:water"), (net.minecraft.sounds.SoundEvent) null, new Item.Properties());
    }

    private static Item kindBookItem() {
        return new net.minecraft.world.item.BookItem(new Item.Properties());
    }

    private static Item kindEggItem() {
        return new net.minecraft.world.item.EggItem(new Item.Properties());
    }

    private static Item kindCompassItem() {
        return new net.minecraft.world.item.CompassItem(new Item.Properties());
    }

    private static Item kindBundleItem() {
        return new net.minecraft.world.item.BundleItem(new Item.Properties());
    }

    private static Item kindFishingRodItem() {
        return new net.minecraft.world.item.FishingRodItem(new Item.Properties());
    }

    private static Item kindSpyglassItem() {
        return new net.minecraft.world.item.SpyglassItem(new Item.Properties());
    }

    private static Item kindInkSacItem() {
        return new net.minecraft.world.item.InkSacItem(new Item.Properties());
    }

    private static Item kindGlowInkSacItem() {
        return new net.minecraft.world.item.GlowInkSacItem(new Item.Properties());
    }

    private static Item kindDyeItem(String given) {
        return new net.minecraft.world.item.DyeItem(color(word(given, 0)), new Item.Properties());
    }

    private static Item kindBoneMealItem() {
        return new net.minecraft.world.item.BoneMealItem(new Item.Properties());
    }

    private static Item kindBedItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.BedItem(down, new Item.Properties());
    }

    private static Item kindMapItem() {
        return new net.minecraft.world.item.MapItem(new Item.Properties());
    }

    private static Item kindShearsItem() {
        return new net.minecraft.world.item.ShearsItem(new Item.Properties());
    }

    private static Item kindEnderpearlItem() {
        return new net.minecraft.world.item.EnderpearlItem(new Item.Properties());
    }

    private static Item kindPotionItem() {
        return new net.minecraft.world.item.PotionItem(new Item.Properties());
    }

    private static Item kindBottleItem() {
        return new net.minecraft.world.item.BottleItem(new Item.Properties());
    }

    private static Item kindEnderEyeItem() {
        return new net.minecraft.world.item.EnderEyeItem(new Item.Properties());
    }

    private static Item kindExperienceBottleItem() {
        return new net.minecraft.world.item.ExperienceBottleItem(new Item.Properties());
    }

    private static Item kindFireChargeItem() {
        return new net.minecraft.world.item.FireChargeItem(new Item.Properties());
    }

    private static Item kindWindChargeItem() {
        return new net.minecraft.world.item.WindChargeItem(new Item.Properties());
    }

    private static Item kindWritableBookItem() {
        return new net.minecraft.world.item.WritableBookItem(new Item.Properties());
    }

    private static Item kindWrittenBookItem() {
        return new net.minecraft.world.item.WrittenBookItem(new Item.Properties());
    }

    private static Item kindMaceItem() {
        return new net.minecraft.world.item.MaceItem(new Item.Properties());
    }

    private static Item kindItemFrameItem() {
        return new net.minecraft.world.item.ItemFrameItem((net.minecraft.world.entity.EntityType) null, new Item.Properties());
    }

    private static Item kindEmptyMapItem() {
        return new net.minecraft.world.item.EmptyMapItem(new Item.Properties());
    }

    private static Item kindPlayerHeadItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.PlayerHeadItem(down, (net.minecraft.world.level.block.Block) null, new Item.Properties());
    }

    private static Item kindFireworkRocketItem() {
        return new net.minecraft.world.item.FireworkRocketItem(new Item.Properties());
    }

    private static Item kindFireworkStarItem() {
        return new net.minecraft.world.item.FireworkStarItem(new Item.Properties());
    }

    private static Item kindEnchantedBookItem() {
        return new net.minecraft.world.item.EnchantedBookItem(new Item.Properties());
    }

    private static Item kindArmorStandItem() {
        return new net.minecraft.world.item.ArmorStandItem(new Item.Properties());
    }

    private static Item kindLeadItem() {
        return new net.minecraft.world.item.LeadItem(new Item.Properties());
    }

    private static Item kindNameTagItem() {
        return new net.minecraft.world.item.NameTagItem(new Item.Properties());
    }

    private static Item kindBannerItem(net.minecraft.world.level.block.Block down) {
        return new net.minecraft.world.item.BannerItem(down, (net.minecraft.world.level.block.Block) null, new Item.Properties());
    }

    private static Item kindEndCrystalItem() {
        return new net.minecraft.world.item.EndCrystalItem(new Item.Properties());
    }

    private static Item kindChorusFruitItem() {
        return new net.minecraft.world.item.ChorusFruitItem(new Item.Properties());
    }

    private static Item kindSplashPotionItem() {
        return new net.minecraft.world.item.SplashPotionItem(new Item.Properties());
    }

    private static Item kindSpectralArrowItem() {
        return new net.minecraft.world.item.SpectralArrowItem(new Item.Properties());
    }

    private static Item kindTippedArrowItem() {
        return new net.minecraft.world.item.TippedArrowItem(new Item.Properties());
    }

    private static Item kindLingeringPotionItem() {
        return new net.minecraft.world.item.LingeringPotionItem(new Item.Properties());
    }

    private static Item kindShieldItem() {
        return new net.minecraft.world.item.ShieldItem(new Item.Properties());
    }

    private static Item kindKnowledgeBookItem() {
        return new net.minecraft.world.item.KnowledgeBookItem(new Item.Properties());
    }

    private static Item kindDebugStickItem() {
        return new net.minecraft.world.item.DebugStickItem(new Item.Properties());
    }

    private static Item kindDiscFragmentItem() {
        return new net.minecraft.world.item.DiscFragmentItem(new Item.Properties());
    }

    private static Item kindTridentItem() {
        return new net.minecraft.world.item.TridentItem(new Item.Properties());
    }

    private static Item kindCrossbowItem() {
        return new net.minecraft.world.item.CrossbowItem(new Item.Properties());
    }

    private static Item kindSuspiciousStewItem() {
        return new net.minecraft.world.item.SuspiciousStewItem(new Item.Properties());
    }

    private static Item kindBannerPatternItem() {
        return new net.minecraft.world.item.BannerPatternItem((net.minecraft.tags.TagKey) null, new Item.Properties());
    }

    private static Item kindInstrumentItem() {
        return new net.minecraft.world.item.InstrumentItem(new Item.Properties(), (net.minecraft.tags.TagKey) null);
    }

    private static Item kindHoneycombItem() {
        return new net.minecraft.world.item.HoneycombItem(new Item.Properties());
    }

    private static Item kindHoneyBottleItem() {
        return new net.minecraft.world.item.HoneyBottleItem(new Item.Properties());
    }

    private static Item kindBrushItem() {
        return new net.minecraft.world.item.BrushItem(new Item.Properties());
    }

    private static Item kindSmithingTemplateItem() {
        return new net.minecraft.world.item.SmithingTemplateItem((net.minecraft.network.chat.Component) null, (net.minecraft.network.chat.Component) null, (net.minecraft.network.chat.Component) null, (net.minecraft.network.chat.Component) null, (net.minecraft.network.chat.Component) null, (java.util.List) null, (java.util.List) null, (net.minecraft.world.flag.FeatureFlag[]) null);
    }

    private static Item kindOminousBottleItem() {
        return new net.minecraft.world.item.OminousBottleItem(new Item.Properties());
    }
}
