package net.minecraft.world.level.levelgen;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class XoroshiroRandomSource implements net.minecraft.util.RandomSource {
    public XoroshiroRandomSource(long p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.XoroshiroRandomSource.<init>");
    }
    public net.minecraft.util.RandomSource fork() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.XoroshiroRandomSource.fork");
    }
    public boolean nextBoolean() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.XoroshiroRandomSource.nextBoolean");
    }
    public double nextDouble() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.XoroshiroRandomSource.nextDouble");
    }
    public float nextFloat() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.XoroshiroRandomSource.nextFloat");
    }
    public double nextGaussian() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.XoroshiroRandomSource.nextGaussian");
    }
    public int nextInt() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.XoroshiroRandomSource.nextInt");
    }
    public int nextInt(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.XoroshiroRandomSource.nextInt");
    }
    public long nextLong() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.XoroshiroRandomSource.nextLong");
    }
    public void setSeed(long p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.XoroshiroRandomSource.setSeed");
    }
}
