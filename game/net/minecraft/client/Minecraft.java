package net.minecraft.client;

import java.util.function.Function;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.HorizonScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's Minecraft: the client a mod's own screen asks, which is Horizon's (HorizonScreens sets what of it a
 * frame reads: its window, its player). Everything it renders in the world, its models and its resources aren't modelled.
 */
public class Minecraft extends net.minecraft.util.thread.ReentrantBlockableEventLoop implements com.mojang.blaze3d.platform.WindowEventHandler, net.neoforged.neoforge.client.extensions.IMinecraftExtension {
    private static Minecraft instance;

    public final Font font = new Font(null, false);
    public final Gui gui = new Gui(this);
    public final Options options = new Options();
    public final KeyboardHandler keyboardHandler = new KeyboardHandler(this);
    public ClientLevel level = ClientLevel.HORIZON;
    public LocalPlayer player;
    public Screen screen;
    public net.minecraft.client.multiplayer.MultiPlayerGameMode gameMode = new net.minecraft.client.multiplayer.MultiPlayerGameMode(this, null);
    public net.minecraft.client.particle.ParticleEngine particleEngine = new net.minecraft.client.particle.ParticleEngine(ClientLevel.HORIZON, null);
    public net.minecraft.client.renderer.LevelRenderer levelRenderer = net.minecraft.client.renderer.LevelRenderer.HORIZON;

    private com.mojang.blaze3d.platform.Window window = new com.mojang.blaze3d.platform.Window(0, 0);
    private final HorizonTimer timer = new HorizonTimer();
    private final net.minecraft.client.model.geom.EntityModelSet entityModels = new net.minecraft.client.model.geom.EntityModelSet();
    private final net.minecraft.client.resources.model.ModelManager modelManager = new net.minecraft.client.resources.model.ModelManager();

    Minecraft() {
        super("Client");
    }

    public static Minecraft getInstance() {
        if (instance == null) instance = new Minecraft();
        return instance;
    }

    /** Not the game's: the part of a tick of a frame of the world. */
    public void horizonPartial(float partialTick) {
        timer.partialTick = partialTick;
    }

    /** Not the game's: the window and the part of a tick of the frame that begins. */
    public void horizonFrame(int width, int height, float partialTick) {
        if (width != window.getGuiScaledWidth() || height != window.getGuiScaledHeight()) this.window = new com.mojang.blaze3d.platform.Window(width, height);
        timer.partialTick = partialTick;
    }

    public com.mojang.blaze3d.platform.Window getWindow() {
        return window;
    }

    public DeltaTracker getTimer() {
        return timer;
    }

    public final net.minecraft.client.renderer.GameRenderer gameRenderer = new net.minecraft.client.renderer.GameRenderer(null);

    public SoundManager getSoundManager() {
        return SoundManager.HORIZON;
    }

    public Function<ResourceLocation, TextureAtlasSprite> getTextureAtlas(ResourceLocation location) {
        TextureAtlas atlas = new TextureAtlas(location);
        return atlas::getSprite;
    }

    private InputType lastInput = InputType.MOUSE;

    /** What was used last: the mouse, Tab or the arrows (HorizonScreens). */
    public InputType getLastInputType() {
        return lastInput;
    }

    public void setLastInputType(InputType lastInputType) {
        lastInput = lastInputType;
    }

    /** Its own screen closed (null) or changed for another of the mod's (HorizonScreens). */
    public void setScreen(Screen guiScreen) {
        HorizonScreens.set(guiScreen);
    }

    public boolean isPaused() {
        return false;
    }

    public net.minecraft.util.profiling.ProfilerFiller getProfiler() {
        return net.minecraft.util.profiling.HorizonProfiler.INSTANCE;
    }

    public net.minecraft.server.packs.resources.ResourceManager getResourceManager() {
        return net.minecraft.client.resources.model.HorizonAssets.MANAGER;
    }

    /** The mod's colours, and the game's by them. */
    public net.minecraft.client.color.block.BlockColors getBlockColors() {
        return HorizonClient.blockColors();
    }

    public net.minecraft.client.color.item.ItemColors getItemColors() {
        return HorizonClient.itemColors();
    }

    public net.minecraft.client.renderer.entity.ItemRenderer getItemRenderer() {
        return net.minecraft.client.renderer.entity.ItemRenderer.HORIZON;
    }

    public net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher getBlockEntityRenderDispatcher() {
        return net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.HORIZON;
    }

    public net.minecraft.client.renderer.block.BlockRenderDispatcher getBlockRenderer() {
        return net.minecraft.client.renderer.block.BlockRenderDispatcher.HORIZON;
    }

    public net.minecraft.client.model.geom.EntityModelSet getEntityModels() {
        return entityModels;
    }

    public net.minecraft.client.renderer.entity.EntityRenderDispatcher getEntityRenderDispatcher() {
        return net.minecraft.client.renderer.entity.EntityRenderDispatcher.HORIZON;
    }

    public net.minecraft.client.resources.model.ModelManager getModelManager() {
        return modelManager;
    }

    public net.minecraft.client.renderer.texture.TextureManager getTextureManager() {
        return net.minecraft.client.renderer.texture.TextureManager.HORIZON;
    }

    public net.minecraft.client.renderer.RenderBuffers renderBuffers() {
        return net.minecraft.client.renderer.RenderBuffers.HORIZON;
    }

    public static boolean useShaderTransparency() {
        return false;
    }

    /** The mod's Java has one thread: at once. */
    @Override
    public void execute(Runnable task) {
        task.run();
    }

    @Override
    public void close() {}

    /** What it hears its server by: none before it is in a world. */
    public net.minecraft.client.multiplayer.ClientPacketListener getConnection() {
        return player == null ? null : player.connection;
    }
}
