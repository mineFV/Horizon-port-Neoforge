package java.nio.charset;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * The model of java.nio.charset.Charset: supports UTF-8, ISO-8859-1, US-ASCII, UTF-16, UTF-16BE,
 * and UTF-16LE with name/alias resolution, CharsetEncoder/CharsetDecoder, and String helpers.
 */
public abstract class Charset implements Comparable<Charset> {
    private final String name;
    private final Set<String> aliasSet;

    protected Charset(String canonicalName, String[] aliases) {
        checkName(canonicalName);
        this.name = canonicalName;
        if (aliases == null || aliases.length == 0) {
            this.aliasSet = Collections.emptySet();
        } else {
            HashSet<String> s = new HashSet<>();
            for (String a : aliases) {
                checkName(a);
                s.add(a);
            }
            this.aliasSet = Collections.unmodifiableSet(s);
        }
    }

    private static void checkName(String s) {
        int n = s.length();
        if (n == 0) throw new IllegalCharsetNameException(s);
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            boolean ok = (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || (i > 0 && (c == '-' || c == '.' || c == ':' || c == '_' || c == '+'));
            if (!ok) throw new IllegalCharsetNameException(s);
        }
    }

    private static Charset lookup(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        for (Charset cs : StandardCharsets.ALL) {
            if (cs.name.toLowerCase(Locale.ROOT).equals(key)) return cs;
            for (String alias : cs.aliasSet) {
                if (alias.toLowerCase(Locale.ROOT).equals(key)) return cs;
            }
        }
        return null;
    }

    public static boolean isSupported(String charsetName) {
        if (charsetName == null) throw new IllegalArgumentException("Null charset name");
        checkName(charsetName);
        return lookup(charsetName) != null;
    }

    public static Charset forName(String charsetName) {
        if (charsetName == null) throw new IllegalArgumentException("Null charset name");
        checkName(charsetName);
        Charset cs = lookup(charsetName);
        if (cs == null) throw new UnsupportedCharsetException(charsetName);
        return cs;
    }

    public static Charset forName(String charsetName, Charset fallback) {
        if (charsetName == null) throw new IllegalArgumentException("Null charset name");
        try {
            checkName(charsetName);
        } catch (IllegalCharsetNameException e) {
            return fallback;
        }
        Charset cs = lookup(charsetName);
        return cs != null ? cs : fallback;
    }

    public static SortedMap<String, Charset> availableCharsets() {
        TreeMap<String, Charset> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Charset cs : StandardCharsets.ALL) map.put(cs.name(), cs);
        return Collections.unmodifiableSortedMap(map);
    }

    public static Charset defaultCharset() {
        return StandardCharsets.UTF_8;
    }

    public final String name() {
        return name;
    }

    public final Set<String> aliases() {
        return aliasSet;
    }

    public String displayName() {
        return name;
    }

    public String displayName(Locale locale) {
        return name;
    }

    public final boolean isRegistered() {
        return !name.startsWith("X-") && !name.startsWith("x-");
    }

    public abstract boolean contains(Charset cs);

    public abstract CharsetDecoder newDecoder();

    public abstract CharsetEncoder newEncoder();

    public boolean canEncode() {
        return true;
    }

    public final CharBuffer decode(ByteBuffer bb) {
        try {
            return newDecoder()
                    .onMalformedInput(CodingErrorAction.REPLACE)
                    .onUnmappableCharacter(CodingErrorAction.REPLACE)
                    .decode(bb);
        } catch (CharacterCodingException impossible) {
            throw new Error(impossible);
        }
    }

    public final ByteBuffer encode(CharBuffer cb) {
        try {
            return newEncoder()
                    .onMalformedInput(CodingErrorAction.REPLACE)
                    .onUnmappableCharacter(CodingErrorAction.REPLACE)
                    .encode(cb);
        } catch (CharacterCodingException impossible) {
            throw new Error(impossible);
        }
    }

    public final ByteBuffer encode(String str) {
        return encode(CharBuffer.wrap(str));
    }

    @Override
    public final String toString() {
        return name;
    }

    @Override
    public final int compareTo(Charset that) {
        String a = name(), b = that.name();
        for (int i = 0, n = Math.min(a.length(), b.length()); i < n; i++) {
            char x = lower(a.charAt(i)), y = lower(b.charAt(i));
            if (x != y) return x - y;
        }
        return a.length() - b.length();
    }

    private static char lower(char c) {
        return c >= 'A' && c <= 'Z' ? (char) (c + 32) : c;
    }

    @Override
    public final int hashCode() {
        return name().hashCode();
    }

    @Override
    public final boolean equals(Object ob) {
        if (this == ob) return true;
        if (!(ob instanceof Charset that)) return false;
        return name.equals(that.name);
    }

    /** Fast path for String.getBytes(Charset). Not part of the JDK API. */
    public final byte[] jEncode(char[] units) {
        if (this instanceof StandardCharsets.Builtin b) {
            return b.encodeChars(units);
        }
        ByteBuffer bb = encode(CharBuffer.wrap(units));
        byte[] out = new byte[bb.remaining()];
        bb.get(out);
        return out;
    }

    /** Fast path for String(byte[], int, int, Charset). Not part of the JDK API. */
    public final char[] jDecode(byte[] bytes, int offset, int length) {
        if (offset < 0 || length < 0 || offset > bytes.length - length) {
            throw new StringIndexOutOfBoundsException("Range [".concat(Integer.toString(offset)).concat(", ")
                    .concat(Integer.toString(offset)).concat(" + ").concat(Integer.toString(length))
                    .concat(") out of bounds for length ").concat(Integer.toString(bytes.length)));
        }
        if (this instanceof StandardCharsets.Builtin b) {
            return b.decodeBytes(bytes, offset, length);
        }
        CharBuffer cb = decode(ByteBuffer.wrap(bytes, offset, length));
        char[] out = new char[cb.remaining()];
        cb.get(out);
        return out;
    }
}
