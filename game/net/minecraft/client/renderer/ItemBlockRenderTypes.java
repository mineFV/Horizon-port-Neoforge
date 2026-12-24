package net.minecraft.client.renderer;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

/** The stand-in for the game's ItemBlockRenderTypes: how a mod wants its blocks and fluids drawn in the world: Horizon reads it of its models. */
public class ItemBlockRenderTypes {
    public static void setRenderLayer(Block block, RenderType type) {}

    public static synchronized void setRenderLayer(Fluid fluid, RenderType type) {}
}
