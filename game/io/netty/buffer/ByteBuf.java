package io.netty.buffer;

/**
 * The stand-in for Netty's ByteBuf: the type of the network's buffers, with what the mod reads and writes of them.
 * The mod's payloads are handed over as they are (HorizonPayloads); what it writes in a buffer by itself (what a menu tells its client) is held as it is too (HorizonValues).
 */
public abstract class ByteBuf implements io.netty.util.ReferenceCounted, Comparable<ByteBuf>, ByteBufConvertible {
    /** What it holds. Not Netty's. */
    public HorizonValues horizonValues = new HorizonValues();

    protected ByteBuf() {}

    public abstract ByteBuf writeBoolean(boolean value);

    public abstract boolean readBoolean();

    public abstract ByteBuf writeByte(int value);

    public abstract byte readByte();

    public abstract ByteBuf writeDouble(double value);

    public abstract double readDouble();

    public abstract ByteBuf writeShort(int value);

    public abstract short readShort();

    public abstract int readUnsignedShort();

    public abstract short readUnsignedByte();

    public abstract ByteBuf writeChar(int value);

    public abstract char readChar();

    public abstract ByteBuf writeInt(int value);

    public abstract int readInt();

    public abstract long readUnsignedInt();

    public abstract ByteBuf writeLong(long value);

    public abstract long readLong();

    public abstract ByteBuf writeFloat(float value);

    public abstract float readFloat();

    public abstract ByteBuf writeBytes(byte[] src);

    public abstract ByteBuf readBytes(byte[] dst);

    public abstract boolean isReadable();

    @Override
    public ByteBuf asByteBuf() {
        return this;
    }

    @Override
    public abstract boolean equals(Object obj);

    @Override
    public abstract int hashCode();

    @Override
    public abstract String toString();

    @Override
    public abstract int compareTo(ByteBuf buffer);
}
