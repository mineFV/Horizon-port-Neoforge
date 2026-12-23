package net.neoforged.neoforge.client.model;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class DynamicFluidContainerModel implements net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry {
    public DynamicFluidContainerModel(net.minecraft.world.level.material.Fluid p0, boolean p1, boolean p2, boolean p3) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.DynamicFluidContainerModel.<init>");
    }
    public net.minecraft.client.resources.model.BakedModel bake(net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext p0, net.minecraft.client.resources.model.ModelBaker p1, java.util.function.Function p2, net.minecraft.client.resources.model.ModelState p3, net.minecraft.client.renderer.block.model.ItemOverrides p4) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.DynamicFluidContainerModel.bake");
    }

    /** The colours of a bucket's fluid: made (a mod's client keeps one), giving one refuses. */
    public static class Colors implements net.minecraft.client.color.item.ItemColor {
        public Colors() {}

        @Override
        public int getColor(net.minecraft.world.item.ItemStack stack, int tintIndex) {
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.DynamicFluidContainerModel$Colors.getColor");
        }
    }
}
