package java.math;

import java.io.Serializable;

/** The model of java.math.MathContext. */
public final class MathContext implements Serializable {
    public static final MathContext UNLIMITED = new MathContext(0, RoundingMode.HALF_UP);
    public static final MathContext DECIMAL32 = new MathContext(7, RoundingMode.HALF_EVEN);
    public static final MathContext DECIMAL64 = new MathContext(16, RoundingMode.HALF_EVEN);
    public static final MathContext DECIMAL128 = new MathContext(34, RoundingMode.HALF_EVEN);

    private final int precision;
    private final RoundingMode roundingMode;

    public MathContext(int setPrecision) {
        this(setPrecision, RoundingMode.HALF_UP);
    }

    public MathContext(int setPrecision, RoundingMode setRoundingMode) {
        if (setPrecision < 0) throw new IllegalArgumentException("Digits < 0");
        if (setRoundingMode == null) throw new NullPointerException("null RoundingMode");
        this.precision = setPrecision;
        this.roundingMode = setRoundingMode;
    }

    public MathContext(String val) {
        if (val == null) throw new NullPointerException("null String");
        String pPrefix = "precision=";
        String rPrefix = " roundingMode=";
        int split = val.indexOf(' ');
        if (!val.startsWith(pPrefix) || split < pPrefix.length() + 1 || !val.regionMatches(split, rPrefix, 0, rPrefix.length())) {
            throw new IllegalArgumentException("bad string format");
        }
        int p;
        try {
            p = Integer.parseInt(val.substring(pPrefix.length(), split));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("bad string format");
        }
        if (p < 0) throw new IllegalArgumentException("Digits < 0");
        RoundingMode rm = RoundingMode.valueOf(val.substring(split + rPrefix.length()));
        this.precision = p;
        this.roundingMode = rm;
    }

    public int getPrecision() {
        return precision;
    }

    public RoundingMode getRoundingMode() {
        return roundingMode;
    }

    @Override
    public boolean equals(Object x) {
        return x instanceof MathContext mc && mc.precision == precision && mc.roundingMode == roundingMode;
    }

    @Override
    public int hashCode() {
        return precision + roundingMode.hashCode() * 59;
    }

    @Override
    public String toString() {
        return "precision=".concat(Integer.toString(precision))
                .concat(" roundingMode=").concat(roundingMode.toString());
    }
}
