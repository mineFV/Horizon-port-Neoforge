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
    private static final RenderType GUI = screen("gui", SMALL_BUFFER_SIZE, COLOR_DEPTH_WRITE);
    private static final RenderType GUI_OVERLAY = screen("gui_overlay", TRANSIENT_BUFFER_SIZE, COLOR_WRITE);
    private static final RenderType GUI_TEXT_HIGHLIGHT = plain("gui_text_highlight", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, false, TRANSLUCENT_TRANSPARENCY, CULL, MAIN_TARGET, NO_LAYERING);
    private static final RenderType GUI_GHOST_RECIPE_OVERLAY = screen("gui_ghost_recipe_overlay", TRANSIENT_BUFFER_SIZE, COLOR_WRITE);
    private static final RenderType LEASH = create("leash", DefaultVertexFormat.POSITION_COLOR_LIGHTMAP, VertexFormat.Mode.TRIANGLE_STRIP, TRANSIENT_BUFFER_SIZE,
            CompositeState.builder().setCullState(NO_CULL).setLightmapState(LIGHTMAP).createCompositeState(false));
    private static final RenderType TEXT_BACKGROUND = create("text_background", DefaultVertexFormat.POSITION_COLOR_LIGHTMAP, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE, false, true,
            CompositeState.builder().setTransparencyState(TRANSLUCENT_TRANSPARENCY).setLightmapState(LIGHTMAP).createCompositeState(false));
    private static final RenderType TEXT_BACKGROUND_SEE_THROUGH = create("text_background_see_through", DefaultVertexFormat.POSITION_COLOR_LIGHTMAP, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE, false, true,
            CompositeState.builder().setTransparencyState(TRANSLUCENT_TRANSPARENCY).setLightmapState(LIGHTMAP).setDepthTestState(NO_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    private static final RenderType LINE_STRIP = plain("line_strip", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINE_STRIP, false, TRANSLUCENT_TRANSPARENCY, NO_CULL, ITEM_ENTITY_TARGET, VIEW_OFFSET_Z_LAYERING);
    private static final RenderType DEBUG_FILLED_BOX = plain("debug_filled_box", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLE_STRIP, true, TRANSLUCENT_TRANSPARENCY, CULL, MAIN_TARGET, VIEW_OFFSET_Z_LAYERING);
    private static final RenderType DEBUG_QUADS = plain("debug_quads", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, true, TRANSLUCENT_TRANSPARENCY, NO_CULL, MAIN_TARGET, NO_LAYERING);
    private static final RenderType DEBUG_SECTION_QUADS = plain("debug_section_quads", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, true, TRANSLUCENT_TRANSPARENCY, CULL, MAIN_TARGET, VIEW_OFFSET_Z_LAYERING);
    private static final RenderType DRAGON_RAYS = create("dragon_rays", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES, TRANSIENT_BUFFER_SIZE,
            CompositeState.builder().setTransparencyState(LIGHTNING_TRANSPARENCY).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    private static final RenderType TRANSLUCENT_MOVING_BLOCK = create("translucent_moving_block", DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, SMALL_BUFFER_SIZE, false, true,
            CompositeState.builder().setLightmapState(LIGHTMAP).setTextureState(BLOCK_SHEET_MIPPED).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setOutputState(ITEM_ENTITY_TARGET).createCompositeState(true));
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

    private static RenderType screen(String name, int size, WriteMaskStateShard writes) {
        return create(name, DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, size, CompositeState.builder().setTransparencyState(TRANSLUCENT_TRANSPARENCY).setWriteMaskState(writes).createCompositeState(false));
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
        return once("eyes " + location, () -> create("eyes", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE, false, true,
                on(location).setTransparencyState(ADDITIVE_TRANSPARENCY).setWriteMaskState(COLOR_WRITE).createCompositeState(false)));
    }

    // ---- those the game keeps for itself, which a mod may name too (each compared whole: probe/client/WaysProbe)

    public static RenderType entityCutoutNoCullZOffset(ResourceLocation location, boolean outline) {
        return entity("entity_cutout_no_cull_z_offset", location, outline, true, false, NO_TRANSPARENCY, NO_CULL, MAIN_TARGET, LIGHTMAP, VIEW_OFFSET_Z_LAYERING, COLOR_DEPTH_WRITE);
    }

    public static RenderType entityCutoutNoCullZOffset(ResourceLocation location) {
        return entityCutoutNoCullZOffset(location, true);
    }

    /** One of a texture's, by its name and it, made once. */
    private static RenderType once(String key, java.util.function.Supplier<RenderType> made) {
        RenderType type = TEXTURED.get(key);
        if (type == null) {
            type = made.get();
            TEXTURED.put(key, type);
        }
        return type;
    }

    private static CompositeState.CompositeStateBuilder on(ResourceLocation texture) {
        return CompositeState.builder().setTextureState(new TextureStateShard(texture, false, false));
    }

    public static RenderType entitySmoothCutout(ResourceLocation location) {
        return once("entity_smooth_cutout " + location, () -> create("entity_smooth_cutout", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE,
                on(location).setCullState(NO_CULL).setLightmapState(LIGHTMAP).createCompositeState(true)));
    }

    public static RenderType entityDecal(ResourceLocation location) {
        return once("entity_decal " + location, () -> create("entity_decal", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE,
                on(location).setDepthTestState(EQUAL_DEPTH_TEST).setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).createCompositeState(false)));
    }

    public static RenderType entityNoOutline(ResourceLocation location) {
        return entity("entity_no_outline", location, false, false, true, TRANSLUCENT_TRANSPARENCY, NO_CULL, MAIN_TARGET, LIGHTMAP, NO_LAYERING, COLOR_WRITE);
    }

    public static RenderType entityShadow(ResourceLocation location) {
        return entity("entity_shadow", location, false, false, false, TRANSLUCENT_TRANSPARENCY, CULL, MAIN_TARGET, LIGHTMAP, VIEW_OFFSET_Z_LAYERING, COLOR_WRITE);
    }

    public static RenderType createArmorDecalCutoutNoCull(ResourceLocation id) {
        return create("armor_decal_cutout_no_cull", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE, true, false,
                on(id).setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).setLayeringState(VIEW_OFFSET_Z_LAYERING).setDepthTestState(EQUAL_DEPTH_TEST).createCompositeState(true));
    }

    public static RenderType breezeEyes(ResourceLocation location) {
        return entity("entity_translucent_emissive", location, false, true, true, TRANSLUCENT_TRANSPARENCY, NO_CULL, MAIN_TARGET, NO_LIGHTMAP, NO_LAYERING, COLOR_WRITE);
    }

    public static RenderType breezeWind(ResourceLocation location, float u, float v) {
        return create("breeze_wind", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE, false, true,
                on(location).setTexturingState(new OffsetTexturingStateShard(u, v)).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL).setLightmapState(LIGHTMAP).createCompositeState(false));
    }

    public static RenderType energySwirl(ResourceLocation location, float u, float v) {
        return create("energy_swirl", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE, false, true,
                on(location).setTexturingState(new OffsetTexturingStateShard(u, v)).setTransparencyState(ADDITIVE_TRANSPARENCY).setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY)
                        .createCompositeState(false));
    }

    public static RenderType beaconBeam(ResourceLocation location, boolean colorFlag) {
        return once("beacon_beam " + colorFlag + " " + location, () -> create("beacon_beam", DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE, false, true,
                on(location).setTransparencyState(colorFlag ? TRANSLUCENT_TRANSPARENCY : NO_TRANSPARENCY).setWriteMaskState(colorFlag ? COLOR_WRITE : COLOR_DEPTH_WRITE).createCompositeState(false)));
    }

    /** A font's: over all, or a hair before what it is on. */
    private static RenderType letters(String name, ResourceLocation location, boolean through, boolean before) {
        return once(name + " " + location, () -> {
            // The one that is seen through walls has the same name whether it is of an intensity or not, as NeoForge names it.
            String named = name.equals("text_intensity_see_through") ? "neoforge_text_see_through" : "neoforge_" + name;
            CompositeState.CompositeStateBuilder made = on(location).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setLightmapState(LIGHTMAP);
            if (through) made.setDepthTestState(NO_DEPTH_TEST).setWriteMaskState(COLOR_WRITE);
            if (before) made.setLayeringState(POLYGON_OFFSET_LAYERING);
            return create(named, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS, 256, false, true, made.createCompositeState(false));
        });
    }

    public static RenderType text(ResourceLocation location) {
        return letters("text", location, false, false);
    }

    public static RenderType textIntensity(ResourceLocation id) {
        return letters("text_intensity", id, false, false);
    }

    public static RenderType textPolygonOffset(ResourceLocation id) {
        return letters("text_polygon_offset", id, false, true);
    }

    public static RenderType textIntensityPolygonOffset(ResourceLocation id) {
        return letters("text_intensity_polygon_offset", id, false, true);
    }

    public static RenderType textSeeThrough(ResourceLocation location) {
        return letters("text_see_through", location, true, false);
    }

    public static RenderType textIntensitySeeThrough(ResourceLocation id) {
        return letters("text_intensity_see_through", id, true, false);
    }

    public static RenderType textBackground() {
        return TEXT_BACKGROUND;
    }

    public static RenderType textBackgroundSeeThrough() {
        return TEXT_BACKGROUND_SEE_THROUGH;
    }

    public static RenderType leash() {
        return LEASH;
    }

    public static RenderType lineStrip() {
        return LINE_STRIP;
    }

    public static RenderType debugFilledBox() {
        return DEBUG_FILLED_BOX;
    }

    public static RenderType debugQuads() {
        return DEBUG_QUADS;
    }

    public static RenderType debugSectionQuads() {
        return DEBUG_SECTION_QUADS;
    }

    public static RenderType dragonRays() {
        return DRAGON_RAYS;
    }

    public static RenderType translucentMovingBlock() {
        return TRANSLUCENT_MOVING_BLOCK;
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
        final TexturingStateShard texturingState;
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
            this.texturingState = b.texturingState;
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

        /** Not the game's: how far its picture is moved, across and down. */
        float[] horizonMoved() {
            return texturingState instanceof OffsetTexturingStateShard moved ? new float[] {moved.u, moved.v} : new float[2];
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
            private TexturingStateShard texturingState = DEFAULT_TEXTURING;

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

            public CompositeStateBuilder setTexturingState(TexturingStateShard texturingState) {
                this.texturingState = texturingState;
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
