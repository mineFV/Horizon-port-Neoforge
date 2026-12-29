package net.minecraft.core.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's Registries: the keys of the registries a mod registers in. */
public class Registries {
    public static final ResourceLocation ROOT_REGISTRY_NAME = ResourceLocation.withDefaultNamespace("root");
    public static final ResourceKey<Registry<net.minecraft.world.level.block.Block>> BLOCK = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("block"));
    public static final ResourceKey<Registry<net.minecraft.world.level.material.Fluid>> FLUID = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("fluid"));
    public static final ResourceKey<Registry<net.minecraft.core.component.DataComponentType<?>>> DATA_COMPONENT_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("data_component_type"));
    public static final ResourceKey<Registry<net.minecraft.world.item.Item>> ITEM = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("item"));
    public static final ResourceKey<?> ARMOR_MATERIAL = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("armor_material"));
    public static final ResourceKey<?> SOUND_EVENT = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("sound_event"));
    public static final ResourceKey<?> ATTRIBUTE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("attribute"));
    public static final ResourceKey<Registry<net.minecraft.world.entity.EntityType<?>>> ENTITY_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("entity_type"));
    public static final ResourceKey<?> MENU = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("menu"));
    public static final ResourceKey<Registry<net.minecraft.world.item.crafting.RecipeType<?>>> RECIPE_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("recipe_type"));
    public static final ResourceKey<?> CREATIVE_MODE_TAB = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("creative_mode_tab"));
    public static final ResourceKey<net.minecraft.core.Registry<net.minecraft.world.damagesource.DamageType>> DAMAGE_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("damage_type"));
    public static final ResourceKey<?> FEATURE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("worldgen/feature"));
    public static final ResourceKey<?> GAME_EVENT = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("game_event"));
    public static final ResourceKey<?> HEIGHT_PROVIDER_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("height_provider_type"));
    public static final ResourceKey<?> INT_PROVIDER_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("int_provider_type"));
    public static final ResourceKey<?> ITEM_SUB_PREDICATE_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("item_sub_predicate_type"));
    public static final ResourceKey<?> LOOT_FUNCTION_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("loot_function_type"));
    public static final ResourceKey<?> PARTICLE_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("particle_type"));
    public static final ResourceKey<?> PLACEMENT_MODIFIER_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("worldgen/placement_modifier_type"));
    public static final ResourceKey<Registry<net.minecraft.world.item.crafting.RecipeSerializer<?>>> RECIPE_SERIALIZER = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("recipe_serializer"));
    public static final ResourceKey<?> TRIGGER_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("trigger_type"));
    public static final ResourceKey<net.minecraft.core.Registry<net.minecraft.world.level.storage.loot.LootTable>> LOOT_TABLE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("loot_table"));
    public static final ResourceKey<?> DIMENSION_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("dimension_type"));
    public static final ResourceKey<?> STRUCTURE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("worldgen/structure"));
    public static final ResourceKey<?> DIMENSION = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("dimension"));
    public static final ResourceKey<Registry<net.minecraft.world.level.block.entity.BlockEntityType<?>>> BLOCK_ENTITY_TYPE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("block_entity_type"));
    public static final ResourceKey<Registry<net.minecraft.world.item.enchantment.Enchantment>> ENCHANTMENT = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("enchantment"));
    public static final ResourceKey<?> BIOME = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("worldgen/biome"));

    private Registries() {}
    public static final ResourceKey<Registry<net.minecraft.world.effect.MobEffect>> MOB_EFFECT = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("mob_effect"));
    public static final ResourceKey<Registry<net.minecraft.world.item.alchemy.Potion>> POTION = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("potion"));
    public static final ResourceKey<?> PLACED_FEATURE = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("worldgen/placed_feature"));
}
