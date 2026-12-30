package java.time.temporal;

import java.util.List;

/** The model of java.time.temporal.TemporalAmount. */
public interface TemporalAmount {
    long get(TemporalUnit unit);

    List<TemporalUnit> getUnits();

    Temporal addTo(Temporal temporal);

    Temporal subtractFrom(Temporal temporal);
}
