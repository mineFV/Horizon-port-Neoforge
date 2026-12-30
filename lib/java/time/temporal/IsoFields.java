package java.time.temporal;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.Year;

/** The model of java.time.temporal.IsoFields: ISO quarters and ISO-8601 week-based years. */
public final class IsoFields {
    private static final int[] QUARTER_DAYS = {0, 90, 181, 273, 0, 91, 182, 274};

    private IsoFields() {}

    public static final TemporalField DAY_OF_QUARTER = Field.DAY_OF_QUARTER;
    public static final TemporalField QUARTER_OF_YEAR = Field.QUARTER_OF_YEAR;
    public static final TemporalField WEEK_OF_WEEK_BASED_YEAR = Field.WEEK_OF_WEEK_BASED_YEAR;
    public static final TemporalField WEEK_BASED_YEAR = Field.WEEK_BASED_YEAR;
    public static final TemporalUnit WEEK_BASED_YEARS = Unit.WEEK_BASED_YEARS;
    public static final TemporalUnit QUARTER_YEARS = Unit.QUARTER_YEARS;

    private static int weeksInWeekBasedYear(int wby) {
        LocalDate jan1 = LocalDate.of(wby, 1, 1);
        DayOfWeek dow = jan1.getDayOfWeek();
        return (dow == DayOfWeek.THURSDAY || (dow == DayOfWeek.WEDNESDAY && jan1.isLeapYear())) ? 53 : 52;
    }

    private static int weekOfYear(LocalDate d) {
        int dow0 = d.getDayOfWeek().ordinal();
        int doy0 = d.getDayOfYear() - 1;
        int thu = doy0 + (3 - dow0);
        int week = thu / 7;
        int firstMon = thu - week * 7 - 3;
        if (firstMon < -3) firstMon += 7;
        if (doy0 < firstMon) return weeksInWeekBasedYear(d.getYear() - 1);
        int w = ((doy0 - firstMon) / 7) + 1;
        if (w == 53 && !(firstMon == -3 || (firstMon == -2 && d.isLeapYear()))) w = 1;
        return w;
    }

    private static int weekBasedYear(LocalDate d) {
        int year = d.getYear();
        int doy = d.getDayOfYear();
        if (doy <= 3) {
            int dow = d.getDayOfWeek().ordinal();
            if (doy - dow < -2) year--;
        } else if (doy >= 363) {
            int dow = d.getDayOfWeek().ordinal();
            doy = doy - 363 - (d.isLeapYear() ? 1 : 0);
            if (doy - dow >= 0) year++;
        }
        return year;
    }

