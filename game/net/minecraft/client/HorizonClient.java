package net.minecraft.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

/**
 * Not the game's: the mod's client side, asked once what it draws the world with and what it adds to the client (the events NeoForge sends
 * a mod as its client starts), its models baked and its renderers made, for Horizon to draw with (HorizonPainter).
 */
public final class HorizonClient {
    private HorizonClient() {}

    /** Something a mod draws over the world: over or under which of the game's (null: all of them). */
    public record Layer(ResourceLocation id, ResourceLocation other, boolean above, LayeredDraw.Layer layer) {}

    public static final Map<EntityType<?>, EntityRendererProvider<?>> ENTITY_RENDERERS = new LinkedHashMap<>();
    public static final Map<BlockEntityType<?>, BlockEntityRendererProvider<?>> BLOCK_ENTITY_RENDERERS = new LinkedHashMap<>();
    public static final List<KeyMapping> KEYS = new ArrayList<>();
    public static final List<Layer> LAYERS = new ArrayList<>();
    public static final Map<Item, List<IItemDecorator>> DECORATORS = new HashMap<>();
    private static final BlockColors BLOCK_COLORS = new BlockColors();
    private static final ItemColors ITEM_COLORS = new ItemColors();
    private static final List<PreparableReloadListener> LISTENERS = new ArrayList<>();
    private static boolean loaded, looked, shaped, named, layered;
    /** A screen of Horizon's is open, though the mod's Java has none (HorizonBridge.itemTooltipOver). */
    public static boolean over;
    /** The client's ticks, as LevelRenderer.getTicks counts them. */
    private static int ticks;

    /** An item's tint, as the mod gives it; none: white. */
    public static int itemColor(ItemStack stack, int tintIndex) {
        ItemColor color = ITEM_COLORS.horizonColor(stack.getItem());
        return color == null ? -1 : color.getColor(stack, tintIndex);
    }

    public static int ticks() {
        return ticks;
    }

    /** A tick of the client's near a block entity's block: what its block does by chance on a client (Block.animateTick: the smoke of a machine that runs). */
    public static void animate(net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        net.minecraft.core.BlockPos at = blockEntity.getBlockPos(), player = client.player.blockPosition();
        net.minecraft.world.level.block.state.BlockState state = blockEntity.getBlockState();
        for (int n = net.minecraft.client.particle.HorizonParticles.animated(at.getX() - player.getX(), at.getY() - player.getY(), at.getZ() - player.getZ(), client.level.getRandom()); n > 0; n--) {
            state.getBlock().animateTick(state, client.level, at, client.level.getRandom());
        }
    }

    /** Whose client it is, of its server's player: null when the mod's Java doesn't know them yet. */
    public static void player(net.minecraft.server.level.HorizonPlayer player) {
        Minecraft client = Minecraft.getInstance();
        if (player == null) client.player = null;
        else if (client.player == null || client.player.horizonServers() != player) client.player = new net.minecraft.client.player.LocalPlayer(player);
    }

    /** Settings of the mod's client's that Horizon's side draws by ("NAME": whether it is on), told when they change: the mod's glue names them. */
    private static final Map<String, java.util.function.BooleanSupplier> SETTINGS = new LinkedHashMap<>();
    private static final Map<String, Boolean> TOLD = new HashMap<>();

    public static void setting(String name, java.util.function.BooleanSupplier on) {
        SETTINGS.put(name, on);
    }

    private static void settings() {
        for (Map.Entry<String, java.util.function.BooleanSupplier> e : SETTINGS.entrySet()) {
            boolean on = e.getValue().getAsBoolean();
            if (TOLD.get(e.getKey()) == null || TOLD.get(e.getKey()) != on) {
                if (net.minecraft.world.level.HorizonAsk.ask(e.getKey() + " " + on) != null) TOLD.put(e.getKey(), on);
            }
        }
    }

