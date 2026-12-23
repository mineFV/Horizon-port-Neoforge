package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's RenderType: which of the interface's a screen draws with (HorizonDrawing), one object each; those of
 * the world's are made, nothing draws with them.
 */
public abstract class RenderType extends RenderStateShard {
    private static final RenderType GUI = of("gui");
    private static final RenderType GUI_OVERLAY = of("gui_overlay");
    private static final RenderType GUI_TEXT_HIGHLIGHT = of("gui_text_highlight");
    private static final RenderType GUI_GHOST_RECIPE_OVERLAY = of("gui_ghost_recipe_overlay");

    public RenderType(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState) {
        super(name, setupState, clearState);
    }

    private static RenderType of(String name) {
        return new CompositeRenderType(name, DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 786432, false, false, null);
    }

    public static CompositeRenderType create(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, CompositeState state) {
        return new CompositeRenderType(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, state);
    }

    public static RenderType gui() {
        return GUI;
    }

    public static RenderType guiOverlay() {
        return GUI_OVERLAY;
    }

    public static RenderType guiTextHighlight() {
        return GUI_TEXT_HIGHLIGHT;
    }

    public static RenderType guiGhostRecipeOverlay() {
        return GUI_GHOST_RECIPE_OVERLAY;
    }

    public static RenderType cutout() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType.cutout");
    }

    public static RenderType translucent() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType.translucent");
    }

    public static RenderType lines() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType.lines");
    }

    public static RenderType entitySolid(ResourceLocation location) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType.entitySolid");
    }

    public static RenderType entityCutout(ResourceLocation location) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType.entityCutout");
    }

    public static RenderType entityCutoutNoCull(ResourceLocation location) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType.entityCutoutNoCull");
    }

    public static RenderType entityTranslucent(ResourceLocation location) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType.entityTranslucent");
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType.toString");
    }

    public static final class CompositeState {
        private CompositeState() {}

        public static CompositeStateBuilder builder() {
            return new CompositeStateBuilder();
        }

        @Override
        public String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType$CompositeState.toString");
        }

        public static class CompositeStateBuilder {
            CompositeStateBuilder() {}

            public CompositeStateBuilder setTextureState(RenderStateShard.EmptyTextureStateShard textureState) {
                return this;
            }

            public CompositeStateBuilder setShaderState(RenderStateShard.ShaderStateShard shaderState) {
                return this;
            }

            public CompositeStateBuilder setTransparencyState(RenderStateShard.TransparencyStateShard transparencyState) {
                return this;
            }

            public CompositeStateBuilder setCullState(RenderStateShard.CullStateShard cullState) {
                return this;
            }

            public CompositeStateBuilder setLightmapState(RenderStateShard.LightmapStateShard lightmapState) {
                return this;
            }

            public CompositeStateBuilder setOverlayState(RenderStateShard.OverlayStateShard overlayState) {
                return this;
            }

            public CompositeStateBuilder setOutputState(RenderStateShard.OutputStateShard outputState) {
                return this;
            }

            public CompositeState createCompositeState(boolean outline) {
                return new CompositeState();
            }
        }
    }

    static final class CompositeRenderType extends RenderType {
        CompositeRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, CompositeState state) {
            super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, null, null);
        }

        @Override
        public String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType$CompositeRenderType.toString");
        }
    }
}
