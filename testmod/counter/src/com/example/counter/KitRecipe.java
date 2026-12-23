package com.example.counter;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/** A crafting recipe of a kind of the mod's own: a shaped one whose result keeps where a counter in the grid starts from (ModComponents.START), as Mekanism's upgrades keep a machine's energy. */
public class KitRecipe extends ShapedRecipe {
    private final ItemStack made;

    public KitRecipe(ShapedRecipe of) {
        super(of.getGroup(), of.category(), of.pattern, of.getResultItem(null), of.showNotification());
        this.made = of.getResultItem(null);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = made.copy();
        for (int i = 0; i < input.size(); i++) {
            ModComponents.Start start = input.getItem(i).get(ModComponents.START.get());
            if (start != null) result.set(ModComponents.START.get(), new ModComponents.Start(start.seconds() * 2, "from a kit"));
        }
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Counting.KIT.get();
    }

    /** A shaped recipe's file, read as one of these. */
    public static final class Serializer implements RecipeSerializer<KitRecipe> {
        private static final MapCodec<KitRecipe> CODEC = RecipeSerializer.SHAPED_RECIPE.codec().xmap(KitRecipe::new, kit -> kit);
        private static final StreamCodec<RegistryFriendlyByteBuf, KitRecipe> STREAM_CODEC = RecipeSerializer.SHAPED_RECIPE.streamCodec().map(KitRecipe::new, kit -> kit);

        @Override
        public MapCodec<KitRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, KitRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
