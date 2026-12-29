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

    private static String formatted(java.util.Locale locale, String way, Object[] all) {
        try {
            return String.format(locale, way, all);
        } catch (IllegalArgumentException e) {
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
            case 8: {
                StringBuilder b = new StringBuilder();
                Object[] with = {12, -7, 'c', "text", null, true, 3.14159, -0.005F, 1234567890123L, (byte) -3, (short) 300, 1e10, 0.0, -0.0, Double.NaN, Double.NEGATIVE_INFINITY, 65};
                String[] ways = {"%s|%10s|%-10s|%.3s|%S", "%d|%5d|%-5d|%05d|%+d|% d|%,d|%(d", "%x|%X|%08x|%#x|%o|%#o", "%b|%B|%.2b|%7b", "%c|%3c|%-3c|%C", "%.0f|%f|%10.2f|%-10.1f|%010.3f|%+.1f|%,.2f|%(.2f", "%2$s", "%s%%%n",
                    "%1$s %1$d %<x", "%", "%q", "%.f", "%d %d", "plain"};
                for (String way : ways) {
                    for (Object one : with) {
                        if (way.startsWith("%c") && one instanceof Number && !one.equals(65)) continue;
                        for (java.util.Locale locale : new java.util.Locale[] {java.util.Locale.ROOT, java.util.Locale.FRANCE, null}) {
                            Object[] all = new Object[9];
                            java.util.Arrays.fill(all, one);
                            b.append(formatted(locale, way, way.equals("%d %d") ? new Object[] {one} : all)).append(';');
                        }
                    }
                }
                return b.toString().replace('\n', '/');
            }
            case 9: {
                java.util.Random random = new java.util.Random(11);
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 4000; i++) {
                    double v = i % 4 == 0 ? random.nextDouble() : i % 4 == 1 ? random.nextInt(2000) / 8.0 : i % 4 == 2 ? (random.nextDouble() - 0.5) * Math.sqrt(i) * 1e5 : Double.longBitsToDouble(random.nextLong());
                    if (v != v || Math.abs(v) > 1e15 || v != 0 && Math.abs(v) < 1e-12) continue;
                    b.append(String.format(java.util.Locale.ROOT, "%." + i % 9 + "f ", v));
                }
                return b.toString();
            }
            case 10: {
                java.util.Random random = new java.util.Random(12);
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 200; i++) {
                    double[] some = new double[i % 23];
                    for (int j = 0; j < some.length; j++) some[j] = i % 17 == 0 && j == 3 ? Double.POSITIVE_INFINITY : (random.nextDouble() - 0.5) * (j % 5 == 0 ? 1e12 : 1);
                    java.util.stream.DoubleStream all = java.util.stream.DoubleStream.of(some);
                    b.append(all.sum()).append(' ').append(java.util.stream.DoubleStream.of(some).average()).append(java.util.stream.DoubleStream.of(some).max()).append(java.util.stream.DoubleStream.of(some).min()).append(' ');
                }
                b.append(java.util.stream.DoubleStream.of(3, 1, 2, 1).sorted().distinct().map(x -> x * 2).filter(x -> x > 2).boxed().toList()).append(java.util.stream.DoubleStream.empty().sum())
                        .append(java.util.stream.DoubleStream.of(1.5, 2.5).mapToInt(x -> (int) x).sum()).append(java.util.stream.DoubleStream.of(7).mapToObj(x -> "n" + x).toList()).append(List.of(1, 2, 3).stream().mapToDouble(x -> x / 2.0).sum())
                        .append(java.util.stream.IntStream.range(0, 4).asDoubleStream().reduce(1, (x, y) -> x + y)).append(java.util.stream.LongStream.of(5).mapToDouble(x -> x + 0.5).findFirst()).append(java.util.stream.DoubleStream.of(1, 2).anyMatch(x -> x == 2))
                        .append(java.util.stream.DoubleStream.of(1, 2).allMatch(x -> x == 2)).append(java.util.stream.DoubleStream.of(Double.NaN, 2).max()).append(java.util.stream.DoubleStream.of(1, 2, 3).count());
                return b.toString();
            }
            case 11: {
                StringBuilder b = new StringBuilder().append(Thread.interrupted());
                Thread.currentThread().interrupt();
                b.append(Thread.currentThread().isInterrupted()).append(Thread.interrupted()).append(Thread.interrupted());
                Thread.currentThread().interrupt();
                try {
                    Thread.sleep(5);
                    b.append("slept");
                } catch (InterruptedException e) {
                    b.append(e.getMessage());
                }
                boolean[] woken = new boolean[1];
                Thread sleeper = new Thread(() -> {
                    try {
                        Thread.sleep(60000);
                    } catch (InterruptedException e) {
                        woken[0] = !Thread.currentThread().isInterrupted();
                    }
                });
                sleeper.start();
                sleeper.interrupt();
                try {
                    sleeper.join();
                } catch (InterruptedException e) {
                    b.append("no");
                }
                return b.append(woken[0]).append(Thread.interrupted()).toString();
            }
            case 12: {
                StringBuilder b = new StringBuilder();
                for (String s : new String[] {"", "+", "-", ".", "1.", ".5", "-0", "-0.0", "0E5", "1E", "1E+", "1Ex", "1E12345678901", "1E00000000000012", "1E-2147483648", "1.2.3", "1x", "12e3", "-1.50E-3",
                        "0.0000001", "0.000001", "1E2147483648", "007", "0.00", "12345E-10", "1E-2147483647", "9.223372036854775807E18", "\u0663.\u0665"}) {
                    try {
                        java.math.BigDecimal d = new java.math.BigDecimal(s);
                        b.append(d.scale()).append(' ').append(d.precision()).append(' ').append(d.signum()).append(' ').append(d).append(' ').append(Math.abs((long) d.scale()) < 100 ? d.toPlainString() : "").append(d.doubleValue());
                    } catch (NumberFormatException e) {
                        b.append(e);
                    }
                    b.append('|');
                }
                return b.append(new java.math.BigDecimal("1.0").equals(new java.math.BigDecimal("1.00"))).append(new java.math.BigDecimal("10E-1").equals(new java.math.BigDecimal("1.0"))).toString();
            }
            case 13: {
                StringBuilder b = new StringBuilder();
                double sum = 0;
                boolean inside = true;
                for (int i = 0; i < 2000; i++) {
                    double r = Math.random();
                    inside &= r >= 0 && r < 1;
                    sum += r;
                }
                b.append(inside).append(sum > 850 && sum < 1150).append(Math.random() != Math.random());
                java.util.WeakHashMap<String, Integer> weak = new java.util.WeakHashMap<>();
                b.append(weak.put("a", 1)).append(weak.put("a", 2)).append(weak.computeIfAbsent("b", k -> 5)).append(weak.size()).append(weak.containsKey("b")).append(weak.get("c")).append(weak.remove("b")).append(weak).append(weak.keySet())
                        .append(weak.equals(java.util.Map.of("a", 2)));
                java.io.InputStream in = new java.io.ByteArrayInputStream(new byte[] {1, -2, 3, 4, 5, 6, 7}, 1, 5);
                try {
                    byte[] two = new byte[3];
                    b.append(in.available()).append(in.read()).append(in.read(two)).append(two[0]).append(two[2]).append(in.available()).append(in.read(two, 1, 2)).append(two[1]).append(in.read(two)).append(in.read()).append(in.readAllBytes().length)
                            .append(in.markSupported());
                    in.close();
                    java.io.InputStream counted = new java.io.InputStream() {
                        int left = 9000;

                        @Override
                        public int read() {
                            return left == 0 ? -1 : left-- & 255;
                        }
                    };
                    byte[] some = counted.readNBytes(5);
                    b.append(java.util.Arrays.toString(some)).append(counted.read(two, 0, 0)).append(counted.readAllBytes().length).append(counted.read(two)).append(counted.available());
                    b.append(counted.read(two, 2, 2));
                } catch (java.io.IOException | IndexOutOfBoundsException e) {
                    b.append(e);
                }
                return b.append(new java.io.FileNotFoundException("f")).toString();
            }
            case 14: {
                StringBuilder b = new StringBuilder();
                java.text.DecimalFormatSymbols symbols = new java.text.DecimalFormatSymbols(java.util.Locale.US);
                b.append(symbols.getDecimalSeparator()).append(symbols.getGroupingSeparator()).append(symbols.getZeroDigit());
                for (String pattern : new String[] {"#.####", "0", "##0.#", "###.##"}) {
                    java.text.DecimalFormat format = new java.text.DecimalFormat(pattern, symbols);
                    b.append(' ').append(format.toPattern()).append(format.getMaximumFractionDigits());
                    // A half rounded to no digit at all is Java 21's or 25's own way: the model refuses it.
                    for (double d : new double[] {0, -0.0, pattern.equals("0") ? 0.25 : 0.5, -0.75, 1, 1.5, 12345.678, 0.00004, 0.00015, 0.99995, 123456789.12345, 1e15, 16, 0.0625, 2.00005, Double.NaN, Double.NEGATIVE_INFINITY}) {
                        try {
                            b.append(' ').append(format.format(d));
                        } catch (UnsupportedOperationException e) {
                            b.append(" refused");
                        }
                    }
                    b.append(format.format(1234567L)).append(format.equals(format.clone())).append(format.equals(new java.text.DecimalFormat("#.#", symbols)));
                }
                java.text.DecimalFormat usual = new java.text.DecimalFormat();
                b.append(' ').append(usual.toPattern()).append(usual.format(1234567.891)).append(usual.equals(java.text.NumberFormat.getInstance())).append(new java.text.DecimalFormat("0.##").format(2.5));
                // A trace is what it is given: the translation keeps none of its own.
                Throwable thrown = new IllegalStateException("t");
                thrown.setStackTrace(new StackTraceElement[] {new StackTraceElement("a.B", "run", "B.java", 7), new StackTraceElement("a.B", "run", null, 7), new StackTraceElement("a.B", "run", "B.java", -1),
                        new StackTraceElement("a.B", "run", "B.java", -2), new StackTraceElement("app", "m", "1", "a.B", "run", "B.java", 7), new StackTraceElement("", "m", null, "a.B", "run", "B.java", 7),
                        new StackTraceElement("app", null, null, "a.B", "run", "B.java", 7)});
                for (StackTraceElement e : thrown.getStackTrace()) b.append(' ').append(e).append(e.equals(thrown.getStackTrace()[0])).append(e.getLineNumber()).append(e.isNativeMethod());
                try {
                    thrown.setStackTrace(new StackTraceElement[] {null});
                } catch (NullPointerException e) {
                    b.append(e.getMessage()).append(thrown.getStackTrace().length);
                }
                try (java.util.stream.Stream<String> lines = java.nio.file.Files.lines(java.nio.file.Path.of("README.md"), java.nio.charset.StandardCharsets.UTF_8)) {
                    int[] all = new int[2];
                    lines.forEach(l -> {
                        all[0]++;
                        all[1] = all[1] * 31 + l.hashCode();
                    });
                    b.append(all[0]).append(' ').append(all[1]);
                    java.nio.file.Files.lines(java.nio.file.Path.of("no/such/file.txt"));
                } catch (java.io.IOException e) {
                    b.append(e).append(e instanceof java.nio.file.FileSystemException f ? f.getFile() : "");
                }
                System.err.print("");
                b.append("a-b-c".replaceFirst("-b", "xx")).append("abc".replaceFirst("z", "y")).append("".replaceFirst("", "q")).append("abab".replaceFirst("ab", ""));
                return b.append(System.out == null).toString();
            }
            default: {
                InternalError error = new InternalError("why", new IllegalStateException("because"));
                return error + " " + error.getCause() + " " + (error instanceof VirtualMachineError) + " " + new InternalError(new RuntimeException("x")).getMessage() + " " + new InternalError().getMessage();
            }
        }
    }
}
