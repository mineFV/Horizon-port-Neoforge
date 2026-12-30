package java.util.zip;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Objects;

/**
 * The model of java.util.zip.Inflater: clean-room RFC 1950 (ZLIB) and RFC 1951 (DEFLATE)
 * incremental decompressor using flat two-level Huffman lookup tables and a 32 KiB ring window.
 */
public class Inflater {
    private static final int WINDOW_SIZE = 32768;
    private static final int WINDOW_MASK = WINDOW_SIZE - 1;
    private static final int PRIMARY_BITS = 9;
    private static final int PRIMARY_MASK = (1 << PRIMARY_BITS) - 1;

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
    private static final int[] CL_ORDER = {
            16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15
    };

    /** Two-level canonical Huffman lookup table (up to 15-bit codes). */
    private static final class DecodeTable {
        final int rootBits;
        final int rootMask;
        /** Positive entry: (symbol << 5) | bitLength. Negative entry: ~((subOffset << 4) | subBits). */
        final int[] table;

        DecodeTable(int rootBits, int[] table) {
            this.rootBits = rootBits;
            this.rootMask = (1 << rootBits) - 1;
            this.table = table;
        }

        static DecodeTable build(int[] lengths, int count, int maxRoot) throws DataFormatException {
            int[] blCount = new int[16];
            int maxLen = 0;
            for (int i = 0; i < count; i++) {
                int len = lengths[i];
                if (len < 0 || len > 15) throw new DataFormatException("invalid code length");
                if (len > 0) {
                    blCount[len]++;
                    if (len > maxLen) maxLen = len;
                }
            }
            if (maxLen == 0) {
                int[] empty = new int[2];
                return new DecodeTable(1, empty);
            }
            int[] nextCode = new int[16];
            int code = 0;
            for (int bits = 1; bits <= 15; bits++) {
                code = (code + blCount[bits - 1]) << 1;
                nextCode[bits] = code;
            }
            int check = code + blCount[15];
            if (check > (1 << 15)) throw new DataFormatException("oversubscribed Huffman tree");

            int rBits = Math.min(maxRoot, maxLen);
            int rSize = 1 << rBits;
            // Count needed sub-tables for codes longer than rBits
            int[] subMax = new int[rSize];
            int[] symCode = new int[count];
            for (int sym = 0; sym < count; sym++) {
                int len = lengths[sym];
                if (len == 0) continue;
                int c = nextCode[len]++;
                int rev = reverseBits(c, len);
                symCode[sym] = rev;
                if (len > rBits) {
                    int prefix = rev & (rSize - 1);
                    int extra = len - rBits;
                    if (extra > subMax[prefix]) subMax[prefix] = extra;
                }
            }
            int totalSize = rSize;
            int[] subOff = new int[rSize];
            for (int i = 0; i < rSize; i++) {
                if (subMax[i] > 0) {
                    subOff[i] = totalSize;
                    totalSize += (1 << subMax[i]);
                }
            }
            int[] tab = new int[totalSize];
            for (int i = 0; i < rSize; i++) {
                if (subMax[i] > 0) {
                    tab[i] = ~((subOff[i] << 4) | subMax[i]);
                }
            }
            for (int sym = 0; sym < count; sym++) {
                int len = lengths[sym];
                if (len == 0) continue;
                int rev = symCode[sym];
                if (len <= rBits) {
                    int entry = (sym << 5) | len;
                    int step = 1 << len;
                    for (int idx = rev; idx < rSize; idx += step) tab[idx] = entry;
                } else {
                    int prefix = rev & (rSize - 1);
                    int subLen = len - rBits;
                    int subBits = subMax[prefix];
                    int base = subOff[prefix];
                    int entry = (sym << 5) | subLen;
                    int suffix = rev >>> rBits;
                    int step = 1 << subLen;
                    int limit = 1 << subBits;
                    for (int idx = suffix; idx < limit; idx += step) tab[base + idx] = entry;
                }
            }
            return new DecodeTable(rBits, tab);
        }

        private static int reverseBits(int v, int bits) {
            int r = 0;
            for (int i = 0; i < bits; i++) {
                r = (r << 1) | (v & 1);
                v >>>= 1;
            }
            return r;
        }
    }

    private static final DecodeTable FIXED_LIT = buildFixedLit();
    private static final DecodeTable FIXED_DIST = buildFixedDist();

