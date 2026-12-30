package org.joml;

/** Open JOML class not in the model, calling both a modelled method and a missing method on Vector2i. */
public final class VectorHelper {
    private VectorHelper() {}

    public static int readX(int x, int y) {
        return new Vector2i(x, y).x();
    }

    public static int readSum(int x, int y) {
        return new Vector2i(x, y).sum();
    }
}