    /** The client went on by so many ticks: what moves by itself does. */
    public static void tick(int by) {
        if (net.neoforged.fml.ModList.get().horizonOwn() != null) net.minecraft.locale.HorizonLanguage.client(net.neoforged.fml.ModList.get().horizonOwn().getModId());
        settings();
        if (by > 0) net.minecraft.client.particle.HorizonParticles.come();
        for (int i = 0; i < Math.min(by, 20); i++) {
            ticks++;
            Minecraft.getInstance().particleEngine.tick();
            Minecraft.getInstance().getSoundManager().tick(false);
            places();
            net.minecraft.world.entity.HorizonCopies.tick();
            // While a screen of the mod's is open its frames count them.
            if (Minecraft.getInstance().screen == null) Minecraft.getInstance().gui.horizonTick();
        }
    }

    /** Where one of the mod's entities that is its Java's alone (HorizonEntities.alone) was at the client's last tick but one, and is since the last; how many ticks it had lived then. */
    private record Place(net.minecraft.world.phys.Vec3 before, net.minecraft.world.phys.Vec3 now, int lived) {}

    private static Map<net.minecraft.world.entity.Entity, Place> places = new LinkedHashMap<>();

    /** A tick of the client's: where each of them is now. */
    private static void places() {
        List<net.minecraft.world.entity.Entity> there = net.minecraft.world.entity.HorizonEntities.alone(Minecraft.getInstance().level);
        if (there.isEmpty() && places.isEmpty()) return;
        Map<net.minecraft.world.entity.Entity, Place> next = new LinkedHashMap<>();
        for (net.minecraft.world.entity.Entity entity : there) {
            Place was = places.get(entity);
            net.minecraft.world.phys.Vec3 now = entity.position();
            next.put(entity, new Place(was == null ? now : was.now(), now, entity.tickCount));
        }
        places = next;
    }

    /** Each of them drawn by its renderer, between its last two places, from the eye: Horizon draws none of them. */
    private static void entities(net.minecraft.client.Camera camera, float partialTick) {
        net.minecraft.world.phys.Vec3 eye = camera.getPosition();
        for (Map.Entry<net.minecraft.world.entity.Entity, Place> e : places.entrySet()) {
            net.minecraft.world.entity.Entity entity = e.getKey();
            if (entity.isRemoved() || !EntityRenderDispatcher.HORIZON.horizonRenderers().containsKey(entity.getType())) continue;
            Place place = e.getValue();
            int lived = entity.tickCount;
            // Its client counts its ticks as they come there.
            entity.tickCount = place.lived();
            try {
                EntityRenderDispatcher.HORIZON.horizonRender(entity, place.before().lerp(place.now(), partialTick).subtract(eye), eye, partialTick,
                        net.minecraft.client.renderer.LevelRenderer.getLightColor(Minecraft.getInstance().level, net.minecraft.core.BlockPos.containing(entity.getEyePosition())));
            } catch (UnsupportedOperationException | LinkageError ex) {
                String reason = EntityType.getKey(entity.getType()) + " isn't drawn: " + net.minecraft.HorizonRefused.why(ex);
                if (UNDRAWN.add(reason)) com.mojang.logging.LogUtils.getLogger().warn(reason);
            } finally {
                entity.tickCount = lived;
            }
        }
    }

    private static final Set<String> UNDRAWN = new java.util.HashSet<>();

    private static boolean coloured;

    static BlockColors blockColors() {
        return BLOCK_COLORS;
    }

    static ItemColors itemColors() {
        return ITEM_COLORS;
    }

    /** The colours the mod gives its blocks (RegisterColorHandlersEvent.Block), asked once: as it is first drawn, or before, as one of its block entities is saved. */
    public static void colours(Consumer<Event> post) {
        if (coloured) return;
        coloured = true;
        post.accept(new RegisterColorHandlersEvent.Block(BLOCK_COLORS));
    }

