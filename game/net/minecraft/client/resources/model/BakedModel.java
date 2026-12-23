package net.minecraft.client.resources.model;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface BakedModel extends net.neoforged.neoforge.client.extensions.IBakedModelExtension {
    net.minecraft.client.renderer.block.model.ItemOverrides getOverrides();
    java.util.List getQuads(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.util.RandomSource p2);
}
