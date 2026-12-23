package com.mojang.blaze3d.vertex;

/** The stand-in for the game's DefaultVertexFormat: its formats, one object each. */
public class DefaultVertexFormat {
    public static final VertexFormat BLIT_SCREEN = new VertexFormat("BLIT_SCREEN");
    public static final VertexFormat BLOCK = new VertexFormat("BLOCK");
    public static final VertexFormat NEW_ENTITY = new VertexFormat("NEW_ENTITY");
    public static final VertexFormat PARTICLE = new VertexFormat("PARTICLE");
    public static final VertexFormat POSITION = new VertexFormat("POSITION");
    public static final VertexFormat POSITION_COLOR = new VertexFormat("POSITION_COLOR");
    public static final VertexFormat POSITION_COLOR_NORMAL = new VertexFormat("POSITION_COLOR_NORMAL");
    public static final VertexFormat POSITION_COLOR_LIGHTMAP = new VertexFormat("POSITION_COLOR_LIGHTMAP");
    public static final VertexFormat POSITION_TEX = new VertexFormat("POSITION_TEX");
    public static final VertexFormat POSITION_TEX_COLOR = new VertexFormat("POSITION_TEX_COLOR");
    public static final VertexFormat POSITION_COLOR_TEX_LIGHTMAP = new VertexFormat("POSITION_COLOR_TEX_LIGHTMAP");
    public static final VertexFormat POSITION_TEX_LIGHTMAP_COLOR = new VertexFormat("POSITION_TEX_LIGHTMAP_COLOR");
    public static final VertexFormat POSITION_TEX_COLOR_NORMAL = new VertexFormat("POSITION_TEX_COLOR_NORMAL");
}
