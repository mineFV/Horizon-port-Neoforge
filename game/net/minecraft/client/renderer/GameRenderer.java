package net.minecraft.client.renderer;

/** The stand-in for the game's GameRenderer: the shaders a mod's own drawing names, which Horizon doesn't run. */
public class GameRenderer implements AutoCloseable {
    /** Not the game's constructor. */
    public GameRenderer(Object made) {}

    /** From where the frame that is drawn is seen. */
    public net.minecraft.client.Camera getMainCamera() {
        return net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.HORIZON.camera;
    }

    @Override
    public void close() {}

    public static ShaderInstance getPositionColorShader() {
        return null;
    }

    public static ShaderInstance getPositionTexShader() {
        return null;
    }

    public static ShaderInstance getPositionTexColorShader() {
        return null;
    }

    public static ShaderInstance getParticleShader() {
        return null;
    }
}
