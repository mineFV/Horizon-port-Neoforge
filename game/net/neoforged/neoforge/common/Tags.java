package net.neoforged.neoforge.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

/** The stand-in for NeoForge's Tags: each of its common tags by its id (all of them, read in NeoForge's own classes, 2026-12-30; those a mod reads alone go with its translation, Library.named). */
public class Tags {
    public Tags() {}

    public static class Items {
        public static final TagKey<net.minecraft.world.item.Item> ENCHANTING_FUELS = named("neoforge:enchanting_fuels");
        public static final TagKey<net.minecraft.world.item.Item> BARRELS = named("c:barrels");
        public static final TagKey<net.minecraft.world.item.Item> BARRELS_WOODEN = named("c:barrels/wooden");
        public static final TagKey<net.minecraft.world.item.Item> BONES = named("c:bones");
        public static final TagKey<net.minecraft.world.item.Item> BOOKSHELVES = named("c:bookshelves");
        public static final TagKey<net.minecraft.world.item.Item> BRICKS = named("c:bricks");
        public static final TagKey<net.minecraft.world.item.Item> BRICKS_NORMAL = named("c:bricks/normal");
        public static final TagKey<net.minecraft.world.item.Item> BRICKS_NETHER = named("c:bricks/nether");
        public static final TagKey<net.minecraft.world.item.Item> BUCKETS = named("c:buckets");
        public static final TagKey<net.minecraft.world.item.Item> BUCKETS_EMPTY = named("c:buckets/empty");
        public static final TagKey<net.minecraft.world.item.Item> BUCKETS_WATER = named("c:buckets/water");
        public static final TagKey<net.minecraft.world.item.Item> BUCKETS_LAVA = named("c:buckets/lava");
        public static final TagKey<net.minecraft.world.item.Item> BUCKETS_MILK = named("c:buckets/milk");
        public static final TagKey<net.minecraft.world.item.Item> BUCKETS_POWDER_SNOW = named("c:buckets/powder_snow");
        public static final TagKey<net.minecraft.world.item.Item> BUCKETS_ENTITY_WATER = named("c:buckets/entity_water");
        public static final TagKey<net.minecraft.world.item.Item> BUDDING_BLOCKS = named("c:budding_blocks");
        public static final TagKey<net.minecraft.world.item.Item> BUDS = named("c:buds");
        public static final TagKey<net.minecraft.world.item.Item> CHAINS = named("c:chains");
        public static final TagKey<net.minecraft.world.item.Item> CHESTS = named("c:chests");
        public static final TagKey<net.minecraft.world.item.Item> CHESTS_ENDER = named("c:chests/ender");
        public static final TagKey<net.minecraft.world.item.Item> CHESTS_TRAPPED = named("c:chests/trapped");
        public static final TagKey<net.minecraft.world.item.Item> CHESTS_WOODEN = named("c:chests/wooden");
        public static final TagKey<net.minecraft.world.item.Item> COBBLESTONES = named("c:cobblestones");
        public static final TagKey<net.minecraft.world.item.Item> COBBLESTONES_NORMAL = named("c:cobblestones/normal");
        public static final TagKey<net.minecraft.world.item.Item> COBBLESTONES_INFESTED = named("c:cobblestones/infested");
        public static final TagKey<net.minecraft.world.item.Item> COBBLESTONES_MOSSY = named("c:cobblestones/mossy");
        public static final TagKey<net.minecraft.world.item.Item> COBBLESTONES_DEEPSLATE = named("c:cobblestones/deepslate");
        public static final TagKey<net.minecraft.world.item.Item> CONCRETES = named("c:concretes");
        public static final TagKey<net.minecraft.world.item.Item> CONCRETE_POWDERS = named("c:concrete_powders");
        public static final TagKey<net.minecraft.world.item.Item> CLUSTERS = named("c:clusters");
        public static final TagKey<net.minecraft.world.item.Item> CROPS = named("c:crops");
        public static final TagKey<net.minecraft.world.item.Item> CROPS_BEETROOT = named("c:crops/beetroot");
        public static final TagKey<net.minecraft.world.item.Item> CROPS_CACTUS = named("c:crops/cactus");
        public static final TagKey<net.minecraft.world.item.Item> CROPS_CARROT = named("c:crops/carrot");
        public static final TagKey<net.minecraft.world.item.Item> CROPS_COCOA_BEAN = named("c:crops/cocoa_bean");
        public static final TagKey<net.minecraft.world.item.Item> CROPS_MELON = named("c:crops/melon");
        public static final TagKey<net.minecraft.world.item.Item> CROPS_NETHER_WART = named("c:crops/nether_wart");
        public static final TagKey<net.minecraft.world.item.Item> CROPS_POTATO = named("c:crops/potato");
        public static final TagKey<net.minecraft.world.item.Item> CROPS_PUMPKIN = named("c:crops/pumpkin");
        public static final TagKey<net.minecraft.world.item.Item> CROPS_SUGAR_CANE = named("c:crops/sugar_cane");
        public static final TagKey<net.minecraft.world.item.Item> CROPS_WHEAT = named("c:crops/wheat");
        public static final TagKey<net.minecraft.world.item.Item> DRINKS = named("c:drinks");
        public static final TagKey<net.minecraft.world.item.Item> DRINKS_WATER = named("c:drinks/water");
        public static final TagKey<net.minecraft.world.item.Item> DRINKS_WATERY = named("c:drinks/watery");
        public static final TagKey<net.minecraft.world.item.Item> DRINKS_MILK = named("c:drinks/milk");
        public static final TagKey<net.minecraft.world.item.Item> DRINKS_HONEY = named("c:drinks/honey");
        public static final TagKey<net.minecraft.world.item.Item> DRINKS_MAGIC = named("c:drinks/magic");
        public static final TagKey<net.minecraft.world.item.Item> DRINKS_OMINOUS = named("c:drinks/ominous");
        public static final TagKey<net.minecraft.world.item.Item> DRINKS_JUICE = named("c:drinks/juice");
        public static final TagKey<net.minecraft.world.item.Item> DRINK_CONTAINING_BOTTLE = named("c:drink_containing/bottle");
        public static final TagKey<net.minecraft.world.item.Item> DRINK_CONTAINING_BUCKET = named("c:drink_containing/bucket");
        public static final TagKey<net.minecraft.world.item.Item> DUSTS = named("c:dusts");
        public static final TagKey<net.minecraft.world.item.Item> DUSTS_REDSTONE = named("c:dusts/redstone");
        public static final TagKey<net.minecraft.world.item.Item> DUSTS_GLOWSTONE = named("c:dusts/glowstone");
        public static final TagKey<net.minecraft.world.item.Item> DYED = named("c:dyed");
        public static final TagKey<net.minecraft.world.item.Item> DYED_BLACK = named("c:dyed/black");
        public static final TagKey<net.minecraft.world.item.Item> DYED_BLUE = named("c:dyed/blue");
        public static final TagKey<net.minecraft.world.item.Item> DYED_BROWN = named("c:dyed/brown");
        public static final TagKey<net.minecraft.world.item.Item> DYED_CYAN = named("c:dyed/cyan");
        public static final TagKey<net.minecraft.world.item.Item> DYED_GRAY = named("c:dyed/gray");
        public static final TagKey<net.minecraft.world.item.Item> DYED_GREEN = named("c:dyed/green");
        public static final TagKey<net.minecraft.world.item.Item> DYED_LIGHT_BLUE = named("c:dyed/light_blue");
        public static final TagKey<net.minecraft.world.item.Item> DYED_LIGHT_GRAY = named("c:dyed/light_gray");
        public static final TagKey<net.minecraft.world.item.Item> DYED_LIME = named("c:dyed/lime");
        public static final TagKey<net.minecraft.world.item.Item> DYED_MAGENTA = named("c:dyed/magenta");
        public static final TagKey<net.minecraft.world.item.Item> DYED_ORANGE = named("c:dyed/orange");
        public static final TagKey<net.minecraft.world.item.Item> DYED_PINK = named("c:dyed/pink");
        public static final TagKey<net.minecraft.world.item.Item> DYED_PURPLE = named("c:dyed/purple");
        public static final TagKey<net.minecraft.world.item.Item> DYED_RED = named("c:dyed/red");
        public static final TagKey<net.minecraft.world.item.Item> DYED_WHITE = named("c:dyed/white");
        public static final TagKey<net.minecraft.world.item.Item> DYED_YELLOW = named("c:dyed/yellow");
        public static final TagKey<net.minecraft.world.item.Item> DYES = named("c:dyes");
        public static final TagKey<net.minecraft.world.item.Item> DYES_BLACK = named("c:dyes/black");
        public static final TagKey<net.minecraft.world.item.Item> DYES_RED = named("c:dyes/red");
        public static final TagKey<net.minecraft.world.item.Item> DYES_GREEN = named("c:dyes/green");
        public static final TagKey<net.minecraft.world.item.Item> DYES_BROWN = named("c:dyes/brown");
        public static final TagKey<net.minecraft.world.item.Item> DYES_BLUE = named("c:dyes/blue");
        public static final TagKey<net.minecraft.world.item.Item> DYES_PURPLE = named("c:dyes/purple");
        public static final TagKey<net.minecraft.world.item.Item> DYES_CYAN = named("c:dyes/cyan");
        public static final TagKey<net.minecraft.world.item.Item> DYES_LIGHT_GRAY = named("c:dyes/light_gray");
        public static final TagKey<net.minecraft.world.item.Item> DYES_GRAY = named("c:dyes/gray");
        public static final TagKey<net.minecraft.world.item.Item> DYES_PINK = named("c:dyes/pink");
        public static final TagKey<net.minecraft.world.item.Item> DYES_LIME = named("c:dyes/lime");
        public static final TagKey<net.minecraft.world.item.Item> DYES_YELLOW = named("c:dyes/yellow");
        public static final TagKey<net.minecraft.world.item.Item> DYES_LIGHT_BLUE = named("c:dyes/light_blue");
        public static final TagKey<net.minecraft.world.item.Item> DYES_MAGENTA = named("c:dyes/magenta");
        public static final TagKey<net.minecraft.world.item.Item> DYES_ORANGE = named("c:dyes/orange");
        public static final TagKey<net.minecraft.world.item.Item> DYES_WHITE = named("c:dyes/white");
        public static final TagKey<net.minecraft.world.item.Item> EGGS = named("c:eggs");
        public static final TagKey<net.minecraft.world.item.Item> END_STONES = named("c:end_stones");
        public static final TagKey<net.minecraft.world.item.Item> ENDER_PEARLS = named("c:ender_pearls");
        public static final TagKey<net.minecraft.world.item.Item> FEATHERS = named("c:feathers");
        public static final TagKey<net.minecraft.world.item.Item> FENCE_GATES = named("c:fence_gates");
        public static final TagKey<net.minecraft.world.item.Item> FENCE_GATES_WOODEN = named("c:fence_gates/wooden");
        public static final TagKey<net.minecraft.world.item.Item> FENCES = named("c:fences");
        public static final TagKey<net.minecraft.world.item.Item> FENCES_NETHER_BRICK = named("c:fences/nether_brick");
        public static final TagKey<net.minecraft.world.item.Item> FENCES_WOODEN = named("c:fences/wooden");
        public static final TagKey<net.minecraft.world.item.Item> FERTILIZERS = named("c:fertilizers");
        public static final TagKey<net.minecraft.world.item.Item> FOODS = named("c:foods");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_FRUIT = named("c:foods/fruit");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_VEGETABLE = named("c:foods/vegetable");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_BERRY = named("c:foods/berry");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_BREAD = named("c:foods/bread");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_COOKIE = named("c:foods/cookie");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_DOUGH = named("c:foods/dough");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_RAW_MEAT = named("c:foods/raw_meat");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_COOKED_MEAT = named("c:foods/cooked_meat");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_RAW_FISH = named("c:foods/raw_fish");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_COOKED_FISH = named("c:foods/cooked_fish");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_SOUP = named("c:foods/soup");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_CANDY = named("c:foods/candy");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_PIE = named("c:foods/pie");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_GOLDEN = named("c:foods/golden");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_EDIBLE_WHEN_PLACED = named("c:foods/edible_when_placed");
        public static final TagKey<net.minecraft.world.item.Item> FOODS_FOOD_POISONING = named("c:foods/food_poisoning");
        public static final TagKey<net.minecraft.world.item.Item> ANIMAL_FOODS = named("c:animal_foods");
        public static final TagKey<net.minecraft.world.item.Item> GEMS = named("c:gems");
        public static final TagKey<net.minecraft.world.item.Item> GEMS_DIAMOND = named("c:gems/diamond");
        public static final TagKey<net.minecraft.world.item.Item> GEMS_EMERALD = named("c:gems/emerald");
        public static final TagKey<net.minecraft.world.item.Item> GEMS_AMETHYST = named("c:gems/amethyst");
        public static final TagKey<net.minecraft.world.item.Item> GEMS_LAPIS = named("c:gems/lapis");
        public static final TagKey<net.minecraft.world.item.Item> GEMS_PRISMARINE = named("c:gems/prismarine");
        public static final TagKey<net.minecraft.world.item.Item> GEMS_QUARTZ = named("c:gems/quartz");
        public static final TagKey<net.minecraft.world.item.Item> GLASS_BLOCKS = named("c:glass_blocks");
        public static final TagKey<net.minecraft.world.item.Item> GLASS_BLOCKS_COLORLESS = named("c:glass_blocks/colorless");
        public static final TagKey<net.minecraft.world.item.Item> GLASS_BLOCKS_CHEAP = named("c:glass_blocks/cheap");
        public static final TagKey<net.minecraft.world.item.Item> GLASS_BLOCKS_TINTED = named("c:glass_blocks/tinted");
        public static final TagKey<net.minecraft.world.item.Item> GLASS_PANES = named("c:glass_panes");
        public static final TagKey<net.minecraft.world.item.Item> GLASS_PANES_COLORLESS = named("c:glass_panes/colorless");
        public static final TagKey<net.minecraft.world.item.Item> GLAZED_TERRACOTTAS = named("c:glazed_terracottas");
        public static final TagKey<net.minecraft.world.item.Item> GRAVELS = named("c:gravels");
        public static final TagKey<net.minecraft.world.item.Item> GUNPOWDERS = named("c:gunpowders");
        public static final TagKey<net.minecraft.world.item.Item> HIDDEN_FROM_RECIPE_VIEWERS = named("c:hidden_from_recipe_viewers");
        public static final TagKey<net.minecraft.world.item.Item> INGOTS = named("c:ingots");
        public static final TagKey<net.minecraft.world.item.Item> INGOTS_COPPER = named("c:ingots/copper");
        public static final TagKey<net.minecraft.world.item.Item> INGOTS_GOLD = named("c:ingots/gold");
        public static final TagKey<net.minecraft.world.item.Item> INGOTS_IRON = named("c:ingots/iron");
        public static final TagKey<net.minecraft.world.item.Item> INGOTS_NETHERITE = named("c:ingots/netherite");
        public static final TagKey<net.minecraft.world.item.Item> LEATHERS = named("c:leathers");
        public static final TagKey<net.minecraft.world.item.Item> MUSHROOMS = named("c:mushrooms");
        public static final TagKey<net.minecraft.world.item.Item> MUSIC_DISCS = named("c:music_discs");
        public static final TagKey<net.minecraft.world.item.Item> LOOM_PATTERNS = named("c:loom_patterns");
        public static final TagKey<net.minecraft.world.item.Item> NETHER_STARS = named("c:nether_stars");
        public static final TagKey<net.minecraft.world.item.Item> NETHERRACKS = named("c:netherracks");
        public static final TagKey<net.minecraft.world.item.Item> NUGGETS = named("c:nuggets");
        public static final TagKey<net.minecraft.world.item.Item> NUGGETS_GOLD = named("c:nuggets/gold");
        public static final TagKey<net.minecraft.world.item.Item> NUGGETS_IRON = named("c:nuggets/iron");
        public static final TagKey<net.minecraft.world.item.Item> OBSIDIANS = named("c:obsidians");
        public static final TagKey<net.minecraft.world.item.Item> OBSIDIANS_NORMAL = named("c:obsidians/normal");
        public static final TagKey<net.minecraft.world.item.Item> OBSIDIANS_CRYING = named("c:obsidians/crying");
        public static final TagKey<net.minecraft.world.item.Item> ORE_BEARING_GROUND_DEEPSLATE = named("c:ore_bearing_ground/deepslate");
        public static final TagKey<net.minecraft.world.item.Item> ORE_BEARING_GROUND_NETHERRACK = named("c:ore_bearing_ground/netherrack");
        public static final TagKey<net.minecraft.world.item.Item> ORE_BEARING_GROUND_STONE = named("c:ore_bearing_ground/stone");
        public static final TagKey<net.minecraft.world.item.Item> ORE_RATES_DENSE = named("c:ore_rates/dense");
        public static final TagKey<net.minecraft.world.item.Item> ORE_RATES_SINGULAR = named("c:ore_rates/singular");
        public static final TagKey<net.minecraft.world.item.Item> ORE_RATES_SPARSE = named("c:ore_rates/sparse");
        public static final TagKey<net.minecraft.world.item.Item> ORES = named("c:ores");
        public static final TagKey<net.minecraft.world.item.Item> ORES_COAL = named("c:ores/coal");
        public static final TagKey<net.minecraft.world.item.Item> ORES_COPPER = named("c:ores/copper");
        public static final TagKey<net.minecraft.world.item.Item> ORES_DIAMOND = named("c:ores/diamond");
        public static final TagKey<net.minecraft.world.item.Item> ORES_EMERALD = named("c:ores/emerald");
        public static final TagKey<net.minecraft.world.item.Item> ORES_GOLD = named("c:ores/gold");
        public static final TagKey<net.minecraft.world.item.Item> ORES_IRON = named("c:ores/iron");
        public static final TagKey<net.minecraft.world.item.Item> ORES_LAPIS = named("c:ores/lapis");
        public static final TagKey<net.minecraft.world.item.Item> ORES_NETHERITE_SCRAP = named("c:ores/netherite_scrap");
        public static final TagKey<net.minecraft.world.item.Item> ORES_QUARTZ = named("c:ores/quartz");
        public static final TagKey<net.minecraft.world.item.Item> ORES_REDSTONE = named("c:ores/redstone");
        public static final TagKey<net.minecraft.world.item.Item> ORES_IN_GROUND_DEEPSLATE = named("c:ores_in_ground/deepslate");
        public static final TagKey<net.minecraft.world.item.Item> ORES_IN_GROUND_NETHERRACK = named("c:ores_in_ground/netherrack");
        public static final TagKey<net.minecraft.world.item.Item> ORES_IN_GROUND_STONE = named("c:ores_in_ground/stone");
        public static final TagKey<net.minecraft.world.item.Item> PLAYER_WORKSTATIONS_CRAFTING_TABLES = named("c:player_workstations/crafting_tables");
        public static final TagKey<net.minecraft.world.item.Item> PLAYER_WORKSTATIONS_FURNACES = named("c:player_workstations/furnaces");
        public static final TagKey<net.minecraft.world.item.Item> POTIONS = named("c:potions");
        public static final TagKey<net.minecraft.world.item.Item> POTION_BOTTLE = named("c:potions/bottle");
        public static final TagKey<net.minecraft.world.item.Item> PUMPKINS = named("c:pumpkins");
        public static final TagKey<net.minecraft.world.item.Item> PUMPKINS_NORMAL = named("c:pumpkins/normal");
        public static final TagKey<net.minecraft.world.item.Item> PUMPKINS_CARVED = named("c:pumpkins/carved");
        public static final TagKey<net.minecraft.world.item.Item> PUMPKINS_JACK_O_LANTERNS = named("c:pumpkins/jack_o_lanterns");
        public static final TagKey<net.minecraft.world.item.Item> RAW_MATERIALS = named("c:raw_materials");
        public static final TagKey<net.minecraft.world.item.Item> RAW_MATERIALS_COPPER = named("c:raw_materials/copper");
        public static final TagKey<net.minecraft.world.item.Item> RAW_MATERIALS_GOLD = named("c:raw_materials/gold");
        public static final TagKey<net.minecraft.world.item.Item> RAW_MATERIALS_IRON = named("c:raw_materials/iron");
        public static final TagKey<net.minecraft.world.item.Item> RODS = named("c:rods");
        public static final TagKey<net.minecraft.world.item.Item> RODS_BLAZE = named("c:rods/blaze");
        public static final TagKey<net.minecraft.world.item.Item> RODS_BREEZE = named("c:rods/breeze");
        public static final TagKey<net.minecraft.world.item.Item> RODS_WOODEN = named("c:rods/wooden");
        public static final TagKey<net.minecraft.world.item.Item> ROPES = named("c:ropes");
        public static final TagKey<net.minecraft.world.item.Item> SANDS = named("c:sands");
        public static final TagKey<net.minecraft.world.item.Item> SANDS_COLORLESS = named("c:sands/colorless");
        public static final TagKey<net.minecraft.world.item.Item> SANDS_RED = named("c:sands/red");
        public static final TagKey<net.minecraft.world.item.Item> SANDSTONE_BLOCKS = named("c:sandstone/blocks");
        public static final TagKey<net.minecraft.world.item.Item> SANDSTONE_SLABS = named("c:sandstone/slabs");
        public static final TagKey<net.minecraft.world.item.Item> SANDSTONE_STAIRS = named("c:sandstone/stairs");
        public static final TagKey<net.minecraft.world.item.Item> SANDSTONE_RED_BLOCKS = named("c:sandstone/red_blocks");
        public static final TagKey<net.minecraft.world.item.Item> SANDSTONE_RED_SLABS = named("c:sandstone/red_slabs");
        public static final TagKey<net.minecraft.world.item.Item> SANDSTONE_RED_STAIRS = named("c:sandstone/red_stairs");
        public static final TagKey<net.minecraft.world.item.Item> SANDSTONE_UNCOLORED_BLOCKS = named("c:sandstone/uncolored_blocks");
        public static final TagKey<net.minecraft.world.item.Item> SANDSTONE_UNCOLORED_SLABS = named("c:sandstone/uncolored_slabs");
        public static final TagKey<net.minecraft.world.item.Item> SANDSTONE_UNCOLORED_STAIRS = named("c:sandstone/uncolored_stairs");
        public static final TagKey<net.minecraft.world.item.Item> SEEDS = named("c:seeds");
        public static final TagKey<net.minecraft.world.item.Item> SEEDS_BEETROOT = named("c:seeds/beetroot");
        public static final TagKey<net.minecraft.world.item.Item> SEEDS_MELON = named("c:seeds/melon");
        public static final TagKey<net.minecraft.world.item.Item> SEEDS_PUMPKIN = named("c:seeds/pumpkin");
        public static final TagKey<net.minecraft.world.item.Item> SEEDS_TORCHFLOWER = named("c:seeds/torchflower");
        public static final TagKey<net.minecraft.world.item.Item> SEEDS_WHEAT = named("c:seeds/wheat");
        public static final TagKey<net.minecraft.world.item.Item> SHULKER_BOXES = named("c:shulker_boxes");
        public static final TagKey<net.minecraft.world.item.Item> SLIME_BALLS = named("c:slime_balls");
        public static final TagKey<net.minecraft.world.item.Item> SLIMEBALLS = named("c:slimeballs");
        public static final TagKey<net.minecraft.world.item.Item> STONES = named("c:stones");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS = named("c:storage_blocks");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_BONE_MEAL = named("c:storage_blocks/bone_meal");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_COAL = named("c:storage_blocks/coal");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_COPPER = named("c:storage_blocks/copper");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_DIAMOND = named("c:storage_blocks/diamond");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_DRIED_KELP = named("c:storage_blocks/dried_kelp");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_EMERALD = named("c:storage_blocks/emerald");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_GOLD = named("c:storage_blocks/gold");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_IRON = named("c:storage_blocks/iron");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_LAPIS = named("c:storage_blocks/lapis");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_NETHERITE = named("c:storage_blocks/netherite");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_RAW_COPPER = named("c:storage_blocks/raw_copper");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_RAW_GOLD = named("c:storage_blocks/raw_gold");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_RAW_IRON = named("c:storage_blocks/raw_iron");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_REDSTONE = named("c:storage_blocks/redstone");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_SLIME = named("c:storage_blocks/slime");
        public static final TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_WHEAT = named("c:storage_blocks/wheat");
        public static final TagKey<net.minecraft.world.item.Item> STRINGS = named("c:strings");
        public static final TagKey<net.minecraft.world.item.Item> STRIPPED_LOGS = named("c:stripped_logs");
        public static final TagKey<net.minecraft.world.item.Item> STRIPPED_WOODS = named("c:stripped_woods");
        public static final TagKey<net.minecraft.world.item.Item> VILLAGER_JOB_SITES = named("c:villager_job_sites");
        public static final TagKey<net.minecraft.world.item.Item> TOOLS = named("c:tools");
        public static final TagKey<net.minecraft.world.item.Item> TOOLS_SHIELD = named("c:tools/shield");
        public static final TagKey<net.minecraft.world.item.Item> TOOLS_BOW = named("c:tools/bow");
        public static final TagKey<net.minecraft.world.item.Item> TOOLS_CROSSBOW = named("c:tools/crossbow");
        public static final TagKey<net.minecraft.world.item.Item> TOOLS_FISHING_ROD = named("c:tools/fishing_rod");
        public static final TagKey<net.minecraft.world.item.Item> TOOLS_SPEAR = named("c:tools/spear");
        public static final TagKey<net.minecraft.world.item.Item> TOOLS_SHEAR = named("c:tools/shear");
        public static final TagKey<net.minecraft.world.item.Item> TOOLS_BRUSH = named("c:tools/brush");
        public static final TagKey<net.minecraft.world.item.Item> TOOLS_IGNITER = named("c:tools/igniter");
        public static final TagKey<net.minecraft.world.item.Item> TOOLS_MACE = named("c:tools/mace");
        public static final TagKey<net.minecraft.world.item.Item> TOOLS_WRENCH = named("c:tools/wrench");
        public static final TagKey<net.minecraft.world.item.Item> MELEE_WEAPON_TOOLS = named("c:tools/melee_weapon");
        public static final TagKey<net.minecraft.world.item.Item> RANGED_WEAPON_TOOLS = named("c:tools/ranged_weapon");
        public static final TagKey<net.minecraft.world.item.Item> MINING_TOOL_TOOLS = named("c:tools/mining_tool");
        public static final TagKey<net.minecraft.world.item.Item> ARMORS = named("c:armors");
        public static final TagKey<net.minecraft.world.item.Item> ENCHANTABLES = named("c:enchantables");

