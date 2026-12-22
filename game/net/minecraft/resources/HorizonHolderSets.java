package net.minecraft.resources;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.registries.holdersets.HolderSetType;
import net.neoforged.neoforge.registries.holdersets.ICustomHolderSet;

/** Not the game's: NeoForge's own kinds of holder sets, for HolderSetCodec: a map read by its "type", whose kinds aren't modelled. */
final class HorizonHolderSets {
    private HorizonHolderSets() {}

    /** Observed (RegistryCodecProbe): "Not a JSON object" for what isn't a map, "Input does not contain a key [type]" for one without. */
    static <E> Codec<ICustomHolderSet<E>> custom() {
        Codec<HolderSetType> type = ResourceLocation.CODEC.flatXmap(id -> HorizonHolderSets.<HolderSetType>refused(String.valueOf(id)), kind -> refused("a set of NeoForge's own"));
        return type.dispatch(ICustomHolderSet::type, kind -> HorizonHolderSets.<E>none());
    }

    private static <E> MapCodec<ICustomHolderSet<E>> none() {
        throw new UnsupportedOperationException("NeoForge's own kinds of holder sets aren't modelled (horizon-port-neoforge)");
    }

    private static <T> DataResult<T> refused(String kind) {
        throw new UnsupportedOperationException("NeoForge's own kinds of holder sets aren't modelled: " + kind + " (horizon-port-neoforge)");
    }
}
