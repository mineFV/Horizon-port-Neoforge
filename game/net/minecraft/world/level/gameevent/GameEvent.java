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
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final Holder.Reference<GameEvent> BLOCK_ACTIVATE = named("block_activate 16");
    public static final Holder.Reference<GameEvent> BLOCK_ATTACH = named("block_attach 16");
    public static final Holder.Reference<GameEvent> BLOCK_CLOSE = named("block_close 16");
    public static final Holder.Reference<GameEvent> BLOCK_DEACTIVATE = named("block_deactivate 16");
    public static final Holder.Reference<GameEvent> BLOCK_DETACH = named("block_detach 16");
    public static final Holder.Reference<GameEvent> BLOCK_OPEN = named("block_open 16");
    public static final Holder.Reference<GameEvent> EAT = named("eat 16");
    public static final Holder.Reference<GameEvent> ENTITY_DAMAGE = named("entity_damage 16");
    public static final Holder.Reference<GameEvent> ENTITY_DIE = named("entity_die 16");
    public static final Holder.Reference<GameEvent> ENTITY_DISMOUNT = named("entity_dismount 16");
    public static final Holder.Reference<GameEvent> ENTITY_MOUNT = named("entity_mount 16");
    public static final Holder.Reference<GameEvent> ENTITY_ACTION = named("entity_action 16");
    public static final Holder.Reference<GameEvent> EXPLODE = named("explode 16");
    public static final Holder.Reference<GameEvent> FLAP = named("flap 16");
    public static final Holder.Reference<GameEvent> HIT_GROUND = named("hit_ground 16");
    public static final Holder.Reference<GameEvent> INSTRUMENT_PLAY = named("instrument_play 16");
    public static final Holder.Reference<GameEvent> ITEM_INTERACT_FINISH = named("item_interact_finish 16");
    public static final Holder.Reference<GameEvent> ITEM_INTERACT_START = named("item_interact_start 16");
    public static final Holder.Reference<GameEvent> JUKEBOX_PLAY = named("jukebox_play 10");
    public static final Holder.Reference<GameEvent> JUKEBOX_STOP_PLAY = named("jukebox_stop_play 10");
    public static final Holder.Reference<GameEvent> LIGHTNING_STRIKE = named("lightning_strike 16");
    public static final Holder.Reference<GameEvent> NOTE_BLOCK_PLAY = named("note_block_play 16");
    public static final Holder.Reference<GameEvent> PRIME_FUSE = named("prime_fuse 16");
    public static final Holder.Reference<GameEvent> SCULK_SENSOR_TENDRILS_CLICKING = named("sculk_sensor_tendrils_clicking 16");
    public static final Holder.Reference<GameEvent> SHRIEK = named("shriek 32");
    public static final Holder.Reference<GameEvent> SPLASH = named("splash 16");
    public static final Holder.Reference<GameEvent> STEP = named("step 16");
    public static final Holder.Reference<GameEvent> SWIM = named("swim 16");
    public static final Holder.Reference<GameEvent> TELEPORT = named("teleport 16");
    public static final Holder.Reference<GameEvent> RESONATE_1 = named("resonate_1 16");
    public static final Holder.Reference<GameEvent> RESONATE_2 = named("resonate_2 16");
    public static final Holder.Reference<GameEvent> RESONATE_3 = named("resonate_3 16");
    public static final Holder.Reference<GameEvent> RESONATE_4 = named("resonate_4 16");
    public static final Holder.Reference<GameEvent> RESONATE_5 = named("resonate_5 16");
    public static final Holder.Reference<GameEvent> RESONATE_6 = named("resonate_6 16");
    public static final Holder.Reference<GameEvent> RESONATE_7 = named("resonate_7 16");
    public static final Holder.Reference<GameEvent> RESONATE_8 = named("resonate_8 16");
    public static final Holder.Reference<GameEvent> RESONATE_9 = named("resonate_9 16");
    public static final Holder.Reference<GameEvent> RESONATE_10 = named("resonate_10 16");
    public static final Holder.Reference<GameEvent> RESONATE_11 = named("resonate_11 16");
    public static final Holder.Reference<GameEvent> RESONATE_12 = named("resonate_12 16");
    public static final Holder.Reference<GameEvent> RESONATE_13 = named("resonate_13 16");
    public static final Holder.Reference<GameEvent> RESONATE_14 = named("resonate_14 16");
    public static final Holder.Reference<GameEvent> RESONATE_15 = named("resonate_15 16");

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

    private static Holder.Reference<GameEvent> named(String idAndRadius) {
        String[] of = idAndRadius.split(" ");
        return HorizonRegistries.bind(ResourceKey.create(Registries.GAME_EVENT, ResourceLocation.withDefaultNamespace(of[0])), new GameEvent(Integer.parseInt(of[1])));
    }
}
