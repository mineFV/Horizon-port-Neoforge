package net.minecraft.client.gui;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * The client probe's canvas over the game's own client classes, used as a library: no window, no game started, no OpenGL. A
 * GuiGraphics whose buffers, textures and letters are written down, a Minecraft never started, a font whose letters are 5 wide.
 * The other canvas (probe/client/ours) says what the stand-ins write down in the same words.
 */
@SuppressWarnings("all")
public final class HorizonCanvas {
    private static final StringBuilder SAID = new StringBuilder();
    private static Quiet minecraft;
    private static long now = 5000;

    public static void say(String line) {
        SAID.append("\n   ").append(line);
    }

    /** What was said and drawn since this was last asked. */
    public static String said() {
        String s = SAID.toString();
        SAID.setLength(0);
        return s;
    }

    public static void time(long millis) {
        now = millis;
    }

    public static void down(int... keys) {
        org.lwjgl.glfw.GLFW.DOWN.clear();
        for (int k : keys) org.lwjgl.glfw.GLFW.DOWN.add(k);
    }

    /** What a renderer is made with. */
    public static net.minecraft.client.renderer.entity.EntityRendererProvider.Context context() {
        return new net.minecraft.client.renderer.entity.EntityRendererProvider.Context(null, null, null, null, null, null, null);
    }

    public static Minecraft minecraft() {
        return minecraft;
    }

    public static void screen(Screen screen) {
        minecraft.screen = screen;
    }

    public static GuiGraphics graphics() {
        return new Written(minecraft);
    }

    /** The registries filled as the game fills them, without a mod loader; the client's own objects made without starting it. */
    public static void start() throws Exception {
        net.neoforged.fml.loading.LoadingModList mods = net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
        set(null, net.neoforged.fml.loading.FMLLoader.class, "loadingModList", mods);
        set(null, net.neoforged.fml.loading.FMLLoader.class, "dist", net.neoforged.api.distmarker.Dist.CLIENT);
        set(null, net.neoforged.fml.loading.FMLLoader.class, "gamePath", java.nio.file.Path.of(".").toAbsolutePath());
        net.neoforged.fml.ModList.of(List.of(), List.of());
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        RenderSystem.initRenderThread();
        net.minecraft.Util.timeSource = () -> now * 1000000L;
        minecraft = made(Quiet.class);
        set(null, Minecraft.class, "instance", minecraft);
        Letters letters = new Letters();
        set(minecraft, Minecraft.class, "font", new Font(n -> letters, false));
        set(minecraft, Minecraft.class, "lastInputType", net.minecraft.client.InputType.MOUSE);
        set(minecraft, Minecraft.class, "narrator", made(Silent.class));
        minecraft.window = made(Window.class);
        minecraft.sounds = made(Heard.class);
        minecraft.player = made(Somebody.class);
    }

