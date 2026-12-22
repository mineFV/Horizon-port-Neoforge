package net.neoforged.neoforge.registries;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for NeoForge's NeoForgeRegistries: the keys of its registries a mod names (Keys), and its registries of ingredients' types. */
public class NeoForgeRegistries {
    public static final net.minecraft.core.Registry<net.neoforged.neoforge.common.crafting.IngredientType<?>> INGREDIENT_TYPES = new net.minecraft.core.HorizonRegistry<>(Keys.INGREDIENT_TYPES, null);
    public static final net.minecraft.core.Registry<net.neoforged.neoforge.fluids.crafting.FluidIngredientType<?>> FLUID_INGREDIENT_TYPES = new net.minecraft.core.HorizonRegistry<>(Keys.FLUID_INGREDIENT_TYPES, null);

    private NeoForgeRegistries() {}

    /** The stand-in for NeoForgeRegistries.Keys: the keys of NeoForge's registries, each its id observed. */
    public static final class Keys {
        public static final ResourceKey<?> ENTITY_DATA_SERIALIZERS = key("entity_data_serializers");
        public static final ResourceKey<?> GLOBAL_LOOT_MODIFIER_SERIALIZERS = key("global_loot_modifier_serializers");
        public static final ResourceKey<?> BIOME_MODIFIER_SERIALIZERS = key("biome_modifier_serializers");
        public static final ResourceKey<?> STRUCTURE_MODIFIER_SERIALIZERS = key("structure_modifier_serializers");
        public static final ResourceKey<?> FLUID_TYPES = key("fluid_type");
        public static final ResourceKey<?> HOLDER_SET_TYPES = key("holder_set_type");
        public static final ResourceKey<net.minecraft.core.Registry<net.neoforged.neoforge.common.crafting.IngredientType<?>>> INGREDIENT_TYPES = key("ingredient_serializer");
        public static final ResourceKey<net.minecraft.core.Registry<net.neoforged.neoforge.fluids.crafting.FluidIngredientType<?>>> FLUID_INGREDIENT_TYPES = key("fluid_ingredient_type");
        public static final ResourceKey<?> CONDITION_CODECS = key("condition_codecs");
        public static final ResourceKey<?> ATTACHMENT_TYPES = key("attachment_types");
        public static final ResourceKey<?> BIOME_MODIFIERS = key("biome_modifier");
        public static final ResourceKey<?> STRUCTURE_MODIFIERS = key("structure_modifier");

        public Keys() {}

        private static <T> ResourceKey<net.minecraft.core.Registry<T>> key(String path) {
            return ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath("neoforge", path));
        }
    }
}
