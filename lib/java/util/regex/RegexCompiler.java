package java.util.regex;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Clean-room Java SE 21 regular expression parser and bytecode compiler.
 * Parses the pattern into an intermediate AST, validates syntax with JDK-compatible
 * {@link PatternSyntaxException} descriptions and indices, and emits a flat {@link RegexProgram}.
 */
final class RegexCompiler {
    private static final int ALL_FLAGS =
            Pattern.UNIX_LINES | Pattern.CASE_INSENSITIVE | Pattern.COMMENTS | Pattern.MULTILINE
                    | Pattern.LITERAL | Pattern.DOTALL | Pattern.UNICODE_CASE
                    | Pattern.CANON_EQ | Pattern.UNICODE_CHARACTER_CLASS;

    /** Original pattern string (reported in PatternSyntaxException). */
    private final String original;
    /** Pattern after expanding \Q...\E quoting (or original when no \Q is present or LITERAL is set). */
    private final String pattern;
    private final int len;
    private int cursor;
    private int flags;
    private int groupCount;
    private int groupDepth;
    private final Map<String, Integer> namedGroups = new HashMap<>();

    // Codegen buffers
    private int[] ops = new int[32];
    private int[] arg1 = new int[32];
    private int[] arg2 = new int[32];
    private int[] arg3 = new int[32];
    private int codeLen;
    private final List<CharPred> preds = new ArrayList<>();
    private final List<String> literals = new ArrayList<>();
    private final List<Integer> repMin = new ArrayList<>();
    private final List<Integer> repMax = new ArrayList<>();
    private final List<Integer> repMode = new ArrayList<>();
    private final List<Integer> repCommitMode = new ArrayList<>();
    private final List<Boolean> repAtomicBody = new ArrayList<>();
    private final List<Integer> lbMin = new ArrayList<>();
    private final List<Integer> lbMax = new ArrayList<>();
    private final List<Boolean> lbPositive = new ArrayList<>();
    private int loopCount;

    private RegexCompiler(String original, int flags) {
        this.original = original;
        this.pattern = (flags & Pattern.LITERAL) != 0 ? original : unquoted(original);
        this.len = this.pattern.length();
        this.flags = flags;
    }

    /** The pattern with the signs of each {@code \Q...\E} escaped one by one: what reads it knows nothing of quotes. */
    private static String unquoted(String regex) {
        int from = quoteAt(regex, 0);
        if (from < 0) return regex;
        StringBuilder all = new StringBuilder();
        int at = 0;
        for (; from >= 0; from = quoteAt(regex, at)) {
            int end = regex.indexOf("\\E", from + 2);
            all.append(regex, at, from).append(plain(regex.substring(from + 2, end < 0 ? regex.length() : end)));
            at = end < 0 ? regex.length() : end + 2;
        }
        return all.append(regex, at, regex.length()).toString();
    }

    /** Where the next {@code \Q} is, each backslash taken with the sign after it; -1 for none. */
    private static int quoteAt(String regex, int from) {
        for (int i = regex.indexOf('\\', from); i >= 0 && i + 1 < regex.length(); i = regex.indexOf('\\', i + 2)) {
            if (regex.charAt(i + 1) == 'Q') return i;
        }
        return -1;
    }