    private static sun.misc.Unsafe unsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }

    private static <T> T made(Class<T> c) throws Exception {
        return c.cast(unsafe().allocateInstance(c));
    }

    private static void set(Object o, Class<?> c, String name, Object value) throws Exception {
        Field f = c.getDeclaredField(name);
        sun.misc.Unsafe u = unsafe();
        boolean still = Modifier.isStatic(f.getModifiers());
        u.putObject(still ? u.staticFieldBase(f) : o, still ? u.staticFieldOffset(f) : u.objectFieldOffset(f), value);
    }

    private static final class Silent extends net.minecraft.client.GameNarrator {
        Silent() {
            super(null);
        }

        @Override
        public boolean isActive() {
            return false;
        }
    }

    /** The client's player, made without a world. */
    private static final class Somebody extends net.minecraft.client.player.LocalPlayer {
        Somebody() {
            super(null, null, null, null, null, false, false);
        }

        @Override
        public boolean isAlive() {
            return true;
        }

        @Override
        public void closeContainer() {
            say("closes the container");
        }
    }

    /** The sounds played, which nobody hears. */
    private static final class Heard extends net.minecraft.client.sounds.SoundManager {
        Heard() {
            super(null);
        }

        @Override
        public void play(net.minecraft.client.resources.sounds.SoundInstance sound) {}
    }

    private static final class Quiet extends Minecraft {
        Window window;
        Heard sounds;

        Quiet() {
            super(null);
        }

        @Override
        public Window getWindow() {
            return window;
        }

        @Override
        public net.minecraft.client.sounds.SoundManager getSoundManager() {
            return sounds;
        }

        @Override
        public void setScreen(Screen s) {
            say("setScreen " + (s == null ? "null" : "a screen"));
        }
    }

    /** A colour's four parts as the graphics card is given them, ARGB. */
    private static String argb(int r, int g, int b, int a) {
        return String.format("%02x%02x%02x%02x", a, r, g, b);
    }

    /** Four corners make a rectangle: said once the four are in, with the colours at its top and its bottom. */
    private static final class Corners implements VertexConsumer {
        private final String type;
        private final List<float[]> corners = new ArrayList<>();
        private final List<String> colors = new ArrayList<>();

        Corners(String type) {
            this.type = type;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            corners.add(new float[] {x, y, z});
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            colors.add(argb(r, g, b, a));
            if (colors.size() == 4) {
                float x0 = Float.MAX_VALUE, y0 = Float.MAX_VALUE, x1 = -Float.MAX_VALUE, y1 = -Float.MAX_VALUE;
                for (float[] c : corners) {
                    x0 = Math.min(x0, c[0]);
                    y0 = Math.min(y0, c[1]);
                    x1 = Math.max(x1, c[0]);
                    y1 = Math.max(y1, c[1]);
                }
                String top = "", bottom = "";
                for (int i = 0; i < 4; i++) if (corners.get(i)[1] == y0) top = colors.get(i);
                for (int i = 0; i < 4; i++) if (corners.get(i)[1] == y1) bottom = colors.get(i);
                say("fill " + x0 + "," + y0 + "," + x1 + "," + y1 + " z " + corners.get(0)[2] + " " + top + " " + bottom + (type.equals("gui_overlay") ? " over" : ""));
                corners.clear();
                colors.clear();
            }
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }

    private static final class Buffers extends MultiBufferSource.BufferSource {
        Buffers() {
            super(new ByteBufferBuilder(1024), new LinkedHashMap<>());
        }

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            return new Corners(type.toString().replaceAll("^RenderType\\[(\\w+).*", "$1"));
        }

        @Override
        public void endBatch() {}

        @Override
        public void endBatch(RenderType type) {}

        @Override
        public void endLastBatch() {}
    }

    private static final class Written extends GuiGraphics {
        Written(Minecraft m) {
            super(m, new Buffers());
        }

        @Override
        void innerBlit(ResourceLocation t, int x1, int x2, int y1, int y2, int z, float u0, float u1, float v0, float v1) {
            Matrix4f m = pose().last().pose();
            say("texture " + t + " " + (m.m00() * x1 + m.m30()) + "," + (m.m11() * y1 + m.m31()) + "," + (m.m00() * x2 + m.m30()) + "," + (m.m11() * y2 + m.m31()) + " z " + (m.m32() + z) + " of " + u0 + "," + v0 + "," + u1 + "," + v1);
        }

        @Override
        public void blitSprite(ResourceLocation s, int x, int y, int z, int w, int h) {
            Matrix4f m = pose().last().pose();
            say("sprite " + s + " " + (m.m00() * x + m.m30()) + "," + (m.m11() * y + m.m31()) + "," + (m.m00() * (x + w) + m.m30()) + "," + (m.m11() * (y + h) + m.m31()) + " z " + (m.m32() + z));
        }

        @Override
        public void blitSprite(ResourceLocation s, int x, int y, int w, int h) {
            blitSprite(s, x, y, 0, w, h);
        }

        @Override
        public void flush() {
            Letters.done();
        }

        @Override
        public int guiWidth() {
            return 427;
        }

        @Override
        public int guiHeight() {
            return 240;
        }
    }

    /** Letters 5 pixels wide and one apart, a space 4, an i 1: a line of them is said once it is drawn, its shadow with it. */
    private static final class Letters extends net.minecraft.client.gui.font.FontSet {
        private static final StringBuilder LINE = new StringBuilder(), SHADOW = new StringBuilder();
        private static String start, color;

        Letters() {
            super(null, ResourceLocation.parse("minecraft:default"));
        }

        static void done() {
            if (LINE.length() > 0) say("text '" + LINE + "' " + start + " " + color + (SHADOW.length() > 0 ? " shadow" : ""));
            LINE.setLength(0);
            SHADOW.setLength(0);
        }

        @Override
        public com.mojang.blaze3d.font.GlyphInfo getGlyphInfo(int c, boolean fishy) {
            float w = c == ' ' ? 4 : c == 'i' ? 2 : 6;
            return new com.mojang.blaze3d.font.GlyphInfo() {
                @Override
                public float getAdvance() {
                    return w;
                }

                @Override
                public net.minecraft.client.gui.font.glyphs.BakedGlyph bake(java.util.function.Function<com.mojang.blaze3d.font.SheetGlyphInfo, net.minecraft.client.gui.font.glyphs.BakedGlyph> f) {
                    return null;
                }
            };
        }

        @Override
        public net.minecraft.client.gui.font.glyphs.BakedGlyph getGlyph(int c) {
            return new net.minecraft.client.gui.font.glyphs.BakedGlyph(null, 0, 1, 0, 1, 0, 5, 0, 8) {
                @Override
                public RenderType renderType(Font.DisplayMode m) {
                    return RenderType.gui();
                }

                @Override
                public void render(boolean italic, float x, float y, Matrix4f m, VertexConsumer v, float r, float g, float b, float a, int light) {
                    String ink = argb(Math.round(r * 255), Math.round(g * 255), Math.round(b * 255), Math.round(a * 255));
                    String at = (m.m00() * x + m.m30()) + "," + (m.m11() * y + m.m31()) + " z " + Math.floor(m.m32() * 10) / 10;
                    // The shadow is drawn first, one to the right and down; the line itself once more over it.
                    if (LINE.length() > 0 && at.equals(before(start, m))) {
                        SHADOW.append(LINE);
                        LINE.setLength(0);
                    }
                    if (LINE.length() == 0) {
                        start = at;
                        color = ink;
                    }
                    LINE.append((char) c);
                }
            };
        }

        /** Where the line of a shadow that began at `at` begins. */
        private static String before(String at, Matrix4f m) {
            String[] p = at.split("[, ]");
            return (Float.parseFloat(p[0]) - m.m00()) + "," + (Float.parseFloat(p[1]) - m.m11()) + " z " + p[3];
        }

        @Override
        public net.minecraft.client.gui.font.glyphs.BakedGlyph whiteGlyph() {
            return getGlyph('#');
        }
    }
}