        public Items() {}

        private static TagKey<net.minecraft.world.item.Item> named(String id) {
            return TagKey.create(Registries.ITEM, ResourceLocation.parse(id));
        }
    }

    public static class Blocks {
        public static final TagKey<net.minecraft.world.level.block.Block> ENDERMAN_PLACE_ON_BLACKLIST = named("neoforge:enderman_place_on_blacklist");
        public static final TagKey<net.minecraft.world.level.block.Block> NEEDS_WOOD_TOOL = named("neoforge:needs_wood_tool");
        public static final TagKey<net.minecraft.world.level.block.Block> NEEDS_GOLD_TOOL = named("neoforge:needs_gold_tool");
        public static final TagKey<net.minecraft.world.level.block.Block> NEEDS_NETHERITE_TOOL = named("neoforge:needs_netherite_tool");
        public static final TagKey<net.minecraft.world.level.block.Block> BARRELS = named("c:barrels");
        public static final TagKey<net.minecraft.world.level.block.Block> BARRELS_WOODEN = named("c:barrels/wooden");
        public static final TagKey<net.minecraft.world.level.block.Block> BOOKSHELVES = named("c:bookshelves");
        public static final TagKey<net.minecraft.world.level.block.Block> BUDDING_BLOCKS = named("c:budding_blocks");
        public static final TagKey<net.minecraft.world.level.block.Block> BUDS = named("c:buds");
        public static final TagKey<net.minecraft.world.level.block.Block> CHAINS = named("c:chains");
        public static final TagKey<net.minecraft.world.level.block.Block> CHESTS = named("c:chests");
        public static final TagKey<net.minecraft.world.level.block.Block> CHESTS_ENDER = named("c:chests/ender");
        public static final TagKey<net.minecraft.world.level.block.Block> CHESTS_TRAPPED = named("c:chests/trapped");
        public static final TagKey<net.minecraft.world.level.block.Block> CHESTS_WOODEN = named("c:chests/wooden");
        public static final TagKey<net.minecraft.world.level.block.Block> CLUSTERS = named("c:clusters");
        public static final TagKey<net.minecraft.world.level.block.Block> COBBLESTONES = named("c:cobblestones");
        public static final TagKey<net.minecraft.world.level.block.Block> COBBLESTONES_NORMAL = named("c:cobblestones/normal");
        public static final TagKey<net.minecraft.world.level.block.Block> COBBLESTONES_INFESTED = named("c:cobblestones/infested");
        public static final TagKey<net.minecraft.world.level.block.Block> COBBLESTONES_MOSSY = named("c:cobblestones/mossy");
        public static final TagKey<net.minecraft.world.level.block.Block> COBBLESTONES_DEEPSLATE = named("c:cobblestones/deepslate");
        public static final TagKey<net.minecraft.world.level.block.Block> CONCRETES = named("c:concretes");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED = named("c:dyed");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_BLACK = named("c:dyed/black");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_BLUE = named("c:dyed/blue");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_BROWN = named("c:dyed/brown");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_CYAN = named("c:dyed/cyan");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_GRAY = named("c:dyed/gray");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_GREEN = named("c:dyed/green");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_LIGHT_BLUE = named("c:dyed/light_blue");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_LIGHT_GRAY = named("c:dyed/light_gray");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_LIME = named("c:dyed/lime");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_MAGENTA = named("c:dyed/magenta");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_ORANGE = named("c:dyed/orange");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_PINK = named("c:dyed/pink");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_PURPLE = named("c:dyed/purple");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_RED = named("c:dyed/red");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_WHITE = named("c:dyed/white");
        public static final TagKey<net.minecraft.world.level.block.Block> DYED_YELLOW = named("c:dyed/yellow");
        public static final TagKey<net.minecraft.world.level.block.Block> END_STONES = named("c:end_stones");
        public static final TagKey<net.minecraft.world.level.block.Block> FENCE_GATES = named("c:fence_gates");
        public static final TagKey<net.minecraft.world.level.block.Block> FENCE_GATES_WOODEN = named("c:fence_gates/wooden");
        public static final TagKey<net.minecraft.world.level.block.Block> FENCES = named("c:fences");
        public static final TagKey<net.minecraft.world.level.block.Block> FENCES_NETHER_BRICK = named("c:fences/nether_brick");
        public static final TagKey<net.minecraft.world.level.block.Block> FENCES_WOODEN = named("c:fences/wooden");
        public static final TagKey<net.minecraft.world.level.block.Block> GLASS_BLOCKS = named("c:glass_blocks");
        public static final TagKey<net.minecraft.world.level.block.Block> GLASS_BLOCKS_COLORLESS = named("c:glass_blocks/colorless");
        public static final TagKey<net.minecraft.world.level.block.Block> GLASS_BLOCKS_CHEAP = named("c:glass_blocks/cheap");
        public static final TagKey<net.minecraft.world.level.block.Block> GLASS_BLOCKS_TINTED = named("c:glass_blocks/tinted");
        public static final TagKey<net.minecraft.world.level.block.Block> GLASS_PANES = named("c:glass_panes");
        public static final TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_COLORLESS = named("c:glass_panes/colorless");
        public static final TagKey<net.minecraft.world.level.block.Block> GLAZED_TERRACOTTAS = named("c:glazed_terracottas");
        public static final TagKey<net.minecraft.world.level.block.Block> GRAVELS = named("c:gravels");
        public static final TagKey<net.minecraft.world.level.block.Block> HIDDEN_FROM_RECIPE_VIEWERS = named("c:hidden_from_recipe_viewers");
        public static final TagKey<net.minecraft.world.level.block.Block> NETHERRACKS = named("c:netherracks");
        public static final TagKey<net.minecraft.world.level.block.Block> OBSIDIANS = named("c:obsidians");
        public static final TagKey<net.minecraft.world.level.block.Block> OBSIDIANS_NORMAL = named("c:obsidians/normal");
        public static final TagKey<net.minecraft.world.level.block.Block> OBSIDIANS_CRYING = named("c:obsidians/crying");
        public static final TagKey<net.minecraft.world.level.block.Block> ORE_BEARING_GROUND_DEEPSLATE = named("c:ore_bearing_ground/deepslate");
        public static final TagKey<net.minecraft.world.level.block.Block> ORE_BEARING_GROUND_NETHERRACK = named("c:ore_bearing_ground/netherrack");
        public static final TagKey<net.minecraft.world.level.block.Block> ORE_BEARING_GROUND_STONE = named("c:ore_bearing_ground/stone");
        public static final TagKey<net.minecraft.world.level.block.Block> ORE_RATES_DENSE = named("c:ore_rates/dense");
        public static final TagKey<net.minecraft.world.level.block.Block> ORE_RATES_SINGULAR = named("c:ore_rates/singular");
        public static final TagKey<net.minecraft.world.level.block.Block> ORE_RATES_SPARSE = named("c:ore_rates/sparse");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES = named("c:ores");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_COAL = named("c:ores/coal");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_COPPER = named("c:ores/copper");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_DIAMOND = named("c:ores/diamond");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_EMERALD = named("c:ores/emerald");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_GOLD = named("c:ores/gold");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_IRON = named("c:ores/iron");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_LAPIS = named("c:ores/lapis");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_NETHERITE_SCRAP = named("c:ores/netherite_scrap");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_QUARTZ = named("c:ores/quartz");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_REDSTONE = named("c:ores/redstone");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_IN_GROUND_DEEPSLATE = named("c:ores_in_ground/deepslate");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_IN_GROUND_NETHERRACK = named("c:ores_in_ground/netherrack");
        public static final TagKey<net.minecraft.world.level.block.Block> ORES_IN_GROUND_STONE = named("c:ores_in_ground/stone");
        public static final TagKey<net.minecraft.world.level.block.Block> PUMPKINS = named("c:pumpkins");
        public static final TagKey<net.minecraft.world.level.block.Block> PUMPKINS_NORMAL = named("c:pumpkins/normal");
        public static final TagKey<net.minecraft.world.level.block.Block> PUMPKINS_CARVED = named("c:pumpkins/carved");
        public static final TagKey<net.minecraft.world.level.block.Block> PUMPKINS_JACK_O_LANTERNS = named("c:pumpkins/jack_o_lanterns");
        public static final TagKey<net.minecraft.world.level.block.Block> PLAYER_WORKSTATIONS_CRAFTING_TABLES = named("c:player_workstations/crafting_tables");
        public static final TagKey<net.minecraft.world.level.block.Block> PLAYER_WORKSTATIONS_FURNACES = named("c:player_workstations/furnaces");
        public static final TagKey<net.minecraft.world.level.block.Block> RELOCATION_NOT_SUPPORTED = named("c:relocation_not_supported");
        public static final TagKey<net.minecraft.world.level.block.Block> ROPES = named("c:ropes");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDS = named("c:sands");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDS_COLORLESS = named("c:sands/colorless");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDS_RED = named("c:sands/red");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDSTONE_BLOCKS = named("c:sandstone/blocks");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDSTONE_SLABS = named("c:sandstone/slabs");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDSTONE_STAIRS = named("c:sandstone/stairs");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDSTONE_RED_BLOCKS = named("c:sandstone/red_blocks");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDSTONE_RED_SLABS = named("c:sandstone/red_slabs");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDSTONE_RED_STAIRS = named("c:sandstone/red_stairs");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDSTONE_UNCOLORED_BLOCKS = named("c:sandstone/uncolored_blocks");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDSTONE_UNCOLORED_SLABS = named("c:sandstone/uncolored_slabs");
        public static final TagKey<net.minecraft.world.level.block.Block> SANDSTONE_UNCOLORED_STAIRS = named("c:sandstone/uncolored_stairs");
        public static final TagKey<net.minecraft.world.level.block.Block> SKULLS = named("c:skulls");
        public static final TagKey<net.minecraft.world.level.block.Block> STONES = named("c:stones");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS = named("c:storage_blocks");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_BONE_MEAL = named("c:storage_blocks/bone_meal");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_COAL = named("c:storage_blocks/coal");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_COPPER = named("c:storage_blocks/copper");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_DIAMOND = named("c:storage_blocks/diamond");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_DRIED_KELP = named("c:storage_blocks/dried_kelp");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_EMERALD = named("c:storage_blocks/emerald");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_GOLD = named("c:storage_blocks/gold");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_IRON = named("c:storage_blocks/iron");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_LAPIS = named("c:storage_blocks/lapis");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_NETHERITE = named("c:storage_blocks/netherite");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_RAW_COPPER = named("c:storage_blocks/raw_copper");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_RAW_GOLD = named("c:storage_blocks/raw_gold");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_RAW_IRON = named("c:storage_blocks/raw_iron");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_REDSTONE = named("c:storage_blocks/redstone");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_SLIME = named("c:storage_blocks/slime");
        public static final TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_WHEAT = named("c:storage_blocks/wheat");
        public static final TagKey<net.minecraft.world.level.block.Block> STRIPPED_LOGS = named("c:stripped_logs");
        public static final TagKey<net.minecraft.world.level.block.Block> STRIPPED_WOODS = named("c:stripped_woods");
        public static final TagKey<net.minecraft.world.level.block.Block> VILLAGER_JOB_SITES = named("c:villager_job_sites");
        public static final TagKey<net.minecraft.world.level.block.Block> VILLAGER_FARMLANDS = named("neoforge:villager_farmlands");

