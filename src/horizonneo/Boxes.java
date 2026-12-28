package horizonneo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * A shape said with fewer boxes. Horizon takes sixteen for one, and a machine of a mod's may have a hundred (Mekanism's digital miner): what is left of it here is as near to the whole as may be, by the volume
 * that is added or missing. At each step the pair of boxes whose hull adds the least outside the shape becomes one, or the box that alone fills the least of it goes.
 */
final class Boxes {
    private Boxes() {}

    /** The shape of these boxes, each its lower corner then its upper one, with `most` of them at most. */
    static List<double[]> fewer(List<double[]> boxes, int most) {
        if (boxes.size() <= most) return boxes;
        Grid grid = new Grid(boxes);
        List<int[]> given = new ArrayList<>();
        for (double[] b : boxes) given.add(grid.cells(b));
        List<int[]> out = grid.reduced(given, most);
        // Cut anew into the largest boxes there are in it, it often needs fewer: whichever is nearer. Of a shape in very many pieces that takes long.
        if (boxes.size() <= 64) {
            List<int[]> cut = grid.reduced(grid.largest(), most);
            if (grid.apart(cut) < grid.apart(out) - 1e-9) out = cut;
        }
        List<double[]> said = new ArrayList<>();
        for (int[] b : out) said.add(grid.corners(b));
        return said;
    }

    /** What two shapes don't share, as a part of the first's volume. */
    static double apart(List<double[]> whole, List<double[]> other) {
        List<double[]> both = new ArrayList<>(whole);
        both.addAll(other);
        Grid grid = new Grid(both);
        boolean[] a = grid.filled(whole), b = grid.filled(other);
        double all = 0, apart = 0;
        for (int c = 0; c < a.length; c++) {
            if (a[c]) all += grid.volume(c);
            if (a[c] != b[c]) apart += grid.volume(c);
        }
        return all == 0 ? 0 : apart / all;
    }

    /** The space cut along every side of the boxes: each is whole cells of it. */
    private static final class Grid {
        final double[][] at = new double[3][];
        final int[] n = new int[3];
        final boolean[] full;
        /** The volume of the shape before each corner. */
        final double[] before;

        Grid(List<double[]> boxes) {
            for (int i = 0; i < 3; i++) {
                Set<Double> all = new TreeSet<>();
                for (double[] b : boxes) {
                    all.add(b[i]);
                    all.add(b[i + 3]);
                }
                at[i] = all.stream().mapToDouble(d -> d).toArray();
                n[i] = Math.max(0, at[i].length - 1);
            }
            full = filled(boxes);
            before = new double[(n[0] + 1) * (n[1] + 1) * (n[2] + 1)];
            for (int x = 1; x <= n[0]; x++) {
                for (int y = 1; y <= n[1]; y++) {
                    for (int z = 1; z <= n[2]; z++) {
                        int c = cell(x - 1, y - 1, z - 1);
                        before[corner(x, y, z)] = (full[c] ? volume(c) : 0) + before[corner(x - 1, y, z)] + before[corner(x, y - 1, z)] + before[corner(x, y, z - 1)] - before[corner(x - 1, y - 1, z)]
                                - before[corner(x - 1, y, z - 1)] - before[corner(x, y - 1, z - 1)] + before[corner(x - 1, y - 1, z - 1)];
                    }
                }
            }
        }

        int cell(int x, int y, int z) {
            return (x * n[1] + y) * n[2] + z;
        }

        int corner(int x, int y, int z) {
            return (x * (n[1] + 1) + y) * (n[2] + 1) + z;
        }

        double volume(int cell) {
            int z = cell % n[2], y = cell / n[2] % n[1], x = cell / n[2] / n[1];
            return (at[0][x + 1] - at[0][x]) * (at[1][y + 1] - at[1][y]) * (at[2][z + 1] - at[2][z]);
        }

        double volume(int[] b) {
            return (at[0][b[3]] - at[0][b[0]]) * (at[1][b[4]] - at[1][b[1]]) * (at[2][b[5]] - at[2][b[2]]);
        }

        /** How much of the shape is in a box. */
        double inside(int[] b) {
            return before[corner(b[3], b[4], b[5])] - before[corner(b[0], b[4], b[5])] - before[corner(b[3], b[1], b[5])] - before[corner(b[3], b[4], b[2])] + before[corner(b[0], b[1], b[5])]
                    + before[corner(b[0], b[4], b[2])] + before[corner(b[3], b[1], b[2])] - before[corner(b[0], b[1], b[2])];
        }

        int[] cells(double[] b) {
            int[] out = new int[6];
            for (int i = 0; i < 6; i++) out[i] = Arrays.binarySearch(at[i % 3], b[i]);
            return out;
        }

