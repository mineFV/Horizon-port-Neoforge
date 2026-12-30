package java.time.format;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.Year;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.chrono.Chronology;
import java.time.chrono.IsoChronology;
import java.time.temporal.ChronoField;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalQuery;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Resolves raw parsed field values into LocalDate, LocalTime, ZoneId/ZoneOffset,
 * excess days, and leap-second state according to ResolverStyle.
 */
final class ResolvedTemporal implements TemporalAccessor {
    final Map<TemporalField, Long> fields;
    ZoneId zone;
    Chronology chrono;
    boolean leapSecond;
    LocalDate date;
    LocalTime time;
    Period excessDays = Period.ZERO;

    ResolvedTemporal(ScanFrame frame, Chronology fallbackChrono, ZoneId fallbackZone) {
        this.fields = new LinkedHashMap<>(frame.fields);
        this.zone = frame.zone != null ? frame.zone : fallbackZone;
        this.chrono = frame.chrono != null ? frame.chrono : (fallbackChrono != null ? fallbackChrono : IsoChronology.INSTANCE);
        this.leapSecond = frame.leapSecond;
    }

    /** Produces an unresolved TemporalAccessor snapshot (used by parseUnresolved). */
    TemporalAccessor asRawView() {
        return this;
    }

    void settle(ResolverStyle style, Set<TemporalField> filter) {
        if (filter != null) {
            fields.keySet().retainAll(filter);
        }
        settleInstant();
        settleDate(style);
        settleTime(style);
        crossValidate();
        fillDerivedFromInstant();
    }

    private void settleInstant() {
        Long instSec = fields.get(ChronoField.INSTANT_SECONDS);
        if (instSec == null) return;
        ZoneOffset off = null;
        Long offSec = fields.get(ChronoField.OFFSET_SECONDS);
        if (offSec != null) {
            off = ZoneOffset.ofTotalSeconds(ChronoField.OFFSET_SECONDS.checkValidIntValue(offSec));
        } else if (zone != null) {
            off = zone.getRules().getOffset(Instant.ofEpochSecond(instSec));
        }
        if (off != null) {
            long nano = fields.getOrDefault(ChronoField.NANO_OF_SECOND, 0L);
            LocalDateTime ldt = LocalDateTime.ofEpochSecond(instSec, (int) nano, off);
            fields.put(ChronoField.EPOCH_DAY, ldt.toLocalDate().toEpochDay());
            fields.put(ChronoField.NANO_OF_DAY, ldt.toLocalTime().toNanoOfDay());
        }
    }

