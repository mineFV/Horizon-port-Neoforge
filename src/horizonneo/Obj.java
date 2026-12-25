package horizonneo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An OBJ's faces as the elements of a plain model. Horizon's own reader of OBJs passes over the colour a material's faces take (`forge_TintIndex`), which an element's face says by itself: what a
 * painted transporter's glass needs (Models). Only a rectangle along the axes, its picture along its sides, can be one: the others are left out, and counted.
 */
final class Obj {
    private Obj() {}

    /** The elements of each of its objects, by its name, and how many faces aren't there. */
    record Elements(Map<String, List<Object>> of, int left) {}

    private static final String[] SIDES = {"down", "up", "north", "south", "west", "east"};
    /** The corners of a box's face, in the order its picture's corners go: top left, bottom left, bottom right, top right (0: `from`, 1: `to`), as the game has them (HorizonModels, observed). */
    private static final int[][][] CORNERS = {
        {{0, 0, 1}, {0, 0, 0}, {1, 0, 0}, {1, 0, 1}},
        {{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}},
        {{1, 1, 0}, {1, 0, 0}, {0, 0, 0}, {0, 1, 0}},
        {{0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}},
        {{0, 1, 0}, {0, 0, 0}, {0, 0, 1}, {0, 1, 1}},
        {{1, 1, 1}, {1, 0, 1}, {1, 0, 0}, {1, 1, 0}},
    };

    /** What a material says: its picture ("#name" or an id) and which colour its faces take (-1: none). */
    private record Material(String picture, int tint) {}

    static Elements elements(String obj, String library, boolean flipV) {
        Map<String, Material> materials = materials(library);
        List<double[]> places = new ArrayList<>(), pictures = new ArrayList<>();
        Map<String, List<Object>> of = new LinkedHashMap<>();
        String object = "";
        Material material = null;
        int left = 0;
        for (String line : obj.split("\\R")) {
            String[] w = line.strip().split("\\s+");
            switch (w[0]) {
                case "v" -> places.add(numbers(w, 3));
                case "vt" -> pictures.add(numbers(w, 2));
                case "o", "g" -> object = w.length > 1 ? w[1] : "";
                case "usemtl" -> material = w.length > 1 ? materials.get(w[1]) : null;
                case "f" -> {
                    Object element = element(w, places, pictures, material, flipV);
                    if (element == null) left++;
                    else of.computeIfAbsent(object, k -> new ArrayList<>()).add(element);
                }
                default -> { }
            }
        }
        return new Elements(of, left);
    }

    private static Map<String, Material> materials(String library) {
        Map<String, Material> all = new HashMap<>();
        String name = null;
        for (String line : library.split("\\R")) {
            String[] w = line.strip().split("\\s+");
            if (w.length < 2) continue;
            if (w[0].equals("newmtl")) all.put(name = w[1], new Material(null, -1));
            Material now = name == null ? null : all.get(name);
            if (now == null) continue;
            if (w[0].equals("map_Kd")) all.put(name, new Material(w[1], now.tint));
            if (w[0].equals("forge_TintIndex")) all.put(name, new Material(now.picture, Integer.parseInt(w[1])));
        }
        return all;
    }

    private static double[] numbers(String[] words, int n) {
        double[] v = new double[n];
        for (int i = 0; i < n; i++) v[i] = Double.parseDouble(words[1 + i]) * 16;
        return v;
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    private static Object element(String[] words, List<double[]> places, List<double[]> pictures, Material material, boolean flipV) {
        if (words.length != 5 || material == null || material.picture == null) return null;
        double[][] at = new double[4][], uv = new double[4][];
        for (int i = 0; i < 4; i++) {
            String[] w = words[1 + i].split("/");
            if (w.length < 2 || w[1].isEmpty()) return null;
            at[i] = places.get(Integer.parseInt(w[0]) - 1);
            double[] t = pictures.get(Integer.parseInt(w[1]) - 1);
            uv[i] = new double[] {t[0], flipV ? 16 - t[1] : t[1]};
        }
        double[] from = at[0].clone(), to = at[0].clone();
        for (double[] p : at) for (int k = 0; k < 3; k++) {
            from[k] = Math.min(from[k], p[k]);
            to[k] = Math.max(to[k], p[k]);
        }
        // Which way it looks: its corners turn to the left as seen from there.
        double[] a = {at[1][0] - at[0][0], at[1][1] - at[0][1], at[1][2] - at[0][2]}, b = {at[2][0] - at[0][0], at[2][1] - at[0][1], at[2][2] - at[0][2]};
        double[] n = {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
        int axis = near(from[0], to[0]) ? 0 : near(from[1], to[1]) ? 1 : near(from[2], to[2]) ? 2 : -1;
        if (axis < 0) return null;
        int side = (axis == 0 ? 4 : axis == 1 ? 0 : 2) + (n[axis] > 0 ? 1 : 0);
        double[][] seen = new double[4][];
        for (int i = 0; i < 4; i++) {
            int[] c = CORNERS[side][i];
            for (int j = 0; j < 4; j++) {
                boolean there = true;
                for (int k = 0; k < 3; k++) there &= near(at[j][k], c[k] == 0 ? from[k] : to[k]);
                if (there) seen[i] = uv[j];
            }
            if (seen[i] == null) return null;
        }
        // The four corners of its picture, turned by so many quarters: the first of them that says all four.
        for (int turned = 0; turned < 4; turned++) {
            double[] top = seen[(4 - turned) % 4], bottom = seen[(6 - turned) % 4];
            boolean all = true;
            for (int i = 0; i < 4; i++) {
                int corner = (i + turned) % 4;
                all &= near(seen[i][0], corner < 2 ? top[0] : bottom[0]) && near(seen[i][1], corner == 0 || corner == 3 ? top[1] : bottom[1]);
            }
            if (!all) continue;
            Map<String, Object> face = new LinkedHashMap<>(), element = new LinkedHashMap<>();
            face.put("uv", List.of(number(top[0]), number(top[1]), number(bottom[0]), number(bottom[1])));
            face.put("texture", material.picture);
            if (turned > 0) face.put("rotation", turned * 90);
            if (material.tint >= 0) face.put("tintindex", material.tint);
            element.put("from", List.of(number(from[0]), number(from[1]), number(from[2])));
            element.put("to", List.of(number(to[0]), number(to[1]), number(to[2])));
            element.put("faces", new LinkedHashMap<>(Map.of(SIDES[side], face)));
            return element;
        }
        return null;
    }

    private static Object number(double v) {
        double rounded = Math.round(v * 10000) / 10000.0;
        return rounded == Math.rint(rounded) ? (Object) (int) rounded : (Object) rounded;
    }
}