    /** What the mod's colours are where a block entity stands, by the faces' tint index, the first four; null when it gives its block none, or none there. */
    public static int[] tints(net.minecraft.world.level.block.entity.BlockEntity entity) {
        net.minecraft.world.level.block.state.BlockState state = entity.getBlockState();
        net.minecraft.client.color.block.BlockColor color = BLOCK_COLORS.horizonColor(state.getBlock());
        if (color == null || entity.getLevel() == null) return null;
        int[] tints = new int[4];
        boolean any = false;
        for (int i = 0; i < tints.length; i++) {
            tints[i] = color.getColor(state, entity.getLevel(), entity.getBlockPos(), i);
            any |= tints[i] != -1;
        }
        return any ? tints : null;
    }

    /** How its fluids and its sprites look, asked once, by its screens or by its renderers, whichever come first. */
    public static void looks(Consumer<Event> post) {
        if (looked) return;
        looked = true;
        shapes(post);
        // The blocks' atlas, as once it is stitched.
        post.accept(new net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent(new net.minecraft.client.renderer.texture.TextureAtlas(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS)));
    }

    /** What its renderers are made of without any file of Horizon's: how its items, its blocks and its fluids are drawn, the shapes of its entities' models. Asked once. */
    static void shapes(Consumer<Event> post) {
        if (shaped) return;
        shaped = true;
        post.accept(new net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent());
        post.accept(new EntityRenderersEvent.RegisterLayerDefinitions());
    }

    /** The parts of a frame of the world, in the order NeoForge says each is drawn (its RenderLevelStageEvent.Stage's own). */
    private static final net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage[] STAGES = {
        net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_SKY, net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS,
        net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS, net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS,
        net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_ENTITIES, net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES,
        net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS, net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS,
        net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_PARTICLES, net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_WEATHER,
        net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL};

    /**
     * What the mod draws by itself at each part of a frame, once its block entities and its entities are drawn: its particles, and what its
     * listeners draw (`post` sends each event to them), all from the eye. The matrices of the view and what is in it aren't modelled.
     */
    public static void stages(float partialTick, Consumer<Event> post) {
        Minecraft client = Minecraft.getInstance();
        net.minecraft.client.Camera camera = BlockEntityRenderDispatcher.HORIZON.camera;
        fog(client, camera, partialTick);
        for (net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage stage : STAGES) {
            if (stage == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_ENTITIES) entities(camera, partialTick);
            if (stage == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_PARTICLES) client.particleEngine.horizonRender(camera, partialTick);
            post.accept(new net.neoforged.neoforge.client.event.RenderLevelStageEvent(stage, client.levelRenderer, new com.mojang.blaze3d.vertex.PoseStack(), null, null, ticks, client.getTimer(), camera, null));
            net.minecraft.client.renderer.HorizonPainter.CLIENT.endBatch();
            if (stage == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) highlight(camera, post);
        }
    }

    /** The eye in a fluid of the mod's: its fog is as the mod has it ("fog": its colour, where it begins and ends, their bits; "-": as Horizon has it). */
    private static void fog(Minecraft client, Camera camera, float partialTick) {
        net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(camera.getPosition());
        net.minecraft.world.level.material.FluidState fluid = client.level.getFluidState(at);
        String said = "-";
        if (!fluid.isEmpty() && !BuiltInRegistries.FLUID.getKey(fluid.getType()).getNamespace().equals("minecraft") && camera.getPosition().y < at.getY() + fluid.getHeight(client.level, at)) {
            net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions looks = net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions.of(fluid);
            // Horizon says how far a client sees to nobody: as far as 1.21.1 lets it be by default.
            float far = 192.0F;
            org.joml.Vector3f color = looks.modifyFogColor(camera, partialTick, client.level, 12, 0.0F, new org.joml.Vector3f(1.0F, 1.0F, 1.0F));
            com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(-8.0F);
            com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(96.0F);
            looks.modifyFogRender(camera, net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN, far, partialTick, -8.0F, 96.0F, com.mojang.blaze3d.shaders.FogShape.SPHERE);
            said = Float.floatToIntBits(color.x) + " " + Float.floatToIntBits(color.y) + " " + Float.floatToIntBits(color.z) + " "
                    + Float.floatToIntBits(com.mojang.blaze3d.systems.RenderSystem.getShaderFogStart()) + " " + Float.floatToIntBits(com.mojang.blaze3d.systems.RenderSystem.getShaderFogEnd());
        }
        if (!said.equals(fogged)) net.minecraft.world.level.HorizonAsk.ask("fog " + said);
        fogged = said;
    }

