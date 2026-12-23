package net.neoforged.neoforge.entity;

import net.minecraft.world.entity.Entity;

/** The stand-in for NeoForge's PartEntity: a part of another entity (the dragon's). */
public abstract class PartEntity<T extends Entity> extends Entity {
    private final T parent;

    public PartEntity(T parent) {
        super(parent.getType(), parent.level());
        this.parent = parent;
    }

    /** Not NeoForge's: one of Horizon's world's (HorizonEntities), whose whole isn't modelled. */
    protected PartEntity(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
        this.parent = null;
    }

    public T getParent() {
        if (parent == null) throw new UnsupportedOperationException("the whole a part is of isn't modelled (horizon-port-neoforge)");
        return parent;
    }
}
