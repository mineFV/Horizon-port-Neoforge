package net.minecraft.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's FluidTags: each of its tags by its id (all of them, observed: essais' explore Constants). What a mod doesn't name isn't written with it (Library.named). */
public final class FluidTags {
    private FluidTags() {}

    public static final TagKey<net.minecraft.world.level.material.Fluid> WATER = named("water");
    public static final TagKey<net.minecraft.world.level.material.Fluid> LAVA = named("lava");

    public static TagKey<net.minecraft.world.level.material.Fluid> create(ResourceLocation id) {
        return TagKey.create(Registries.FLUID, id);
    }

    private static TagKey<net.minecraft.world.level.material.Fluid> named(String id) {
        return TagKey.create(Registries.FLUID, ResourceLocation.withDefaultNamespace(id));
    }
}
