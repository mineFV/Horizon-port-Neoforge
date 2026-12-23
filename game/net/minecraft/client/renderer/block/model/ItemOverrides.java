package net.minecraft.client.renderer.block.model;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ItemOverrides {
    public static final net.minecraft.client.renderer.block.model.ItemOverrides EMPTY = net.minecraft.HorizonRefused.<net.minecraft.client.renderer.block.model.ItemOverrides>value("net.minecraft.client.renderer.block.model.ItemOverrides.EMPTY");
    protected ItemOverrides() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.ItemOverrides.<init>");
    }
    public com.google.common.collect.ImmutableList getOverrides() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.ItemOverrides.getOverrides");
    }
    public net.minecraft.client.resources.model.BakedModel resolve(net.minecraft.client.resources.model.BakedModel p0, net.minecraft.world.item.ItemStack p1, net.minecraft.client.multiplayer.ClientLevel p2, net.minecraft.world.entity.LivingEntity p3, int p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.ItemOverrides.resolve");
    }
}
