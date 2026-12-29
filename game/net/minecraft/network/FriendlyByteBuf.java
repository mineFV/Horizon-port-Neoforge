package net.minecraft.network;

/**
 * The stand-in for the game's FriendlyByteBuf: the type of the network's buffers, with what the mod reads and writes
 * of them. It holds the values themselves, read back in the order they were written (HorizonValues): their bytes aren't modelled, no network being between a server and its client in one program.
 */
public class FriendlyByteBuf extends io.netty.buffer.ByteBuf implements net.neoforged.neoforge.common.extensions.IFriendlyByteBufExtension {
    /** Over another: what that one holds. Over none (not the game's), its own. */
    public FriendlyByteBuf(io.netty.buffer.ByteBuf source) {
        if (source != null) horizonValues = source.horizonValues;
    }

    private FriendlyByteBuf put(Object value) {
        horizonValues.add(value);
        return this;
    }

    @SuppressWarnings("unchecked")
    private <T> T take() {
        return (T) horizonValues.take();
    }

    static UnsupportedOperationException refused() {
        return new UnsupportedOperationException("network buffers aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public FriendlyByteBuf writeBoolean(boolean value) {
        return put(value);
    }

    @Override
    public boolean readBoolean() {
        return (Boolean) take();
    }

    @Override
    public FriendlyByteBuf writeByte(int value) {
        return put((byte) value);
    }

    @Override
    public byte readByte() {
        return (Byte) take();
    }

    @Override
    public FriendlyByteBuf writeDouble(double value) {
        return put(value);
    }

    @Override
    public double readDouble() {
        return (Double) take();
    }

    public int readVarInt() {
        return (Integer) take();
    }

    public FriendlyByteBuf writeVarInt(int value) {
        return put(value);
    }

    public long readVarLong() {
        return (Long) take();
    }

    public FriendlyByteBuf writeVarLong(long value) {
        return put(value);
    }

    public net.minecraft.core.BlockPos readBlockPos() {
        return take();
    }

    public FriendlyByteBuf writeBlockPos(net.minecraft.core.BlockPos pos) {
        return put(pos.immutable());
    }

    public java.util.UUID readUUID() {
        return take();
    }

    public FriendlyByteBuf writeUUID(java.util.UUID uuid) {
        return put(uuid);
    }

    public <T extends Enum<T>> T readEnum(Class<T> type) {
        return type.getEnumConstants()[readVarInt()];
    }

    public FriendlyByteBuf writeEnum(Enum<?> value) {
        return writeVarInt(value.ordinal());
    }

    public <T> net.minecraft.resources.ResourceKey<T> readResourceKey(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> registry) {
        return net.minecraft.resources.ResourceKey.create(registry, readResourceLocation());
    }

    public void writeResourceKey(net.minecraft.resources.ResourceKey<?> key) {
        put(key.location());
    }

    public net.minecraft.world.phys.BlockHitResult readBlockHitResult() {
        return take();
    }

    public void writeBlockHitResult(net.minecraft.world.phys.BlockHitResult hit) {
        put(hit);
    }

    public <T> java.util.List<T> readList(net.minecraft.network.codec.StreamDecoder<? super FriendlyByteBuf, T> decoder) {
        return readCollection(java.util.ArrayList::new, decoder);
    }

    public <T, C extends java.util.Collection<T>> C readCollection(java.util.function.IntFunction<C> maker, net.minecraft.network.codec.StreamDecoder<? super FriendlyByteBuf, T> decoder) {
        int size = readVarInt();
        C values = maker.apply(size);
        for (int i = 0; i < size; i++) values.add(decoder.decode(this));
        return values;
    }

    public <T> void writeCollection(java.util.Collection<T> values, net.minecraft.network.codec.StreamEncoder<? super FriendlyByteBuf, T> encoder) {
        writeVarInt(values.size());
        for (T value : values) encoder.encode(this, value);
    }

    public <T> T readNullable(net.minecraft.network.codec.StreamDecoder<? super FriendlyByteBuf, T> decoder) {
        return readBoolean() ? decoder.decode(this) : null;
    }

    public <T> void writeNullable(T value, net.minecraft.network.codec.StreamEncoder<? super FriendlyByteBuf, T> encoder) {
        writeBoolean(value != null);
        if (value != null) encoder.encode(this, value);
    }

    public <K, V, M extends java.util.Map<K, V>> M readMap(java.util.function.IntFunction<M> maker, net.minecraft.network.codec.StreamDecoder<? super FriendlyByteBuf, K> key,
            net.minecraft.network.codec.StreamDecoder<? super FriendlyByteBuf, V> value) {
        int size = readVarInt();
        M values = maker.apply(size);
        for (int i = 0; i < size; i++) {
            K k = key.decode(this);
            values.put(k, value.decode(this));
        }
        return values;
    }

    public <K, V> java.util.Map<K, V> readMap(net.minecraft.network.codec.StreamDecoder<? super FriendlyByteBuf, K> key, net.minecraft.network.codec.StreamDecoder<? super FriendlyByteBuf, V> value) {
        return readMap(java.util.HashMap::new, key, value);
    }

    public <K, V> void writeMap(java.util.Map<K, V> map, net.minecraft.network.codec.StreamEncoder<? super FriendlyByteBuf, K> key, net.minecraft.network.codec.StreamEncoder<? super FriendlyByteBuf, V> value) {
        writeVarInt(map.size());
        for (java.util.Map.Entry<K, V> e : map.entrySet()) {
            key.encode(this, e.getKey());
            value.encode(this, e.getValue());
        }
    }

    public void readWithCount(java.util.function.Consumer<FriendlyByteBuf> reader) {
        int size = readVarInt();
        for (int i = 0; i < size; i++) reader.accept(this);
    }

    public <T> void writeOptional(java.util.Optional<T> optional, net.minecraft.network.codec.StreamEncoder<? super FriendlyByteBuf, T> writer) {
        writeBoolean(optional.isPresent());
        if (optional.isPresent()) writer.encode(this, optional.get());
    }

    public <T> java.util.Optional<T> readOptional(net.minecraft.network.codec.StreamDecoder<? super FriendlyByteBuf, T> reader) {
        return readBoolean() ? java.util.Optional.of(reader.decode(this)) : java.util.Optional.empty();
    }

    public static <T> java.util.function.IntFunction<T> limitValue(java.util.function.IntFunction<T> function, int limit) {
        return size -> {
            if (size > limit) throw new io.netty.handler.codec.DecoderException("Value " + size + " is larger than limit " + limit);
            return function.apply(size);
        };
    }

    public it.unimi.dsi.fastutil.ints.IntList readIntIdList() {
        int size = readVarInt();
        it.unimi.dsi.fastutil.ints.IntList all = new it.unimi.dsi.fastutil.ints.IntArrayList();
        for (int i = 0; i < size; i++) all.add(readVarInt());
        return all;
    }

    public void writeIntIdList(it.unimi.dsi.fastutil.ints.IntList list) {
        writeVarInt(list.size());
        for (int i = 0; i < list.size(); i++) writeVarInt(list.getInt(i));
    }

    public FriendlyByteBuf writeVarIntArray(int[] array) {
        writeVarInt(array.length);
        for (int n : array) writeVarInt(n);
        return this;
    }

    public int[] readVarIntArray() {
        int[] array = new int[readVarInt()];
        for (int i = 0; i < array.length; i++) array[i] = readVarInt();
        return array;
    }

    public int[] readVarIntArray(int maxLength) {
        int size = readVarInt();
        if (size > maxLength) throw new io.netty.handler.codec.DecoderException("VarIntArray with size " + size + " is bigger than allowed " + maxLength);
        int[] array = new int[size];
        for (int i = 0; i < size; i++) array[i] = readVarInt();
        return array;
    }

    public FriendlyByteBuf writeLongArray(long[] array) {
        writeVarInt(array.length);
        for (long n : array) writeLong(n);
        return this;
    }

    public long[] readLongArray() {
        return readLongArray(null);
    }

    /** Read in that array where it is as long. */
    public long[] readLongArray(long[] array) {
        int size = readVarInt();
        long[] all = array != null && array.length == size ? array : new long[size];
        for (int i = 0; i < size; i++) all[i] = readLong();
        return all;
    }

    public FriendlyByteBuf writeByteArray(byte[] array) {
        return put(array.clone());
    }

    public byte[] readByteArray() {
        return take();
    }

    public byte[] readByteArray(int maxLength) {
        byte[] array = take();
        if (array.length > maxLength) throw new io.netty.handler.codec.DecoderException("ByteArray with size " + array.length + " is bigger than allowed " + maxLength);
        return array;
    }

    /** What a text is limited to when no one says. */
    public static final short MAX_STRING_LENGTH = 32767;
    public static final int MAX_COMPONENT_STRING_LENGTH = 262144;
    public static final int DEFAULT_NBT_QUOTA = 2097152;

    public String readUtf() {
        return readUtf(MAX_STRING_LENGTH);
    }

    public String readUtf(int maxLength) {
        Object value = take();
        String text = value.toString();
        if (text.length() > maxLength) throw new io.netty.handler.codec.DecoderException("The received string length is longer than maximum allowed (" + text.length() + " > " + maxLength + ")");
        return text;
    }

    public FriendlyByteBuf writeUtf(String string) {
        return writeUtf(string, MAX_STRING_LENGTH);
    }

    public FriendlyByteBuf writeUtf(String string, int maxLength) {
        if (string.length() > maxLength) throw new io.netty.handler.codec.EncoderException("String too big (was " + string.length() + " characters, max " + maxLength + ")");
        return put(string);
    }

    public net.minecraft.resources.ResourceLocation readResourceLocation() {
        Object value = take();
        return value instanceof net.minecraft.resources.ResourceLocation id ? id : net.minecraft.resources.ResourceLocation.parse((String) value);
    }

    public FriendlyByteBuf writeResourceLocation(net.minecraft.resources.ResourceLocation id) {
        return put(id);
    }

    public <T> net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> readRegistryKey() {
        return net.minecraft.resources.ResourceKey.createRegistryKey(readResourceLocation());
    }

    public FriendlyByteBuf writeNbt(net.minecraft.nbt.Tag tag) {
        return put(tag == null ? null : tag.copy());
    }

    public net.minecraft.nbt.CompoundTag readNbt() {
        Object value = take();
        if (value != null && !(value instanceof net.minecraft.nbt.CompoundTag)) throw new io.netty.handler.codec.DecoderException("Not a compound tag: " + value);
        return (net.minecraft.nbt.CompoundTag) value;
    }

    public net.minecraft.core.GlobalPos readGlobalPos() {
        return take();
    }

    public void writeGlobalPos(net.minecraft.core.GlobalPos pos) {
        put(pos);
    }

    public net.minecraft.world.level.ChunkPos readChunkPos() {
        return new net.minecraft.world.level.ChunkPos(readLong());
    }

    public FriendlyByteBuf writeChunkPos(net.minecraft.world.level.ChunkPos pos) {
        return writeLong(pos.toLong());
    }

    public net.minecraft.core.SectionPos readSectionPos() {
        return net.minecraft.core.SectionPos.of(readLong());
    }

    public FriendlyByteBuf writeSectionPos(net.minecraft.core.SectionPos pos) {
        return writeLong(pos.asLong());
    }

    public net.minecraft.world.phys.Vec3 readVec3() {
        double x = readDouble(), y = readDouble();
        return new net.minecraft.world.phys.Vec3(x, y, readDouble());
    }

    public void writeVec3(net.minecraft.world.phys.Vec3 vec) {
        writeDouble(vec.x());
        writeDouble(vec.y());
        writeDouble(vec.z());
    }

    public org.joml.Vector3f readVector3f() {
        float x = readFloat(), y = readFloat();
        return new org.joml.Vector3f(x, y, readFloat());
    }

    public void writeVector3f(org.joml.Vector3f vector) {
        writeFloat(vector.x());
        writeFloat(vector.y());
        writeFloat(vector.z());
    }

    public org.joml.Quaternionf readQuaternion() {
        float x = readFloat(), y = readFloat(), z = readFloat();
        return new org.joml.Quaternionf(x, y, z, readFloat());
    }

    public void writeQuaternion(org.joml.Quaternionf quaternion) {
        writeFloat(quaternion.x());
        writeFloat(quaternion.y());
        writeFloat(quaternion.z());
        writeFloat(quaternion.w());
    }

    public <T> T readById(java.util.function.IntFunction<T> byId) {
        return byId.apply(readVarInt());
    }

    public <T> FriendlyByteBuf writeById(java.util.function.ToIntFunction<T> toId, T value) {
        return writeVarInt(toId.applyAsInt(value));
    }

    public java.util.BitSet readBitSet() {
        return java.util.BitSet.valueOf(readLongArray());
    }

    public void writeBitSet(java.util.BitSet bits) {
        writeLongArray(bits.toLongArray());
    }

    // The same over any buffer.

    private static FriendlyByteBuf over(io.netty.buffer.ByteBuf buffer) {
        return buffer instanceof FriendlyByteBuf one ? one : new FriendlyByteBuf(buffer);
    }

    public static net.minecraft.core.BlockPos readBlockPos(io.netty.buffer.ByteBuf buffer) {
        return over(buffer).readBlockPos();
    }

    public static void writeBlockPos(io.netty.buffer.ByteBuf buffer, net.minecraft.core.BlockPos pos) {
        over(buffer).writeBlockPos(pos);
    }

    public static java.util.UUID readUUID(io.netty.buffer.ByteBuf buffer) {
        return over(buffer).readUUID();
    }

    public static void writeUUID(io.netty.buffer.ByteBuf buffer, java.util.UUID id) {
        over(buffer).writeUUID(id);
    }

    public static net.minecraft.nbt.CompoundTag readNbt(io.netty.buffer.ByteBuf buffer) {
        return over(buffer).readNbt();
    }

    public static void writeNbt(io.netty.buffer.ByteBuf buffer, net.minecraft.nbt.Tag nbt) {
        over(buffer).writeNbt(nbt);
    }

    public static byte[] readByteArray(io.netty.buffer.ByteBuf buffer) {
        return over(buffer).readByteArray();
    }

    public static byte[] readByteArray(io.netty.buffer.ByteBuf buffer, int maxSize) {
        return over(buffer).readByteArray(maxSize);
    }

    public static void writeByteArray(io.netty.buffer.ByteBuf buffer, byte[] array) {
        over(buffer).writeByteArray(array);
    }

    public static org.joml.Vector3f readVector3f(io.netty.buffer.ByteBuf buffer) {
        return over(buffer).readVector3f();
    }

    public static void writeVector3f(io.netty.buffer.ByteBuf buffer, org.joml.Vector3f vector) {
        over(buffer).writeVector3f(vector);
    }

    public static org.joml.Quaternionf readQuaternion(io.netty.buffer.ByteBuf buffer) {
        return over(buffer).readQuaternion();
    }

    public static void writeQuaternion(io.netty.buffer.ByteBuf buffer, org.joml.Quaternionf quaternion) {
        over(buffer).writeQuaternion(quaternion);
    }

    public static <T, B extends io.netty.buffer.ByteBuf> T readNullable(B buffer, net.minecraft.network.codec.StreamDecoder<? super B, T> reader) {
        return buffer.readBoolean() ? reader.decode(buffer) : null;
    }

    public static <T, B extends io.netty.buffer.ByteBuf> void writeNullable(B buffer, T value, net.minecraft.network.codec.StreamEncoder<? super B, T> writer) {
        buffer.writeBoolean(value != null);
        if (value != null) writer.encode(buffer, value);
    }

    @Override
    public FriendlyByteBuf writeShort(int value) {
        return put((short) value);
    }

    @Override
    public short readShort() {
        return (Short) take();
    }

    @Override
    public int readUnsignedShort() {
        return readShort() & 0xFFFF;
    }

    @Override
    public short readUnsignedByte() {
        return (short) (readByte() & 0xFF);
    }

    @Override
    public FriendlyByteBuf writeChar(int value) {
        return writeShort(value);
    }

    @Override
    public char readChar() {
        return (char) readShort();
    }

    @Override
    public FriendlyByteBuf writeInt(int value) {
        return put(value);
    }

    @Override
    public int readInt() {
        return (Integer) take();
    }

    @Override
    public long readUnsignedInt() {
        return readInt() & 0xFFFFFFFFL;
    }

    @Override
    public FriendlyByteBuf writeLong(long value) {
        return put(value);
    }

    @Override
    public long readLong() {
        return (Long) take();
    }

    @Override
    public FriendlyByteBuf writeFloat(float value) {
        return put(value);
    }

    @Override
    public float readFloat() {
        return (Float) take();
    }

    /** So many bytes there: each a value of its own, how many not being written. */
    @Override
    public FriendlyByteBuf writeBytes(byte[] source) {
        for (byte b : source) put(b);
        return this;
    }

    @Override
    public FriendlyByteBuf readBytes(byte[] destination) {
        for (int i = 0; i < destination.length; i++) destination[i] = readByte();
        return this;
    }

    /** Whether something is left to read. How many bytes isn't known. */
    @Override
    public boolean isReadable() {
        return horizonValues.more();
    }

    @Override
    public boolean release() {
        return true;
    }

    @Override
    public boolean equals(Object obj) {
        throw refused();
    }

    @Override
    public int hashCode() {
        throw refused();
    }

    @Override
    public String toString() {
        throw refused();
    }

    @Override
    public int compareTo(io.netty.buffer.ByteBuf buffer) {
        throw refused();
    }
}
