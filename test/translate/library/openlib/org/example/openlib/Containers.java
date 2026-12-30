package org.example.openlib;

/** Nested, inner, local, and anonymous classes, arrays of library types, and varargs. */
public class Containers {
    private final int seed;

    public Containers(int seed) {
        this.seed = seed;
    }

    public static final class Nested {
        public final int value;

        public Nested(int value) {
            this.value = value;
        }

        public int doubled() {
            return value * 2;
        }
    }

    public class Inner {
        private final int delta;

        public Inner(int delta) {
            this.delta = delta;
        }

        public int total() {
            return seed + delta;
        }
    }

    public Inner makeInner(int delta) {
        return new Inner(delta);
    }

    public int localAndAnonymous(final int factor) {
        class Local {
            int eval(int base) {
                return (base + seed) * factor;
            }
        }
        Local local = new Local();
        OpenContract anon = new OpenContract() {
            @Override
            public int base(int x) {
                return local.eval(x);
            }

            @Override
            public String tag() {
                return "anon";
            }
        };
        return anon.compute(3);
    }

    public static Nested[] makeArray(int... values) {
        Nested[] out = new Nested[values.length];
        for (int i = 0; i < values.length; i++) out[i] = new Nested(values[i]);
        return out;
    }

    public static int sumArray(Nested... items) {
        int s = 0;
        for (Nested n : items) s += n.doubled();
        return s;
    }

    public static Nested[][] makeGrid(int rows, int cols) {
        Nested[][] grid = new Nested[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) grid[r][c] = new Nested(r * 10 + c);
        }
        return grid;
    }
}
