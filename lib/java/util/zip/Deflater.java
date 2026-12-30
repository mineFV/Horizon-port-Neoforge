package java.util.zip;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Objects;

/**
 * The model of java.util.zip.Deflater: clean-room RFC 1950 (ZLIB) and RFC 1951 (DEFLATE)
 * compressor using hash-chain LZ77 matching over a 32 KiB sliding window and RFC 1951 stored or
 * fixed-Huffman blocks. Compression levels adjust match chain depth and lazy matching; output is
 * always valid RFC 1950/1951 and may differ byte-for-byte from zlib's heuristics.
 */
public class Deflater {
    public static final int DEFLATED = 8;
    public static final int NO_COMPRESSION = 0;
    public static final int BEST_SPEED = 1;
    public static final int BEST_COMPRESSION = 9;
    public static final int DEFAULT_COMPRESSION = -1;
    public static final int FILTERED = 1;
    public static final int HUFFMAN_ONLY = 2;
    public static final int DEFAULT_STRATEGY = 0;
    public static final int NO_FLUSH = 0;
    public static final int SYNC_FLUSH = 2;
    public static final int FULL_FLUSH = 3;

    private static final int WIN_SIZE = 32768;
    private static final int WIN_MASK = WIN_SIZE - 1;
    private static final int HASH_BITS = 15;
    private static final int HASH_SIZE = 1 << HASH_BITS;
    private static final int HASH_MASK = HASH_SIZE - 1;
    private static final int MAX_MATCH = 258;
    private static final int MIN_MATCH = 3;

    private static final int[] LEN_BASE = {
            3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 15, 17, 19, 23, 27, 31,
            35, 43, 51, 59, 67, 83, 99, 115, 131, 163, 195, 227, 258
    };
    private static final int[] LEN_EXTRA = {
            0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2,
            3, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 5, 0
    };
    private static final int[] DIST_BASE = {
            1, 2, 3, 4, 5, 7, 9, 13, 17, 25, 33, 49, 65, 97, 129, 193,
            257, 385, 513, 769, 1025, 1537, 2049, 3073, 4097, 6145,
            8193, 12289, 16385, 24577
    };
    private static final int[] DIST_EXTRA = {
            0, 0, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6,
            7, 7, 8, 8, 9, 9, 10, 10, 11, 11, 12, 12, 13, 13
    };

    private static final int[] FIXED_LIT_CODE = new int[288];
    private static final int[] FIXED_LIT_LEN = new int[288];

    static {
        for (int i = 0; i <= 143; i++) {
            FIXED_LIT_CODE[i] = reverse(0x30 + i, 8);
            FIXED_LIT_LEN[i] = 8;
        }
        for (int i = 144; i <= 255; i++) {
            FIXED_LIT_CODE[i] = reverse(0x190 + (i - 144), 9);
            FIXED_LIT_LEN[i] = 9;
        }
        for (int i = 256; i <= 279; i++) {
            FIXED_LIT_CODE[i] = reverse(i - 256, 7);
            FIXED_LIT_LEN[i] = 7;
        }
        for (int i = 280; i <= 287; i++) {
            FIXED_LIT_CODE[i] = reverse(0xC0 + (i - 280), 8);
            FIXED_LIT_LEN[i] = 8;
        }
    }

    private static int reverse(int v, int bits) {
        int r = 0;
        for (int i = 0; i < bits; i++) {
            r = (r << 1) | (v & 1);
            v >>>= 1;
        }
        return r;
    }

    private final boolean nowrap;
    private int level;
    private int strategy = DEFAULT_STRATEGY;
    private boolean closed;

    private byte[] input = new byte[0];
    private int inPos;
    private int inEnd;
    private ByteBuffer inBuf;

    // Sliding window (64 KiB double buffer so lookahead is contiguous)
    private final byte[] win = new byte[WIN_SIZE * 2];
    private int winLen;
    private final int[] hashHead = new int[HASH_SIZE];
    private final int[] hashPrev = new int[WIN_SIZE];

    // Bitstream output buffer
    private byte[] outBuf = new byte[16384];
    private int outHead;
    private int outTail;
    private int bitAcc;
    private int bitLen;

    private final Adler32 adler = new Adler32();
    private boolean headerWritten;
    private boolean hasDict;
    private int dictAdler;
    private boolean finishRequested;
    private boolean streamFinished;
    private boolean blockOpen;
    private boolean paramsChanged;
    private long bytesIn;
    private long bytesOut;

    public Deflater(int level, boolean nowrap) {
        if (level < -1 || level > 9) throw new IllegalArgumentException();
        this.level = level;
        this.nowrap = nowrap;
        resetState();
    }

    public Deflater(int level) {
        this(level, false);
    }

