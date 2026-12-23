package net.minecraft.client.particle;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class Particle {
    protected int age;
    protected float alpha;
    protected float bCol;
    protected float bbHeight;
    protected float bbWidth;
    protected float gCol;
    protected float gravity;
    protected net.minecraft.client.multiplayer.ClientLevel level;
    protected int lifetime;
    protected float rCol;
    protected net.minecraft.util.RandomSource random;
    protected double x;
    protected double xo;
    protected double y;
    protected double yo;
    protected double z;
    protected double zo;
    protected Particle(net.minecraft.client.multiplayer.ClientLevel p0, double p1, double p2, double p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.Particle.<init>");
    }
    public net.minecraft.world.phys.AABB getBoundingBox() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.Particle.getBoundingBox");
    }
    public net.minecraft.client.particle.Particle scale(float p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.Particle.scale");
    }
    public void setBoundingBox(net.minecraft.world.phys.AABB p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.Particle.setBoundingBox");
    }
    public void setColor(float p0, float p1, float p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.Particle.setColor");
    }
    public net.minecraft.client.particle.Particle setPower(float p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.Particle.setPower");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.Particle.toString");
    }
}
