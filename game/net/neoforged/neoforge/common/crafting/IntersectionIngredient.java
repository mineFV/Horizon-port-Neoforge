package net.neoforged.neoforge.common.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** The stand-in for NeoForge's IntersectionIngredient: what every child takes. Observed (IngredientProbe). */
public record IntersectionIngredient(List<Ingredient> children) implements ICustomIngredient {
    public static final MapCodec<IntersectionIngredient> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.LIST_CODEC_NONEMPTY.fieldOf("children").forGetter(IntersectionIngredient::children)).apply(i, IntersectionIngredient::new));

    public IntersectionIngredient {
        if (children.isEmpty()) throw new IllegalArgumentException("Cannot create an IntersectionIngredient with no children, use Ingredient.of() to create an empty ingredient");
    }

    /** Observed: one is itself. */
    public static Ingredient of(Ingredient... ingredients) {
        if (ingredients.length == 1) return ingredients[0];
        return new IntersectionIngredient(List.of(ingredients)).toVanilla();
    }

    @Override
    public boolean test(ItemStack stack) {
        for (Ingredient child : children) if (!child.test(stack)) return false;
        return true;
    }

    @Override
    public Stream<ItemStack> getItems() {
        return children.stream().flatMap(child -> java.util.Arrays.stream(child.getItems())).filter(this::test);
    }

    @Override
    public boolean isSimple() {
        for (Ingredient child : children) if (!child.isSimple()) return false;
        return true;
    }

    @Override
    public IngredientType<?> getType() {
        return HorizonIngredientTypes.INTERSECTION;
    }
}
