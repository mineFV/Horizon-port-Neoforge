package java.time.temporal;

import java.time.DateTimeException;
import java.util.Objects;

/** The model of java.time.temporal.TemporalAccessor. */
public interface TemporalAccessor {
    boolean isSupported(TemporalField field);

    default ValueRange range(TemporalField field) {
        if (field instanceof ChronoField) {
            if (isSupported(field)) return field.range();
            throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
        }
        Objects.requireNonNull(field, "field");
        return field.rangeRefinedBy(this);
    }

    default int get(TemporalField field) {
        ValueRange r = range(field);
        if (!r.isIntValue()) {
            throw new UnsupportedTemporalTypeException("Invalid field ".concat(field.toString()).concat(" for get() method, use getLong() instead"));
        }
        long val = getLong(field);
        if (!r.isValidValue(val)) {
            throw new DateTimeException("Invalid value for ".concat(field.toString()).concat(" (valid values ").concat(r.toString()).concat("): ").concat(Long.toString(val)));
        }
        return (int) val;
    }

    long getLong(TemporalField field);

    default <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.zoneId()
                || query == TemporalQueries.chronology()
                || query == TemporalQueries.precision()) {
            return null;
        }
        return query.queryFrom(this);
    }
}
