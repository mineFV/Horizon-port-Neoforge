package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.HorizonIngredientTypes;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

/** The stand-in for NeoForge's TagFluidIngredient: the fluids a tag holds; one there isn't takes nothing. Observed (IngredientProbe). */
public class TagFluidIngredient extends FluidIngredient {
    public static final MapCodec<TagFluidIngredient> CODEC = TagKey.<Fluid>codec(Registries.FLUID).xmap(TagFluidIngredient::new, TagFluidIngredient::tag).fieldOf("tag");

    private final TagKey<Fluid> tag;

    public TagFluidIngredient(TagKey<Fluid> tag) {
        this.tag = tag;
    }

    @Override
    public boolean test(FluidStack stack) {
        return stack.is(tag);
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        List<FluidStack> stacks = new ArrayList<>();
        for (Holder<Fluid> fluid : BuiltInRegistries.FLUID.getTagOrEmpty(tag)) stacks.add(new FluidStack(fluid, FluidType.BUCKET_VOLUME));
        return stacks.stream();
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return HorizonIngredientTypes.FLUID_TAG;
    }

    @Override
    public int hashCode() {
        return tag.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof TagFluidIngredient ingredient && ingredient.tag.equals(tag);
    }

    public TagKey<Fluid> tag() {
        return tag;
    }
}
