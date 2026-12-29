package net.minecraft.client.gui;

import org.joml.Matrix4f;

/**
 * Not the game's: what a mod's screen draws, written down in the order it is drawn (HorizonPieces, a native of the translation's,
 * taken by the bridge once the frame's Java is done), for Horizon to draw: each piece with the matrix it is drawn under (its scale and its place;
 * z, the greater the nearer) and the colour everything is multiplied by then (RenderSystem.setShaderColor).
 */
public final class HorizonDrawing {
    private HorizonDrawing() {}

    /** A rectangle: corners x0, y0, x1, y1, colours at its top and its bottom (ARGB); 1 when nothing drawn before is over it. */
    public static final int FILL = 0;
    /** A texture's part: the corner x, y, the size, then where it is in the texture (0 to 1): u0, v0, u1, v1. */
    public static final int BLIT = 1;
    /** A text, in the game's JSON form: its place, its colour, whether it has a shadow. */
    public static final int TEXT = 2;
    /** A stack: its place, 1 its icon and 2 its decorations; the text in place of its count. */
    public static final int ITEM = 3;
    /** A tooltip: its lines (JSON, one a line), its top left. */
    public static final int TOOLTIP = 4;
    /** What follows cut to a rectangle of the window's: x0, y0, x1, y1. */
    public static final int CLIP = 5;
    /** The last one let go. */
    public static final int UNCLIP = 6;
    /** A sprite of the GUI atlas (blitSprite): its place and its size. */
    public static final int SPRITE = 7;
    /** Where the slots of the menu are drawn, and the screen's corner: what follows is over them. */
    public static final int SLOTS = 8;
    /** A part of a sprite of the blocks' atlas (a fluid's), as BLIT. */
    public static final int ATLAS = 9;

    /** Quads of any slant, each of one colour: the corners of each in order, x and y; numbers: their colours; their depth is their matrix's. */
    public static final int QUADS = 10;
    /** What comes next is a layer's over the world. text: its name. */
    public static final int LAYER = 11;

    /** Of the world (HorizonPainter): corners drawn one way: the texture, how, then each corner's place and its texture's, its colour and its light. */
    public static final int CORNERS = 20;
    /** A stack drawn in the world: where it is shown, under a whole matrix, its light and its seed. */
    public static final int WORLD_ITEM = 21;
    /** A text drawn in the world, under a whole matrix. */
    public static final int WORLD_TEXT = 22;

    /** A block drawn as its model is, under a whole matrix: its id, then a line of what its block entity's data says; its light. */
    public static final int WORLD_BLOCK = 24;

    /** The colours of the faces of a block entity's block, by their tint index, which only a client knows (HorizonBridge.tints): numbers. */
    public static final int WORLD_TINT = 25;

    /** Where a block entity's renderer draws, from its block's corner: min x, y, z then max x, y, z. */
    public static final int BOUNDS = 23;

    /** A piece of the world's, under a whole matrix or none. */
    public static void world(int kind, String text, Object stack, Matrix4f pose, float[] places, int[] numbers) {
        HorizonPieces.draw(kind, text, stack, pose == null ? null : new float[] {pose.m00(), pose.m01(), pose.m02(), pose.m03(), pose.m10(), pose.m11(), pose.m12(), pose.m13(), pose.m20(), pose.m21(), pose.m22(),
                pose.m23(), pose.m30(), pose.m31(), pose.m32(), pose.m33()}, places, numbers);
    }

    /** What isn't under the matrix: a clip, the slots. */
    static void mark(int kind, int... numbers) {
        HorizonPieces.draw(kind, null, null, null, null, numbers);
    }

    static void draw(int kind, String text, Object stack, Matrix4f pose, float[] places, int... numbers) {
        HorizonPieces.draw(kind, text, stack, new float[] {pose.m00(), pose.m01(), pose.m10(), pose.m11(), pose.m30(), pose.m31(), pose.m32()}, places, numbers);
    }

    /** Where the slots are drawn (AbstractContainerScreen), the screen's corner there. */
    private static final float[] NOWHERE = {};
    private static final int[] NO_NUMBERS = {};

    private static final java.util.Set<String> UNSEEN = new java.util.HashSet<>();

    /** What isn't drawn of what a screen draws, the rest of it drawn: said once. */
    static void unseen(String what) {
        if (UNSEEN.add(what)) com.mojang.logging.LogUtils.getLogger().warn("not drawn: " + what + " (horizon-port-neoforge)");
    }

    /** What is drawn from here on is that of the layer over the world of that name (HorizonClient.hud). */
    public static void layer(String id) {
        HorizonPieces.draw(LAYER, id, null, NOWHERE, NOWHERE, NO_NUMBERS);
    }

    public static void slots(int left, int top) {
        mark(SLOTS, left, top);
    }

    /** ARGB multiplied by the colour everything is drawn with now. */
    public static int tint(int argb) {
        float[] by = com.mojang.blaze3d.systems.RenderSystem.getShaderColor();
        if (by[0] == 1.0F && by[1] == 1.0F && by[2] == 1.0F && by[3] == 1.0F) return argb;
        return part(argb >>> 24, by[3]) << 24 | part(argb >> 16 & 255, by[0]) << 16 | part(argb >> 8 & 255, by[1]) << 8 | part(argb & 255, by[2]);
    }

    private static int part(int value, float by) {
        return Math.max(0, Math.min(255, Math.round(value * by)));
    }

    /** A rectangle of one colour, or going from one to another downwards. */
    static void fill(Matrix4f pose, float x0, float y0, float x1, float y1, float z, int top, int bottom, boolean overlay) {
        draw(FILL, null, null, pose, new float[] {x0, y0, x1, y1, z}, tint(top), tint(bottom), overlay ? 1 : 0);
    }

