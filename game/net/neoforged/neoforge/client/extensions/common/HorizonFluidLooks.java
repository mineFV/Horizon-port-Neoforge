package net.neoforged.neoforge.client.extensions.common;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidType;

/** Not NeoForge's: the looks of the game's own fluids, as NeoForge registers them (observed), and those the mod registered for its own. */
record HorizonFluidLooks(ResourceLocation still, ResourceLocation flowing, ResourceLocation overlay, int tint) implements IClientFluidTypeExtensions {
    static final Map<FluidType, IClientFluidTypeExtensions> REGISTERED = new HashMap<>();

    private static final HorizonFluidLooks WATER = new HorizonFluidLooks(block("water_still"), block("water_flow"), block("water_overlay"), 0xFF3F76E4);
    private static final HorizonFluidLooks LAVA = new HorizonFluidLooks(block("lava_still"), block("lava_flow"), null, -1);

    private static final HorizonFluidLooks MILK = new HorizonFluidLooks(ResourceLocation.fromNamespaceAndPath("neoforge", "block/milk_still"), ResourceLocation.fromNamespaceAndPath("neoforge", "block/milk_flowing"), null, -1);

    private static ResourceLocation block(String name) {
        return ResourceLocation.withDefaultNamespace("block/" + name);
    }

    static IClientFluidTypeExtensions of(FluidType type) {
        IClientFluidTypeExtensions registered = REGISTERED.get(type);
        if (registered != null) return registered;
        if (type == net.minecraft.world.level.material.Fluids.WATER.getFluidType()) return WATER;
        if (type == net.minecraft.world.level.material.Fluids.LAVA.getFluidType()) return LAVA;
        var milk = net.neoforged.neoforge.common.NeoForgeMod.MILK_TYPE;
        return milk.isBound() && type == milk.value() ? MILK : DEFAULT;
    }

    @Override
    public int getTintColor() {
        return tint;
    }

    @Override
    public ResourceLocation getStillTexture() {
        return still;
    }

    @Override
    public ResourceLocation getFlowingTexture() {
        return flowing;
    }

    @Override
    public ResourceLocation getOverlayTexture() {
        return overlay;
    }
}
