package java.time.temporal;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Objects;
import java.util.function.UnaryOperator;

/** The model of java.time.temporal.TemporalAdjusters. */
public final class TemporalAdjusters {
    private TemporalAdjusters() {}

    public static TemporalAdjuster ofDateAdjuster(UnaryOperator<LocalDate> dateBasedAdjuster) {
        Objects.requireNonNull(dateBasedAdjuster, "dateBasedAdjuster");
        return temporal -> temporal.with(dateBasedAdjuster.apply(LocalDate.from(temporal)));
    }

    public static TemporalAdjuster firstDayOfMonth() {
        return temporal -> temporal.with(ChronoField.DAY_OF_MONTH, 1);
    }

    public static TemporalAdjuster lastDayOfMonth() {
        return temporal -> temporal.with(ChronoField.DAY_OF_MONTH, temporal.range(ChronoField.DAY_OF_MONTH).getMaximum());
    }

    public static TemporalAdjuster firstDayOfNextMonth() {
        return temporal -> temporal.with(ChronoField.DAY_OF_MONTH, 1).plus(1, ChronoUnit.MONTHS);
    }

    public static TemporalAdjuster firstDayOfYear() {
        return temporal -> temporal.with(ChronoField.DAY_OF_YEAR, 1);
    }

    public static TemporalAdjuster lastDayOfYear() {
        return temporal -> temporal.with(ChronoField.DAY_OF_YEAR, temporal.range(ChronoField.DAY_OF_YEAR).getMaximum());
    }

    public static TemporalAdjuster firstDayOfNextYear() {
        return temporal -> temporal.with(ChronoField.DAY_OF_YEAR, 1).plus(1, ChronoUnit.YEARS);
    }

    public static TemporalAdjuster firstInMonth(DayOfWeek dayOfWeek) {
        return dayOfWeekInMonth(1, dayOfWeek);
    }

    public static TemporalAdjuster lastInMonth(DayOfWeek dayOfWeek) {
        return dayOfWeekInMonth(-1, dayOfWeek);
    }

    public static TemporalAdjuster dayOfWeekInMonth(int ordinal, DayOfWeek dayOfWeek) {
        Objects.requireNonNull(dayOfWeek, "dayOfWeek");
        int target = dayOfWeek.getValue();
        if (ordinal >= 0) {
            return temporal -> {
                Temporal first = temporal.with(ChronoField.DAY_OF_MONTH, 1);
                int cur = first.get(ChronoField.DAY_OF_WEEK);
                int diff = (target - cur + 7) % 7;
                return first.plus(diff + (ordinal - 1L) * 7L, ChronoUnit.DAYS);
            };
        }
        return temporal -> {
            Temporal last = temporal.with(ChronoField.DAY_OF_MONTH, temporal.range(ChronoField.DAY_OF_MONTH).getMaximum());
            int cur = last.get(ChronoField.DAY_OF_WEEK);
            int diff = target - cur;
            if (diff > 0) diff -= 7;
            return last.plus(diff + (ordinal + 1L) * 7L, ChronoUnit.DAYS);
        };
    }

    public static TemporalAdjuster next(DayOfWeek dayOfWeek) {
        int target = dayOfWeek.getValue();
        return temporal -> {
            int cur = temporal.get(ChronoField.DAY_OF_WEEK);
            int diff = cur - target;
            return temporal.plus(diff >= 0 ? 7 - diff : -diff, ChronoUnit.DAYS);
        };
    }

    public static TemporalAdjuster nextOrSame(DayOfWeek dayOfWeek) {
        int target = dayOfWeek.getValue();
        return temporal -> {
            int cur = temporal.get(ChronoField.DAY_OF_WEEK);
            if (cur == target) return temporal;
            int diff = cur - target;
            return temporal.plus(diff >= 0 ? 7 - diff : -diff, ChronoUnit.DAYS);
        };
    }

    public static TemporalAdjuster previous(DayOfWeek dayOfWeek) {
        int target = dayOfWeek.getValue();
        return temporal -> {
            int cur = temporal.get(ChronoField.DAY_OF_WEEK);
            int diff = target - cur;
            return temporal.minus(diff >= 0 ? 7 - diff : -diff, ChronoUnit.DAYS);
        };
    }

    public static TemporalAdjuster previousOrSame(DayOfWeek dayOfWeek) {
        int target = dayOfWeek.getValue();
        return temporal -> {
            int cur = temporal.get(ChronoField.DAY_OF_WEEK);
            if (cur == target) return temporal;
            int diff = target - cur;
            return temporal.minus(diff >= 0 ? 7 - diff : -diff, ChronoUnit.DAYS);
        };
    }
}
