package net.neoforged.neoforge.client.model.geometry;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface IUnbakedGeometry {
    net.minecraft.client.resources.model.BakedModel bake(net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext p0, net.minecraft.client.resources.model.ModelBaker p1, java.util.function.Function p2, net.minecraft.client.resources.model.ModelState p3, net.minecraft.client.renderer.block.model.ItemOverrides p4);
}
