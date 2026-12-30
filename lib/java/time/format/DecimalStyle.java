package java.time.format;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/** The model of java.time.format.DecimalStyle. */
public final class DecimalStyle {
    public static final DecimalStyle STANDARD = new DecimalStyle('0', '+', '-', '.');

    private final char zeroDigit;
    private final char positiveSign;
    private final char negativeSign;
    private final char decimalSeparator;

    private DecimalStyle(char zeroChar, char positiveSignChar, char negativeSignChar, char decimalPointChar) {
        this.zeroDigit = zeroChar;
        this.positiveSign = positiveSignChar;
        this.negativeSign = negativeSignChar;
        this.decimalSeparator = decimalPointChar;
    }

    public static Set<Locale> getAvailableLocales() {
        return Set.of(Locale.ROOT, Locale.ENGLISH, Locale.US);
    }

    public static DecimalStyle ofDefaultLocale() {
        return STANDARD;
    }

    public static DecimalStyle of(Locale locale) {
        Objects.requireNonNull(locale, "locale");
        return STANDARD;
    }

    public char getZeroDigit() { return zeroDigit; }

    public DecimalStyle withZeroDigit(char zeroDigit) {
        return zeroDigit == this.zeroDigit ? this : new DecimalStyle(zeroDigit, positiveSign, negativeSign, decimalSeparator);
    }

    public char getPositiveSign() { return positiveSign; }

    public DecimalStyle withPositiveSign(char positiveSign) {
        return positiveSign == this.positiveSign ? this : new DecimalStyle(zeroDigit, positiveSign, negativeSign, decimalSeparator);
    }

    public char getNegativeSign() { return negativeSign; }

    public DecimalStyle withNegativeSign(char negativeSign) {
        return negativeSign == this.negativeSign ? this : new DecimalStyle(zeroDigit, positiveSign, negativeSign, decimalSeparator);
    }

    public char getDecimalSeparator() { return decimalSeparator; }

    public DecimalStyle withDecimalSeparator(char decimalSeparator) {
        return decimalSeparator == this.decimalSeparator ? this : new DecimalStyle(zeroDigit, positiveSign, negativeSign, decimalSeparator);
    }

    int digitValue(char ch) {
        int diff = ch - zeroDigit;
        return (diff >= 0 && diff <= 9) ? diff : -1;
    }

    String localizeDigits(String ascii) {
        if (zeroDigit == '0') return ascii;
        int diff = zeroDigit - '0';
        char[] out = ascii.toCharArray();
        for (int i = 0; i < out.length; i++) {
            out[i] = (char) (out[i] + diff);
        }
        return new String(out);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof DecimalStyle o && zeroDigit == o.zeroDigit && positiveSign == o.positiveSign
                && negativeSign == o.negativeSign && decimalSeparator == o.decimalSeparator;
    }

    @Override
    public int hashCode() {
        return zeroDigit + positiveSign + negativeSign + decimalSeparator;
    }

    @Override
    public String toString() {
        return "DecimalStyle[".concat(Character.toString(zeroDigit))
                .concat(Character.toString(positiveSign))
                .concat(Character.toString(negativeSign))
                .concat(Character.toString(decimalSeparator)).concat("]");
    }
}
