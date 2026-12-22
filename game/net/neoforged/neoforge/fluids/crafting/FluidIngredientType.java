package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.HorizonStreamCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The stand-in for NeoForge's FluidIngredientType: a kind of fluid ingredient, by its codecs; the network's doesn't run. */
public record FluidIngredientType<T extends FluidIngredient>(MapCodec<T> codec, StreamCodec<Object, T> streamCodec) {
    public FluidIngredientType(MapCodec<T> codec) {
        this(codec, new HorizonStreamCodecs.Opaque<>("FluidIngredientType"));
    }
}
