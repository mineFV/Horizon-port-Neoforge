package net.minecraft.client.particle;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ParticleEngine implements net.minecraft.server.packs.resources.PreparableReloadListener {
    public ParticleEngine(net.minecraft.client.multiplayer.ClientLevel p0, net.minecraft.client.renderer.texture.TextureManager p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.ParticleEngine.<init>");
    }
    public void add(net.minecraft.client.particle.Particle p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.ParticleEngine.add");
    }
    public void addBlockHitEffects(net.minecraft.core.BlockPos p0, net.minecraft.world.phys.BlockHitResult p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.ParticleEngine.addBlockHitEffects");
    }
}
