package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The stand-in for the game's SingleQuadParticle: a particle drawn as one square facing the eye. */
public abstract class SingleQuadParticle extends Particle {
    protected float quadSize;

    protected SingleQuadParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        this.quadSize = 0.1F * (random.nextFloat() * 0.5F + 0.5F) * 2.0F;
    }

    protected SingleQuadParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.quadSize = 0.1F * (random.nextFloat() * 0.5F + 0.5F) * 2.0F;
    }

    public FacingCameraMode getFacingCameraMode() {
        return FacingCameraMode.LOOKAT_XYZ;
    }

    @Override
    public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
        Quaternionf turn = new Quaternionf();
        getFacingCameraMode().setRotation(turn, renderInfo, partialTicks);
        if (roll != 0.0F) turn.rotateZ(Mth.lerp(partialTicks, oRoll, roll));
        renderRotatedQuad(buffer, renderInfo, turn, partialTicks);
    }

    protected void renderRotatedQuad(VertexConsumer buffer, Camera camera, Quaternionf quaternion, float partialTicks) {
        Vec3 eye = camera.getPosition();
        renderRotatedQuad(buffer, quaternion, (float) (Mth.lerp((double) partialTicks, xo, x) - eye.x()), (float) (Mth.lerp((double) partialTicks, yo, y) - eye.y()),
                (float) (Mth.lerp((double) partialTicks, zo, z) - eye.z()), partialTicks);
    }

    protected void renderRotatedQuad(VertexConsumer buffer, Quaternionf quaternion, float x, float y, float z, float partialTicks) {
        float size = getQuadSize(partialTicks), u0 = getU0(), u1 = getU1(), v0 = getV0(), v1 = getV1();
        int light = getLightColor(partialTicks);
        corner(buffer, quaternion, x, y, z, 1.0F, -1.0F, size, u1, v1, light);
        corner(buffer, quaternion, x, y, z, 1.0F, 1.0F, size, u1, v0, light);
        corner(buffer, quaternion, x, y, z, -1.0F, 1.0F, size, u0, v0, light);
        corner(buffer, quaternion, x, y, z, -1.0F, -1.0F, size, u0, v1, light);
    }

    private void corner(VertexConsumer buffer, Quaternionf quaternion, float x, float y, float z, float xOffset, float yOffset, float quadSize, float u, float v, int packedLight) {
        Vector3f at = new Vector3f(xOffset, yOffset, 0.0F).rotate(quaternion).mul(quadSize).add(x, y, z);
        buffer.addVertex(at.x(), at.y(), at.z()).setUv(u, v).setColor(rCol, gCol, bCol, alpha).setLight(packedLight);
    }

    @Override
    public AABB getRenderBoundingBox(float partialTicks) {
        float size = getQuadSize(partialTicks);
        return new AABB(x - (double) size, y - (double) size, z - (double) size, x + (double) size, y + (double) size, z + (double) size);
    }

    public float getQuadSize(float scaleFactor) {
        return quadSize;
    }

    @Override
    public Particle scale(float scale) {
        quadSize *= scale;
        return super.scale(scale);
    }

    protected abstract float getU0();

    protected abstract float getU1();

    protected abstract float getV0();

    protected abstract float getV1();

    /** The stand-in for SingleQuadParticle.FacingCameraMode: how it is turned to the eye. */
    public interface FacingCameraMode {
        FacingCameraMode LOOKAT_XYZ = (quaternion, camera, partialTick) -> quaternion.set(camera.rotation());
        FacingCameraMode LOOKAT_Y = (quaternion, camera, partialTick) -> quaternion.set(0.0F, camera.rotation().y, 0.0F, camera.rotation().w);

        void setRotation(Quaternionf quaternion, Camera camera, float partialTick);
    }
}
