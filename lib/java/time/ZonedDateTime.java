package java.time;

import java.io.Serializable;
import java.time.chrono.ChronoZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalQuery;
import java.time.temporal.TemporalUnit;
import java.time.temporal.ValueRange;
import java.time.zone.ZoneOffsetTransition;
import java.time.zone.ZoneRules;
import java.util.List;
import java.util.Objects;

/** The model of java.time.ZonedDateTime: date-time with a ZoneId and resolved ZoneOffset. */
public final class ZonedDateTime implements Temporal, ChronoZonedDateTime<LocalDate>, Serializable {
    private final LocalDateTime dateTime;
    private final ZoneOffset offset;
    private final ZoneId zone;

    private ZonedDateTime(LocalDateTime dateTime, ZoneOffset offset, ZoneId zone) {
        this.dateTime = dateTime;
        this.offset = offset;
        this.zone = zone;
    }

    public static ZonedDateTime now() { return now(Clock.systemDefaultZone()); }

    public static ZonedDateTime now(ZoneId zone) { return now(Clock.system(zone)); }

    public static ZonedDateTime now(Clock clock) {
        Objects.requireNonNull(clock, "clock");
        return ofInstant(clock.instant(), clock.getZone());
    }

    public static ZonedDateTime of(LocalDate date, LocalTime time, ZoneId zone) {
        return of(LocalDateTime.of(date, time), zone);
    }

    public static ZonedDateTime of(LocalDateTime localDateTime, ZoneId zone) {
        return ofLocal(localDateTime, zone, null);
    }

    public static ZonedDateTime of(int year, int month, int dayOfMonth, int hour, int minute, int second, int nanoOfSecond, ZoneId zone) {
        return ofLocal(LocalDateTime.of(year, month, dayOfMonth, hour, minute, second, nanoOfSecond), zone, null);
    }

    public static ZonedDateTime ofLocal(LocalDateTime localDateTime, ZoneId zone, ZoneOffset preferredOffset) {
        Objects.requireNonNull(localDateTime, "localDateTime");
        Objects.requireNonNull(zone, "zone");
        if (zone instanceof ZoneOffset zo) return new ZonedDateTime(localDateTime, zo, zo);
        ZoneRules rules = zone.getRules();
        List<ZoneOffset> valid = rules.getValidOffsets(localDateTime);
        ZoneOffset resolved;
        if (valid.size() == 1) {
            resolved = valid.get(0);
        } else if (valid.isEmpty()) {
            ZoneOffsetTransition tr = rules.getTransition(localDateTime);
            localDateTime = localDateTime.plusSeconds(tr.getDuration().getSeconds());
            resolved = tr.getOffsetAfter();
        } else {
            resolved = (preferredOffset != null && valid.contains(preferredOffset)) ? preferredOffset : valid.get(0);
        }
        return new ZonedDateTime(localDateTime, resolved, zone);
    }

    public static ZonedDateTime ofInstant(Instant instant, ZoneId zone) {
        Objects.requireNonNull(instant, "instant");
        Objects.requireNonNull(zone, "zone");
        return create(instant.getEpochSecond(), instant.getNano(), zone);
    }

    public static ZonedDateTime ofInstant(LocalDateTime localDateTime, ZoneOffset offset, ZoneId zone) {
        Objects.requireNonNull(localDateTime, "localDateTime");
        Objects.requireNonNull(offset, "offset");
        Objects.requireNonNull(zone, "zone");
        if (zone.getRules().isValidOffset(localDateTime, offset)) {
            return new ZonedDateTime(localDateTime, offset, zone);
        }
        return create(localDateTime.toEpochSecond(offset), localDateTime.getNano(), zone);
    }