        public Blocks() {}

        private static TagKey<net.minecraft.world.level.block.Block> named(String id) {
            return TagKey.create(Registries.BLOCK, ResourceLocation.parse(id));
        }
    }

    public static class Fluids {
        public static final TagKey<net.minecraft.world.level.material.Fluid> WATER = named("c:water");
        public static final TagKey<net.minecraft.world.level.material.Fluid> LAVA = named("c:lava");
        public static final TagKey<net.minecraft.world.level.material.Fluid> MILK = named("c:milk");
        public static final TagKey<net.minecraft.world.level.material.Fluid> GASEOUS = named("c:gaseous");
        public static final TagKey<net.minecraft.world.level.material.Fluid> HONEY = named("c:honey");
        public static final TagKey<net.minecraft.world.level.material.Fluid> EXPERIENCE = named("c:experience");
        public static final TagKey<net.minecraft.world.level.material.Fluid> POTION = named("c:potion");
        public static final TagKey<net.minecraft.world.level.material.Fluid> SUSPICIOUS_STEW = named("c:suspicious_stew");
        public static final TagKey<net.minecraft.world.level.material.Fluid> MUSHROOM_STEW = named("c:mushroom_stew");
        public static final TagKey<net.minecraft.world.level.material.Fluid> RABBIT_STEW = named("c:rabbit_stew");
        public static final TagKey<net.minecraft.world.level.material.Fluid> BEETROOT_SOUP = named("c:beetroot_soup");
        public static final TagKey<net.minecraft.world.level.material.Fluid> HIDDEN_FROM_RECIPE_VIEWERS = named("c:hidden_from_recipe_viewers");

