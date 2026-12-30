package java.time;

import java.time.temporal.ChronoField;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalQuery;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.time.zone.ZoneRules;
import java.util.Objects;

/** The model of java.time.ZoneOffset: fixed UTC offset in [-18:00, +18:00]. */
public final class ZoneOffset extends ZoneId implements TemporalAccessor, TemporalAdjuster, Comparable<ZoneOffset> {
    private static final int MAX_SECONDS = 18 * 3600;

    public static final ZoneOffset UTC = new ZoneOffset(0);
    public static final ZoneOffset MIN = new ZoneOffset(-MAX_SECONDS);
    public static final ZoneOffset MAX = new ZoneOffset(MAX_SECONDS);

    private final int totalSeconds;
    private final String id;

    private ZoneOffset(int totalSeconds) {
        this.totalSeconds = totalSeconds;
        this.id = buildId(totalSeconds);
    }

    private static String buildId(int totalSeconds) {
        if (totalSeconds == 0) return "Z";
        int abs = Math.abs(totalSeconds);
        int h = abs / 3600;
        int m = (abs / 60) % 60;
        int s = abs % 60;
        StringBuilder b = new StringBuilder(9);
        b.append(totalSeconds < 0 ? '-' : '+');
        if (h < 10) b.append('0');
        b.append(h).append(':');
        if (m < 10) b.append('0');
        b.append(m);
        if (s != 0) {
            b.append(':');
            if (s < 10) b.append('0');
            b.append(s);
        }
        return b.toString();
    }

    public static ZoneOffset of(String offsetId) {
        Objects.requireNonNull(offsetId, "offsetId");
        if ("Z".equals(offsetId)) return UTC;
        int len = offsetId.length();
        if (len < 2) throw new DateTimeException("Invalid ID for ZoneOffset, invalid format: ".concat(offsetId));
        char first = offsetId.charAt(0);
        if (first != '+' && first != '-') {
            throw new DateTimeException("Invalid ID for ZoneOffset, plus/minus not found when expected: ".concat(offsetId));
        }
        int sign = first == '-' ? -1 : 1;
        int h, m = 0, s = 0;
        switch (len) {
            case 2 -> h = parseTwoOrOne(offsetId, 1, 1);
            case 3 -> h = parseTwoOrOne(offsetId, 1, 2);
            case 5 -> { h = parseTwoOrOne(offsetId, 1, 2); m = parseTwoOrOne(offsetId, 3, 2); }
            case 6 -> {
                if (offsetId.charAt(3) != ':') throw badOffset(offsetId);
                h = parseTwoOrOne(offsetId, 1, 2);
                m = parseTwoOrOne(offsetId, 4, 2);
            }
            case 7 -> {
                h = parseTwoOrOne(offsetId, 1, 2);
                m = parseTwoOrOne(offsetId, 3, 2);
                s = parseTwoOrOne(offsetId, 5, 2);
            }
            case 9 -> {
                if (offsetId.charAt(3) != ':' || offsetId.charAt(6) != ':') throw badOffset(offsetId);
                h = parseTwoOrOne(offsetId, 1, 2);
                m = parseTwoOrOne(offsetId, 4, 2);
                s = parseTwoOrOne(offsetId, 7, 2);
            }
            default -> throw badOffset(offsetId);
        }
        return ofHoursMinutesSeconds(sign * h, sign * m, sign * s);
    }

    private static DateTimeException badOffset(String id) {
        return new DateTimeException("Invalid ID for ZoneOffset, invalid format: ".concat(id));
    }

    private static int parseTwoOrOne(String s, int pos, int count) {
        int v = 0;
        for (int i = 0; i < count; i++) {
            char c = s.charAt(pos + i);
            if (c < '0' || c > '9') {
                throw new DateTimeException("Invalid ID for ZoneOffset, non numeric characters found: ".concat(s));
            }
            v = v * 10 + (c - '0');
        }
        return v;
    }

    public static ZoneOffset ofHours(int hours) {
        return ofHoursMinutesSeconds(hours, 0, 0);
    }

