package java.io;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CoderResult;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Objects;

/**
 * The model of java.io.InputStreamReader: decodes bytes from an InputStream into characters using
 * a stateful CharsetDecoder over a buffered ByteBuffer.
 */
public class InputStreamReader extends Reader {
    private final InputStream source;
    private final CharsetDecoder decoder;
    private final ByteBuffer rawBuf = ByteBuffer.allocate(8192);
    private boolean open = true;
    private boolean eofReached;
    private boolean flushed;
    private boolean hasPendingChar;
    private char pendingChar;

    public InputStreamReader(InputStream in) {
        this(in, StandardCharsets.UTF_8);
    }

    public InputStreamReader(InputStream in, String charsetName) throws UnsupportedEncodingException {
        super(in);
        if (charsetName == null) throw new NullPointerException("charsetName");
        Charset cs;
        try {
            cs = Charset.forName(charsetName);
        } catch (IllegalCharsetNameException | UnsupportedCharsetException e) {
            throw new UnsupportedEncodingException(charsetName);
        }
        this.source = in;
        this.decoder = cs.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE);
        this.rawBuf.flip();
    }

    public InputStreamReader(InputStream in, Charset cs) {
        super(in);
        if (cs == null) throw new NullPointerException("charset");
        this.source = in;
        this.decoder = cs.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE);
        this.rawBuf.flip();
    }

    public InputStreamReader(InputStream in, CharsetDecoder dec) {
        super(in);
        if (dec == null) throw new NullPointerException("charset decoder");
        this.source = in;
        this.decoder = dec;
        this.rawBuf.flip();
    }

    public String getEncoding() {
        if (!open) return null;
        return historicalName(decoder.charset().name());
    }

    static String historicalName(String name) {
        return switch (name) {
            case "US-ASCII" -> "ASCII";
            case "ISO-8859-1" -> "ISO8859_1";
            case "UTF-8" -> "UTF8";
            case "UTF-16BE" -> "UnicodeBigUnmarked";
            case "UTF-16LE" -> "UnicodeLittleUnmarked";
            default -> name;
        };
    }

    private void checkOpen() throws IOException {
        if (!open) throw new IOException("Stream closed");
    }

    private void compactRaw() {
        int pos = rawBuf.position();
        int rem = rawBuf.remaining();
        byte[] arr = rawBuf.array();
        if (rem > 0 && pos > 0) System.arraycopy(arr, pos, arr, 0, rem);
        rawBuf.position(rem);
        rawBuf.limit(rawBuf.capacity());
    }

    @Override
    public int read() throws IOException {
        synchronized (lock) {
            checkOpen();
            if (hasPendingChar) {
                hasPendingChar = false;
                return pendingChar;
            }
            char[] pair = new char[2];
            int got = read(pair, 0, 2);
            if (got == -1) return -1;
            if (got == 2) {
                pendingChar = pair[1];
                hasPendingChar = true;
            }
            return pair[0];
        }
    }

    @Override
    public int read(char[] cbuf, int offset, int length) throws IOException {
        synchronized (lock) {
            checkOpen();
            Objects.checkFromIndexSize(offset, length, cbuf.length);
            if (length == 0) return 0;
            int written = 0;
            if (hasPendingChar) {
                cbuf[offset] = pendingChar;
                hasPendingChar = false;
                written = 1;
                if (length == 1) return 1;
            }
            CharBuffer dst = CharBuffer.wrap(cbuf, offset + written, length - written);
            while (dst.position() == offset + written) {
                if (flushed) return written > 0 ? written : -1;
                if (eofReached) {
                    CoderResult cr = decoder.decode(rawBuf, dst, true);
                    if (cr.isError()) cr.throwException();
                    if (cr.isOverflow()) break;
                    cr = decoder.flush(dst);
                    if (cr.isError()) cr.throwException();
                    if (cr.isUnderflow()) flushed = true;
                    break;
                }
                if (rawBuf.hasRemaining()) {
                    CoderResult cr = decoder.decode(rawBuf, dst, false);
                    if (cr.isError()) cr.throwException();
                    if (dst.position() > offset + written || cr.isOverflow()) break;
                }
                compactRaw();
                int got = source.read(rawBuf.array(), rawBuf.position(), rawBuf.remaining());
                if (got < 0) {
                    rawBuf.flip();
                    eofReached = true;
                } else {
                    rawBuf.position(rawBuf.position() + got);
                    rawBuf.flip();
                }
            }
            int produced = (dst.position() - (offset + written)) + written;
            return produced == 0 ? -1 : produced;
        }
    }

    @Override
    public boolean ready() throws IOException {
        synchronized (lock) {
            checkOpen();
            return hasPendingChar || rawBuf.hasRemaining() || source.available() > 0;
        }
    }

    @Override
    public void close() throws IOException {
        synchronized (lock) {
            if (!open) return;
            open = false;
            source.close();
        }
    }
}
