package java.time;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.util.List;
import java.util.Objects;

/**
 * The model of java.time.Duration: time-based amount stored as (long seconds, int nanos) with
 * nanos always normalized to [0, 999_999_999].
 */
public final class Duration implements TemporalAmount, Comparable<Duration>, Serializable {
    public static final Duration ZERO = new Duration(0L, 0);

    private static final long NANOS_PER_SECOND = 1_000_000_000L;
    private static final BigInteger BI_NANOS_PER_SEC = BigInteger.valueOf(NANOS_PER_SECOND);

    private final long seconds;
    private final int nanos;

    private Duration(long seconds, int nanos) {
        this.seconds = seconds;
        this.nanos = nanos;
    }

    private static Duration create(long seconds, int nanos) {
        if ((seconds | nanos) == 0L) return ZERO;
        return new Duration(seconds, nanos);
    }

    public static Duration ofDays(long days) {
        return create(Math.multiplyExact(days, 86400L), 0);
    }

    public static Duration ofHours(long hours) {
        return create(Math.multiplyExact(hours, 3600L), 0);
    }

    public static Duration ofMinutes(long minutes) {
        return create(Math.multiplyExact(minutes, 60L), 0);
    }

    public static Duration ofSeconds(long seconds) {
        return create(seconds, 0);
    }

    public static Duration ofSeconds(long seconds, long nanoAdjustment) {
        long secs = Math.addExact(seconds, Math.floorDiv(nanoAdjustment, NANOS_PER_SECOND));
        int nos = (int) Math.floorMod(nanoAdjustment, NANOS_PER_SECOND);
        return create(secs, nos);
    }

    public static Duration ofMillis(long millis) {
        long secs = millis / 1000L;
        int mos = (int) (millis % 1000L);
        if (mos < 0) {
            mos += 1000;
            secs--;
        }
        return create(secs, mos * 1_000_000);
    }

    public static Duration ofNanos(long nanos) {
        long secs = nanos / NANOS_PER_SECOND;
        int nos = (int) (nanos % NANOS_PER_SECOND);
        if (nos < 0) {
            nos += (int) NANOS_PER_SECOND;
            secs--;
        }
        return create(secs, nos);
    }

    public static Duration of(long amount, TemporalUnit unit) {
        return ZERO.plus(amount, unit);
    }

    public static Duration from(TemporalAmount amount) {
        Objects.requireNonNull(amount, "amount");
        if (amount instanceof Duration d) return d;
        Duration d = ZERO;
        for (TemporalUnit unit : amount.getUnits()) {
            d = d.plus(amount.get(unit), unit);
        }
        return d;
    }