    public static ZonedDateTime ofStrict(LocalDateTime localDateTime, ZoneOffset offset, ZoneId zone) {
        Objects.requireNonNull(localDateTime, "localDateTime");
        Objects.requireNonNull(offset, "offset");
        Objects.requireNonNull(zone, "zone");
        ZoneRules rules = zone.getRules();
        if (!rules.isValidOffset(localDateTime, offset)) {
            ZoneOffsetTransition tr = rules.getTransition(localDateTime);
            if (tr != null && tr.isGap()) {
                throw new DateTimeException("LocalDateTime '" + localDateTime + "' does not exist in zone '" + zone + "' due to a gap in the local time-line");
            }
            throw new DateTimeException("ZoneOffset '" + offset + "' is not valid for LocalDateTime '" + localDateTime + "' in zone '" + zone + "'");
        }
        return new ZonedDateTime(localDateTime, offset, zone);
    }

    private static ZonedDateTime create(long epochSecond, int nanoOfSecond, ZoneId zone) {
        ZoneOffset off = zone.getRules().getOffset(Instant.ofEpochSecond(epochSecond, nanoOfSecond));
        return new ZonedDateTime(LocalDateTime.ofEpochSecond(epochSecond, nanoOfSecond, off), off, zone);
    }

    public static ZonedDateTime from(TemporalAccessor temporal) {
        if (temporal instanceof ZonedDateTime zdt) return zdt;
        Objects.requireNonNull(temporal, "temporal");
        ZoneId z = ZoneId.from(temporal);
        if (temporal.isSupported(ChronoField.INSTANT_SECONDS)) {
            return create(temporal.getLong(ChronoField.INSTANT_SECONDS), temporal.get(ChronoField.NANO_OF_SECOND), z);
        }
        return of(LocalDate.from(temporal), LocalTime.from(temporal), z);
    }

