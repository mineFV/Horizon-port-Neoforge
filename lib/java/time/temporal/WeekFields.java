package java.time.temporal;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

/** The model of java.time.temporal.WeekFields: week numbering parameterized by first day and min days. */
public final class WeekFields implements Serializable {
    public static final WeekFields ISO = new WeekFields(DayOfWeek.MONDAY, 4);
    public static final WeekFields SUNDAY_START = new WeekFields(DayOfWeek.SUNDAY, 1);
    public static final TemporalUnit WEEK_BASED_YEARS = IsoFields.WEEK_BASED_YEARS;

    private final DayOfWeek firstDayOfWeek;
    private final int minimalDays;

    private final TemporalField dayOfWeekField = new WeekField(0);
    private final TemporalField weekOfMonthField = new WeekField(1);
    private final TemporalField weekOfYearField = new WeekField(2);
    private final TemporalField weekOfWbyField = new WeekField(3);
    private final TemporalField wbyField = new WeekField(4);

    private WeekFields(DayOfWeek firstDayOfWeek, int minimalDays) {
        Objects.requireNonNull(firstDayOfWeek, "firstDayOfWeek");
        if (minimalDays < 1 || minimalDays > 7) throw new IllegalArgumentException("Minimal number of days is invalid");
        this.firstDayOfWeek = firstDayOfWeek;
        this.minimalDays = minimalDays;
    }

    public static WeekFields of(Locale locale) {
        Objects.requireNonNull(locale, "locale");
        String country = locale.getCountry();
        String lang = locale.getLanguage();
        if ("GB".equals(country) || "FR".equals(country) || "DE".equals(country) || "IT".equals(country)
                || "fr".equals(lang) || "de".equals(lang) || "it".equals(lang)) {
            return ISO;
        }
        return SUNDAY_START;
    }

    public static WeekFields of(DayOfWeek firstDayOfWeek, int minimalDaysInFirstWeek) {
        if (firstDayOfWeek == DayOfWeek.MONDAY && minimalDaysInFirstWeek == 4) return ISO;
        if (firstDayOfWeek == DayOfWeek.SUNDAY && minimalDaysInFirstWeek == 1) return SUNDAY_START;
        return new WeekFields(firstDayOfWeek, minimalDaysInFirstWeek);
    }

    public DayOfWeek getFirstDayOfWeek() { return firstDayOfWeek; }

    public int getMinimalDaysInFirstWeek() { return minimalDays; }

    public TemporalField dayOfWeek() { return dayOfWeekField; }

    public TemporalField weekOfMonth() { return weekOfMonthField; }

    public TemporalField weekOfYear() { return weekOfYearField; }

    public TemporalField weekOfWeekBasedYear() { return weekOfWbyField; }

