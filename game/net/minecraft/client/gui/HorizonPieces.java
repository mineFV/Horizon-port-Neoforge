package net.minecraft.client.gui;

/** Not the game's: the one native of HorizonDrawing's, apart so that the client probe can say what is drawn (probe/client/ours). */
final class HorizonPieces {
    private HorizonPieces() {}

    /** One piece written down, for the bridge. `matrix`: m00, m01, m10, m11, m30, m31, m32. */
    static native void draw(int kind, String text, Object stack, float[] matrix, float[] places, int[] numbers);
}
