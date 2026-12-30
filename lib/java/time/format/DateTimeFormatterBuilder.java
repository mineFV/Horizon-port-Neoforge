package java.time.format;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.chrono.ChronoLocalDate;
import java.time.chrono.Chronology;
import java.time.chrono.IsoChronology;
import java.time.temporal.ChronoField;
import java.time.temporal.IsoFields;
import java.time.temporal.JulianFields;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.ValueRange;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** The model of java.time.format.DateTimeFormatterBuilder. */
public final class DateTimeFormatterBuilder {
    private static final long[] POW10 = {
            1L, 10L, 100L, 1_000L, 10_000L, 100_000L, 1_000_000L,
            10_000_000L, 100_000_000L, 1_000_000_000L, 10_000_000_000L
    };

    private final ArrayList<ArrayList<FormatStep>> stack = new ArrayList<>();
    private final ArrayList<Boolean> optionalFlags = new ArrayList<>();
    private int pendingPadWidth;
    private char pendingPadChar;

    public DateTimeFormatterBuilder() {
        stack.add(new ArrayList<>());
        optionalFlags.add(Boolean.FALSE);
    }

    public static String getLocalizedDateTimePattern(
            FormatStyle dateStyle, FormatStyle timeStyle, Chronology chrono, Locale locale) {
        Objects.requireNonNull(locale, "locale");
        Objects.requireNonNull(chrono, "chrono");
        if (dateStyle == null && timeStyle == null) {
            throw new IllegalArgumentException("Either dateStyle or timeStyle must be non-null");
        }
        return TextCatalog.localizedPattern(dateStyle, timeStyle, locale);
    }

    private void addStep(FormatStep step) {
        if (pendingPadWidth > 0) {
            step = new PaddedStep(step, pendingPadWidth, pendingPadChar);
            pendingPadWidth = 0;
            pendingPadChar = 0;
        }
        stack.get(stack.size() - 1).add(step);
    }

    public DateTimeFormatterBuilder parseCaseSensitive() {
        addStep(ModeStep.CASE_SENSITIVE);
        return this;
    }

    public DateTimeFormatterBuilder parseCaseInsensitive() {
        addStep(ModeStep.CASE_INSENSITIVE);
        return this;
    }

    public DateTimeFormatterBuilder parseStrict() {
        addStep(ModeStep.STRICT);
        return this;
    }

    public DateTimeFormatterBuilder parseLenient() {
        addStep(ModeStep.LENIENT);
        return this;
    }

    public DateTimeFormatterBuilder parseDefaulting(TemporalField field, long value) {
        Objects.requireNonNull(field, "field");
        addStep(new DefaultFieldStep(field, value));
        return this;
    }

    public DateTimeFormatterBuilder appendValue(TemporalField field) {
        Objects.requireNonNull(field, "field");
        addStep(new NumberStep(field, 1, 19, SignStyle.NORMAL, 0, null));
        return this;
    }

    public DateTimeFormatterBuilder appendValue(TemporalField field, int width) {
        Objects.requireNonNull(field, "field");
        if (width < 1 || width > 19) {
            throw new IllegalArgumentException("The width must be from 1 to 19 inclusive but was " + width);
        }
        addStep(new NumberStep(field, width, width, SignStyle.NOT_NEGATIVE, 0, null));
        return this;
    }

    public DateTimeFormatterBuilder appendValue(TemporalField field, int minWidth, int maxWidth, SignStyle signStyle) {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(signStyle, "signStyle");
        if (minWidth < 1 || minWidth > 19) {
            throw new IllegalArgumentException("The minimum width must be from 1 to 19 inclusive but was " + minWidth);
        }
        if (maxWidth < 1 || maxWidth > 19) {
            throw new IllegalArgumentException("The maximum width must be from 1 to 19 inclusive but was " + maxWidth);
        }
        if (maxWidth < minWidth) {
            throw new IllegalArgumentException("The maximum width must exceed or equal the minimum width but " + maxWidth + " < " + minWidth);
        }
        if (minWidth == maxWidth && signStyle == SignStyle.NOT_NEGATIVE) {
            addStep(new NumberStep(field, minWidth, maxWidth, signStyle, 0, null));
        } else {
            addStep(new NumberStep(field, minWidth, maxWidth, signStyle, 0, null));
        }
        return this;
    }

    public DateTimeFormatterBuilder appendValueReduced(TemporalField field, int width, int maxWidth, int baseValue) {
        Objects.requireNonNull(field, "field");
        if (width < 1 || width > 10 || maxWidth < width || maxWidth > 10) {
            throw new IllegalArgumentException("Invalid width range: " + width + ".." + maxWidth);
        }
        addStep(new NumberStep(field, width, maxWidth, SignStyle.NOT_NEGATIVE, baseValue, null));
        return this;
    }

    public DateTimeFormatterBuilder appendValueReduced(TemporalField field, int width, int maxWidth, ChronoLocalDate baseDate) {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(baseDate, "baseDate");
        return appendValueReduced(field, width, maxWidth, baseDate.get(field));
    }

    public DateTimeFormatterBuilder appendFraction(TemporalField field, int minWidth, int maxWidth, boolean decimalPoint) {
        Objects.requireNonNull(field, "field");
        if (minWidth < 0 || minWidth > 9 || maxWidth < 1 || maxWidth > 9 || maxWidth < minWidth) {
            throw new IllegalArgumentException("Invalid fraction widths: " + minWidth + ".." + maxWidth);
        }
        if (!field.range().isFixed()) {
            throw new IllegalArgumentException("Field must have a fixed set of values: " + field);
        }
        addStep(new FractionStep(field, minWidth, maxWidth, decimalPoint));
        return this;
    }

    public DateTimeFormatterBuilder appendText(TemporalField field) {
        return appendText(field, TextStyle.FULL);
    }

    public DateTimeFormatterBuilder appendText(TemporalField field, TextStyle textStyle) {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(textStyle, "textStyle");
        addStep(new TextStep(field, textStyle, null));
        return this;
    }

    public DateTimeFormatterBuilder appendText(TemporalField field, Map<Long, String> textLookup) {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(textLookup, "textLookup");
        addStep(new TextStep(field, TextStyle.FULL, new LinkedHashMap<>(textLookup)));
        return this;
    }

    public DateTimeFormatterBuilder appendInstant() {
        addStep(new InstantStep(-2));
        return this;
    }

    public DateTimeFormatterBuilder appendInstant(int fractionalDigits) {
        if (fractionalDigits < -1 || fractionalDigits > 9) {
            throw new IllegalArgumentException("The fractional digits must be from -1 to 9 inclusive but was " + fractionalDigits);
        }
        addStep(new InstantStep(fractionalDigits));
        return this;
    }

    public DateTimeFormatterBuilder appendOffsetId() {
        return appendOffset("+HH:MM:ss", "Z");
    }

    public DateTimeFormatterBuilder appendOffset(String pattern, String noOffsetText) {
        Objects.requireNonNull(pattern, "pattern");
        Objects.requireNonNull(noOffsetText, "noOffsetText");
        addStep(OffsetStep.parseSpec(pattern, noOffsetText));
        return this;
    }

    public DateTimeFormatterBuilder appendLocalizedOffset(TextStyle style) {
        Objects.requireNonNull(style, "style");
        if (style != TextStyle.FULL && style != TextStyle.SHORT) {
            throw new IllegalArgumentException("Style must be either full or short");
        }
        addStep(new LocalizedOffsetStep(style));
        return this;
    }

    public DateTimeFormatterBuilder appendZoneId() {
        addStep(new ZoneIdStep(false));
        return this;
    }

    public DateTimeFormatterBuilder appendZoneRegionId() {
        addStep(new ZoneIdStep(true));
        return this;
    }

    public DateTimeFormatterBuilder appendZoneOrOffsetId() {
        addStep(new ZoneIdStep(false));
        return this;
    }

