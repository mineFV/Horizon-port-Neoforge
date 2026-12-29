package net.minecraft.client.renderer;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's RenderStateShard: how the graphics card is set to draw something of the world's: names and numbers, which
 * say what Horizon is asked to draw it with (HorizonPainter); nothing here sets a card.
 */
public abstract class RenderStateShard {
    public static final float VIEW_SCALE_Z_EPSILON = 0.99975586F;
    protected static final TransparencyStateShard NO_TRANSPARENCY = new TransparencyStateShard("no_transparency", null, null);
    protected static final TransparencyStateShard ADDITIVE_TRANSPARENCY = new TransparencyStateShard("additive_transparency", null, null);
    protected static final TransparencyStateShard LIGHTNING_TRANSPARENCY = new TransparencyStateShard("lightning_transparency", null, null);
    protected static final TransparencyStateShard TRANSLUCENT_TRANSPARENCY = new TransparencyStateShard("translucent_transparency", null, null);
    protected static final ShaderStateShard NO_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_EYES_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_LIGHTNING_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_LINES_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard POSITION_COLOR_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard POSITION_COLOR_LIGHTMAP_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard POSITION_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard POSITION_TEX_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard POSITION_COLOR_TEX_LIGHTMAP_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_SOLID_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_CUTOUT_MIPPED_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_CUTOUT_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_TRANSLUCENT_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_TRANSLUCENT_MOVING_BLOCK_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ARMOR_CUTOUT_NO_CULL_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_SOLID_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_SMOOTH_CUTOUT_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_BEACON_BEAM_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_DECAL_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_NO_OUTLINE_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_SHADOW_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENTITY_ALPHA_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_ENERGY_SWIRL_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_LEASH_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_TEXT_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_TEXT_BACKGROUND_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_TEXT_INTENSITY_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_TEXT_SEE_THROUGH_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_TEXT_BACKGROUND_SEE_THROUGH_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_TEXT_INTENSITY_SEE_THROUGH_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_TRIPWIRE_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_GUI_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_GUI_OVERLAY_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_GUI_TEXT_HIGHLIGHT_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_GUI_GHOST_RECIPE_OVERLAY_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard RENDERTYPE_BREEZE_WIND_SHADER = new ShaderStateShard();
    protected static final TexturingStateShard DEFAULT_TEXTURING = new TexturingStateShard("default_texturing", null, null);
    protected static final TextureStateShard BLOCK_SHEET_MIPPED = new TextureStateShard(ResourceLocation.withDefaultNamespace("textures/atlas/blocks.png"), false, true);
    protected static final TextureStateShard BLOCK_SHEET = new TextureStateShard(ResourceLocation.withDefaultNamespace("textures/atlas/blocks.png"), false, false);
    protected static final EmptyTextureStateShard NO_TEXTURE = new EmptyTextureStateShard();
    protected static final LightmapStateShard LIGHTMAP = new LightmapStateShard(true);
    protected static final LightmapStateShard NO_LIGHTMAP = new LightmapStateShard(false);
    protected static final OverlayStateShard OVERLAY = new OverlayStateShard(true);
    protected static final OverlayStateShard NO_OVERLAY = new OverlayStateShard(false);
    protected static final CullStateShard CULL = new CullStateShard(true);
    protected static final CullStateShard NO_CULL = new CullStateShard(false);
    protected static final DepthTestStateShard NO_DEPTH_TEST = new DepthTestStateShard("always", 519);
    protected static final DepthTestStateShard EQUAL_DEPTH_TEST = new DepthTestStateShard("==", 514);
    protected static final DepthTestStateShard LEQUAL_DEPTH_TEST = new DepthTestStateShard("<=", 515);
    protected static final DepthTestStateShard GREATER_DEPTH_TEST = new DepthTestStateShard(">", 516);
    protected static final WriteMaskStateShard COLOR_DEPTH_WRITE = new WriteMaskStateShard(true, true);
    protected static final WriteMaskStateShard COLOR_WRITE = new WriteMaskStateShard(true, false);
    protected static final WriteMaskStateShard DEPTH_WRITE = new WriteMaskStateShard(false, true);
    protected static final LayeringStateShard NO_LAYERING = new LayeringStateShard("no_layering", null, null);
    protected static final LayeringStateShard VIEW_OFFSET_Z_LAYERING = new LayeringStateShard("view_offset_z_layering", null, null);
    protected static final LayeringStateShard POLYGON_OFFSET_LAYERING = new LayeringStateShard("polygon_offset_layering", null, null);
    protected static final OutputStateShard MAIN_TARGET = new OutputStateShard("main_target", null, null);
    protected static final OutputStateShard TRANSLUCENT_TARGET = new OutputStateShard("translucent_target", null, null);
    protected static final OutputStateShard PARTICLES_TARGET = new OutputStateShard("particles_target", null, null);
    protected static final OutputStateShard WEATHER_TARGET = new OutputStateShard("weather_target", null, null);
    protected static final OutputStateShard ITEM_ENTITY_TARGET = new OutputStateShard("item_entity_target", null, null);

