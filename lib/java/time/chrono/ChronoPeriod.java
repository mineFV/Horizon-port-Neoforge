package java.time.chrono;

import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalUnit;

/** The model of java.time.chrono.ChronoPeriod. */
public interface ChronoPeriod extends TemporalAmount {
    Chronology getChronology();

    default boolean isZero() {
        for (TemporalUnit unit : getUnits()) {
            if (get(unit) != 0L) return false;
        }
        return true;
    }

    default boolean isNegative() {
        for (TemporalUnit unit : getUnits()) {
            if (get(unit) < 0L) return true;
        }
        return false;
    }

    ChronoPeriod plus(TemporalAmount amountToAdd);

    ChronoPeriod minus(TemporalAmount amountToSubtract);

    ChronoPeriod multipliedBy(int scalar);

    default ChronoPeriod negated() {
        return multipliedBy(-1);
    }

    ChronoPeriod normalized();
}
