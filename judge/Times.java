package judge;

import java.text.DateFormatSymbols;
import java.text.FieldPosition;
import java.text.Format;
import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.Period;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.chrono.IsoChronology;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.DecimalStyle;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.TemporalQueries;
import java.time.temporal.ValueRange;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.stream.Collectors;

public final class Times {
    private static final int KINDS = 50;

    private Times() {}

    @FunctionalInterface
    private interface Action {
        Object run() throws Exception;
    }

    private static final class Rng {
        private long s;

        Rng(int seed) {
            this.s = ((long) seed * 0x9E3779B97F4A7C15L) ^ 0xBF58476D1CE4E5B9L;
        }

        long nextLong() {
            long z = (s += 0x9E3779B97F4A7C15L);
            z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
            z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
            return z ^ (z >>> 31);
        }

        int nextInt(int bound) {
            return Math.floorMod(nextLong(), bound);
        }

        int range(int lo, int hi) {
            return lo + nextInt(hi - lo + 1);
        }

        boolean nextBool() {
            return (nextLong() & 1L) != 0;
        }

        <T> T pick(T[] arr) {
            return arr[nextInt(arr.length)];
        }
    }

    private static void rec(StringBuilder sb, String tag, Action act) {
        sb.append(tag).append('=');
        try {
            Object v = act.run();
            sb.append(v);
        } catch (Throwable t) {
            sb.append("EXC:").append(t.getClass().getSimpleName());
            if (t instanceof DateTimeParseException dtpe) {
                sb.append('[').append(dtpe.getErrorIndex()).append(',')
                  .append(dtpe.getParsedString()).append(']');
            } else if (t instanceof ParseException pe) {
                sb.append('[').append(pe.getErrorOffset()).append(']');
            }
        }
        sb.append('\n');
    }

    private static LocalDate randDate(Rng r) {
        int c = r.nextInt(10);
        if (c == 0) return LocalDate.EPOCH;
        if (c == 1) return LocalDate.of(2000, 2, 29);
        if (c == 2) return LocalDate.of(1900, 2, 28);
        if (c == 3) return LocalDate.of(2024, 12, 31);
        if (c == 4) return LocalDate.of(-44, 3, 15);
        int y = r.range(1970, 2100);
        int m = r.range(1, 12);
        int d = r.range(1, Month.of(m).length(Year.isLeap(y)));
        return LocalDate.of(y, m, d);
    }

    private static LocalTime randTime(Rng r) {
        int c = r.nextInt(8);
        if (c == 0) return LocalTime.MIDNIGHT;
        if (c == 1) return LocalTime.NOON;
        if (c == 2) return LocalTime.MIN;
        if (c == 3) return LocalTime.MAX;
        return LocalTime.of(r.range(0, 23), r.range(0, 59), r.range(0, 59),
                r.nextBool() ? 0 : r.range(0, 999_999_999));
    }

    private static ZoneOffset randOffset(Rng r) {
        int[] secs = {0, 3600, -3600, 19800, -14400, 45900, -43200, 64800, -64800, 12345, -54321};
        return ZoneOffset.ofTotalSeconds(secs[r.nextInt(secs.length)]);
    }

    private static ZoneId randZone(Rng r) {
        String[] ids = {"UTC", "Z", "+00:00", "+02:00", "-05:30", "+09:00", "UTC+03:00", "GMT-04:00", "UT+01:30"};
        return ZoneId.of(ids[r.nextInt(ids.length)]);
    }

    private static Instant randInstant(Rng r) {
        int c = r.nextInt(8);
        if (c == 0) return Instant.EPOCH;
        if (c == 1) return Instant.ofEpochSecond(-1, 999_999_999);
        if (c == 2) return Instant.ofEpochSecond(0, 1);
        long sec = r.range(-1_000_000_000, 2_000_000_000);
        int nano = r.nextBool() ? 0 : r.range(0, 999_999_999);
        return Instant.ofEpochSecond(sec, nano);
    }

    private static Duration randDuration(Rng r) {
        int c = r.nextInt(8);
        if (c == 0) return Duration.ZERO;
        if (c == 1) return Duration.ofSeconds(-1, 500_000_000);
        if (c == 2) return Duration.ofNanos(-1);
        return Duration.ofSeconds(r.range(-100_000, 100_000), r.range(-999_999_999, 999_999_999));
    }

    private static Period randPeriod(Rng r) {
        int c = r.nextInt(6);
        if (c == 0) return Period.ZERO;
        return Period.of(r.range(-5, 5), r.range(-18, 18), r.range(-45, 45));
    }

    private static Locale randLocale(Rng r) {
        return r.nextBool() ? Locale.ROOT : Locale.ENGLISH;
    }

