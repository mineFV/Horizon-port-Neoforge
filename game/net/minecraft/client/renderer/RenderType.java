package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's RenderType: which of the interface's a screen draws with (HorizonDrawing), and those a mod's renderers draw
 * the world with (HorizonPainter), each with what the game's says of itself: its texture, whether it lets what is behind through, whether
 * it is lit, whether its back is drawn. One object for each, and for each with a texture.
 */
public abstract class RenderType extends RenderStateShard {
    public static final int BIG_BUFFER_SIZE = 4194304;
    public static final int SMALL_BUFFER_SIZE = 786432;
    public static final int TRANSIENT_BUFFER_SIZE = 1536;

    public static final RenderType SOLID = block("solid", BIG_BUFFER_SIZE, true, false, BLOCK_SHEET_MIPPED, NO_TRANSPARENCY, MAIN_TARGET);
    public static final RenderType CUTOUT_MIPPED = block("cutout_mipped", BIG_BUFFER_SIZE, true, false, BLOCK_SHEET_MIPPED, NO_TRANSPARENCY, MAIN_TARGET);
    public static final RenderType CUTOUT = block("cutout", SMALL_BUFFER_SIZE, true, false, BLOCK_SHEET, NO_TRANSPARENCY, MAIN_TARGET);
    public static final RenderType TRANSLUCENT = block("translucent", SMALL_BUFFER_SIZE, true, true, BLOCK_SHEET_MIPPED, TRANSLUCENT_TRANSPARENCY, TRANSLUCENT_TARGET);
    public static final RenderType TRIPWIRE = block("tripwire", TRANSIENT_BUFFER_SIZE, true, true, BLOCK_SHEET_MIPPED, TRANSLUCENT_TRANSPARENCY, WEATHER_TARGET);
    private static final RenderType LIGHTNING = plain("lightning", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, true, LIGHTNING_TRANSPARENCY, CULL, WEATHER_TARGET, NO_LAYERING);
    private static final RenderType LINES = plain("lines", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, false, TRANSLUCENT_TRANSPARENCY, NO_CULL, ITEM_ENTITY_TARGET, VIEW_OFFSET_Z_LAYERING);
    private static final RenderType GUI = plain("gui", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, false, TRANSLUCENT_TRANSPARENCY, CULL, MAIN_TARGET, NO_LAYERING);
    private static final RenderType GUI_OVERLAY = plain("gui_overlay", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, false, TRANSLUCENT_TRANSPARENCY, CULL, MAIN_TARGET, NO_LAYERING);
    private static final RenderType GUI_TEXT_HIGHLIGHT = plain("gui_text_highlight", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, false, TRANSLUCENT_TRANSPARENCY, CULL, MAIN_TARGET, NO_LAYERING);
    private static final RenderType GUI_GHOST_RECIPE_OVERLAY = plain("gui_ghost_recipe_overlay", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, false, TRANSLUCENT_TRANSPARENCY, CULL, MAIN_TARGET, NO_LAYERING);
    public static final ImmutableList<RenderType> CHUNK_BUFFER_LAYERS = ImmutableList.<RenderType>builder().add(SOLID).add(CUTOUT_MIPPED).add(CUTOUT).add(TRANSLUCENT).add(TRIPWIRE).build();

    /** Those with a texture, by their name and it: the game keeps each one it makes. */
    private static final Map<String, RenderType> TEXTURED = new HashMap<>();

    public final VertexFormat format;
    public final VertexFormat.Mode mode;
    public final int bufferSize;
    public final boolean affectsCrumbling;
    public final boolean sortOnUpload;

    public RenderType(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState) {
        super(name, setupState, clearState);
        this.format = format;
        this.mode = mode;
        this.bufferSize = bufferSize;
        this.affectsCrumbling = affectsCrumbling;
        this.sortOnUpload = sortOnUpload;
    }

    private static RenderType block(String name, int size, boolean crumbles, boolean sorted, TextureStateShard texture, TransparencyStateShard transparency, OutputStateShard output) {
        return create(name, DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, size, crumbles, sorted,
                CompositeState.builder().setLightmapState(LIGHTMAP).setTextureState(texture).setTransparencyState(transparency).setOutputState(output).createCompositeState(true));
    }

