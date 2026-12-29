package java.util;

/**
 * The model of java.util.StringTokenizer supporting BMP and supplementary code point delimiters.
 */
public class StringTokenizer implements Enumeration<Object> {
    private final String source;
    private final int endPos;
    private final boolean emitDelims;
    private String delims;
    private int cursor;
    private boolean delimsChanged;
    private int[] delimCodePoints;
    private boolean hasSupplementary;

    public StringTokenizer(String str, String delim, boolean returnDelims) {
        this.source = Objects.requireNonNull(str);
        this.endPos = str.length();
        this.delims = delim;
        this.emitDelims = returnDelims;
        this.cursor = 0;
        compileDelims();
    }

    public StringTokenizer(String str, String delim) {
        this(str, delim, false);
    }

    public StringTokenizer(String str) {
        this(str, " \t\n\r\f", false);
    }

    private void compileDelims() {
        if (delims == null) {
            delimCodePoints = null;
            hasSupplementary = false;
            return;
        }
        int len = delims.length();
        boolean supp = false;
        int cpCount = 0;
        for (int i = 0; i < len; ) {
            char c = delims.charAt(i);
            if (Character.isHighSurrogate(c) && i + 1 < len && Character.isLowSurrogate(delims.charAt(i + 1))) {
                supp = true;
                i += 2;
            } else {
                i += 1;
            }
            cpCount++;
        }
        hasSupplementary = supp;
        if (supp) {
            int[] cps = new int[cpCount];
            int idx = 0;
            for (int i = 0; i < len; ) {
                int cp = Character.codePointAt(delims, i);
                cps[idx++] = cp;
                i += Character.charCount(cp);
            }
            delimCodePoints = cps;
        } else {
            delimCodePoints = null;
        }
    }

    private boolean isDelimiterAt(int pos) {
        if (delims == null) return false;
        if (!hasSupplementary) {
            return delims.indexOf(source.charAt(pos)) >= 0;
        }
        int cp = Character.codePointAt(source, pos);
        for (int d : delimCodePoints) {
            if (d == cp) return true;
        }
        return false;
    }

    private int charWidthAt(int pos) {
        if (!hasSupplementary) return 1;
        return Character.charCount(Character.codePointAt(source, pos));
    }

    private int skipLeadingDelims(int from) {
        if (delims == null) throw new NullPointerException();
        int p = from;
        while (!emitDelims && p < endPos && isDelimiterAt(p)) {
            p += charWidthAt(p);
        }
        return p;
    }

    private int scanTokenEnd(int from) {
        int p = from;
        while (p < endPos && !isDelimiterAt(p)) {
            p += charWidthAt(p);
        }
        if (emitDelims && p == from && p < endPos && isDelimiterAt(p)) {
            p += charWidthAt(p);
        }
        return p;
    }

    public boolean hasMoreTokens() {
        return skipLeadingDelims(cursor) < endPos;
    }

    public String nextToken() {
        int start = skipLeadingDelims(cursor);
        delimsChanged = false;
        if (start >= endPos) throw new NoSuchElementException();
        int stop = scanTokenEnd(start);
        cursor = stop;
        return source.substring(start, stop);
    }

    public String nextToken(String delim) {
        this.delims = delim;
        this.delimsChanged = true;
        compileDelims();
        return nextToken();
    }

    @Override
    public boolean hasMoreElements() {
        return hasMoreTokens();
    }

    @Override
    public Object nextElement() {
        return nextToken();
    }

    public int countTokens() {
        int tokens = 0;
        int p = cursor;
        while (p < endPos) {
            p = skipLeadingDelims(p);
            if (p >= endPos) break;
            p = scanTokenEnd(p);
            tokens++;
        }
        return tokens;
    }
}