    public DateTimeFormatterBuilder appendZoneText(TextStyle textStyle) {
        Objects.requireNonNull(textStyle, "textStyle");
        addStep(new ZoneTextStep(textStyle));
        return this;
    }

    public DateTimeFormatterBuilder appendZoneText(TextStyle textStyle, Set<ZoneId> preferredZones) {
        Objects.requireNonNull(textStyle, "textStyle");
        Objects.requireNonNull(preferredZones, "preferredZones");
        addStep(new ZoneTextStep(textStyle));
        return this;
    }

    public DateTimeFormatterBuilder appendGenericZoneText(TextStyle textStyle) {
        Objects.requireNonNull(textStyle, "textStyle");
        addStep(new ZoneTextStep(textStyle));
        return this;
    }

    public DateTimeFormatterBuilder appendGenericZoneText(TextStyle textStyle, Set<ZoneId> preferredZones) {
        Objects.requireNonNull(textStyle, "textStyle");
        Objects.requireNonNull(preferredZones, "preferredZones");
        addStep(new ZoneTextStep(textStyle));
        return this;
    }

    public DateTimeFormatterBuilder appendChronologyId() {
        addStep(new ChronoStep(false));
        return this;
    }

    public DateTimeFormatterBuilder appendChronologyText(TextStyle textStyle) {
        Objects.requireNonNull(textStyle, "textStyle");
        addStep(new ChronoStep(true));
        return this;
    }

    public DateTimeFormatterBuilder appendLocalized(FormatStyle dateStyle, FormatStyle timeStyle) {
        if (dateStyle == null && timeStyle == null) {
            throw new IllegalArgumentException("Either the date or time style must be non-null");
        }
        addStep(new LocalizedStep(dateStyle, timeStyle));
        return this;
    }

    public DateTimeFormatterBuilder appendLiteral(char literal) {
        addStep(new CharLiteralStep(literal));
        return this;
    }

    public DateTimeFormatterBuilder appendLiteral(String literal) {
        Objects.requireNonNull(literal, "literal");
        if (!literal.isEmpty()) {
            if (literal.length() == 1) addStep(new CharLiteralStep(literal.charAt(0)));
            else addStep(new StringLiteralStep(literal));
        }
        return this;
    }

    public DateTimeFormatterBuilder append(DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        addStep(formatter.rootStep(false));
        return this;
    }

    public DateTimeFormatterBuilder appendOptional(DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        addStep(formatter.rootStep(true));
        return this;
    }

    public DateTimeFormatterBuilder padNext(int padWidth) {
        return padNext(padWidth, ' ');
    }

    public DateTimeFormatterBuilder padNext(int padWidth, char padChar) {
        if (padWidth < 1) {
            throw new IllegalArgumentException("The pad width must be at least one but was " + padWidth);
        }
        this.pendingPadWidth = padWidth;
        this.pendingPadChar = padChar;
        return this;
    }

    public DateTimeFormatterBuilder optionalStart() {
        pendingPadWidth = 0;
        stack.add(new ArrayList<>());
        optionalFlags.add(Boolean.TRUE);
        return this;
    }

    public DateTimeFormatterBuilder optionalEnd() {
        if (stack.size() == 1) {
            throw new IllegalStateException("Cannot call optionalEnd() as there was no previous call to optionalStart()");
        }
        pendingPadWidth = 0;
        ArrayList<FormatStep> finished = stack.remove(stack.size() - 1);
        boolean opt = optionalFlags.remove(optionalFlags.size() - 1);
        if (!finished.isEmpty()) {
            stack.get(stack.size() - 1).add(new StepSequence(finished, opt));
        }
        return this;
    }

