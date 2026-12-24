package net.minecraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.HorizonPainter;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.extensions.common.HorizonItemExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/** Not the game's: how the mod's items look where its own code says it (the package's ItemModels): what its renderer of items draws of a stack, and the numbers a model changes by. */
public final class HorizonItemLooks {
    private HorizonItemLooks() {}

    /** The heights a fluid is drawn in (ItemModels.HEIGHTS). */
    private static final int HEIGHTS = 32;
    private static final Set<BlockEntityWithoutLevelRenderer> READY = Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * What the mod's renderer draws of that stack, from the corner of its model, written down (HorizonPainter); false: it has none. Its models are made first where the client's own
     * aren't yet: Horizon reads its packs before the mod's client side is asked for them.
     */
    public static boolean draw(ItemStack stack, Consumer<Event> post) {
        HorizonClient.shapes(post);
        IClientItemExtensions of = HorizonItemExtensions.find(stack.getItem());
        if (of == null) return false;
        BlockEntityWithoutLevelRenderer renderer = of.getCustomRenderer();
        if (READY.add(renderer)) renderer.onResourceManagerReload(net.minecraft.client.resources.model.HorizonAssets.MANAGER);
        renderer.renderByItem(stack, ItemDisplayContext.NONE, new PoseStack(), HorizonPainter.CLIENT, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        HorizonPainter.CLIENT.endBatch();
        return true;
    }

    /** That stack with some energy in it, and so much of the water it holds (of HEIGHTS), for every piece its renderer may draw. */
    public static ItemStack filled(ItemStack stack, int height) {
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy != null && height == 0) energy.receiveEnergy(Integer.MAX_VALUE, false);
        IFluidHandlerItem fluids = height == 0 ? null : stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (fluids == null || fluids.getTanks() == 0) return stack;
        int left = (int) ((long) fluids.getTankCapacity(0) * height / HEIGHTS);
        while (left > 0) {
            int took = fluids.fill(new FluidStack(Fluids.WATER, left), IFluidHandler.FluidAction.EXECUTE);
            if (took <= 0) break;
            left -= took;
        }
        return fluids.getContainer();
    }

    /** The numbers its item's model may change by, a line each: the property's name, what the mod says of that stack, held by this client's player (`local`), who uses it or not. */
    public static String numbers(ItemStack stack, boolean local, boolean using, int remaining, int seed) {
        Map<ResourceLocation, ItemPropertyFunction> own = ItemProperties.horizonOf(stack.getItem());
        if (own.isEmpty()) return "";
        Minecraft client = Minecraft.getInstance();
        LocalPlayer holder = local ? client.player : null;
        if (holder != null) holder.horizonUses(stack, using, remaining);
        StringBuilder out = new StringBuilder();
        try {
            for (Map.Entry<ResourceLocation, ItemPropertyFunction> e : own.entrySet()) out.append(e.getKey()).append(' ').append(e.getValue().call(stack, client.level, holder, seed)).append('\n');
        } finally {
            if (holder != null) holder.horizonUses(null, false, 0);
        }
        return out.toString();
    }
}
