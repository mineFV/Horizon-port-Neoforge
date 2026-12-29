package net.neoforged.neoforge.event.entity;

import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

/** The stand-in for NeoForge's EntityAttributeCreationEvent: what the living of the mod's types are made with (observed: probe/OwnEntityProbe). */
public class EntityAttributeCreationEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
    private final Map<EntityType<? extends LivingEntity>, AttributeSupplier> map;

    public EntityAttributeCreationEvent(Map<EntityType<? extends LivingEntity>, AttributeSupplier> map) {
        this.map = map;
    }

    /** One of the game's types has its own already, as one that an event before gave them to. */
    public void put(EntityType<? extends LivingEntity> entity, AttributeSupplier map) {
        if (this.map.containsKey(entity) || EntityType.getKey(entity).getNamespace().equals("minecraft") || net.minecraft.world.entity.ai.attributes.DefaultAttributes.hasSupplier(entity)) {
            throw new IllegalStateException("Duplicate DefaultAttributes entry: " + entity);
        }
        this.map.put(entity, map);
    }
}