        public Fluids() {}

        private static TagKey<net.minecraft.world.level.material.Fluid> named(String id) {
            return TagKey.create(Registries.FLUID, ResourceLocation.parse(id));
        }
    }

    public static class EntityTypes {
        public static final TagKey<net.minecraft.world.entity.EntityType<?>> BOSSES = named("c:bosses");
        public static final TagKey<net.minecraft.world.entity.EntityType<?>> MINECARTS = named("c:minecarts");
        public static final TagKey<net.minecraft.world.entity.EntityType<?>> BOATS = named("c:boats");
        public static final TagKey<net.minecraft.world.entity.EntityType<?>> CAPTURING_NOT_SUPPORTED = named("c:capturing_not_supported");
        public static final TagKey<net.minecraft.world.entity.EntityType<?>> TELEPORTING_NOT_SUPPORTED = named("c:teleporting_not_supported");

        public EntityTypes() {}

        private static TagKey<net.minecraft.world.entity.EntityType<?>> named(String id) {
            return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse(id));
        }
    }

    public static class Biomes {
        public static final TagKey<net.minecraft.world.level.biome.Biome> NO_DEFAULT_MONSTERS = named("c:no_default_monsters");
        public static final TagKey<net.minecraft.world.level.biome.Biome> HIDDEN_FROM_LOCATOR_SELECTION = named("c:hidden_from_locator_selection");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_VOID = named("c:is_void");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_HOT = named("c:is_hot");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_HOT_OVERWORLD = named("c:is_hot/overworld");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_HOT_NETHER = named("c:is_hot/nether");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_HOT_END = named("c:is_hot/end");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_TEMPERATE = named("c:is_temperate");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_TEMPERATE_OVERWORLD = named("c:is_temperate/overworld");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_TEMPERATE_NETHER = named("c:is_temperate/nether");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_TEMPERATE_END = named("c:is_temperate/end");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_COLD = named("c:is_cold");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_COLD_OVERWORLD = named("c:is_cold/overworld");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_COLD_NETHER = named("c:is_cold/nether");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_COLD_END = named("c:is_cold/end");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SPARSE_VEGETATION = named("c:is_sparse_vegetation");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SPARSE_VEGETATION_OVERWORLD = named("c:is_sparse_vegetation/overworld");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SPARSE_VEGETATION_NETHER = named("c:is_sparse_vegetation/nether");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SPARSE_VEGETATION_END = named("c:is_sparse_vegetation/end");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DENSE_VEGETATION = named("c:is_dense_vegetation");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DENSE_VEGETATION_OVERWORLD = named("c:is_dense_vegetation/overworld");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DENSE_VEGETATION_NETHER = named("c:is_dense_vegetation/nether");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DENSE_VEGETATION_END = named("c:is_dense_vegetation/end");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_WET = named("c:is_wet");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_WET_OVERWORLD = named("c:is_wet/overworld");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_WET_NETHER = named("c:is_wet/nether");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_WET_END = named("c:is_wet/end");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DRY = named("c:is_dry");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DRY_OVERWORLD = named("c:is_dry/overworld");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DRY_NETHER = named("c:is_dry/nether");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DRY_END = named("c:is_dry/end");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_OVERWORLD = named("c:is_overworld");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_CONIFEROUS_TREE = named("c:is_tree/coniferous");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SAVANNA_TREE = named("c:is_tree/savanna");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_JUNGLE_TREE = named("c:is_tree/jungle");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DECIDUOUS_TREE = named("c:is_tree/deciduous");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_MOUNTAIN = named("c:is_mountain");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_MOUNTAIN_PEAK = named("c:is_mountain/peak");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_MOUNTAIN_SLOPE = named("c:is_mountain/slope");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_PLAINS = named("c:is_plains");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SNOWY_PLAINS = named("c:is_snowy_plains");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_FOREST = named("c:is_forest");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_BIRCH_FOREST = named("c:is_birch_forest");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_FLOWER_FOREST = named("c:is_flower_forest");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_TAIGA = named("c:is_taiga");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_OLD_GROWTH = named("c:is_old_growth");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_HILL = named("c:is_hill");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_WINDSWEPT = named("c:is_windswept");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_JUNGLE = named("c:is_jungle");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SAVANNA = named("c:is_savanna");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SWAMP = named("c:is_swamp");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DESERT = named("c:is_desert");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_BADLANDS = named("c:is_badlands");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_BEACH = named("c:is_beach");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_STONY_SHORES = named("c:is_stony_shores");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_MUSHROOM = named("c:is_mushroom");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_RIVER = named("c:is_river");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_OCEAN = named("c:is_ocean");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DEEP_OCEAN = named("c:is_deep_ocean");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SHALLOW_OCEAN = named("c:is_shallow_ocean");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_UNDERGROUND = named("c:is_underground");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_CAVE = named("c:is_cave");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_LUSH = named("c:is_lush");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_MAGICAL = named("c:is_magical");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_RARE = named("c:is_rare");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_PLATEAU = named("c:is_plateau");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SPOOKY = named("c:is_spooky");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_WASTELAND = named("c:is_wasteland");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DEAD = named("c:is_dead");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_FLORAL = named("c:is_floral");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SANDY = named("c:is_sandy");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SNOWY = named("c:is_snowy");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_ICY = named("c:is_icy");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_AQUATIC = named("c:is_aquatic");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_AQUATIC_ICY = named("c:is_aquatic_icy");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_NETHER = named("c:is_nether");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_NETHER_FOREST = named("c:is_nether_forest");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_END = named("c:is_end");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_OUTER_END_ISLAND = named("c:is_outer_end_island");
        public static final TagKey<net.minecraft.world.level.biome.Biome> IS_MODIFIED = named("c:is_modified");

        public Biomes() {}

        private static TagKey<net.minecraft.world.level.biome.Biome> named(String id) {
            return TagKey.create(Registries.BIOME, ResourceLocation.parse(id));
        }
    }

    public static class Enchantments {
        public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> INCREASE_BLOCK_DROPS = named("c:increase_block_drops");
        public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> INCREASE_ENTITY_DROPS = named("c:increase_entity_drops");
        public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> WEAPON_DAMAGE_ENHANCEMENTS = named("c:weapon_damage_enhancements");
        public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> ENTITY_SPEED_ENHANCEMENTS = named("c:entity_speed_enhancements");
        public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> ENTITY_AUXILIARY_MOVEMENT_ENHANCEMENTS = named("c:entity_auxiliary_movement_enhancements");
        public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> ENTITY_DEFENSE_ENHANCEMENTS = named("c:entity_defense_enhancements");

        public Enchantments() {}

        private static TagKey<net.minecraft.world.item.enchantment.Enchantment> named(String id) {
            return TagKey.create(Registries.ENCHANTMENT, ResourceLocation.parse(id));
        }
    }

    public static class DamageTypes {
        public static final TagKey<net.minecraft.world.damagesource.DamageType> IS_MAGIC = named("neoforge:is_magic");
        public static final TagKey<net.minecraft.world.damagesource.DamageType> IS_POISON = named("neoforge:is_poison");
        public static final TagKey<net.minecraft.world.damagesource.DamageType> IS_WITHER = named("neoforge:is_wither");
        public static final TagKey<net.minecraft.world.damagesource.DamageType> IS_ENVIRONMENT = named("neoforge:is_environment");
        public static final TagKey<net.minecraft.world.damagesource.DamageType> IS_PHYSICAL = named("neoforge:is_physical");
        public static final TagKey<net.minecraft.world.damagesource.DamageType> IS_TECHNICAL = named("neoforge:is_technical");
        public static final TagKey<net.minecraft.world.damagesource.DamageType> NO_FLINCH = named("neoforge:no_flinch");

        public DamageTypes() {}

        private static TagKey<net.minecraft.world.damagesource.DamageType> named(String id) {
            return TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse(id));
        }
    }
}
