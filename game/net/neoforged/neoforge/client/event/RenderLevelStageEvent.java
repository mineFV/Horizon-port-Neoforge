package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.neoforged.bus.api.Event;
import org.joml.Matrix4f;

/** The stand-in for NeoForge's RenderLevelStageEvent: a part of the world was drawn: what a mod draws then. */
public class RenderLevelStageEvent extends Event {
    private final Stage stage;
    private final LevelRenderer levelRenderer;
    private final PoseStack poseStack;
    private final Matrix4f modelViewMatrix;
    private final Matrix4f projectionMatrix;
    private final int renderTick;
    private final DeltaTracker partialTick;
    private final Camera camera;
    private final Frustum frustum;

    public RenderLevelStageEvent(Stage stage, LevelRenderer levelRenderer, PoseStack poseStack, Matrix4f modelViewMatrix, Matrix4f projectionMatrix, int renderTick, DeltaTracker partialTick, Camera camera, Frustum frustum) {
        this.stage = stage;
        this.levelRenderer = levelRenderer;
        this.poseStack = poseStack;
        this.modelViewMatrix = modelViewMatrix;
        this.projectionMatrix = projectionMatrix;
        this.renderTick = renderTick;
        this.partialTick = partialTick;
        this.camera = camera;
        this.frustum = frustum;
    }

    public Stage getStage() {
        return stage;
    }

    public LevelRenderer getLevelRenderer() {
        return levelRenderer;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public Matrix4f getModelViewMatrix() {
        return modelViewMatrix;
    }

    public Matrix4f getProjectionMatrix() {
        return projectionMatrix;
    }

    public int getRenderTick() {
        return renderTick;
    }

    public DeltaTracker getPartialTick() {
        return partialTick;
    }

    public Camera getCamera() {
        return camera;
    }

    public Frustum getFrustum() {
        return frustum;
    }

    /** The stand-in for RenderLevelStageEvent.Stage. */
    public static class Stage {
        public static final Stage AFTER_SKY = new Stage("after_sky");
        public static final Stage AFTER_SOLID_BLOCKS = new Stage("after_solid_blocks");
        public static final Stage AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS = new Stage("after_cutout_mipped_blocks");
        public static final Stage AFTER_CUTOUT_BLOCKS = new Stage("after_cutout_blocks");
        public static final Stage AFTER_ENTITIES = new Stage("after_entities");
        public static final Stage AFTER_BLOCK_ENTITIES = new Stage("after_block_entities");
        public static final Stage AFTER_TRANSLUCENT_BLOCKS = new Stage("after_translucent_blocks");
        public static final Stage AFTER_TRIPWIRE_BLOCKS = new Stage("after_tripwire_blocks");
        public static final Stage AFTER_PARTICLES = new Stage("after_particles");
        public static final Stage AFTER_WEATHER = new Stage("after_weather");
        public static final Stage AFTER_LEVEL = new Stage("after_level");

        private final String name;

        private Stage(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "minecraft:" + name;
        }
    }
}
