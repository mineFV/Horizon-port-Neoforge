package net.minecraft.client.renderer.texture;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.neoforged.neoforge.client.NamedRenderTypeManager;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.model.obj.ObjLoader;

/** The client probe's files and sprites, for the game's own classes: a file is what the probe says, a sprite a whole atlas of its own. */
public final class HorizonFiles {
    private HorizonFiles() {}

    private static final Map<String, String> FILES = new HashMap<>();
    private static final Map<String, TextureAtlasSprite> SPRITES = new HashMap<>();

    /** Its corners aren't drawn in from its edges, which depends on the atlas it is in. */
    private static final class Whole extends TextureAtlasSprite {
        Whole(ResourceLocation name) {
            super(ResourceLocation.withDefaultNamespace("textures/atlas/blocks.png"), new SpriteContents(name, new FrameSize(16, 16), new NativeImage(16, 16, false), ResourceMetadata.EMPTY), 16, 16, 0, 0);
        }

        @Override
        public float uvShrinkRatio() {
            return 0;
        }
    }

    public static void start() throws Exception {
        ResourceManager manager = (ResourceManager) Proxy.newProxyInstance(HorizonFiles.class.getClassLoader(), new Class<?>[] {ResourceManager.class}, (self, method, args) -> {
            String text = args == null ? null : FILES.get(String.valueOf(args[0]));
            Resource found = text == null ? null : new Resource(null, () -> new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
            return switch (method.getName()) {
                case "getResource" -> Optional.ofNullable(found);
                case "getResourceOrThrow", "open" -> {
                    if (found == null) throw new FileNotFoundException(String.valueOf(args[0]));
                    yield method.getName().equals("open") ? found.open() : found;
                }
                default -> throw new UnsupportedOperationException(method.getName());
            };
        });
        Field f = ObjLoader.class.getDeclaredField("manager");
        f.setAccessible(true);
        f.set(ObjLoader.INSTANCE, manager);
        Map<ResourceLocation, RenderTypeGroup> named = new HashMap<>();
        Method own = NamedRenderTypeManager.class.getDeclaredMethod("preRegisterVanillaRenderTypes", Map.class);
        own.setAccessible(true);
        own.invoke(null, named);
        Field types = NamedRenderTypeManager.class.getDeclaredField("RENDER_TYPES");
        types.setAccessible(true);
        types.set(null, ImmutableMap.copyOf(named));
    }

    /** One of a sound's files. */
    public static net.minecraft.client.resources.sounds.Sound sound(ResourceLocation id, float volume, float pitch, int weight, int distance) {
        return new net.minecraft.client.resources.sounds.Sound(id, net.minecraft.util.valueproviders.ConstantFloat.of(volume), net.minecraft.util.valueproviders.ConstantFloat.of(pitch), weight,
                net.minecraft.client.resources.sounds.Sound.Type.FILE, false, false, distance);
    }

    /** A manager of those sounds alone, made without its constructor, which opens the sound card. */
    public static net.minecraft.client.sounds.SoundManager sounds(Map<ResourceLocation, net.minecraft.client.sounds.WeighedSoundEvents> of) throws Exception {
        Field unsafe = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        unsafe.setAccessible(true);
        net.minecraft.client.sounds.SoundManager made = (net.minecraft.client.sounds.SoundManager) ((sun.misc.Unsafe) unsafe.get(null)).allocateInstance(net.minecraft.client.sounds.SoundManager.class);
        Field registry = net.minecraft.client.sounds.SoundManager.class.getDeclaredField("registry");
        registry.setAccessible(true);
        registry.set(made, of);
        return made;
    }

    public static void put(String id, String text) {
        FILES.put(id, text);
    }

    public static TextureAtlasSprite sprite(Material material) {
        return SPRITES.computeIfAbsent(material.texture().toString(), n -> new Whole(material.texture()));
    }

    public static String name(TextureAtlasSprite sprite) {
        return sprite.contents().name().toString();
    }

    public static String type(RenderType type) {
        return type.toString().replaceAll("^RenderType\\[(\\w+).*", "$1");
    }
}
