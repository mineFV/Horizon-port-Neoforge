package java.util;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.CharBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/** The model of java.util.Scanner. */
public final class Scanner implements Iterator<String>, Closeable {
    private static final Pattern DEFAULT_DELIM = Pattern.compile("\\p{javaWhitespace}+");
    private static final Pattern LINE_SEP = Pattern.compile("\\r\\n|[\\n\\r\\u2028\\u2029\\u0085]");
    private static final Pattern LINE_PAT = Pattern.compile(".*(\\r\\n|[\\n\\r\\u2028\\u2029\\u0085])|.+$");
    private static final Pattern BOOL_PAT = Pattern.compile("true|false", Pattern.CASE_INSENSITIVE);

    private final Readable source;
    private final StringBuilder buf = new StringBuilder();
    private int cursor;
    private boolean sourceExhausted;
    private boolean closed;
    private IOException lastError;
    private Pattern delimiter = DEFAULT_DELIM;
    private Locale locale = Locale.ROOT;
    private int radix = 10;
    private MatchResult lastMatch;

    public Scanner(Readable source) {
        this.source = Objects.requireNonNull(source, "source");
    }

    public Scanner(InputStream source) {
        this(new InputStreamReader(Objects.requireNonNull(source, "source"), StandardCharsets.UTF_8));
    }

    public Scanner(InputStream source, String charsetName) {
        this(new InputStreamReader(Objects.requireNonNull(source, "source"), Charset.forName(charsetName)));
    }

    public Scanner(InputStream source, Charset charset) {
        this(new InputStreamReader(Objects.requireNonNull(source, "source"), Objects.requireNonNull(charset, "charset")));
    }

    public Scanner(File source) throws FileNotFoundException {
        this(new FileInputStream(Objects.requireNonNull(source, "source")));
    }

    public Scanner(File source, String charsetName) throws FileNotFoundException {
        this(new FileInputStream(Objects.requireNonNull(source, "source")), charsetName);
    }

    public Scanner(File source, Charset charset) throws IOException {
        this(new FileInputStream(Objects.requireNonNull(source, "source")), charset);
    }

    public Scanner(Path source) throws IOException {
        this(new FileInputStream(Objects.requireNonNull(source, "source").toString()));
    }

    public Scanner(Path source, String charsetName) throws IOException {
        this(new FileInputStream(Objects.requireNonNull(source, "source").toString()), charsetName);
    }

    public Scanner(Path source, Charset charset) throws IOException {
        this(new FileInputStream(Objects.requireNonNull(source, "source").toString()), charset);
    }

    public Scanner(String source) {
        this(new StringReader(Objects.requireNonNull(source, "source")));
    }

    public Scanner(ReadableByteChannel source) {
        this(Channels.newReader(Objects.requireNonNull(source, "source"), StandardCharsets.UTF_8));
    }

    public Scanner(ReadableByteChannel source, String charsetName) {
        this(Channels.newReader(Objects.requireNonNull(source, "source"), Charset.forName(charsetName)));
    }

    public Scanner(ReadableByteChannel source, Charset charset) {
        this(Channels.newReader(Objects.requireNonNull(source, "source"), Objects.requireNonNull(charset, "charset")));
    }

    private void requireOpen() {
        if (closed) throw new IllegalStateException("Scanner closed");
    }

    private void readAllPending() {
        if (sourceExhausted) return;
        CharBuffer cb = CharBuffer.allocate(2048);
        try {
            while (true) {
                cb.clear();
                int n = source.read(cb);
                if (n < 0) {
                    sourceExhausted = true;
                    break;
                }
                if (n == 0) continue;
                cb.flip();
                buf.append(cb, 0, n);
            }
        } catch (IOException ex) {
            lastError = ex;
            sourceExhausted = true;
        }
    }

    private void ensureLoaded() {
        requireOpen();
        if (!sourceExhausted) readAllPending();
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        if (source instanceof Closeable c) {
            try {
                c.close();
            } catch (IOException ex) {
                lastError = ex;
            }
        }
    }

    public IOException ioException() { return lastError; }

    public Pattern delimiter() { return delimiter; }

    public Scanner useDelimiter(Pattern pattern) {
        this.delimiter = Objects.requireNonNull(pattern, "pattern");
        return this;
    }

    public Scanner useDelimiter(String pattern) {
        return useDelimiter(Pattern.compile(pattern));
    }

