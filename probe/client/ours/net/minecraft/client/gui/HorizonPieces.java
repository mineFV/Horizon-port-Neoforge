package net.minecraft.client.gui;

/** The stand-ins' drawing native (game/net/minecraft/client/gui/HorizonPieces.java) on the JVM that runs the client probe: each piece said. */
public final class HorizonPieces {
    private HorizonPieces() {}

    public static final StringBuilder SAID = new StringBuilder();

    static void draw(int kind, String text, Object stack, float[] m, float[] p, int[] n) {
        switch (kind) {
            case HorizonDrawing.FILL -> say("fill " + rect(m, p) + " z " + (m[6] + p[4]) + " " + String.format("%08x", n[0]) + " " + String.format("%08x", n[1]) + (n[2] == 1 ? " over" : ""));
            case HorizonDrawing.BLIT -> say("texture " + text + " " + rect(m, p) + " z " + (m[6] + p[4]) + " of " + p[5] + "," + p[6] + "," + p[7] + "," + p[8]);
            case HorizonDrawing.SPRITE -> say("sprite " + text + " " + rect(m, p) + " z " + (m[6] + p[4]));
            case HorizonDrawing.TEXT -> say("text '" + net.minecraft.world.level.HorizonAsk.letters(text) + "' " + (m[0] * p[0] + m[4]) + "," + (m[3] * p[1] + m[5]) + " z " + Math.floor(m[6] * 10) / 10 + " "
                    + String.format("%08x", n[0]) + (n[1] == 1 ? " shadow" : ""));
            case HorizonDrawing.TOOLTIP -> say("tooltip at " + p[0] + "," + p[1] + " " + n[0] + "x" + n[1]);
            default -> { }
        }
    }

    private static void say(String line) {
        SAID.append("\n   ").append(line);
    }

    private static String rect(float[] m, float[] p) {
        return (m[0] * p[0] + m[4]) + "," + (m[3] * p[1] + m[5]) + "," + (m[0] * p[2] + m[4]) + "," + (m[3] * p[3] + m[5]);
    }
}
