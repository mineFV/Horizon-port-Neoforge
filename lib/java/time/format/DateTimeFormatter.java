package java.time.format;

import java.io.IOException;
import java.text.Format;
import java.text.ParsePosition;
import java.time.DateTimeException;
import java.time.Period;
import java.time.ZoneId;
import java.time.chrono.Chronology;
import java.time.chrono.IsoChronology;
import java.time.temporal.ChronoField;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQuery;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** The model of java.time.format.DateTimeFormatter. */
public final class DateTimeFormatter {
    static final TemporalQuery<Period> EXCESS_DAYS_QUERY = t ->
            t instanceof ResolvedTemporal rt ? rt.excessDays : Period.ZERO;

    static final TemporalQuery<Boolean> LEAP_SECOND_QUERY = t ->
            t instanceof ResolvedTemporal rt ? Boolean.valueOf(rt.leapSecond) : Boolean.FALSE;

    public static final DateTimeFormatter ISO_LOCAL_DATE = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4, 10, SignStyle.EXCEEDS_PAD)
            .appendLiteral('-')
            .appendValue(ChronoField.MONTH_OF_YEAR, 2)
            .appendLiteral('-')
            .appendValue(ChronoField.DAY_OF_MONTH, 2)
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, IsoChronology.INSTANCE);

    public static final DateTimeFormatter ISO_OFFSET_DATE = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .append(ISO_LOCAL_DATE)
            .appendOffsetId()
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, IsoChronology.INSTANCE);

    public static final DateTimeFormatter ISO_DATE = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .append(ISO_LOCAL_DATE)
            .optionalStart()
            .appendOffsetId()
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, IsoChronology.INSTANCE);

    public static final DateTimeFormatter ISO_LOCAL_TIME = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.HOUR_OF_DAY, 2)
            .appendLiteral(':')
            .appendValue(ChronoField.MINUTE_OF_HOUR, 2)
            .optionalStart()
            .appendLiteral(':')
            .appendValue(ChronoField.SECOND_OF_MINUTE, 2)
            .optionalStart()
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, null);

    public static final DateTimeFormatter ISO_OFFSET_TIME = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .append(ISO_LOCAL_TIME)
            .appendOffsetId()
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, null);

    public static final DateTimeFormatter ISO_TIME = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .append(ISO_LOCAL_TIME)
            .optionalStart()
            .appendOffsetId()
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, null);

    public static final DateTimeFormatter ISO_LOCAL_DATE_TIME = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .append(ISO_LOCAL_DATE)
            .appendLiteral('T')
            .append(ISO_LOCAL_TIME)
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, IsoChronology.INSTANCE);

    public static final DateTimeFormatter ISO_OFFSET_DATE_TIME = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .append(ISO_LOCAL_DATE_TIME)
            .parseLenient()
            .appendOffsetId()
            .parseStrict()
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, IsoChronology.INSTANCE);

    public static final DateTimeFormatter ISO_ZONED_DATE_TIME = new DateTimeFormatterBuilder()
            .append(ISO_OFFSET_DATE_TIME)
            .optionalStart()
            .appendLiteral('[')
            .parseCaseSensitive()
            .appendZoneRegionId()
            .appendLiteral(']')
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, IsoChronology.INSTANCE);

    public static final DateTimeFormatter ISO_DATE_TIME = new DateTimeFormatterBuilder()
            .append(ISO_LOCAL_DATE_TIME)
            .optionalStart()
            .appendOffsetId()
            .optionalStart()
            .appendLiteral('[')
            .parseCaseSensitive()
            .appendZoneRegionId()
            .appendLiteral(']')
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, IsoChronology.INSTANCE);

    public static final DateTimeFormatter ISO_ORDINAL_DATE = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendValue(ChronoField.YEAR, 4, 10, SignStyle.EXCEEDS_PAD)
            .appendLiteral('-')
            .appendValue(ChronoField.DAY_OF_YEAR, 3)
            .optionalStart()
            .appendOffsetId()
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, IsoChronology.INSTANCE);

    public static final DateTimeFormatter ISO_WEEK_DATE = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendValue(IsoFields.WEEK_BASED_YEAR, 4, 10, SignStyle.EXCEEDS_PAD)
            .appendLiteral("-W")
            .appendValue(IsoFields.WEEK_OF_WEEK_BASED_YEAR, 2)
            .appendLiteral('-')
            .appendValue(ChronoField.DAY_OF_WEEK, 1)
            .optionalStart()
            .appendOffsetId()
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, IsoChronology.INSTANCE);

    public static final DateTimeFormatter ISO_INSTANT = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendInstant()
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, null);

    public static final DateTimeFormatter BASIC_ISO_DATE = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendValue(ChronoField.YEAR, 4)
            .appendValue(ChronoField.MONTH_OF_YEAR, 2)
            .appendValue(ChronoField.DAY_OF_MONTH, 2)
            .optionalStart()
            .parseLenient()
            .appendOffset("+HHMMss", "Z")
            .parseStrict()
            .buildFormatter(Locale.ROOT, ResolverStyle.STRICT, IsoChronology.INSTANCE);

    public static final DateTimeFormatter RFC_1123_DATE_TIME = buildRfc1123();

    private static DateTimeFormatter buildRfc1123() {
        Map<Long, String> dow = new HashMap<>();
        dow.put(1L, "Mon"); dow.put(2L, "Tue"); dow.put(3L, "Wed"); dow.put(4L, "Thu");
        dow.put(5L, "Fri"); dow.put(6L, "Sat"); dow.put(7L, "Sun");
        Map<Long, String> moy = new HashMap<>();
        moy.put(1L, "Jan"); moy.put(2L, "Feb"); moy.put(3L, "Mar"); moy.put(4L, "Apr");
        moy.put(5L, "May"); moy.put(6L, "Jun"); moy.put(7L, "Jul"); moy.put(8L, "Aug");
        moy.put(9L, "Sep"); moy.put(10L, "Oct"); moy.put(11L, "Nov"); moy.put(12L, "Dec");
        return new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .parseLenient()
                .optionalStart()
                .appendText(ChronoField.DAY_OF_WEEK, dow)
                .appendLiteral(", ")
                .optionalEnd()
                .appendValue(ChronoField.DAY_OF_MONTH, 1, 2, SignStyle.NOT_NEGATIVE)
                .appendLiteral(' ')
                .appendText(ChronoField.MONTH_OF_YEAR, moy)
                .appendLiteral(' ')
                .appendValue(ChronoField.YEAR, 4)
                .appendLiteral(' ')
                .appendValue(ChronoField.HOUR_OF_DAY, 2)
                .appendLiteral(':')
                .appendValue(ChronoField.MINUTE_OF_HOUR, 2)
                .optionalStart()
                .appendLiteral(':')
                .appendValue(ChronoField.SECOND_OF_MINUTE, 2)
                .optionalEnd()
                .appendLiteral(' ')
                .appendOffset("+HHMM", "GMT")
                .buildFormatter(Locale.ROOT, ResolverStyle.SMART, IsoChronology.INSTANCE);
    }

    private final DateTimeFormatterBuilder.StepSequence root;
    private final Locale locale;
    private final DecimalStyle decimalStyle;
    private final ResolverStyle resolverStyle;
    private final Set<TemporalField> resolverFields;
    private final Chronology chrono;
    private final ZoneId zone;

    DateTimeFormatter(
            DateTimeFormatterBuilder.StepSequence root,
            Locale locale,
            DecimalStyle decimalStyle,
            ResolverStyle resolverStyle,
            Set<TemporalField> resolverFields,
            Chronology chrono,
            ZoneId zone) {
        this.root = root;
        this.locale = locale;
        this.decimalStyle = decimalStyle;
        this.resolverStyle = resolverStyle;
        this.resolverFields = resolverFields;
        this.chrono = chrono;
        this.zone = zone;
    }

    public static DateTimeFormatter ofPattern(String pattern) {
        return new DateTimeFormatterBuilder().appendPattern(pattern).toFormatter();
    }

    public static DateTimeFormatter ofPattern(String pattern, Locale locale) {
        return new DateTimeFormatterBuilder().appendPattern(pattern).toFormatter(locale);
    }

    public static DateTimeFormatter ofLocalizedDate(FormatStyle dateStyle) {
        Objects.requireNonNull(dateStyle, "dateStyle");
        return new DateTimeFormatterBuilder().appendLocalized(dateStyle, null)
                .buildFormatter(Locale.ROOT, ResolverStyle.SMART, IsoChronology.INSTANCE);
    }

    public static DateTimeFormatter ofLocalizedTime(FormatStyle timeStyle) {
        Objects.requireNonNull(timeStyle, "timeStyle");
        return new DateTimeFormatterBuilder().appendLocalized(null, timeStyle)
                .buildFormatter(Locale.ROOT, ResolverStyle.SMART, IsoChronology.INSTANCE);
    }

    public static DateTimeFormatter ofLocalizedDateTime(FormatStyle dateTimeStyle) {
        Objects.requireNonNull(dateTimeStyle, "dateTimeStyle");
        return new DateTimeFormatterBuilder().appendLocalized(dateTimeStyle, dateTimeStyle)
                .buildFormatter(Locale.ROOT, ResolverStyle.SMART, IsoChronology.INSTANCE);
    }

    public static DateTimeFormatter ofLocalizedDateTime(FormatStyle dateStyle, FormatStyle timeStyle) {
        Objects.requireNonNull(dateStyle, "dateStyle");
        Objects.requireNonNull(timeStyle, "timeStyle");
        return new DateTimeFormatterBuilder().appendLocalized(dateStyle, timeStyle)
                .buildFormatter(Locale.ROOT, ResolverStyle.SMART, IsoChronology.INSTANCE);
    }

    public static TemporalQuery<Period> parsedExcessDays() {
        return EXCESS_DAYS_QUERY;
    }

    public static TemporalQuery<Boolean> parsedLeapSecond() {
        return LEAP_SECOND_QUERY;
    }

    DateTimeFormatterBuilder.StepSequence rootStep(boolean optional) {
        return root.withOptional(optional);
    }

    public Locale getLocale() { return locale; }

    public DateTimeFormatter withLocale(Locale locale) {
        Objects.requireNonNull(locale, "locale");
        return this.locale.equals(locale) ? this
                : new DateTimeFormatter(root, locale, decimalStyle, resolverStyle, resolverFields, chrono, zone);
    }

    public DateTimeFormatter localizedBy(Locale locale) {
        Objects.requireNonNull(locale, "locale");
        return new DateTimeFormatter(root, locale, DecimalStyle.of(locale), resolverStyle, resolverFields, IsoChronology.INSTANCE, zone);
    }

    public DecimalStyle getDecimalStyle() { return decimalStyle; }

    public DateTimeFormatter withDecimalStyle(DecimalStyle decimalStyle) {
        Objects.requireNonNull(decimalStyle, "decimalStyle");
        return this.decimalStyle.equals(decimalStyle) ? this
                : new DateTimeFormatter(root, locale, decimalStyle, resolverStyle, resolverFields, chrono, zone);
    }

    public Chronology getChronology() { return chrono; }

    public DateTimeFormatter withChronology(Chronology chrono) {
        return Objects.equals(this.chrono, chrono) ? this
                : new DateTimeFormatter(root, locale, decimalStyle, resolverStyle, resolverFields, chrono, zone);
    }

    public ZoneId getZone() { return zone; }

    public DateTimeFormatter withZone(ZoneId zone) {
        return Objects.equals(this.zone, zone) ? this
                : new DateTimeFormatter(root, locale, decimalStyle, resolverStyle, resolverFields, chrono, zone);
    }

    public ResolverStyle getResolverStyle() { return resolverStyle; }

    public DateTimeFormatter withResolverStyle(ResolverStyle resolverStyle) {
        Objects.requireNonNull(resolverStyle, "resolverStyle");
        return this.resolverStyle == resolverStyle ? this
                : new DateTimeFormatter(root, locale, decimalStyle, resolverStyle, resolverFields, chrono, zone);
    }

    public Set<TemporalField> getResolverFields() { return resolverFields; }

    public DateTimeFormatter withResolverFields(TemporalField... resolverFields) {
        Set<TemporalField> set = null;
        if (resolverFields != null) {
            set = new HashSet<>();
            Collections.addAll(set, resolverFields);
            set = Collections.unmodifiableSet(set);
        }
        return withResolverFields(set);
    }

    public DateTimeFormatter withResolverFields(Set<TemporalField> resolverFields) {
        if (Objects.equals(this.resolverFields, resolverFields)) return this;
        Set<TemporalField> copy = resolverFields == null ? null : Collections.unmodifiableSet(new HashSet<>(resolverFields));
        return new DateTimeFormatter(root, locale, decimalStyle, resolverStyle, copy, chrono, zone);
    }

    public String format(TemporalAccessor temporal) {
        StringBuilder b = new StringBuilder(32);
        formatTo(temporal, b);
        return b.toString();
    }

    public void formatTo(TemporalAccessor temporal, Appendable appendable) {
        Objects.requireNonNull(temporal, "temporal");
        Objects.requireNonNull(appendable, "appendable");
        FormatState state = new FormatState(temporal, this);
        root.emit(state, temporal);
        try {
            appendable.append(state.buf);
        } catch (IOException ex) {
            throw new DateTimeException(ex.getMessage(), ex);
        }
    }

    public TemporalAccessor parse(CharSequence text) {
        Objects.requireNonNull(text, "text");
        return runParse(text, null);
    }

    public TemporalAccessor parse(CharSequence text, ParsePosition position) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(position, "position");
        return runParse(text, position);
    }

    public <T> T parse(CharSequence text, TemporalQuery<T> query) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(query, "query");
        try {
            return runParse(text, null).query(query);
        } catch (DateTimeParseException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw makeParseError(text, ex);
        }
    }

    public TemporalAccessor parseBest(CharSequence text, TemporalQuery<?>... queries) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(queries, "queries");
        if (queries.length < 2) {
            throw new IllegalArgumentException("At least two queries must be specified");
        }
        TemporalAccessor resolved = runParse(text, null);
        for (TemporalQuery<?> q : queries) {
            try {
                return (TemporalAccessor) resolved.query(q);
            } catch (RuntimeException ignored) {}
        }
        throw new DateTimeException("Unable to convert parsed text using any of the specified queries");
    }

    public TemporalAccessor parseUnresolved(CharSequence text, ParsePosition position) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(position, "position");
        ScanState state = runRawScan(text, position);
        if (state == null) return null;
        return new ResolvedTemporal(state.top(), chrono, zone).asRawView();
    }

    private ScanState runRawScan(CharSequence text, ParsePosition pos) {
        int start = pos.getIndex();
        if (start < 0 || start > text.length()) {
            throw new StringIndexOutOfBoundsException("Index " + start + " out of bounds for length " + text.length());
        }
        ScanState state = new ScanState(this);
        int end = root.scan(state, text, start);
        if (end < 0) {
            pos.setErrorIndex(~end);
            return null;
        }
        pos.setIndex(end);
        return state;
    }

    private ResolvedTemporal runParse(CharSequence text, ParsePosition pos) {
        ParsePosition p = pos != null ? pos : new ParsePosition(0);
        ScanState state = runRawScan(text, p);
        if (state == null || (pos == null && p.getIndex() < text.length())) {
            String abbr = text.length() > 64 ? text.subSequence(0, 64) + "..." : text.toString();
            if (p.getErrorIndex() >= 0) {
                throw new DateTimeParseException("Text '" + abbr + "' could not be parsed at index " + p.getErrorIndex(), text, p.getErrorIndex());
            }
            throw new DateTimeParseException("Text '" + abbr + "' could not be parsed, unparsed text found at index " + p.getIndex(), text, p.getIndex());
        }
        ResolvedTemporal rt = new ResolvedTemporal(state.top(), chrono, zone);
        try {
            rt.settle(resolverStyle, resolverFields);
        } catch (RuntimeException ex) {
            throw makeParseError(text, ex);
        }
        return rt;
    }

    private static DateTimeParseException makeParseError(CharSequence text, RuntimeException cause) {
        String abbr = text.length() > 64 ? text.subSequence(0, 64) + "..." : text.toString();
        return new DateTimeParseException("Text '" + abbr + "' could not be parsed: " + cause.getMessage(), text, 0, cause);
    }

    public Format toFormat() {
        return toFormat(null);
    }

    public Format toFormat(TemporalQuery<?> parseQuery) {
        return new ClassicFormat(this, parseQuery);
    }

    private static final class ClassicFormat extends Format {
        private final DateTimeFormatter fmt;
        private final TemporalQuery<?> parseQuery;

        ClassicFormat(DateTimeFormatter fmt, TemporalQuery<?> parseQuery) {
            this.fmt = fmt;
            this.parseQuery = parseQuery;
        }

        @Override
        public StringBuffer format(Object obj, StringBuffer toAppendTo, java.text.FieldPosition pos) {
            Objects.requireNonNull(obj, "obj");
            Objects.requireNonNull(toAppendTo, "toAppendTo");
            if (!(obj instanceof TemporalAccessor ta)) {
                throw new IllegalArgumentException("Format target must implement TemporalAccessor");
            }
            if (pos != null) {
                pos.setBeginIndex(0);
                pos.setEndIndex(0);
            }
            fmt.formatTo(ta, toAppendTo);
            return toAppendTo;
        }

        @Override
        public Object parseObject(String text, ParsePosition pos) {
            Objects.requireNonNull(text, "text");
            Objects.requireNonNull(pos, "pos");
            try {
                TemporalAccessor ta = fmt.parse(text, pos);
                return parseQuery == null ? ta : ta.query(parseQuery);
            } catch (DateTimeParseException ex) {
                pos.setErrorIndex(ex.getErrorIndex());
                return null;
            }
        }
    }

    @Override
    public String toString() {
        String desc = root.describe();
        return desc.startsWith("[") ? desc : desc;
    }
}
