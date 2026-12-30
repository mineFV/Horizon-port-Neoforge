package java.nio.channels;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.Objects;

/** The model of java.nio.channels.Channels (InputStream / ReadableByteChannel adapters). */
public final class Channels {
    private Channels() {}

    public static ReadableByteChannel newChannel(InputStream in) {
        Objects.requireNonNull(in, "in");
        return new InputStreamChannel(in);
    }

    public static InputStream newInputStream(ReadableByteChannel ch) {
        Objects.requireNonNull(ch, "ch");
        return new ChannelInputStream(ch);
    }

    public static Reader newReader(ReadableByteChannel ch, Charset charset) {
        Objects.requireNonNull(ch, "ch");
        Objects.requireNonNull(charset, "charset");
        return new InputStreamReader(newInputStream(ch), charset);
    }

    public static Reader newReader(ReadableByteChannel ch, String csName) {
        return newReader(ch, Charset.forName(csName));
    }

    private static final class InputStreamChannel implements ReadableByteChannel {
        private final InputStream in;
        private boolean open = true;

        InputStreamChannel(InputStream in) { this.in = in; }

        @Override public boolean isOpen() { return open; }

        @Override
        public int read(ByteBuffer dst) throws IOException {
            if (!open) throw new IOException("Channel closed");
            int rem = dst.remaining();
            if (rem == 0) return 0;
            byte[] buf = new byte[Math.min(rem, 8192)];
            int n = in.read(buf, 0, buf.length);
            if (n > 0) dst.put(buf, 0, n);
            return n;
        }

        @Override
        public void close() throws IOException {
            if (open) {
                open = false;
                in.close();
            }
        }
    }

    private static final class ChannelInputStream extends InputStream {
        private final ReadableByteChannel ch;

        ChannelInputStream(ReadableByteChannel ch) { this.ch = ch; }

        @Override
        public int read() throws IOException {
            byte[] b = new byte[1];
            int n = read(b, 0, 1);
            return n < 0 ? -1 : (b[0] & 0xFF);
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            Objects.checkFromIndexSize(off, len, b.length);
            if (len == 0) return 0;
            return ch.read(ByteBuffer.wrap(b, off, len));
        }

        @Override
        public void close() throws IOException {
            ch.close();
        }
    }
}
