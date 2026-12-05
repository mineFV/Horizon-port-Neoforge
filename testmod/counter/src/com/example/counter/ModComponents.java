package com.example.counter;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Its data component type: where a counter placed from a stack starts (its seconds, at least 0, and the note it keeps
 * as what was below), read by a codec of the mod's own, as Mekanism's energy is.
 */
public final class ModComponents {
    public record Start(long seconds, String note) {}

    static final Codec<Start> START_CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.validate(s -> s >= 0 ? DataResult.success(s) : DataResult.error(() -> "seconds below 0: " + s)).fieldOf("seconds").forGetter(Start::seconds),
            Codec.STRING.optionalFieldOf("note", "placed").forGetter(Start::note)).apply(i, Start::new));

    public static final DeferredRegister<DataComponentType<?>> TYPES = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Counter.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Start>> START = TYPES.register("start",
            () -> DataComponentType.<Start>builder().persistent(START_CODEC).build());

    private ModComponents() {}
}
