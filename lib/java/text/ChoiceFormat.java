package java.text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

/** The model of java.text.ChoiceFormat. */
public class ChoiceFormat extends NumberFormat {
    private double[] limits;
    private String[] formats;

    public ChoiceFormat(String newPattern) {
        applyPattern(newPattern);
    }

    public ChoiceFormat(double[] limits, String[] formats) {
        setChoices(limits, formats);
    }

    public void applyPattern(String newPattern) {
        Objects.requireNonNull(newPattern, "newPattern");
        ArrayList<Double> limList = new ArrayList<>();
        ArrayList<String> fmtList = new ArrayList<>();
        StringBuilder[] parts = {new StringBuilder(), new StringBuilder()};
        int side = 0; // 0=limit, 1=format
        boolean inQuote = false;
        char rel = '#';
        int n = newPattern.length();
        for (int i = 0; i < n; i++) {
            char ch = newPattern.charAt(i);
            if (ch == '\'') {
                if (i + 1 < n && newPattern.charAt(i + 1) == '\'') {
                    parts[side].append('\'');
                    i++;
                } else {
                    inQuote = !inQuote;
                }
            } else if (inQuote) {
                parts[side].append(ch);
            } else if (ch == '<' || ch == '#' || ch == '\u2264') {
                if (parts[0].isEmpty()) {
                    throw new IllegalArgumentException("Empty limit before '" + ch + "' in pattern: " + newPattern);
                }
                double lim = parseLimit(parts[0].toString().trim());
                if (ch == '<' && lim != Double.POSITIVE_INFINITY && lim != Double.NEGATIVE_INFINITY) {
                    lim = nextDouble(lim);
                }
                if (!limList.isEmpty() && lim <= limList.get(limList.size() - 1)) {
                    throw new IllegalArgumentException("Limits must be in ascending order in pattern: " + newPattern);
                }
                limList.add(lim);
                parts[0].setLength(0);
                rel = ch;
                side = 1;
            } else if (ch == '|') {
                if (side == 0) {
                    throw new IllegalArgumentException("Missing relation symbol in pattern: " + newPattern);
                }
                fmtList.add(parts[1].toString());
                parts[1].setLength(0);
                side = 0;
            } else {
                parts[side].append(ch);
            }
        }
        if (side == 1) {
            fmtList.add(parts[1].toString());
        } else if (!parts[0].isEmpty()) {
            throw new IllegalArgumentException("Incomplete choice entry in pattern: " + newPattern);
        }
        this.limits = new double[limList.size()];
        for (int i = 0; i < limList.size(); i++) this.limits[i] = limList.get(i);
        this.formats = fmtList.toArray(new String[0]);
    }

    private static double parseLimit(String token) {
        if (token.equals("\u221E")) return Double.POSITIVE_INFINITY;
        if (token.equals("-\u221E")) return Double.NEGATIVE_INFINITY;
        return Double.parseDouble(token);
    }

