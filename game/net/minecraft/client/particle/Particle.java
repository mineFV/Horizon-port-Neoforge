package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The stand-in for the game's Particle: something small that lives a moment, moved each tick. After Horizon's particles.rs (MIT), which
 * does what the game's do to the bit; what it is drawn with is its own class's.
 */
public abstract class Particle {
    private static final AABB INITIAL_AABB = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    private static final double MAXIMUM_COLLISION_VELOCITY_SQUARED = 10000.0;

    protected final ClientLevel level;
    protected double xo;
    protected double yo;
    protected double zo;
    protected double x;
    protected double y;
    protected double z;
    protected double xd;
    protected double yd;
    protected double zd;
    private AABB bb = INITIAL_AABB;
    protected boolean onGround;
    protected boolean hasPhysics = true;
    private boolean stoppedByCollision;
    protected boolean removed;
    protected float bbWidth = 0.6F;
    protected float bbHeight = 1.8F;
    protected final RandomSource random = RandomSource.create();
    protected int age;
    protected int lifetime;
    protected float gravity;
    protected float rCol = 1.0F;
    protected float gCol = 1.0F;
    protected float bCol = 1.0F;
    protected float alpha = 1.0F;
    protected float roll;
    protected float oRoll;
    protected float friction = 0.98F;
    protected boolean speedUpWhenYMotionIsBlocked;

    protected Particle(ClientLevel level, double x, double y, double z) {
        this.level = level;
        setSize(0.2F, 0.2F);
        setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.lifetime = (int) (4.0F / (random.nextFloat() * 0.9F + 0.1F));
    }

    public Particle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        this(level, x, y, z);
        this.xd = xSpeed + (double) ((random.nextFloat() * 2.0F - 1.0F) * 0.4F);
        this.yd = ySpeed + (double) ((random.nextFloat() * 2.0F - 1.0F) * 0.4F);
        this.zd = zSpeed + (double) ((random.nextFloat() * 2.0F - 1.0F) * 0.4F);
        double speed = (double) ((random.nextFloat() + random.nextFloat() + 1.0F) * 0.15F), length = Math.sqrt(xd * xd + yd * yd + zd * zd);
        this.xd = xd / length * speed * 0.4F;
        this.yd = yd / length * speed * 0.4F + 0.1F;
        this.zd = zd / length * speed * 0.4F;
    }

    public Particle setPower(float multiplier) {
        xd *= multiplier;
        yd = (yd - 0.1F) * (double) multiplier + 0.1F;
        zd *= multiplier;
        return this;
    }

    public void setParticleSpeed(double xd, double yd, double zd) {
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
    }

    public Particle scale(float scale) {
        setSize(0.2F * scale, 0.2F * scale);
        return this;
    }

    public void setColor(float particleRed, float particleGreen, float particleBlue) {
        this.rCol = particleRed;
        this.gCol = particleGreen;
        this.bCol = particleBlue;
    }

    protected void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    public void setLifetime(int particleLifeTime) {
        this.lifetime = particleLifeTime;
    }

    public int getLifetime() {
        return lifetime;
    }

    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        yd -= 0.04 * (double) gravity;
        move(xd, yd, zd);
        if (speedUpWhenYMotionIsBlocked && y == yo) {
            xd *= 1.1;
            zd *= 1.1;
        }
        xd *= friction;
        yd *= friction;
        zd *= friction;
        if (onGround) {
            xd *= 0.7F;
            zd *= 0.7F;
        }
    }

    public abstract void render(VertexConsumer buffer, Camera renderInfo, float partialTicks);

    public abstract ParticleRenderType getRenderType();

    @Override
    public String toString() {
        return getClass().getSimpleName() + ", Pos (" + x + "," + y + "," + z + "), RGBA (" + rCol + "," + gCol + "," + bCol + "," + alpha + "), Age " + age;
    }

    public void remove() {
        removed = true;
    }

    protected void setSize(float particleWidth, float particleHeight) {
        if (particleWidth != bbWidth || particleHeight != bbHeight) {
            bbWidth = particleWidth;
            bbHeight = particleHeight;
            AABB was = getBoundingBox();
            double left = (was.minX + was.maxX - (double) particleWidth) / 2.0, front = (was.minZ + was.maxZ - (double) particleWidth) / 2.0;
            setBoundingBox(new AABB(left, was.minY, front, left + (double) bbWidth, was.minY + (double) bbHeight, front + (double) bbWidth));
        }
    }

    public void setPos(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        float half = bbWidth / 2.0F;
        setBoundingBox(new AABB(x - (double) half, y, z - (double) half, x + (double) half, y + (double) bbHeight, z + (double) half));
    }

    public void move(double x, double y, double z) {
        if (stoppedByCollision) return;
        double wantedX = x, wantedY = y, wantedZ = z;
        if (hasPhysics && (x != 0.0 || y != 0.0 || z != 0.0) && x * x + y * y + z * z < MAXIMUM_COLLISION_VELOCITY_SQUARED) {
            Vec3 got = HorizonParticles.collide(getBoundingBox(), x, y, z);
            x = got.x;
            y = got.y;
            z = got.z;
        }
        if (x != 0.0 || y != 0.0 || z != 0.0) {
            setBoundingBox(getBoundingBox().move(x, y, z));
            setLocationFromBoundingbox();
        }
        if (Math.abs(wantedY) >= 1.0E-5F && Math.abs(y) < 1.0E-5F) stoppedByCollision = true;
        onGround = wantedY != y && wantedY < 0.0;
        if (wantedX != x) xd = 0.0;
        if (wantedZ != z) zd = 0.0;
    }

    protected void setLocationFromBoundingbox() {
        AABB at = getBoundingBox();
        x = (at.minX + at.maxX) / 2.0;
        y = at.minY;
        z = (at.minZ + at.maxZ) / 2.0;
    }

    protected int getLightColor(float partialTick) {
        return net.minecraft.client.renderer.LevelRenderer.getLightColor(level, BlockPos.containing(x, y, z));
    }

    public boolean isAlive() {
        return !removed;
    }

    public AABB getBoundingBox() {
        return bb;
    }

    public void setBoundingBox(AABB bb) {
        this.bb = bb;
    }

    public Optional<net.minecraft.core.particles.ParticleGroup> getParticleGroup() {
        return Optional.empty();
    }

    public AABB getRenderBoundingBox(float partialTicks) {
        return getBoundingBox().inflate(1.0);
    }

    public Vec3 getPos() {
        return new Vec3(x, y, z);
    }
}
