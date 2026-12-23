package net.minecraft.world.entity.item;

/** The stand-in for the game's ItemEntity: the type alone (entities aren't modelled). */
public abstract class ItemEntity extends net.minecraft.world.entity.Entity implements net.minecraft.world.entity.TraceableEntity {
    protected ItemEntity() {}

    @Override
    public net.minecraft.network.chat.Component getName() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.item.ItemEntity.getName");
    }

    @Override
    public net.minecraft.world.entity.Entity getOwner() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.item.ItemEntity.getOwner");
    }
}
