package net.minecraft.world.level.gameevent;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.HorizonRegistries;

/** The stand-in for the game's GameEvent: how far it is heard, and the game's own a mod names (observed: FlowProbe). */
public record GameEvent(int notificationRadius) {
    public static final int DEFAULT_NOTIFICATION_RADIUS = 16;
    public static final Holder.Reference<GameEvent> BLOCK_CHANGE = event("block_change");
    public static final Holder.Reference<GameEvent> BLOCK_DESTROY = event("block_destroy");
    public static final Holder.Reference<GameEvent> BLOCK_PLACE = event("block_place");
    public static final Holder.Reference<GameEvent> CONTAINER_CLOSE = event("container_close");
    public static final Holder.Reference<GameEvent> CONTAINER_OPEN = event("container_open");
    public static final Holder.Reference<GameEvent> DRINK = event("drink");
    public static final Holder.Reference<GameEvent> ELYTRA_GLIDE = event("elytra_glide");
    public static final Holder.Reference<GameEvent> ENTITY_INTERACT = event("entity_interact");
    public static final Holder.Reference<GameEvent> ENTITY_PLACE = event("entity_place");
    public static final Holder.Reference<GameEvent> EQUIP = event("equip");
    public static final Holder.Reference<GameEvent> UNEQUIP = event("unequip");
    public static final Holder.Reference<GameEvent> FLUID_PICKUP = event("fluid_pickup");
    public static final Holder.Reference<GameEvent> FLUID_PLACE = event("fluid_place");
    public static final Holder.Reference<GameEvent> PROJECTILE_LAND = event("projectile_land");
    public static final Holder.Reference<GameEvent> PROJECTILE_SHOOT = event("projectile_shoot");
    public static final Holder.Reference<GameEvent> SHEAR = event("shear");

    private static Holder.Reference<GameEvent> event(String name) {
        return HorizonRegistries.bind(ResourceKey.create(Registries.GAME_EVENT, ResourceLocation.withDefaultNamespace(name)), new GameEvent(DEFAULT_NOTIFICATION_RADIUS));
    }

    /** The stand-in for GameEvent.Context: whose it is and the state it is about, each or none. */
    public record Context(Entity sourceEntity, BlockState affectedState) {
        public static Context of(Entity entity) {
            return new Context(entity, null);
        }

        public static Context of(BlockState state) {
            return new Context(null, state);
        }

        public static Context of(Entity entity, BlockState state) {
            return new Context(entity, state);
        }
    }
}
