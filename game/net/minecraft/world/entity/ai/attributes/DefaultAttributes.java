package net.minecraft.world.entity.ai.attributes;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/** The stand-in for the game's DefaultAttributes: what the living of each type of the mod's are made with (EntityAttributeCreationEvent); the game's own are Horizon's. */
public class DefaultAttributes {
    private static final Map<EntityType<? extends LivingEntity>, AttributeSupplier> OWN = new HashMap<>();

    private DefaultAttributes() {}

    private static boolean ofTheGame(EntityType<?> type) {
        return EntityType.getKey(type).getNamespace().equals("minecraft");
    }

    public static AttributeSupplier getSupplier(EntityType<? extends LivingEntity> livingEntity) {
        if (ofTheGame(livingEntity)) throw new UnsupportedOperationException("the default attributes of " + livingEntity + " aren't modelled (horizon-port-neoforge)");
        return OWN.get(livingEntity);
    }

    public static boolean hasSupplier(EntityType<?> entityType) {
        if (ofTheGame(entityType)) throw new UnsupportedOperationException("the default attributes of " + entityType + " aren't modelled (horizon-port-neoforge)");
        return OWN.containsKey(entityType);
    }

    /** Not the game's: what the mod's listeners gave (HorizonBridge.capabilities). */
    public static void horizonCreated(Map<EntityType<? extends LivingEntity>, AttributeSupplier> created) {
        OWN.putAll(created);
    }
}
