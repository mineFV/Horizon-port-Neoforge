package net.neoforged.neoforge.client.extensions.common;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface IClientItemExtensions {
    static net.neoforged.neoforge.client.extensions.common.IClientItemExtensions of(net.minecraft.world.item.Item p0) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.extensions.common.IClientItemExtensions.of");
    }
}
