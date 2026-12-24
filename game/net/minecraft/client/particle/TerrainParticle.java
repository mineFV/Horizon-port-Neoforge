package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's TerrainParticle: a crumb of a block: Horizon makes them itself, so none is made here. */
public class TerrainParticle extends TextureSheetParticle {
    public TerrainParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, BlockState state) {
        this(level, x, y, z, xSpeed, ySpeed, zSpeed, state, BlockPos.containing(x, y, z));
    }

    public TerrainParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, BlockState state, BlockPos pos) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.TerrainParticle.<init>");
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.TERRAIN_SHEET;
    }

    public TerrainParticle updateSprite(BlockState state, BlockPos pos) {
        return this;
    }

    @Override
    protected float getU0() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.TerrainParticle.getU0");
    }

    @Override
    protected float getU1() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.TerrainParticle.getU1");
    }

    @Override
    protected float getV0() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.TerrainParticle.getV0");
    }

    @Override
    protected float getV1() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.TerrainParticle.getV1");
    }

    @Override
    public int getLightColor(float partialTick) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.TerrainParticle.getLightColor");
    }
}