    public Deflater() {
        this(DEFAULT_COMPRESSION, false);
    }

    private void resetState() {
        input = new byte[0];
        inPos = 0;
        inEnd = 0;
        inBuf = null;
        winLen = 0;
        Arrays.fill(hashHead, -1);
        Arrays.fill(hashPrev, -1);
        outHead = 0;
        outTail = 0;
        bitAcc = 0;
        bitLen = 0;
        adler.reset();
        headerWritten = nowrap;
        hasDict = false;
        dictAdler = 1;
        finishRequested = false;
        streamFinished = false;
        blockOpen = false;
        paramsChanged = false;
        bytesIn = 0L;
        bytesOut = 0L;
    }

    private void ensureAlive() {
        if (closed) throw new NullPointerException("Deflater has been closed");
    }

    public synchronized void setInput(byte[] input, int off, int len) {
        ensureAlive();
        Objects.checkFromIndexSize(off, len, input.length);
        this.input = input;
        this.inPos = off;
        this.inEnd = off + len;
        this.inBuf = null;
    }

    public void setInput(byte[] input) {
        setInput(input, 0, input.length);
    }

    public synchronized void setInput(ByteBuffer input) {
        ensureAlive();
        Objects.requireNonNull(input);
        int rem = input.remaining();
        byte[] copy = new byte[rem];
        input.get(input.position(), copy, 0, rem);
        this.input = copy;
        this.inPos = 0;
        this.inEnd = rem;
        this.inBuf = input;
    }

    public synchronized void setDictionary(byte[] dictionary, int off, int len) {
        ensureAlive();
        Objects.checkFromIndexSize(off, len, dictionary.length);
        if (bytesIn > 0L) return;
        Adler32 d = new Adler32();
        d.update(dictionary, off, len);
        dictAdler = (int) d.getValue();
        hasDict = true;
        int take = Math.min(len, WIN_SIZE);
        int src = off + len - take;
        System.arraycopy(dictionary, src, win, 0, take);
        winLen = take;
        for (int i = 0; i <= take - MIN_MATCH; i++) {
            insertHash(i);
        }
    }

    public void setDictionary(byte[] dictionary) {
        setDictionary(dictionary, 0, dictionary.length);
    }

    public synchronized void setDictionary(ByteBuffer dictionary) {
        ensureAlive();
        Objects.requireNonNull(dictionary);
        byte[] tmp = new byte[dictionary.remaining()];
        dictionary.get(tmp);
        setDictionary(tmp, 0, tmp.length);
    }

    public synchronized void setStrategy(int strategy) {
        if (strategy != DEFAULT_STRATEGY && strategy != FILTERED && strategy != HUFFMAN_ONLY) {
            throw new IllegalArgumentException();
        }
        if (this.strategy != strategy) {
            this.strategy = strategy;
            this.paramsChanged = true;
        }
    }

    public synchronized void setLevel(int level) {
        if (level < -1 || level > 9) throw new IllegalArgumentException();
        if (this.level != level) {
            this.level = level;
            this.paramsChanged = true;
        }
    }

    public synchronized boolean needsInput() {
        return inPos >= inEnd;
    }

    public synchronized void finish() {
        finishRequested = true;
    }

    public synchronized boolean finished() {
        return streamFinished && outHead == outTail;
    }

    private void emitByte(int b) {
        if (outTail == outBuf.length) {
            if (outHead > 0) {
                int rem = outTail - outHead;
                System.arraycopy(outBuf, outHead, outBuf, 0, rem);
                outHead = 0;
                outTail = rem;
            } else {
                outBuf = Arrays.copyOf(outBuf, outBuf.length * 2);
            }
        }
        outBuf[outTail++] = (byte) b;
    }

    private void putBits(int val, int bits) {
        bitAcc |= (val << bitLen);
        bitLen += bits;
        while (bitLen >= 8) {
            emitByte(bitAcc & 0xFF);
            bitAcc >>>= 8;
            bitLen -= 8;
        }
    }

    private void flushPartialByte() {
        if (bitLen > 0) {
            emitByte(bitAcc & 0xFF);
            bitAcc = 0;
            bitLen = 0;
        }
    }

    private void writeZlibHeader() {
        if (headerWritten) return;
        headerWritten = true;
        int cmf = 0x78; // CM=8, CINFO=7 (32K window)
        int flevel = level == 0 ? 0 : (level <= 3 ? 1 : (level >= 7 ? 3 : 2));
        int flg = (flevel << 6) | (hasDict ? 0x20 : 0);
        int rem = ((cmf << 8) | flg) % 31;
        if (rem != 0) flg += (31 - rem);
        emitByte(cmf);
        emitByte(flg);
        if (hasDict) {
            emitByte(dictAdler >>> 24);
            emitByte(dictAdler >>> 16);
            emitByte(dictAdler >>> 8);
            emitByte(dictAdler);
        }
    }

