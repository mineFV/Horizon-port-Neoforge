package net.neoforged.neoforge.common.util;

import java.util.List;
import java.util.function.Predicate;

/** The stand-in for NeoForge's RecipeMatcher: which input goes with which test, each once (observed: probe/MatcherProbe). */
public class RecipeMatcher {
    /** For each input, the number of its test; null when they can't all go together. */
    public static <T> int[] findMatches(List<T> inputs, List<? extends Predicate<T>> tests) {
        int n = inputs.size();
        if (n != tests.size()) return null;
        int[] found = new int[n];
        java.util.Arrays.fill(found, -1);
        boolean[][] takes = new boolean[n][n];
        for (int i = 0; i < n; i++) for (int t = 0; t < n; t++) takes[i][t] = tests.get(t).test(inputs.get(i));
        return place(takes, found, 0) ? found : null;
    }

    /** Observed (40 000 of them at random, all the same): each test in its turn takes the first input it can with the others still able to go. */
    private static boolean place(boolean[][] takes, int[] found, int test) {
        if (test == found.length) return true;
        for (int i = 0; i < found.length; i++) {
            if (found[i] >= 0 || !takes[i][test]) continue;
            found[i] = test;
            if (place(takes, found, test + 1)) return true;
            found[i] = -1;
        }
        return false;
    }
}