    private static DecodeTable buildFixedLit() {
        int[] len = new int[288];
        Arrays.fill(len, 0, 144, 8);
        Arrays.fill(len, 144, 256, 9);
        Arrays.fill(len, 256, 280, 7);
        Arrays.fill(len, 280, 288, 8);
        try {
            return DecodeTable.build(len, 288, PRIMARY_BITS);
        } catch (DataFormatException e) {
            throw new AssertionError(e);
        }
    }

    private static DecodeTable buildFixedDist() {
        int[] len = new int[32];
        Arrays.fill(len, 5);
        try {
            return DecodeTable.build(len, 32, 5);
        } catch (DataFormatException e) {
            throw new AssertionError(e);
        }
    }

    // State machine phases
    private static final int ST_ZLIB_HEADER = 0;
    private static final int ST_DICT_ID = 1;
    private static final int ST_NEED_DICT = 2;
    private static final int ST_BLOCK_HEADER = 3;
    private static final int ST_STORED_LEN = 4;
    private static final int ST_STORED_COPY = 5;
    private static final int ST_DYN_COUNTS = 6;
    private static final int ST_DYN_CL_LENS = 7;
    private static final int ST_DYN_TREE_LENS = 8;
    private static final int ST_HUFF_LIT = 9;
    private static final int ST_HUFF_LEN_EXTRA = 10;
    private static final int ST_HUFF_DIST = 11;
    private static final int ST_HUFF_DIST_EXTRA = 12;
    private static final int ST_COPY_MATCH = 13;
    private static final int ST_ZLIB_TRAILER = 14;
    private static final int ST_DONE = 15;

    private final boolean nowrap;
    private boolean closed;

    private byte[] input = new byte[0];
    private int inPos;
    private int inEnd;
    private ByteBuffer inBuf;

    private int bitBuf;
    private int bitCount;

    private final byte[] window = new byte[WINDOW_SIZE];
    private int winPos;
    private final Adler32 adler = new Adler32();

    private int state;
    private boolean finalBlock;
    private int storedRem;
    private int dynHlit, dynHdist, dynHclen, dynIdx;
    private final int[] clLens = new int[19];
    private final int[] combinedLens = new int[288 + 32];
    private DecodeTable clTable;
    private DecodeTable litTable;
    private DecodeTable distTable;
    private int pendingSym;
    private int matchLen;
    private int matchDist;
    private int dictAdler;
    private long bytesIn;
    private long bytesOut;

    public Inflater(boolean nowrap) {
        this.nowrap = nowrap;
        resetState();
    }

    public Inflater() {
        this(false);
    }

    private void resetState() {
        input = new byte[0];
        inPos = 0;
        inEnd = 0;
        inBuf = null;
        bitBuf = 0;
        bitCount = 0;
        winPos = 0;
        adler.reset();
        state = nowrap ? ST_BLOCK_HEADER : ST_ZLIB_HEADER;
        finalBlock = false;
        storedRem = 0;
        litTable = null;
        distTable = null;
        clTable = null;
        dictAdler = 1;
        bytesIn = 0L;
        bytesOut = 0L;
    }

    private void ensureAlive() {
        if (closed) throw new NullPointerException("Inflater has been closed");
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
        int p = input.position();
        input.get(p, copy, 0, rem);
        this.input = copy;
        this.inPos = 0;
        this.inEnd = rem;
        this.inBuf = input;
    }

    private void syncInputBuffer() {
        if (inBuf != null) {
            inBuf.position(inBuf.position() + inPos);
            if (inPos < inEnd) {
                // Keep unconsumed bytes tracked cleanly
                byte[] rest = Arrays.copyOfRange(input, inPos, inEnd);
                input = rest;
                inPos = 0;
                inEnd = rest.length;
            } else {
                inPos = 0;
                inEnd = 0;
                inBuf = null;
            }
        }
    }