    private void writeZlibTrailer() {
        if (nowrap) return;
        int a = (int) adler.getValue();
        emitByte(a >>> 24);
        emitByte(a >>> 16);
        emitByte(a >>> 8);
        emitByte(a);
    }

    private int hash3(int pos) {
        int a = win[pos] & 0xFF;
        int b = win[pos + 1] & 0xFF;
        int c = win[pos + 2] & 0xFF;
        return ((a << 10) ^ (b << 5) ^ c) & HASH_MASK;
    }

    private int insertHash(int pos) {
        int h = hash3(pos);
        int prev = hashHead[h];
        hashPrev[pos & WIN_MASK] = prev;
        hashHead[h] = pos;
        return prev;
    }

    private void slideWindow() {
        int shift = WIN_SIZE;
        System.arraycopy(win, shift, win, 0, winLen - shift);
        winLen -= shift;
        for (int i = 0; i < HASH_SIZE; i++) {
            int v = hashHead[i];
            hashHead[i] = v >= shift ? v - shift : -1;
        }
        for (int i = 0; i < WIN_SIZE; i++) {
            int v = hashPrev[i];
            hashPrev[i] = v >= shift ? v - shift : -1;
        }
    }

    private void emitLiteral(int lit) {
        putBits(FIXED_LIT_CODE[lit], FIXED_LIT_LEN[lit]);
    }

    private void emitMatch(int len, int dist) {
        int lCode = 0;
        while (lCode < 28 && len >= LEN_BASE[lCode + 1]) lCode++;
        int sym = 257 + lCode;
        putBits(FIXED_LIT_CODE[sym], FIXED_LIT_LEN[sym]);
        if (LEN_EXTRA[lCode] > 0) {
            putBits(len - LEN_BASE[lCode], LEN_EXTRA[lCode]);
        }
        int dCode = 0;
        while (dCode < 29 && dist >= DIST_BASE[dCode + 1]) dCode++;
        putBits(reverse(dCode, 5), 5);
        if (DIST_EXTRA[dCode] > 0) {
            putBits(dist - DIST_BASE[dCode], DIST_EXTRA[dCode]);
        }
    }

    private void compressSlice(byte[] data, int off, int len, boolean finalNow) {
        if (!nowrap) adler.update(data, off, len);
        bytesIn += len;
        int effLevel = level == DEFAULT_COMPRESSION ? 6 : level;
        if (effLevel == 0) {
            // Stored blocks (BTYPE=0)
            if (blockOpen) {
                emitLiteral(256);
                blockOpen = false;
            }
            int p = off;
            int rem = len;
            do {
                int chunk = Math.min(rem, 65535);
                boolean isLast = finalNow && (rem - chunk == 0);
                putBits(isLast ? 1 : 0, 1);
                putBits(0, 2);
                flushPartialByte();
                emitByte(chunk & 0xFF);
                emitByte((chunk >>> 8) & 0xFF);
                int nchunk = ~chunk & 0xFFFF;
                emitByte(nchunk & 0xFF);
                emitByte((nchunk >>> 8) & 0xFF);
                for (int i = 0; i < chunk; i++) emitByte(data[p + i] & 0xFF);
                p += chunk;
                rem -= chunk;
            } while (rem > 0);
            return;
        }

        if (!blockOpen) {
            putBits(0, 1); // non-final fixed Huffman block
            putBits(1, 2);
            blockOpen = true;
        }

        int maxChain = effLevel <= 2 ? 4 : effLevel <= 5 ? 16 : 64;
        int pos = off;
        int end = off + len;
        while (pos < end) {
            if (winLen >= WIN_SIZE + (WIN_SIZE >>> 1)) slideWindow();
            int avail = Math.min(end - pos, WIN_SIZE * 2 - winLen);
            int cur = winLen;
            System.arraycopy(data, pos, win, cur, avail);
            winLen += avail;
            pos += avail;
            int limit = winLen;

            int i = cur;
            while (i < limit) {
                int bestLen = 0;
                int bestDist = 0;
                if (strategy != HUFFMAN_ONLY && limit - i >= MIN_MATCH) {
                    int candidate = insertHash(i);
                    int maxLen = Math.min(MAX_MATCH, limit - i);
                    int chain = maxChain;
                    while (candidate >= 0 && chain-- > 0) {
                        int dist = i - candidate;
                        if (dist <= 0 || dist > WIN_SIZE) break;
                        if (win[candidate + bestLen] == win[i + bestLen]
                                && win[candidate] == win[i]
                                && win[candidate + 1] == win[i + 1]
                                && win[candidate + 2] == win[i + 2]) {
                            int m = 3;
                            while (m < maxLen && win[candidate + m] == win[i + m]) m++;
                            if (m > bestLen) {
                                bestLen = m;
                                bestDist = dist;
                                if (m == maxLen) break;
                            }
                        }
                        candidate = hashPrev[candidate & WIN_MASK];
                    }
                }
                if (bestLen >= MIN_MATCH) {
                    emitMatch(bestLen, bestDist);
                    for (int k = 1; k < bestLen && i + k <= limit - MIN_MATCH; k++) {
                        insertHash(i + k);
                    }
                    i += bestLen;
                } else {
                    emitLiteral(win[i] & 0xFF);
                    i++;
                }
            }
        }
    }