    public static ZonedDateTime parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ISO_ZONED_DATE_TIME);
    }

    public static ZonedDateTime parse(CharSequence text, DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.parse(text, ZonedDateTime::from);
    }

    private ZonedDateTime resolveLocal(LocalDateTime dt) { return ofLocal(dt, zone, offset); }

    private ZonedDateTime resolveInstant(LocalDateTime dt) { return ofInstant(dt, offset, zone); }

    private ZonedDateTime resolveOffset(ZoneOffset off) {
        return (!off.equals(offset) && zone.getRules().isValidOffset(dateTime, off)) ? new ZonedDateTime(dateTime, off, zone) : this;
    }

    @Override public ZoneOffset getOffset() { return offset; }
    @Override public ZoneId getZone() { return zone; }
    @Override public LocalDateTime toLocalDateTime() { return dateTime; }
    @Override public LocalDate toLocalDate() { return dateTime.toLocalDate(); }
    @Override public LocalTime toLocalTime() { return dateTime.toLocalTime(); }
    public OffsetDateTime toOffsetDateTime() { return OffsetDateTime.of(dateTime, offset); }

    public int getYear() { return dateTime.getYear(); }
    public int getMonthValue() { return dateTime.getMonthValue(); }
    public Month getMonth() { return dateTime.getMonth(); }
    public int getDayOfMonth() { return dateTime.getDayOfMonth(); }
    public int getDayOfYear() { return dateTime.getDayOfYear(); }
    public DayOfWeek getDayOfWeek() { return dateTime.getDayOfWeek(); }
    public int getHour() { return dateTime.getHour(); }
    public int getMinute() { return dateTime.getMinute(); }
    public int getSecond() { return dateTime.getSecond(); }
    public int getNano() { return dateTime.getNano(); }

    @Override
    public ZonedDateTime withEarlierOffsetAtOverlap() {
        ZoneOffsetTransition tr = zone.getRules().getTransition(dateTime);
        if (tr != null && tr.isOverlap()) {
            ZoneOffset earlier = tr.getOffsetBefore();
            if (!earlier.equals(offset)) return new ZonedDateTime(dateTime, earlier, zone);
        }
        return this;
    }

    @Override
    public ZonedDateTime withLaterOffsetAtOverlap() {
        ZoneOffsetTransition tr = zone.getRules().getTransition(dateTime);
        if (tr != null && tr.isOverlap()) {
            ZoneOffset later = tr.getOffsetAfter();
            if (!later.equals(offset)) return new ZonedDateTime(dateTime, later, zone);
        }
        return this;
    }

    @Override
    public ZonedDateTime withZoneSameLocal(ZoneId zone) {
        Objects.requireNonNull(zone, "zone");
        return this.zone.equals(zone) ? this : ofLocal(dateTime, zone, offset);
    }

    @Override
    public ZonedDateTime withZoneSameInstant(ZoneId zone) {
        Objects.requireNonNull(zone, "zone");
        return this.zone.equals(zone) ? this : create(dateTime.toEpochSecond(offset), dateTime.getNano(), zone);
    }

    public ZonedDateTime withFixedOffsetZone() {
        return zone.equals(offset) ? this : new ZonedDateTime(dateTime, offset, offset);
    }

    @Override
    public boolean isSupported(TemporalField field) {
        return field instanceof ChronoField || (field != null && field.isSupportedBy(this));
    }

    @Override
    public boolean isSupported(TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) return cu != ChronoUnit.FOREVER;
        return unit != null && unit.isSupportedBy(this);
    }

    @Override
    public ValueRange range(TemporalField field) {
        if (field instanceof ChronoField cf) {
            if (cf == ChronoField.INSTANT_SECONDS || cf == ChronoField.OFFSET_SECONDS) return cf.range();
            return dateTime.range(cf);
        }
        return field.rangeRefinedBy(this);
    }

    @Override
    public int get(TemporalField field) {
        if (field instanceof ChronoField cf) {
            if (cf == ChronoField.INSTANT_SECONDS) throw new java.time.temporal.UnsupportedTemporalTypeException("Invalid field 'InstantSeconds' for get() method, use getLong() instead");
            if (cf == ChronoField.OFFSET_SECONDS) return offset.getTotalSeconds();
            return dateTime.get(cf);
        }
        return ChronoZonedDateTime.super.get(field);
    }

    @Override
    public long getLong(TemporalField field) {
        if (field instanceof ChronoField cf) {
            if (cf == ChronoField.INSTANT_SECONDS) return toEpochSecond();
            if (cf == ChronoField.OFFSET_SECONDS) return offset.getTotalSeconds();
            return dateTime.getLong(cf);
        }
        return field.getFrom(this);
    }

    @Override
    public ZonedDateTime with(TemporalAdjuster adjuster) {
        if (adjuster instanceof LocalDate d) return resolveLocal(LocalDateTime.of(d, dateTime.toLocalTime()));
        if (adjuster instanceof LocalTime t) return resolveLocal(LocalDateTime.of(dateTime.toLocalDate(), t));
        if (adjuster instanceof LocalDateTime dt) return resolveLocal(dt);
        if (adjuster instanceof OffsetDateTime odt) return ofLocal(odt.toLocalDateTime(), zone, odt.getOffset());
        if (adjuster instanceof Instant i) return create(i.getEpochSecond(), i.getNano(), zone);
        if (adjuster instanceof ZoneOffset o) return resolveOffset(o);
        return (ZonedDateTime) adjuster.adjustInto(this);
    }

    @Override
    public ZonedDateTime with(TemporalField field, long newValue) {
        if (field instanceof ChronoField cf) {
            return switch (cf) {
                case INSTANT_SECONDS -> create(newValue, getNano(), zone);
                case OFFSET_SECONDS -> resolveOffset(ZoneOffset.ofTotalSeconds(cf.checkValidIntValue(newValue)));
                default -> resolveLocal(dateTime.with(cf, newValue));
            };
        }
        return field.adjustInto(this, newValue);
    }

    public ZonedDateTime withYear(int y) { return resolveLocal(dateTime.withYear(y)); }
    public ZonedDateTime withMonth(int m) { return resolveLocal(dateTime.withMonth(m)); }
    public ZonedDateTime withDayOfMonth(int d) { return resolveLocal(dateTime.withDayOfMonth(d)); }
    public ZonedDateTime withDayOfYear(int d) { return resolveLocal(dateTime.withDayOfYear(d)); }
    public ZonedDateTime withHour(int h) { return resolveLocal(dateTime.withHour(h)); }
    public ZonedDateTime withMinute(int m) { return resolveLocal(dateTime.withMinute(m)); }
    public ZonedDateTime withSecond(int s) { return resolveLocal(dateTime.withSecond(s)); }
    public ZonedDateTime withNano(int n) { return resolveLocal(dateTime.withNano(n)); }
    public ZonedDateTime truncatedTo(TemporalUnit u) { return resolveLocal(dateTime.truncatedTo(u)); }

    @Override
    public ZonedDateTime plus(TemporalAmount a) {
        if (a instanceof Period p) return resolveLocal(dateTime.plus(p));
        return (ZonedDateTime) a.addTo(this);
    }

    @Override
    public ZonedDateTime plus(long a, TemporalUnit u) {
        if (u instanceof ChronoUnit cu) {
            return cu.isDateBased() ? resolveLocal(dateTime.plus(a, u)) : resolveInstant(dateTime.plus(a, u));
        }
        return u.addTo(this, a);
    }

    public ZonedDateTime plusYears(long y) { return resolveLocal(dateTime.plusYears(y)); }
    public ZonedDateTime plusMonths(long m) { return resolveLocal(dateTime.plusMonths(m)); }
    public ZonedDateTime plusWeeks(long w) { return resolveLocal(dateTime.plusWeeks(w)); }
    public ZonedDateTime plusDays(long d) { return resolveLocal(dateTime.plusDays(d)); }
    public ZonedDateTime plusHours(long h) { return resolveInstant(dateTime.plusHours(h)); }
    public ZonedDateTime plusMinutes(long m) { return resolveInstant(dateTime.plusMinutes(m)); }
    public ZonedDateTime plusSeconds(long s) { return resolveInstant(dateTime.plusSeconds(s)); }
    public ZonedDateTime plusNanos(long n) { return resolveInstant(dateTime.plusNanos(n)); }

    @Override
    public ZonedDateTime minus(TemporalAmount a) {
        if (a instanceof Period p) return resolveLocal(dateTime.minus(p));
        return (ZonedDateTime) a.subtractFrom(this);
    }

    @Override
    public ZonedDateTime minus(long a, TemporalUnit u) {
        return a == Long.MIN_VALUE ? plus(Long.MAX_VALUE, u).plus(1L, u) : plus(-a, u);
    }

    public ZonedDateTime minusYears(long y) { return resolveLocal(dateTime.minusYears(y)); }
    public ZonedDateTime minusMonths(long m) { return resolveLocal(dateTime.minusMonths(m)); }
    public ZonedDateTime minusWeeks(long w) { return resolveLocal(dateTime.minusWeeks(w)); }
    public ZonedDateTime minusDays(long d) { return resolveLocal(dateTime.minusDays(d)); }
    public ZonedDateTime minusHours(long h) { return resolveInstant(dateTime.minusHours(h)); }
    public ZonedDateTime minusMinutes(long m) { return resolveInstant(dateTime.minusMinutes(m)); }
    public ZonedDateTime minusSeconds(long s) { return resolveInstant(dateTime.minusSeconds(s)); }
    public ZonedDateTime minusNanos(long n) { return resolveInstant(dateTime.minusNanos(n)); }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.localDate()) return (R) toLocalDate();
        return ChronoZonedDateTime.super.query(query);
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        ZonedDateTime end = from(endExclusive);
        if (unit instanceof ChronoUnit cu) {
            ZonedDateTime converted = end.withZoneSameInstant(zone);
            return cu.isDateBased()
                    ? dateTime.until(converted.dateTime, unit)
                    : toOffsetDateTime().until(converted.toOffsetDateTime(), unit);
        }
        return unit.between(this, end);
    }

    public String format(DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.format(this);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof ZonedDateTime o && dateTime.equals(o.dateTime)
                && offset.equals(o.offset) && zone.equals(o.zone);
    }

    @Override
    public int hashCode() {
        return dateTime.hashCode() ^ offset.hashCode() ^ Integer.rotateLeft(zone.hashCode(), 3);
    }

    @Override
    public String toString() {
        String s = dateTime.toString().concat(offset.toString());
        if (!offset.equals(zone)) s = s.concat("[").concat(zone.toString()).concat("]");
        return s;
    }
}
