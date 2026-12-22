package net.neoforged.neoforge.common.crafting;

import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.crafting.CompoundFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.DifferenceFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.EmptyFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredientType;
import net.neoforged.neoforge.fluids.crafting.IntersectionFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SingleFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.TagFluidIngredient;
import net.neoforged.neoforge.registries.HorizonRegistries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Not the game's: NeoForge's own kinds of ingredients, by the ids it registers them under (observed, IngredientProbe). */
public final class HorizonIngredientTypes {
    private HorizonIngredientTypes() {}

    public static final IngredientType<CompoundIngredient> COMPOUND = items("compound", CompoundIngredient.CODEC);
    public static final IngredientType<DifferenceIngredient> DIFFERENCE = items("difference", DifferenceIngredient.CODEC);
    public static final IngredientType<IntersectionIngredient> INTERSECTION = items("intersection", IntersectionIngredient.CODEC);
    public static final IngredientType<DataComponentIngredient> COMPONENTS = items("components", DataComponentIngredient.CODEC);

    public static final FluidIngredientType<SingleFluidIngredient> FLUID_SINGLE = fluids("single", SingleFluidIngredient.CODEC);
    public static final FluidIngredientType<TagFluidIngredient> FLUID_TAG = fluids("tag", TagFluidIngredient.CODEC);
    public static final FluidIngredientType<EmptyFluidIngredient> FLUID_EMPTY = fluids("empty", EmptyFluidIngredient.CODEC);
    public static final FluidIngredientType<CompoundFluidIngredient> FLUID_COMPOUND = fluids("compound", CompoundFluidIngredient.CODEC);
    public static final FluidIngredientType<DifferenceFluidIngredient> FLUID_DIFFERENCE = fluids("difference", DifferenceFluidIngredient.CODEC);
    public static final FluidIngredientType<IntersectionFluidIngredient> FLUID_INTERSECTION = fluids("intersection", IntersectionFluidIngredient.CODEC);
    public static final FluidIngredientType<DataComponentFluidIngredient> FLUID_COMPONENTS = fluids("components", DataComponentFluidIngredient.CODEC);

    private static <T extends ICustomIngredient> IngredientType<T> items(String path, MapCodec<T> codec) {
        IngredientType<T> type = new IngredientType<>(codec);
        HorizonRegistries.bind(ResourceKey.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, ResourceLocation.fromNamespaceAndPath("neoforge", path)), type);
        return type;
    }

    private static <T extends FluidIngredient> FluidIngredientType<T> fluids(String path, MapCodec<T> codec) {
        FluidIngredientType<T> type = new FluidIngredientType<>(codec);
        HorizonRegistries.bind(ResourceKey.create(NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES, ResourceLocation.fromNamespaceAndPath("neoforge", path)), type);
        return type;
    }

    /** NeoForge's kind of an id; null when it has none. */
    public static IngredientType<?> item(String id) {
        return switch (id) {
            case "neoforge:compound" -> COMPOUND;
            case "neoforge:difference" -> DIFFERENCE;
            case "neoforge:intersection" -> INTERSECTION;
            case "neoforge:components" -> COMPONENTS;
            case "neoforge:block_tag" -> throw new UnsupportedOperationException("NeoForge's BlockTagIngredient isn't modelled (horizon-port-neoforge)");
            default -> null;
        };
    }

    public static FluidIngredientType<?> fluid(String id) {
        return switch (id) {
            case "neoforge:single" -> FLUID_SINGLE;
            case "neoforge:tag" -> FLUID_TAG;
            case "neoforge:empty" -> FLUID_EMPTY;
            case "neoforge:compound" -> FLUID_COMPOUND;
            case "neoforge:difference" -> FLUID_DIFFERENCE;
            case "neoforge:intersection" -> FLUID_INTERSECTION;
            case "neoforge:components" -> FLUID_COMPONENTS;
            default -> null;
        };
    }
}
