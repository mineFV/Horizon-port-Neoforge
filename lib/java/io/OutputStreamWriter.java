package java.io;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CoderResult;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Objects;

/**
 * The model of java.io.OutputStreamWriter: encodes characters into bytes via a CharsetEncoder,
 * preserving split surrogate pairs across consecutive writes.
 */
public class OutputStreamWriter extends Writer {
    private final OutputStream sink;
    private final CharsetEncoder encoder;
    private final ByteBuffer outBuf = ByteBuffer.allocate(8192);
    private boolean open = true;
    private boolean hasPendingHigh;
    private char pendingHigh;

    public OutputStreamWriter(OutputStream out, String charsetName) throws UnsupportedEncodingException {
        super(out);
        if (charsetName == null) throw new NullPointerException("charsetName");
        Charset cs;
        try {
            cs = Charset.forName(charsetName);
        } catch (IllegalCharsetNameException | UnsupportedCharsetException e) {
            throw new UnsupportedEncodingException(charsetName);
        }
        this.sink = out;
        this.encoder = cs.newEncoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE);
    }

    public OutputStreamWriter(OutputStream out) {
        this(out, StandardCharsets.UTF_8);
    }

    public OutputStreamWriter(OutputStream out, Charset cs) {
        super(out);
        if (cs == null) throw new NullPointerException("charset");
        this.sink = out;
        this.encoder = cs.newEncoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE);
    }

    public OutputStreamWriter(OutputStream out, CharsetEncoder enc) {
        super(out);
        if (enc == null) throw new NullPointerException("charset encoder");
        this.sink = out;
        this.encoder = enc;
    }

    public String getEncoding() {
        if (!open) return null;
        return InputStreamReader.historicalName(encoder.charset().name());
    }

    private void checkOpen() throws IOException {
        if (!open) throw new IOException("Stream closed");
    }

    private void drainBytes() throws IOException {
        if (outBuf.position() > 0) {
            outBuf.flip();
            sink.write(outBuf.array(), outBuf.arrayOffset() + outBuf.position(), outBuf.remaining());
            outBuf.clear();
        }
    }

    private void encodeChars(CharBuffer src, boolean endOfInput) throws IOException {
        while (true) {
            CoderResult cr = encoder.encode(src, outBuf, endOfInput);
            if (cr.isUnderflow()) {
                if (!endOfInput && src.remaining() == 1 && Character.isHighSurrogate(src.get(src.position()))) {
                    pendingHigh = src.get();
                    hasPendingHigh = true;
                }
                return;
            }
            if (cr.isOverflow()) {
                drainBytes();
                continue;
            }
            cr.throwException();
        }
    }

    @Override
    public void write(int c) throws IOException {
        write(new char[]{(char) c}, 0, 1);
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        synchronized (lock) {
            checkOpen();
            Objects.checkFromIndexSize(off, len, cbuf.length);
            if (len == 0) return;
            CharBuffer src;
            if (hasPendingHigh) {
                char[] combined = new char[len + 1];
                combined[0] = pendingHigh;
                System.arraycopy(cbuf, off, combined, 1, len);
                hasPendingHigh = false;
                src = CharBuffer.wrap(combined);
            } else {
                src = CharBuffer.wrap(cbuf, off, len);
            }
            encodeChars(src, false);
        }
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        Objects.checkFromIndexSize(off, len, str.length());
        char[] chars = new char[len];
        str.getChars(off, off + len, chars, 0);
        write(chars, 0, len);
    }

    @Override
    public Writer append(CharSequence csq) throws IOException {
        write(csq == null ? "null" : csq.toString());
        return this;
    }

    @Override
    public Writer append(CharSequence csq, int start, int end) throws IOException {
        CharSequence s = csq == null ? "null" : csq;
        write(s.subSequence(start, end).toString());
        return this;
    }

    @Override
    public void flush() throws IOException {
        synchronized (lock) {
            checkOpen();
            drainBytes();
            sink.flush();
        }
    }

    @Override
    public void close() throws IOException {
        synchronized (lock) {
            if (!open) return;
            try (OutputStream out = sink) {
                CharBuffer tail = hasPendingHigh ? CharBuffer.wrap(new char[]{pendingHigh}) : CharBuffer.allocate(0);
                hasPendingHigh = false;
                encodeChars(tail, true);
                while (true) {
                    CoderResult cr = encoder.flush(outBuf);
                    if (cr.isOverflow()) {
                        drainBytes();
                        continue;
                    }
                    if (cr.isError()) cr.throwException();
                    break;
                }
                drainBytes();
            } finally {
                open = false;
            }
        }
    }
}
