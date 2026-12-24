package net.minecraft.network.syncher;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.HorizonStreamCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's EntityDataSerializers: those whose values are modelled, under the game's numbers (observed: probe/OwnEntityProbe). */
public class EntityDataSerializers {
    /** Each at the game's own number; null for one that isn't modelled. */
    private static final EntityDataSerializer<?>[] SERIALIZERS = new EntityDataSerializer<?>[31];
    public static final EntityDataSerializer<Byte> BYTE = value(0, "BYTE");
    public static final EntityDataSerializer<Integer> INT = value(1, "INT");
    public static final EntityDataSerializer<Long> LONG = value(2, "LONG");
    public static final EntityDataSerializer<Float> FLOAT = value(3, "FLOAT");
    public static final EntityDataSerializer<String> STRING = value(4, "STRING");
    public static final EntityDataSerializer<Component> COMPONENT = value(5, "COMPONENT");
    public static final EntityDataSerializer<Optional<Component>> OPTIONAL_COMPONENT = value(6, "OPTIONAL_COMPONENT");
    /** Observed: a stack is copied, as a compound is. */
    public static final EntityDataSerializer<ItemStack> ITEM_STACK = at(7, new HorizonCopied<>(ItemStack.OPTIONAL_STREAM_CODEC, ItemStack::copy));
    public static final EntityDataSerializer<Boolean> BOOLEAN = value(8, "BOOLEAN");
    public static final EntityDataSerializer<BlockPos> BLOCK_POS = value(10, "BLOCK_POS");
    public static final EntityDataSerializer<Optional<BlockPos>> OPTIONAL_BLOCK_POS = value(11, "OPTIONAL_BLOCK_POS");
    public static final EntityDataSerializer<Direction> DIRECTION = value(12, "DIRECTION");
    public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID = value(13, "OPTIONAL_UUID");
    public static final EntityDataSerializer<BlockState> BLOCK_STATE = value(14, "BLOCK_STATE");
    public static final EntityDataSerializer<Optional<BlockState>> OPTIONAL_BLOCK_STATE = value(15, "OPTIONAL_BLOCK_STATE");
    public static final EntityDataSerializer<CompoundTag> COMPOUND_TAG = at(16, new HorizonCopied<>(net.minecraft.network.codec.ByteBufCodecs.TRUSTED_COMPOUND_TAG, CompoundTag::copy));
    public static final EntityDataSerializer<Optional<GlobalPos>> OPTIONAL_GLOBAL_POS = value(25, "OPTIONAL_GLOBAL_POS");
    public static final EntityDataSerializer<org.joml.Vector3f> VECTOR3 = value(29, "VECTOR3");

    private EntityDataSerializers() {}

    private static <T> EntityDataSerializer<T> at(int number, EntityDataSerializer<T> serializer) {
        SERIALIZERS[number] = serializer;
        return serializer;
    }

    private static <T> EntityDataSerializer<T> value(int number, String name) {
        return at(number, EntityDataSerializer.forValueType(new HorizonStreamCodecs.Opaque<>("EntityDataSerializers." + name)));
    }

    /** Observed: a mod's goes through NeoForge's registry. */
    public static void registerSerializer(EntityDataSerializer<?> serializer) {
        throw new UnsupportedOperationException("Modded EntityDataSerializers must be registered to NeoForgeRegistries.ENTITY_DATA_SERIALIZERS instead to prevent ID mismatches between client and server!");
    }

    public static EntityDataSerializer<?> getSerializer(int id) {
        if (id < 0 || id >= SERIALIZERS.length || SERIALIZERS[id] == null) throw new UnsupportedOperationException("the entity data serializer " + id + " isn't modelled (horizon-port-neoforge)");
        return SERIALIZERS[id];
    }

    /** Observed: -1 for one no one registered; a mod's own has a number of NeoForge's registry, not modelled. */
    public static int getSerializedId(EntityDataSerializer<?> serializer) {
        for (int i = 0; i < SERIALIZERS.length; i++) if (SERIALIZERS[i] == serializer) return i;
        return -1;
    }
}