    private static RenderType plain(String name, VertexFormat format, VertexFormat.Mode mode, boolean sorted, TransparencyStateShard transparency, CullStateShard cull, OutputStateShard output, LayeringStateShard layering) {
        return create(name, format, mode, TRANSIENT_BUFFER_SIZE, false, sorted,
                CompositeState.builder().setTransparencyState(transparency).setCullState(cull).setOutputState(output).setLayeringState(layering).createCompositeState(false));
    }

    /** An entity's, on that texture: lit, and coloured where it is hurt; `outline` where it is drawn around when it glows. */
    private static RenderType entity(String name, ResourceLocation texture, boolean outline, boolean crumbles, boolean sorted, TransparencyStateShard transparency, CullStateShard cull, OutputStateShard output) {
        return entity(name, texture, outline, crumbles, sorted, transparency, cull, output, LIGHTMAP, NO_LAYERING, COLOR_DEPTH_WRITE);
    }

    private static RenderType entity(String name, ResourceLocation texture, boolean outline, boolean crumbles, boolean sorted, TransparencyStateShard transparency, CullStateShard cull, OutputStateShard output,
            LightmapStateShard light, LayeringStateShard layering, WriteMaskStateShard writes) {
        String key = name + " " + outline + " " + texture;
        RenderType type = TEXTURED.get(key);
        if (type == null) {
            type = create(name, DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE, crumbles, sorted,
                    CompositeState.builder().setTextureState(new TextureStateShard(texture, false, false)).setTransparencyState(transparency).setCullState(cull).setLightmapState(light)
                            .setOverlayState(OVERLAY).setLayeringState(layering).setOutputState(output).setWriteMaskState(writes).createCompositeState(outline));
            TEXTURED.put(key, type);
        }
        return type;
    }

    public static CompositeRenderType create(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, CompositeState state) {
        return new CompositeRenderType(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, state);
    }

    public static CompositeRenderType create(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, CompositeState state) {
        return create(name, format, mode, bufferSize, false, false, state);
    }

    public static RenderType solid() {
        return SOLID;
    }

    public static RenderType cutoutMipped() {
        return CUTOUT_MIPPED;
    }

    public static RenderType cutout() {
        return CUTOUT;
    }

    public static RenderType translucent() {
        return TRANSLUCENT;
    }

    public static RenderType tripwire() {
        return TRIPWIRE;
    }

    public static RenderType lightning() {
        return LIGHTNING;
    }