    public Locale locale() { return locale; }

    public Scanner useLocale(Locale locale) {
        this.locale = Objects.requireNonNull(locale, "locale");
        return this;
    }

    public int radix() { return radix; }

    public Scanner useRadix(int radix) {
        if (radix < Character.MIN_RADIX || radix > Character.MAX_RADIX) {
            throw new IllegalArgumentException("radix:" + radix);
        }
        this.radix = radix;
        return this;
    }

    public MatchResult match() {
        if (lastMatch == null) throw new IllegalStateException("No match result available");
        return lastMatch;
    }

    public Scanner reset() {
        delimiter = DEFAULT_DELIM;
        locale = Locale.ROOT;
        radix = 10;
        return this;
    }

    private int[] locateNextToken() {
        ensureLoaded();
        int len = buf.length();
        int pos = cursor;
        Matcher dm = delimiter.matcher(buf);
        // Skip at most one leading delimiter match
        if (pos < len) {
            dm.region(pos, len);
            if (dm.lookingAt() && dm.end() > pos) {
                pos = dm.end();
            }
        }
        if (pos >= len) return null;
        int end = len;
        dm.region(pos, len);
        if (dm.find()) {
            end = dm.start();
        }
        return new int[]{pos, end};
    }

    @Override
    public boolean hasNext() {
        return locateNextToken() != null;
    }

    @Override
    public String next() {
        int[] span = locateNextToken();
        if (span == null) throw new NoSuchElementException();
        String tok = buf.substring(span[0], span[1]);
        Matcher m = Pattern.compile(Pattern.quote(tok)).matcher(buf);
        m.region(span[0], span[1]);
        if (m.matches()) lastMatch = m.toMatchResult();
        cursor = span[1];
        return tok;
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }

    public boolean hasNext(String pattern) {
        return hasNext(Pattern.compile(pattern));
    }

    public boolean hasNext(Pattern pattern) {
        Objects.requireNonNull(pattern);
        int[] span = locateNextToken();
        if (span == null) return false;
        Matcher m = pattern.matcher(buf);
        m.region(span[0], span[1]);
        return m.matches();
    }

    public String next(String pattern) {
        return next(Pattern.compile(pattern));
    }

    public String next(Pattern pattern) {
        Objects.requireNonNull(pattern);
        int[] span = locateNextToken();
        if (span == null) throw new NoSuchElementException();
        Matcher m = pattern.matcher(buf);
        m.region(span[0], span[1]);
        if (!m.matches()) throw new InputMismatchException();
        lastMatch = m.toMatchResult();
        cursor = span[1];
        return m.group();
    }

    public boolean hasNextLine() {
        ensureLoaded();
        return cursor < buf.length();
    }

    public String nextLine() {
        ensureLoaded();
        if (cursor >= buf.length()) throw new NoSuchElementException("No line found");
        Matcher m = LINE_SEP.matcher(buf);
        m.region(cursor, buf.length());
        String line;
        int nextCursor;
        if (m.find()) {
            line = buf.substring(cursor, m.start());
            nextCursor = m.end();
        } else {
            line = buf.substring(cursor);
            nextCursor = buf.length();
        }
        Matcher lm = LINE_PAT.matcher(buf);
        lm.region(cursor, nextCursor);
        if (lm.matches()) lastMatch = lm.toMatchResult();
        cursor = nextCursor;
        return line;
    }

    public String findInLine(String pattern) {
        return findInLine(Pattern.compile(pattern));
    }

    public String findInLine(Pattern pattern) {
        ensureLoaded();
        Objects.requireNonNull(pattern);
        int lineEnd = buf.length();
        Matcher sep = LINE_SEP.matcher(buf);
        sep.region(cursor, buf.length());
        if (sep.find()) lineEnd = sep.start();
        Matcher m = pattern.matcher(buf);
        m.region(cursor, lineEnd);
        if (m.find()) {
            lastMatch = m.toMatchResult();
            cursor = m.end();
            return m.group();
        }
        return null;
    }

    public String findWithinHorizon(String pattern, int horizon) {
        return findWithinHorizon(Pattern.compile(pattern), horizon);
    }