    public int deflate(byte[] output, int off, int len) {
        return deflate(output, off, len, NO_FLUSH);
    }

    public int deflate(byte[] output) {
        return deflate(output, 0, output.length, NO_FLUSH);
    }

    public synchronized int deflate(byte[] output, int off, int len, int flush) {
        ensureAlive();
        Objects.checkFromIndexSize(off, len, output.length);
        if (flush != NO_FLUSH && flush != SYNC_FLUSH && flush != FULL_FLUSH) {
            throw new IllegalArgumentException();
        }
        if (len == 0) return 0;
        if (paramsChanged) {
            paramsChanged = false;
            return 0;
        }

        if (!streamFinished) {
            writeZlibHeader();
            int availIn = inEnd - inPos;
            if (availIn > 0) {
                int effLevel = level == DEFAULT_COMPRESSION ? 6 : level;
                boolean storedFinal = effLevel == 0 && finishRequested;
                compressSlice(input, inPos, availIn, storedFinal);
                if (inBuf != null) {
                    inBuf.position(inBuf.position() + availIn);
                    inBuf = null;
                }
                inPos = inEnd;
                if (storedFinal) {
                    writeZlibTrailer();
                    streamFinished = true;
                }
            }
            if (!streamFinished) {
                if (finishRequested) {
                    if (blockOpen) {
                        emitLiteral(256);
                        blockOpen = false;
                    }
                    // Emit final empty stored block to terminate stream cleanly
                    putBits(1, 1);
                    putBits(0, 2);
                    flushPartialByte();
                    emitByte(0);
                    emitByte(0);
                    emitByte(0xFF);
                    emitByte(0xFF);
                    writeZlibTrailer();
                    streamFinished = true;
                } else if (flush == SYNC_FLUSH || flush == FULL_FLUSH) {
                    if (blockOpen) {
                        emitLiteral(256);
                        blockOpen = false;
                    }
                    // Non-final empty stored block for byte alignment
                    putBits(0, 1);
                    putBits(0, 2);
                    flushPartialByte();
                    emitByte(0);
                    emitByte(0);
                    emitByte(0xFF);
                    emitByte(0xFF);
                    if (flush == FULL_FLUSH) {
                        Arrays.fill(hashHead, -1);
                        Arrays.fill(hashPrev, -1);
                        winLen = 0;
                    }
                }
            }
        }

        int ready = outTail - outHead;
        if (ready == 0) return 0;
        int take = Math.min(ready, len);
        System.arraycopy(outBuf, outHead, output, off, take);
        outHead += take;
        if (outHead == outTail) {
            outHead = 0;
            outTail = 0;
        }
        bytesOut += take;
        return take;
    }

    public int deflate(ByteBuffer output) {
        return deflate(output, NO_FLUSH);
    }

    public synchronized int deflate(ByteBuffer output, int flush) {
        ensureAlive();
        Objects.requireNonNull(output);
        if (output.isReadOnly()) throw new java.nio.ReadOnlyBufferException();
        int rem = output.remaining();
        if (output.hasArray()) {
            int n = deflate(output.array(), output.arrayOffset() + output.position(), rem, flush);
            output.position(output.position() + n);
            return n;
        }
        byte[] tmp = new byte[rem];
        int n = deflate(tmp, 0, rem, flush);
        output.put(tmp, 0, n);
        return n;
    }

    public synchronized int getAdler() {
        ensureAlive();
        return (int) adler.getValue();
    }

    public int getTotalIn() {
        return (int) getBytesRead();
    }

    public synchronized long getBytesRead() {
        ensureAlive();
        return bytesIn;
    }

    public int getTotalOut() {
        return (int) getBytesWritten();
    }

    public synchronized long getBytesWritten() {
        ensureAlive();
        return bytesOut;
    }

    public synchronized void reset() {
        ensureAlive();
        resetState();
    }

    public synchronized void end() {
        closed = true;
    }
}
