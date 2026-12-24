package net.minecraft.client.renderer.block.model;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's ItemOverrides: another model an item takes by what it holds. A model file's own (its "overrides") aren't modelled: none here. */
public class ItemOverrides {
    public static final ItemOverrides EMPTY = new ItemOverrides();
    public static final float NO_OVERRIDE = Float.NEGATIVE_INFINITY;

    protected ItemOverrides() {}

    public BakedModel resolve(BakedModel model, ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
        return model;
    }

    public ImmutableList<BakedOverride> getOverrides() {
        return ImmutableList.of();
    }

    /** The stand-in for one of a model file's overrides: none is made. */
    public static class BakedOverride {
        BakedOverride() {}
    }
}