    public String findWithinHorizon(Pattern pattern, int horizon) {
        ensureLoaded();
        Objects.requireNonNull(pattern);
        if (horizon < 0) throw new IllegalArgumentException("horizon < 0");
        int end = horizon == 0 ? buf.length() : Math.min(buf.length(), cursor + horizon);
        Matcher m = pattern.matcher(buf);
        m.region(cursor, end);
        if (m.find()) {
            lastMatch = m.toMatchResult();
            cursor = m.end();
            return m.group();
        }
        return null;
    }

    public Scanner skip(Pattern pattern) {
        ensureLoaded();
        Objects.requireNonNull(pattern);
        Matcher m = pattern.matcher(buf);
        m.region(cursor, buf.length());
        if (!m.lookingAt()) throw new NoSuchElementException();
        lastMatch = m.toMatchResult();
        cursor = m.end();
        return this;
    }

    public Scanner skip(String pattern) {
        return skip(Pattern.compile(pattern));
    }

    private String peekToken() {
        int[] span = locateNextToken();
        return span == null ? null : buf.substring(span[0], span[1]);
    }

    private String normalizeNumber(String tok, boolean allowDecimal) {
        // Strip grouping commas for English/ROOT; handle locale decimal separator
        if (locale != null && "fr".equals(locale.getLanguage()) && allowDecimal) {
            if (tok.indexOf('.') >= 0) return null;
            tok = tok.replace(',', '.');
        } else {
            tok = tok.replace(",", "");
        }
        return tok;
    }

    public boolean hasNextBoolean() { return hasNext(BOOL_PAT); }

    public boolean nextBoolean() {
        return Boolean.parseBoolean(next(BOOL_PAT));
    }

    public boolean hasNextByte() { return hasNextByte(radix); }

    public boolean hasNextByte(int radix) {
        String t = peekToken();
        if (t == null) return false;
        try {
            Byte.parseByte(normalizeNumber(t, false), radix);
            return true;
        } catch (NumberFormatException ex) { return false; }
    }

    public byte nextByte() { return nextByte(radix); }

    public byte nextByte(int radix) {
        int[] span = locateNextToken();
        if (span == null) throw new NoSuchElementException();
        String t = buf.substring(span[0], span[1]);
        try {
            byte v = Byte.parseByte(normalizeNumber(t, false), radix);
            cursor = span[1];
            return v;
        } catch (NumberFormatException ex) {
            throw new InputMismatchException(ex.getMessage());
        }
    }

    public boolean hasNextShort() { return hasNextShort(radix); }

    public boolean hasNextShort(int radix) {
        String t = peekToken();
        if (t == null) return false;
        try {
            Short.parseShort(normalizeNumber(t, false), radix);
            return true;
        } catch (NumberFormatException ex) { return false; }
    }

    public short nextShort() { return nextShort(radix); }

    public short nextShort(int radix) {
        int[] span = locateNextToken();
        if (span == null) throw new NoSuchElementException();
        String t = buf.substring(span[0], span[1]);
        try {
            short v = Short.parseShort(normalizeNumber(t, false), radix);
            cursor = span[1];
            return v;
        } catch (NumberFormatException ex) {
            throw new InputMismatchException(ex.getMessage());
        }
    }

    public boolean hasNextInt() { return hasNextInt(radix); }

    public boolean hasNextInt(int radix) {
        String t = peekToken();
        if (t == null) return false;
        try {
            Integer.parseInt(normalizeNumber(t, false), radix);
            return true;
        } catch (NumberFormatException ex) { return false; }
    }

    public int nextInt() { return nextInt(radix); }

    public int nextInt(int radix) {
        int[] span = locateNextToken();
        if (span == null) throw new NoSuchElementException();
        String t = buf.substring(span[0], span[1]);
        try {
            int v = Integer.parseInt(normalizeNumber(t, false), radix);
            cursor = span[1];
            return v;
        } catch (NumberFormatException ex) {
            throw new InputMismatchException(ex.getMessage());
        }
    }

    public boolean hasNextLong() { return hasNextLong(radix); }

    public boolean hasNextLong(int radix) {
        String t = peekToken();
        if (t == null) return false;
        try {
            Long.parseLong(normalizeNumber(t, false), radix);
            return true;
        } catch (NumberFormatException ex) { return false; }
    }

    public long nextLong() { return nextLong(radix); }

    public long nextLong(int radix) {
        int[] span = locateNextToken();
        if (span == null) throw new NoSuchElementException();
        String t = buf.substring(span[0], span[1]);
        try {
            long v = Long.parseLong(normalizeNumber(t, false), radix);
            cursor = span[1];
            return v;
        } catch (NumberFormatException ex) {
            throw new InputMismatchException(ex.getMessage());
        }
    }

