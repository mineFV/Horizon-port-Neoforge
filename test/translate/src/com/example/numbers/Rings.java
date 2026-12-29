package com.example.numbers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.IntSupplier;

/** Objects that hold one another: what Java's collector takes once nothing else holds them, and the translation's does too (numbers_check.rs, cycles). */
public final class Rings {
    private Rings() {}

    static final class Node {
        final int value;
        Node next;

        Node(int value) {
            this.value = value;
        }
    }

    /** One that holds its parts, which hold it, and a lambda that does. */
    static final class Whole {
        final List<Part> parts = new ArrayList<>();
        final IntSupplier size = () -> parts.size() + this.parts.get(0).of.parts.size();
    }

    record Part(Whole of, String name) {}

    private static Node kept;
    private static Object[] array;

    private static Node made(int n) {
        Node first = new Node(0), last = first;
        for (int i = 1; i < n; i++) {
            last.next = new Node(i);
            last = last.next;
        }
        last.next = first;
        return first;
    }

    private static int sum(Node of) {
        int sum = of.value;
        for (Node n = of.next; n != of; n = n.next) sum += n.value;
        return sum;
    }

    /** A ring of n nodes, read around, that nothing holds after. */
    public static int ring(int n) {
        return sum(made(n));
    }

    /** One a static holds. */
    public static int keep(int n) {
        kept = made(n);
        return sum(kept);
    }

    public static int kept() {
        return kept == null ? -1 : sum(kept);
    }

    /** One held in an array a static holds, in the middle of a ring. */
    public static int inArray(int n) {
        Node of = made(n);
        for (int i = 0; i < n / 2; i++) of = of.next;
        array = new Object[] {"text", null, of, 3};
        return ((Node) array[2]).value;
    }

    public static int arrayed() {
        return sum((Node) array[2]);
    }

    public static void letGo() {
        kept = null;
        array = null;
    }

    /** What makes rings without looking it: a linked list's nodes, a whole and its parts, an exception; plus array-backed maps. */
    public static String mixed(int n) {
        Map<String, Integer> linked = new LinkedHashMap<>();
        TreeMap<Integer, String> tree = new TreeMap<>();
        LinkedList<String> list = new LinkedList<>();
        Whole whole = new Whole();
        for (int i = 0; i < n; i++) {
            linked.put("k" + i, i);
            tree.put(i * 7 % n, "v" + i);
            list.add("l" + i);
            whole.parts.add(new Part(whole, "p" + i));
        }
        String thrown;
        try {
            thrown = whole.parts.get(n).name();
        } catch (IndexOutOfBoundsException e) {
            thrown = e.getMessage();
        }
        return linked + " " + tree + " " + list.size() + " " + whole.size.getAsInt() + " " + whole.parts.get(n - 1).name() + " " + thrown;
    }
}