    private void settleDate(ResolverStyle style) {
        if (fields.containsKey(ChronoField.EPOCH_DAY)) {
            long ep = fields.remove(ChronoField.EPOCH_DAY);
            ChronoField.EPOCH_DAY.checkValidValue(ep);
            date = LocalDate.ofEpochDay(ep);
            return;
        }
        // Resolve PROLEPTIC_MONTH -> YEAR + MONTH_OF_YEAR
        Long pm = fields.remove(ChronoField.PROLEPTIC_MONTH);
        if (pm != null) {
            if (style != ResolverStyle.LENIENT) ChronoField.PROLEPTIC_MONTH.checkValidValue(pm);
            putChecked(ChronoField.MONTH_OF_YEAR, Math.floorMod(pm, 12L) + 1L);
            putChecked(ChronoField.YEAR, Math.floorDiv(pm, 12L));
        }
        // Resolve YEAR_OF_ERA + ERA -> YEAR
        Long yoe = fields.remove(ChronoField.YEAR_OF_ERA);
        if (yoe != null) {
            if (style != ResolverStyle.LENIENT) ChronoField.YEAR_OF_ERA.checkValidValue(yoe);
            Long era = fields.remove(ChronoField.ERA);
            if (era == null) {
                Long y = fields.get(ChronoField.YEAR);
                if (style == ResolverStyle.STRICT) {
                    if (y != null) {
                        putChecked(ChronoField.YEAR, y > 0 ? yoe : 1L - yoe);
                    } else {
                        fields.put(ChronoField.YEAR_OF_ERA, yoe);
                    }
                } else {
                    putChecked(ChronoField.YEAR, (y == null || y > 0) ? yoe : 1L - yoe);
                }
            } else if (era == 1L) {
                putChecked(ChronoField.YEAR, yoe);
            } else if (era == 0L) {
                putChecked(ChronoField.YEAR, 1L - yoe);
            } else {
                throw new DateTimeException("Invalid value for era: " + era);
            }
        } else if (fields.containsKey(ChronoField.ERA)) {
            ChronoField.ERA.checkValidValue(fields.get(ChronoField.ERA));
        }

        // Resolve ISO week date: WEEK_BASED_YEAR + WEEK_OF_WEEK_BASED_YEAR + DAY_OF_WEEK
        if (fields.containsKey(IsoFields.WEEK_BASED_YEAR)
                && fields.containsKey(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
                && fields.containsKey(ChronoField.DAY_OF_WEEK)) {
            int wby = IsoFields.WEEK_BASED_YEAR.range().checkValidIntValue(
                    fields.remove(IsoFields.WEEK_BASED_YEAR), IsoFields.WEEK_BASED_YEAR);
            long week = fields.remove(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
            long dow = fields.remove(ChronoField.DAY_OF_WEEK);
            LocalDate jan4 = LocalDate.of(wby, 1, 4);
            LocalDate week1Mon = jan4.minusDays(jan4.getDayOfWeek().getValue() - 1);
            if (style == ResolverStyle.LENIENT) {
                date = week1Mon.plusWeeks(week - 1L).plusDays(dow - 1L);
            } else {
                int dowInt = ChronoField.DAY_OF_WEEK.checkValidIntValue(dow);
                int maxWeek = (int) IsoFields.WEEK_OF_WEEK_BASED_YEAR.rangeRefinedBy(jan4).getMaximum();
                if (week < 1 || week > maxWeek) {
                    throw new DateTimeException("Invalid value for WeekOfWeekBasedYear: " + week);
                }
                date = week1Mon.plusWeeks(week - 1L).plusDays(dowInt - 1L);
            }
            return;
        }

        // Resolve YEAR + MONTH_OF_YEAR + DAY_OF_MONTH
        if (fields.containsKey(ChronoField.YEAR)) {
            if (fields.containsKey(ChronoField.MONTH_OF_YEAR) && fields.containsKey(ChronoField.DAY_OF_MONTH)) {
                int y = ChronoField.YEAR.checkValidIntValue(fields.remove(ChronoField.YEAR));
                long m = fields.remove(ChronoField.MONTH_OF_YEAR);
                long d = fields.remove(ChronoField.DAY_OF_MONTH);
                if (style == ResolverStyle.LENIENT) {
                    date = LocalDate.of(y, 1, 1).plusMonths(m - 1L).plusDays(d - 1L);
                } else {
                    int mi = ChronoField.MONTH_OF_YEAR.checkValidIntValue(m);
                    int di = ChronoField.DAY_OF_MONTH.checkValidIntValue(d);
                    if (style == ResolverStyle.SMART) {
                        int maxD = LocalDate.of(y, mi, 1).lengthOfMonth();
                        if (di > maxD) di = maxD;
                    }
                    date = LocalDate.of(y, mi, di);
                }
                return;
            }
            if (fields.containsKey(ChronoField.DAY_OF_YEAR)) {
                int y = ChronoField.YEAR.checkValidIntValue(fields.remove(ChronoField.YEAR));
                long doy = fields.remove(ChronoField.DAY_OF_YEAR);
                if (style == ResolverStyle.LENIENT) {
                    date = LocalDate.of(y, 1, 1).plusDays(doy - 1L);
                } else {
                    int doyi = ChronoField.DAY_OF_YEAR.checkValidIntValue(doy);
                    date = LocalDate.ofYearDay(y, doyi);
                }
                return;
            }
        }
    }

    private void settleTime(ResolverStyle style) {
        // Combine clock/12-hour/am-pm fields into HOUR_OF_DAY
        if (fields.containsKey(ChronoField.CLOCK_HOUR_OF_DAY)) {
            long ch = fields.remove(ChronoField.CLOCK_HOUR_OF_DAY);
            if (style == ResolverStyle.STRICT || (style == ResolverStyle.SMART && ch != 0)) {
                ChronoField.CLOCK_HOUR_OF_DAY.checkValidValue(ch);
            }
            putChecked(ChronoField.HOUR_OF_DAY, ch == 24L ? 0L : ch);
        }
        if (fields.containsKey(ChronoField.CLOCK_HOUR_OF_AMPM)) {
            long ch = fields.remove(ChronoField.CLOCK_HOUR_OF_AMPM);
            if (style == ResolverStyle.STRICT || (style == ResolverStyle.SMART && ch != 0)) {
                ChronoField.CLOCK_HOUR_OF_AMPM.checkValidValue(ch);
            }
            putChecked(ChronoField.HOUR_OF_AMPM, ch == 12L ? 0L : ch);
        }
        if (fields.containsKey(ChronoField.AMPM_OF_DAY) && fields.containsKey(ChronoField.HOUR_OF_AMPM)) {
            long ap = fields.remove(ChronoField.AMPM_OF_DAY);
            long hap = fields.remove(ChronoField.HOUR_OF_AMPM);
            if (style == ResolverStyle.LENIENT) {
                putChecked(ChronoField.HOUR_OF_DAY, ap * 12L + hap);
            } else {
                ChronoField.AMPM_OF_DAY.checkValidValue(ap);
                ChronoField.HOUR_OF_AMPM.checkValidValue(hap);
                putChecked(ChronoField.HOUR_OF_DAY, ap * 12L + hap);
            }
        }
        // Sub-second conversions
        if (fields.containsKey(ChronoField.NANO_OF_DAY)) {
            long nod = fields.remove(ChronoField.NANO_OF_DAY);
            if (style != ResolverStyle.LENIENT) ChronoField.NANO_OF_DAY.checkValidValue(nod);
            fields.put(ChronoField.HOUR_OF_DAY, Math.floorDiv(nod, 3_600_000_000_000L));
            fields.put(ChronoField.MINUTE_OF_HOUR, Math.floorDiv(Math.floorMod(nod, 3_600_000_000_000L), 60_000_000_000L));
            fields.put(ChronoField.SECOND_OF_MINUTE, Math.floorDiv(Math.floorMod(nod, 60_000_000_000L), 1_000_000_000L));
            fields.put(ChronoField.NANO_OF_SECOND, Math.floorMod(nod, 1_000_000_000L));
        }
        if (fields.containsKey(ChronoField.MICRO_OF_DAY)) {
            long uod = fields.remove(ChronoField.MICRO_OF_DAY);
            if (style != ResolverStyle.LENIENT) ChronoField.MICRO_OF_DAY.checkValidValue(uod);
            fields.put(ChronoField.SECOND_OF_DAY, Math.floorDiv(uod, 1_000_000L));
            fields.put(ChronoField.MICRO_OF_SECOND, Math.floorMod(uod, 1_000_000L));
        }
        if (fields.containsKey(ChronoField.MILLI_OF_DAY)) {
            long mod = fields.remove(ChronoField.MILLI_OF_DAY);
            if (style != ResolverStyle.LENIENT) ChronoField.MILLI_OF_DAY.checkValidValue(mod);
            fields.put(ChronoField.SECOND_OF_DAY, Math.floorDiv(mod, 1_000L));
            fields.put(ChronoField.MILLI_OF_SECOND, Math.floorMod(mod, 1_000L));
        }
        if (fields.containsKey(ChronoField.SECOND_OF_DAY)) {
            long sod = fields.remove(ChronoField.SECOND_OF_DAY);
            if (style != ResolverStyle.LENIENT) ChronoField.SECOND_OF_DAY.checkValidValue(sod);
            fields.put(ChronoField.HOUR_OF_DAY, Math.floorDiv(sod, 3600L));
            fields.put(ChronoField.MINUTE_OF_HOUR, Math.floorDiv(Math.floorMod(sod, 3600L), 60L));
            fields.put(ChronoField.SECOND_OF_MINUTE, Math.floorMod(sod, 60L));
        }
        if (fields.containsKey(ChronoField.MINUTE_OF_DAY)) {
            long mind = fields.remove(ChronoField.MINUTE_OF_DAY);
            if (style != ResolverStyle.LENIENT) ChronoField.MINUTE_OF_DAY.checkValidValue(mind);
            fields.put(ChronoField.HOUR_OF_DAY, Math.floorDiv(mind, 60L));
            fields.put(ChronoField.MINUTE_OF_HOUR, Math.floorMod(mind, 60L));
        }
        if (fields.containsKey(ChronoField.MILLI_OF_SECOND) && !fields.containsKey(ChronoField.NANO_OF_SECOND)) {
            long ms = fields.remove(ChronoField.MILLI_OF_SECOND);
            if (style != ResolverStyle.LENIENT) ChronoField.MILLI_OF_SECOND.checkValidValue(ms);
            fields.put(ChronoField.NANO_OF_SECOND, ms * 1_000_000L);
        }
        if (fields.containsKey(ChronoField.MICRO_OF_SECOND) && !fields.containsKey(ChronoField.NANO_OF_SECOND)) {
            long us = fields.remove(ChronoField.MICRO_OF_SECOND);
            if (style != ResolverStyle.LENIENT) ChronoField.MICRO_OF_SECOND.checkValidValue(us);
            fields.put(ChronoField.NANO_OF_SECOND, us * 1_000L);
        }

        Long hod = fields.get(ChronoField.HOUR_OF_DAY);
        Long moh = fields.get(ChronoField.MINUTE_OF_HOUR);
        Long som = fields.get(ChronoField.SECOND_OF_MINUTE);
        Long nos = fields.get(ChronoField.NANO_OF_SECOND);
        if (hod == null) return;

        // Check 24:00:00 in SMART mode
        if (style == ResolverStyle.SMART && hod == 24L
                && (moh == null || moh == 0L)
                && (som == null || som == 0L)
                && (nos == null || nos == 0L)) {
            hod = 0L;
            excessDays = Period.ofDays(1);
        }
        fields.remove(ChronoField.HOUR_OF_DAY);
        fields.remove(ChronoField.MINUTE_OF_HOUR);
        fields.remove(ChronoField.SECOND_OF_MINUTE);
        fields.remove(ChronoField.NANO_OF_SECOND);

        if (style == ResolverStyle.LENIENT) {
            long m = moh != null ? moh : 0L;
            long s = som != null ? som : 0L;
            long n = nos != null ? nos : 0L;
            long totalSec = hod * 3600L + m * 60L + s + Math.floorDiv(n, 1_000_000_000L);
            int nano = (int) Math.floorMod(n, 1_000_000_000L);
            long days = Math.floorDiv(totalSec, 86400L);
            int sod = (int) Math.floorMod(totalSec, 86400L);
            time = LocalTime.ofNanoOfDay(sod * 1_000_000_000L + nano);
            if (days != 0L) excessDays = Period.ofDays((int) days);
        } else {
            int h = ChronoField.HOUR_OF_DAY.checkValidIntValue(hod);
            int m = moh != null ? ChronoField.MINUTE_OF_HOUR.checkValidIntValue(moh) : 0;
            int s = som != null ? ChronoField.SECOND_OF_MINUTE.checkValidIntValue(som) : 0;
            int n = nos != null ? ChronoField.NANO_OF_SECOND.checkValidIntValue(nos) : 0;
            time = LocalTime.of(h, m, s, n);
        }
    }

    private void crossValidate() {
        if (date != null && !excessDays.isZero()) {
            date = date.plus(excessDays);
            excessDays = Period.ZERO;
        }
        if (date != null) {
            checkRemaining(date);
        }
        if (time != null) {
            checkRemaining(time);
        }
    }

    private void checkRemaining(TemporalAccessor resolved) {
        var it = fields.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            TemporalField f = e.getKey();
            if (resolved.isSupported(f)) {
                long actual = resolved.getLong(f);
                if (actual != e.getValue()) {
                    throw new DateTimeException("Conflict found: Field " + f + " " + e.getValue() + " differs from " + f + " " + actual + " derived from " + resolved);
                }
                it.remove();
            }
        }
    }

    private void fillDerivedFromInstant() {
        if (date != null && time != null) {
            Long offSec = fields.get(ChronoField.OFFSET_SECONDS);
            if (offSec != null) {
                ZoneOffset off = ZoneOffset.ofTotalSeconds(ChronoField.OFFSET_SECONDS.checkValidIntValue(offSec));
                long epSec = LocalDateTime.of(date, time).toEpochSecond(off);
                if (!fields.containsKey(ChronoField.INSTANT_SECONDS)) {
                    Map<TemporalField, Long> reordered = new LinkedHashMap<>();
                    reordered.put(ChronoField.INSTANT_SECONDS, epSec);
                    reordered.putAll(fields);
                    fields.clear();
                    fields.putAll(reordered);
                }
            } else if (zone != null) {
                long epSec = LocalDateTime.of(date, time).atZone(zone).toEpochSecond();
                fields.putIfAbsent(ChronoField.INSTANT_SECONDS, epSec);
            }
        }
    }

    private void putChecked(TemporalField field, long value) {
        Long prev = fields.put(field, value);
        if (prev != null && prev != value) {
            throw new DateTimeException("Conflict found: " + field + " " + prev + " differs from " + field + " " + value);
        }
    }

    @Override
    public boolean isSupported(TemporalField field) {
        if (fields.containsKey(field)) return true;
        if (date != null && date.isSupported(field)) return true;
        if (time != null && time.isSupported(field)) return true;
        return field != null && !(field instanceof ChronoField) && field.isSupportedBy(this);
    }

    @Override
    public long getLong(TemporalField field) {
        Long v = fields.get(field);
        if (v != null) return v;
        if (date != null && date.isSupported(field)) return date.getLong(field);
        if (time != null && time.isSupported(field)) return time.getLong(field);
        if (field instanceof ChronoField) {
            throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
        }
        return field.getFrom(this);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.zoneId()) return (R) zone;
        if (query == TemporalQueries.chronology()) return (R) chrono;
        if (query == TemporalQueries.localDate()) return (R) date;
        if (query == TemporalQueries.localTime()) return (R) time;
        if (query == TemporalQueries.offset()) {
            Long off = fields.get(ChronoField.OFFSET_SECONDS);
            return off != null ? (R) ZoneOffset.ofTotalSeconds(ChronoField.OFFSET_SECONDS.checkValidIntValue(off)) : null;
        }
        if (query == TemporalQueries.zone()) {
            if (zone != null) return (R) zone;
            Long off = fields.get(ChronoField.OFFSET_SECONDS);
            return off != null ? (R) ZoneOffset.ofTotalSeconds(ChronoField.OFFSET_SECONDS.checkValidIntValue(off)) : null;
        }
        if (query == TemporalQueries.precision()) return null;
        if (query == DateTimeFormatter.EXCESS_DAYS_QUERY) return (R) excessDays;
        if (query == DateTimeFormatter.LEAP_SECOND_QUERY) return (R) Boolean.valueOf(leapSecond);
        return query.queryFrom(this);
    }

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder();
        b.append(fields).append(',').append(chrono);
        if (zone != null) b.append(',').append(zone);
        if (date != null || time != null) {
            b.append(" resolved to ");
            if (date != null) {
                b.append(date);
                if (time != null) b.append('T').append(time);
            } else {
                b.append(time);
            }
        }
        return b.toString();
    }
}
