package java.nio.charset;

/** The model of java.nio.charset.CoderResult. */
public class CoderResult {
    private static final int KIND_UNDERFLOW = 0;
    private static final int KIND_OVERFLOW = 1;
    private static final int KIND_MALFORMED = 2;
    private static final int KIND_UNMAPPABLE = 3;

    public static final CoderResult UNDERFLOW = new CoderResult(KIND_UNDERFLOW, 0);
    public static final CoderResult OVERFLOW = new CoderResult(KIND_OVERFLOW, 0);

    private static final CoderResult[] MALFORMED_CACHE = {
            null,
            new CoderResult(KIND_MALFORMED, 1),
            new CoderResult(KIND_MALFORMED, 2),
            new CoderResult(KIND_MALFORMED, 3),
            new CoderResult(KIND_MALFORMED, 4)
    };
    private static final CoderResult[] UNMAPPABLE_CACHE = {
            null,
            new CoderResult(KIND_UNMAPPABLE, 1),
            new CoderResult(KIND_UNMAPPABLE, 2)
    };

    private final int kind;
    private final int len;

    private CoderResult(int kind, int len) {
        this.kind = kind;
        this.len = len;
    }

    public static CoderResult malformedForLength(int length) {
        if (length <= 0) throw new IllegalArgumentException("Non-positive length");
        return length < MALFORMED_CACHE.length ? MALFORMED_CACHE[length] : new CoderResult(KIND_MALFORMED, length);
    }

    public static CoderResult unmappableForLength(int length) {
        if (length <= 0) throw new IllegalArgumentException("Non-positive length");
        return length < UNMAPPABLE_CACHE.length ? UNMAPPABLE_CACHE[length] : new CoderResult(KIND_UNMAPPABLE, length);
    }

    public boolean isUnderflow() {
        return kind == KIND_UNDERFLOW;
    }

    public boolean isOverflow() {
        return kind == KIND_OVERFLOW;
    }

    public boolean isError() {
        return kind >= KIND_MALFORMED;
    }

    public boolean isMalformed() {
        return kind == KIND_MALFORMED;
    }

    public boolean isUnmappable() {
        return kind == KIND_UNMAPPABLE;
    }

    public int length() {
        if (!isError()) throw new UnsupportedOperationException();
        return len;
    }

    public void throwException() throws CharacterCodingException {
        switch (kind) {
            case KIND_UNDERFLOW -> throw new java.nio.BufferUnderflowException();
            case KIND_OVERFLOW -> throw new java.nio.BufferOverflowException();
            case KIND_MALFORMED -> throw new MalformedInputException(len);
            case KIND_UNMAPPABLE -> throw new UnmappableCharacterException(len);
            default -> throw new AssertionError();
        }
    }

    @Override
    public String toString() {
        return switch (kind) {
            case KIND_UNDERFLOW -> "UNDERFLOW";
            case KIND_OVERFLOW -> "OVERFLOW";
            case KIND_MALFORMED -> "MALFORMED[".concat(Integer.toString(len)).concat("]");
            case KIND_UNMAPPABLE -> "UNMAPPABLE[".concat(Integer.toString(len)).concat("]");
            default -> "";
        };
    }
}
