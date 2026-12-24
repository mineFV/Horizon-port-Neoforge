package net.neoforged.neoforge.client.event;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's ViewportEvent: the world about to be drawn as the camera sees it. */
public abstract class ViewportEvent extends Event {
    private final GameRenderer renderer;
    private final Camera camera;
    private final double partialTick;

    public ViewportEvent(GameRenderer renderer, Camera camera, double partialTick) {
        this.renderer = renderer;
        this.camera = camera;
        this.partialTick = partialTick;
    }

    public GameRenderer getRenderer() {
        return renderer;
    }

    public Camera getCamera() {
        return camera;
    }

    public double getPartialTick() {
        return partialTick;
    }

    /** The stand-in for ViewportEvent.ComputeFogColor: the fog's colour, each part from 0 to 1. */
    public static class ComputeFogColor extends ViewportEvent {
        private float red;
        private float green;
        private float blue;

        public ComputeFogColor(Camera camera, float partialTicks, float red, float green, float blue) {
            super(null, camera, partialTicks);
            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        public float getRed() {
            return red;
        }

        public void setRed(float red) {
            this.red = red;
        }

        public float getGreen() {
            return green;
        }

        public void setGreen(float green) {
            this.green = green;
        }

        public float getBlue() {
            return blue;
        }

        public void setBlue(float blue) {
            this.blue = blue;
        }
    }

    /** The stand-in for ViewportEvent.RenderFog: from where to where the fog is; what a mod sets holds once it cancels it. */
    public static class RenderFog extends ViewportEvent implements net.neoforged.bus.api.ICancellableEvent {
        private final net.minecraft.client.renderer.FogRenderer.FogMode mode;
        private final net.minecraft.world.level.material.FogType type;
        private float nearPlaneDistance;
        private float farPlaneDistance;
        private com.mojang.blaze3d.shaders.FogShape fogShape;

        public RenderFog(net.minecraft.client.renderer.FogRenderer.FogMode mode, net.minecraft.world.level.material.FogType type, Camera camera, float partialTicks, float nearPlaneDistance, float farPlaneDistance, com.mojang.blaze3d.shaders.FogShape fogShape) {
            super(null, camera, partialTicks);
            this.mode = mode;
            this.type = type;
            this.nearPlaneDistance = nearPlaneDistance;
            this.farPlaneDistance = farPlaneDistance;
            this.fogShape = fogShape;
        }

        public net.minecraft.client.renderer.FogRenderer.FogMode getMode() {
            return mode;
        }

        public net.minecraft.world.level.material.FogType getType() {
            return type;
        }

        public float getNearPlaneDistance() {
            return nearPlaneDistance;
        }

        public void setNearPlaneDistance(float nearPlaneDistance) {
            this.nearPlaneDistance = nearPlaneDistance;
        }

        public float getFarPlaneDistance() {
            return farPlaneDistance;
        }

        public void setFarPlaneDistance(float farPlaneDistance) {
            this.farPlaneDistance = farPlaneDistance;
        }

        public com.mojang.blaze3d.shaders.FogShape getFogShape() {
            return fogShape;
        }

        public void setFogShape(com.mojang.blaze3d.shaders.FogShape fogShape) {
            this.fogShape = fogShape;
        }

        public void scaleFarPlaneDistance(float factor) {
            farPlaneDistance *= factor;
        }

        public void scaleNearPlaneDistance(float factor) {
            nearPlaneDistance *= factor;
        }
    }
}
