package net.minecraft.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Arrays;
import java.util.UUID;
import net.minecraft.Util;

/** The stand-in for the game's UUIDUtil: a UUID as four ints, the greatest first, and its codecs (observed: ExtraCodecProbe). */
public final class UUIDUtil {
    public static final int UUID_BYTES = 16;

    public static final Codec<UUID> CODEC = Codec.INT_STREAM.comapFlatMap(ints -> Util.fixedSize(ints, 4).map(UUIDUtil::uuidFromIntArray), uuid -> Arrays.stream(uuidToIntArray(uuid)));
    public static final Codec<UUID> STRING_CODEC = Codec.STRING.comapFlatMap(text -> {
        try {
            return DataResult.success(UUID.fromString(text), com.mojang.serialization.Lifecycle.stable());
        } catch (IllegalArgumentException e) {
            return DataResult.error(() -> "Invalid UUID " + text + ": " + e.getMessage());
        }
    }, UUID::toString);
    public static final Codec<UUID> AUTHLIB_CODEC = com.mojang.serialization.HorizonCodecs.game("UUIDUtil.AUTHLIB_CODEC");
    public static final Codec<UUID> LENIENT_CODEC = Codec.withAlternative(CODEC, STRING_CODEC);
    public static final net.minecraft.network.codec.StreamCodec<Object, UUID> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("UUIDUtil.STREAM_CODEC");

    private UUIDUtil() {}

    public static UUID uuidFromIntArray(int[] bits) {
        return new UUID((long) bits[0] << 32 | bits[1] & 4294967295L, (long) bits[2] << 32 | bits[3] & 4294967295L);
    }

    public static int[] uuidToIntArray(UUID uuid) {
        long most = uuid.getMostSignificantBits(), least = uuid.getLeastSignificantBits();
        return new int[] {(int) (most >> 32), (int) most, (int) (least >> 32), (int) least};
    }
}
