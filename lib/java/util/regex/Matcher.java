package java.util.regex;

import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Stateful cursor that runs a compiled {@link Pattern} over a {@link CharSequence}.
 * Each successful match is captured as an immutable {@link Found} result returned directly by {@link #toMatchResult()}.
 * {@code StringBuffer} is absent from {@code lib/}, so only the {@code StringBuilder} overloads of
 * {@code appendReplacement} and {@code appendTail} are provided.
 */
public final class Matcher implements MatchResult {
    private Pattern compiled;
    private CharSequence subject;
    private int windowStart;
    private int windowEnd;
    private boolean seeOutsideWindow;
    private boolean anchorToWindow = true;

    /** The current match, or {@code null} before any match, after a reset/region change, or after a failed operation. */
    private Found currentMatch;
    /** End offset of the most recent match for {@code \G}; {@code -1} until a match succeeds or after reset/region. */
    private int previousMatchEnd = -1;
    /** Start of the not-yet-copied tail of {@link #subject} during progressive replacement. */
    private int copyOffset;
    /** Diagnostics reported by the last match/find attempt. */
    private boolean reachedEnd;
    private boolean neededEnd;
    /** Incremented whenever the matcher's position, pattern, or input changes, to detect mutation during walks. */
    private int version;

    private final RegexVm engine = new RegexVm();

    Matcher(Pattern compiled, CharSequence subject) {
        this.compiled = compiled;
        this.subject = subject;
        this.windowStart = 0;
        this.windowEnd = subject.length();
    }

    public Pattern pattern() {
        return compiled;
    }

    /** Returns an immutable snapshot of the current match (or an unmatched snapshot if none exists). */
    public MatchResult toMatchResult() {
        if (currentMatch != null) return currentMatch;
        return new Found(null, null, compiled.program.groupCount, compiled.namedGroups());
    }

    /**
     * Switches to another pattern while keeping the region, append position, and group 0 bounds (when matched).
     * Subgroups beyond group 0 are cleared because their numbering belongs to the new pattern.
     */
    public Matcher usePattern(Pattern newPattern) {
        if (newPattern == null) {
            throw new IllegalArgumentException("Pattern cannot be null");
        }
        this.compiled = newPattern;
        if (currentMatch != null) {
            int[] fresh = new int[(newPattern.program.groupCount + 1) * 2];
            Arrays.fill(fresh, -1);
            fresh[0] = currentMatch.start();
            fresh[1] = currentMatch.end();
            currentMatch = new Found(currentMatch.text, fresh, newPattern.program.groupCount, newPattern.namedGroups());
        }
        version++;
        return this;
    }

    public Matcher reset() {
        currentMatch = null;
        previousMatchEnd = -1;
        copyOffset = 0;
        windowStart = 0;
        windowEnd = subject.length();
        reachedEnd = false;
        neededEnd = false;
        version++;
        return this;
    }

    public Matcher reset(CharSequence input) {
        if (input == null) throw new NullPointerException();
        this.subject = input;
        return reset();
    }

    private Found requireMatch() {
        if (currentMatch == null) {
            throw new IllegalStateException("No match found");
        }
        return currentMatch;
    }

    @Override
    public int start() {
        return requireMatch().start();
    }

    @Override
    public int start(int group) {
        return requireMatch().start(group);
    }

    @Override
    public int start(String name) {
        return requireMatch().start(name);
    }

    @Override
    public int end() {
        return requireMatch().end();
    }

    @Override
    public int end(int group) {
        return requireMatch().end(group);
    }

    @Override
    public int end(String name) {
        return requireMatch().end(name);
    }

    @Override
    public String group() {
        return requireMatch().group();
    }

    @Override
    public String group(int group) {
        return requireMatch().group(group);
    }

    @Override
    public String group(String name) {
        return requireMatch().group(name);
    }

    @Override
    public int groupCount() {
        return compiled.program.groupCount;
    }

    @Override
    public Map<String, Integer> namedGroups() {
        return compiled.namedGroups();
    }

    @Override
    public boolean hasMatch() {
        return currentMatch != null;
    }

    public boolean matches() {
        return attemptAt(windowStart, true);
    }

    public boolean lookingAt() {
        return attemptAt(windowStart, false);
    }

    public boolean find() {
        int origin;
        if (currentMatch == null) {
            origin = windowStart;
        } else {
            int s = currentMatch.start();
            int e = currentMatch.end();
            // Advance past an empty match so repeated find() calls make progress.
            origin = (s == e) ? e + 1 : e;
            if (origin < windowStart) origin = windowStart;
        }
        if (origin > windowEnd) {
            // Preserve reachedEnd/neededEnd from the previous match when stepping past the end of the region.
            currentMatch = null;
            return false;
        }
        return scanFrom(origin);
    }

    public boolean find(int start) {
        int len = subject.length();
        if (start < 0 || start > len) {
            throw new IndexOutOfBoundsException("Illegal start index");
        }
        reset();
        return scanFrom(start);
    }

    /** Executes an anchored match at {@code origin}, either full-region ({@code requireFull}) or prefix. */
    private boolean attemptAt(int origin, boolean requireFull) {
        version++;
        int gPos = previousMatchEnd >= 0 ? previousMatchEnd : windowStart;
        RegexProgram prog = compiled.program;
        int[] spans = new int[(prog.groupCount + 1) * 2];
        engine.configure(prog, subject, windowStart, windowEnd, gPos, seeOutsideWindow, anchorToWindow);
        boolean ok = engine.matchAt(origin, requireFull, spans);
        reachedEnd = engine.hitEnd;
        neededEnd = engine.requireEnd;
        recordOutcome(ok, spans);
        return ok;
    }

    /** Scans forward from {@code origin} through {@link #windowEnd} for the leftmost match. */
    private boolean scanFrom(int origin) {
        version++;
        int gPos = previousMatchEnd >= 0 ? previousMatchEnd : windowStart;
        RegexProgram prog = compiled.program;
        int[] spans = new int[(prog.groupCount + 1) * 2];
        engine.configure(prog, subject, windowStart, windowEnd, gPos, seeOutsideWindow, anchorToWindow);
        boolean ok = engine.searchFrom(origin, spans);
        reachedEnd = engine.hitEnd;
        neededEnd = engine.requireEnd;
        recordOutcome(ok, spans);
        return ok;
    }

    private void recordOutcome(boolean ok, int[] spans) {
        if (ok) {
            currentMatch = new Found(subject.toString(), spans, compiled.program.groupCount, compiled.namedGroups());
            previousMatchEnd = spans[1];
        } else {
            currentMatch = null;
        }
    }

    public static String quoteReplacement(String s) {
        if (s.indexOf('\\') < 0 && s.indexOf('$') < 0) return s;
        StringBuilder out = new StringBuilder(s.length() + 4);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' || c == '$') out.append('\\');
            out.append(c);
        }
        return out.toString();
    }

    public Matcher appendReplacement(StringBuilder sb, String replacement) {
        Found match = requireMatch();
        Replacement parsed = Replacement.parse(replacement, groupCount(), namedGroups());
        appendParsed(sb, match, parsed);
        return this;
    }

    private void appendParsed(StringBuilder sb, Found match, Replacement parsed) {
        sb.append(subject, copyOffset, match.start());
        parsed.writeTo(sb, match);
        copyOffset = match.end();
    }

    public StringBuilder appendTail(StringBuilder sb) {
        sb.append(subject, copyOffset, subject.length());
        return sb;
    }

    public String replaceAll(String replacement) {
        reset();
        if (!find()) {
            // Unmatched input never validates the replacement template.
            return subject.toString();
        }
        Replacement parsed = Replacement.parse(replacement, groupCount(), namedGroups());
        StringBuilder out = new StringBuilder();
        do {
            appendParsed(out, currentMatch, parsed);
        } while (find());
        appendTail(out);
        return out.toString();
    }

    public String replaceFirst(String replacement) {
        if (replacement == null) throw new NullPointerException("replacement");
        reset();
        if (!find()) {
            return subject.toString();
        }
        Replacement parsed = Replacement.parse(replacement, groupCount(), namedGroups());
        StringBuilder out = new StringBuilder();
        appendParsed(out, currentMatch, parsed);
        appendTail(out);
        return out.toString();
    }

    public String replaceAll(Function<MatchResult, String> replacer) {
        return replaceByFunction(replacer, true);
    }

    public String replaceFirst(Function<MatchResult, String> replacer) {
        return replaceByFunction(replacer, false);
    }

    public Stream<MatchResult> results() {
        return StreamSupport.stream(
                Spliterators.spliteratorUnknownSize(new MatchWalk(), Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    /** Drives both {@code replaceAll(Function)} and {@code replaceFirst(Function)} through {@link MatchWalk}. */
    private String replaceByFunction(Function<MatchResult, String> replacer, boolean all) {
        Objects.requireNonNull(replacer);
        reset();
        MatchWalk walk = new MatchWalk();
        if (!walk.step()) {
            return subject.toString();
        }
        StringBuilder out = new StringBuilder();
        do {
            String replacement = replacer.apply(this);
            walk.ensureUnchanged();
            appendReplacement(out, replacement);
        } while (all && walk.step());
        appendTail(out);
        return out.toString();
    }

    public Matcher region(int start, int end) {
        int len = subject.length();
        if (start < 0 || start > len) throw new IndexOutOfBoundsException("start");
        if (end < 0 || end > len) throw new IndexOutOfBoundsException("end");
        if (start > end) throw new IndexOutOfBoundsException("start > end");
        reset();
        windowStart = start;
        windowEnd = end;
        return this;
    }

    public int regionStart() {
        return windowStart;
    }

    public int regionEnd() {
        return windowEnd;
    }

    public boolean hasTransparentBounds() {
        return seeOutsideWindow;
    }

    public Matcher useTransparentBounds(boolean b) {
        seeOutsideWindow = b;
        return this;
    }

    public boolean hasAnchoringBounds() {
        return anchorToWindow;
    }

    public Matcher useAnchoringBounds(boolean b) {
        anchorToWindow = b;
        return this;
    }

    public boolean hitEnd() {
        return reachedEnd;
    }

    public boolean requireEnd() {
        return neededEnd;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        out.append("java.util.regex.Matcher")
                .append("[pattern=").append(compiled)
                .append(" region=").append(windowStart).append(',').append(windowEnd)
                .append(" lastmatch=");
        if (currentMatch != null) {
            String matched = currentMatch.group();
            if (matched != null) out.append(matched);
        }
        return out.append(']').toString();
    }

    /**
     * Single sequential walk over matches shared by {@link #results()}, {@link #replaceAll(Function)},
     * and {@link #replaceFirst(Function)}, checking {@link #version} for concurrent modification of the matcher.
     */
    private final class MatchWalk implements Iterator<MatchResult> {
        private int expectedVersion = -1;
        private Found buffered;

        /** Advances the matcher to the next match; returns {@code false} when exhausted. */
        boolean step() {
            if (expectedVersion >= 0 && expectedVersion != version) {
                throw new ConcurrentModificationException();
            }
            boolean ok = find();
            expectedVersion = version;
            buffered = ok ? currentMatch : null;
            return ok;
        }

        void ensureUnchanged() {
            if (expectedVersion != version) {
                throw new ConcurrentModificationException();
            }
        }

        @Override
        public boolean hasNext() {
            return buffered != null || step();
        }

        @Override
        public MatchResult next() {
            if (!hasNext()) throw new NoSuchElementException();
            Found next = buffered;
            buffered = null;
            return next;
        }
    }

    /**
     * Immutable match result holding every group's {@code [start, end)} bounds in a flat array (group 0 first),
     * the text matched against, and the pattern's group-name map. When {@code spans} is {@code null}, represents
     * an unmatched state for {@link #toMatchResult()}.
     */
    private static final class Found implements MatchResult {
        final String text;
        private final int[] spans;
        private final int groups;
        private final Map<String, Integer> names;

        Found(String text, int[] spans, int groups, Map<String, Integer> names) {
            this.text = text;
            this.spans = spans;
            this.groups = groups;
            this.names = names;
        }

        private void ensureMatched() {
            if (spans == null) throw new IllegalStateException("No match found");
        }

        private void validateGroup(int group) {
            if (group < 0 || group > groups) {
                throw new IndexOutOfBoundsException("No group " + group);
            }
        }

        @Override
        public int start() {
            ensureMatched();
            return spans[0];
        }

        @Override
        public int start(int group) {
            ensureMatched();
            validateGroup(group);
            return spans[group * 2];
        }

        @Override
        public int end() {
            ensureMatched();
            return spans[1];
        }

        @Override
        public int end(int group) {
            ensureMatched();
            validateGroup(group);
            return spans[group * 2 + 1];
        }

        @Override
        public String group() {
            return group(0);
        }

        @Override
        public String group(int group) {
            ensureMatched();
            validateGroup(group);
            int s = spans[group * 2];
            int e = spans[group * 2 + 1];
            return (s < 0 || e < 0) ? null : text.substring(s, e);
        }

        @Override
        public int groupCount() {
            return groups;
        }

        @Override
        public Map<String, Integer> namedGroups() {
            return names;
        }

        @Override
        public boolean hasMatch() {
            return spans != null;
        }
    }
}
