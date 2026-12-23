package net.minecraft.client.resources.model;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface UnbakedModel {
    net.minecraft.client.resources.model.BakedModel bake(net.minecraft.client.resources.model.ModelBaker p0, java.util.function.Function p1, net.minecraft.client.resources.model.ModelState p2);
    void resolveParents(java.util.function.Function p0);
}
