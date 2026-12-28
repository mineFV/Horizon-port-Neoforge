package horizonneo;

import java.util.ArrayList;
import java.util.List;

/** Shapes said with fewer boxes (Boxes). */
final class BoxesTest {
    private static double[] box(double... b) {
        return b;
    }

    public static void main(String[] args) {
        Checks c = new Checks("boxes");
        List<double[]> two = List.of(box(0, 0, 0, 1, 0.5, 1), box(0, 0.5, 0, 0.5, 1, 1));
        c.same("few enough: as they are", two, Boxes.fewer(two, 16));
        // A slab in thirty two strips, a post on it in four.
        List<double[]> strips = new ArrayList<>();
        for (int i = 0; i < 32; i++) strips.add(box(i / 32.0, 0, 0, (i + 1) / 32.0, 0.5, 1));
        for (int i = 0; i < 4; i++) strips.add(box(0.25, 0.5 + i / 8.0, 0.25, 0.75, 0.625 + i / 8.0, 0.75));
        List<double[]> slab = Boxes.fewer(strips, 2);
        c.yes("the same shape, cut anew", slab.size() == 2 && Boxes.apart(strips, slab) < 1e-9);
        // Sixteen legs and a top, one box too many: two legs beside one another become one, which is less than what any leg is.
        List<double[]> legs = new ArrayList<>(List.of(box(0, 0.75, 0, 1, 1, 1)));
        for (int i = 0; i < 16; i++) legs.add(box((i % 4) / 4.0, 0, (i / 4) / 4.0, (i % 4) / 4.0 + (i == 5 || i == 6 ? 0.2 : 0.1), 0.75, (i / 4) / 4.0 + 0.1));
        List<double[]> fewer = Boxes.fewer(legs, 16);
        c.yes("sixteen of seventeen, and near", fewer.size() == 16 && Boxes.apart(legs, fewer) < 0.02 && Boxes.apart(legs, fewer) > 0);
        c.yes("again: the same", java.util.Arrays.deepEquals(fewer.toArray(), Boxes.fewer(legs, 16).toArray()));
        // A speck goes before two halves of a cube, apart, are joined.
        List<double[]> speck = List.of(box(0, 0, 0, 1, 0.4, 1), box(0, 0.6, 0, 1, 1, 1), box(0.5, 0.4, 0.5, 0.51, 0.41, 0.51));
        List<double[]> halves = Boxes.fewer(speck, 2);
        c.yes("a speck goes", halves.size() == 2 && halves.stream().noneMatch(b -> b[4] - b[1] > 0.5));
        System.exit(c.done());
    }
}