    private enum Field implements TemporalField {
        DAY_OF_QUARTER("DayOfQuarter", ChronoUnit.DAYS, Unit.QUARTER_YEARS, ValueRange.of(1, 90, 92)) {
            @Override
            public ValueRange rangeRefinedBy(TemporalAccessor t) {
                if (!isSupportedBy(t)) throw new UnsupportedTemporalTypeException("Unsupported field: DayOfQuarter");
                long q = t.getLong(QUARTER_OF_YEAR);
                if (q == 1) return Year.isLeap(t.getLong(ChronoField.YEAR)) ? ValueRange.of(1, 91) : ValueRange.of(1, 90);
                if (q == 2) return ValueRange.of(1, 91);
                return ValueRange.of(1, 92);
            }

            @Override
            public long getFrom(TemporalAccessor t) {
                int doy = t.get(ChronoField.DAY_OF_YEAR);
                int moy = t.get(ChronoField.MONTH_OF_YEAR);
                long y = t.getLong(ChronoField.YEAR);
                return doy - QUARTER_DAYS[((moy - 1) / 3) + (Year.isLeap(y) ? 4 : 0)];
            }

            @Override
            @SuppressWarnings("unchecked")
            public <R extends Temporal> R adjustInto(R t, long newValue) {
                long cur = getFrom(t);
                range().checkValidValue(newValue, this);
                return (R) t.with(ChronoField.DAY_OF_YEAR, t.getLong(ChronoField.DAY_OF_YEAR) + (newValue - cur));
            }
        },
        QUARTER_OF_YEAR("QuarterOfYear", Unit.QUARTER_YEARS, ChronoUnit.YEARS, ValueRange.of(1, 4)) {
            @Override
            public ValueRange rangeRefinedBy(TemporalAccessor t) { return range(); }

            @Override
            public long getFrom(TemporalAccessor t) {
                return (t.getLong(ChronoField.MONTH_OF_YEAR) + 2) / 3;
            }

            @Override
            @SuppressWarnings("unchecked")
            public <R extends Temporal> R adjustInto(R t, long newValue) {
                long cur = getFrom(t);
                range().checkValidValue(newValue, this);
                return (R) t.with(ChronoField.MONTH_OF_YEAR, t.getLong(ChronoField.MONTH_OF_YEAR) + (newValue - cur) * 3);
            }
        },
        WEEK_OF_WEEK_BASED_YEAR("WeekOfWeekBasedYear", ChronoUnit.WEEKS, Unit.WEEK_BASED_YEARS, ValueRange.of(1, 52, 53)) {
            @Override
            public ValueRange rangeRefinedBy(TemporalAccessor t) {
                return ValueRange.of(1, weeksInWeekBasedYear(weekBasedYear(LocalDate.from(t))));
            }

            @Override
            public long getFrom(TemporalAccessor t) {
                return weekOfYear(LocalDate.from(t));
            }

            @Override
            @SuppressWarnings("unchecked")
            public <R extends Temporal> R adjustInto(R t, long newValue) {
                range().checkValidValue(newValue, this);
                return (R) t.plus(Math.subtractExact(newValue, getFrom(t)), ChronoUnit.WEEKS);
            }
        },
        WEEK_BASED_YEAR("WeekBasedYear", Unit.WEEK_BASED_YEARS, ChronoUnit.FOREVER, ChronoField.YEAR.range()) {
            @Override
            public ValueRange rangeRefinedBy(TemporalAccessor t) { return range(); }

            @Override
            public long getFrom(TemporalAccessor t) {
                return weekBasedYear(LocalDate.from(t));
            }

            @Override
            @SuppressWarnings("unchecked")
            public <R extends Temporal> R adjustInto(R t, long newValue) {
                int target = range().checkValidIntValue(newValue, this);
                LocalDate d = LocalDate.from(t);
                int w = weekOfYear(d);
                int maxW = weeksInWeekBasedYear(target);
                if (w > maxW) w = maxW;
                LocalDate res = LocalDate.of(target, 1, 4);
                res = res.plusDays((w - 1L) * 7L + (d.getDayOfWeek().getValue() - res.getDayOfWeek().getValue()));
                return (R) t.with(res);
            }
        };

        private final String name;
        private final TemporalUnit base;
        private final TemporalUnit rangeUnit;
        private final ValueRange range;

        Field(String name, TemporalUnit base, TemporalUnit rangeUnit, ValueRange range) {
            this.name = name;
            this.base = base;
            this.rangeUnit = rangeUnit;
            this.range = range;
        }

        @Override public TemporalUnit getBaseUnit() { return base; }
        @Override public TemporalUnit getRangeUnit() { return rangeUnit; }
        @Override public ValueRange range() { return range; }
        @Override public boolean isDateBased() { return true; }
        @Override public boolean isTimeBased() { return false; }
        @Override public boolean isSupportedBy(TemporalAccessor t) {
            return t.isSupported(ChronoField.EPOCH_DAY);
        }
        @Override public String toString() { return name; }
    }

    private enum Unit implements TemporalUnit {
        WEEK_BASED_YEARS("WeekBasedYears", Duration.ofSeconds(31556952L)),
        QUARTER_YEARS("QuarterYears", Duration.ofSeconds(31556952L / 4L));

        private final String name;
        private final Duration duration;

        Unit(String name, Duration duration) {
            this.name = name;
            this.duration = duration;
        }

        @Override public Duration getDuration() { return duration; }
        @Override public boolean isDurationEstimated() { return true; }
        @Override public boolean isDateBased() { return true; }
        @Override public boolean isTimeBased() { return false; }
        @Override public boolean isSupportedBy(Temporal t) { return t.isSupported(ChronoField.EPOCH_DAY); }

        @Override
        @SuppressWarnings("unchecked")
        public <R extends Temporal> R addTo(R temporal, long amount) {
            return switch (this) {
                case WEEK_BASED_YEARS -> (R) temporal.with(WEEK_BASED_YEAR, Math.addExact(temporal.getLong(WEEK_BASED_YEAR), amount));
                case QUARTER_YEARS -> (R) temporal.plus(amount / 4, ChronoUnit.YEARS).plus((amount % 4) * 3, ChronoUnit.MONTHS);
            };
        }

        @Override
        public long between(Temporal t1, Temporal t2) {
            return switch (this) {
                case WEEK_BASED_YEARS -> Math.subtractExact(t2.getLong(WEEK_BASED_YEAR), t1.getLong(WEEK_BASED_YEAR));
                case QUARTER_YEARS -> t1.until(t2, ChronoUnit.MONTHS) / 3;
            };
        }

        @Override public String toString() { return name; }
    }
}