    public synchronized void setDictionary(byte[] dictionary, int off, int len) {
        ensureAlive();
        Objects.checkFromIndexSize(off, len, dictionary.length);
        if (state != ST_NEED_DICT && !nowrap) return;
        if (!nowrap) {
            Adler32 check = new Adler32();
            check.update(dictionary, off, len);
            if ((int) check.getValue() != dictAdler) {
                throw new IllegalArgumentException("invalid dictionary");
            }
            state = ST_BLOCK_HEADER;
        }
        int take = Math.min(len, WINDOW_SIZE);
        int srcStart = off + len - take;
        for (int i = 0; i < take; i++) {
            window[winPos] = dictionary[srcStart + i];
            winPos = (winPos + 1) & WINDOW_MASK;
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

    public synchronized int getRemaining() {
        return inEnd - inPos;
    }

    public synchronized boolean needsInput() {
        return inEnd == inPos && state != ST_NEED_DICT && state != ST_DONE;
    }

    public synchronized boolean needsDictionary() {
        return state == ST_NEED_DICT;
    }

    public synchronized boolean finished() {
        return state == ST_DONE;
    }

    private boolean needBits(int n) {
        while (bitCount < n) {
            if (inPos >= inEnd) return false;
            bitBuf |= (input[inPos++] & 0xFF) << bitCount;
            bitCount += 8;
            bytesIn++;
        }
        return true;
    }

    private int takeBits(int n) {
        int v = bitBuf & ((1 << n) - 1);
        bitBuf >>>= n;
        bitCount -= n;
        return v;
    }

    private void alignToByte() {
        int drop = bitCount & 7;
        bitBuf >>>= drop;
        bitCount -= drop;
    }

    /** Decodes one Huffman symbol, returning -1 if more input bits are needed. */
    private int decodeSymbol(DecodeTable dt) throws DataFormatException {
        // Fill as many bits as available up to 15
        while (bitCount < 15 && inPos < inEnd) {
            bitBuf |= (input[inPos++] & 0xFF) << bitCount;
            bitCount += 8;
            bytesIn++;
        }
        if (bitCount == 0) return -1;
        int entry = dt.table[bitBuf & dt.rootMask];
        if (entry > 0) {
            int len = entry & 31;
            if (bitCount < len) return -1;
            bitBuf >>>= len;
            bitCount -= len;
            return entry >>> 5;
        }
        if (entry == 0) {
            if (bitCount < dt.rootBits) return -1;
            throw new DataFormatException("invalid Huffman code");
        }
        if (bitCount < dt.rootBits) return -1;
        int meta = ~entry;
        int subOff = meta >>> 4;
        int subBits = meta & 15;
        int subMask = (1 << subBits) - 1;
        int subEntry = dt.table[subOff + ((bitBuf >>> dt.rootBits) & subMask)];
        if (subEntry <= 0) {
            if (bitCount < dt.rootBits + subBits) return -1;
            throw new DataFormatException("invalid Huffman code");
        }
        int totalLen = dt.rootBits + (subEntry & 31);
        if (bitCount < totalLen) return -1;
        bitBuf >>>= totalLen;
        bitCount -= totalLen;
        return subEntry >>> 5;
    }

    public synchronized int inflate(byte[] output, int off, int len) throws DataFormatException {
        ensureAlive();
        Objects.checkFromIndexSize(off, len, output.length);
        int outStart = off;
        int outPos = off;
        int outEnd = off + len;

        loop:
        while (true) {
            switch (state) {
                case ST_ZLIB_HEADER -> {
                    if (!needBits(16)) break loop;
                    int cmf = takeBits(8);
                    int flg = takeBits(8);
                    if ((cmf & 0x0F) != 8) throw new DataFormatException("unknown compression method");
                    if ((cmf >>> 4) > 7) throw new DataFormatException("invalid window size");
                    if (((cmf << 8) | flg) % 31 != 0) throw new DataFormatException("incorrect header check");
                    state = (flg & 0x20) != 0 ? ST_DICT_ID : ST_BLOCK_HEADER;
                }
                case ST_DICT_ID -> {
                    if (!needBits(32)) break loop;
                    int b0 = takeBits(8), b1 = takeBits(8), b2 = takeBits(8), b3 = takeBits(8);
                    dictAdler = (b0 << 24) | (b1 << 16) | (b2 << 8) | b3;
                    state = ST_NEED_DICT;
                    break loop;
                }
                case ST_NEED_DICT, ST_DONE -> {
                    break loop;
                }
                case ST_BLOCK_HEADER -> {
                    if (!needBits(3)) break loop;
                    finalBlock = takeBits(1) != 0;
                    int btype = takeBits(2);
                    if (btype == 0) {
                        alignToByte();
                        state = ST_STORED_LEN;
                    } else if (btype == 1) {
                        litTable = FIXED_LIT;
                        distTable = FIXED_DIST;
                        state = ST_HUFF_LIT;
                    } else if (btype == 2) {
                        state = ST_DYN_COUNTS;
                    } else {
                        throw new DataFormatException("invalid block type");
                    }
                }
                case ST_STORED_LEN -> {
                    if (!needBits(32)) break loop;
                    int slen = takeBits(16);
                    int nlen = takeBits(16);
                    if ((slen ^ 0xFFFF) != nlen) throw new DataFormatException("invalid stored block lengths");
                    storedRem = slen;
                    state = storedRem == 0 ? (finalBlock ? (nowrap ? ST_DONE : ST_ZLIB_TRAILER) : ST_BLOCK_HEADER) : ST_STORED_COPY;
                }
                case ST_STORED_COPY -> {
                    if (outPos >= outEnd) break loop;
                    while (storedRem > 0 && outPos < outEnd) {
                        if (bitCount >= 8) {
                            byte v = (byte) takeBits(8);
                            output[outPos++] = v;
                            window[winPos] = v;
                            winPos = (winPos + 1) & WINDOW_MASK;
                            storedRem--;
                        } else if (inPos < inEnd) {
                            int take = Math.min(storedRem, Math.min(inEnd - inPos, outEnd - outPos));
                            for (int i = 0; i < take; i++) {
                                byte v = input[inPos++];
                                output[outPos++] = v;
                                window[winPos] = v;
                                winPos = (winPos + 1) & WINDOW_MASK;
                            }
                            bytesIn += take;
                            storedRem -= take;
                        } else {
                            break loop;
                        }
                    }
                    if (storedRem == 0) {
                        state = finalBlock ? (nowrap ? ST_DONE : ST_ZLIB_TRAILER) : ST_BLOCK_HEADER;
                    }
                }
                case ST_DYN_COUNTS -> {
                    if (!needBits(14)) break loop;
                    dynHlit = takeBits(5) + 257;
                    dynHdist = takeBits(5) + 1;
                    dynHclen = takeBits(4) + 4;
                    if (dynHlit > 286 || dynHdist > 30) {
                        throw new DataFormatException("too many length or distance symbols");
                    }
                    Arrays.fill(clLens, 0);
                    dynIdx = 0;
                    state = ST_DYN_CL_LENS;
                }
                case ST_DYN_CL_LENS -> {
                    while (dynIdx < dynHclen) {
                        if (!needBits(3)) break loop;
                        clLens[CL_ORDER[dynIdx++]] = takeBits(3);
                    }
                    clTable = DecodeTable.build(clLens, 19, 7);
                    dynIdx = 0;
                    state = ST_DYN_TREE_LENS;
                }
                case ST_DYN_TREE_LENS -> {
                    int total = dynHlit + dynHdist;
                    while (dynIdx < total) {
                        int saveBuf = bitBuf, saveCnt = bitCount, savePos = inPos;
                        long saveIn = bytesIn;
                        int sym = decodeSymbol(clTable);
                        if (sym < 0) break loop;
                        if (sym < 16) {
                            combinedLens[dynIdx++] = sym;
                        } else {
                            int extraBits = sym == 16 ? 2 : sym == 17 ? 3 : 7;
                            int baseRep = sym == 18 ? 11 : 3;
                            if (!needBits(extraBits)) {
                                bitBuf = saveBuf;
                                bitCount = saveCnt;
                                inPos = savePos;
                                bytesIn = saveIn;
                                break loop;
                            }
                            int rep = baseRep + takeBits(extraBits);
                            int fillVal;
                            if (sym == 16) {
                                if (dynIdx == 0) throw new DataFormatException("invalid bit length repeat");
                                fillVal = combinedLens[dynIdx - 1];
                            } else {
                                fillVal = 0;
                            }
                            if (dynIdx + rep > total) throw new DataFormatException("invalid bit length repeat");
                            for (int r = 0; r < rep; r++) combinedLens[dynIdx++] = fillVal;
                        }
                    }
                    if (combinedLens[256] == 0) throw new DataFormatException("missing end-of-block symbol");
                    litTable = DecodeTable.build(combinedLens, dynHlit, PRIMARY_BITS);
                    int[] distLens = Arrays.copyOfRange(combinedLens, dynHlit, dynHlit + dynHdist);
                    distTable = DecodeTable.build(distLens, dynHdist, PRIMARY_BITS);
                    state = ST_HUFF_LIT;
                }
                case ST_HUFF_LIT -> {
                    while (outPos < outEnd) {
                        int sym = decodeSymbol(litTable);
                        if (sym < 0) break loop;
                        if (sym < 256) {
                            byte v = (byte) sym;
                            output[outPos++] = v;
                            window[winPos] = v;
                            winPos = (winPos + 1) & WINDOW_MASK;
                        } else if (sym == 256) {
                            state = finalBlock ? (nowrap ? ST_DONE : ST_ZLIB_TRAILER) : ST_BLOCK_HEADER;
                            continue loop;
                        } else if (sym <= 285) {
                            pendingSym = sym - 257;
                            state = ST_HUFF_LEN_EXTRA;
                            continue loop;
                        } else {
                            throw new DataFormatException("invalid literal/length code");
                        }
                    }
                    if (outPos >= outEnd) break loop;
                }
                case ST_HUFF_LEN_EXTRA -> {
                    int extra = LEN_EXTRA[pendingSym];
                    if (extra > 0 && !needBits(extra)) break loop;
                    matchLen = LEN_BASE[pendingSym] + (extra > 0 ? takeBits(extra) : 0);
                    state = ST_HUFF_DIST;
                }
                case ST_HUFF_DIST -> {
                    int dsym = decodeSymbol(distTable);
                    if (dsym < 0) break loop;
                    if (dsym >= 30) throw new DataFormatException("invalid distance code");
                    pendingSym = dsym;
                    state = ST_HUFF_DIST_EXTRA;
                }
                case ST_HUFF_DIST_EXTRA -> {
                    int extra = DIST_EXTRA[pendingSym];
                    if (extra > 0 && !needBits(extra)) break loop;
                    matchDist = DIST_BASE[pendingSym] + (extra > 0 ? takeBits(extra) : 0);
                    state = ST_COPY_MATCH;
                }
                case ST_COPY_MATCH -> {
                    if (outPos >= outEnd) break loop;
                    int take = Math.min(matchLen, outEnd - outPos);
                    int src = (winPos - matchDist) & WINDOW_MASK;
                    for (int i = 0; i < take; i++) {
                        byte v = window[src];
                        src = (src + 1) & WINDOW_MASK;
                        output[outPos++] = v;
                        window[winPos] = v;
                        winPos = (winPos + 1) & WINDOW_MASK;
                    }
                    matchLen -= take;
                    if (matchLen == 0) state = ST_HUFF_LIT;
                }
                case ST_ZLIB_TRAILER -> {
                    alignToByte();
                    if (!needBits(32)) break loop;
                    int b0 = takeBits(8), b1 = takeBits(8), b2 = takeBits(8), b3 = takeBits(8);
                    int expected = (b0 << 24) | (b1 << 16) | (b2 << 8) | b3;
                    if (outPos > outStart) {
                        adler.update(output, outStart, outPos - outStart);
                        bytesOut += (outPos - outStart);
                        outStart = outPos;
                    }
                    if ((int) adler.getValue() != expected) {
                        throw new DataFormatException("incorrect data check");
                    }
                    state = ST_DONE;
                    break loop;
                }
            }
        }

        // Push back unused whole bytes from bitBuf when finished so getRemaining() is exact
        if (state == ST_DONE && bitCount >= 8) {
            int unused = bitCount >>> 3;
            inPos -= unused;
            bytesIn -= unused;
            bitCount &= 7;
        }

        int produced = outPos - off;
        if (outPos > outStart) {
            if (!nowrap) adler.update(output, outStart, outPos - outStart);
            bytesOut += (outPos - outStart);
        }
        syncInputBuffer();
        return produced;
    }

    public int inflate(byte[] output) throws DataFormatException {
        return inflate(output, 0, output.length);
    }

    public synchronized int inflate(ByteBuffer output) throws DataFormatException {
        ensureAlive();
        Objects.requireNonNull(output);
        if (output.isReadOnly()) throw new java.nio.ReadOnlyBufferException();
        int rem = output.remaining();
        if (output.hasArray()) {
            int n = inflate(output.array(), output.arrayOffset() + output.position(), rem);
            output.position(output.position() + n);
            return n;
        }
        byte[] tmp = new byte[rem];
        int n = inflate(tmp, 0, rem);
        output.put(tmp, 0, n);
        return n;
    }

    public synchronized int getAdler() {
        ensureAlive();
        return state == ST_NEED_DICT ? dictAdler : (int) adler.getValue();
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
