package java.util.zip;

import java.nio.ByteBuffer;

/** The model of java.util.zip.Checksum. */
public interface Checksum {
    void update(int b);

    default void update(byte[] b) {
        update(b, 0, b.length);
    }

    void update(byte[] b, int off, int len);

    default void update(ByteBuffer buffer) {
        int pos = buffer.position();
        int lim = buffer.limit();
        int rem = lim - pos;
        if (rem <= 0) return;
        if (buffer.hasArray()) {
            update(buffer.array(), buffer.arrayOffset() + pos, rem);
        } else {
            byte[] tmp = new byte[Math.min(rem, 4096)];
            int left = rem;
            while (left > 0) {
                int take = Math.min(left, tmp.length);
                buffer.get(tmp, 0, take);
                update(tmp, 0, take);
                left -= take;
            }
            return;
        }
        buffer.position(lim);
    }

    long getValue();

    void reset();
}
