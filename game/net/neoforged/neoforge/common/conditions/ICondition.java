package net.neoforged.neoforge.common.conditions;

import java.util.Collection;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for NeoForge's ICondition: whether a file of the data is read. */
public interface ICondition {
    /** By their kinds' names: the kinds NeoForge has aren't modelled. */
    com.mojang.serialization.Codec<ICondition> CODEC = com.mojang.serialization.HorizonCodecs.game("ICondition.CODEC");

    boolean test(IContext context);

    com.mojang.serialization.MapCodec<? extends ICondition> codec();

    /** The stand-in for ICondition.IContext: what is known as the data is read. */
    interface IContext {
        @SuppressWarnings("unchecked")
        default <T> Collection<Holder<T>> getTag(net.minecraft.tags.TagKey<T> key) {
            return this.<T>getAllTags((net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>>) (net.minecraft.resources.ResourceKey<?>) key.registry()).getOrDefault(key.location(), java.util.Set.of());
        }

        <T> Map<ResourceLocation, Collection<Holder<T>>> getAllTags(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> registry);
    }
}