    /** What Horizon was last told of the fog. */
    private static String fogged = "-";

    /** The block the player looks at ("crosshair") is about to be outlined: what the mod draws then, and nothing of Horizon's when it says so (its event cancelled: "nohighlight"). */
    private static void highlight(Camera camera, Consumer<Event> post) {
        String said = net.minecraft.world.level.HorizonAsk.ask("crosshair");
        if (said == null || said.equals("-")) return;
        String[] w = said.split(" ");
        net.minecraft.world.phys.BlockHitResult hit = new net.minecraft.world.phys.BlockHitResult(
                new net.minecraft.world.phys.Vec3(Double.longBitsToDouble(Long.parseLong(w[5])), Double.longBitsToDouble(Long.parseLong(w[6])), Double.longBitsToDouble(Long.parseLong(w[7]))),
                net.minecraft.core.Direction.byName(w[3]), new net.minecraft.core.BlockPos(Integer.parseInt(w[0]), Integer.parseInt(w[1]), Integer.parseInt(w[2])), w[4].equals("true"));
        Minecraft client = Minecraft.getInstance();
        net.neoforged.neoforge.client.event.RenderHighlightEvent.Block event = new net.neoforged.neoforge.client.event.RenderHighlightEvent.Block(client.levelRenderer, camera, hit, client.getTimer(),
                new com.mojang.blaze3d.vertex.PoseStack(), client.renderBuffers().bufferSource());
        post.accept(event);
        net.minecraft.client.renderer.HorizonPainter.CLIENT.endBatch();
        if (event.isCanceled()) net.minecraft.world.level.HorizonAsk.ask("nohighlight");
    }

    /** The mod's keys, asked once, before its other things: Horizon lists them in its controls as it starts. */
    private static void named(Consumer<Event> post) {
        if (named) return;
        named = true;
        post.accept(new RegisterKeyMappingsEvent(Minecraft.getInstance().options));
    }

    /** Each key the mod names, a line each: its name's translation key, its key's number (a mouse's button: 1000 and on), what is held with it (1 shift, 2 control, 4 alt), when it does something (0 always, 1 in the world, 2 over a screen), its category's translation key. */
    public static String keys(Consumer<Event> post) {
        named(post);
        StringBuilder out = new StringBuilder();
        for (KeyMapping k : KEYS) {
            InputConstants.Key key = k.getKey();
            int held = switch (k.getKeyModifier()) {
                case SHIFT -> 1;
                case CONTROL -> 2;
                case ALT -> 4;
                default -> 0;
            };
            Object when = k.getKeyConflictContext();
            out.append(k.getName()).append('\t').append(key.getType() == InputConstants.Type.MOUSE ? 1000 + key.getValue() : key.getValue()).append('\t').append(held).append('\t')
                    .append(when == net.neoforged.neoforge.client.settings.KeyConflictContext.IN_GAME ? 1 : when == net.neoforged.neoforge.client.settings.KeyConflictContext.GUI ? 2 : 0).append('\t').append(k.getCategory()).append('\n');
        }
        return out.toString();
    }

