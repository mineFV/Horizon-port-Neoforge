package org.example.openlib;

/** Custom checked exception and subclass thrown through mod code and caught there. */
public class OpenFailure extends Exception {
    private static final long serialVersionUID = 1L;
    private final int code;

    public OpenFailure(int code, String message) {
        super(message);
        this.code = code;
    }

    public int code() {
        return code;
    }

    public static final class Detailed extends OpenFailure {
        private static final long serialVersionUID = 1L;
        private final String detail;

        public Detailed(int code, String message, String detail) {
            super(code, message);
            this.detail = detail;
        }

        public String detail() {
            return detail;
        }
    }

    public static int checkPositive(int n) throws OpenFailure {
        if (n < 0) throw new Detailed(n, "negative", "got " + n);
        if (n == 0) throw new OpenFailure(0, "zero");
        return n * 10;
    }
}