    public boolean hasNextFloat() {
        String t = peekToken();
        if (t == null) return false;
        String norm = normalizeNumber(t, true);
        if (norm == null) return false;
        try {
            Float.parseFloat(norm);
            return true;
        } catch (NumberFormatException ex) { return false; }
    }

    public float nextFloat() {
        int[] span = locateNextToken();
        if (span == null) throw new NoSuchElementException();
        String norm = normalizeNumber(buf.substring(span[0], span[1]), true);
        if (norm == null) throw new InputMismatchException();
        try {
            float v = Float.parseFloat(norm);
            cursor = span[1];
            return v;
        } catch (NumberFormatException ex) {
            throw new InputMismatchException(ex.getMessage());
        }
    }

    public boolean hasNextDouble() {
        String t = peekToken();
        if (t == null) return false;
        String norm = normalizeNumber(t, true);
        if (norm == null) return false;
        try {
            Double.parseDouble(norm);
            return true;
        } catch (NumberFormatException ex) { return false; }
    }

    public double nextDouble() {
        int[] span = locateNextToken();
        if (span == null) throw new NoSuchElementException();
        String norm = normalizeNumber(buf.substring(span[0], span[1]), true);
        if (norm == null) throw new InputMismatchException();
        try {
            double v = Double.parseDouble(norm);
            cursor = span[1];
            return v;
        } catch (NumberFormatException ex) {
            throw new InputMismatchException(ex.getMessage());
        }
    }

    public boolean hasNextBigInteger() { return hasNextBigInteger(radix); }

    public boolean hasNextBigInteger(int radix) {
        String t = peekToken();
        if (t == null) return false;
        try {
            new BigInteger(normalizeNumber(t, false), radix);
            return true;
        } catch (NumberFormatException ex) { return false; }
    }

    public BigInteger nextBigInteger() { return nextBigInteger(radix); }

    public BigInteger nextBigInteger(int radix) {
        int[] span = locateNextToken();
        if (span == null) throw new NoSuchElementException();
        try {
            BigInteger v = new BigInteger(normalizeNumber(buf.substring(span[0], span[1]), false), radix);
            cursor = span[1];
            return v;
        } catch (NumberFormatException ex) {
            throw new InputMismatchException(ex.getMessage());
        }
    }

    public boolean hasNextBigDecimal() {
        String t = peekToken();
        if (t == null) return false;
        String norm = normalizeNumber(t, true);
        if (norm == null) return false;
        try {
            new BigDecimal(norm);
            return true;
        } catch (NumberFormatException ex) { return false; }
    }

    public BigDecimal nextBigDecimal() {
        int[] span = locateNextToken();
        if (span == null) throw new NoSuchElementException();
        String norm = normalizeNumber(buf.substring(span[0], span[1]), true);
        if (norm == null) throw new InputMismatchException();
        try {
            BigDecimal v = new BigDecimal(norm);
            cursor = span[1];
            return v;
        } catch (NumberFormatException ex) {
            throw new InputMismatchException(ex.getMessage());
        }
    }

    public Stream<String> tokens() {
        requireOpen();
        return StreamSupport.stream(Spliterators.spliteratorUnknownSize(this, Spliterator.ORDERED | Spliterator.NONNULL), false);
    }

    public Stream<MatchResult> findAll(Pattern pattern) {
        Objects.requireNonNull(pattern);
        requireOpen();
        Iterator<MatchResult> it = new Iterator<>() {
            private MatchResult pending;
            private boolean computed;

            @Override
            public boolean hasNext() {
                if (!computed) {
                    String found = findWithinHorizon(pattern, 0);
                    pending = found != null ? match() : null;
                    computed = true;
                }
                return pending != null;
            }

            @Override
            public MatchResult next() {
                if (!hasNext()) throw new NoSuchElementException();
                computed = false;
                return pending;
            }
        };
        return StreamSupport.stream(Spliterators.spliteratorUnknownSize(it, Spliterator.ORDERED | Spliterator.NONNULL), false);
    }

    public Stream<MatchResult> findAll(String patString) {
        return findAll(Pattern.compile(patString));
    }

    @Override
    public String toString() {
        return "java.util.Scanner[delimiters=" + delimiter + "][position=" + cursor + "][closed=" + closed + "]";
    }
}
