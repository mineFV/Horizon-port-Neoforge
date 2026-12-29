package net.minecraft.core.registries;

import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.HorizonRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's BuiltInRegistries: those Mekanism uses, each a HorizonRegistry, their defaults observed. */
public class BuiltInRegistries {
    /** The registries there are: those modelled, then the mod's own; asked past them, it says that the others aren't (a mod looks in each for a value). */
    public static final Registry<Registry<?>> REGISTRY = new HorizonRegistry<>(net.minecraft.resources.ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("root")), null);
    public static final DefaultedRegistry<net.minecraft.world.level.material.Fluid> FLUID = HorizonRegistry.horizonGame(Registries.FLUID, ResourceLocation.withDefaultNamespace("empty"));
    public static final DefaultedRegistry<net.minecraft.world.level.block.Block> BLOCK = HorizonRegistry.horizonGame(Registries.BLOCK, ResourceLocation.withDefaultNamespace("air"));
    public static final DefaultedRegistry<net.minecraft.world.entity.EntityType<?>> ENTITY_TYPE = HorizonRegistry.horizonGame(Registries.ENTITY_TYPE, ResourceLocation.withDefaultNamespace("pig"));
    public static final DefaultedRegistry<net.minecraft.world.item.Item> ITEM = HorizonRegistry.horizonGame(Registries.ITEM, ResourceLocation.withDefaultNamespace("air"));
    public static final Registry<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITY_TYPE = HorizonRegistry.horizonGame(Registries.BLOCK_ENTITY_TYPE, null);
    /** The mod's own alone: the game's are Horizon's. */
    public static final Registry<net.minecraft.core.particles.ParticleType<?>> PARTICLE_TYPE = HorizonRegistry.horizonGame(Registries.PARTICLE_TYPE, null);
    public static final Registry<Object> MENU = HorizonRegistry.horizonGame(Registries.MENU, null);
    public static final Registry<net.minecraft.world.item.crafting.RecipeType<?>> RECIPE_TYPE = HorizonRegistry.horizonGame(Registries.RECIPE_TYPE, null);
    public static final Registry<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZER = HorizonRegistry.horizonGame(Registries.RECIPE_SERIALIZER, null);
    public static final Registry<net.minecraft.core.component.DataComponentType<?>> DATA_COMPONENT_TYPE = HorizonRegistry.horizonGame(Registries.DATA_COMPONENT_TYPE, null);
    public static final Registry<net.minecraft.world.effect.MobEffect> MOB_EFFECT = HorizonRegistry.horizonGame(Registries.MOB_EFFECT, null);
    public static final Registry<net.minecraft.world.item.CreativeModeTab> CREATIVE_MODE_TAB = HorizonRegistry.horizonGame(Registries.CREATIVE_MODE_TAB, null);
    public static final Registry<net.minecraft.world.item.alchemy.Potion> POTION = HorizonRegistry.horizonGame(Registries.POTION, null);
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final DefaultedRegistry<?> GAME_EVENT = namedDefaulted("game_event step");
    public static final Registry<?> SOUND_EVENT = named("sound_event");
    public static final Registry<?> CUSTOM_STAT = named("custom_stat");
    public static final DefaultedRegistry<?> CHUNK_STATUS = namedDefaulted("chunk_status empty");
    public static final Registry<?> RULE_TEST = named("rule_test");
    public static final Registry<?> RULE_BLOCK_ENTITY_MODIFIER = named("rule_block_entity_modifier");
    public static final Registry<?> POS_RULE_TEST = named("pos_rule_test");
    public static final Registry<?> ATTRIBUTE = named("attribute");
    public static final Registry<?> POSITION_SOURCE_TYPE = named("position_source_type");
    public static final Registry<?> COMMAND_ARGUMENT_TYPE = named("command_argument_type");
    public static final Registry<?> STAT_TYPE = named("stat_type");
    public static final DefaultedRegistry<?> VILLAGER_TYPE = namedDefaulted("villager_type plains");
    public static final DefaultedRegistry<?> VILLAGER_PROFESSION = namedDefaulted("villager_profession none");
    public static final Registry<?> POINT_OF_INTEREST_TYPE = named("point_of_interest_type");
    public static final DefaultedRegistry<?> MEMORY_MODULE_TYPE = namedDefaulted("memory_module_type dummy");
    public static final DefaultedRegistry<?> SENSOR_TYPE = namedDefaulted("sensor_type dummy");
    public static final Registry<?> SCHEDULE = named("schedule");
    public static final Registry<?> ACTIVITY = named("activity");
    public static final Registry<?> LOOT_POOL_ENTRY_TYPE = named("loot_pool_entry_type");
    public static final Registry<?> LOOT_FUNCTION_TYPE = named("loot_function_type");
    public static final Registry<?> LOOT_CONDITION_TYPE = named("loot_condition_type");
    public static final Registry<?> LOOT_NUMBER_PROVIDER_TYPE = named("loot_number_provider_type");
    public static final Registry<?> LOOT_NBT_PROVIDER_TYPE = named("loot_nbt_provider_type");
    public static final Registry<?> LOOT_SCORE_PROVIDER_TYPE = named("loot_score_provider_type");
    public static final Registry<?> FLOAT_PROVIDER_TYPE = named("float_provider_type");
    public static final Registry<?> INT_PROVIDER_TYPE = named("int_provider_type");
    public static final Registry<?> HEIGHT_PROVIDER_TYPE = named("height_provider_type");
    public static final Registry<?> BLOCK_PREDICATE_TYPE = named("block_predicate_type");
    public static final Registry<?> CARVER = named("worldgen/carver");
    public static final Registry<?> FEATURE = named("worldgen/feature");
    public static final Registry<?> STRUCTURE_PLACEMENT = named("worldgen/structure_placement");
    public static final Registry<?> STRUCTURE_PIECE = named("worldgen/structure_piece");
    public static final Registry<?> STRUCTURE_TYPE = named("worldgen/structure_type");
    public static final Registry<?> PLACEMENT_MODIFIER_TYPE = named("worldgen/placement_modifier_type");
    public static final Registry<?> BLOCKSTATE_PROVIDER_TYPE = named("worldgen/block_state_provider_type");
    public static final Registry<?> FOLIAGE_PLACER_TYPE = named("worldgen/foliage_placer_type");
    public static final Registry<?> TRUNK_PLACER_TYPE = named("worldgen/trunk_placer_type");
    public static final Registry<?> ROOT_PLACER_TYPE = named("worldgen/root_placer_type");
    public static final Registry<?> TREE_DECORATOR_TYPE = named("worldgen/tree_decorator_type");
    public static final Registry<?> FEATURE_SIZE_TYPE = named("worldgen/feature_size_type");
    public static final Registry<?> BIOME_SOURCE = named("worldgen/biome_source");
    public static final Registry<?> CHUNK_GENERATOR = named("worldgen/chunk_generator");
    public static final Registry<?> MATERIAL_CONDITION = named("worldgen/material_condition");
    public static final Registry<?> MATERIAL_RULE = named("worldgen/material_rule");
    public static final Registry<?> DENSITY_FUNCTION_TYPE = named("worldgen/density_function_type");
    public static final Registry<?> BLOCK_TYPE = named("block_type");
    public static final Registry<?> STRUCTURE_PROCESSOR = named("worldgen/structure_processor");
    public static final Registry<?> STRUCTURE_POOL_ELEMENT = named("worldgen/structure_pool_element");
    public static final Registry<?> POOL_ALIAS_BINDING_TYPE = named("worldgen/pool_alias_binding");
    public static final Registry<?> CAT_VARIANT = named("cat_variant");
    public static final Registry<?> FROG_VARIANT = named("frog_variant");
    public static final Registry<?> INSTRUMENT = named("instrument");
    public static final Registry<?> DECORATED_POT_PATTERN = named("decorated_pot_pattern");
    public static final Registry<?> TRIGGER_TYPES = named("trigger_type");
    public static final Registry<?> NUMBER_FORMAT_TYPE = named("number_format_type");
    public static final Registry<?> ARMOR_MATERIAL = named("armor_material");
    public static final Registry<?> ENTITY_SUB_PREDICATE_TYPE = named("entity_sub_predicate_type");
    public static final Registry<?> ITEM_SUB_PREDICATE_TYPE = named("item_sub_predicate_type");
    public static final Registry<?> MAP_DECORATION_TYPE = named("map_decoration_type");
    public static final Registry<?> ENCHANTMENT_EFFECT_COMPONENT_TYPE = named("enchantment_effect_component_type");
    public static final Registry<?> ENCHANTMENT_LEVEL_BASED_VALUE_TYPE = named("enchantment_level_based_value_type");
    public static final Registry<?> ENCHANTMENT_ENTITY_EFFECT_TYPE = named("enchantment_entity_effect_type");
    public static final Registry<?> ENCHANTMENT_LOCATION_BASED_EFFECT_TYPE = named("enchantment_location_based_effect_type");
    public static final Registry<?> ENCHANTMENT_VALUE_EFFECT_TYPE = named("enchantment_value_effect_type");
    public static final Registry<?> ENCHANTMENT_PROVIDER_TYPE = named("enchantment_provider_type");

    private BuiltInRegistries() {}

    private static Registry<?> named(String id) {
        return HorizonRegistry.horizonGame(net.minecraft.resources.ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace(id)), null);
    }

    private static DefaultedRegistry<?> namedDefaulted(String idAndDefault) {
        String[] of = idAndDefault.split(" ");
        return HorizonRegistry.horizonGame(net.minecraft.resources.ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace(of[0])), ResourceLocation.withDefaultNamespace(of[1]));
    }
}