    public TemporalField weekBasedYear() { return wbyField; }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof WeekFields wf && firstDayOfWeek == wf.firstDayOfWeek && minimalDays == wf.minimalDays;
    }

    @Override
    public int hashCode() {
        return firstDayOfWeek.ordinal() * 7 + minimalDays;
    }

    @Override
    public String toString() {
        return "WeekFields[".concat(firstDayOfWeek.toString()).concat(",").concat(Integer.toString(minimalDays)).concat("]");
    }

    private int localDow(int isoDow) {
        return Math.floorMod(isoDow - firstDayOfWeek.getValue(), 7) + 1;
    }

    private int firstWeekStartShift(int dayOfPeriod, int dow) {
        int day1Dow = Math.floorMod(dow - dayOfPeriod, 7) + 1;
        int firstWeekDays = 8 - day1Dow;
        return firstWeekDays >= minimalDays ? (day1Dow - 1 + 7) : (day1Dow - 1);
    }

    private int computeWeek(int dayOfPeriod, int dow) {
        return (dayOfPeriod - 1 + firstWeekStartShift(dayOfPeriod, dow)) / 7;
    }

    private int computeWeekBasedYear(LocalDate d) {
        int year = d.getYear();
        int dow = localDow(d.getDayOfWeek().getValue());
        int w = computeWeek(d.getDayOfYear(), dow);
        if (w == 0) return year - 1;
        int lastW = computeWeek(d.lengthOfYear(), localDow(d.withDayOfYear(d.lengthOfYear()).getDayOfWeek().getValue()));
        int endDow = localDow(d.withDayOfYear(d.lengthOfYear()).getDayOfWeek().getValue());
        if (w == lastW && (7 - endDow) >= minimalDays) return year + 1;
        return year;
    }

    private int computeWeekOfWby(LocalDate d) {
        int dow = localDow(d.getDayOfWeek().getValue());
        int w = computeWeek(d.getDayOfYear(), dow);
        if (w == 0) {
            LocalDate prevEnd = LocalDate.of(d.getYear() - 1, 12, 31);
            return computeWeek(prevEnd.getDayOfYear(), localDow(prevEnd.getDayOfWeek().getValue()));
        }
        int lastW = computeWeek(d.lengthOfYear(), localDow(d.withDayOfYear(d.lengthOfYear()).getDayOfWeek().getValue()));
        int endDow = localDow(d.withDayOfYear(d.lengthOfYear()).getDayOfWeek().getValue());
        if (w == lastW && (7 - endDow) >= minimalDays) return 1;
        return w;
    }

    private final class WeekField implements TemporalField {
        private final int kind; // 0=dow, 1=wom, 2=woy, 3=wowby, 4=wby

        WeekField(int kind) {
            this.kind = kind;
        }

        @Override
        public TemporalUnit getBaseUnit() {
            return switch (kind) {
                case 0 -> ChronoUnit.DAYS;
                case 4 -> WEEK_BASED_YEARS;
                default -> ChronoUnit.WEEKS;
            };
        }

        @Override
        public TemporalUnit getRangeUnit() {
            return switch (kind) {
                case 0 -> ChronoUnit.WEEKS;
                case 1 -> ChronoUnit.MONTHS;
                case 2 -> ChronoUnit.YEARS;
                case 3 -> WEEK_BASED_YEARS;
                default -> ChronoUnit.FOREVER;
            };
        }

        @Override
        public ValueRange range() {
            return switch (kind) {
                case 0 -> ValueRange.of(1, 7);
                case 1 -> ValueRange.of(0, 1, 4, 6);
                case 2 -> ValueRange.of(0, 1, 52, 54);
                case 3 -> ValueRange.of(1, 52, 53);
                default -> ChronoField.YEAR.range();
            };
        }

        @Override public boolean isDateBased() { return true; }
        @Override public boolean isTimeBased() { return false; }

        @Override
        public boolean isSupportedBy(TemporalAccessor t) {
            return t.isSupported(ChronoField.EPOCH_DAY);
        }

        @Override
        public ValueRange rangeRefinedBy(TemporalAccessor t) {
            if (kind == 0) return ValueRange.of(1, 7);
            if (kind == 4) return ChronoField.YEAR.range();
            LocalDate d = LocalDate.from(t);
            int dow = localDow(d.getDayOfWeek().getValue());
            if (kind == 1) {
                int minW = computeWeek(1, localDow(d.withDayOfMonth(1).getDayOfWeek().getValue()));
                int maxW = computeWeek(d.lengthOfMonth(), localDow(d.withDayOfMonth(d.lengthOfMonth()).getDayOfWeek().getValue()));
                return ValueRange.of(minW, maxW);
            }
            if (kind == 2) {
                int minW = computeWeek(1, localDow(d.withDayOfYear(1).getDayOfWeek().getValue()));
                int maxW = computeWeek(d.lengthOfYear(), localDow(d.withDayOfYear(d.lengthOfYear()).getDayOfWeek().getValue()));
                return ValueRange.of(minW, maxW);
            }
            return IsoFields.WEEK_OF_WEEK_BASED_YEAR.rangeRefinedBy(d);
        }

        @Override
        public long getFrom(TemporalAccessor t) {
            LocalDate d = LocalDate.from(t);
            int dow = localDow(d.getDayOfWeek().getValue());
            return switch (kind) {
                case 0 -> dow;
                case 1 -> computeWeek(d.getDayOfMonth(), dow);
                case 2 -> computeWeek(d.getDayOfYear(), dow);
                case 3 -> computeWeekOfWby(d);
                default -> computeWeekBasedYear(d);
            };
        }

        @Override
        @SuppressWarnings("unchecked")
        public <R extends Temporal> R adjustInto(R t, long newValue) {
            long cur = getFrom(t);
            if (kind == 0) return (R) t.plus(newValue - cur, ChronoUnit.DAYS);
            if (kind == 4) return IsoFields.WEEK_BASED_YEAR.adjustInto(t, newValue);
            return (R) t.plus(newValue - cur, ChronoUnit.WEEKS);
        }

        @Override
        public String toString() {
            String prefix = switch (kind) {
                case 0 -> "DayOfWeek";
                case 1 -> "WeekOfMonth";
                case 2 -> "WeekOfYear";
                case 3 -> "WeekOfWeekBasedYear";
                default -> "WeekBasedYear";
            };
            return prefix.concat("[").concat(WeekFields.this.toString()).concat("]");
        }
    }
}
