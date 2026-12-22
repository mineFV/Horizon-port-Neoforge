package net.neoforged.neoforge.common.crafting;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.HorizonStreamCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The stand-in for NeoForge's IngredientType: a kind of custom ingredient, by its codecs; the network's doesn't run. */
public record IngredientType<T extends ICustomIngredient>(MapCodec<T> codec, StreamCodec<Object, T> streamCodec) {
    public IngredientType(MapCodec<T> codec) {
        this(codec, new HorizonStreamCodecs.Opaque<>("IngredientType"));
    }
}
