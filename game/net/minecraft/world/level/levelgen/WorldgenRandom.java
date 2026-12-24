package net.minecraft.world.level.levelgen;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class WorldgenRandom extends net.minecraft.world.level.levelgen.LegacyRandomSource {
    public WorldgenRandom(net.minecraft.util.RandomSource p0) {
        super((long) net.minecraft.HorizonRefused.<Long>value("net.minecraft.world.level.levelgen.WorldgenRandom.<init>"));
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.<init>");
    }
    public net.minecraft.util.RandomSource fork() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.fork");
    }
    public int next(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.next");
    }
    public long setDecorationSeed(long p0, int p1, int p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.setDecorationSeed");
    }
    public void setFeatureSeed(long p0, int p1, int p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.setFeatureSeed");
    }
    public void setSeed(long p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.setSeed");
    }
    public boolean nextBoolean() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.nextBoolean");
    }
    public double nextDouble() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.nextDouble");
    }
    public float nextFloat() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.nextFloat");
    }
    public int nextInt() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.nextInt");
    }
    public int nextInt(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.nextInt");
    }
    public long nextLong() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.WorldgenRandom.nextLong");
    }
}
