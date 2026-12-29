package java.util.regex;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Compiled regular expression (Java SE 21 API), backed by a flat bytecode {@link RegexProgram}.
 */
public final class Pattern implements Serializable {
    private static final long serialVersionUID = 5073258162644648461L;

    public static final int UNIX_LINES = 0x01;
    public static final int CASE_INSENSITIVE = 0x02;
    public static final int COMMENTS = 0x04;
    public static final int MULTILINE = 0x08;
    public static final int LITERAL = 0x10;
    public static final int DOTALL = 0x20;
    public static final int UNICODE_CASE = 0x40;
    public static final int CANON_EQ = 0x80;
    public static final int UNICODE_CHARACTER_CLASS = 0x100;

    private final String source;
    private final int effectiveFlags;
    final transient RegexProgram program;

    private Pattern(String regex, int requestedFlags) {
        this.source = regex;
        this.program = RegexCompiler.compile(regex, requestedFlags);
        this.effectiveFlags = this.program.finalFlags;
    }

    public static Pattern compile(String regex) {
        return new Pattern(regex, 0);
    }

    public static Pattern compile(String regex, int flags) {
        return new Pattern(regex, flags);
    }

    public String pattern() {
        return source;
    }

    @Override
    public String toString() {
        return source;
    }

    public Matcher matcher(CharSequence input) {
        if (input == null) throw new NullPointerException();
        return new Matcher(this, input);
    }

    public int flags() {
        return effectiveFlags;
    }

    public static boolean matches(String regex, CharSequence input) {
        return compile(regex).matcher(input).matches();
    }

    public String[] split(CharSequence input, int limit) {
        return divide(input, limit, false);
    }

    public String[] splitWithDelimiters(CharSequence input, int limit) {
        return divide(input, limit, true);
    }

    public String[] split(CharSequence input) {
        return divide(input, 0, false);
    }

    /**
     * Splits {@code input} at matches of this pattern, optionally retaining matched delimiters between segments.
     * A leading empty match at offset 0 is skipped (matching the API specification); when {@code limit == 0},
     * trailing empty strings are discarded.
     */
    private String[] divide(CharSequence input, int limit, boolean includeDelimiters) {
        Matcher cursor = matcher(input);
        ArrayList<String> pieces = new ArrayList<>();
        int segmentStart = 0;
        int splitsDone = 0;
        boolean capped = limit > 0;

        while (cursor.find()) {
            int matchStart = cursor.start();
            int matchEnd = cursor.end();
            if (!capped || splitsDone < limit - 1) {
                if (segmentStart == 0 && matchStart == 0 && matchEnd == 0) {
                    continue;
                }
                pieces.add(input.subSequence(segmentStart, matchStart).toString());
                if (includeDelimiters) {
                    pieces.add(input.subSequence(matchStart, matchEnd).toString());
                }
                segmentStart = matchEnd;
                splitsDone++;
            } else {
                // Limit reached: the remainder of input becomes the final segment.
                pieces.add(input.subSequence(segmentStart, input.length()).toString());
                segmentStart = matchEnd;
                splitsDone++;
                break;
            }
        }

        if (segmentStart == 0) {
            return new String[] { input.toString() };
        }
        if (!capped || splitsDone < limit) {
            pieces.add(input.subSequence(segmentStart, input.length()).toString());
        }

        int kept = pieces.size();
        if (limit == 0) {
            while (kept > 0 && pieces.get(kept - 1).isEmpty()) {
                kept--;
            }
        }
        String[] out = new String[kept];
        for (int i = 0; i < kept; i++) out[i] = pieces.get(i);
        return out;
    }

    /** Wraps {@code s} in {@code \Q...\E}, escaping any embedded {@code \E} sequences. */
    public static String quote(String s) {
        int found = s.indexOf("\\E");
        if (found < 0) return "\\Q" + s + "\\E";
        StringBuilder out = new StringBuilder(s.length() + 16);
        out.append("\\Q");
        int pos = 0;
        while (found >= 0) {
            out.append(s, pos, found).append("\\E\\\\E\\Q");
            pos = found + 2;
            found = s.indexOf("\\E", pos);
        }
        return out.append(s, pos, s.length()).append("\\E").toString();
    }

    public Map<String, Integer> namedGroups() {
        return program.namedGroups;
    }

    public Predicate<String> asPredicate() {
        return text -> matcher(text).find();
    }

    public Predicate<String> asMatchPredicate() {
        return text -> matcher(text).matches();
    }

    public Stream<String> splitAsStream(CharSequence input) {
        Objects.requireNonNull(input);
        return StreamSupport.stream(
                Spliterators.spliteratorUnknownSize(new SplitIterator(matcher(input), input), Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    /**
     * Lazy split iterator that buffers runs of empty segments until a non-empty segment appears, so trailing
     * empty segments are dropped without materializing the whole output array up front.
     */
    private static final class SplitIterator implements Iterator<String> {
        private final Matcher cursor;
        private final CharSequence input;
        private int segmentStart;
        private boolean finished;
        private int deferredEmpties;
        private String deferredNonEmpty;
        private String ready;

        SplitIterator(Matcher cursor, CharSequence input) {
            this.cursor = cursor;
            this.input = input;
        }

        @Override
        public boolean hasNext() {
            if (ready != null) return true;
            if (deferredEmpties > 0) {
                deferredEmpties--;
                ready = "";
                return true;
            }
            if (deferredNonEmpty != null) {
                ready = deferredNonEmpty;
                deferredNonEmpty = null;
                return true;
            }
            if (finished) return false;

            while (cursor.find()) {
                int s = cursor.start();
                int e = cursor.end();
                if (segmentStart == 0 && s == 0 && e == 0) continue;
                String piece = input.subSequence(segmentStart, s).toString();
                segmentStart = e;
                if (piece.isEmpty()) {
                    deferredEmpties++;
                } else {
                    emitBefore(piece);
                    return true;
                }
            }

            finished = true;
            if (segmentStart == 0) {
                ready = input.toString();
                return true;
            }
            String tail = input.subSequence(segmentStart, input.length()).toString();
            if (!tail.isEmpty()) {
                emitBefore(tail);
                return true;
            }
            // Trailing empty segments are dropped, matching split(input, 0).
            deferredEmpties = 0;
            return false;
        }

        private void emitBefore(String nonEmpty) {
            if (deferredEmpties > 0) {
                deferredEmpties--;
                deferredNonEmpty = nonEmpty;
                ready = "";
            } else {
                ready = nonEmpty;
            }
        }

        @Override
        public String next() {
            if (!hasNext()) throw new NoSuchElementException();
            String item = ready;
            ready = null;
            return item;
        }
    }
}
