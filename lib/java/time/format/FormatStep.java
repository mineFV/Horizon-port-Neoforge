package java.time.format;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.chrono.Chronology;
import java.time.chrono.IsoChronology;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalQuery;
import java.time.temporal.ValueRange;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** A single formatting/parsing step in DateTimeFormatter. */
interface FormatStep {
    boolean emit(FormatState out, TemporalAccessor src);

    int scan(ScanState in, CharSequence text, int pos);

    String describe();
}

/** Mutable state carried across FormatStep.emit calls. */
final class FormatState {
    final StringBuilder buf = new StringBuilder();
    final Locale locale;
    final DecimalStyle decimals;
    final TemporalAccessor target;
    private int optionalDepth;

    FormatState(TemporalAccessor temporal, DateTimeFormatter fmt) {
        this.locale = fmt.getLocale();
        this.decimals = fmt.getDecimalStyle();
        this.target = applyOverrides(temporal, fmt.getChronology(), fmt.getZone());
    }

    private static TemporalAccessor applyOverrides(TemporalAccessor raw, Chronology ovChrono, ZoneId ovZone) {
        if (ovChrono == null && ovZone == null) return raw;
        ZoneId curZone = raw.query(TemporalQueries.zoneId());
        ZoneOffset curOffset = raw.query(TemporalQueries.offset());
        ZoneId effectiveZone = ovZone != null ? ovZone : (curZone != null ? curZone : curOffset);
        if (ovZone != null && raw.isSupported(ChronoField.INSTANT_SECONDS)) {
            Instant inst = Instant.from(raw);
            return inst.atZone(ovZone);
        }
        Chronology effectiveChrono = ovChrono != null ? ovChrono : raw.query(TemporalQueries.chronology());
        if (effectiveChrono == null) effectiveChrono = IsoChronology.INSTANCE;
        Chronology finalChrono = effectiveChrono;
        return new TemporalAccessor() {
            @Override
            public boolean isSupported(TemporalField field) {
                return raw.isSupported(field);
            }

            @Override
            public ValueRange range(TemporalField field) {
                return raw.range(field);
            }

            @Override
            public long getLong(TemporalField field) {
                return raw.getLong(field);
            }

            @Override
            @SuppressWarnings("unchecked")
            public <R> R query(TemporalQuery<R> query) {
                if (query == TemporalQueries.chronology()) return (R) finalChrono;
                if (query == TemporalQueries.zoneId()) return (R) effectiveZone;
                if (query == TemporalQueries.zone()) return (R) (effectiveZone != null ? effectiveZone : curOffset);
                return raw.query(query);
            }
        };
    }

    void enterOptional() { optionalDepth++; }

    void leaveOptional() { optionalDepth--; }

    Long readField(TemporalField field) {
        if (optionalDepth > 0 && !target.isSupported(field)) return null;
        try {
            return target.getLong(field);
        } catch (DateTimeException ex) {
            if (optionalDepth > 0) return null;
            throw ex;
        }
    }

    <R> R readQuery(TemporalQuery<R> query) {
        R v = target.query(query);
        if (v == null && optionalDepth == 0) {
            throw new DateTimeException("Unable to extract " + query + " from temporal " + target);
        }
        return v;
    }

    String translateDigits(String ascii) {
        return decimals.localizeDigits(ascii);
    }
}

/** One frame of parsed fields; optional blocks push a frame and commit or discard it. */
final class ScanFrame {
    final Map<TemporalField, Long> fields = new LinkedHashMap<>();
    ZoneId zone;
    Chronology chrono;
    boolean leapSecond;

    ScanFrame copy() {
        ScanFrame f = new ScanFrame();
        f.fields.putAll(fields);
        f.zone = zone;
        f.chrono = chrono;
        f.leapSecond = leapSecond;
        return f;
    }
}

/** Mutable state carried across FormatStep.scan calls. */
final class ScanState {
    final Locale locale;
    final DecimalStyle decimals;
    final Chronology defaultChrono;
    final ZoneId defaultZone;
    boolean caseSensitive = true;
    boolean strict = true;
    final ArrayList<ScanFrame> frames = new ArrayList<>();

    ScanState(DateTimeFormatter fmt) {
        this.locale = fmt.getLocale();
        this.decimals = fmt.getDecimalStyle();
        this.defaultChrono = fmt.getChronology();
        this.defaultZone = fmt.getZone();
        this.frames.add(new ScanFrame());
    }

    ScanFrame top() {
        return frames.get(frames.size() - 1);
    }

    void pushOptional() {
        frames.add(top().copy());
    }

    void popOptional(boolean keep) {
        ScanFrame popped = frames.remove(frames.size() - 1);
        if (keep) {
            frames.set(frames.size() - 1, popped);
        }
    }

    int recordField(TemporalField field, long value, int errorPos, int nextPos) {
        top().fields.put(field, value);
        return nextPos;
    }

    boolean charMatch(char a, char b) {
        if (a == b) return true;
        if (!caseSensitive) {
            return Character.toUpperCase(a) == Character.toUpperCase(b)
                    || Character.toLowerCase(a) == Character.toLowerCase(b);
        }
        return false;
    }

    boolean regionMatch(CharSequence text, int pos, String target, int targetOff, int len) {
        if (pos + len > text.length()) return false;
        for (int i = 0; i < len; i++) {
            if (!charMatch(text.charAt(pos + i), target.charAt(targetOff + i))) return false;
        }
        return true;
    }

    int digitAt(char c) {
        return decimals.digitValue(c);
    }
}
