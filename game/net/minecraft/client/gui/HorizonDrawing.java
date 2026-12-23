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

    /** A quad of one colour, whatever its slant: its corners in order, x and y, then its depth. */
    public static final int QUAD = 10;

    /** What isn't under the matrix: a clip, the slots. */
    static void mark(int kind, int... numbers) {
        HorizonPieces.draw(kind, null, null, null, null, numbers);
    }

    static void draw(int kind, String text, Object stack, Matrix4f pose, float[] places, int... numbers) {
        HorizonPieces.draw(kind, text, stack, new float[] {pose.m00(), pose.m01(), pose.m10(), pose.m11(), pose.m30(), pose.m31(), pose.m32()}, places, numbers);
    }

    /** Where the slots are drawn (AbstractContainerScreen), the screen's corner there. */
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
            draw(BLIT, texture, null, pose, new float[] {x0, y0, x1, y1, z, u0, v0, u1, v1}, color);
            return;
        }
        net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = net.minecraft.client.renderer.texture.TextureAtlasSprite.at(Math.min(u0, u1));
        if (sprite == null) throw new UnsupportedOperationException("a part of an atlas that is no sprite's isn't modelled (horizon-port-neoforge)");
        float from = sprite.getU0();
        draw(ATLAS, sprite.horizonName().toString(), null, pose, new float[] {x0, y0, x1, y1, z, u0 - from, v0, u1 - from, v1}, color);
    }

    /** A quad of an effect of the mod's (BufferUploader), its corners under their matrix already. */
    public static void slanted(float[] places, int color) {
        draw(QUAD, null, null, new Matrix4f(), places, tint(color));
    }

    /** What a buffer of the mod's own drew (BufferUploader), its corners under their matrix already. */
    public static void quad(String texture, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int top, int bottom) {
        Matrix4f none = new Matrix4f();
        if (texture == null) draw(FILL, null, null, none, new float[] {x0, y0, x1, y1, z}, tint(top), tint(bottom), 0);
        else part(texture, none, x0, y0, x1, y1, z, u0, v0, u1, v1, tint(top));
    }
}