    /** What became of the mod's keys, a line each, the key by its place among them: "bound N KEY HELD", the player's choice; "down N", "up N": as the game tells each of them (KeyMapping.setDown). */
    public static void keysNow(String text) {
        for (String line : text.split("\n")) {
            String[] w = line.split(" ");
            if (w.length < 2) continue;
            KeyMapping k = KEYS.get(Integer.parseInt(w[1]));
            if (w[0].equals("bound")) {
                int number = Integer.parseInt(w[2]), held = Integer.parseInt(w[3]);
                net.neoforged.neoforge.client.settings.KeyModifier with = (held & 1) != 0 ? net.neoforged.neoforge.client.settings.KeyModifier.SHIFT : (held & 2) != 0 ? net.neoforged.neoforge.client.settings.KeyModifier.CONTROL
                        : (held & 4) != 0 ? net.neoforged.neoforge.client.settings.KeyModifier.ALT : net.neoforged.neoforge.client.settings.KeyModifier.NONE;
                k.horizonBound(with, number >= 1000 ? InputConstants.Type.MOUSE.getOrCreate(number - 1000) : InputConstants.Type.KEYSYM.getOrCreate(number));
            } else {
                said("the key " + k.getName(), () -> {
                    boolean down = w[0].equals("down");
                    if (down && !k.isDown) k.horizonStruck();
                    k.setDown(down);
                });
            }
        }
    }

    /** What the mod draws over the world, asked once, before its other things: Horizon has its place for each as it starts. */
    private static void layered(Consumer<Event> post) {
        if (layered) return;
        layered = true;
        post.accept(new RegisterGuiLayersEvent(LAYERS));
    }

    /** Each thing the mod draws over the world, a line each: its name, whether it is over or under another, and which of the game's or of its own (none: over or under them all). */
    public static String layers(Consumer<Event> post) {
        layered(post);
        StringBuilder out = new StringBuilder();
        for (Layer one : LAYERS) out.append(one.id()).append('\t').append(one.above() ? "above" : "below").append('\t').append(one.other() == null ? "" : one.other()).append('\n');
        return out.toString();
    }

    /**
     * All it draws over the world now, each thing after its name (HorizonDrawing.LAYER): the window that large; how high what is drawn over the hotbar's left and right halves
     * comes, in its pixels from the bottom; for how many ticks more the line over the hotbar is shown.
     */
    public static void hud(int width, int height, float partialTick, int left, int right, int message) {
        Minecraft client = Minecraft.getInstance();
        client.horizonFrame(width, height, partialTick);
        client.gui.leftHeight = left;
        client.gui.rightHeight = right;
        client.gui.overlayMessageTime = message;
        for (Layer one : LAYERS) {
            net.minecraft.client.gui.HorizonDrawing.layer(one.id().toString());
            net.minecraft.client.gui.GuiGraphics graphics = new net.minecraft.client.gui.GuiGraphics(client, new net.minecraft.client.renderer.MultiBufferSource.BufferSource());
            said(one.id().toString(), () -> one.layer().render(graphics, client.getTimer()));
            graphics.flush();
        }
    }