    /** A quoted text as one that means itself. A digit that begins it is written by its number: bare, it would go on with an escape before the quote ({@code \1\Q0\E}). */
    private static String plain(String text) {
        StringBuilder all = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (isAsciiDigit(c) && i == 0) {
                all.append("\\x").append(Integer.toHexString(c));
                continue;
            }
            if (c < 128 && !isAsciiDigit(c) && !isAsciiLetter(c)) all.append('\\');
            all.append(c);
        }
        return all.toString();
    }

    static RegexProgram compile(String regex, int flags) {
        if (regex == null) throw new NullPointerException();
        if ((flags & ~ALL_FLAGS) != 0) {
            throw new IllegalArgumentException("Unknown flag 0x" + Integer.toHexString(flags));
        }
        if ((flags & Pattern.CANON_EQ) != 0) {
            throw new UnsupportedOperationException("Pattern.CANON_EQ isn't modelled (horizon-port-neoforge)");
        }
        if ((flags & Pattern.UNICODE_CHARACTER_CLASS) != 0) {
            flags |= Pattern.UNICODE_CASE;
        }
        RegexCompiler c = new RegexCompiler(regex, flags);
        return c.doCompile();
    }

    private RegexProgram doCompile() {
        Ast root;
        if ((flags & Pattern.LITERAL) != 0) {
            root = parseLiteralPattern();
        } else {
            root = parseAlternation();
            if (cursor < len) {
                if (pattern.charAt(cursor) == ')') {
                    throw error("Unmatched closing ')'", cursor - 1);
                }
                throw error("Unexpected internal error", cursor);
            }
        }
        emitAst(root);
        emit(RegexProgram.OP_ACCEPT, 0, 0, 0);

        int startAnchor = leadingStartAnchor(root);
        Map<String, Integer> ng = namedGroups.isEmpty()
                ? Map.of()
                : Collections.unmodifiableMap(new HashMap<>(namedGroups));
        return new RegexProgram(
                trim(ops, codeLen), trim(arg1, codeLen), trim(arg2, codeLen), trim(arg3, codeLen),
                preds.toArray(new CharPred[0]),
                literals.toArray(new String[0]),
                toIntArray(repMin), toIntArray(repMax), toIntArray(repMode), toIntArray(repCommitMode), toBooleanArray(repAtomicBody),
                toIntArray(lbMin), toIntArray(lbMax), toBooleanArray(lbPositive),
                groupCount, loopCount, ng, flags, startAnchor);
    }

    /** Returns ANC_BOL or ANC_BEGIN if the pattern is unconditionally anchored at the start. */
    private static int leadingStartAnchor(Ast node) {
        if (node instanceof Ast.AnchorNode an) {
            if (an.kind == RegexProgram.ANC_BOL || an.kind == RegexProgram.ANC_BEGIN) {
                return an.kind;
            }
            return -1;
        }
        if (node instanceof Ast.SeqNode sn && !sn.items.isEmpty()) {
            return leadingStartAnchor(sn.items.get(0));
        }
        return -1;
    }

    private Ast parseLiteralPattern() {
        if (len == 0) return Ast.EMPTY;
        return new Ast.LiteralNode(pattern, caseMode());
    }

    // ---- AST nodes ----

    private abstract static class Ast {
        static final Ast EMPTY = new Ast() {
            int minLen() { return 0; }
            int maxLen() { return 0; }
        };

        abstract int minLen();
        abstract int maxLen();

        static final class CharNode extends Ast {
            final int cp;
            final int caseMode;
            CharNode(int cp, int caseMode) { this.cp = cp; this.caseMode = caseMode; }
            int minLen() { return Character.charCount(cp); }
            int maxLen() { return Character.charCount(cp); }
        }

        static final class LiteralNode extends Ast {
            final String text;
            final int caseMode;
            LiteralNode(String text, int caseMode) { this.text = text; this.caseMode = caseMode; }
            int minLen() { return text.length(); }
            int maxLen() { return text.length(); }
        }

        static final class PredNode extends Ast {
            final CharPred pred;
            PredNode(CharPred pred) { this.pred = pred; }
            int minLen() { return 1; }
            int maxLen() { return 2; }
        }

        static final class LinebreakNode extends Ast {
            int minLen() { return 1; }
            int maxLen() { return 2; }
        }

        static final class GraphemeNode extends Ast {
            int minLen() { return 1; }
            int maxLen() { return Integer.MAX_VALUE; }
        }

        static final class BackrefNode extends Ast {
            final int groupIdx;
            final int caseMode;
            BackrefNode(int groupIdx, int caseMode) { this.groupIdx = groupIdx; this.caseMode = caseMode; }
            int minLen() { return 0; }
            int maxLen() { return Integer.MAX_VALUE; }
        }

        static final class FailNode extends Ast {
            int minLen() { return 0; }
            int maxLen() { return 0; }
        }

        static final class AnchorNode extends Ast {
            final int kind;
            final int flag;
            AnchorNode(int kind, int flag) { this.kind = kind; this.flag = flag; }
            int minLen() { return 0; }
            int maxLen() { return 0; }
        }

        static final class SeqNode extends Ast {
            final List<Ast> items;
            SeqNode(List<Ast> items) { this.items = items; }
            int minLen() {
                int s = 0;
                for (Ast a : items) s = satAdd(s, a.minLen());
                return s;
            }
            int maxLen() {
                int s = 0;
                for (Ast a : items) s = satAdd(s, a.maxLen());
                return s;
            }
        }

        static final class AltNode extends Ast {
            final List<Ast> branches;
            AltNode(List<Ast> branches) { this.branches = branches; }
            int minLen() {
                int m = Integer.MAX_VALUE;
                for (Ast b : branches) m = Math.min(m, b.minLen());
                return m == Integer.MAX_VALUE ? 0 : m;
            }
            int maxLen() {
                int m = 0;
                for (Ast b : branches) m = Math.max(m, b.maxLen());
                return m;
            }
        }

        static final class GroupNode extends Ast {
            final int groupIdx; // 0 for non-capturing
            final Ast body;
            GroupNode(int groupIdx, Ast body) { this.groupIdx = groupIdx; this.body = body; }
            int minLen() { return body.minLen(); }
            int maxLen() { return body.maxLen(); }
        }

        static final class AtomicNode extends Ast {
            final Ast body;
            AtomicNode(Ast body) { this.body = body; }
            int minLen() { return body.minLen(); }
            int maxLen() { return body.maxLen(); }
        }

        static final class LookNode extends Ast {
            final boolean ahead;
            final boolean positive;
            final Ast body;
            LookNode(boolean ahead, boolean positive, Ast body) {
                this.ahead = ahead;
                this.positive = positive;
                this.body = body;
            }
            int minLen() { return 0; }
            int maxLen() { return 0; }
        }

        static final class RepeatNode extends Ast {
            final Ast body;
            final int min;
            final int max;
            final int mode;
            RepeatNode(Ast body, int min, int max, int mode) {
                this.body = body;
                this.min = min;
                this.max = max;
                this.mode = mode;
            }
            int minLen() { return satMul(body.minLen(), min); }
            int maxLen() {
                if (max == 0) return 0;
                int bm = body.maxLen();
                if (bm == 0) return 0;
                if (max == Integer.MAX_VALUE || bm == Integer.MAX_VALUE) return Integer.MAX_VALUE;
                return satMul(bm, max);
            }
        }
    }

    private static int satAdd(int a, int b) {
        if (a == Integer.MAX_VALUE || b == Integer.MAX_VALUE) return Integer.MAX_VALUE;
        long s = (long) a + b;
        return s >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) s;
    }

    private static int satMul(int a, int b) {
        if (a == 0 || b == 0) return 0;
        if (a == Integer.MAX_VALUE || b == Integer.MAX_VALUE) return Integer.MAX_VALUE;
        long p = (long) a * b;
        return p >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) p;
    }

    // ---- Parser helpers ----

    private boolean hasFlag(int f) {
        return (flags & f) != 0;
    }

    private int caseMode() {
        if (!hasFlag(Pattern.CASE_INSENSITIVE)) return RegexProgram.CASE_EXACT;
        return hasFlag(Pattern.UNICODE_CASE) ? RegexProgram.CASE_UNICODE : RegexProgram.CASE_ASCII;
    }

    private void skipComments() {
        if (!hasFlag(Pattern.COMMENTS)) return;
        while (cursor < len) {
            char c = pattern.charAt(cursor);
            if (c == ' ' || (c >= 0x09 && c <= 0x0D)) {
                cursor++;
            } else if (c == '#') {
                cursor++;
                while (cursor < len) {
                    char ch = pattern.charAt(cursor++);
                    if (ch == '\n' || (!hasFlag(Pattern.UNIX_LINES) && ch == '\r')) break;
                }
            } else {
                break;
            }
        }
    }

    private int readCodePoint() {
        int cp = pattern.codePointAt(cursor);
        cursor += Character.charCount(cp);
        return cp;
    }

    private PatternSyntaxException error(String desc, int idx) {
        return new PatternSyntaxException(desc, original, idx);
    }

    // ---- Grammar ----

    private Ast parseAlternation() {
        List<Ast> branches = null;
        Ast first = parseSequence();
        skipComments();
        while (cursor < len && pattern.charAt(cursor) == '|') {
            cursor++;
            if (branches == null) {
                branches = new ArrayList<>();
                branches.add(first);
            }
            branches.add(parseSequence());
            skipComments();
        }
        return branches == null ? first : new Ast.AltNode(branches);
    }

    private Ast parseSequence() {
        List<Ast> items = new ArrayList<>();
        while (true) {
            skipComments();
            if (cursor >= len) break;
            char ch = pattern.charAt(cursor);
            if (ch == '|' || ch == ')') break;

            if (ch == '*' || ch == '+' || ch == '?') {
                throw error("Dangling meta character '" + ch + "'", cursor);
            }
            if (ch == '{') {
                // '{' with no preceding atom still parses as a counted quantifier over an empty atom.
                Ast q = parseQuantifier(Ast.EMPTY);
                items.add(q);
                continue;
            }

            Ast atom;
            boolean quantifiable = true;
            if (ch == '(') {
                atom = parseGroup();
                if (atom == null) {
                    // Standalone inline flag toggle (?i), not an atom that can be quantified directly
                    quantifiable = false;
                }
            } else if (ch == '[') {
                CharPred pred = parseCharClass();
                atom = new Ast.PredNode(pred);
            } else if (ch == '.') {
                cursor++;
                atom = new Ast.PredNode(CharPred.dot(hasFlag(Pattern.DOTALL), hasFlag(Pattern.UNIX_LINES)));
            } else if (ch == '^') {
                cursor++;
                atom = hasFlag(Pattern.MULTILINE)
                        ? new Ast.AnchorNode(RegexProgram.ANC_BOL_ML, hasFlag(Pattern.UNIX_LINES) ? 1 : 0)
                        : new Ast.AnchorNode(RegexProgram.ANC_BOL, 0);
            } else if (ch == '$') {
                cursor++;
                atom = hasFlag(Pattern.MULTILINE)
                        ? new Ast.AnchorNode(RegexProgram.ANC_EOL_ML, hasFlag(Pattern.UNIX_LINES) ? 1 : 0)
                        : new Ast.AnchorNode(RegexProgram.ANC_EOL, hasFlag(Pattern.UNIX_LINES) ? 1 : 0);
            } else if (ch == '\\') {
                atom = parseEscapeOutsideClass();
            } else {
                int cp = readCodePoint();
                atom = new Ast.CharNode(cp, caseMode());
            }

            if (quantifiable) {
                atom = parseQuantifier(atom);
                items.add(atom);
            } else {
                // After standalone (?i), check if followed by dangling quantifier
                skipComments();
                if (cursor < len) {
                    char q = pattern.charAt(cursor);
                    if (q == '*' || q == '+' || q == '?') {
                        throw error("Dangling meta character '" + q + "'", cursor);
                    }
                }
            }
        }
        if (items.isEmpty()) return Ast.EMPTY;
        if (items.size() == 1) return items.get(0);
        return new Ast.SeqNode(coalesceLiterals(items));
    }

    private List<Ast> coalesceLiterals(List<Ast> items) {
        List<Ast> out = new ArrayList<>(items.size());
        StringBuilder lit = null;
        int litMode = -1;
        for (Ast a : items) {
            if (a instanceof Ast.CharNode cn) {
                if (lit == null || litMode != cn.caseMode) {
                    if (lit != null) out.add(new Ast.LiteralNode(lit.toString(), litMode));
                    lit = new StringBuilder();
                    litMode = cn.caseMode;
                }
                lit.appendCodePoint(cn.cp);
            } else if (a instanceof Ast.LiteralNode ln) {
                if (lit == null || litMode != ln.caseMode) {
                    if (lit != null) out.add(new Ast.LiteralNode(lit.toString(), litMode));
                    lit = new StringBuilder();
                    litMode = ln.caseMode;
                }
                lit.append(ln.text);
            } else {
                if (lit != null) {
                    String s = lit.toString();
                    if (s.codePointCount(0, s.length()) == 1) {
                        out.add(new Ast.CharNode(s.codePointAt(0), litMode));
                    } else {
                        out.add(new Ast.LiteralNode(s, litMode));
                    }
                    lit = null;
                }
                out.add(a);
            }
        }
        if (lit != null) {
            String s = lit.toString();
            if (s.codePointCount(0, s.length()) == 1) {
                out.add(new Ast.CharNode(s.codePointAt(0), litMode));
            } else {
                out.add(new Ast.LiteralNode(s, litMode));
            }
        }
        return out;
    }

    private Ast parseQuantifier(Ast atom) {
        skipComments();
        if (cursor >= len) return atom;
        char ch = pattern.charAt(cursor);
        int min, max;
        if (ch == '*') {
            cursor++;
            min = 0;
            max = Integer.MAX_VALUE;
        } else if (ch == '+') {
            cursor++;
            min = 1;
            max = Integer.MAX_VALUE;
        } else if (ch == '?') {
            cursor++;
            min = 0;
            max = 1;
        } else if (ch == '{') {
            int bracePos = cursor;
            cursor++;
            skipComments();
            if (cursor >= len || !isAsciiDigit(pattern.charAt(cursor))) {
                throw error("Illegal repetition", bracePos + 1);
            }
            long minVal = parseRepNumber();
            skipComments();
            if (cursor >= len) {
                throw error("Unclosed counted closure", len);
            }
            char next = pattern.charAt(cursor);
            long maxVal;
            if (next == '}') {
                cursor++;
                maxVal = minVal;
            } else if (next == ',') {
                cursor++;
                skipComments();
                if (cursor >= len) {
                    throw error("Unclosed counted closure", len);
                }
                if (pattern.charAt(cursor) == '}') {
                    cursor++;
                    maxVal = Integer.MAX_VALUE;
                } else if (isAsciiDigit(pattern.charAt(cursor))) {
                    maxVal = parseRepNumber();
                    skipComments();
                    if (cursor >= len || pattern.charAt(cursor) != '}') {
                        throw error("Unclosed counted closure", cursor);
                    }
                    cursor++;
                } else {
                    throw error("Unclosed counted closure", cursor);
                }
            } else {
                throw error("Unclosed counted closure", cursor);
            }
            if (minVal > Integer.MAX_VALUE || maxVal > Integer.MAX_VALUE || maxVal < minVal) {
                throw error("Illegal repetition range", cursor - 1);
            }
            min = (int) minVal;
            max = (int) maxVal;
        } else {
            return atom;
        }

        int mode = RegexProgram.QUANT_GREEDY;
        skipComments();
        if (cursor < len) {
            char mod = pattern.charAt(cursor);
            if (mod == '?') {
                cursor++;
                mode = RegexProgram.QUANT_RELUCTANT;
            } else if (mod == '+') {
                cursor++;
                mode = RegexProgram.QUANT_POSSESSIVE;
            }
        }
        return new Ast.RepeatNode(atom, min, max, mode);
    }

    private long parseRepNumber() {
        long val = 0;
        while (cursor < len && isAsciiDigit(pattern.charAt(cursor))) {
            int d = pattern.charAt(cursor++) - '0';
            val = val * 10 + d;
            if (val > Integer.MAX_VALUE) {
                throw error("Illegal repetition range", cursor - 1);
            }
        }
        return val;
    }

    // ---- Groups & inline modifiers ----

    private Ast parseGroup() {
        cursor++; // consume '('
        skipComments();
        if (cursor < len && pattern.charAt(cursor) == '?') {
            cursor++;
            if (cursor >= len) throw error("Unknown inline modifier", cursor);
            char c = pattern.charAt(cursor);
            if (c == '$' || c == '@') {
                throw error("Unknown group type", cursor);
            }
            if (c == ':') {
                cursor++;
                int savedFlags = flags;
                groupDepth++;
                Ast body = parseAlternation();
                expectClosingParen();
                groupDepth--;
                flags = savedFlags;
                return new Ast.GroupNode(0, body);
            } else if (c == '=') {
                cursor++;
                int savedFlags = flags;
                groupDepth++;
                Ast body = parseAlternation();
                expectClosingParen();
                groupDepth--;
                flags = savedFlags;
                return new Ast.LookNode(true, true, body);
            } else if (c == '!') {
                cursor++;
                int savedFlags = flags;
                groupDepth++;
                Ast body = parseAlternation();
                expectClosingParen();
                groupDepth--;
                flags = savedFlags;
                return new Ast.LookNode(true, false, body);
            } else if (c == '>') {
                cursor++;
                int savedFlags = flags;
                groupDepth++;
                Ast body = parseAlternation();
                expectClosingParen();
                groupDepth--;
                flags = savedFlags;
                return new Ast.AtomicNode(body);
            } else if (c == '<') {
                cursor++;
                if (cursor >= len) throw error("capturing group name does not start with a Latin letter", cursor);
                char c2 = pattern.charAt(cursor);
                if (c2 == '=') {
                    cursor++;
                    int savedFlags = flags;
                    groupDepth++;
                    Ast body = parseAlternation();
                    expectClosingParen();
                    groupDepth--;
                    flags = savedFlags;
                    return new Ast.LookNode(false, true, body);
                } else if (c2 == '!') {
                    cursor++;
                    int savedFlags = flags;
                    groupDepth++;
                    Ast body = parseAlternation();
                    expectClosingParen();
                    groupDepth--;
                    flags = savedFlags;
                    return new Ast.LookNode(false, false, body);
                } else {
                    String name = parseGroupName();
                    int gIdx = ++groupCount;
                    if (namedGroups.containsKey(name)) {
                        throw error("Named capturing group <" + name + "> is already defined", cursor - 1);
                    }
                    namedGroups.put(name, gIdx);
                    int savedFlags = flags;
                    groupDepth++;
                    Ast body = parseAlternation();
                    expectClosingParen();
                    groupDepth--;
                    flags = savedFlags;
                    return new Ast.GroupNode(gIdx, body);
                }
            } else {
                // Inline flags (?idmsuxU-idmsuxU) or (?idmsuxU-idmsuxU:...)
                return parseInlineFlags();
            }
        } else {
            int gIdx = ++groupCount;
            int savedFlags = flags;
            groupDepth++;
            Ast body = parseAlternation();
            expectClosingParen();
            groupDepth--;
            flags = savedFlags;
            return new Ast.GroupNode(gIdx, body);
        }
    }

    private Ast parseInlineFlags() {
        int savedFlags = flags;
        int newFlags = flags;
        boolean neg = false;
        while (cursor < len) {
            char c = pattern.charAt(cursor);
            if (c == ')') {
                cursor++;
                flags = newFlags;
                return null; // standalone inline modifier
            } else if (c == ':') {
                cursor++;
                flags = newFlags;
                groupDepth++;
                Ast body = parseAlternation();
                expectClosingParen();
                groupDepth--;
                flags = savedFlags;
                return new Ast.GroupNode(0, body);
            } else if (c == '-') {
                if (neg) throw error("Unknown inline modifier", cursor);
                neg = true;
                cursor++;
            } else {
                int bit = flagBit(c);
                if (bit == 0) {
                    throw error("Unknown inline modifier", cursor);
                }
                if (neg) {
                    newFlags &= ~bit;
                } else {
                    newFlags |= bit;
                    if (bit == Pattern.UNICODE_CHARACTER_CLASS) {
                        newFlags |= Pattern.UNICODE_CASE;
                    }
                }
                cursor++;
            }
        }
        throw error("Unknown inline modifier", cursor);
    }

    private static int flagBit(char c) {
        return switch (c) {
            case 'i' -> Pattern.CASE_INSENSITIVE;
            case 'm' -> Pattern.MULTILINE;
            case 's' -> Pattern.DOTALL;
            case 'd' -> Pattern.UNIX_LINES;
            case 'u' -> Pattern.UNICODE_CASE;
            case 'x' -> Pattern.COMMENTS;
            case 'U' -> Pattern.UNICODE_CHARACTER_CLASS;
            default -> 0;
        };
    }

    private void expectClosingParen() {
        skipComments();
        if (cursor >= len || pattern.charAt(cursor) != ')') {
            throw error("Unclosed group", cursor);
        }
        cursor++;
    }

    private String parseGroupName() {
        if (cursor >= len) {
            throw error("capturing group name does not start with a Latin letter", cursor);
        }
        char first = pattern.charAt(cursor);
        if (!isAsciiLetter(first)) {
            throw error("capturing group name does not start with a Latin letter", cursor);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(first);
        cursor++;
        while (cursor < len) {
            char c = pattern.charAt(cursor);
            if (isAsciiLetter(c) || isAsciiDigit(c)) {
                sb.append(c);
                cursor++;
            } else if (c == '>') {
                cursor++;
                return sb.toString();
            } else {
                throw error("named capturing group is missing trailing '>'", cursor);
            }
        }
        throw error("named capturing group is missing trailing '>'", len);
    }

    // ---- Escapes ----

    private Ast parseEscapeOutsideClass() {
        cursor++; // consume '\'
        if (cursor >= len) {
            if (groupDepth > 0) {
                // Inside an open group, a trailing backslash leaves the group unclosed at len + 1.
                cursor = len + 1;
                return Ast.EMPTY;
            }
            throw error("Unescaped trailing backslash", len);
        }
        char c = pattern.charAt(cursor);
        switch (c) {
            case 'd': cursor++; return new Ast.PredNode(CharPred.digit(hasFlag(Pattern.UNICODE_CHARACTER_CLASS)));
            case 'D': cursor++; return new Ast.PredNode(CharPred.digit(hasFlag(Pattern.UNICODE_CHARACTER_CLASS)).negate());
            case 's': cursor++; return new Ast.PredNode(CharPred.space(hasFlag(Pattern.UNICODE_CHARACTER_CLASS)));
            case 'S': cursor++; return new Ast.PredNode(CharPred.space(hasFlag(Pattern.UNICODE_CHARACTER_CLASS)).negate());
            case 'w': cursor++; return new Ast.PredNode(CharPred.word(hasFlag(Pattern.UNICODE_CHARACTER_CLASS)));
            case 'W': cursor++; return new Ast.PredNode(CharPred.word(hasFlag(Pattern.UNICODE_CHARACTER_CLASS)).negate());
            case 'h': cursor++; return new Ast.PredNode(CharPred::isHorizontalWhitespace);
            case 'H': cursor++; return new Ast.PredNode(((CharPred) CharPred::isHorizontalWhitespace).negate());
            case 'v': cursor++; return new Ast.PredNode(CharPred::isVerticalWhitespace);
            case 'V': cursor++; return new Ast.PredNode(((CharPred) CharPred::isVerticalWhitespace).negate());
            case 'R': cursor++; return new Ast.LinebreakNode();
            case 'X': cursor++; return new Ast.GraphemeNode();
            case 'b': {
                cursor++;
                if (cursor + 1 < len && pattern.charAt(cursor) == '{' && !isAsciiDigit(pattern.charAt(cursor + 1))) {
                    int end = pattern.indexOf('}', cursor + 1);
                    if (end < 0) throw error("Unclosed boundary", len);
                    String kind = pattern.substring(cursor + 1, end);
                    cursor = end + 1;
                    if (kind.equals("g")) {
                        throw new UnsupportedOperationException("\\b{g} extended grapheme boundary isn't modelled (horizon-port-neoforge)");
                    }
                    throw error("Unknown boundary {" + kind + "}", cursor - 1);
                }
                return new Ast.AnchorNode(RegexProgram.ANC_WORD_BOUND, hasFlag(Pattern.UNICODE_CHARACTER_CLASS) ? 1 : 0);
            }
            case 'B': cursor++; return new Ast.AnchorNode(RegexProgram.ANC_NON_WORD_BOUND, hasFlag(Pattern.UNICODE_CHARACTER_CLASS) ? 1 : 0);
            case 'A': cursor++; return new Ast.AnchorNode(RegexProgram.ANC_BEGIN, 0);
            case 'G': cursor++; return new Ast.AnchorNode(RegexProgram.ANC_PREV_MATCH, 0);
            case 'Z': cursor++; return new Ast.AnchorNode(RegexProgram.ANC_END_LF, hasFlag(Pattern.UNIX_LINES) ? 1 : 0);
            case 'z': cursor++; return new Ast.AnchorNode(RegexProgram.ANC_END, 0);
            case 'p': cursor++; return new Ast.PredNode(parseProperty(false));
            case 'P': cursor++; return new Ast.PredNode(parseProperty(true));
            case 'k': {
                cursor++;
                if (cursor >= len || pattern.charAt(cursor) != '<') {
                    throw error("\\k is not followed by '<' for named capturing group", cursor);
                }
                cursor++;
                String name = parseGroupName();
                Integer idx = namedGroups.get(name);
                if (idx == null) {
                    throw error("named capturing group <" + name + "> does not exist", cursor - 1);
                }
                return new Ast.BackrefNode(idx, caseMode());
            }
            case '1', '2', '3', '4', '5', '6', '7', '8', '9': {
                int ref = c - '0';
                cursor++;
                while (cursor < len && isAsciiDigit(pattern.charAt(cursor))) {
                    int d = pattern.charAt(cursor) - '0';
                    int next = ref * 10 + d;
                    if (next > groupCount) break;
                    ref = next;
                    cursor++;
                }
                return new Ast.BackrefNode(ref, caseMode());
            }
            default: {
                int cp = parseCharEscape();
                return new Ast.CharNode(cp, caseMode());
            }
        }
    }

    /** Parses a character-valued escape sequence after '\' has been consumed. */
    private int parseCharEscape() {
        char c = pattern.charAt(cursor);
        switch (c) {
            case 't': cursor++; return '\t';
            case 'n': cursor++; return '\n';
            case 'r': cursor++; return '\r';
            case 'f': cursor++; return '\f';
            case 'a': cursor++; return 0x07;
            case 'e': cursor++; return 0x1B;
            case '0': return parseOctalEscape();
            case 'x': return parseHexEscape();
            case 'u': return parseUnicodeEscape();
            case 'c': return parseControlEscape();
            case 'N': return parseNamedCharEscape();
            default: {
                if (isAsciiLetter(c) || (c >= '1' && c <= '9')) {
                    throw error("Illegal/unsupported escape sequence", cursor);
                }
                return readCodePoint();
            }
        }
    }

    private int parseOctalEscape() {
        cursor++; // consume '0'
        if (cursor >= len || !isOctalDigit(pattern.charAt(cursor))) {
            throw error("Illegal octal escape sequence", cursor);
        }
        int d1 = pattern.charAt(cursor++) - '0';
        int val = d1;
        if (cursor < len && isOctalDigit(pattern.charAt(cursor))) {
            int d2 = pattern.charAt(cursor++) - '0';
            val = val * 8 + d2;
            if (d1 <= 3 && cursor < len && isOctalDigit(pattern.charAt(cursor))) {
                int d3 = pattern.charAt(cursor++) - '0';
                val = val * 8 + d3;
            }
        }
        return val;
    }

    private int parseHexEscape() {
        cursor++; // consume 'x'
        if (cursor >= len) throw error("Illegal hexadecimal escape sequence", cursor);
        if (pattern.charAt(cursor) == '{') {
            int bracePos = cursor;
            cursor++;
            if (cursor >= len || hexVal(pattern.charAt(cursor)) < 0) {
                throw error("Illegal hexadecimal escape sequence", bracePos);
            }
            int cp = 0;
            while (cursor < len && pattern.charAt(cursor) != '}') {
                int h = hexVal(pattern.charAt(cursor));
                if (h < 0) throw error("Unclosed hexadecimal escape sequence", cursor);
                cp = (cp << 4) | h;
                if (cp > Character.MAX_CODE_POINT) {
                    throw error("Hexadecimal codepoint is too big", cursor);
                }
                cursor++;
            }
            if (cursor >= len) {
                throw error("Unclosed hexadecimal escape sequence", len);
            }
            cursor++; // consume '}'
            return cp;
        }
        int h1 = hexVal(pattern.charAt(cursor));
        if (h1 < 0) throw error("Illegal hexadecimal escape sequence", cursor);
        cursor++;
        if (cursor >= len) throw error("Illegal hexadecimal escape sequence", cursor);
        int h2 = hexVal(pattern.charAt(cursor));
        if (h2 < 0) throw error("Illegal hexadecimal escape sequence", cursor);
        cursor++;
        return (h1 << 4) | h2;
    }

    private int parseUnicodeEscape() {
        cursor++; // consume 'u'
        int val = 0;
        for (int i = 0; i < 4; i++) {
            if (cursor >= len) throw error("Illegal Unicode escape sequence", cursor);
            int h = hexVal(pattern.charAt(cursor));
            if (h < 0) throw error("Illegal Unicode escape sequence", cursor);
            val = (val << 4) | h;
            cursor++;
        }
        return val;
    }

    private int parseControlEscape() {
        int cPos = cursor;
        cursor++; // consume 'c'
        if (cursor >= len) throw error("Illegal control escape sequence", cPos);
        return pattern.charAt(cursor++) ^ 64;
    }

    private int parseNamedCharEscape() {
        cursor++; // consume 'N'
        if (cursor >= len || pattern.charAt(cursor) != '{') {
            throw error("Illegal character name escape sequence", cursor);
        }
        cursor++; // consume '{'
        int close = pattern.indexOf('}', cursor);
        if (close < 0) {
            throw error("Unclosed character name escape sequence", len - 1);
        }
        String name = pattern.substring(cursor, close);
        cursor = close + 1;
        if (name.isEmpty()) {
            throw error("Unknown character name []", close);
        }
        throw new UnsupportedOperationException("\\N{" + name + "} character names aren't modelled (horizon-port-neoforge)");
    }

    private CharPred parseProperty(boolean negate) {
        String name;
        int errIdx;
        if (cursor >= len) {
            throw error("Unknown character property name {\0}", cursor);
        }
        char ch = pattern.charAt(cursor);
        if (ch == '{') {
            cursor++;
            int start = cursor;
            int close = pattern.indexOf('}', cursor);
            if (close < 0) {
                throw error("Unclosed character family", len);
            }
            name = pattern.substring(start, close);
            cursor = close + 1;
            errIdx = close;
            if (name.isEmpty()) {
                throw error("Empty character family", close);
            }
        } else {
            name = String.valueOf(ch);
            cursor++;
            errIdx = cursor - 1;
        }

        CharPred pred = CharPred.resolveProperty(
                name,
                hasFlag(Pattern.UNICODE_CHARACTER_CLASS),
                hasFlag(Pattern.CASE_INSENSITIVE),
                hasFlag(Pattern.UNICODE_CASE));
        if (pred == null) {
            int eq = name.indexOf('=');
            if (eq >= 0) {
                throw error("Unknown Unicode property {name=<" + name.substring(0, eq) + ">, value=<" + name.substring(eq + 1) + ">}", errIdx);
            }
            throw error("Unknown character property name {" + name + "}", errIdx);
        }
        return negate ? pred.negate() : pred;
    }

    // ---- Character classes [...] ----

    private CharPred parseCharClass() {
        cursor++; // consume '['
        skipComments();
        boolean negate = false;
        if (cursor < len && pattern.charAt(cursor) == '^') {
            negate = true;
            cursor++;
            skipComments();
        }
        CharPred result = null;
        CharPred leftOfAnd = null;
        boolean first = true;
        while (true) {
            skipComments();
            if (cursor >= len) {
                throw error("Unclosed character class", cursor > len ? len : len - 1);
            }
            char c = pattern.charAt(cursor);
            if (c == ']' && !first) {
                cursor++;
                break;
            }
            if (c == '[') {
                // Nested class (even as the first element inside '[' or '[^')
                CharPred nested = parseCharClass();
                result = result == null ? nested : result.union(nested);
                first = false;
                continue;
            }
            if (c == '&' && cursor + 1 < len && pattern.charAt(cursor + 1) == '&') {
                cursor += 2;
                if (result != null) {
                    leftOfAnd = leftOfAnd == null ? result : leftOfAnd.intersect(result);
                    result = null;
                } else if (leftOfAnd == null) {
                    skipComments();
                    if (cursor < len && (pattern.charAt(cursor) == '&' || pattern.charAt(cursor) == ']')) {
                        throw error("Bad class syntax", cursor - 1);
                    }
                }
                first = false;
                continue;
            }
            first = false;
            CharPred item = parseClassItem();
            result = result == null ? item : result.union(item);
        }
        CharPred combined;
        if (leftOfAnd != null) {
            combined = result == null ? leftOfAnd : leftOfAnd.intersect(result);
        } else {
            combined = result;
        }
        if (combined == null) {
            throw error("Bad class syntax", cursor - 2);
        }
        return negate ? combined.negate() : combined;
    }

    /** Parses one atom or range inside a character class. */
    private CharPred parseClassItem() {
        char c = pattern.charAt(cursor);

        // First check if this is a class-valued escape (\d, \w, \p{...}, etc.)
        if (c == '\\') {
            CharPred escClass = tryParseClassEscape();
            if (escClass != null) return escClass;
        }

        int lo = parseClassSingleChar();
        // Check for range lo-hi
        int savedCursor = cursor;
        skipComments();
        if (cursor < len && pattern.charAt(cursor) == '-') {
            int dashPos = cursor;
            cursor++;
            skipComments();
            if (cursor >= len) {
                // Trailing '-' at EOF acts like range lo..0: Illegal character range if lo > 0, else Unclosed class.
                if (lo > 0) throw error("Illegal character range", len);
                cursor = len + 1;
                return CharPred.range(0, 0, hasFlag(Pattern.CASE_INSENSITIVE), hasFlag(Pattern.UNICODE_CASE));
            }
            char next = pattern.charAt(cursor);
            if (next == ']' || next == '[') {
                // '-' immediately before ']' or a nested '[' is a literal '-'
                cursor = dashPos;
                return CharPred.single(lo, hasFlag(Pattern.CASE_INSENSITIVE), hasFlag(Pattern.UNICODE_CASE));
            }
            if (next == '\\') {
                if (cursor + 1 >= len) {
                    if (lo > 0) throw error("Illegal character range", len);
                    cursor = len + 1;
                    return CharPred.range(0, 0, hasFlag(Pattern.CASE_INSENSITIVE), hasFlag(Pattern.UNICODE_CASE));
                }
                int peekPos = cursor;
                CharPred rhsClass = tryParseClassEscape();
                if (rhsClass != null) {
                    throw error("Illegal character range", cursor - 1);
                }
                cursor = peekPos;
            }
            int hi = parseClassSingleChar();
            if (hi < lo) {
                throw error("Illegal character range", cursor - 1);
            }
            return CharPred.range(lo, hi, hasFlag(Pattern.CASE_INSENSITIVE), hasFlag(Pattern.UNICODE_CASE));
        }
        cursor = savedCursor;
        return CharPred.single(lo, hasFlag(Pattern.CASE_INSENSITIVE), hasFlag(Pattern.UNICODE_CASE));
    }

    /** If cursor is at a character-class escape (\d, \D, \s, \S, \w, \W, \h, \H, \v, \V, \p, \P), consumes and returns it. */
    private CharPred tryParseClassEscape() {
        if (cursor + 1 >= len) {
            throw error("Unclosed character class", len);
        }
        char c = pattern.charAt(cursor + 1);
        switch (c) {
            case 'd': cursor += 2; return CharPred.digit(hasFlag(Pattern.UNICODE_CHARACTER_CLASS));
            case 'D': cursor += 2; return CharPred.digit(hasFlag(Pattern.UNICODE_CHARACTER_CLASS)).negate();
            case 's': cursor += 2; return CharPred.space(hasFlag(Pattern.UNICODE_CHARACTER_CLASS));
            case 'S': cursor += 2; return CharPred.space(hasFlag(Pattern.UNICODE_CHARACTER_CLASS)).negate();
            case 'w': cursor += 2; return CharPred.word(hasFlag(Pattern.UNICODE_CHARACTER_CLASS));
            case 'W': cursor += 2; return CharPred.word(hasFlag(Pattern.UNICODE_CHARACTER_CLASS)).negate();
            case 'h': cursor += 2; return CharPred::isHorizontalWhitespace;
            case 'H': cursor += 2; return ((CharPred) CharPred::isHorizontalWhitespace).negate();
            case 'v': cursor += 2; return CharPred::isVerticalWhitespace;
            case 'V': cursor += 2; return ((CharPred) CharPred::isVerticalWhitespace).negate();
            case 'p': cursor += 2; return parseProperty(false);
            case 'P': cursor += 2; return parseProperty(true);
            default: return null;
        }
    }

    private int parseClassSingleChar() {
        if (pattern.charAt(cursor) == '\\') {
            cursor++;
            if (cursor >= len) throw error("Unescaped trailing backslash", len);
            return parseCharEscape();
        }
        return readCodePoint();
    }

    // ---- Bytecode emission ----

    private void emitAst(Ast node) {
        if (node == Ast.EMPTY) return;
        if (node instanceof Ast.CharNode cn) {
            emit(RegexProgram.OP_CHAR, cn.cp, cn.caseMode, 0);
        } else if (node instanceof Ast.LiteralNode ln) {
            int idx = literals.size();
            literals.add(ln.text);
            emit(RegexProgram.OP_LITERAL, idx, ln.caseMode, 0);
        } else if (node instanceof Ast.PredNode pn) {
            emit(RegexProgram.OP_PRED, addPred(pn.pred), 0, 0);
        } else if (node instanceof Ast.LinebreakNode) {
            emit(RegexProgram.OP_LINEBREAK, 0, 0, 0);
        } else if (node instanceof Ast.GraphemeNode) {
            emit(RegexProgram.OP_GRAPHEME, 0, 0, 0);
        } else if (node instanceof Ast.BackrefNode bn) {
            if (bn.groupIdx > groupCount) {
                emit(RegexProgram.OP_FAIL, 0, 0, 0);
            } else {
                emit(RegexProgram.OP_BACKREF, bn.groupIdx, bn.caseMode, 0);
            }
        } else if (node instanceof Ast.FailNode) {
            emit(RegexProgram.OP_FAIL, 0, 0, 0);
        } else if (node instanceof Ast.AnchorNode an) {
            emit(RegexProgram.OP_ANCHOR, an.kind, an.flag, 0);
        } else if (node instanceof Ast.SeqNode sn) {
            for (Ast item : sn.items) emitAst(item);
        } else if (node instanceof Ast.AltNode an) {
            List<Ast> branches = an.branches;
            int n = branches.size();
            int[] endJmps = new int[n - 1];
            for (int i = 0; i < n - 1; i++) {
                int splitPc = emit(RegexProgram.OP_SPLIT, codeLen + 1, 0, 0);
                emitAst(branches.get(i));
                endJmps[i] = emit(RegexProgram.OP_JMP, 0, 0, 0);
                arg2[splitPc] = codeLen;
            }
            emitAst(branches.get(n - 1));
            int endPc = codeLen;
            for (int j : endJmps) arg1[j] = endPc;
        } else if (node instanceof Ast.GroupNode gn) {
            if (gn.groupIdx > 0) emit(RegexProgram.OP_GROUP_OPEN, gn.groupIdx, 0, 0);
            emitAst(gn.body);
            if (gn.groupIdx > 0) emit(RegexProgram.OP_GROUP_CLOSE, gn.groupIdx, 0, 0);
        } else if (node instanceof Ast.AtomicNode an) {
            emit(RegexProgram.OP_ATOMIC_BEGIN, 0, 0, 0);
            emitAst(an.body);
            emit(RegexProgram.OP_ATOMIC_END, 0, 0, 0);
        } else if (node instanceof Ast.LookNode ln) {
            if (ln.ahead) {
                int lookPc = emit(RegexProgram.OP_LOOKAHEAD, codeLen + 1, 0, ln.positive ? 1 : 0);
                emitAst(ln.body);
                emit(RegexProgram.OP_LOOK_SUCCEED, 0, 0, 0);
                arg2[lookPc] = codeLen;
            } else {
                int lbIdx = lbMin.size();
                lbMin.add(ln.body.minLen());
                lbMax.add(ln.body.maxLen());
                lbPositive.add(ln.positive);
                int lookPc = emit(RegexProgram.OP_LOOKBEHIND, codeLen + 1, 0, lbIdx);
                emitAst(ln.body);
                emit(RegexProgram.OP_LOOKBEHIND_CHECK, 0, 0, 0);
                arg2[lookPc] = codeLen;
            }
        } else if (node instanceof Ast.RepeatNode rn) {
            if (rn.max == 0) return;
            CharPred simplePred = asSimplePred(rn.body);
            if (simplePred != null) {
                int predIdx = addPred(simplePred);
                int repIdx = addRep(rn.min, rn.max, rn.mode, -1, false);
                emit(RegexProgram.OP_REPEAT_PRED, predIdx, repIdx, 0);
                return;
            }
            if (rn.min == 0 && rn.max == 1 && rn.mode != RegexProgram.QUANT_POSSESSIVE) {
                if (rn.mode == RegexProgram.QUANT_GREEDY) {
                    int splitPc = emit(RegexProgram.OP_SPLIT, codeLen + 1, 0, 0);
                    emitAst(rn.body);
                    arg2[splitPc] = codeLen;
                } else {
                    int splitPc = emit(RegexProgram.OP_SPLIT, 0, codeLen + 1, 0);
                    emitAst(rn.body);
                    arg1[splitPc] = codeLen;
                }
                return;
            }
            int commitMode = -1;
            if (isDeterministic(rn.body)) {
                commitMode = (rn.body instanceof Ast.GroupNode gn && gn.groupIdx > 0) ? gn.groupIdx : 0;
            }
            boolean atomicBody = rn.body instanceof Ast.AtomicNode;
            int lIdx = loopCount++;
            int repIdx = addRep(rn.min, rn.max, rn.mode, commitMode, atomicBody);
            int enterPc = emit(RegexProgram.OP_LOOP_ENTER, lIdx, 0, repIdx);
            int bodyPc = codeLen;
            emitAst(rn.body);
            emit(RegexProgram.OP_LOOP_NEXT, lIdx, bodyPc, repIdx);
            arg2[enterPc] = codeLen;
        }
    }

    private static boolean isDeterministic(Ast node) {
        if (node == Ast.EMPTY
                || node instanceof Ast.CharNode
                || node instanceof Ast.LiteralNode
                || node instanceof Ast.PredNode
                || node instanceof Ast.LinebreakNode
                || node instanceof Ast.GraphemeNode
                || node instanceof Ast.BackrefNode
                || node instanceof Ast.AnchorNode
                || node instanceof Ast.LookNode) {
            return true;
        }
        if (node instanceof Ast.AtomicNode an) {
            return isDeterministic(an.body);
        }
        if (node instanceof Ast.SeqNode sn) {
            for (Ast item : sn.items) if (!isDeterministic(item)) return false;
            return true;
        }
        if (node instanceof Ast.GroupNode gn) {
            return isDeterministic(gn.body);
        }
        if (node instanceof Ast.RepeatNode rn) {
            return rn.min == rn.max && isDeterministic(rn.body);
        }
        return false;
    }

    private static CharPred asSimplePred(Ast body) {
        if (body instanceof Ast.PredNode pn) return pn.pred;
        if (body instanceof Ast.CharNode cn) {
            return CharPred.single(cn.cp, cn.caseMode != RegexProgram.CASE_EXACT, cn.caseMode == RegexProgram.CASE_UNICODE);
        }
        return null;
    }

    private int addPred(CharPred pred) {
        int idx = preds.size();
        preds.add(pred);
        return idx;
    }

    private int addRep(int min, int max, int mode, int commitMode, boolean atomicBody) {
        int idx = repMin.size();
        repMin.add(min);
        repMax.add(max);
        repMode.add(mode);
        repCommitMode.add(commitMode);
        repAtomicBody.add(atomicBody);
        return idx;
    }

    private int emit(int op, int a1, int a2, int a3) {
        if (codeLen == ops.length) {
            int cap = ops.length * 2;
            ops = grow(ops, cap);
            arg1 = grow(arg1, cap);
            arg2 = grow(arg2, cap);
            arg3 = grow(arg3, cap);
        }
        int pc = codeLen++;
        ops[pc] = op;
        arg1[pc] = a1;
        arg2[pc] = a2;
        arg3[pc] = a3;
        return pc;
    }

    // ---- Utilities ----

    private static boolean isAsciiDigit(char c) { return c >= '0' && c <= '9'; }
    private static boolean isOctalDigit(char c) { return c >= '0' && c <= '7'; }
    private static boolean isAsciiLetter(char c) { return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'); }

    private static int hexVal(char c) {
        if (c >= '0' && c <= '9') return c - '0';
        if (c >= 'a' && c <= 'f') return c - 'a' + 10;
        if (c >= 'A' && c <= 'F') return c - 'A' + 10;
        return -1;
    }

    private static int[] grow(int[] a, int cap) {
        int[] b = new int[cap];
        System.arraycopy(a, 0, b, 0, a.length);
        return b;
    }

    private static int[] trim(int[] a, int n) {
        int[] b = new int[n];
        System.arraycopy(a, 0, b, 0, n);
        return b;
    }

    private static int[] toIntArray(List<Integer> list) {
        int[] a = new int[list.size()];
        for (int i = 0; i < a.length; i++) a[i] = list.get(i);
        return a;
    }

    private static boolean[] toBooleanArray(List<Boolean> list) {
        boolean[] a = new boolean[list.size()];
        for (int i = 0; i < a.length; i++) a[i] = list.get(i);
        return a;
    }
}