    public static RenderType lines() {
        return LINES;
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

    public static RenderType armorCutoutNoCull(ResourceLocation location) {
        return entity("armor_cutout_no_cull", location, true, true, false, NO_TRANSPARENCY, NO_CULL, MAIN_TARGET, LIGHTMAP, VIEW_OFFSET_Z_LAYERING, COLOR_DEPTH_WRITE);
    }

    public static RenderType entitySolid(ResourceLocation location) {
        return entity("entity_solid", location, true, true, false, NO_TRANSPARENCY, CULL, MAIN_TARGET);
    }

    public static RenderType entityCutout(ResourceLocation location) {
        return entity("entity_cutout", location, true, true, false, NO_TRANSPARENCY, CULL, MAIN_TARGET);
    }

    public static RenderType entityCutoutNoCull(ResourceLocation location, boolean outline) {
        return entity("entity_cutout_no_cull", location, outline, true, false, NO_TRANSPARENCY, NO_CULL, MAIN_TARGET);
    }

    public static RenderType entityCutoutNoCull(ResourceLocation location) {
        return entityCutoutNoCull(location, true);
    }

    public static RenderType itemEntityTranslucentCull(ResourceLocation location) {
        return entity("item_entity_translucent_cull", location, true, true, true, TRANSLUCENT_TRANSPARENCY, CULL, ITEM_ENTITY_TARGET);
    }

    public static RenderType entityTranslucentCull(ResourceLocation location) {
        return entity("entity_translucent_cull", location, true, true, true, TRANSLUCENT_TRANSPARENCY, CULL, MAIN_TARGET);
    }

    public static RenderType entityTranslucent(ResourceLocation location, boolean outline) {
        return entity("entity_translucent", location, outline, true, true, TRANSLUCENT_TRANSPARENCY, NO_CULL, MAIN_TARGET);
    }

    public static RenderType entityTranslucent(ResourceLocation location) {
        return entityTranslucent(location, true);
    }

    public static RenderType entityTranslucentEmissive(ResourceLocation location, boolean outline) {
        return entity("entity_translucent_emissive", location, outline, true, true, TRANSLUCENT_TRANSPARENCY, NO_CULL, MAIN_TARGET, NO_LIGHTMAP, NO_LAYERING, COLOR_WRITE);
    }

    public static RenderType entityTranslucentEmissive(ResourceLocation location) {
        return entityTranslucentEmissive(location, true);
    }

    public static RenderType eyes(ResourceLocation location) {
        return entity("eyes", location, false, false, true, ADDITIVE_TRANSPARENCY, CULL, MAIN_TARGET, NO_LIGHTMAP, NO_LAYERING, COLOR_WRITE);
    }

    /** Not the game's: NeoForge's for a model's items (NeoForgeRenderTypes). */
    public static RenderType horizonItems(String name, boolean mipmap, boolean lets) {
        String key = name + " " + mipmap;
        RenderType type = TEXTURED.get(key);
        if (type == null) {
            type = create(name, DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE, true, lets,
                    CompositeState.builder().setTextureState(mipmap ? BLOCK_SHEET_MIPPED : BLOCK_SHEET).setTransparencyState(lets ? TRANSLUCENT_TRANSPARENCY : NO_TRANSPARENCY).setLightmapState(LIGHTMAP)
                            .setOverlayState(OVERLAY).createCompositeState(true));
            TEXTURED.put(key, type);
        }
        return type;
    }

    public static List<RenderType> chunkBufferLayers() {
        return CHUNK_BUFFER_LAYERS;
    }

    public final int getChunkLayerId() {
        return CHUNK_BUFFER_LAYERS.indexOf(this);
    }

    public int bufferSize() {
        return bufferSize;
    }

    public VertexFormat format() {
        return format;
    }

    public VertexFormat.Mode mode() {
        return mode;
    }

    public Optional<RenderType> outline() {
        return Optional.empty();
    }

    public boolean isOutline() {
        return false;
    }

    public boolean affectsCrumbling() {
        return affectsCrumbling;
    }

    public boolean canConsolidateConsecutiveGeometry() {
        return !mode.connectedPrimitives;
    }

    public Optional<RenderType> asOptional() {
        return Optional.of(this);
    }

    /** Not the game's: its name. */
    public String horizonName() {
        return name;
    }

    /** Not the game's: how it is drawn; null for one a mod made without saying (its own subclass). */
    public CompositeState horizonState() {
        return null;
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType.toString");
    }

    public static final class CompositeState {
        final EmptyTextureStateShard textureState;
        final ShaderStateShard shaderState;
        final TransparencyStateShard transparencyState;
        final DepthTestStateShard depthTestState;
        final CullStateShard cullState;
        final LightmapStateShard lightmapState;
        final OverlayStateShard overlayState;
        final LayeringStateShard layeringState;
        final OutputStateShard outputState;
        final WriteMaskStateShard writeMaskState;
        final boolean outline;

        private CompositeState(CompositeStateBuilder b, boolean outline) {
            this.textureState = b.textureState;
            this.shaderState = b.shaderState;
            this.transparencyState = b.transparencyState;
            this.depthTestState = b.depthTestState;
            this.cullState = b.cullState;
            this.lightmapState = b.lightmapState;
            this.overlayState = b.overlayState;
            this.layeringState = b.layeringState;
            this.outputState = b.outputState;
            this.writeMaskState = b.writeMaskState;
            this.outline = outline;
        }

        public static CompositeStateBuilder builder() {
            return new CompositeStateBuilder();
        }

        /** Not the game's: its texture; null without one. */
        public ResourceLocation horizonTexture() {
            return textureState.cutoutTexture().orElse(null);
        }

        /** Not the game's: how what is behind shows through: 0 not at all, 1 by its alpha, 2 added to it, 3 otherwise (a mod's own). */
        public int horizonBlend() {
            return transparencyState == NO_TRANSPARENCY ? 0 : transparencyState == TRANSLUCENT_TRANSPARENCY ? 1
                    : transparencyState == ADDITIVE_TRANSPARENCY || transparencyState == LIGHTNING_TRANSPARENCY ? 2 : 3;
        }

        /** Not the game's: whether the light where it is counts. */
        public boolean horizonLit() {
            return lightmapState.enabled;
        }

        /** Not the game's: whether only what faces the eye is drawn. */
        public boolean horizonCulled() {
            return cullState.enabled;
        }

        /** Not the game's: whether it is drawn over whatever is before it. */
        public boolean horizonThrough() {
            return depthTestState == NO_DEPTH_TEST;
        }

        /** Not the game's: what gives the mod's own shader it is drawn with; null for the game's. */
        public java.util.function.Supplier<ShaderInstance> horizonShader() {
            return shaderState.horizonShader();
        }

        @Override
        public String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType$CompositeState.toString");
        }

        public static class CompositeStateBuilder {
            private EmptyTextureStateShard textureState = NO_TEXTURE;
            private ShaderStateShard shaderState = NO_SHADER;
            private TransparencyStateShard transparencyState = NO_TRANSPARENCY;
            private DepthTestStateShard depthTestState = LEQUAL_DEPTH_TEST;
            private CullStateShard cullState = CULL;
            private LightmapStateShard lightmapState = NO_LIGHTMAP;
            private OverlayStateShard overlayState = NO_OVERLAY;
            private LayeringStateShard layeringState = NO_LAYERING;
            private OutputStateShard outputState = MAIN_TARGET;
            private WriteMaskStateShard writeMaskState = COLOR_DEPTH_WRITE;

            CompositeStateBuilder() {}

            public CompositeStateBuilder setTextureState(EmptyTextureStateShard textureState) {
                this.textureState = textureState;
                return this;
            }

            public CompositeStateBuilder setShaderState(ShaderStateShard shaderState) {
                this.shaderState = shaderState;
                return this;
            }

            public CompositeStateBuilder setTransparencyState(TransparencyStateShard transparencyState) {
                this.transparencyState = transparencyState;
                return this;
            }

            public CompositeStateBuilder setDepthTestState(DepthTestStateShard depthTestState) {
                this.depthTestState = depthTestState;
                return this;
            }

            public CompositeStateBuilder setCullState(CullStateShard cullState) {
                this.cullState = cullState;
                return this;
            }

            public CompositeStateBuilder setLightmapState(LightmapStateShard lightmapState) {
                this.lightmapState = lightmapState;
                return this;
            }

            public CompositeStateBuilder setOverlayState(OverlayStateShard overlayState) {
                this.overlayState = overlayState;
                return this;
            }

            public CompositeStateBuilder setLayeringState(LayeringStateShard layeringState) {
                this.layeringState = layeringState;
                return this;
            }

            public CompositeStateBuilder setOutputState(OutputStateShard outputState) {
                this.outputState = outputState;
                return this;
            }

            public CompositeStateBuilder setWriteMaskState(WriteMaskStateShard writeMaskState) {
                this.writeMaskState = writeMaskState;
                return this;
            }

            public CompositeState createCompositeState(boolean outline) {
                return new CompositeState(this, outline);
            }
        }
    }

    public static final class CompositeRenderType extends RenderType {
        private final CompositeState state;

        CompositeRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, CompositeState state) {
            super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, null, null);
            this.state = state;
        }

        @Override
        public Optional<RenderType> outline() {
            if (state.outline) throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType.outline");
            return Optional.empty();
        }

        @Override
        public boolean isOutline() {
            return false;
        }

        @Override
        public CompositeState horizonState() {
            return state;
        }

        @Override
        public String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderType$CompositeRenderType.toString");
        }
    }
}
