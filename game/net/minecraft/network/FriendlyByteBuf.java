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
        return net.minecraft.resources.ResourceKey.create(registry, (net.minecraft.resources.ResourceLocation) take());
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
