package net.minecraft.client;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The stand-in for the game's Camera: where the frame that is drawn is seen from, as Horizon says it (Hooks::camera_pose). */
public class Camera {
    private static final Vector3f FORWARDS = new Vector3f(0.0F, 0.0F, -1.0F);
    private static final Vector3f UP = new Vector3f(0.0F, 1.0F, 0.0F);
    private static final Vector3f LEFT = new Vector3f(-1.0F, 0.0F, 0.0F);

    private Vec3 position = Vec3.ZERO;
    private final Vector3f forwards = new Vector3f(FORWARDS);
    private final Vector3f up = new Vector3f(UP);
    private final Vector3f left = new Vector3f(LEFT);
    private float xRot;
    private float yRot;
    private float roll;
    private final Quaternionf rotation = new Quaternionf(0.0F, 0.0F, 0.0F, 1.0F);
    private float partialTickTime;

    public Camera() {}

    protected void setRotation(float yRot, float xRot) {
        setRotation(yRot, xRot, roll);
    }

    protected void setRotation(float yRot, float xRot, float roll) {
        this.xRot = xRot;
        this.yRot = yRot;
        this.roll = roll;
        rotation.identity().rotateYXZ((float) Math.PI - yRot * (float) (Math.PI / 180.0), -xRot * (float) (Math.PI / 180.0), -roll * (float) (Math.PI / 180.0));
        FORWARDS.rotate(rotation, forwards);
        UP.rotate(rotation, up);
        LEFT.rotate(rotation, left);
    }

    protected void setPosition(double x, double y, double z) {
        setPosition(new Vec3(x, y, z));
    }

    protected void setPosition(Vec3 position) {
        this.position = position;
    }

    /** Not the game's: the frame that begins is seen from there. */
    public void horizonFrame(double x, double y, double z, float yRot, float xRot, float partialTick) {
        setPosition(x, y, z);
        setRotation(yRot, xRot, 0.0F);
        partialTickTime = partialTick;
    }

    public Vec3 getPosition() {
        return position;
    }

    public net.minecraft.core.BlockPos getBlockPosition() {
        return net.minecraft.core.BlockPos.containing(position.x, position.y, position.z);
    }

    public float getXRot() {
        return xRot;
    }

    public float getYRot() {
        return yRot;
    }

    public float getRoll() {
        return roll;
    }

    public Quaternionf rotation() {
        return rotation;
    }

    /** The player: a view through another's eyes isn't modelled. */
    public net.minecraft.world.entity.Entity getEntity() {
        return Minecraft.getInstance().player;
    }

    /** Whether the player is seen from outside. */
    public boolean isDetached() {
        return Minecraft.getInstance().options.getCameraType() != CameraType.FIRST_PERSON;
    }

    public final Vector3f getLookVector() {
        return forwards;
    }

    public final Vector3f getUpVector() {
        return up;
    }

    public final Vector3f getLeftVector() {
        return left;
    }

    public float getPartialTickTime() {
        return partialTickTime;
    }
}
