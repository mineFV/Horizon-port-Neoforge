package org.example.openlib;

/** Enum with constant-specific bodies and a switch on enum constants. */
public enum Op {
    ADD {
        @Override
        public long apply(long a, long b) {
            return a + b;
        }
    },
    SUB {
        @Override
        public long apply(long a, long b) {
            return a - b;
        }
    },
    MUL {
        @Override
        public long apply(long a, long b) {
            return a * b;
        }
    },
    XOR {
        @Override
        public long apply(long a, long b) {
            return a ^ b;
        }
    };

    public abstract long apply(long a, long b);

    public static String describe(Op op) {
        return switch (op) {
            case ADD -> "plus";
            case SUB -> "minus";
            case MUL -> "times";
            case XOR -> "xor";
        };
    }
}