    /** The items over whose icon the mod draws something of its own (RegisterItemDecorationsEvent), by their ids, commas between. */
    public static String decorated() {
        StringBuilder ids = new StringBuilder();
        for (Item item : DECORATORS.keySet()) ids.append(ids.length() == 0 ? "" : ",").append(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item));
        return ids.toString();
    }

    /** What it draws over a stack's icon, from its corner: written down (HorizonDrawing). */
    public static void decorate(ItemStack stack) {
        List<IItemDecorator> all = DECORATORS.get(stack.getItem());
        if (all == null) return;
        Minecraft client = Minecraft.getInstance();
        net.minecraft.client.gui.GuiGraphics graphics = new net.minecraft.client.gui.GuiGraphics(client, new net.minecraft.client.renderer.MultiBufferSource.BufferSource());
        for (IItemDecorator one : all) said("what is drawn over " + stack.getItem(), () -> one.render(graphics, client.font, stack, 0, 0));
        graphics.flush();
    }

    /** What the mod's client side registers, asked once: `post` sends each event to its listeners, a refusal said and passed by. */
    public static void load(Consumer<Event> post) {
        if (loaded) return;
        loaded = true;
        Minecraft client = Minecraft.getInstance();
        looks(post);
        post.accept(new RegisterClientReloadListenersEvent(LISTENERS));
        post.accept(new EntityRenderersEvent.RegisterRenderers());
        colours(post);
        post.accept(new RegisterColorHandlersEvent.Item(ITEM_COLORS, BLOCK_COLORS));
        post.accept(new RegisterParticleProvidersEvent(client.particleEngine));
        named(post);
        layered(post);
        post.accept(new RegisterItemDecorationsEvent(DECORATORS));
        post.accept(new RegisterShadersEvent(net.minecraft.client.resources.model.HorizonAssets.MANAGER));
        post.accept(new ModelEvent.RegisterGeometryLoaders());
        reload(post);
    }

    /** The client's files read, as the game does once it starts and each time they are read again. */
    private static void reload(Consumer<Event> post) {
        ModelManager models = Minecraft.getInstance().getModelManager();
        Set<ModelResourceLocation> wanted = new LinkedHashSet<>();
        post.accept(new ModelEvent.RegisterAdditional(wanted));
        for (ModelResourceLocation model : wanted) models.getModelBakery().horizonTop(model);
        Map<ModelResourceLocation, BakedModel> baked = models.horizonBake();
        post.accept(new ModelEvent.ModifyBakingResult(baked, net.minecraft.client.resources.model.Material::sprite, models.getModelBakery()));
        post.accept(new ModelEvent.BakingCompleted(models, java.util.Collections.unmodifiableMap(baked), models.getModelBakery()));
        for (PreparableReloadListener listener : LISTENERS) {
            if (!(listener instanceof ResourceManagerReloadListener simple)) continue;
            said(listener.getName(), () -> simple.onResourceManagerReload(net.minecraft.client.resources.model.HorizonAssets.MANAGER));
        }
        BlockEntityRendererProvider.Context context = new BlockEntityRendererProvider.Context(BlockEntityRenderDispatcher.HORIZON, null, net.minecraft.client.renderer.entity.ItemRenderer.HORIZON,
                EntityRenderDispatcher.HORIZON, Minecraft.getInstance().getEntityModels(), Minecraft.getInstance().font);
        Map<BlockEntityType<?>, BlockEntityRenderer<?>> renderers = BlockEntityRenderDispatcher.HORIZON.horizonRenderers();
        renderers.clear();
        for (Map.Entry<BlockEntityType<?>, BlockEntityRendererProvider<?>> e : BLOCK_ENTITY_RENDERERS.entrySet()) {
            said("the renderer of " + BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(e.getKey()), () -> renderers.put(e.getKey(), e.getValue().create(context)));
        }
        Map<EntityType<?>, EntityRenderer<?>> entities = EntityRenderDispatcher.HORIZON.horizonRenderers();
        entities.clear();
        for (Map.Entry<EntityType<?>, EntityRendererProvider<?>> e : ENTITY_RENDERERS.entrySet()) {
            said("the renderer of " + EntityType.getKey(e.getKey()), () -> entities.put(e.getKey(), e.getValue().create(new EntityRendererProvider.Context())));
        }
        said("what it draws over a player", () -> HorizonWorn.load(new EntityRendererProvider.Context(), post));
    }

    /** One thing of the client's that may stop: said, and the rest goes on. */
    private static void said(String what, Runnable run) {
        try {
            run.run();
        } catch (UnsupportedOperationException | LinkageError e) {
            com.mojang.logging.LogUtils.getLogger().warn(what + " stopped: " + net.minecraft.HorizonRefused.why(e));
        }
    }

    /** The block entity types the mod draws, a line each: the id, how many blocks away it is still drawn. */
    public static String drawn() {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<BlockEntityType<?>, BlockEntityRenderer<?>> e : BlockEntityRenderDispatcher.HORIZON.horizonRenderers().entrySet()) {
            out.append(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(e.getKey())).append(' ').append(e.getValue().getViewDistance()).append('\n');
        }
        return out.toString();
    }
}