    public static Duration parse(CharSequence text) {
        Objects.requireNonNull(text, "text");
        String s = text.toString();
        int len = s.length();
        int pos = 0;
        boolean negAll = false;
        if (pos < len && (s.charAt(pos) == '-' || s.charAt(pos) == '+')) {
            negAll = s.charAt(pos) == '-';
            pos++;
        }
        if (pos >= len || (s.charAt(pos) != 'P' && s.charAt(pos) != 'p')) {
            throw new DateTimeParseException("Text cannot be parsed to a Duration", text, 0);
        }
        pos++;
        boolean seenAny = false;
        boolean inTime = false;
        long totalSec = 0L;
        long totalNano = 0L;
        int lastUnitRank = -1; // 0=D, 1=H, 2=M, 3=S
        while (pos < len) {
            char c = s.charAt(pos);
            if (c == 'T' || c == 't') {
                if (inTime || pos + 1 >= len) throw new DateTimeParseException("Text cannot be parsed to a Duration", text, 0);
                inTime = true;
                pos++;
                continue;
            }
            boolean negPart = false;
            if (c == '-' || c == '+') {
                negPart = c == '-';
                pos++;
            }
            int numStart = pos;
            while (pos < len && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') pos++;
            int fracStart = -1, fracEnd = -1;
            if (pos < len && (s.charAt(pos) == '.' || s.charAt(pos) == ',')) {
                pos++;
                fracStart = pos;
                while (pos < len && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') pos++;
                fracEnd = pos;
                if (fracEnd == fracStart) throw new DateTimeParseException("Text cannot be parsed to a Duration", text, 0);
            }
            if (pos == numStart || pos >= len) throw new DateTimeParseException("Text cannot be parsed to a Duration", text, 0);
            char unit = Character.toUpperCase(s.charAt(pos++));
            long whole;
            try {
                String digits = s.substring(numStart, fracStart >= 0 ? fracStart - 1 : pos - 1);
                whole = Long.parseLong(negPart ? "-".concat(digits) : digits);
            } catch (NumberFormatException e) {
                throw new DateTimeParseException("Text cannot be parsed to a Duration", text, numStart, e);
            }
            if (!inTime) {
                if (unit != 'D' || fracStart >= 0 || lastUnitRank >= 0) {
                    throw new DateTimeParseException("Text cannot be parsed to a Duration", text, 0);
                }
                lastUnitRank = 0;
                totalSec = Math.addExact(totalSec, Math.multiplyExact(whole, 86400L));
            } else if (unit == 'H') {
                if (fracStart >= 0 || lastUnitRank >= 1) throw new DateTimeParseException("Text cannot be parsed to a Duration", text, 0);
                lastUnitRank = 1;
                totalSec = Math.addExact(totalSec, Math.multiplyExact(whole, 3600L));
            } else if (unit == 'M') {
                if (fracStart >= 0 || lastUnitRank >= 2) throw new DateTimeParseException("Text cannot be parsed to a Duration", text, 0);
                lastUnitRank = 2;
                totalSec = Math.addExact(totalSec, Math.multiplyExact(whole, 60L));
            } else if (unit == 'S') {
                if (lastUnitRank >= 3) throw new DateTimeParseException("Text cannot be parsed to a Duration", text, 0);
                lastUnitRank = 3;
                totalSec = Math.addExact(totalSec, whole);
                if (fracStart >= 0) {
                    int fLen = fracEnd - fracStart;
                    if (fLen > 9) throw new DateTimeParseException("Text cannot be parsed to a Duration", text, 0);
                    long fVal = Long.parseLong(s.substring(fracStart, fracEnd));
                    for (int k = fLen; k < 9; k++) fVal *= 10L;
                    totalNano += negPart ? -fVal : fVal;
                }
            } else {
                throw new DateTimeParseException("Text cannot be parsed to a Duration", text, pos - 1);
            }
            seenAny = true;
        }
        if (!seenAny) throw new DateTimeParseException("Text cannot be parsed to a Duration", text, 0);
        try {
            Duration d = ofSeconds(totalSec, totalNano);
            return negAll ? d.negated() : d;
        } catch (ArithmeticException e) {
            throw new DateTimeParseException("Text cannot be parsed to a Duration", text, 0, e);
        }
    }

    public static Duration between(Temporal startInclusive, Temporal endExclusive) {
        try {
            return ofNanos(startInclusive.until(endExclusive, ChronoUnit.NANOS));
        } catch (DateTimeException | ArithmeticException ex) {
            long secs = startInclusive.until(endExclusive, ChronoUnit.SECONDS);
            long nanos;
            try {
                nanos = endExclusive.getLong(ChronoField.NANO_OF_SECOND) - startInclusive.getLong(ChronoField.NANO_OF_SECOND);
                if (secs > 0L && nanos < 0L) secs++;
                else if (secs < 0L && nanos > 0L) secs--;
            } catch (DateTimeException ex2) {
                nanos = 0L;
            }
            return ofSeconds(secs, nanos);
        }
    }

    @Override
    public long get(TemporalUnit unit) {
        if (unit == ChronoUnit.SECONDS) return seconds;
        if (unit == ChronoUnit.NANOS) return nanos;
        throw new UnsupportedTemporalTypeException("Unsupported unit: ".concat(String.valueOf(unit)));
    }

    @Override
    public List<TemporalUnit> getUnits() {
        return List.of(ChronoUnit.SECONDS, ChronoUnit.NANOS);
    }

    public boolean isZero() {
        return (seconds | nanos) == 0L;
    }

    public boolean isNegative() {
        return seconds < 0L;
    }

    public boolean isPositive() {
        return seconds > 0L || (seconds == 0L && nanos > 0);
    }

    public long getSeconds() { return seconds; }

    public int getNano() { return nanos; }

    public Duration withSeconds(long seconds) {
        return create(seconds, nanos);
    }

    public Duration withNanos(int nanoOfSecond) {
        ChronoField.NANO_OF_SECOND.checkValidIntValue(nanoOfSecond);
        return create(seconds, nanoOfSecond);
    }

    public Duration plus(Duration duration) {
        return plus(duration.seconds, duration.nanos);
    }

    public Duration plus(long amountToAdd, TemporalUnit unit) {
        Objects.requireNonNull(unit, "unit");
        if (unit == ChronoUnit.DAYS) return plus(Math.multiplyExact(amountToAdd, 86400L), 0L);
        if (unit.isDurationEstimated()) throw new UnsupportedTemporalTypeException("Unit must not have an estimated duration");
        if (amountToAdd == 0L) return this;
        if (unit instanceof ChronoUnit cu) {
            return switch (cu) {
                case NANOS -> plusNanos(amountToAdd);
                case MICROS -> plusSeconds((amountToAdd / 1_000_000L) * 1L).plusNanos((amountToAdd % 1_000_000L) * 1000L);
                case MILLIS -> plusMillis(amountToAdd);
                case SECONDS -> plusSeconds(amountToAdd);
                default -> plusSeconds(Math.multiplyExact(unit.getDuration().seconds, amountToAdd));
            };
        }
        Duration d = unit.getDuration().multipliedBy(amountToAdd);
        return plusSeconds(d.seconds).plusNanos(d.nanos);
    }

    public Duration plusDays(long daysToAdd) { return plus(Math.multiplyExact(daysToAdd, 86400L), 0L); }

    public Duration plusHours(long hoursToAdd) { return plus(Math.multiplyExact(hoursToAdd, 3600L), 0L); }

    public Duration plusMinutes(long minutesToAdd) { return plus(Math.multiplyExact(minutesToAdd, 60L), 0L); }

    public Duration plusSeconds(long secondsToAdd) { return plus(secondsToAdd, 0L); }

    public Duration plusMillis(long millisToAdd) { return plus(millisToAdd / 1000L, (millisToAdd % 1000L) * 1_000_000L); }

    public Duration plusNanos(long nanosToAdd) { return plus(0L, nanosToAdd); }

    private Duration plus(long secondsToAdd, long nanosToAdd) {
        if ((secondsToAdd | nanosToAdd) == 0L) return this;
        long s = Math.addExact(seconds, secondsToAdd);
        s = Math.addExact(s, nanosToAdd / NANOS_PER_SECOND);
        long n = nanos + (nanosToAdd % NANOS_PER_SECOND);
        return ofSeconds(s, n);
    }

    public Duration minus(Duration duration) {
        long s = duration.seconds;
        int n = duration.nanos;
        if (s == Long.MIN_VALUE) return plus(Long.MAX_VALUE, -n).plus(1L, 0L);
        return plus(-s, -n);
    }

    public Duration minus(long amountToSubtract, TemporalUnit unit) {
        return amountToSubtract == Long.MIN_VALUE
                ? plus(Long.MAX_VALUE, unit).plus(1L, unit)
                : plus(-amountToSubtract, unit);
    }

    public Duration minusDays(long days) { return days == Long.MIN_VALUE ? plusDays(Long.MAX_VALUE).plusDays(1) : plusDays(-days); }

    public Duration minusHours(long hours) { return hours == Long.MIN_VALUE ? plusHours(Long.MAX_VALUE).plusHours(1) : plusHours(-hours); }

    public Duration minusMinutes(long mins) { return mins == Long.MIN_VALUE ? plusMinutes(Long.MAX_VALUE).plusMinutes(1) : plusMinutes(-mins); }

    public Duration minusSeconds(long secs) { return secs == Long.MIN_VALUE ? plusSeconds(Long.MAX_VALUE).plusSeconds(1) : plusSeconds(-secs); }

    public Duration minusMillis(long ms) { return ms == Long.MIN_VALUE ? plusMillis(Long.MAX_VALUE).plusMillis(1) : plusMillis(-ms); }

    public Duration minusNanos(long ns) { return ns == Long.MIN_VALUE ? plusNanos(Long.MAX_VALUE).plusNanos(1) : plusNanos(-ns); }

    private BigDecimal toBigDecimalSeconds() {
        return BigDecimal.valueOf(seconds).add(BigDecimal.valueOf(nanos, 9));
    }

    private static Duration fromBigDecimalSeconds(BigDecimal bd) {
        BigInteger totalNanos = bd.movePointRight(9).toBigIntegerExact();
        BigInteger[] qr = totalNanos.divideAndRemainder(BI_NANOS_PER_SEC);
        if (qr[0].bitLength() > 63) throw new ArithmeticException("Exceeds capacity of Duration: " + totalNanos);
        return ofSeconds(qr[0].longValueExact(), qr[1].intValueExact());
    }

    public Duration multipliedBy(long multiplicand) {
        if (multiplicand == 0L) return ZERO;
        if (multiplicand == 1L) return this;
        return fromBigDecimalSeconds(toBigDecimalSeconds().multiply(BigDecimal.valueOf(multiplicand)));
    }

    public Duration dividedBy(long divisor) {
        if (divisor == 0L) throw new ArithmeticException("Cannot divide by zero");
        if (divisor == 1L) return this;
        return fromBigDecimalSeconds(toBigDecimalSeconds().divide(BigDecimal.valueOf(divisor), RoundingMode.DOWN));
    }

    public long dividedBy(Duration divisor) {
        Objects.requireNonNull(divisor, "divisor");
        return toBigDecimalSeconds().divideToIntegralValue(divisor.toBigDecimalSeconds()).longValueExact();
    }

    public Duration negated() {
        return multipliedBy(-1L);
    }

    public Duration abs() {
        return isNegative() ? negated() : this;
    }

    @Override
    public Temporal addTo(Temporal temporal) {
        if (seconds != 0L) temporal = temporal.plus(seconds, ChronoUnit.SECONDS);
        if (nanos != 0) temporal = temporal.plus(nanos, ChronoUnit.NANOS);
        return temporal;
    }

    @Override
    public Temporal subtractFrom(Temporal temporal) {
        if (seconds != 0L) temporal = temporal.minus(seconds, ChronoUnit.SECONDS);
        if (nanos != 0) temporal = temporal.minus(nanos, ChronoUnit.NANOS);
        return temporal;
    }

    public long toDays() { return seconds / 86400L; }

    public long toHours() { return seconds / 3600L; }

    public long toMinutes() { return seconds / 60L; }

    public long toSeconds() { return seconds; }

    public long toMillis() {
        long s = seconds;
        long n = nanos;
        if (s < 0L) {
            s++;
            n -= NANOS_PER_SECOND;
        }
        return Math.addExact(Math.multiplyExact(s, 1000L), n / 1_000_000L);
    }

    public long toNanos() {
        long s = seconds;
        long n = nanos;
        if (s < 0L) {
            s++;
            n -= NANOS_PER_SECOND;
        }
        return Math.addExact(Math.multiplyExact(s, NANOS_PER_SECOND), n);
    }

    public long toDaysPart() { return seconds / 86400L; }

    public int toHoursPart() { return (int) (toHours() % 24L); }

    public int toMinutesPart() { return (int) (toMinutes() % 60L); }

    public int toSecondsPart() { return (int) (seconds % 60L); }

    public int toMillisPart() { return nanos / 1_000_000; }

    public int toNanosPart() { return nanos; }

    public Duration truncatedTo(TemporalUnit unit) {
        Objects.requireNonNull(unit, "unit");
        if (unit == ChronoUnit.SECONDS && (seconds >= 0L || nanos == 0)) return create(seconds, 0);
        if (unit == ChronoUnit.NANOS) return this;
        Duration unitDur = unit.getDuration();
        if (unitDur.seconds > 86400L) throw new UnsupportedTemporalTypeException("Unit is too large to be used for truncation");
        long durNanos = unitDur.toNanos();
        if ((86400L * NANOS_PER_SECOND) % durNanos != 0L) {
            throw new UnsupportedTemporalTypeException("Unit must divide into a standard day without remainder");
        }
        long nod = (seconds % 86400L) * NANOS_PER_SECOND + nanos;
        long result = (nod / durNanos) * durNanos;
        return plusNanos(result - nod);
    }

    @Override
    public int compareTo(Duration other) {
        int cmp = Long.compare(seconds, other.seconds);
        return cmp != 0 ? cmp : nanos - other.nanos;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Duration d && seconds == d.seconds && nanos == d.nanos;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(seconds) + 51 * nanos;
    }

    @Override
    public String toString() {
        if (this == ZERO || (seconds == 0L && nanos == 0)) return "PT0S";
        long effSecs = seconds;
        int effNanos = nanos;
        if (effSecs < 0L && effNanos > 0) effSecs++;
        long hours = effSecs / 3600L;
        int minutes = (int) ((effSecs % 3600L) / 60L);
        int secs = (int) (effSecs % 60L);
        StringBuilder b = new StringBuilder(24);
        b.append("PT");
        if (hours != 0L) b.append(hours).append('H');
        if (minutes != 0) b.append(minutes).append('M');
        if (secs == 0 && effNanos == 0 && b.length() > 2) return b.toString();
        if (seconds < 0L && effNanos > 0) {
            if (secs == 0) b.append("-0");
            else b.append(secs);
        } else {
            b.append(secs);
        }
        if (effNanos > 0) {
            int frac = seconds < 0L ? (int) (NANOS_PER_SECOND - effNanos) : effNanos;
            String digits = Integer.toString(frac + 1_000_000_000).substring(1);
            int end = digits.length();
            while (end > 0 && digits.charAt(end - 1) == '0') end--;
            b.append('.').append(digits, 0, end);
        }
        b.append('S');
        return b.toString();
    }
}
