package java.text;

import java.util.Locale;

/** The model of java.text.DecimalFormatSymbols: a locale's, from the JDK's data (numbers.rs). The setters aren't modelled. */
public class DecimalFormatSymbols implements Cloneable, java.io.Serializable {
    /** The locale's own number format, whose symbols they are. */
    final DecimalFormat of;

    /** The default locale's. */
    public DecimalFormatSymbols() {
        this.of = new DecimalFormat();
    }

    public static final DecimalFormatSymbols getInstance() {
        return new DecimalFormatSymbols();
    }

    public DecimalFormatSymbols(Locale locale) {
        this.of = new DecimalFormat(NumberFormat.key(locale), false);
    }

    public static final DecimalFormatSymbols getInstance(Locale locale) {
        return new DecimalFormatSymbols(locale);
    }

    public char getZeroDigit() {
        return of.jSymbols()[0].charAt(0);
    }

    public char getDecimalSeparator() {
        return of.jSymbols()[1].charAt(0);
    }

    public char getGroupingSeparator() {
        return of.jSymbols()[2].charAt(0);
    }

    @Override
    public Object clone() {
        try {
            return super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }
}
