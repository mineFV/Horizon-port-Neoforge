package net.minecraft.core.particles;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's ItemParticleOption: bits of an item (observed: LoadingProbe). */
public class ItemParticleOption implements ParticleOptions {
    private final ParticleType<ItemParticleOption> type;
    private final ItemStack itemStack;

    public static MapCodec<ItemParticleOption> codec(ParticleType<ItemParticleOption> particleType) {
        return ItemStack.SINGLE_ITEM_CODEC.xmap(stack -> new ItemParticleOption(particleType, stack), option -> option.itemStack).fieldOf("item");
    }

    public static net.minecraft.network.codec.StreamCodec<Object, ItemParticleOption> streamCodec(ParticleType<ItemParticleOption> type) {
        return new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ItemParticleOption.streamCodec");
    }

    public ItemParticleOption(ParticleType<ItemParticleOption> type, ItemStack itemStack) {
        if (itemStack.isEmpty()) throw new IllegalArgumentException("Empty stacks are not allowed");
        this.type = type;
        this.itemStack = itemStack;
    }

    @Override
    public ParticleType<ItemParticleOption> getType() {
        return type;
    }

    public ItemStack getItem() {
        return itemStack;
    }
}