    public static String run(int n) {
        Rng r = new Rng(n);
        StringBuilder sb = new StringBuilder(1024);
        int kind = Math.floorMod(n, KINDS);
        sb.append("k=").append(kind).append('\n');

        switch (kind) {
            case 0 -> { // Instant construction, constants, getters, compare, equals, hash
                Instant a = randInstant(r);
                Instant b = randInstant(r);
                rec(sb, "consts", () -> Instant.EPOCH + "|" + Instant.MIN + "|" + Instant.MAX);
                rec(sb, "milli", () -> Instant.ofEpochMilli(r.range(-100000, 100000)));
                rec(sb, "secAdj", () -> Instant.ofEpochSecond(10L, -1_500_000_000L));
                rec(sb, "getters", () -> a.getEpochSecond() + "," + a.getNano() + "," + a.toEpochMilli());
                rec(sb, "cmp", () -> Integer.signum(a.compareTo(b)) + "," + a.isBefore(b) + "," + a.isAfter(b));
                rec(sb, "eq", () -> a.equals(Instant.ofEpochSecond(a.getEpochSecond(), a.getNano()))
                        + "," + a.equals(b) + "," + a.hashCode());
                rec(sb, "from", () -> Instant.from(a.atOffset(ZoneOffset.UTC)));
                rec(sb, "parse", () -> Instant.parse("2025-01-02T03:04:05.123456789Z"));
            }
            case 1 -> { // Instant arithmetic, truncation, fields, queries, adjustInto, until
                Instant a = randInstant(r);
                Instant b = randInstant(r);
                ChronoUnit u = r.pick(new ChronoUnit[]{ChronoUnit.NANOS, ChronoUnit.MICROS, ChronoUnit.MILLIS,
                        ChronoUnit.SECONDS, ChronoUnit.MINUTES, ChronoUnit.HOURS, ChronoUnit.HALF_DAYS, ChronoUnit.DAYS});
                rec(sb, "plus", () -> a.plusSeconds(r.range(-500, 500)).plusMillis(r.range(-500, 500))
                        .plusNanos(r.range(-500, 500)));
                rec(sb, "minus", () -> a.minusSeconds(12).minusMillis(34).minusNanos(56));
                rec(sb, "plusAmt", () -> a.plus(Duration.ofSeconds(10, 5)).minus(Duration.ofMillis(3)));
                rec(sb, "plusU", () -> a.plus(3, u) + "|" + a.minus(2, u));
                rec(sb, "trunc", () -> a.truncatedTo(u));
                rec(sb, "with", () -> a.with(ChronoField.NANO_OF_SECOND, 42) + "|" + a.with(Instant.EPOCH));
                rec(sb, "fields", () -> a.isSupported(ChronoField.INSTANT_SECONDS) + "," + a.isSupported(ChronoField.YEAR)
                        + "," + a.isSupported(ChronoUnit.DAYS) + "," + a.isSupported(ChronoUnit.MONTHS)
                        + "," + a.range(ChronoField.NANO_OF_SECOND) + "," + a.get(ChronoField.MILLI_OF_SECOND)
                        + "," + a.getLong(ChronoField.INSTANT_SECONDS));
                rec(sb, "q", () -> a.query(TemporalQueries.precision()) + "|" + a.until(b, ChronoUnit.SECONDS));
                rec(sb, "adj", () -> a.adjustInto(Instant.EPOCH) + "|" + a.atOffset(ZoneOffset.ofHours(2))
                        + "|" + a.atZone(ZoneId.of("UTC")));
            }
            case 2 -> { // Instant edge cases and exceptions
                rec(sb, "overSec", () -> Instant.ofEpochSecond(Instant.MAX.getEpochSecond() + 1));
                rec(sb, "underSec", () -> Instant.ofEpochSecond(Instant.MIN.getEpochSecond() - 1));
                rec(sb, "maxMilli", () -> Instant.MAX.toEpochMilli());
                rec(sb, "badTrunc", () -> Instant.EPOCH.truncatedTo(ChronoUnit.MONTHS));
                rec(sb, "badField", () -> Instant.EPOCH.get(ChronoField.YEAR));
                rec(sb, "badParse", () -> Instant.parse("2025-01-02T03:04:05"));
                rec(sb, "nullParse", () -> Instant.parse(null));
                rec(sb, "badFrom", () -> Instant.from(LocalDate.EPOCH));
                rec(sb, "badUnit", () -> Instant.EPOCH.plus(1, ChronoUnit.YEARS));
            }
            case 3 -> { // Duration factories, parts, predicates, compare, hash
                Duration d1 = randDuration(r);
                Duration d2 = randDuration(r);
                rec(sb, "of", () -> Duration.ZERO + "|" + Duration.ofDays(2) + "|" + Duration.ofHours(-3)
                        + "|" + Duration.ofMinutes(4) + "|" + Duration.ofSeconds(5) + "|" + Duration.ofMillis(-6)
                        + "|" + Duration.ofNanos(7) + "|" + Duration.of(8, ChronoUnit.HALF_DAYS));
                rec(sb, "pred", () -> d1 + " z=" + d1.isZero() + " n=" + d1.isNegative() + " p=" + d1.isPositive());
                rec(sb, "parts", () -> d1.toDaysPart() + "d" + d1.toHoursPart() + "h" + d1.toMinutesPart()
                        + "m" + d1.toSecondsPart() + "s" + d1.toMillisPart() + "ms" + d1.toNanosPart());
                rec(sb, "totals", () -> d1.toDays() + "," + d1.toHours() + "," + d1.toMinutes()
                        + "," + d1.toSeconds() + "," + d1.toMillis() + "," + d1.toNanos());
                rec(sb, "get", () -> d1.getSeconds() + "," + d1.getNano() + "," + d1.get(ChronoUnit.SECONDS)
                        + "," + d1.get(ChronoUnit.NANOS) + "," + d1.getUnits());
                rec(sb, "cmp", () -> Integer.signum(d1.compareTo(d2)) + "," + d1.equals(d2) + "," + d1.hashCode());
            }
            case 4 -> { // Duration arithmetic, between, from, parse, addTo/subtractFrom, truncatedTo
                Duration d1 = randDuration(r);
                Duration d2 = randDuration(r);
                Instant i1 = randInstant(r);
                Instant i2 = randInstant(r);
                rec(sb, "with", () -> d1.withSeconds(10).withNanos(250));
                rec(sb, "pm", () -> d1.plus(d2) + "|" + d1.minus(d2) + "|" + d1.plus(2, ChronoUnit.HOURS)
                        + "|" + d1.minus(3, ChronoUnit.MINUTES));
                rec(sb, "pmSpec", () -> d1.plusDays(1).plusHours(2).plusMinutes(3).plusSeconds(4).plusMillis(5).plusNanos(6)
                        + "|" + d1.minusDays(1).minusHours(2).minusMinutes(3).minusSeconds(4).minusMillis(5).minusNanos(6));
                rec(sb, "mulDiv", () -> d1.multipliedBy(r.range(-3, 3)) + "|" + d1.dividedBy(3)
                        + "|" + d1.negated() + "|" + d1.abs());
                rec(sb, "divDur", () -> d1.dividedBy(d2.isZero() ? Duration.ofSeconds(1) : d2));
                rec(sb, "between", () -> Duration.between(i1, i2) + "|" + Duration.from(d1));
                rec(sb, "parse", () -> Duration.parse("P2DT3H4M5.6S") + "|" + Duration.parse("-PT1.5S"));
                rec(sb, "apply", () -> d1.addTo(Instant.EPOCH) + "|" + d1.subtractFrom(Instant.EPOCH)
                        + "|" + d1.truncatedTo(ChronoUnit.SECONDS));
            }
            case 5 -> { // Duration exceptions and edges
                rec(sb, "div0", () -> Duration.ofSeconds(5).dividedBy(0));
                rec(sb, "divDur0", () -> Duration.ofSeconds(5).dividedBy(Duration.ZERO));
                rec(sb, "badNano", () -> Duration.ZERO.withNanos(-1));
                rec(sb, "badNano2", () -> Duration.ZERO.withNanos(1_000_000_000));
                rec(sb, "badUnit", () -> Duration.of(1, ChronoUnit.MONTHS));
                rec(sb, "badGet", () -> Duration.ZERO.get(ChronoUnit.DAYS));
                rec(sb, "badParse", () -> Duration.parse("P1Y"));
                rec(sb, "overflow", () -> Duration.ofSeconds(Long.MIN_VALUE).negated());
                rec(sb, "nanosOver", () -> Duration.ofDays(200_000).toNanos());
            }
            case 6 -> { // Period construction, getters, arithmetic, normalize, apply
                Period p1 = randPeriod(r);
                Period p2 = randPeriod(r);
                LocalDate d1 = randDate(r);
                LocalDate d2 = randDate(r);
                rec(sb, "of", () -> Period.ZERO + "|" + Period.ofYears(1) + "|" + Period.ofMonths(2)
                        + "|" + Period.ofWeeks(3) + "|" + Period.ofDays(4) + "|" + Period.from(p1));
                rec(sb, "between", () -> Period.between(d1, d2));
                rec(sb, "parse", () -> Period.parse("P1Y2M3W4D") + "|" + Period.parse("-P2M3D"));
                rec(sb, "props", () -> p1 + " y=" + p1.getYears() + " m=" + p1.getMonths() + " d=" + p1.getDays()
                        + " z=" + p1.isZero() + " n=" + p1.isNegative() + " tm=" + p1.toTotalMonths()
                        + " ch=" + p1.getChronology() + " u=" + p1.getUnits());
                rec(sb, "get", () -> p1.get(ChronoUnit.YEARS) + "," + p1.get(ChronoUnit.MONTHS) + "," + p1.get(ChronoUnit.DAYS));
                rec(sb, "with", () -> p1.withYears(1).withMonths(2).withDays(3));
                rec(sb, "ops", () -> p1.plus(p2) + "|" + p1.minus(p2) + "|" + p1.plusYears(1).plusMonths(2).plusDays(3)
                        + "|" + p1.minusYears(1).minusMonths(2).minusDays(3));
                rec(sb, "norm", () -> p1.multipliedBy(-2) + "|" + p1.negated() + "|" + p1.normalized()
                        + "|" + p1.equals(p2) + "," + p1.hashCode());
                rec(sb, "apply", () -> p1.addTo(d1) + "|" + p1.subtractFrom(d1));
            }
            case 7 -> { // Period exceptions
                rec(sb, "badParse", () -> Period.parse("PT1H"));
                rec(sb, "badFrom", () -> Period.from(Duration.ofDays(1)));
                rec(sb, "badGet", () -> Period.ZERO.get(ChronoUnit.HOURS));
                rec(sb, "overflow", () -> Period.ofYears(Integer.MAX_VALUE).plusYears(1));
                rec(sb, "mulOver", () -> Period.ofDays(Integer.MIN_VALUE).negated());
                rec(sb, "badApply", () -> Period.ofDays(1).addTo(LocalTime.NOON));
            }
            case 8 -> { // LocalDate factories, constants, getters, compare, hash
                LocalDate a = randDate(r);
                LocalDate b = randDate(r);
                rec(sb, "consts", () -> LocalDate.MIN + "|" + LocalDate.MAX + "|" + LocalDate.EPOCH);
                rec(sb, "of", () -> LocalDate.of(2024, Month.FEBRUARY, 29) + "|" + LocalDate.ofYearDay(2024, 60)
                        + "|" + LocalDate.ofEpochDay(r.range(-10000, 30000))
                        + "|" + LocalDate.ofInstant(randInstant(r), randZone(r)));
                rec(sb, "get", () -> a + " y=" + a.getYear() + " m=" + a.getMonth() + "(" + a.getMonthValue() + ")"
                        + " d=" + a.getDayOfMonth() + " doy=" + a.getDayOfYear() + " dow=" + a.getDayOfWeek()
                        + " leap=" + a.isLeapYear() + " lm=" + a.lengthOfMonth() + " ly=" + a.lengthOfYear()
                        + " era=" + a.getEra() + " ch=" + a.getChronology());
                rec(sb, "epoch", () -> a.toEpochDay() + "," + a.toEpochSecond(LocalTime.NOON, ZoneOffset.UTC));
                rec(sb, "cmp", () -> Integer.signum(a.compareTo(b)) + "," + a.isBefore(b) + "," + a.isAfter(b)
                        + "," + a.isEqual(b) + "," + a.equals(b) + "," + a.hashCode());
                rec(sb, "from", () -> LocalDate.from(a.atStartOfDay()) + "|" + LocalDate.parse("2025-07-04"));
            }
            case 9 -> { // LocalDate with, plus, minus, until, datesUntil, atTime, atStartOfDay
                LocalDate a = randDate(r);
                LocalDate b = a.plusDays(r.range(0, 10));
                rec(sb, "with", () -> a.withYear(2024).withMonth(2).withDayOfMonth(28) + "|" + a.withDayOfYear(100)
                        + "|" + a.with(ChronoField.DAY_OF_MONTH, 15) + "|" + a.with(TemporalAdjusters.lastDayOfMonth()));
                rec(sb, "plus", () -> a.plusYears(1).plusMonths(2).plusWeeks(3).plusDays(4)
                        + "|" + a.plus(Period.of(0, 1, 2)) + "|" + a.plus(5, ChronoUnit.DAYS));
                rec(sb, "minus", () -> a.minusYears(1).minusMonths(2).minusWeeks(3).minusDays(4)
                        + "|" + a.minus(Period.ofDays(5)) + "|" + a.minus(2, ChronoUnit.MONTHS));
                rec(sb, "until", () -> a.until(b, ChronoUnit.DAYS) + "|" + a.until(b));
                rec(sb, "stream", () -> a.datesUntil(b).limit(5).map(LocalDate::toString).collect(Collectors.joining(",")));
                rec(sb, "streamP", () -> a.datesUntil(a.plusDays(15), Period.ofDays(4)).map(LocalDate::toString).collect(Collectors.joining(",")));
                rec(sb, "at", () -> a.atTime(LocalTime.NOON) + "|" + a.atTime(1, 2) + "|" + a.atTime(1, 2, 3)
                        + "|" + a.atTime(1, 2, 3, 4) + "|" + a.atTime(OffsetTime.of(1, 2, 0, 0, ZoneOffset.UTC))
                        + "|" + a.atStartOfDay() + "|" + a.atStartOfDay(ZoneId.of("UTC")));
            }
            case 10 -> { // LocalDate fields, queries, adjustInto, format, parse, exceptions
                LocalDate a = randDate(r);
                rec(sb, "sup", () -> a.isSupported(ChronoField.EPOCH_DAY) + "," + a.isSupported(ChronoField.HOUR_OF_DAY)
                        + "," + a.isSupported(ChronoUnit.WEEKS) + "," + a.isSupported(ChronoUnit.SECONDS));
                rec(sb, "field", () -> a.range(ChronoField.DAY_OF_MONTH) + "|" + a.get(ChronoField.DAY_OF_YEAR)
                        + "|" + a.getLong(ChronoField.PROLEPTIC_MONTH));
                rec(sb, "qa", () -> a.query(TemporalQueries.localDate()) + "|" + a.adjustInto(LocalDateTime.of(2000, 1, 1, 12, 0)));
                rec(sb, "fmt", () -> a.format(DateTimeFormatter.BASIC_ISO_DATE) + "|"
                        + LocalDate.parse("20240229", DateTimeFormatter.BASIC_ISO_DATE));
                rec(sb, "bad1", () -> LocalDate.of(2023, 2, 29));
                rec(sb, "bad2", () -> LocalDate.ofYearDay(2023, 366));
                rec(sb, "bad3", () -> LocalDate.parse("2023-02-29"));
                rec(sb, "bad4", () -> a.datesUntil(a.minusDays(1)));
                rec(sb, "bad5", () -> a.datesUntil(a.plusDays(5), Period.ZERO));
            }
            case 11 -> { // LocalTime factories, constants, getters, compare, hash
                LocalTime a = randTime(r);
                LocalTime b = randTime(r);
                rec(sb, "consts", () -> LocalTime.MIN + "|" + LocalTime.MAX + "|" + LocalTime.MIDNIGHT + "|" + LocalTime.NOON);
                rec(sb, "of", () -> LocalTime.of(5, 6) + "|" + LocalTime.of(5, 6, 7) + "|" + LocalTime.of(5, 6, 7, 8)
                        + "|" + LocalTime.ofSecondOfDay(r.range(0, 86399))
                        + "|" + LocalTime.ofNanoOfDay(Math.abs(r.nextLong()) % 86_400_000_000_000L)
                        + "|" + LocalTime.ofInstant(randInstant(r), randZone(r)));
                rec(sb, "get", () -> a + " h=" + a.getHour() + " m=" + a.getMinute() + " s=" + a.getSecond()
                        + " n=" + a.getNano() + " sod=" + a.toSecondOfDay() + " nod=" + a.toNanoOfDay()
                        + " es=" + a.toEpochSecond(LocalDate.EPOCH, ZoneOffset.UTC));
                rec(sb, "cmp", () -> Integer.signum(a.compareTo(b)) + "," + a.isBefore(b) + "," + a.isAfter(b)
                        + "," + a.equals(b) + "," + a.hashCode());
                rec(sb, "from", () -> LocalTime.from(a.atDate(LocalDate.EPOCH)) + "|" + LocalTime.parse("13:45:01.005"));
            }
            case 12 -> { // LocalTime with, plus, minus, trunc, fields, until, at, exceptions
                LocalTime a = randTime(r);
                LocalTime b = randTime(r);
                rec(sb, "with", () -> a.withHour(9).withMinute(8).withSecond(7).withNano(6)
                        + "|" + a.with(ChronoField.SECOND_OF_DAY, 3661) + "|" + a.with(LocalTime.NOON));
                rec(sb, "pm", () -> a.plusHours(5).plusMinutes(70).plusSeconds(90).plusNanos(500)
                        + "|" + a.minusHours(5).minusMinutes(70).minusSeconds(90).minusNanos(500)
                        + "|" + a.plus(Duration.ofMinutes(15)).minus(Duration.ofSeconds(10))
                        + "|" + a.plus(2, ChronoUnit.HALF_DAYS).minus(1, ChronoUnit.HOURS));
                rec(sb, "trunc", () -> a.truncatedTo(ChronoUnit.MINUTES) + "|" + a.until(b, ChronoUnit.SECONDS));
                rec(sb, "fields", () -> a.isSupported(ChronoField.HOUR_OF_DAY) + "," + a.isSupported(ChronoField.YEAR)
                        + "," + a.isSupported(ChronoUnit.NANOS) + "," + a.isSupported(ChronoUnit.DAYS)
                        + "," + a.range(ChronoField.HOUR_OF_DAY) + "," + a.get(ChronoField.MINUTE_OF_DAY)
                        + "," + a.getLong(ChronoField.NANO_OF_DAY));
                rec(sb, "qa", () -> a.query(TemporalQueries.localTime()) + "|" + a.adjustInto(LocalDateTime.of(2020, 1, 1, 0, 0))
                        + "|" + a.atDate(LocalDate.EPOCH) + "|" + a.atOffset(ZoneOffset.ofHours(-2))
                        + "|" + a.format(DateTimeFormatter.ISO_LOCAL_TIME));
                rec(sb, "bad1", () -> LocalTime.of(24, 0));
                rec(sb, "bad2", () -> LocalTime.ofSecondOfDay(86400));
                rec(sb, "bad3", () -> LocalTime.parse("25:00", DateTimeFormatter.ISO_LOCAL_TIME));
            }
            case 13 -> { // LocalDateTime construction, getters, compare, hash
                LocalDate d = randDate(r);
                LocalTime t = randTime(r);
                LocalDateTime a = LocalDateTime.of(d, t);
                LocalDateTime b = LocalDateTime.of(randDate(r), randTime(r));
                rec(sb, "consts", () -> LocalDateTime.MIN + "|" + LocalDateTime.MAX);
                rec(sb, "of", () -> LocalDateTime.of(2024, Month.MARCH, 10, 2, 30)
                        + "|" + LocalDateTime.of(2024, Month.MARCH, 10, 2, 30, 45)
                        + "|" + LocalDateTime.of(2024, Month.MARCH, 10, 2, 30, 45, 9)
                        + "|" + LocalDateTime.of(2024, 3, 10, 2, 30)
                        + "|" + LocalDateTime.of(2024, 3, 10, 2, 30, 45)
                        + "|" + LocalDateTime.of(2024, 3, 10, 2, 30, 45, 9));
                rec(sb, "inst", () -> LocalDateTime.ofInstant(randInstant(r), randZone(r))
                        + "|" + LocalDateTime.ofEpochSecond(r.range(-100000, 100000), 123, randOffset(r)));
                rec(sb, "get", () -> a.toLocalDate() + " " + a.toLocalTime() + " " + a.getYear() + "-" + a.getMonth()
                        + "(" + a.getMonthValue() + ")-" + a.getDayOfMonth() + " doy=" + a.getDayOfYear()
                        + " dow=" + a.getDayOfWeek() + " " + a.getHour() + ":" + a.getMinute() + ":" + a.getSecond() + "." + a.getNano());
                rec(sb, "cmp", () -> Integer.signum(a.compareTo(b)) + "," + a.isBefore(b) + "," + a.isAfter(b)
                        + "," + a.isEqual(b) + "," + a.equals(b) + "," + a.hashCode());
            }
            case 14 -> { // LocalDateTime with, plus, minus, trunc, fields, until, parse, format, at
                LocalDateTime a = LocalDateTime.of(randDate(r), randTime(r));
                LocalDateTime b = LocalDateTime.of(randDate(r), randTime(r));
                rec(sb, "with", () -> a.withYear(2025).withMonth(6).withDayOfMonth(15).withHour(10).withMinute(20).withSecond(30).withNano(40)
                        + "|" + a.withDayOfYear(200) + "|" + a.with(ChronoField.HOUR_OF_DAY, 5) + "|" + a.with(LocalTime.NOON));
                rec(sb, "plus", () -> a.plusYears(1).plusMonths(2).plusWeeks(1).plusDays(3).plusHours(4).plusMinutes(5).plusSeconds(6).plusNanos(7));
                rec(sb, "minus", () -> a.minusYears(1).minusMonths(2).minusWeeks(1).minusDays(3).minusHours(4).minusMinutes(5).minusSeconds(6).minusNanos(7));
                rec(sb, "amt", () -> a.plus(Period.ofDays(2)).minus(Duration.ofHours(3))
                        + "|" + a.plus(2, ChronoUnit.DAYS).minus(3, ChronoUnit.HOURS));
                rec(sb, "misc", () -> a.truncatedTo(ChronoUnit.HOURS) + "|" + a.until(b, ChronoUnit.MINUTES)
                        + "|" + a.isSupported(ChronoField.YEAR) + "," + a.isSupported(ChronoField.OFFSET_SECONDS)
                        + "," + a.isSupported(ChronoUnit.SECONDS) + "," + a.range(ChronoField.DAY_OF_MONTH)
                        + "," + a.get(ChronoField.HOUR_OF_DAY) + "," + a.getLong(ChronoField.EPOCH_DAY));
                rec(sb, "conv", () -> a.atOffset(ZoneOffset.ofHours(3)) + "|" + a.atZone(ZoneId.of("UTC"))
                        + "|" + a.query(TemporalQueries.localDate()) + "|" + a.adjustInto(LocalDateTime.of(2000, 1, 1, 0, 0)));
                rec(sb, "pf", () -> LocalDateTime.from(a) + "|" + LocalDateTime.parse("2025-05-06T07:08:09")
                        + "|" + LocalDateTime.parse(a.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            }
            case 15 -> { // DayOfWeek full API
                DayOfWeek dow = DayOfWeek.of(r.range(1, 7));
                Locale loc = randLocale(r);
                rec(sb, "vals", () -> DayOfWeek.values().length + "," + DayOfWeek.valueOf(dow.name()) + "," + dow.getValue());
                rec(sb, "pm", () -> dow.plus(r.range(-20, 20)) + "|" + dow.minus(r.range(-20, 20)));
                rec(sb, "disp", () -> dow.getDisplayName(TextStyle.FULL, loc) + "|" + dow.getDisplayName(TextStyle.SHORT, loc)
                        + "|" + dow.getDisplayName(TextStyle.NARROW, loc));
                rec(sb, "tf", () -> dow.isSupported(ChronoField.DAY_OF_WEEK) + "," + dow.isSupported(ChronoField.MONTH_OF_YEAR)
                        + "," + dow.range(ChronoField.DAY_OF_WEEK) + "," + dow.get(ChronoField.DAY_OF_WEEK)
                        + "," + dow.getLong(ChronoField.DAY_OF_WEEK) + "," + dow.query(TemporalQueries.precision()));
                rec(sb, "fromAdj", () -> DayOfWeek.from(LocalDate.of(2025, 1, 1)) + "|" + dow.adjustInto(LocalDate.of(2025, 1, 1)));
                rec(sb, "bad0", () -> DayOfWeek.of(0));
                rec(sb, "bad8", () -> DayOfWeek.of(8));
            }
            case 16 -> { // Month full API
                Month m = Month.of(r.range(1, 12));
                Locale loc = randLocale(r);
                rec(sb, "vals", () -> Month.values().length + "," + Month.valueOf(m.name()) + "," + m.getValue());
                rec(sb, "pm", () -> m.plus(r.range(-25, 25)) + "|" + m.minus(r.range(-25, 25)));
                rec(sb, "len", () -> m.length(false) + "," + m.length(true) + "," + m.minLength() + "," + m.maxLength()
                        + "," + m.firstDayOfYear(false) + "," + m.firstDayOfYear(true) + "," + m.firstMonthOfQuarter());
                rec(sb, "disp", () -> m.getDisplayName(TextStyle.FULL, loc) + "|" + m.getDisplayName(TextStyle.SHORT, loc)
                        + "|" + m.getDisplayName(TextStyle.NARROW, loc));
                rec(sb, "tf", () -> m.isSupported(ChronoField.MONTH_OF_YEAR) + "," + m.isSupported(ChronoField.DAY_OF_MONTH)
                        + "," + m.range(ChronoField.MONTH_OF_YEAR) + "," + m.get(ChronoField.MONTH_OF_YEAR)
                        + "," + m.getLong(ChronoField.MONTH_OF_YEAR) + "," + m.query(TemporalQueries.chronology()));
                rec(sb, "fromAdj", () -> Month.from(LocalDate.of(2025, 7, 4)) + "|" + m.adjustInto(LocalDate.of(2025, 1, 31)));
                rec(sb, "bad0", () -> Month.of(0));
                rec(sb, "bad13", () -> Month.of(13));
            }
            case 17 -> { // Year full API
                int yv = r.pick(new Integer[]{1900, 2000, 2024, 2025, 0, -4, -100, Year.MIN_VALUE, Year.MAX_VALUE});
                Year y = Year.of(yv);
                Year y2 = Year.of(r.range(1990, 2030));
                rec(sb, "info", () -> y + " v=" + y.getValue() + " leap=" + y.isLeap() + "," + Year.isLeap(yv)
                        + " len=" + y.length() + " feb29=" + y.isValidMonthDay(MonthDay.of(2, 29)));
                rec(sb, "at", () -> y.atDay(60) + "|" + y.atMonth(Month.FEBRUARY) + "|" + y.atMonth(12)
                        + "|" + y.atMonthDay(MonthDay.of(3, 15)));
                rec(sb, "ops", () -> y2.with(ChronoField.YEAR, 2028) + "|" + y2.with(Year.of(2020))
                        + "|" + y2.plusYears(5) + "|" + y2.minusYears(3) + "|" + y2.plus(Period.ofYears(2))
                        + "|" + y2.minus(Period.ofYears(1)) + "|" + y2.plus(1, ChronoUnit.DECADES)
                        + "|" + y2.minus(1, ChronoUnit.CENTURIES));
                rec(sb, "tf", () -> y2.isSupported(ChronoField.YEAR) + "," + y2.isSupported(ChronoField.MONTH_OF_YEAR)
                        + "," + y2.isSupported(ChronoUnit.YEARS) + "," + y2.isSupported(ChronoUnit.MONTHS)
                        + "," + y2.range(ChronoField.YEAR_OF_ERA) + "," + y2.get(ChronoField.ERA)
                        + "," + y2.getLong(ChronoField.YEAR) + "," + y2.until(Year.of(2050), ChronoUnit.YEARS));
                rec(sb, "misc", () -> y2.query(TemporalQueries.precision()) + "|" + y2.adjustInto(LocalDate.of(2020, 2, 29))
                        + "|" + Year.from(LocalDate.of(2025, 1, 1)) + "|" + Year.parse("2025")
                        + "|" + Year.parse("2025", DateTimeFormatter.ofPattern("uuuu", Locale.ROOT))
                        + "|" + y2.format(DateTimeFormatter.ofPattern("yyyy", Locale.ROOT)));
                rec(sb, "cmp", () -> Integer.signum(y.compareTo(y2)) + "," + y.isBefore(y2) + "," + y.isAfter(y2)
                        + "," + y.equals(y2) + "," + y.hashCode());
                rec(sb, "bad", () -> Year.of(Year.MAX_VALUE + 1));
            }
            case 18 -> { // YearMonth full API
                YearMonth ym = YearMonth.of(r.range(1996, 2030), r.range(1, 12));
                YearMonth ym2 = YearMonth.of(2024, Month.FEBRUARY);
                rec(sb, "info", () -> ym + " y=" + ym.getYear() + " m=" + ym.getMonth() + "(" + ym.getMonthValue() + ")"
                        + " leap=" + ym.isLeapYear() + " lm=" + ym.lengthOfMonth() + " ly=" + ym.lengthOfYear()
                        + " v29=" + ym.isValidDay(29) + " v31=" + ym.isValidDay(31));
                rec(sb, "at", () -> ym.atDay(15) + "|" + ym.atEndOfMonth());
                rec(sb, "ops", () -> ym.withYear(2024).withMonth(2) + "|" + ym.with(ChronoField.MONTH_OF_YEAR, 11)
                        + "|" + ym.with(ym2) + "|" + ym.plusYears(1).plusMonths(5) + "|" + ym.minusYears(1).minusMonths(5)
                        + "|" + ym.plus(Period.ofMonths(3)) + "|" + ym.minus(Period.ofYears(1))
                        + "|" + ym.plus(2, ChronoUnit.MONTHS) + "|" + ym.minus(1, ChronoUnit.YEARS));
                rec(sb, "tf", () -> ym.isSupported(ChronoField.PROLEPTIC_MONTH) + "," + ym.isSupported(ChronoField.DAY_OF_MONTH)
                        + "," + ym.isSupported(ChronoUnit.MONTHS) + "," + ym.isSupported(ChronoUnit.DAYS)
                        + "," + ym.range(ChronoField.MONTH_OF_YEAR) + "," + ym.get(ChronoField.YEAR)
                        + "," + ym.getLong(ChronoField.PROLEPTIC_MONTH) + "," + ym.until(ym2, ChronoUnit.MONTHS));
                rec(sb, "misc", () -> ym.query(TemporalQueries.precision()) + "|" + ym.adjustInto(LocalDate.of(2020, 1, 31))
                        + "|" + YearMonth.from(LocalDate.of(2024, 2, 29)) + "|" + YearMonth.parse("2024-02")
                        + "|" + YearMonth.parse("2024/02", DateTimeFormatter.ofPattern("uuuu/MM", Locale.ROOT))
                        + "|" + ym.format(DateTimeFormatter.ofPattern("uuuu-MM", Locale.ROOT)));
                rec(sb, "cmp", () -> Integer.signum(ym.compareTo(ym2)) + "," + ym.isBefore(ym2) + "," + ym.isAfter(ym2)
                        + "," + ym.equals(ym2) + "," + ym.hashCode());
                rec(sb, "bad", () -> YearMonth.of(2023, 2).atDay(29));
            }
            case 19 -> { // ZoneOffset full API
                ZoneOffset z1 = randOffset(r);
                ZoneOffset z2 = randOffset(r);
                rec(sb, "consts", () -> ZoneOffset.UTC + "|" + ZoneOffset.MIN + "|" + ZoneOffset.MAX);
                rec(sb, "of", () -> ZoneOffset.of("Z") + "|" + ZoneOffset.of("+02") + "|" + ZoneOffset.of("-0530")
                        + "|" + ZoneOffset.of("+05:30:15") + "|" + ZoneOffset.ofHours(-3)
                        + "|" + ZoneOffset.ofHoursMinutes(-2, -30) + "|" + ZoneOffset.ofHoursMinutesSeconds(1, 2, 3));
                rec(sb, "props", () -> z1.getId() + "," + z1.getTotalSeconds() + "," + z1.normalized()
                        + "," + z1.getRules().isFixedOffset() + "," + z1.getRules().getOffset(Instant.EPOCH));
                rec(sb, "tf", () -> z1.isSupported(ChronoField.OFFSET_SECONDS) + "," + z1.isSupported(ChronoField.YEAR)
                        + "," + z1.range(ChronoField.OFFSET_SECONDS) + "," + z1.get(ChronoField.OFFSET_SECONDS)
                        + "," + z1.getLong(ChronoField.OFFSET_SECONDS) + "," + z1.query(TemporalQueries.offset()));
                rec(sb, "fromAdj", () -> ZoneOffset.from(OffsetDateTime.of(2024, 1, 1, 0, 0, 0, 0, z1))
                        + "|" + z1.adjustInto(OffsetDateTime.of(2024, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC)));
                rec(sb, "cmp", () -> Integer.signum(z1.compareTo(z2)) + "," + z1.equals(z2) + "," + z1.hashCode());
                rec(sb, "bad1", () -> ZoneOffset.ofHours(19));
                rec(sb, "bad2", () -> ZoneOffset.ofHoursMinutes(2, -30));
                rec(sb, "bad3", () -> ZoneOffset.of("+25:00"));
            }
            case 20 -> { // ZoneId of fixed offsets and UTC alone
                ZoneId z = randZone(r);
                Locale loc = randLocale(r);
                rec(sb, "of", () -> ZoneId.of("UTC") + "|" + ZoneId.of("Z") + "|" + ZoneId.of("+02:30")
                        + "|" + ZoneId.of("UTC-03:00") + "|" + ZoneId.of("GMT+04:00") + "|" + ZoneId.of("UT+00:00"));
                rec(sb, "ofOff", () -> ZoneId.ofOffset("UTC", ZoneOffset.ofHours(2))
                        + "|" + ZoneId.ofOffset("GMT", ZoneOffset.UTC)
                        + "|" + ZoneId.ofOffset("", ZoneOffset.ofHours(-5)));
                rec(sb, "alias", () -> ZoneId.of("MYUTC", Map.of("MYUTC", "UTC"))
                        + "|" + ZoneId.SHORT_IDS.get("EST"));
                rec(sb, "props", () -> z.getId() + "|" + z.normalized() + "|" + z.getRules().isFixedOffset()
                        + "|" + z.getDisplayName(TextStyle.SHORT, loc)
                        + "|" + ZoneId.from(ZonedDateTime.of(2024, 1, 1, 0, 0, 0, 0, z))
                        + "|" + z.equals(ZoneId.of(z.getId())) + "," + z.hashCode());
                rec(sb, "bad1", () -> ZoneId.of(""));
                rec(sb, "bad2", () -> ZoneId.ofOffset("BAD", ZoneOffset.UTC));
                rec(sb, "bad3", () -> ZoneId.of("No/SuchZone"));
            }
            case 21 -> { // ZonedDateTime construction, getters, zone ops
                LocalDateTime ldt = LocalDateTime.of(randDate(r), randTime(r));
                ZoneId z1 = randZone(r);
                ZoneId z2 = randZone(r);
                ZonedDateTime a = ZonedDateTime.of(ldt, z1);
                rec(sb, "of", () -> ZonedDateTime.of(ldt.toLocalDate(), ldt.toLocalTime(), z1)
                        + "|" + ZonedDateTime.of(2024, 6, 1, 12, 30, 45, 5, z1)
                        + "|" + ZonedDateTime.ofLocal(ldt, z1, ZoneOffset.UTC)
                        + "|" + ZonedDateTime.ofInstant(randInstant(r), z1)
                        + "|" + ZonedDateTime.ofInstant(ldt, ZoneOffset.UTC, z1)
                        + "|" + ZonedDateTime.ofStrict(ldt, a.getOffset(), z1));
                rec(sb, "zops", () -> a.getOffset() + "|" + a.getZone() + "|" + a.withEarlierOffsetAtOverlap()
                        + "|" + a.withLaterOffsetAtOverlap() + "|" + a.withZoneSameLocal(z2)
                        + "|" + a.withZoneSameInstant(z2) + "|" + a.withFixedOffsetZone());
                rec(sb, "get", () -> a.toLocalDateTime() + "|" + a.toLocalDate() + "|" + a.toLocalTime()
                        + "|" + a.getYear() + "," + a.getMonth() + "," + a.getMonthValue() + "," + a.getDayOfMonth()
                        + "," + a.getDayOfYear() + "," + a.getDayOfWeek() + "," + a.getHour() + "," + a.getMinute()
                        + "," + a.getSecond() + "," + a.getNano());
                rec(sb, "badStrict", () -> ZonedDateTime.ofStrict(ldt, ZoneOffset.ofHours(7), ZoneId.of("UTC")));
            }
            case 22 -> { // ZonedDateTime with, plus, minus, fields, parse, format, compare
                ZonedDateTime a = ZonedDateTime.of(LocalDateTime.of(randDate(r), randTime(r)), randZone(r));
                ZonedDateTime b = ZonedDateTime.of(LocalDateTime.of(randDate(r), randTime(r)), randZone(r));
                rec(sb, "with", () -> a.withYear(2025).withMonth(5).withDayOfMonth(10).withHour(8).withMinute(9).withSecond(10).withNano(11)
                        + "|" + a.withDayOfYear(100) + "|" + a.with(ChronoField.HOUR_OF_DAY, 3) + "|" + a.with(LocalTime.MIDNIGHT));
                rec(sb, "plus", () -> a.plusYears(1).plusMonths(1).plusWeeks(1).plusDays(1).plusHours(1).plusMinutes(1).plusSeconds(1).plusNanos(1));
                rec(sb, "minus", () -> a.minusYears(1).minusMonths(1).minusWeeks(1).minusDays(1).minusHours(1).minusMinutes(1).minusSeconds(1).minusNanos(1));
                rec(sb, "amt", () -> a.plus(Duration.ofHours(2)).minus(Period.ofDays(1))
                        + "|" + a.plus(3, ChronoUnit.HOURS).minus(2, ChronoUnit.DAYS) + "|" + a.truncatedTo(ChronoUnit.SECONDS));
                rec(sb, "tf", () -> a.isSupported(ChronoField.INSTANT_SECONDS) + "," + a.isSupported(ChronoUnit.DAYS)
                        + "," + a.range(ChronoField.HOUR_OF_DAY) + "," + a.get(ChronoField.HOUR_OF_DAY)
                        + "," + a.getLong(ChronoField.INSTANT_SECONDS) + "," + a.until(b, ChronoUnit.HOURS));
                rec(sb, "misc", () -> a.toOffsetDateTime() + "|" + a.query(TemporalQueries.zone())
                        + "|" + ZonedDateTime.from(a) + "|" + ZonedDateTime.parse("2025-01-02T03:04:05+02:00[UTC+02:00]")
                        + "|" + ZonedDateTime.parse(a.format(DateTimeFormatter.ISO_ZONED_DATE_TIME), DateTimeFormatter.ISO_ZONED_DATE_TIME));
                rec(sb, "eq", () -> Integer.signum(a.compareTo(b)) + "," + a.equals(b) + "," + a.hashCode());
            }
            case 23 -> { // OffsetDateTime construction, getters, offset ops, timeline compare
                LocalDateTime ldt = LocalDateTime.of(randDate(r), randTime(r));
                ZoneOffset o1 = randOffset(r);
                ZoneOffset o2 = randOffset(r);
                OffsetDateTime a = OffsetDateTime.of(ldt, o1);
                OffsetDateTime b = a.withOffsetSameInstant(o2);
                rec(sb, "consts", () -> OffsetDateTime.MIN + "|" + OffsetDateTime.MAX);
                rec(sb, "of", () -> OffsetDateTime.of(ldt.toLocalDate(), ldt.toLocalTime(), o1)
                        + "|" + OffsetDateTime.of(2024, 5, 6, 7, 8, 9, 10, o1)
                        + "|" + OffsetDateTime.ofInstant(randInstant(r), randZone(r)));
                rec(sb, "offOps", () -> a.getOffset() + "|" + a.withOffsetSameLocal(o2) + "|" + b);
                rec(sb, "get", () -> a.toLocalDateTime() + "|" + a.toLocalDate() + "|" + a.toLocalTime()
                        + "|" + a.toOffsetTime() + "|" + a.toZonedDateTime() + "|" + a.toInstant() + "|" + a.toEpochSecond()
                        + "|" + a.getYear() + "," + a.getMonth() + "," + a.getMonthValue() + "," + a.getDayOfMonth()
                        + "," + a.getDayOfYear() + "," + a.getDayOfWeek() + "," + a.getHour() + "," + a.getMinute()
                        + "," + a.getSecond() + "," + a.getNano());
                rec(sb, "cmp", () -> Integer.signum(a.compareTo(b)) + "," + OffsetDateTime.timeLineOrder().compare(a, b)
                        + "," + a.isEqual(b) + "," + a.isBefore(b) + "," + a.isAfter(b)
                        + "," + a.equals(b) + "," + a.hashCode());
            }
            case 24 -> { // OffsetDateTime with, plus, minus, fields, zone, parse, format
                OffsetDateTime a = OffsetDateTime.of(LocalDateTime.of(randDate(r), randTime(r)), randOffset(r));
                OffsetDateTime b = OffsetDateTime.of(LocalDateTime.of(randDate(r), randTime(r)), randOffset(r));
                rec(sb, "with", () -> a.withYear(2025).withMonth(4).withDayOfMonth(5).withHour(6).withMinute(7).withSecond(8).withNano(9)
                        + "|" + a.withDayOfYear(50) + "|" + a.with(ChronoField.MINUTE_OF_HOUR, 33) + "|" + a.with(LocalTime.NOON));
                rec(sb, "plus", () -> a.plusYears(1).plusMonths(1).plusWeeks(1).plusDays(1).plusHours(1).plusMinutes(1).plusSeconds(1).plusNanos(1));
                rec(sb, "minus", () -> a.minusYears(1).minusMonths(1).minusWeeks(1).minusDays(1).minusHours(1).minusMinutes(1).minusSeconds(1).minusNanos(1));
                rec(sb, "amt", () -> a.plus(Duration.ofMinutes(5)).minus(Period.ofDays(2))
                        + "|" + a.plus(2, ChronoUnit.HOURS).minus(1, ChronoUnit.DAYS) + "|" + a.truncatedTo(ChronoUnit.MINUTES));
                rec(sb, "tf", () -> a.isSupported(ChronoField.OFFSET_SECONDS) + "," + a.isSupported(ChronoUnit.SECONDS)
                        + "," + a.range(ChronoField.DAY_OF_MONTH) + "," + a.get(ChronoField.HOUR_OF_DAY)
                        + "," + a.getLong(ChronoField.INSTANT_SECONDS) + "," + a.until(b, ChronoUnit.SECONDS));
                rec(sb, "conv", () -> a.atZoneSameInstant(ZoneId.of("UTC")) + "|" + a.atZoneSimilarLocal(ZoneId.of("UTC"))
                        + "|" + a.query(TemporalQueries.offset()) + "|" + a.adjustInto(OffsetDateTime.of(2000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC)));
                rec(sb, "pf", () -> OffsetDateTime.from(a) + "|" + OffsetDateTime.parse("2025-02-03T04:05:06+03:00")
                        + "|" + OffsetDateTime.parse(a.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), DateTimeFormatter.ISO_OFFSET_DATE_TIME));
            }
            case 25 -> { // Clock.fixed and deterministic derived clocks + now(Clock) on all types
                Instant inst = randInstant(r);
                ZoneId z1 = randZone(r);
                ZoneId z2 = randZone(r);
                Clock c = Clock.fixed(inst, z1);
                Clock c2 = c.withZone(z2);
                Clock off = Clock.offset(c, Duration.ofSeconds(r.range(-3600, 3600)));
                Clock tk = Clock.tick(c, Duration.ofSeconds(10));
                rec(sb, "c", () -> c.instant() + "|" + c.millis() + "|" + c.getZone() + "|" + c.equals(Clock.fixed(inst, z1))
                        + "," + c.equals(c2) + "," + c.hashCode());
                rec(sb, "der", () -> c2.instant() + "|" + c2.getZone() + "|" + off.instant() + "|" + tk.instant());
                rec(sb, "nows", () -> Instant.now(c) + "|" + LocalDate.now(c) + "|" + LocalTime.now(c)
                        + "|" + LocalDateTime.now(c) + "|" + Year.now(c) + "|" + YearMonth.now(c)
                        + "|" + ZonedDateTime.now(c) + "|" + OffsetDateTime.now(c));
                rec(sb, "badTick", () -> Clock.tick(c, Duration.ofSeconds(-1)));
            }
            case 26 -> { // ChronoField metadata & checks
                ChronoField[] all = ChronoField.values();
                ChronoField f = all[r.nextInt(all.length)];
                LocalDateTime ldt = LocalDateTime.of(randDate(r), randTime(r));
                OffsetDateTime odt = ldt.atOffset(randOffset(r));
                rec(sb, "cnt", () -> all.length + "," + ChronoField.valueOf(f.name()) + "," + f.toString());
                rec(sb, "meta", () -> f.getBaseUnit() + "|" + f.getRangeUnit() + "|" + f.range()
                        + "|d=" + f.isDateBased() + "|t=" + f.isTimeBased() + "|dn=" + f.getDisplayName(Locale.ENGLISH));
                rec(sb, "sup", () -> f.isSupportedBy(ldt) + "," + f.isSupportedBy(odt));
                rec(sb, "ref", () -> f.rangeRefinedBy(odt) + "|" + f.getFrom(odt));
                rec(sb, "chk", () -> f.checkValidValue(f.range().getMinimum()) + "," + f.checkValidIntValue(f.range().getMinimum()));
                rec(sb, "adj", () -> f.adjustInto(odt, f.range().getMinimum()));
                rec(sb, "badChk", () -> f.checkValidValue(Long.MIN_VALUE));
            }
            case 27 -> { // ChronoUnit metadata, addTo, between
                ChronoUnit[] all = ChronoUnit.values();
                ChronoUnit u = all[r.nextInt(all.length)];
                LocalDateTime a = LocalDateTime.of(randDate(r), randTime(r));
                LocalDateTime b = LocalDateTime.of(randDate(r), randTime(r));
                rec(sb, "cnt", () -> all.length + "," + ChronoUnit.valueOf(u.name()) + "," + u.toString());
                rec(sb, "meta", () -> u.getDuration() + "|est=" + u.isDurationEstimated()
                        + "|d=" + u.isDateBased() + "|t=" + u.isTimeBased() + "|sup=" + u.isSupportedBy(a));
                rec(sb, "add", () -> u.addTo(a, r.range(-2, 2)));
                rec(sb, "bet", () -> u.between(a, b));
            }
            case 28 -> { // TemporalAdjusters all methods
                LocalDate d = randDate(r);
                DayOfWeek dow = DayOfWeek.of(r.range(1, 7));
                int ord = r.pick(new Integer[]{-2, -1, 0, 1, 2, 5});
                rec(sb, "m", () -> d.with(TemporalAdjusters.firstDayOfMonth()) + "|" + d.with(TemporalAdjusters.lastDayOfMonth())
                        + "|" + d.with(TemporalAdjusters.firstDayOfNextMonth()));
                rec(sb, "y", () -> d.with(TemporalAdjusters.firstDayOfYear()) + "|" + d.with(TemporalAdjusters.lastDayOfYear())
                        + "|" + d.with(TemporalAdjusters.firstDayOfNextYear()));
                rec(sb, "inM", () -> d.with(TemporalAdjusters.firstInMonth(dow)) + "|" + d.with(TemporalAdjusters.lastInMonth(dow))
                        + "|" + d.with(TemporalAdjusters.dayOfWeekInMonth(ord, dow)));
                rec(sb, "np", () -> d.with(TemporalAdjusters.next(dow)) + "|" + d.with(TemporalAdjusters.nextOrSame(dow))
                        + "|" + d.with(TemporalAdjusters.previous(dow)) + "|" + d.with(TemporalAdjusters.previousOrSame(dow)));
                rec(sb, "cust", () -> d.with(TemporalAdjusters.ofDateAdjuster(x -> x.plusDays(3))));
                rec(sb, "nullAdj", () -> TemporalAdjusters.ofDateAdjuster(null));
            }
            case 29 -> { // ValueRange full API and exceptions
                ValueRange vr1 = ValueRange.of(1, 28, 31);
                ValueRange vr2 = ValueRange.of(1, 2, 28, 31);
                ValueRange vr3 = ValueRange.of(0, 100);
                ValueRange vrBig = ValueRange.of(0, Long.MAX_VALUE);
                long v = r.pick(new Long[]{-1L, 0L, 1L, 28L, 31L, 32L, Long.MAX_VALUE});
                rec(sb, "r1", () -> vr1 + " fix=" + vr1.isFixed() + " int=" + vr1.isIntValue()
                        + " mm=" + vr1.getMinimum() + "," + vr1.getLargestMinimum() + "," + vr1.getSmallestMaximum() + "," + vr1.getMaximum());
                rec(sb, "r2", () -> vr2 + " fix=" + vr2.isFixed() + " eq=" + vr1.equals(vr2) + "," + vr1.hashCode()
                        + " eq3=" + vr3.equals(ValueRange.of(0, 100)) + "," + vr3.hashCode());
                rec(sb, "big", () -> vrBig.isIntValue() + "," + vrBig.isValidValue(v) + "," + vrBig.isValidIntValue(v));
                rec(sb, "chk", () -> vr1.checkValidValue(v, ChronoField.DAY_OF_MONTH) + "," + vr1.checkValidIntValue(v, ChronoField.DAY_OF_MONTH));
                rec(sb, "bad1", () -> ValueRange.of(10, 5));
                rec(sb, "bad2", () -> ValueRange.of(1, 30, 28));
                rec(sb, "bad3", () -> ValueRange.of(5, 2, 10, 20));
            }
            case 30 -> { // DateTimeFormatter all predefined constants (formatting)
                ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(randDate(r), randTime(r)), randZone(r));
                OffsetDateTime odt = zdt.toOffsetDateTime();
                rec(sb, "isoD", () -> DateTimeFormatter.ISO_LOCAL_DATE.format(zdt) + "|" + DateTimeFormatter.ISO_OFFSET_DATE.format(odt)
                        + "|" + DateTimeFormatter.ISO_DATE.format(odt) + "|" + DateTimeFormatter.BASIC_ISO_DATE.format(zdt)
                        + "|" + DateTimeFormatter.ISO_ORDINAL_DATE.format(zdt) + "|" + DateTimeFormatter.ISO_WEEK_DATE.format(zdt));
                rec(sb, "isoT", () -> DateTimeFormatter.ISO_LOCAL_TIME.format(zdt) + "|" + DateTimeFormatter.ISO_OFFSET_TIME.format(odt)
                        + "|" + DateTimeFormatter.ISO_TIME.format(odt));
                rec(sb, "isoDT", () -> DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(zdt)
                        + "|" + DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(odt)
                        + "|" + DateTimeFormatter.ISO_ZONED_DATE_TIME.format(zdt)
                        + "|" + DateTimeFormatter.ISO_DATE_TIME.format(zdt));
                rec(sb, "instRfc", () -> DateTimeFormatter.ISO_INSTANT.format(zdt.toInstant())
                        + "|" + DateTimeFormatter.RFC_1123_DATE_TIME.format(odt));
            }
            case 31 -> { // DateTimeFormatter ofPattern: date letters G u y D M L d g Q q Y w W E e c F
                ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(randDate(r), randTime(r)), ZoneId.of("UTC"));
                Locale loc = randLocale(r);
                String[] pats = {
                    "G GGGG GGGGG u uuuu y yy yyyy",
                    "D DD DDD M MM MMM MMMM MMMMM L LL LLL LLLL LLLLL d dd",
                    "g Q QQ QQQ QQQQ q qq qqq qqqq",
                    "Y YY YYYY w ww W E EEE EEEE EEEEE e ee eee c ccc F"
                };
                for (int i = 0; i < pats.length; i++) {
                    String p = pats[i];
                    rec(sb, "p" + i, () -> DateTimeFormatter.ofPattern(p, loc).format(zdt));
                }
            }
            case 32 -> { // DateTimeFormatter ofPattern: time letters a B h K k H m s S A n N
                ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(randDate(r), randTime(r)), ZoneId.of("UTC"));
                Locale loc = randLocale(r);
                String[] pats = {
                    "a B BBBB h hh K KK k kk H HH",
                    "m mm s ss S SSS SSSSSS A n N"
                };
                for (int i = 0; i < pats.length; i++) {
                    String p = pats[i];
                    rec(sb, "t" + i, () -> DateTimeFormatter.ofPattern(p, loc).format(zdt));
                }
            }
            case 33 -> { // DateTimeFormatter ofPattern: zone, pad, optional, literals V v z O X x Z p ' []
                ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(randDate(r), randTime(r)), randZone(r));
                ZonedDateTime utc = zdt.withZoneSameInstant(ZoneId.of("UTC"));
                Locale loc = randLocale(r);
                rec(sb, "z1", () -> DateTimeFormatter.ofPattern("VV | O | OOOO | X XX XXX XXXX XXXXX", loc).format(zdt));
                rec(sb, "z2", () -> DateTimeFormatter.ofPattern("x xx xxx xxxx xxxxx | Z ZZ ZZZ ZZZZ ZZZZZ", loc).format(zdt));
                rec(sb, "z3", () -> DateTimeFormatter.ofPattern("z zzzz | v vvvv", loc).format(utc));
                rec(sb, "pad", () -> DateTimeFormatter.ofPattern("ppd '' 'lit' [VV]", loc).format(zdt));
                rec(sb, "defLoc", () -> DateTimeFormatter.ofPattern("uuuu-MM-dd").withLocale(Locale.ROOT).format(zdt));
            }
            case 34 -> { // DateTimeFormatter configuration methods & formatTo & toFormat
                ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(randDate(r), randTime(r)), ZoneId.of("UTC"));
                DateTimeFormatter f = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm", Locale.ROOT)
                        .withLocale(Locale.ENGLISH)
                        .withDecimalStyle(DecimalStyle.STANDARD)
                        .withChronology(IsoChronology.INSTANCE)
                        .withZone(ZoneId.of("UTC"))
                        .withResolverStyle(ResolverStyle.STRICT)
                        .withResolverFields(ChronoField.YEAR, ChronoField.MONTH_OF_YEAR, ChronoField.DAY_OF_MONTH);
                DateTimeFormatter f2 = f.withResolverFields(Set.of(ChronoField.YEAR, ChronoField.DAY_OF_YEAR));
                DateTimeFormatter f3 = DateTimeFormatter.ISO_LOCAL_DATE.localizedBy(Locale.ENGLISH);
                rec(sb, "cfg", () -> f.getLocale() + "|" + f.getDecimalStyle() + "|" + f.getChronology()
                        + "|" + f.getZone() + "|" + f.getResolverStyle() + "|" + f.getResolverFields().size()
                        + "|" + f2.getResolverFields().size() + "|" + f3.getLocale());
                rec(sb, "to", () -> {
                    StringBuilder out = new StringBuilder();
                    DateTimeFormatter.ISO_LOCAL_DATE.formatTo(zdt, out);
                    return out.toString();
                });
                rec(sb, "fmt", () -> {
                    Format jf = DateTimeFormatter.ISO_LOCAL_DATE.toFormat();
                    Format jf2 = DateTimeFormatter.ISO_LOCAL_DATE.toFormat(LocalDate::from);
                    return jf.format(zdt.toLocalDate()) + "|" + jf2.parseObject("2025-03-04");
                });
                rec(sb, "str", () -> DateTimeFormatter.ofPattern("uuuu-MM", Locale.ROOT).toString());
            }
            case 35 -> { // DateTimeFormatter parsing: valid, ParsePosition, parseBest, parseUnresolved, excessDays, leapSecond
                DateTimeFormatter f = DateTimeFormatter.ofPattern("uuuu-MM-dd[ HH:mm:ss]", Locale.ROOT);
                rec(sb, "p1", () -> f.parse("2024-02-29", LocalDate::from));
                rec(sb, "p2", () -> {
                    ParsePosition pp = new ParsePosition(4);
                    TemporalAccessor ta = f.parse("abc 2024-02-29 12:34:56 xyz", pp);
                    return LocalDateTime.from(ta) + "@" + pp.getIndex() + "," + pp.getErrorIndex();
                });
                rec(sb, "best", () -> f.parseBest(r.nextBool() ? "2024-02-29 10:20:30" : "2024-02-29",
                        LocalDateTime::from, LocalDate::from));
                rec(sb, "unres", () -> {
                    ParsePosition pp = new ParsePosition(0);
                    TemporalAccessor ta = DateTimeFormatter.ISO_LOCAL_DATE.parseUnresolved("2023-02-29", pp);
                    return ta.getLong(ChronoField.YEAR) + "-" + ta.getLong(ChronoField.MONTH_OF_YEAR)
                            + "-" + ta.getLong(ChronoField.DAY_OF_MONTH) + "@" + pp.getIndex();
                });
                rec(sb, "excess", () -> {
                    TemporalAccessor ta = DateTimeFormatter.ISO_LOCAL_TIME.parse("24:00:00");
                    return LocalTime.from(ta) + "|ex=" + ta.query(DateTimeFormatter.parsedExcessDays())
                            + "|ls=" + ta.query(DateTimeFormatter.parsedLeapSecond());
                });
            }
            case 36 -> { // DateTimeFormatter ResolverStyle: STRICT vs SMART vs LENIENT
                String[] inputs = {"2023-02-29", "2023-04-31", "2024-02-29", "2023-13-01", "2023-00-10"};
                String inp = inputs[r.nextInt(inputs.length)];
                for (ResolverStyle rs : ResolverStyle.values()) {
                    DateTimeFormatter f = DateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.ROOT).withResolverStyle(rs);
                    rec(sb, rs.name(), () -> LocalDate.parse(inp, f));
                }
                rec(sb, "yStrict", () -> LocalDate.parse("2024-05-01",
                        DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT)));
            }
            case 37 -> { // DateTimeFormatter wrong patterns and wrong parse inputs
                String[] badPats = {"uuuu-'unclosed", "[uuuu-MM", "uuuu-MM]", "qqqqqq", "XXXXXX", "vv", "V", "j", "ppp"};
                String bp = badPats[r.nextInt(badPats.length)];
                rec(sb, "bp", () -> DateTimeFormatter.ofPattern(bp, Locale.ROOT));
                rec(sb, "b1", () -> DateTimeFormatter.ISO_LOCAL_DATE.parse("2024-2-01"));
                rec(sb, "b2", () -> DateTimeFormatter.ISO_LOCAL_DATE.parse("2024-02-01extra"));
                rec(sb, "b3", () -> DateTimeFormatter.ISO_LOCAL_DATE.parse(""));
                rec(sb, "b4", () -> DateTimeFormatter.RFC_1123_DATE_TIME.parse("Mon, 1 Jan 2024 00:00:00 GMT"));
                rec(sb, "b5", () -> DateTimeFormatter.ISO_INSTANT.parse("2024-01-01T00:00:00+02:00"));
                rec(sb, "b6", () -> DateTimeFormatter.ISO_LOCAL_DATE.parse("bad", new ParsePosition(10)));
            }
            case 38 -> { // SimpleDateFormat in UTC: format, parse, patterns, 2DigitYearStart, leniency
                Locale loc = randLocale(r);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", loc);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                sdf.set2DigitYearStart(new Date(0L));
                Date d = new Date(r.range(-1_000_000_000, 1_900_000_000) * 1000L + r.range(0, 999));
                String formatted = sdf.format(d);
                rec(sb, "fmt", () -> formatted);
                rec(sb, "parse", () -> {
                    ParsePosition pp = new ParsePosition(0);
                    Date p = sdf.parse(formatted, pp);
                    return (p == null ? "null" : p.getTime()) + "@" + pp.getIndex() + "," + pp.getErrorIndex();
                });
                rec(sb, "y2", () -> {
                    SimpleDateFormat s2 = new SimpleDateFormat("yy-MM-dd", Locale.ROOT);
                    s2.setTimeZone(TimeZone.getTimeZone("UTC"));
                    s2.set2DigitYearStart(new Date(0L));
                    Date p1 = s2.parse("75-06-15");
                    Date p2 = s2.parse("25-06-15");
                    return s2.get2DigitYearStart().getTime() + "|" + p1.getTime() + "|" + p2.getTime();
                });
                rec(sb, "pat", () -> sdf.toPattern() + "|" + sdf.toLocalizedPattern());
            }
            case 39 -> { // SimpleDateFormat applyPattern, symbols, clone, equals, hashCode, lenient vs strict, bad inputs
                SimpleDateFormat s1 = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.ENGLISH);
                s1.setTimeZone(TimeZone.getTimeZone("UTC"));
                s1.set2DigitYearStart(new Date(0L));
                Date d = new Date(1_700_000_000_000L + r.range(-50_000_000, 50_000_000) * 1000L);
                StringBuffer buf = new StringBuffer("P:");
                FieldPosition fp = new FieldPosition(0);
                s1.format(d, buf, fp);
                rec(sb, "fbuf", () -> buf + "|" + fp.getBeginIndex() + "," + fp.getEndIndex());
                rec(sb, "aci", () -> s1.formatToCharacterIterator(d).getEndIndex());
                SimpleDateFormat s2 = (SimpleDateFormat) s1.clone();
                rec(sb, "eq", () -> s1.equals(s2) + "," + (s1.hashCode() == s2.hashCode()));
                s2.applyPattern("yyyy/MM/dd");
                s2.applyLocalizedPattern("yyyy-MM-dd");
                s2.setDateFormatSymbols(DateFormatSymbols.getInstance(Locale.ENGLISH));
                rec(sb, "sym", () -> s2.getDateFormatSymbols().getMonths()[0] + "|" + s2.format(d) + "|" + s1.equals(s2));
                s2.setLenient(true);
                rec(sb, "lenT", () -> s2.parse("2024-02-30").getTime());
                s2.setLenient(false);
                rec(sb, "lenF", () -> s2.parse("2024-02-30"));
                rec(sb, "badP", () -> new SimpleDateFormat("yyyy-QQQ", Locale.ROOT));
            }
            case 40 -> { // ParsePosition full API
                int idx = r.range(-2, 10);
                int err = r.range(-2, 10);
                ParsePosition p1 = new ParsePosition(idx);
                ParsePosition p2 = new ParsePosition(idx);
                rec(sb, "init", () -> p1.getIndex() + "," + p1.getErrorIndex() + "|" + p1);
                p1.setIndex(idx + 3);
                p1.setErrorIndex(err);
                p2.setIndex(idx + 3);
                p2.setErrorIndex(err);
                rec(sb, "mut", () -> p1.getIndex() + "," + p1.getErrorIndex() + "|" + p1
                        + "|eq=" + p1.equals(p2) + "," + (p1.hashCode() == p2.hashCode()) + "," + p1.equals("x"));
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                sdf.set2DigitYearStart(new Date(0L));
                sdf.setLenient(false);
                ParsePosition p3 = new ParsePosition(3);
                Date parsed = sdf.parse("xx 2024-13-01", p3);
                rec(sb, "fail", () -> (parsed == null ? "null" : parsed.getTime()) + "|" + p3);
            }
            case 41 -> { // Cross-type conversions & leap year boundaries
                int y = r.pick(new Integer[]{1600, 1900, 1999, 2000, 2004, 2100, 2400, 0, -4, -100, -400});
                LocalDate feb28 = LocalDate.of(y, 2, 28);
                LocalDate next = feb28.plusDays(1);
                rec(sb, "leap", () -> y + ":" + Year.isLeap(y) + "|" + feb28 + "+1=" + next + "|ly=" + feb28.lengthOfYear());
                LocalDate jan31 = LocalDate.of(y, 1, 31);
                rec(sb, "clamp", () -> jan31.plusMonths(1) + "|" + jan31.plusMonths(3) + "|" + next.plusYears(1));
                Instant i = LocalDateTime.of(next, LocalTime.NOON).toInstant(ZoneOffset.UTC);
                rec(sb, "rt", () -> LocalDateTime.ofInstant(i, ZoneOffset.UTC));
            }
            case 42 -> { // ISO week dates & ordinal dates roundtrip
                LocalDate d = randDate(r);
                rec(sb, "ord", () -> {
                    String ord = d.format(DateTimeFormatter.ISO_ORDINAL_DATE);
                    return ord + "->" + LocalDate.parse(ord, DateTimeFormatter.ISO_ORDINAL_DATE);
                });
                rec(sb, "wk", () -> {
                    String wk = d.format(DateTimeFormatter.ISO_WEEK_DATE);
                    return wk + "->" + LocalDate.parse(wk, DateTimeFormatter.ISO_WEEK_DATE);
                });
                LocalDate dec31 = LocalDate.of(r.range(2015, 2028), 12, 31);
                rec(sb, "eoy", () -> dec31 + "|" + dec31.format(DateTimeFormatter.ISO_WEEK_DATE)
                        + "|" + dec31.plusDays(1).format(DateTimeFormatter.ISO_WEEK_DATE));
            }
            case 43 -> { // RFC_1123_DATE_TIME formatting & parsing across weekdays/months/offsets
                OffsetDateTime odt = OffsetDateTime.of(LocalDateTime.of(randDate(r), randTime(r).truncatedTo(ChronoUnit.SECONDS)),
                        ZoneOffset.ofHours(r.range(-12, 12)));
                rec(sb, "rfc", () -> {
                    String s = DateTimeFormatter.RFC_1123_DATE_TIME.format(odt);
                    return s + "|od=" + OffsetDateTime.parse(s, DateTimeFormatter.RFC_1123_DATE_TIME)
                            + "|zd=" + ZonedDateTime.parse(s, DateTimeFormatter.RFC_1123_DATE_TIME);
                });
            }
            case 44 -> { // Negative years, proleptic year vs year-of-era, BCE/CE
                int y = r.pick(new Integer[]{-10000, -100, -1, 0, 1, 2024, 10000});
                LocalDate d = LocalDate.of(y, r.range(1, 12), r.range(1, 28));
                DateTimeFormatter f1 = DateTimeFormatter.ofPattern("G yyyy-MM-dd", Locale.ENGLISH);
                DateTimeFormatter f2 = DateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.ROOT);
                rec(sb, "iso", () -> d.toString() + "|era=" + d.get(ChronoField.ERA) + "|yoe=" + d.get(ChronoField.YEAR_OF_ERA));
                rec(sb, "f1", () -> f1.format(d) + "->" + LocalDate.parse(f1.format(d), f1));
                rec(sb, "f2", () -> f2.format(d) + "->" + LocalDate.parse(f2.format(d), f2));
            }
            case 45 -> { // Duration & Instant arithmetic edge values
                long sec = r.pick(new Long[]{0L, 1L, -1L, 86400L, -86400L, 1_000_000_000L, -1_000_000_000L});
                int nano = r.pick(new Integer[]{0, 1, 500_000_000, 999_999_999});
                Duration d = Duration.ofSeconds(sec, nano);
                rec(sb, "str", () -> d.toString() + "->" + Duration.parse(d.toString()));
                rec(sb, "neg", () -> d.negated() + "|abs=" + d.abs());
                rec(sb, "tr", () -> d.truncatedTo(ChronoUnit.MINUTES) + "|" + d.truncatedTo(ChronoUnit.DAYS));
                Instant i = Instant.ofEpochSecond(sec, nano);
                rec(sb, "itr", () -> i.truncatedTo(ChronoUnit.SECONDS) + "|" + i.truncatedTo(ChronoUnit.DAYS));
            }
            case 46 -> { // ZonedDateTime & OffsetDateTime timeline equality vs object equality
                Instant inst = randInstant(r);
                ZoneOffset o1 = randOffset(r);
                ZoneOffset o2 = randOffset(r);
                OffsetDateTime od1 = OffsetDateTime.ofInstant(inst, o1);
                OffsetDateTime od2 = OffsetDateTime.ofInstant(inst, o2);
                ZonedDateTime zd1 = ZonedDateTime.ofInstant(inst, o1);
                ZonedDateTime zd2 = ZonedDateTime.ofInstant(inst, o2);
                rec(sb, "od", () -> od1.equals(od2) + "," + od1.isEqual(od2) + "," + Integer.signum(od1.compareTo(od2))
                        + "," + OffsetDateTime.timeLineOrder().compare(od1, od2));
                rec(sb, "zd", () -> zd1.equals(zd2) + "," + zd1.isEqual(zd2) + "," + Integer.signum(zd1.compareTo(zd2))
                        + "," + zd1.toEpochSecond() + "," + zd2.toEpochSecond());
            }
            case 47 -> { // SimpleDateFormat with DateFormatSymbols & custom patterns in UTC
                DateFormatSymbols dfs = new DateFormatSymbols(Locale.ENGLISH);
                SimpleDateFormat sdf = new SimpleDateFormat("G yyyy-MM-dd D w W F E u a h K k H m s S Z X", dfs);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                sdf.set2DigitYearStart(new Date(0L));
                Date d = new Date(r.range(-500_000_000, 1_800_000_000) * 1000L + r.range(0, 999));
                String out = sdf.format(d);
                rec(sb, "all", () -> out);
                SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.ROOT);
                iso.setTimeZone(TimeZone.getTimeZone("UTC"));
                iso.set2DigitYearStart(new Date(0L));
                String isoS = iso.format(d);
                rec(sb, "rt", () -> isoS + "->" + iso.parse(isoS).getTime() + "==" + d.getTime());
            }
            case 48 -> { // Null handling across java.time
                rec(sb, "n1", () -> Instant.ofEpochSecond(0).plus((Duration) null));
                rec(sb, "n2", () -> Duration.between(null, Instant.EPOCH));
                rec(sb, "n3", () -> Period.between(LocalDate.EPOCH, null));
                rec(sb, "n4", () -> LocalDate.of(2024, null, 1));
                rec(sb, "n5", () -> LocalTime.NOON.format(null));
                rec(sb, "n6", () -> ZoneId.of(null));
                rec(sb, "n7", () -> ZoneOffset.of(null));
                rec(sb, "n8", () -> Clock.fixed(null, ZoneOffset.UTC));
                rec(sb, "n9", () -> DateTimeFormatter.ofPattern(null, Locale.ROOT));
                rec(sb, "n10", () -> TemporalAdjusters.next(null));
            }
            default -> { // case 49: TemporalQueries & ChronoField interop across types
                ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(randDate(r), randTime(r)), randZone(r));
                List<TemporalAccessor> items = List.of(
                        zdt, zdt.toOffsetDateTime(), zdt.toLocalDateTime(), zdt.toLocalDate(),
                        zdt.toLocalTime(), zdt.toInstant(), Year.of(zdt.getYear()),
                        YearMonth.of(zdt.getYear(), zdt.getMonth()), zdt.getOffset());
                TemporalAccessor ta = items.get(r.nextInt(items.size()));
                rec(sb, "cls", () -> ta.getClass().getSimpleName());
                rec(sb, "qs", () -> ta.query(TemporalQueries.chronology()) + "|" + ta.query(TemporalQueries.precision())
                        + "|" + ta.query(TemporalQueries.zone()) + "|" + ta.query(TemporalQueries.zoneId())
                        + "|" + ta.query(TemporalQueries.offset()) + "|" + ta.query(TemporalQueries.localDate())
                        + "|" + ta.query(TemporalQueries.localTime()));
            }
        }
        return sb.toString();
    }
}
