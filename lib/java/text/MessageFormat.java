package java.text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

/** The model of java.text.MessageFormat for Locale.ROOT and English locales. */
public class MessageFormat extends Format {
    private Locale locale;
    private String pattern = "";
    private String[] literalSegments = {""};
    private int[] argIndices = new int[0];
    private Format[] subFormats = new Format[0];

    public static class Field extends Format.Field {
        public static final Field ARGUMENT = new Field("message argument field");

        protected Field(String name) {
            super(name);
        }
    }

    public MessageFormat(String pattern) {
        this(pattern, Locale.ROOT);
    }

    public MessageFormat(String pattern, Locale locale) {
        this.locale = Objects.requireNonNull(locale, "locale");
        applyPattern(pattern);
    }

    public void setLocale(Locale locale) {
        this.locale = locale;
    }

    public Locale getLocale() {
        return locale;
    }

    public void applyPattern(String pattern) {
        Objects.requireNonNull(pattern, "pattern");
        ArrayList<String> segs = new ArrayList<>();
        ArrayList<Integer> idxs = new ArrayList<>();
        ArrayList<Format> fmts = new ArrayList<>();
        StringBuilder lit = new StringBuilder();
        int n = pattern.length();
        int i = 0;
        while (i < n) {
            char ch = pattern.charAt(i);
            if (ch == '\'') {
                if (i + 1 < n && pattern.charAt(i + 1) == '\'') {
                    lit.append('\'');
                    i += 2;
                } else {
                    i++;
                    while (i < n) {
                        char c2 = pattern.charAt(i++);
                        if (c2 == '\'') {
                            if (i < n && pattern.charAt(i) == '\'') {
                                lit.append('\'');
                                i++;
                            } else {
                                break;
                            }
                        } else {
                            lit.append(c2);
                        }
                    }
                }
            } else if (ch == '{') {
                segs.add(lit.toString());
                lit.setLength(0);
                int close = findMatchingBrace(pattern, i);
                if (close < 0) {
                    throw new IllegalArgumentException("Unmatched braces in the pattern.");
                }
                String inside = pattern.substring(i + 1, close);
                parsePlaceholder(inside, idxs, fmts);
                i = close + 1;
            } else if (ch == '}') {
                throw new IllegalArgumentException("Unmatched braces in the pattern.");
            } else {
                lit.append(ch);
                i++;
            }
        }
        segs.add(lit.toString());
        this.pattern = pattern;
        this.literalSegments = segs.toArray(new String[0]);
        this.argIndices = new int[idxs.size()];
        for (int k = 0; k < idxs.size(); k++) this.argIndices[k] = idxs.get(k);
        this.subFormats = fmts.toArray(new Format[0]);
    }

    private static int findMatchingBrace(String s, int open) {
        int depth = 0;
        boolean inQuote = false;
        int n = s.length();
        for (int i = open; i < n; i++) {
            char c = s.charAt(i);
            if (c == '\'') {
                if (i + 1 < n && s.charAt(i + 1) == '\'') i++;
                else inQuote = !inQuote;
            } else if (!inQuote) {
                if (c == '{') depth++;
                else if (c == '}') {
                    depth--;
                    if (depth == 0) return i;
                }
            }
        }
        return -1;
    }

    private void parsePlaceholder(String inside, ArrayList<Integer> idxs, ArrayList<Format> fmts) {
        int c1 = findTopComma(inside, 0);
        String idxStr = (c1 < 0 ? inside : inside.substring(0, c1)).trim();
        int argIdx;
        try {
            argIdx = Integer.parseInt(idxStr);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("can't parse argument number: " + idxStr, ex);
        }
        if (argIdx < 0) {
            throw new IllegalArgumentException("negative argument number: " + argIdx);
        }
        Format fmt = null;
        if (c1 >= 0) {
            int c2 = findTopComma(inside, c1 + 1);
            String type = (c2 < 0 ? inside.substring(c1 + 1) : inside.substring(c1 + 1, c2)).trim();
            String style = c2 < 0 ? "" : inside.substring(c2 + 1);
            fmt = buildSubFormat(type, style);
        }
        idxs.add(argIdx);
        fmts.add(fmt);
    }

