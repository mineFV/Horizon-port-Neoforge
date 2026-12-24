package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;

/** The stand-in for the game's BubbleParticle: goes up in water, and is gone out of it. */
public class BubbleParticle extends TextureSheetParticle {
    protected BubbleParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z);
        setSize(0.02F, 0.02F);
        this.quadSize = quadSize * (random.nextFloat() * 0.6F + 0.2F);
        this.xd = xSpeed * 0.2F + (double) ((random.nextFloat() * 2.0F - 1.0F) * 0.02F);
        this.yd = ySpeed * 0.2F + (double) ((random.nextFloat() * 2.0F - 1.0F) * 0.02F);
        this.zd = zSpeed * 0.2F + (double) ((random.nextFloat() * 2.0F - 1.0F) * 0.02F);
        this.lifetime = (int) (8.0 / ((double) random.nextFloat() * 0.8 + 0.2));
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (lifetime-- <= 0) {
            remove();
            return;
        }
        yd += 0.002;
        move(xd, yd, zd);
        xd *= 0.85F;
        yd *= 0.85F;
        zd *= 0.85F;
        if (!level.getFluidState(BlockPos.containing(x, y, z)).is(FluidTags.WATER)) remove();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