        double[] corners(int[] b) {
            double[] out = new double[6];
            for (int i = 0; i < 6; i++) out[i] = at[i % 3][b[i]];
            return out;
        }

        boolean[] filled(List<double[]> boxes) {
            boolean[] out = new boolean[n[0] * n[1] * n[2]];
            for (double[] b : boxes) each(cells(b), c -> out[c] = true);
            return out;
        }

        void each(int[] b, java.util.function.IntConsumer with) {
            for (int x = b[0]; x < b[3]; x++) for (int y = b[1]; y < b[4]; y++) for (int z = b[2]; z < b[5]; z++) with.accept(cell(x, y, z));
        }

        /** What these boxes and the shape don't share. */
        double apart(List<int[]> boxes) {
            boolean[] theirs = new boolean[full.length];
            for (int[] b : boxes) each(b, c -> theirs[c] = true);
            double apart = 0;
            for (int c = 0; c < full.length; c++) if (full[c] != theirs[c]) apart += volume(c);
            return apart;
        }

        List<int[]> reduced(List<int[]> boxes, int most) {
            List<int[]> left = new ArrayList<>(boxes);
            while (left.size() > most) {
                int[] count = new int[full.length];
                for (int[] b : left) each(b, c -> count[c]++);
                double least = Double.MAX_VALUE;
                List<int[]> next = null;
                for (int[] b : left) {
                    double[] alone = {0};
                    each(b, c -> {
                        if (count[c] == 1 && full[c]) alone[0] += volume(c);
                    });
                    if (alone[0] < least) {
                        least = alone[0];
                        next = new ArrayList<>(left);
                        next.remove(b);
                    }
                }
                for (int i = 0; i < left.size(); i++) {
                    for (int j = i + 1; j < left.size(); j++) {
                        int[] hull = hull(left.get(i), left.get(j));
                        double adds = volume(hull) - inside(hull);
                        if (adds >= least * left.size()) continue;
                        List<int[]> with = new ArrayList<>();
                        for (int[] b : left) if (!within(b, hull)) with.add(b);
                        with.add(hull);
                        // For each box that goes with it.
                        double cost = adds / (left.size() - with.size());
                        if (cost < least) {
                            least = cost;
                            next = with;
                        }
                    }
                }
                left = next;
            }
            return left;
        }

        /** The shape as the largest boxes in it, the one that fills the most of what is left first. */
        List<int[]> largest() {
            Set<List<Integer>> all = new LinkedHashSet<>();
            int[][] orders = {{0, 1, 2}, {0, 2, 1}, {1, 0, 2}, {1, 2, 0}, {2, 0, 1}, {2, 1, 0}};
            for (int c = 0; c < full.length; c++) {
                if (!full[c]) continue;
                int z = c % n[2], y = c / n[2] % n[1], x = c / n[2] / n[1];
                for (int[] order : orders) {
                    int[] b = {x, y, z, x + 1, y + 1, z + 1};
                    for (int axis : order) {
                        while (b[axis + 3] < n[axis] && slab(b, axis, b[axis + 3])) b[axis + 3]++;
                        while (b[axis] > 0 && slab(b, axis, b[axis] - 1)) b[axis]--;
                    }
                    all.add(Arrays.stream(b).boxed().toList());
                }
            }
            List<int[]> boxes = new ArrayList<>();
            for (List<Integer> b : all) boxes.add(b.stream().mapToInt(i -> i).toArray());
            boolean[] left = full.clone();
            List<int[]> out = new ArrayList<>();
            while (true) {
                double most = 0;
                int[] best = null;
                for (int[] b : boxes) {
                    double[] fills = {0};
                    each(b, c -> {
                        if (left[c]) fills[0] += volume(c);
                    });
                    if (fills[0] > most) {
                        most = fills[0];
                        best = b;
                    }
                }
                if (best == null) return out;
                out.add(best);
                each(best, c -> left[c] = false);
            }
        }

        private boolean slab(int[] b, int axis, int where) {
            int[] slab = b.clone();
            slab[axis] = where;
            slab[axis + 3] = where + 1;
            for (int x = slab[0]; x < slab[3]; x++) for (int y = slab[1]; y < slab[4]; y++) for (int z = slab[2]; z < slab[5]; z++) if (!full[cell(x, y, z)]) return false;
            return true;
        }

        private static int[] hull(int[] a, int[] b) {
            int[] out = new int[6];
            for (int i = 0; i < 6; i++) out[i] = i < 3 ? Math.min(a[i], b[i]) : Math.max(a[i], b[i]);
            return out;
        }

        private static boolean within(int[] a, int[] b) {
            for (int i = 0; i < 6; i++) if (i < 3 ? a[i] < b[i] : a[i] > b[i]) return false;
            return true;
        }
    }
}
