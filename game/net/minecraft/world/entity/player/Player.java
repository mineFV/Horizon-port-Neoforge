package net.minecraft.world.entity.player;

/** The stand-in for the game's Player: the type alone, for the signatures that name it (players aren't modelled). */
public abstract class Player extends net.minecraft.world.entity.LivingEntity implements net.neoforged.neoforge.common.extensions.IPlayerExtension {
    protected Player() {}

    /** Who they are (HorizonPlayer's). */
    public com.mojang.authlib.GameProfile getGameProfile() {
        throw new UnsupportedOperationException("a player's profile isn't modelled (horizon-port-neoforge)");
    }

    /** Not modelled: a player's name (its profile's). */
    @Override
    public net.minecraft.network.chat.Component getName() {
        throw new UnsupportedOperationException("a player's name isn't modelled (horizon-port-neoforge)");
    }
}
