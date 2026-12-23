package com.example.numbers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NavigableSet;
import java.util.SortedSet;
import java.util.function.DoubleConsumer;

/** Odds and ends a mod uses of Java's library, and a switch on an enum that may be null. */
public final class Odds {
    private Odds() {}

    enum Tool {
        AXE, HOE, BOW
    }

    /** One that may be copied, one that may not, and one that says how. */
    static class Copied implements Cloneable {
        int number = 3;
        String name = "a";
        int[] shared = {1, 2};

        Object copy() throws CloneNotSupportedException {
            return super.clone();
        }
    }

    static final class More extends Copied {
        long more = 5L;
    }

    static final class Alone {
        Object copy() throws CloneNotSupportedException {
            return super.clone();
        }
    }

    private static String of(Tool tool) {
        return switch (tool) {
            case null -> "nothing";
            case AXE -> "axe";
            case HOE -> "hoe";
            default -> "other " + tool;
        };
    }

    /** A text among types, one of the enum's constants among them. */
    private static String what(Object o) {
        return switch (o) {
            case null -> "null";
            case String s when s.length() > 3 -> "long " + s;
            case String s -> "short " + s;
            case Integer i -> "number " + i;
            default -> "else";
        };
    }

    private static String text(String s) {
        return switch (s) {
            case null -> "none";
            case "a" -> "first";
            case "bc" -> "second";
            default -> "text " + s;
        };
    }

    private static String unsigned(CharSequence text, int from, int to, int radix) {
        try {
            return String.valueOf(Long.parseUnsignedLong(text, from, to, radix));
        } catch (RuntimeException e) {
            return e.toString();
        }
    }

    public static String odds(int n) throws CloneNotSupportedException {
        switch (n) {
            case 0:
                return of(null) + of(Tool.AXE) + of(Tool.HOE) + of(Tool.BOW) + what(null) + what("abcd") + what("ab") + what(4) + what(5L) + text(null) + text("a") + text("bc") + text("") + text("d");
            case 1:
                return unsigned("ffffffffffffffff", 0, 16, 16) + " " + unsigned("x12y", 1, 3, 10) + " " + unsigned("18446744073709551615", 0, 20, 10) + " " + unsigned("18446744073709551616", 0, 20, 10) + " " + unsigned("-1", 0, 2, 10) + " "
                        + unsigned("", 0, 0, 10) + " " + unsigned("abc", 2, 5, 16) + " " + unsigned("7f", 0, 2, 16);
            case 2: {
                SortedSet<String> none = Collections.emptySortedSet();
                NavigableSet<String> same = Collections.emptyNavigableSet();
                return none + " " + none.size() + none.isEmpty() + none.contains("a") + same.equals(none) + same.hashCode() + " " + same.iterator().hasNext();
            }
            case 3: {
                List<String> said = new ArrayList<>();
                DoubleConsumer first = d -> said.add("first " + d), second = d -> said.add("second " + d * 2);
                first.andThen(second).andThen(first).accept(1.5);
                return said.toString();
            }
            case 4:
                return java.io.File.separator + java.io.File.separatorChar + java.io.File.pathSeparator + java.io.File.pathSeparatorChar;
            case 5:
                return Double.MAX_VALUE + " " + Double.MIN_VALUE + " " + Double.MIN_NORMAL + " " + Double.NaN + " " + Double.POSITIVE_INFINITY + " " + Double.NEGATIVE_INFINITY + " " + Float.MAX_VALUE + " " + Float.MIN_VALUE + " " + Float.NaN + " "
                        + Float.NEGATIVE_INFINITY;
            case 6: {
                More one = new More();
                one.number = 8;
                More copy = (More) one.copy();
                copy.name = "b";
                copy.shared[0] = 9;
                copy.more = 6;
                return one.number + one.name + one.shared[0] + one.more + " " + copy.number + copy.name + copy.shared[0] + copy.more + " " + (one == copy) + (one.shared == copy.shared) + (one.getClass() == copy.getClass());
            }
            case 7:
                try {
                    return String.valueOf(new Alone().copy());
                } catch (CloneNotSupportedException e) {
                    return e.toString();
                }
            default: {
                InternalError error = new InternalError("why", new IllegalStateException("because"));
                return error + " " + error.getCause() + " " + (error instanceof VirtualMachineError) + " " + new InternalError(new RuntimeException("x")).getMessage() + " " + new InternalError().getMessage();
            }
        }
    }
}