    protected final String name;

    public RenderStateShard(String name, Runnable setupState, Runnable clearState) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }

    public static class ShaderStateShard extends RenderStateShard {
        private final java.util.function.Supplier<ShaderInstance> shader;

        public ShaderStateShard(java.util.function.Supplier<ShaderInstance> shader) {
            super("shader", null, null);
            this.shader = shader;
        }

        public ShaderStateShard() {
            this(null);
        }

        /** Not the game's: what gives the mod's own shader; null for one of the game's. */
        java.util.function.Supplier<ShaderInstance> horizonShader() {
            return shader;
        }

        @Override
        public String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderStateShard$ShaderStateShard.toString");
        }
    }

    public static class EmptyTextureStateShard extends RenderStateShard {
        public EmptyTextureStateShard(Runnable setupState, Runnable clearState) {
            super("texture", setupState, clearState);
        }

        EmptyTextureStateShard() {
            this(null, null);
        }

        protected Optional<ResourceLocation> cutoutTexture() {
            return Optional.empty();
        }
    }

    public static class TextureStateShard extends EmptyTextureStateShard {
        private final Optional<ResourceLocation> texture;
        private final boolean blur;
        private final boolean mipmap;

        public TextureStateShard(ResourceLocation texture, boolean blur, boolean mipmap) {
            this.texture = Optional.of(texture);
            this.blur = blur;
            this.mipmap = mipmap;
        }

        @Override
        public String toString() {
            return name + "[" + texture + "(blur=" + blur + ", mipmap=" + mipmap + ")]";
        }

        @Override
        protected Optional<ResourceLocation> cutoutTexture() {
            return texture;
        }
    }

    public static class TransparencyStateShard extends RenderStateShard {
        public TransparencyStateShard(String name, Runnable setupState, Runnable clearState) {
            super(name, setupState, clearState);
        }
    }

    public static class OutputStateShard extends RenderStateShard {
        public OutputStateShard(String name, Runnable setupState, Runnable clearState) {
            super(name, setupState, clearState);
        }
    }

    public static class LayeringStateShard extends RenderStateShard {
        public LayeringStateShard(String name, Runnable setupState, Runnable clearState) {
            super(name, setupState, clearState);
        }
    }

    public static class DepthTestStateShard extends RenderStateShard {
        private final String functionName;

        public DepthTestStateShard(String functionName, int func) {
            super("depth_test", null, null);
            this.functionName = functionName;
        }

        @Override
        public String toString() {
            return name + "[" + functionName + "]";
        }
    }

    public static class WriteMaskStateShard extends RenderStateShard {
        private final boolean writeColor;
        private final boolean writeDepth;

        public WriteMaskStateShard(boolean writeColor, boolean writeDepth) {
            super("write_mask_state", null, null);
            this.writeColor = writeColor;
            this.writeDepth = writeDepth;
        }

        @Override
        public String toString() {
            return name + "[writeColor=" + writeColor + ", writeDepth=" + writeDepth + "]";
        }
    }

    static class BooleanStateShard extends RenderStateShard {
        protected final boolean enabled;

        public BooleanStateShard(String name, Runnable setupState, Runnable clearState, boolean enabled) {
            super(name, setupState, clearState);
            this.enabled = enabled;
        }

        @Override
        public String toString() {
            return name + "[" + enabled + "]";
        }
    }

    public static class CullStateShard extends BooleanStateShard {
        public CullStateShard(boolean useCull) {
            super("cull", null, null, useCull);
        }
    }

    public static class LightmapStateShard extends BooleanStateShard {
        public LightmapStateShard(boolean useLightmap) {
            super("lightmap", null, null, useLightmap);
        }
    }

    public static class OverlayStateShard extends BooleanStateShard {
        public OverlayStateShard(boolean useOverlay) {
            super("overlay", null, null, useOverlay);
        }
    }

    /** How the picture's places are taken: as they are, unless a mod says otherwise. */
    public static class TexturingStateShard extends RenderStateShard {
        public TexturingStateShard(String name, Runnable setupState, Runnable clearState) {
            super(name, setupState, clearState);
        }
    }

    /** Moved in the picture. */
    public static final class OffsetTexturingStateShard extends TexturingStateShard {
        final float u, v;

        public OffsetTexturingStateShard(float u, float v) {
            super("offset_texturing", null, null);
            this.u = u;
            this.v = v;
        }
    }
}
