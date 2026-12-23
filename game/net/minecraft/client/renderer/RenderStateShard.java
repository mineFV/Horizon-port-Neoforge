package net.minecraft.client.renderer;

/** The stand-in for the game's RenderStateShard: how the graphics card is set to draw something of the world's: names alone, nothing here draws with them. */
public abstract class RenderStateShard {
    protected static final TextureStateShard BLOCK_SHEET = new TextureStateShard(null, false, false);
    protected static final LightmapStateShard LIGHTMAP = new LightmapStateShard(true);
    protected static final TransparencyStateShard LIGHTNING_TRANSPARENCY = new TransparencyStateShard("lightning_transparency", null, null);
    protected static final CullStateShard NO_CULL = new CullStateShard(false);
    protected static final OverlayStateShard OVERLAY = new OverlayStateShard(true);
    protected static final ShaderStateShard RENDERTYPE_EYES_SHADER = new ShaderStateShard(null);
    protected static final ShaderStateShard RENDERTYPE_LIGHTNING_SHADER = new ShaderStateShard(null);
    protected static final OutputStateShard TRANSLUCENT_TARGET = new OutputStateShard("translucent_target", null, null);
    protected static final TransparencyStateShard TRANSLUCENT_TRANSPARENCY = new TransparencyStateShard("translucent_transparency", null, null);

    protected final String name;

    public RenderStateShard(String name, Runnable setupState, Runnable clearState) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }

    public static class ShaderStateShard extends RenderStateShard {
        public ShaderStateShard(java.util.function.Supplier<ShaderInstance> shader) {
            super("shader", null, null);
        }

        @Override
        public String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderStateShard$ShaderStateShard.toString");
        }
    }

    public static class EmptyTextureStateShard extends RenderStateShard {
        EmptyTextureStateShard() {
            super("texture", null, null);
        }
    }

    public static class TextureStateShard extends EmptyTextureStateShard {
        public TextureStateShard(net.minecraft.resources.ResourceLocation texture, boolean blur, boolean mipmap) {}

        @Override
        public String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderStateShard$TextureStateShard.toString");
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

    static class BooleanStateShard extends RenderStateShard {
        BooleanStateShard(String name, Runnable setupState, Runnable clearState, boolean enabled) {
            super(name, setupState, clearState);
        }

        @Override
        public String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderStateShard$BooleanStateShard.toString");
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
}
