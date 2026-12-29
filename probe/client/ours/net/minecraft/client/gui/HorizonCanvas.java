package net.minecraft.client.gui;

import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.HorizonScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.MultiBufferSource;

/**
 * The client probe's canvas over the stand-ins: what they write down (HorizonPieces) in the words the other canvas
 * (probe/client/real) has for what the game's own classes draw, its letters as wide (HorizonAsk).
 */
public final class HorizonCanvas {
    private HorizonCanvas() {}

    private static long now = 5000;

    public static void say(String line) {
        HorizonPieces.SAID.append("\n   ").append(line);
    }

    public static String said() {
        String s = HorizonPieces.SAID.toString();
        HorizonPieces.SAID.setLength(0);
        return s;
    }

    public static void time(long millis) {
        now = millis;
    }

    public static void down(int... keys) throws Exception {
        int held = 0;
        for (int k : keys) held |= k == 340 || k == 344 ? 1 : k == 341 || k == 345 ? 2 : k == 342 || k == 346 ? 4 : 0;
        Field f = HorizonScreens.class.getDeclaredField("modifiers");
        f.setAccessible(true);
        f.setInt(null, held);
    }

    public static Minecraft minecraft() {
        return Minecraft.getInstance();
    }

    public static void screen(Screen screen) {
        Minecraft.getInstance().screen = screen;
    }

    public static GuiGraphics graphics() {
        return new GuiGraphics(Minecraft.getInstance(), new MultiBufferSource.BufferSource());
    }

    public static void start() {
        net.minecraft.Util.timeSource = () -> now * 1000000L;
        Minecraft.getInstance().horizonFrame(427, 240, 0.0F);
    }

    /** What a renderer is made with. */
    public static net.minecraft.client.renderer.entity.EntityRendererProvider.Context context() {
        return new net.minecraft.client.renderer.entity.EntityRendererProvider.Context();
    }
}