    /** Whether what a type draws is over all that is drawn already, whatever its depth (gui_overlay, observed). */
    static boolean over(net.minecraft.client.renderer.RenderType type) {
        return type == net.minecraft.client.renderer.RenderType.guiOverlay();
    }

    /** A part of a texture; of an atlas, the sprite that is there (TextureAtlasSprite.at) and the part of it. */
    static void blit(net.minecraft.resources.ResourceLocation texture, Matrix4f pose, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int color) {
        part(texture.toString(), pose, x0, y0, x1, y1, z, u0, v0, u1, v1, tint(color));
    }

    private static void part(String texture, Matrix4f pose, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int color) {
        if (!texture.startsWith("minecraft:textures/atlas/")) {
            if (Math.abs(pose.m01()) > STRAIGHT || Math.abs(pose.m10()) > STRAIGHT || pose.m00() < 0.0F || pose.m11() < 0.0F) {
                turned(texture, pose, x0, y0, x1, y1, z, u0, v0, u1, v1, color);
                return;
            }
            draw(BLIT, texture, null, pose, new float[] {x0, y0, x1, y1, z, u0, v0, u1, v1}, color);
            return;
        }
        net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = net.minecraft.client.renderer.texture.TextureAtlasSprite.at(Math.min(u0, u1));
        if (sprite == null) throw new UnsupportedOperationException("a part of an atlas that is no sprite's isn't modelled (horizon-port-neoforge)");
        float from = sprite.getU0();
        draw(ATLAS, sprite.horizonName().toString(), null, pose, new float[] {x0, y0, x1, y1, z, u0 - from, v0, u1 - from, v1}, color);
    }

    /** How much a matrix may turn what it is on by its rounding alone. */
    private static final float STRAIGHT = 1.0E-4F;
    private static final java.util.Map<String, com.mojang.blaze3d.platform.NativeImage> PICTURES = new java.util.HashMap<>();

    /** A part of a texture, turned: Horizon turns no picture, so each of its rows is drawn in the quads of one colour it is made of. */
    private static void turned(String texture, Matrix4f pose, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int color) {
        com.mojang.blaze3d.platform.NativeImage picture = PICTURES.computeIfAbsent(texture, HorizonDrawing::picture);
        int wide = picture.getWidth(), high = picture.getHeight();
        float left = u0 * wide, top = v0 * high, across = (x1 - x0) / (u1 * wide - left), down = (y1 - y0) / (v1 * high - top);
        int from = Math.max(0, Math.round(left)), until = Math.min(wide, Math.round(u1 * wide)), first = Math.max(0, Math.round(top)), last = Math.min(high, Math.round(v1 * high));
        java.util.ArrayList<float[]> corners = new java.util.ArrayList<>();
        java.util.ArrayList<Integer> colors = new java.util.ArrayList<>();
        for (int row = first; row < last; row++) {
            for (int at = from; at < until; ) {
                int start = at, pixel = picture.getPixelRGBA(at, row);
                while (at < until && picture.getPixelRGBA(at, row) == pixel) at++;
                // Alpha, blue, green, red, each multiplied by the colour's.
                int alpha = (pixel >>> 24) * (color >>> 24) / 255;
                if (alpha == 0) continue;
                colors.add(alpha << 24 | (pixel & 255) * (color >> 16 & 255) / 255 << 16 | (pixel >> 8 & 255) * (color >> 8 & 255) / 255 << 8 | (pixel >> 16 & 255) * (color & 255) / 255);
                float a = x0 + (start - left) * across, b = x0 + (at - left) * across, c = y0 + (row - top) * down, d = y0 + (row + 1 - top) * down;
                corners.add(new float[] {a, c, b, c, b, d, a, d});
            }
        }
        if (corners.isEmpty()) return;
        float[] places = new float[8 * corners.size()];
        int[] numbers = new int[corners.size()];
        for (int i = 0; i < numbers.length; i++) {
            float[] quad = corners.get(i);
            for (int k = 0; k < 8; k += 2) {
                places[8 * i + k] = pose.m00() * quad[k] + pose.m10() * quad[k + 1] + pose.m30();
                places[8 * i + k + 1] = pose.m01() * quad[k] + pose.m11() * quad[k + 1] + pose.m31();
            }
            numbers[i] = colors.get(i);
        }
        draw(QUADS, null, null, new Matrix4f().translate(0.0F, 0.0F, pose.m32() + z), places, numbers);
    }

    private static com.mojang.blaze3d.platform.NativeImage picture(String texture) {
        try (java.io.InputStream file = net.minecraft.client.Minecraft.getInstance().getResourceManager().open(net.minecraft.resources.ResourceLocation.parse(texture))) {
            return com.mojang.blaze3d.platform.NativeImage.read(file);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** Quads of an effect of the mod's (BufferUploader), their corners under their matrix already, each of its colour. */
    public static void quads(float[] places, float z, int[] colors) {
        for (int i = 0; i < colors.length; i++) colors[i] = tint(colors[i]);
        draw(QUADS, null, null, new Matrix4f().translate(0.0F, 0.0F, z), places, colors);
    }

    /** What a buffer of the mod's own drew (BufferUploader), its corners under their matrix already. */
    public static void quad(String texture, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int top, int bottom) {
        Matrix4f none = new Matrix4f();
        if (texture == null) draw(FILL, null, null, none, new float[] {x0, y0, x1, y1, z}, tint(top), tint(bottom), 0);
        else part(texture, none, x0, y0, x1, y1, z, u0, v0, u1, v1, tint(top));
    }
}