    private static int findTopComma(String s, int from) {
        int depth = 0;
        boolean inQuote = false;
        for (int i = from; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\'') {
                if (i + 1 < s.length() && s.charAt(i + 1) == '\'') i++;
                else inQuote = !inQuote;
            } else if (!inQuote) {
                if (c == '{') depth++;
                else if (c == '}') depth--;
                else if (c == ',' && depth == 0) return i;
            }
        }
        return -1;
    }

    private Format buildSubFormat(String type, String style) {
        Locale loc = locale != null ? locale : Locale.ROOT;
        return switch (type) {
            case "" -> null;
            case "number" -> switch (style.trim()) {
                case "" -> NumberFormat.getInstance(loc);
                case "integer" -> NumberFormat.getIntegerInstance(loc);
                case "percent" -> NumberFormat.getPercentInstance(loc);
                case "currency" -> throw new UnsupportedOperationException("MessageFormat number style '" + style + "' is not modelled");
                default -> new DecimalFormat(style, DecimalFormatSymbols.getInstance(loc));
            };
            case "date" -> switch (style.trim()) {
                case "" -> DateFormat.getDateInstance(DateFormat.DEFAULT, loc);
                case "short" -> DateFormat.getDateInstance(DateFormat.SHORT, loc);
                case "medium" -> DateFormat.getDateInstance(DateFormat.MEDIUM, loc);
                case "long" -> DateFormat.getDateInstance(DateFormat.LONG, loc);
                case "full" -> DateFormat.getDateInstance(DateFormat.FULL, loc);
                default -> new SimpleDateFormat(style, loc);
            };
            case "time" -> switch (style.trim()) {
                case "" -> DateFormat.getTimeInstance(DateFormat.DEFAULT, loc);
                case "short" -> DateFormat.getTimeInstance(DateFormat.SHORT, loc);
                case "medium" -> DateFormat.getTimeInstance(DateFormat.MEDIUM, loc);
                case "long" -> DateFormat.getTimeInstance(DateFormat.LONG, loc);
                case "full" -> DateFormat.getTimeInstance(DateFormat.FULL, loc);
                default -> new SimpleDateFormat(style, loc);
            };
            case "choice" -> new ChoiceFormat(style);
            default -> throw new IllegalArgumentException("unknown format type: " + type);
        };
    }

    public String toPattern() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < argIndices.length; i++) {
            appendQuoted(out, literalSegments[i]);
            out.append('{').append(argIndices[i]);
            Format f = subFormats[i];
            if (f instanceof ChoiceFormat cf) {
                out.append(",choice,").append(cf.toPattern());
            } else if (f instanceof SimpleDateFormat sdf) {
                out.append(",date,").append(sdf.toPattern());
            } else if (f instanceof DecimalFormat df) {
                if (df.isParseIntegerOnly()) out.append(",number,integer");
                else {
                    String p = df.toPattern();
                    if (p != null && !p.equals("#,##0.###")) out.append(",number,").append(p);
                    else out.append(",number");
                }
            }
            out.append('}');
        }
        appendQuoted(out, literalSegments[argIndices.length]);
        return out.toString();
    }

    private static void appendQuoted(StringBuilder out, String lit) {
        boolean quote = lit.indexOf('{') >= 0 || lit.indexOf('}') >= 0;
        if (quote) out.append('\'');
        for (int i = 0; i < lit.length(); i++) {
            char c = lit.charAt(i);
            if (c == '\'') out.append("''");
            else out.append(c);
        }
        if (quote) out.append('\'');
    }

    public void setFormatsByArgumentIndex(Format[] newFormats) {
        for (int i = 0; i < argIndices.length; i++) {
            int j = argIndices[i];
            if (j < newFormats.length) subFormats[i] = newFormats[j];
        }
    }

    public void setFormats(Format[] newFormats) {
        int lim = Math.min(newFormats.length, subFormats.length);
        for (int i = 0; i < lim; i++) subFormats[i] = newFormats[i];
    }

    public void setFormatByArgumentIndex(int argumentIndex, Format newFormat) {
        for (int i = 0; i < argIndices.length; i++) {
            if (argIndices[i] == argumentIndex) subFormats[i] = newFormat;
        }
    }

    public void setFormat(int formatElementIndex, Format newFormat) {
        subFormats[formatElementIndex] = newFormat;
    }

    public Format[] getFormatsByArgumentIndex() {
        int maxArg = -1;
        for (int a : argIndices) if (a > maxArg) maxArg = a;
        Format[] res = new Format[maxArg + 1];
        for (int i = 0; i < argIndices.length; i++) res[argIndices[i]] = subFormats[i];
        return res;
    }

    public Format[] getFormats() {
        return subFormats.clone();
    }

    public final StringBuffer format(Object[] arguments, StringBuffer result, FieldPosition pos) {
        Objects.requireNonNull(result, "result");
        boolean recordedPos = false;
        Locale loc = locale != null ? locale : Locale.ROOT;
        for (int i = 0; i < argIndices.length; i++) {
            result.append(literalSegments[i]);
            int fStart = result.length();
            int idx = argIndices[i];
            if (arguments == null || idx >= arguments.length) {
                result.append('{').append(idx).append('}');
            } else {
                Object arg = arguments[idx];
                Format sub = subFormats[i];
                if (arg == null) {
                    result.append("null");
                } else if (sub != null) {
                    String piece = sub.format(arg);
                    if (sub instanceof ChoiceFormat && piece.indexOf('{') >= 0) {
                        new MessageFormat(piece, loc).format(arguments, result, null);
                    } else {
                        result.append(piece);
                    }
                } else if (arg instanceof Number) {
                    result.append(NumberFormat.getInstance(loc).format(arg));
                } else if (arg instanceof Date) {
                    result.append(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, loc).format(arg));
                } else if (arg instanceof String s) {
                    result.append(s);
                } else {
                    result.append(arg.toString());
                }
            }
            if (!recordedPos && pos != null && Field.ARGUMENT.equals(pos.getFieldAttribute())) {
                pos.setBeginIndex(fStart);
                pos.setEndIndex(result.length());
                recordedPos = true;
            }
        }
        result.append(literalSegments[argIndices.length]);
        return result;
    }

    public static String format(String pattern, Object... arguments) {
        return new MessageFormat(pattern).format(arguments);
    }

    @Override
    public final StringBuffer format(Object arguments, StringBuffer result, FieldPosition pos) {
        return format((Object[]) arguments, result, pos);
    }

    public Object[] parse(String source, ParsePosition pos) {
        if (source == null) return new Object[0];
        int maxArg = -1;
        for (int a : argIndices) if (a > maxArg) maxArg = a;
        Object[] result = new Object[maxArg + 1];
        int cur = pos.getIndex();
        if (!source.startsWith(literalSegments[0], cur)) {
            pos.setErrorIndex(cur);
            return null;
        }
        cur += literalSegments[0].length();
        for (int i = 0; i < argIndices.length; i++) {
            String nextLit = literalSegments[i + 1];
            Format sub = subFormats[i];
            if (sub != null) {
                ParsePosition subPos = new ParsePosition(cur);
                Object val = sub.parseObject(source, subPos);
                if (subPos.getIndex() == cur && val == null) {
                    pos.setErrorIndex(subPos.getErrorIndex() >= 0 ? subPos.getErrorIndex() : cur);
                    return null;
                }
                result[argIndices[i]] = val;
                cur = subPos.getIndex();
                if (!nextLit.isEmpty()) {
                    if (!source.startsWith(nextLit, cur)) {
                        pos.setErrorIndex(cur);
                        return null;
                    }
                    cur += nextLit.length();
                }
            } else {
                int nextIdx;
                if (nextLit.isEmpty()) {
                    nextIdx = source.length();
                } else {
                    nextIdx = source.indexOf(nextLit, cur);
                    if (nextIdx < 0) {
                        pos.setErrorIndex(cur);
                        return null;
                    }
                }
                result[argIndices[i]] = source.substring(cur, nextIdx);
                cur = nextIdx + nextLit.length();
            }
        }
        pos.setIndex(cur);
        return result;
    }

    public Object[] parse(String source) throws ParseException {
        ParsePosition pos = new ParsePosition(0);
        Object[] res = parse(source, pos);
        if (pos.getIndex() == 0 && (literalSegments.length == 0 || !literalSegments[0].isEmpty() || argIndices.length > 0)) {
            throw new ParseException("MessageFormat parse error!", pos.getErrorIndex());
        }
        return res;
    }

    @Override
    public Object parseObject(String source, ParsePosition pos) {
        return parse(source, pos);
    }

    @Override
    public Object clone() {
        MessageFormat copy = (MessageFormat) super.clone();
        copy.literalSegments = literalSegments.clone();
        copy.argIndices = argIndices.clone();
        copy.subFormats = new Format[subFormats.length];
        for (int i = 0; i < subFormats.length; i++) {
            copy.subFormats[i] = subFormats[i] == null ? null : (Format) subFormats[i].clone();
        }
        return copy;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MessageFormat o)) return false;
        return Objects.equals(locale, o.locale)
                && Arrays.equals(literalSegments, o.literalSegments)
                && Arrays.equals(argIndices, o.argIndices)
                && Arrays.equals(subFormats, o.subFormats);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(literalSegments);
    }
}