    public static ZoneOffset ofHoursMinutes(int hours, int minutes) {
        return ofHoursMinutesSeconds(hours, minutes, 0);
    }

    public static ZoneOffset ofHoursMinutesSeconds(int hours, int minutes, int seconds) {
        if (hours < -18 || hours > 18) {
            throw new DateTimeException("Zone offset hours not in valid range: value " + hours + " is not in the range -18 to 18");
        }
        if (hours > 0 && (minutes < 0 || seconds < 0)) {
            throw new DateTimeException("Zone offset minutes and seconds must be positive because hours is positive");
        }
        if (hours < 0 && (minutes > 0 || seconds > 0)) {
            throw new DateTimeException("Zone offset minutes and seconds must be negative because hours is negative");
        }
        if ((minutes > 0 && seconds < 0) || (minutes < 0 && seconds > 0)) {
            throw new DateTimeException("Zone offset minutes and seconds must have the same sign");
        }
        if (minutes < -59 || minutes > 59) {
            throw new DateTimeException("Zone offset minutes not in valid range: value " + minutes + " is not in the range -59 to 59");
        }
        if (seconds < -59 || seconds > 59) {
            throw new DateTimeException("Zone offset seconds not in valid range: value " + seconds + " is not in the range -59 to 59");
        }
        if (Math.abs(hours) == 18 && (minutes != 0 || seconds != 0)) {
            throw new DateTimeException("Zone offset not in valid range: -18:00 to +18:00");
        }
        return ofTotalSeconds(hours * 3600 + minutes * 60 + seconds);
    }

    public static ZoneOffset ofTotalSeconds(int totalSeconds) {
        if (totalSeconds < -MAX_SECONDS || totalSeconds > MAX_SECONDS) {
            throw new DateTimeException("Zone offset not in valid range: -18:00 to +18:00");
        }
        if (totalSeconds == 0) return UTC;
        if (totalSeconds == -MAX_SECONDS) return MIN;
        if (totalSeconds == MAX_SECONDS) return MAX;
        return new ZoneOffset(totalSeconds);
    }

    public static ZoneOffset from(TemporalAccessor temporal) {
        Objects.requireNonNull(temporal, "temporal");
        ZoneOffset o = temporal.query(TemporalQueries.offset());
        if (o == null) {
            throw new DateTimeException("Unable to obtain ZoneOffset from TemporalAccessor: " + temporal + " of type " + temporal.getClass().getName());
        }
        return o;
    }

    public int getTotalSeconds() { return totalSeconds; }

    @Override
    public String getId() { return id; }

    @Override
    public ZoneRules getRules() { return ZoneRules.of(this); }

    @Override
    public boolean isSupported(TemporalField field) {
        if (field instanceof ChronoField) return field == ChronoField.OFFSET_SECONDS;
        return field != null && field.isSupportedBy(this);
    }

    @Override
    public ValueRange range(TemporalField field) {
        return TemporalAccessor.super.range(field);
    }

    @Override
    public int get(TemporalField field) {
        if (field == ChronoField.OFFSET_SECONDS) return totalSeconds;
        return TemporalAccessor.super.get(field);
    }

    @Override
    public long getLong(TemporalField field) {
        if (field == ChronoField.OFFSET_SECONDS) return totalSeconds;
        if (field instanceof ChronoField) throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
        return field.getFrom(this);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.offset() || query == TemporalQueries.zone()) return (R) this;
        return TemporalAccessor.super.query(query);
    }

    @Override
    public Temporal adjustInto(Temporal temporal) {
        return temporal.with(ChronoField.OFFSET_SECONDS, totalSeconds);
    }

    @Override
    public int compareTo(ZoneOffset other) {
        return other.totalSeconds - totalSeconds;
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || (obj instanceof ZoneOffset o && totalSeconds == o.totalSeconds);
    }

    @Override
    public int hashCode() {
        return totalSeconds;
    }

    @Override
    public String toString() {
        return id;
    }
}