    public String toPattern() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < limits.length; i++) {
            if (i > 0) out.append('|');
            double lim = limits[i];
            double prev = previousDouble(lim);
            boolean useLess = false;
            if (lim != Double.POSITIVE_INFINITY && lim != Double.NEGATIVE_INFINITY
                    && !Double.isNaN(lim) && prev != lim) {
                String limStr = Double.toString(lim);
                String prevStr = Double.toString(prev);
                if (prevStr.length() < limStr.length()) {
                    useLess = true;
                }
            }
            if (useLess) {
                appendLimit(out, prev);
                out.append('<');
            } else {
                appendLimit(out, lim);
                out.append('#');
            }
            String text = formats[i];
            boolean needsQuote = text.indexOf('<') >= 0 || text.indexOf('#') >= 0
                    || text.indexOf('\u2264') >= 0 || text.indexOf('|') >= 0;
            if (needsQuote) out.append('\'');
            for (int j = 0; j < text.length(); j++) {
                char c = text.charAt(j);
                if (c == '\'') out.append("''");
                else out.append(c);
            }
            if (needsQuote) out.append('\'');
        }
        return out.toString();
    }

    private static void appendLimit(StringBuilder b, double v) {
        if (v == Double.POSITIVE_INFINITY) b.append('\u221E');
        else if (v == Double.NEGATIVE_INFINITY) b.append("-\u221E");
        else b.append(v);
    }

    public void setChoices(double[] limits, String[] formats) {
        Objects.requireNonNull(limits, "limits");
        Objects.requireNonNull(formats, "formats");
        if (limits.length != formats.length) {
            throw new IllegalArgumentException("Array and limit arrays must be of the same length.");
        }
        this.limits = limits.clone();
        this.formats = formats.clone();
    }

    public double[] getLimits() { return limits.clone(); }

    public Object[] getFormats() { return formats.clone(); }

    @Override
    String jText(double number) {
        return selectFormat(number);
    }

    @Override
    String jText(long number) {
        return selectFormat((double) number);
    }

    private String selectFormat(double number) {
        if (limits.length == 0) return "";
        int i;
        for (i = 0; i < limits.length; i++) {
            if (!(number >= limits[i])) break;
        }
        i--;
        if (i < 0) i = 0;
        return formats[i];
    }

    @Override
    public StringBuffer format(long number, StringBuffer toAppendTo, FieldPosition status) {
        return format((double) number, toAppendTo, status);
    }

    @Override
    public StringBuffer format(double number, StringBuffer toAppendTo, FieldPosition status) {
        return toAppendTo.append(selectFormat(number));
    }

    @Override
    public Number parse(String text, ParsePosition status) {
        int start = status.getIndex();
        int bestIdx = start;
        double bestVal = Double.NaN;
        for (int i = 0; i < formats.length; i++) {
            String f = formats[i];
            if (text.startsWith(f, start)) {
                int end = start + f.length();
                if (end > bestIdx || (end == bestIdx && Double.isNaN(bestVal))) {
                    bestIdx = end;
                    bestVal = limits[i];
                    if (end == text.length()) break;
                }
            }
        }
        if (Double.isNaN(bestVal)) {
            status.setErrorIndex(start);
        } else {
            status.setIndex(bestIdx);
        }
        return Double.valueOf(bestVal);
    }

    public static double nextDouble(double d) {
        return nextDouble(d, true);
    }

    public static double previousDouble(double d) {
        return nextDouble(d, false);
    }

    public static double nextDouble(double d, boolean positive) {
        if (Double.isNaN(d)) return d;
        if (d == 0.0) {
            double smallest = Double.longBitsToDouble(1L);
            return positive ? smallest : -smallest;
        }
        long bits = Double.doubleToLongBits(d);
        long mag = bits & 0x7FFF_FFFF_FFFF_FFFFL;
        if ((bits > 0) == positive) {
            if (mag != 0x7FF0_0000_0000_0000L) mag++;
        } else {
            mag--;
        }
        return Double.longBitsToDouble(mag | (bits & 0x8000_0000_0000_0000L));
    }

    @Override
    public int getMaximumIntegerDigits() { return 0; }
    @Override
    public int getMinimumIntegerDigits() { return 0; }
    @Override
    public int getMaximumFractionDigits() { return 0; }
    @Override
    public int getMinimumFractionDigits() { return 0; }
    @Override
    public boolean isGroupingUsed() { return false; }
    @Override
    public boolean isParseIntegerOnly() { return false; }

    @Override
    public Object clone() {
        ChoiceFormat copy = (ChoiceFormat) super.clone();
        copy.limits = limits.clone();
        copy.formats = formats.clone();
        return copy;
    }

    @Override
    public int hashCode() {
        int h = limits.length;
        if (formats.length > 0) h ^= formats[formats.length - 1].hashCode();
        return h;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ChoiceFormat o)) return false;
        return Arrays.equals(limits, o.limits) && Arrays.equals(formats, o.formats);
    }
}
