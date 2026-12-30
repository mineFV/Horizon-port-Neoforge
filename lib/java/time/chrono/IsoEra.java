package java.time.chrono;

import java.time.DateTimeException;
import java.time.format.TextStyle;
import java.util.Locale;

/** The model of java.time.chrono.IsoEra. */
public enum IsoEra implements Era {
    BCE,
    CE;

    public static IsoEra of(int isoEra) {
        return switch (isoEra) {
            case 0 -> BCE;
            case 1 -> CE;
            default -> throw new DateTimeException("Invalid era: ".concat(Integer.toString(isoEra)));
        };
    }

    @Override
    public int getValue() {
        return ordinal();
    }

    @Override
    public String getDisplayName(TextStyle style, Locale locale) {
        boolean bce = this == BCE;
        if (style == TextStyle.NARROW || style == TextStyle.NARROW_STANDALONE) return bce ? "B" : "A";
        if (style == TextStyle.FULL || style == TextStyle.FULL_STANDALONE) {
            return bce ? "Before Christ" : "Anno Domini";
        }
        return bce ? "BC" : "AD";
    }
}
