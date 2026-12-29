package net.minecraft.core.registries;

import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.HorizonRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's BuiltInRegistries: those Mekanism uses, each a HorizonRegistry, their defaults observed. */
public class BuiltInRegistries {
    /** The registries there are: those modelled, then the mod's own; asked past them, it says that the others aren't (a mod looks in each for a value). */
    public static final Registry<Registry<?>> REGISTRY = new HorizonRegistry<>(net.minecraft.resources.ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("root")), null);
    public static final DefaultedRegistry<net.minecraft.world.level.material.Fluid> FLUID = new HorizonRegistry<>(Registries.FLUID, ResourceLocation.withDefaultNamespace("empty"));
    public static final DefaultedRegistry<net.minecraft.world.level.block.Block> BLOCK = new HorizonRegistry<>(Registries.BLOCK, ResourceLocation.withDefaultNamespace("air"));
    public static final DefaultedRegistry<net.minecraft.world.entity.EntityType<?>> ENTITY_TYPE = new HorizonRegistry<>(Registries.ENTITY_TYPE, ResourceLocation.withDefaultNamespace("pig"));
    public static final DefaultedRegistry<net.minecraft.world.item.Item> ITEM = new HorizonRegistry<>(Registries.ITEM, ResourceLocation.withDefaultNamespace("air"));
    public static final Registry<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITY_TYPE = new HorizonRegistry<>(Registries.BLOCK_ENTITY_TYPE, null);
    /** The mod's own alone: the game's are Horizon's. */
    public static final Registry<net.minecraft.core.particles.ParticleType<?>> PARTICLE_TYPE = new HorizonRegistry<>(Registries.PARTICLE_TYPE, null);
    public static final Registry<Object> MENU = new HorizonRegistry<>(Registries.MENU, null);
    public static final Registry<net.minecraft.world.item.crafting.RecipeType<?>> RECIPE_TYPE = new HorizonRegistry<>(Registries.RECIPE_TYPE, null);
    public static final Registry<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZER = new HorizonRegistry<>(Registries.RECIPE_SERIALIZER, null);
    public static final Registry<net.minecraft.core.component.DataComponentType<?>> DATA_COMPONENT_TYPE = new HorizonRegistry<>(Registries.DATA_COMPONENT_TYPE, null);
    public static final Registry<net.minecraft.world.effect.MobEffect> MOB_EFFECT = new HorizonRegistry<>(Registries.MOB_EFFECT, null);
    public static final Registry<net.minecraft.world.item.CreativeModeTab> CREATIVE_MODE_TAB = new HorizonRegistry<>(Registries.CREATIVE_MODE_TAB, null);
    public static final Registry<net.minecraft.world.item.alchemy.Potion> POTION = new HorizonRegistry<>(Registries.POTION, null);

    private BuiltInRegistries() {}
}