    public DateTimeFormatterBuilder appendPattern(String pattern) {
        Objects.requireNonNull(pattern, "pattern");
        int n = pattern.length();
        int i = 0;
        while (i < n) {
            char ch = pattern.charAt(i);
            if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z')) {
                int start = i;
                while (i < n && pattern.charAt(i) == ch) i++;
                int count = i - start;
                if (ch == 'p') {
                    if (i >= n) throw new IllegalArgumentException("Pad letter 'p' must be followed by valid pad pattern: " + pattern);
                    char next = pattern.charAt(i);
                    if (!((next >= 'A' && next <= 'Z') || (next >= 'a' && next <= 'z'))) {
                        throw new IllegalArgumentException("Pad letter 'p' must be followed by valid pad pattern: " + pattern);
                    }
                    padNext(count);
                    int pStart = i;
                    while (i < n && pattern.charAt(i) == next) i++;
                    applyPatternToken(next, i - pStart);
                } else {
                    applyPatternToken(ch, count);
                }
            } else if (ch == '\'') {
                int start = i + 1;
                i++;
                StringBuilder lit = new StringBuilder();
                boolean closed = false;
                while (i < n) {
                    char c2 = pattern.charAt(i);
                    if (c2 == '\'') {
                        if (i + 1 < n && pattern.charAt(i + 1) == '\'') {
                            lit.append('\'');
                            i += 2;
                        } else {
                            closed = true;
                            i++;
                            break;
                        }
                    } else {
                        lit.append(c2);
                        i++;
                    }
                }
                if (!closed) {
                    throw new IllegalArgumentException("Pattern ends with an incomplete string literal: " + pattern);
                }
                if (lit.isEmpty() && i - start == 1) {
                    appendLiteral('\'');
                } else {
                    appendLiteral(lit.toString());
                }
            } else if (ch == '[') {
                optionalStart();
                i++;
            } else if (ch == ']') {
                if (stack.size() == 1) {
                    throw new IllegalArgumentException("Pattern invalid as it contains ] without previous [");
                }
                optionalEnd();
                i++;
            } else if (ch == '{' || ch == '}' || ch == '#') {
                throw new IllegalArgumentException("Pattern includes reserved character: '" + ch + "'");
            } else {
                appendLiteral(ch);
                i++;
            }
        }
        return this;
    }

    private void applyPatternToken(char ch, int count) {
        switch (ch) {
            case 'G' -> {
                if (count <= 3) appendText(ChronoField.ERA, TextStyle.SHORT);
                else if (count == 4) appendText(ChronoField.ERA, TextStyle.FULL);
                else if (count == 5) appendText(ChronoField.ERA, TextStyle.NARROW);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'u' -> {
                if (count == 2) appendValueReduced(ChronoField.YEAR, 2, 2, 2000);
                else if (count < 4) appendValue(ChronoField.YEAR, count, 19, SignStyle.NORMAL);
                else appendValue(ChronoField.YEAR, count, 19, SignStyle.EXCEEDS_PAD);
            }
            case 'y' -> {
                if (count == 2) appendValueReduced(ChronoField.YEAR_OF_ERA, 2, 2, 2000);
                else if (count < 4) appendValue(ChronoField.YEAR_OF_ERA, count, 19, SignStyle.NORMAL);
                else appendValue(ChronoField.YEAR_OF_ERA, count, 19, SignStyle.EXCEEDS_PAD);
            }
            case 'g' -> appendValue(JulianFields.MODIFIED_JULIAN_DAY, count, 19, SignStyle.NORMAL);
            case 'Y' -> addStep(new LocalizedWeekStep('Y', count));
            case 'D' -> {
                if (count == 1) appendValue(ChronoField.DAY_OF_YEAR);
                else if (count <= 3) appendValue(ChronoField.DAY_OF_YEAR, count, 3, SignStyle.NOT_NEGATIVE);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'M' -> {
                if (count == 1) appendValue(ChronoField.MONTH_OF_YEAR);
                else if (count == 2) appendValue(ChronoField.MONTH_OF_YEAR, 2);
                else if (count == 3) appendText(ChronoField.MONTH_OF_YEAR, TextStyle.SHORT);
                else if (count == 4) appendText(ChronoField.MONTH_OF_YEAR, TextStyle.FULL);
                else if (count == 5) appendText(ChronoField.MONTH_OF_YEAR, TextStyle.NARROW);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'L' -> {
                if (count == 1) appendValue(ChronoField.MONTH_OF_YEAR);
                else if (count == 2) appendValue(ChronoField.MONTH_OF_YEAR, 2);
                else if (count == 3) appendText(ChronoField.MONTH_OF_YEAR, TextStyle.SHORT_STANDALONE);
                else if (count == 4) appendText(ChronoField.MONTH_OF_YEAR, TextStyle.FULL_STANDALONE);
                else if (count == 5) appendText(ChronoField.MONTH_OF_YEAR, TextStyle.NARROW_STANDALONE);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'd' -> {
                if (count == 1) appendValue(ChronoField.DAY_OF_MONTH);
                else if (count == 2) appendValue(ChronoField.DAY_OF_MONTH, 2);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'Q' -> {
                if (count == 1) appendValue(IsoFields.QUARTER_OF_YEAR);
                else if (count == 2) appendValue(IsoFields.QUARTER_OF_YEAR, 2);
                else if (count == 3) appendText(IsoFields.QUARTER_OF_YEAR, TextStyle.SHORT);
                else if (count == 4) appendText(IsoFields.QUARTER_OF_YEAR, TextStyle.FULL);
                else if (count == 5) appendText(IsoFields.QUARTER_OF_YEAR, TextStyle.NARROW);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'q' -> {
                if (count == 1) appendValue(IsoFields.QUARTER_OF_YEAR);
                else if (count == 2) appendValue(IsoFields.QUARTER_OF_YEAR, 2);
                else if (count == 3) appendText(IsoFields.QUARTER_OF_YEAR, TextStyle.SHORT_STANDALONE);
                else if (count == 4) appendText(IsoFields.QUARTER_OF_YEAR, TextStyle.FULL_STANDALONE);
                else if (count == 5) appendText(IsoFields.QUARTER_OF_YEAR, TextStyle.NARROW_STANDALONE);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'w' -> {
                if (count > 2) throw new IllegalArgumentException("Too many pattern letters: " + ch);
                addStep(new LocalizedWeekStep('w', count));
            }
            case 'W' -> {
                if (count != 1) throw new IllegalArgumentException("Too many pattern letters: " + ch);
                addStep(new LocalizedWeekStep('W', 1));
            }
            case 'E' -> {
                if (count <= 3) appendText(ChronoField.DAY_OF_WEEK, TextStyle.SHORT);
                else if (count == 4) appendText(ChronoField.DAY_OF_WEEK, TextStyle.FULL);
                else if (count == 5) appendText(ChronoField.DAY_OF_WEEK, TextStyle.NARROW);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'e' -> {
                if (count == 1 || count == 2) addStep(new LocalizedWeekStep('e', count));
                else if (count == 3) appendText(ChronoField.DAY_OF_WEEK, TextStyle.SHORT);
                else if (count == 4) appendText(ChronoField.DAY_OF_WEEK, TextStyle.FULL);
                else if (count == 5) appendText(ChronoField.DAY_OF_WEEK, TextStyle.NARROW);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'c' -> {
                if (count == 1) addStep(new LocalizedWeekStep('c', 1));
                else if (count == 3) appendText(ChronoField.DAY_OF_WEEK, TextStyle.SHORT_STANDALONE);
                else if (count == 4) appendText(ChronoField.DAY_OF_WEEK, TextStyle.FULL_STANDALONE);
                else if (count == 5) appendText(ChronoField.DAY_OF_WEEK, TextStyle.NARROW_STANDALONE);
                else throw new IllegalArgumentException("Invalid count for pattern letter: " + ch);
            }
            case 'F' -> {
                if (count == 1) appendValue(ChronoField.ALIGNED_WEEK_OF_MONTH);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'a' -> {
                if (count == 1) appendText(ChronoField.AMPM_OF_DAY, TextStyle.SHORT);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'B' -> {
                if (count == 1) addStep(new DayPeriodStep(TextStyle.SHORT));
                else if (count == 4) addStep(new DayPeriodStep(TextStyle.FULL));
                else if (count == 5) addStep(new DayPeriodStep(TextStyle.NARROW));
                else throw new IllegalArgumentException("Wrong number of pattern letters: " + ch);
            }
            case 'h' -> append1Or2(ChronoField.CLOCK_HOUR_OF_AMPM, count, ch);
            case 'K' -> append1Or2(ChronoField.HOUR_OF_AMPM, count, ch);
            case 'k' -> append1Or2(ChronoField.CLOCK_HOUR_OF_DAY, count, ch);
            case 'H' -> append1Or2(ChronoField.HOUR_OF_DAY, count, ch);
            case 'm' -> append1Or2(ChronoField.MINUTE_OF_HOUR, count, ch);
            case 's' -> append1Or2(ChronoField.SECOND_OF_MINUTE, count, ch);
            case 'S' -> appendFraction(ChronoField.NANO_OF_SECOND, count, count, false);
            case 'A' -> appendValue(ChronoField.MILLI_OF_DAY, count, 19, SignStyle.NOT_NEGATIVE);
            case 'n' -> appendValue(ChronoField.NANO_OF_SECOND, count, 19, SignStyle.NOT_NEGATIVE);
            case 'N' -> appendValue(ChronoField.NANO_OF_DAY, count, 19, SignStyle.NOT_NEGATIVE);
            case 'V' -> {
                if (count != 2) throw new IllegalArgumentException("Pattern letter count must be 2: " + ch);
                appendZoneId();
            }
            case 'v' -> {
                if (count == 1) appendGenericZoneText(TextStyle.SHORT);
                else if (count == 4) appendGenericZoneText(TextStyle.FULL);
                else throw new IllegalArgumentException("Wrong number of pattern letters: " + ch);
            }
            case 'z' -> {
                if (count < 4) appendZoneText(TextStyle.SHORT);
                else if (count == 4) appendZoneText(TextStyle.FULL);
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'O' -> {
                if (count == 1) appendLocalizedOffset(TextStyle.SHORT);
                else if (count == 4) appendLocalizedOffset(TextStyle.FULL);
                else throw new IllegalArgumentException("Pattern letter count must be 1 or 4: " + ch);
            }
            case 'X' -> {
                if (count == 1) appendOffset("+HHmm", "Z");
                else if (count == 2) appendOffset("+HHMM", "Z");
                else if (count == 3) appendOffset("+HH:MM", "Z");
                else if (count == 4) appendOffset("+HHMMss", "Z");
                else if (count == 5) appendOffset("+HH:MM:ss", "Z");
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'x' -> {
                if (count == 1) appendOffset("+HHmm", "+00");
                else if (count == 2) appendOffset("+HHMM", "+0000");
                else if (count == 3) appendOffset("+HH:MM", "+00:00");
                else if (count == 4) appendOffset("+HHMMss", "+0000");
                else if (count == 5) appendOffset("+HH:MM:ss", "+00:00");
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            case 'Z' -> {
                if (count < 4) appendOffset("+HHMM", "+0000");
                else if (count == 4) appendLocalizedOffset(TextStyle.FULL);
                else if (count == 5) appendOffset("+HH:MM:ss", "Z");
                else throw new IllegalArgumentException("Too many pattern letters: " + ch);
            }
            default -> throw new IllegalArgumentException("Unknown pattern letter: " + ch);
        }
    }

    private void append1Or2(TemporalField field, int count, char ch) {
        if (count == 1) appendValue(field);
        else if (count == 2) appendValue(field, 2);
        else throw new IllegalArgumentException("Too many pattern letters: " + ch);
    }

    public DateTimeFormatter toFormatter() {
        return toFormatter(Locale.ROOT);
    }

    public DateTimeFormatter toFormatter(Locale locale) {
        return buildFormatter(locale, ResolverStyle.SMART, null);
    }

    DateTimeFormatter buildFormatter(Locale locale, ResolverStyle style, Chronology chrono) {
        Objects.requireNonNull(locale, "locale");
        while (stack.size() > 1) {
            optionalEnd();
        }
        StepSequence root = new StepSequence(stack.get(0), false);
        return new DateTimeFormatter(root, locale, DecimalStyle.STANDARD, style, null, chrono, null);
    }

    // ---- Step implementations ----

    static final class StepSequence implements FormatStep {
        final FormatStep[] steps;
        final boolean optional;
        private final int[] reservedAfter;

        StepSequence(List<FormatStep> list, boolean optional) {
            this.steps = list.toArray(new FormatStep[0]);
            this.optional = optional;
            this.reservedAfter = new int[steps.length];
            for (int i = 0; i < steps.length; i++) {
                if (steps[i] instanceof NumberStep ns && ns.maxWidth > ns.minWidth) {
                    int sum = 0;
                    for (int j = i + 1; j < steps.length; j++) {
                        if (steps[j] instanceof NumberStep next && next.isFixedPositive()) {
                            sum += next.minWidth;
                        } else {
                            break;
                        }
                    }
                    reservedAfter[i] = sum;
                }
            }
        }

        StepSequence withOptional(boolean opt) {
            return opt == this.optional ? this : new StepSequence(List.of(steps), opt);
        }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            int mark = out.buf.length();
            if (optional) out.enterOptional();
            try {
                for (FormatStep s : steps) {
                    if (!s.emit(out, src)) {
                        out.buf.setLength(mark);
                        return true;
                    }
                }
            } finally {
                if (optional) out.leaveOptional();
            }
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            if (optional) {
                in.pushOptional();
                int cur = pos;
                for (int i = 0; i < steps.length; i++) {
                    cur = scanStep(i, in, text, cur);
                    if (cur < 0) {
                        in.popOptional(false);
                        return pos;
                    }
                }
                in.popOptional(true);
                return cur;
            }
            int cur = pos;
            for (int i = 0; i < steps.length; i++) {
                cur = scanStep(i, in, text, cur);
                if (cur < 0) return cur;
            }
            return cur;
        }

        private int scanStep(int index, ScanState in, CharSequence text, int pos) {
            int res = reservedAfter[index];
            if (res > 0 && steps[index] instanceof NumberStep ns) {
                return ns.scanWithReserved(in, text, pos, res);
            }
            return steps[index].scan(in, text, pos);
        }

        @Override
        public String describe() {
            StringBuilder b = new StringBuilder();
            if (optional) b.append('[');
            for (FormatStep s : steps) b.append(s.describe());
            if (optional) b.append(']');
            return b.toString();
        }
    }

    private enum ModeStep implements FormatStep {
        CASE_SENSITIVE, CASE_INSENSITIVE, STRICT, LENIENT;

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) { return true; }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            switch (this) {
                case CASE_SENSITIVE -> in.caseSensitive = true;
                case CASE_INSENSITIVE -> in.caseSensitive = false;
                case STRICT -> in.strict = true;
                case LENIENT -> in.strict = false;
            }
            return pos;
        }

        @Override
        public String describe() {
            return switch (this) {
                case CASE_SENSITIVE -> "ParseCaseSensitive(true)";
                case CASE_INSENSITIVE -> "ParseCaseSensitive(false)";
                case STRICT -> "ParseStrict(true)";
                case LENIENT -> "ParseStrict(false)";
            };
        }
    }

    private static final class DefaultFieldStep implements FormatStep {
        final TemporalField field;
        final long value;

        DefaultFieldStep(TemporalField field, long value) {
            this.field = field;
            this.value = value;
        }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) { return true; }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            in.top().fields.putIfAbsent(field, value);
            return pos;
        }

        @Override
        public String describe() { return "Default(" + field + "," + value + ")"; }
    }

    private static final class CharLiteralStep implements FormatStep {
        final char ch;

        CharLiteralStep(char ch) { this.ch = ch; }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            out.buf.append(ch);
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            if (pos >= text.length() || !in.charMatch(text.charAt(pos), ch)) return ~pos;
            return pos + 1;
        }

        @Override
        public String describe() { return ch == '\'' ? "''" : "'" + ch + "'"; }
    }

    private static final class StringLiteralStep implements FormatStep {
        final String literal;

        StringLiteralStep(String literal) { this.literal = literal; }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            out.buf.append(literal);
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            if (!in.regionMatch(text, pos, literal, 0, literal.length())) return ~pos;
            return pos + literal.length();
        }

        @Override
        public String describe() { return "'" + literal.replace("'", "''") + "'"; }
    }

    private static final class PaddedStep implements FormatStep {
        final FormatStep inner;
        final int width;
        final char padChar;

        PaddedStep(FormatStep inner, int width, char padChar) {
            this.inner = inner;
            this.width = width;
            this.padChar = padChar;
        }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            int before = out.buf.length();
            if (!inner.emit(out, src)) return false;
            int len = out.buf.length() - before;
            if (len > width) {
                throw new DateTimeException("Cannot print as output of " + len + " characters exceeds pad width of " + width);
            }
            for (int i = 0; i < width - len; i++) {
                out.buf.insert(before, padChar);
            }
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            int end = Math.min(text.length(), pos + width);
            int cur = pos;
            while (cur < end && text.charAt(cur) == padChar) cur++;
            CharSequence slice = text.subSequence(0, end);
            int res = inner.scan(in, slice, cur);
            if (res < 0) return res;
            if (res != end && in.strict) return ~pos;
            return res;
        }

        @Override
        public String describe() {
            return "Pad(" + inner.describe() + "," + width + (padChar == ' ' ? ")" : ",'" + padChar + "')");
        }
    }

    private static final class NumberStep implements FormatStep {
        final TemporalField field;
        final int minWidth;
        final int maxWidth;
        final SignStyle signStyle;
        final int baseValue;
        final boolean reduced;

        NumberStep(TemporalField field, int minWidth, int maxWidth, SignStyle signStyle, int baseValue, Object unused) {
            this.field = field;
            this.minWidth = minWidth;
            this.maxWidth = maxWidth;
            this.signStyle = signStyle;
            this.baseValue = baseValue;
            this.reduced = baseValue != 0 || (signStyle == SignStyle.NOT_NEGATIVE && maxWidth <= 10 && unused != null);
        }

        private NumberStep(TemporalField field, int minWidth, int maxWidth, SignStyle signStyle, int baseValue, boolean reduced) {
            this.field = field;
            this.minWidth = minWidth;
            this.maxWidth = maxWidth;
            this.signStyle = signStyle;
            this.baseValue = baseValue;
            this.reduced = reduced;
        }

        boolean isFixedPositive() {
            return minWidth == maxWidth && signStyle == SignStyle.NOT_NEGATIVE && !reduced;
        }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            Long boxed = out.readField(field);
            if (boxed == null) return false;
            long val = boxed;
            if (reduced) {
                long abs = Math.abs(val);
                long mod = POW10[minWidth];
                String s = Long.toString(abs % mod);
                for (int i = s.length(); i < minWidth; i++) out.buf.append(out.decimals.getZeroDigit());
                out.buf.append(out.translateDigits(s));
                return true;
            }
            String digits = (val == Long.MIN_VALUE) ? "9223372036854775808" : Long.toString(Math.abs(val));
            if (digits.length() > maxWidth) {
                throw new DateTimeException("Field " + field + " cannot be printed as the value " + val + " exceeds the maximum print width of " + maxWidth);
            }
            if (val >= 0) {
                if (signStyle == SignStyle.ALWAYS || (signStyle == SignStyle.EXCEEDS_PAD && minWidth < 19 && digits.length() > minWidth)) {
                    out.buf.append(out.decimals.getPositiveSign());
                }
            } else {
                if (signStyle == SignStyle.NOT_NEGATIVE) {
                    throw new DateTimeException("Field " + field + " cannot be printed as the value " + val + " cannot be negative according to the SignStyle");
                }
                out.buf.append(out.decimals.getNegativeSign());
            }
            for (int i = digits.length(); i < minWidth; i++) {
                out.buf.append(out.decimals.getZeroDigit());
            }
            out.buf.append(out.translateDigits(digits));
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            return scanWithReserved(in, text, pos, 0);
        }

        int scanWithReserved(ScanState in, CharSequence text, int pos, int reserved) {
            int len = text.length();
            if (pos >= len) return ~pos;
            boolean negative = false;
            boolean positive = false;
            int cur = pos;
            char first = text.charAt(cur);
            if (first == in.decimals.getPositiveSign()) {
                if (signStyle == SignStyle.NEVER || (in.strict && signStyle == SignStyle.NOT_NEGATIVE)) {
                    return ~pos;
                }
                positive = true;
                cur++;
            } else if (first == in.decimals.getNegativeSign()) {
                if (signStyle == SignStyle.NEVER || signStyle == SignStyle.NOT_NEGATIVE) {
                    return ~pos;
                }
                negative = true;
                cur++;
            } else if (signStyle == SignStyle.ALWAYS && in.strict) {
                return ~pos;
            }
            int effMin = in.strict ? minWidth : 1;
            int effMax = in.strict ? maxWidth : 19;
            if (reserved > 0) {
                // Count total consecutive digits available so we leave 'reserved' digits for following fixed-width steps
                int avail = 0;
                while (cur + avail < len && in.digitAt(text.charAt(cur + avail)) >= 0) avail++;
                int cap = avail - reserved;
                if (cap < effMin) return ~pos;
                effMax = Math.min(effMax, cap);
            }
            int startDigits = cur;
            long total = 0L;
            int count = 0;
            while (cur < len && count < effMax) {
                int d = in.digitAt(text.charAt(cur));
                if (d < 0) break;
                total = total * 10L + d;
                cur++;
                count++;
            }
            if (count < effMin) return ~pos;
            if (positive && in.strict && signStyle == SignStyle.EXCEEDS_PAD && count <= minWidth) {
                return ~pos;
            }
            if (!positive && !negative && in.strict && signStyle == SignStyle.EXCEEDS_PAD && count > minWidth) {
                return ~pos;
            }
            if (negative) {
                if (total == 0L && in.strict) return ~pos;
                total = -total;
            }
            if (reduced && count == minWidth) {
                long range = POW10[minWidth];
                long baseMod = baseValue % range;
                long basePrefix = baseValue - baseMod;
                if (baseValue >= 0) {
                    total = total >= baseMod ? basePrefix + total : basePrefix + range + total;
                } else {
                    total = total >= baseMod ? basePrefix + total : basePrefix - range + total;
                }
            }
            return in.recordField(field, total, startDigits, cur);
        }

        @Override
        public String describe() {
            if (minWidth == 1 && maxWidth == 19 && signStyle == SignStyle.NORMAL) {
                return "Value(" + field + ")";
            }
            if (minWidth == maxWidth && signStyle == SignStyle.NOT_NEGATIVE) {
                return "Value(" + field + "," + minWidth + ")";
            }
            return "Value(" + field + "," + minWidth + "," + maxWidth + "," + signStyle + ")";
        }
    }

    private static final class FractionStep implements FormatStep {
        final TemporalField field;
        final int minWidth;
        final int maxWidth;
        final boolean decimalPoint;

        FractionStep(TemporalField field, int minWidth, int maxWidth, boolean decimalPoint) {
            this.field = field;
            this.minWidth = minWidth;
            this.maxWidth = maxWidth;
            this.decimalPoint = decimalPoint;
        }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            Long boxed = out.readField(field);
            if (boxed == null) return false;
            long val = boxed;
            ValueRange range = field.range();
            range.checkValidValue(val, field);
            long min = range.getMinimum();
            long span = range.getMaximum() - min + 1L;
            long rel = val - min;
            if (rel == 0L) {
                if (minWidth > 0) {
                    if (decimalPoint) out.buf.append(out.decimals.getDecimalSeparator());
                    for (int i = 0; i < minWidth; i++) out.buf.append(out.decimals.getZeroDigit());
                }
                return true;
            }
            // Compute up to maxWidth decimal digits of rel / span using long arithmetic
            char[] digits = new char[maxWidth];
            long rem = rel;
            for (int i = 0; i < maxWidth; i++) {
                rem *= 10L;
                int d = (int) (rem / span);
                rem %= span;
                digits[i] = (char) ('0' + d);
            }
            int end = maxWidth;
            while (end > minWidth && digits[end - 1] == '0') end--;
            if (decimalPoint) out.buf.append(out.decimals.getDecimalSeparator());
            out.buf.append(out.translateDigits(new String(digits, 0, end)));
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            int effMin = in.strict ? minWidth : 0;
            int effMax = in.strict ? maxWidth : 9;
            int len = text.length();
            if (pos >= len) return effMin > 0 ? ~pos : pos;
            int cur = pos;
            if (decimalPoint) {
                if (text.charAt(cur) != in.decimals.getDecimalSeparator()) {
                    return effMin > 0 ? ~pos : pos;
                }
                cur++;
            }
            int start = cur;
            long num = 0L;
            int count = 0;
            while (cur < len && count < effMax) {
                int d = in.digitAt(text.charAt(cur));
                if (d < 0) break;
                num = num * 10L + d;
                cur++;
                count++;
            }
            if (count < effMin) return ~pos;
            ValueRange range = field.range();
            long min = range.getMinimum();
            long span = range.getMaximum() - min + 1L;
            // Convert fractional digits into [min, max]
            long scaled;
            if (count == 0) {
                scaled = min;
            } else {
                long denom = POW10[count];
                // For NANO_OF_SECOND (span = 10^9), num * (10^9 / 10^count) is exact without overflow
                if (span == 1_000_000_000L) {
                    scaled = min + num * POW10[9 - count];
                } else {
                    scaled = min + (num * span) / denom;
                }
            }
            return in.recordField(field, scaled, start, cur);
        }

        @Override
        public String describe() {
            return "Fraction(" + field + "," + minWidth + "," + maxWidth + (decimalPoint ? ",DecimalPoint" : "") + ")";
        }
    }

    private static final class TextStep implements FormatStep {
        final TemporalField field;
        final TextStyle style;
        final Map<Long, String> custom;

        TextStep(TemporalField field, TextStyle style, Map<Long, String> custom) {
            this.field = field;
            this.style = style;
            this.custom = custom;
        }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            Long boxed = out.readField(field);
            if (boxed == null) return false;
            String text = custom != null ? custom.get(boxed) : TextCatalog.lookupText(field, boxed, style, out.locale);
            if (text == null) {
                out.buf.append(out.translateDigits(Long.toString(boxed)));
            } else {
                out.buf.append(text);
            }
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            if (pos >= text.length()) return ~pos;
            String bestText = null;
            long bestVal = 0L;
            if (custom != null) {
                for (var e : custom.entrySet()) {
                    String candidate = e.getValue();
                    if (candidate != null && (bestText == null || candidate.length() > bestText.length())
                            && in.regionMatch(text, pos, candidate, 0, candidate.length())) {
                        bestText = candidate;
                        bestVal = e.getKey();
                    }
                }
            } else {
                Map<String, Long> table = TextCatalog.parseTable(field, in.strict ? style : null, in.locale);
                for (var e : table.entrySet()) {
                    String candidate = e.getKey();
                    if ((bestText == null || candidate.length() > bestText.length())
                            && in.regionMatch(text, pos, candidate, 0, candidate.length())) {
                        bestText = candidate;
                        bestVal = e.getValue();
                    }
                }
            }
            if (bestText != null) {
                return in.recordField(field, bestVal, pos, pos + bestText.length());
            }
            return ~pos;
        }

        @Override
        public String describe() {
            return style == TextStyle.FULL ? "Text(" + field + ")" : "Text(" + field + "," + style + ")";
        }
    }

    private static final class InstantStep implements FormatStep {
        final int fracDigits;

        InstantStep(int fracDigits) { this.fracDigits = fracDigits; }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            Long secObj = out.readField(ChronoField.INSTANT_SECONDS);
            if (secObj == null) return false;
            int nano = 0;
            if (out.target.isSupported(ChronoField.NANO_OF_SECOND)) {
                nano = (int) out.target.getLong(ChronoField.NANO_OF_SECOND);
            }
            long sec = secObj;
            long secPer10000Years = 315569520000L;
            long cycles = Math.floorDiv(sec, secPer10000Years);
            long remSec = Math.floorMod(sec, secPer10000Years);
            LocalDateTime ldt = LocalDateTime.ofEpochSecond(remSec, 0, ZoneOffset.UTC);
            long y = ldt.getYear() + cycles * 10000L;
            if (y < 0) {
                out.buf.append('-');
                appendPaddedLong(out.buf, -y, 4);
            } else {
                if (y > 9999) out.buf.append('+');
                appendPaddedLong(out.buf, y, 4);
            }
            out.buf.append('-');
            appendPadded(out.buf, ldt.getMonthValue(), 2);
            out.buf.append('-');
            appendPadded(out.buf, ldt.getDayOfMonth(), 2);
            out.buf.append('T');
            appendPadded(out.buf, ldt.getHour(), 2);
            out.buf.append(':');
            appendPadded(out.buf, ldt.getMinute(), 2);
            out.buf.append(':');
            appendPadded(out.buf, ldt.getSecond(), 2);
            if (fracDigits == -2) {
                if (nano > 0) {
                    out.buf.append('.');
                    int div = (nano % 1_000_000 == 0) ? 1_000_000 : ((nano % 1_000 == 0) ? 1_000 : 1);
                    int w = (div == 1_000_000) ? 3 : ((div == 1_000) ? 6 : 9);
                    appendPadded(out.buf, nano / div, w);
                }
            } else if (fracDigits == -1) {
                if (nano > 0) {
                    out.buf.append('.');
                    String ns = String.valueOf(nano + 1_000_000_000).substring(1);
                    int end = 9;
                    while (end > 1 && ns.charAt(end - 1) == '0') end--;
                    out.buf.append(ns, 0, end);
                }
            } else if (fracDigits > 0) {
                out.buf.append('.');
                String ns = String.valueOf(nano + 1_000_000_000).substring(1);
                out.buf.append(ns, 0, fracDigits);
            }
            out.buf.append('Z');
            return true;
        }

        private static void appendPadded(StringBuilder b, int val, int width) {
            String s = Integer.toString(val);
            for (int i = s.length(); i < width; i++) b.append('0');
            b.append(s);
        }

        private static void appendPaddedLong(StringBuilder b, long val, int width) {
            String s = Long.toString(val);
            for (int i = s.length(); i < width; i++) b.append('0');
            b.append(s);
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            // Parse yyyy-MM-dd'T'HH:mm:ss[.nnnnnnnnn](Z|+HH:MM)
            int len = text.length();
            int cur = pos;
            if (cur >= len) return ~pos;
            int yearSign = 1;
            char c0 = text.charAt(cur);
            if (c0 == '-') { yearSign = -1; cur++; }
            else if (c0 == '+') { cur++; }
            int yStart = cur;
            long yearVal = 0;
            while (cur < len && text.charAt(cur) >= '0' && text.charAt(cur) <= '9') {
                yearVal = yearVal * 10 + (text.charAt(cur) - '0');
                cur++;
            }
            if (cur - yStart < 4 || cur - yStart > 10) return ~pos;
            int year = (int) (yearVal * yearSign);
            if (cur >= len || text.charAt(cur) != '-') return ~cur;
            cur++;
            int month = readFixed2(text, cur);
            if (month < 1 || month > 12) return ~cur;
            cur += 2;
            if (cur >= len || text.charAt(cur) != '-') return ~cur;
            cur++;
            int day = readFixed2(text, cur);
            if (day < 1 || day > 31) return ~cur;
            cur += 2;
            if (cur >= len || !in.charMatch(text.charAt(cur), 'T')) return ~cur;
            cur++;
            int hour = readFixed2(text, cur);
            if (hour < 0 || hour > 23) return ~cur;
            cur += 2;
            if (cur >= len || text.charAt(cur) != ':') return ~cur;
            cur++;
            int min = readFixed2(text, cur);
            if (min < 0 || min > 59) return ~cur;
            cur += 2;
            if (cur >= len || text.charAt(cur) != ':') return ~cur;
            cur++;
            int sec = readFixed2(text, cur);
            if (sec < 0 || sec > 60) return ~cur;
            cur += 2;
            boolean leap = false;
            if (sec == 60) {
                if (hour == 23 && min == 59) {
                    leap = true;
                    sec = 59;
                } else {
                    return ~(cur - 2);
                }
            }
            int nano = 0;
            if (cur < len && text.charAt(cur) == '.') {
                cur++;
                int nStart = cur;
                int digits = 0;
                while (cur < len && digits < 9 && text.charAt(cur) >= '0' && text.charAt(cur) <= '9') {
                    nano = nano * 10 + (text.charAt(cur) - '0');
                    cur++;
                    digits++;
                }
                if (digits == 0) return ~nStart;
                while (digits < 9) { nano *= 10; digits++; }
            }
            // Offset
            int offSec;
            if (cur < len && in.charMatch(text.charAt(cur), 'Z')) {
                offSec = 0;
                cur++;
            } else {
                int afterOff = OffsetStep.ISO_HMS.scan(in, text, cur);
                if (afterOff < 0) return ~cur;
                offSec = in.top().fields.remove(ChronoField.OFFSET_SECONDS).intValue();
                cur = afterOff;
            }
            try {
                LocalDateTime ldt = LocalDateTime.of(year, month, day, hour, min, sec, 0);
                long instSec = ldt.toEpochSecond(ZoneOffset.ofTotalSeconds(offSec));
                in.top().fields.put(ChronoField.INSTANT_SECONDS, instSec);
                in.top().fields.put(ChronoField.MICRO_OF_SECOND, (long) (nano / 1_000));
                in.top().fields.put(ChronoField.NANO_OF_SECOND, (long) nano);
                in.top().fields.put(ChronoField.MILLI_OF_SECOND, (long) (nano / 1_000_000));
                if (leap) in.top().leapSecond = true;
                return cur;
            } catch (DateTimeException ex) {
                return ~pos;
            }
        }

        private static int readFixed2(CharSequence text, int pos) {
            if (pos + 2 > text.length()) return -1;
            char a = text.charAt(pos);
            char b = text.charAt(pos + 1);
            if (a < '0' || a > '9' || b < '0' || b > '9') return -1;
            return (a - '0') * 10 + (b - '0');
        }

        @Override
        public String describe() { return "Instant()"; }
    }

    private static final class OffsetStep implements FormatStep {
        static final OffsetStep ISO_HMS = parseSpec("+HH:MM:ss", "Z");
        final String pattern;
        final String zeroText;
        final boolean singleHour;
        final boolean colon;
        final int minParts; // 1=H, 2=HM, 3=HMS
        final int maxParts; // 1=H, 2=HM, 3=HMS

        private OffsetStep(String pattern, String zeroText, boolean singleHour, boolean colon, int minParts, int maxParts) {
            this.pattern = pattern;
            this.zeroText = zeroText;
            this.singleHour = singleHour;
            this.colon = colon;
            this.minParts = minParts;
            this.maxParts = maxParts;
        }

        static OffsetStep parseSpec(String pattern, String zeroText) {
            return switch (pattern) {
                case "+HH" -> new OffsetStep(pattern, zeroText, false, false, 1, 1);
                case "+HHmm" -> new OffsetStep(pattern, zeroText, false, false, 1, 2);
                case "+HH:mm" -> new OffsetStep(pattern, zeroText, false, true, 1, 2);
                case "+HHMM" -> new OffsetStep(pattern, zeroText, false, false, 2, 2);
                case "+HH:MM" -> new OffsetStep(pattern, zeroText, false, true, 2, 2);
                case "+HHMMss" -> new OffsetStep(pattern, zeroText, false, false, 2, 3);
                case "+HH:MM:ss" -> new OffsetStep(pattern, zeroText, false, true, 2, 3);
                case "+HHMMSS" -> new OffsetStep(pattern, zeroText, false, false, 3, 3);
                case "+HH:MM:SS" -> new OffsetStep(pattern, zeroText, false, true, 3, 3);
                case "+HHmmss" -> new OffsetStep(pattern, zeroText, false, false, 1, 3);
                case "+HH:mm:ss" -> new OffsetStep(pattern, zeroText, false, true, 1, 3);
                case "+H" -> new OffsetStep(pattern, zeroText, true, false, 1, 1);
                case "+Hmm" -> new OffsetStep(pattern, zeroText, true, false, 1, 2);
                case "+H:mm" -> new OffsetStep(pattern, zeroText, true, true, 1, 2);
                case "+HMM" -> new OffsetStep(pattern, zeroText, true, false, 2, 2);
                case "+H:MM" -> new OffsetStep(pattern, zeroText, true, true, 2, 2);
                case "+HMMss" -> new OffsetStep(pattern, zeroText, true, false, 2, 3);
                case "+H:MM:ss" -> new OffsetStep(pattern, zeroText, true, true, 2, 3);
                case "+HMMSS" -> new OffsetStep(pattern, zeroText, true, false, 3, 3);
                case "+H:MM:SS" -> new OffsetStep(pattern, zeroText, true, true, 3, 3);
                case "+Hmmss" -> new OffsetStep(pattern, zeroText, true, false, 1, 3);
                case "+H:mm:ss" -> new OffsetStep(pattern, zeroText, true, true, 1, 3);
                default -> throw new IllegalArgumentException("Invalid zone offset pattern: " + pattern);
            };
        }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            Long boxed = out.readField(ChronoField.OFFSET_SECONDS);
            if (boxed == null) return false;
            int total = boxed.intValue();
            if (total == 0) {
                out.buf.append(zeroText);
                return true;
            }
            int abs = Math.abs(total);
            int h = abs / 3600;
            int m = (abs / 60) % 60;
            int s = abs % 60;
            out.buf.append(total < 0 ? '-' : '+');
            if (singleHour && h < 10) out.buf.append((char) ('0' + h));
            else {
                out.buf.append((char) ('0' + h / 10));
                out.buf.append((char) ('0' + h % 10));
            }
            if (minParts >= 2 || (maxParts >= 2 && (m > 0 || (maxParts >= 3 && s > 0)))) {
                if (colon) out.buf.append(':');
                out.buf.append((char) ('0' + m / 10));
                out.buf.append((char) ('0' + m % 10));
                if (minParts >= 3 || (maxParts >= 3 && s > 0)) {
                    if (colon) out.buf.append(':');
                    out.buf.append((char) ('0' + s / 10));
                    out.buf.append((char) ('0' + s % 10));
                }
            }
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            int len = text.length();
            if (!zeroText.isEmpty() && in.regionMatch(text, pos, zeroText, 0, zeroText.length())) {
                return in.recordField(ChronoField.OFFSET_SECONDS, 0L, pos, pos + zeroText.length());
            }
            if (pos >= len) return ~pos;
            char sign = text.charAt(pos);
            if (sign != '+' && sign != '-') {
                if (zeroText.isEmpty()) return in.recordField(ChronoField.OFFSET_SECONDS, 0L, pos, pos);
                return ~pos;
            }
            int cur = pos + 1;
            int h;
            if (singleHour && cur < len && isDigit(text.charAt(cur))) {
                if (cur + 1 < len && isDigit(text.charAt(cur + 1))) {
                    h = (text.charAt(cur) - '0') * 10 + (text.charAt(cur + 1) - '0');
                    cur += 2;
                } else {
                    h = text.charAt(cur) - '0';
                    cur++;
                }
            } else {
                h = twoDigits(text, cur);
                if (h < 0) return ~pos;
                cur += 2;
            }
            int m = 0;
            int s = 0;
            boolean canReadM = maxParts >= 2;
            boolean mustReadM = minParts >= 2 && in.strict;
            if (canReadM) {
                int tryPos = cur;
                boolean hasColon = tryPos < len && text.charAt(tryPos) == ':';
                if (colon && hasColon) tryPos++;
                else if (colon && mustReadM) return ~pos;
                int dm = (!colon || hasColon) ? twoDigits(text, tryPos) : -1;
                if (dm >= 0) {
                    m = dm;
                    cur = tryPos + 2;
                    if (maxParts >= 3) {
                        int tryPos2 = cur;
                        boolean hasColon2 = tryPos2 < len && text.charAt(tryPos2) == ':';
                        if (colon && hasColon2) tryPos2++;
                        int ds = (!colon || hasColon2) ? twoDigits(text, tryPos2) : -1;
                        if (ds >= 0) {
                            s = ds;
                            cur = tryPos2 + 2;
                        } else if (minParts >= 3 && in.strict) {
                            return ~pos;
                        }
                    }
                } else if (mustReadM) {
                    return ~pos;
                }
            }
            if (h > 18 || m > 59 || s > 59 || (h == 18 && (m > 0 || s > 0))) return ~pos;
            long total = (h * 3600L + m * 60L + s) * (sign == '-' ? -1L : 1L);
            return in.recordField(ChronoField.OFFSET_SECONDS, total, pos, cur);
        }

        private static boolean isDigit(char c) { return c >= '0' && c <= '9'; }

        private static int twoDigits(CharSequence t, int p) {
            if (p + 2 > t.length()) return -1;
            char a = t.charAt(p);
            char b = t.charAt(p + 1);
            if (!isDigit(a) || !isDigit(b)) return -1;
            return (a - '0') * 10 + (b - '0');
        }

        @Override
        public String describe() {
            return "Offset(" + pattern + ",'" + zeroText.replace("'", "''") + "')";
        }
    }

    private static final class LocalizedOffsetStep implements FormatStep {
        final TextStyle style;

        LocalizedOffsetStep(TextStyle style) { this.style = style; }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            Long boxed = out.readField(ChronoField.OFFSET_SECONDS);
            if (boxed == null) return false;
            int total = boxed.intValue();
            out.buf.append("GMT");
            if (total != 0) {
                int abs = Math.abs(total);
                int h = abs / 3600;
                int m = (abs / 60) % 60;
                int s = abs % 60;
                out.buf.append(total < 0 ? '-' : '+');
                if (style == TextStyle.FULL) {
                    out.buf.append((char) ('0' + h / 10)).append((char) ('0' + h % 10));
                    out.buf.append(':');
                    out.buf.append((char) ('0' + m / 10)).append((char) ('0' + m % 10));
                    if (s != 0) {
                        out.buf.append(':').append((char) ('0' + s / 10)).append((char) ('0' + s % 10));
                    }
                } else {
                    if (h >= 10) out.buf.append((char) ('0' + h / 10));
                    out.buf.append((char) ('0' + h % 10));
                    if (m != 0 || s != 0) {
                        out.buf.append(':').append((char) ('0' + m / 10)).append((char) ('0' + m % 10));
                        if (s != 0) out.buf.append(':').append((char) ('0' + s / 10)).append((char) ('0' + s % 10));
                    }
                }
            }
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            if (!in.regionMatch(text, pos, "GMT", 0, 3)) return ~pos;
            int cur = pos + 3;
            if (cur >= text.length()) return in.recordField(ChronoField.OFFSET_SECONDS, 0L, pos, cur);
            char c = text.charAt(cur);
            if (c != '+' && c != '-') return in.recordField(ChronoField.OFFSET_SECONDS, 0L, pos, cur);
            return OffsetStep.parseSpec("+H:mm:ss", "").scan(in, text, cur);
        }

        @Override
        public String describe() { return "LocalizedOffset(" + style + ")"; }
    }

    private static final class ZoneIdStep implements FormatStep {
        final boolean regionOnly;

        ZoneIdStep(boolean regionOnly) { this.regionOnly = regionOnly; }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            ZoneId z = out.readQuery(regionOnly ? TemporalQueries.zoneId() : TemporalQueries.zone());
            if (z == null) return false;
            if (regionOnly && z instanceof ZoneOffset) return false;
            out.buf.append(z.getId());
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            int len = text.length();
            if (pos >= len) return ~pos;
            char first = text.charAt(pos);
            if (!regionOnly && (first == '+' || first == '-')) {
                int end = OffsetStep.ISO_HMS.scan(in, text, pos);
                if (end < 0) return end;
                int offSec = in.top().fields.remove(ChronoField.OFFSET_SECONDS).intValue();
                in.top().zone = ZoneOffset.ofTotalSeconds(offSec);
                return end;
            }
            if (!regionOnly && in.charMatch(first, 'Z')) {
                if (pos + 1 == len || !isZoneChar(text.charAt(pos + 1))) {
                    in.top().zone = ZoneOffset.UTC;
                    return pos + 1;
                }
            }
            int cur = pos;
            while (cur < len && isZoneChar(text.charAt(cur))) cur++;
            if (cur == pos) return ~pos;
            String candidate = text.subSequence(pos, cur).toString();
            // Handle UTC+..., GMT+..., UT+...
            for (String prefix : new String[]{"UTC", "GMT", "UT"}) {
                if (candidate.startsWith(prefix)) {
                    if (candidate.length() == prefix.length()) {
                        in.top().zone = ZoneId.of(prefix);
                        return cur;
                    }
                    char next = candidate.charAt(prefix.length());
                    if (next == '+' || next == '-') {
                        try {
                            in.top().zone = ZoneId.of(candidate);
                            return cur;
                        } catch (DateTimeException ignored) {}
                    }
                }
            }
            try {
                ZoneId z = ZoneId.of(candidate);
                in.top().zone = z;
                return cur;
            } catch (DateTimeException ex) {
                return ~pos;
            }
        }

        private static boolean isZoneChar(char c) {
            return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9') || c == '/' || c == '_' || c == '-' || c == '+' || c == ':' || c == '.';
        }

        @Override
        public String describe() { return regionOnly ? "ZoneRegionId()" : "ZoneId()"; }
    }

    private static final class ZoneTextStep implements FormatStep {
        final TextStyle style;

        ZoneTextStep(TextStyle style) { this.style = style; }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            ZoneId z = out.readQuery(TemporalQueries.zone());
            if (z == null) return false;
            if (z instanceof ZoneOffset zo) {
                out.buf.append(zo.getId());
                return true;
            }
            boolean dst = false;
            if (out.target.isSupported(ChronoField.INSTANT_SECONDS)) {
                dst = z.getRules().isDaylightSavings(Instant.from(out.target));
            }
            out.buf.append(TextCatalog.zoneDisplayName(z.getId(), style, dst));
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            if (in.regionMatch(text, pos, "Coordinated Universal Time", 0, 26)) {
                in.top().zone = ZoneId.of("UTC");
                return pos + 26;
            }
            if (in.regionMatch(text, pos, "Greenwich Mean Time", 0, 19)) {
                in.top().zone = ZoneId.of("GMT");
                return pos + 19;
            }
            if (in.regionMatch(text, pos, "UTC", 0, 3)) {
                in.top().zone = ZoneId.of("UTC");
                return pos + 3;
            }
            if (in.regionMatch(text, pos, "GMT", 0, 3)) {
                in.top().zone = ZoneId.of("GMT");
                return pos + 3;
            }
            return new ZoneIdStep(false).scan(in, text, pos);
        }

        @Override
        public String describe() { return "ZoneText(" + style + ")"; }
    }

    private static final class ChronoStep implements FormatStep {
        final boolean text;

        ChronoStep(boolean text) { this.text = text; }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            Chronology c = out.readQuery(TemporalQueries.chronology());
            if (c == null) return false;
            out.buf.append(c.getId());
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            if (in.regionMatch(text, pos, "ISO", 0, 3)) {
                in.top().chrono = IsoChronology.INSTANCE;
                return pos + 3;
            }
            return ~pos;
        }

        @Override
        public String describe() { return text ? "ChronologyText()" : "ChronologyId()"; }
    }

    private static final class LocalizedStep implements FormatStep {
        final FormatStyle dateStyle;
        final FormatStyle timeStyle;

        LocalizedStep(FormatStyle dateStyle, FormatStyle timeStyle) {
            this.dateStyle = dateStyle;
            this.timeStyle = timeStyle;
        }

        private DateTimeFormatter resolve(Locale locale) {
            String pat = TextCatalog.localizedPattern(dateStyle, timeStyle, locale);
            return new DateTimeFormatterBuilder().appendPattern(pat).toFormatter(locale);
        }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            return resolve(out.locale).rootStep(false).emit(out, src);
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            return resolve(in.locale).rootStep(false).scan(in, text, pos);
        }

        @Override
        public String describe() {
            return "Localized(" + (dateStyle != null ? dateStyle : "") + "," + (timeStyle != null ? timeStyle : "") + ")";
        }
    }

    private static final class LocalizedWeekStep implements FormatStep {
        final char kind;
        final int count;

        LocalizedWeekStep(char kind, int count) {
            this.kind = kind;
            this.count = count;
        }

        private FormatStep resolve(Locale locale) {
            WeekFields wf = WeekFields.of(locale);
            return switch (kind) {
                case 'Y' -> {
                    TemporalField f = wf.weekBasedYear();
                    if (count == 2) yield new NumberStep(f, 2, 2, SignStyle.NOT_NEGATIVE, 2000, null);
                    yield new NumberStep(f, count, 19, count < 4 ? SignStyle.NORMAL : SignStyle.EXCEEDS_PAD, 0, null);
                }
                case 'w' -> new NumberStep(wf.weekOfWeekBasedYear(), count, 2, SignStyle.NOT_NEGATIVE, 0, null);
                case 'W' -> new NumberStep(wf.weekOfMonth(), 1, 2, SignStyle.NOT_NEGATIVE, 0, null);
                case 'e', 'c' -> new NumberStep(wf.dayOfWeek(), count, 2, SignStyle.NOT_NEGATIVE, 0, null);
                default -> throw new IllegalStateException();
            };
        }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            return resolve(out.locale).emit(out, src);
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            return resolve(in.locale).scan(in, text, pos);
        }

        @Override
        public String describe() {
            return "Localized(" + kind + "," + count + ")";
        }
    }

    private static final class DayPeriodStep implements FormatStep {
        final TextStyle style;

        DayPeriodStep(TextStyle style) { this.style = style; }

        @Override
        public boolean emit(FormatState out, TemporalAccessor src) {
            Long hod = out.readField(ChronoField.HOUR_OF_DAY);
            if (hod == null) return false;
            int h = hod.intValue();
            int m = out.target.isSupported(ChronoField.MINUTE_OF_HOUR) ? (int) out.target.getLong(ChronoField.MINUTE_OF_HOUR) : 0;
            int s = out.target.isSupported(ChronoField.SECOND_OF_MINUTE) ? (int) out.target.getLong(ChronoField.SECOND_OF_MINUTE) : 0;
            if (TextCatalog.isRoot(out.locale)) {
                out.buf.append(h < 12 ? "AM" : "PM");
                return true;
            }
            TextCatalog.requireSupportedLocale(out.locale);
            String label;
            if (h == 0 && m == 0 && s == 0) label = "midnight";
            else if (h == 12 && m == 0 && s == 0) label = "noon";
            else if (h >= 6 && h < 12) label = "in the morning";
            else if (h >= 12 && h < 18) label = "in the afternoon";
            else if (h >= 18 && h < 21) label = "in the evening";
            else label = "at night";
            out.buf.append(label);
            return true;
        }

        @Override
        public int scan(ScanState in, CharSequence text, int pos) {
            return ~pos;
        }

        @Override
        public String describe() { return "DayPeriod(" + style + ")"; }
    }
}
