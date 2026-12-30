package net.minecraft.world.level.block.entity;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HorizonAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.HorizonPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.HorizonDamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HorizonEntities;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.HorizonEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkTicketLevelUpdatedEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Not the game's: the events NeoForge sends of what happens in the game, sent the mod when Horizon says it happens (events.rs, by the names here), each made of what Horizon says of it (`about`); and what the
 * listeners made of it. Those no listener of the mod's hears aren't asked for (heard).
 */
final class HorizonEvents {
    private HorizonEvents() {}

    private static final Map<String, Class<? extends Event>> ALL = new LinkedHashMap<>();

    static {
        ALL.put("player_tick_pre", PlayerTickEvent.Pre.class);
        ALL.put("player_tick_post", PlayerTickEvent.Post.class);
        ALL.put("incoming_damage", LivingIncomingDamageEvent.class);
        ALL.put("invulnerable", net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent.class);
        ALL.put("fall", LivingFallEvent.class);
        ALL.put("jump", LivingEvent.LivingJumpEvent.class);
        ALL.put("death", LivingDeathEvent.class);
        ALL.put("logged_in", PlayerEvent.PlayerLoggedInEvent.class);
        ALL.put("logged_out", PlayerEvent.PlayerLoggedOutEvent.class);
        ALL.put("respawned", PlayerEvent.PlayerRespawnEvent.class);
        ALL.put("changed_dimension", PlayerEvent.PlayerChangedDimensionEvent.class);
        ALL.put("right_click_block", PlayerInteractEvent.RightClickBlock.class);
        ALL.put("crafted", PlayerEvent.ItemCraftedEvent.class);
        ALL.put("chunk_ticket", ChunkTicketLevelUpdatedEvent.class);
        ALL.put("client_tick_pre", ClientTickEvent.Pre.class);
        ALL.put("client_tick_post", ClientTickEvent.Post.class);
        ALL.put("client_logged_in", ClientPlayerNetworkEvent.LoggingIn.class);
        ALL.put("client_logged_out", ClientPlayerNetworkEvent.LoggingOut.class);
        ALL.put("client_clone", ClientPlayerNetworkEvent.Clone.class);
        ALL.put("scrolled", InputEvent.MouseScrollingEvent.class);
        ALL.put("fog_color", net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor.class);
        ALL.put("fog", net.neoforged.neoforge.client.event.ViewportEvent.RenderFog.class);
        ALL.put("chunk_load", net.neoforged.neoforge.event.level.ChunkEvent.Load.class);
        ALL.put("chunk_unload", net.neoforged.neoforge.event.level.ChunkEvent.Unload.class);
        ALL.put("damaged", net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post.class);
        ALL.put("impact", net.neoforged.neoforge.event.entity.ProjectileImpactEvent.class);
        ALL.put("item_tooltip", net.neoforged.neoforge.event.entity.player.ItemTooltipEvent.class);
        ALL.put("living_drops", net.neoforged.neoforge.event.entity.living.LivingDropsEvent.class);
        ALL.put("left_click_block", PlayerInteractEvent.LeftClickBlock.class);
        ALL.put("right_click_item", PlayerInteractEvent.RightClickItem.class);
        ALL.put("entity_interact", PlayerInteractEvent.EntityInteract.class);
        ALL.put("entity_interact_at", PlayerInteractEvent.EntityInteractSpecific.class);
        ALL.put("picks_up", net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre.class);
        ALL.put("fov", net.neoforged.neoforge.client.event.ComputeFovModifierEvent.class);
        ALL.put("movement", net.neoforged.neoforge.client.event.MovementInputUpdateEvent.class);
        ALL.put("gui_layer", net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre.class);
    }

    /** The names of those one of the mod's listeners hears now, commas between. */
    static String heard() {
        StringBuilder names = new StringBuilder();
        ALL.forEach((name, event) -> {
            // After its tick, what a player holds is looked at too, for the mod's own predicates.
            boolean looks = name.equals("player_tick_post") && net.minecraft.advancements.critereon.HorizonCriteria.asks();
            // A chunk that comes or goes is told to those who asked for a capability in it, whoever hears its event.
            looks |= name.equals("chunk_load") || name.equals("chunk_unload");
            // A client's level is told of with its player: LevelEvent.Load, Unload.
            looks |= name.equals("client_logged_in") || name.equals("client_logged_out");
            if (looks || !(NeoForge.EVENT_BUS instanceof HorizonEventBus bus) || bus.heard(event)) names.append(names.length() == 0 ? "" : ",").append(name);
        });
        return names.toString();
    }

    private static HorizonPlayer player(CompoundTag about) {
        return HorizonPlayer.of(new java.util.UUID(about.getLong("most"), about.getLong("least")), about.getString("name"));
    }

    /** The one it happens to: a player by their UUID, any other by its number; null when Horizon has it no more. */
    private static LivingEntity living(CompoundTag about) {
        return about.contains("most") ? player(about) : HorizonEntities.byNumber(about.getInt("entity")) instanceof LivingEntity living ? living : null;
    }

    static DamageSource source(CompoundTag about) {
        Entity direct = about.getInt("direct") == 0 ? null : HorizonEntities.whoever(about.getInt("direct"));
        Entity causing = about.getInt("causing") == 0 ? null : about.getInt("causing") == about.getInt("direct") ? direct : HorizonEntities.whoever(about.getInt("causing"));
        Vec3 at = about.contains("x") ? new Vec3(about.getDouble("x"), about.getDouble("y"), about.getDouble("z")) : null;
        return new DamageSource(HorizonDamageTypes.REGISTRY.getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse(about.getString("type")))), direct, causing, at);
    }

    private static ResourceKey<Level> dimension(String id) {
        return ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(id));
    }

    static void send(Event event) {
        HorizonBridge.ticked(event, event.getClass().getSimpleName());
    }

    static CompoundTag post(String name, CompoundTag about) {
        CompoundTag out = new CompoundTag();
        switch (name) {
            case "player_tick_pre" -> send(new PlayerTickEvent.Pre(player(about)));
            case "player_tick_post" -> {
                send(new PlayerTickEvent.Post(player(about)));
                net.minecraft.advancements.critereon.HorizonCriteria.inventory(player(about));
            }
            case "incoming_damage" -> {
                LivingEntity hit = living(about);
                if (hit == null) return out;
                DamageContainer container = new DamageContainer(source(about), about.getFloat("original"));
                container.setNewDamage(about.getFloat("amount"));
                LivingIncomingDamageEvent event = new LivingIncomingDamageEvent(hit, container);
                send(event);
                out.putBoolean("cancelled", event.isCanceled());
                out.putFloat("amount", container.getNewDamage());
            }
            // Whether a harm can't touch one, `was` without anyone's word.
            case "invulnerable" -> {
                Entity asked = about.contains("most") ? player(about) : HorizonEntities.told(about.getInt("entity"), about.getString("kind"));
                if (asked == null) return out;
                net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent event = new net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent(asked, source(about), about.getBoolean("was"));
                if (about.getBoolean("now") != about.getBoolean("was")) event.setInvulnerable(about.getBoolean("now"));
                send(event);
                out.putBoolean("invulnerable", event.isInvulnerable());
            }
            case "fall" -> {
                LivingEntity falls = living(about);
                if (falls == null) return out;
                LivingFallEvent event = new LivingFallEvent(falls, about.getFloat("distance"), about.getFloat("multiplier"));
                send(event);
                out.putBoolean("cancelled", event.isCanceled());
                out.putFloat("distance", event.getDistance());
                out.putFloat("multiplier", event.getDamageMultiplier());
            }
            // How much faster it goes up by it (events.rs adds it to the jump's own).
            case "jump" -> {
                HorizonPlayer jumps = player(about);
                Vec3 up = jumps.horizonMoves(() -> send(new LivingEvent.LivingJumpEvent(jumps)));
                out.putDouble("up", up.y);
            }
            case "death" -> {
                LivingEntity dies = living(about);
                if (dies == null) return out;
                LivingDeathEvent event = new LivingDeathEvent(dies, source(about));
                send(event);
                out.putBoolean("cancelled", event.isCanceled());
            }
            // Once it is over: told as the level's turn ends.
            case "damaged" -> {
                LivingEntity hit = living(about);
                if (hit == null) return out;
                DamageContainer container = new DamageContainer(source(about), about.getFloat("original"));
                container.setNewDamage(about.getFloat("amount"));
                container.setPostAttackInvulnerabilityTicks(about.getInt("ticks"));
                container.horizonTook(about.getFloat("blocked"), about.getFloat("shield"), kind -> about.getFloat(kind.name()));
                send(new net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post(hit, container));
            }
            // What an argument of the mod's commands may be (HorizonCommands.suggests), as someone types it.
            case "suggests" -> {
                HorizonPlayer types = about.contains("name") ? player(about) : null;
                Vec3 there = types == null ? Vec3.ZERO : types.position();
                out.putString("all", net.minecraft.commands.HorizonCommands.suggests(about.getInt("number"), new net.minecraft.commands.CommandSourceStack(there, HorizonBridge.serverLevel(), about.getInt("allowed"), types), about.getString("typed")));
            }
            // One of the game's is about to hit something: the mod's own say so themselves (EventHooks.onProjectileImpact).
            case "impact" -> {
                if (!(HorizonEntities.byNumber(about.getInt("entity")) instanceof net.minecraft.world.entity.projectile.Projectile shot)) return out;
                Vec3 at = new Vec3(about.getDouble("x"), about.getDouble("y"), about.getDouble("z"));
                net.minecraft.world.phys.HitResult ray = new BlockHitResult(at, Direction.from3DDataValue(about.getInt("face")), new BlockPos(about.getInt("bx"), about.getInt("by"), about.getInt("bz")), false);
                if (about.contains("hit")) {
                    net.minecraft.world.entity.Entity hit = HorizonEntities.byNumber(about.getInt("hit"));
                    if (hit == null) return out;
                    ray = new net.minecraft.world.phys.EntityHitResult(hit, at);
                }
                net.neoforged.neoforge.event.entity.ProjectileImpactEvent event = new net.neoforged.neoforge.event.entity.ProjectileImpactEvent(shot, ray);
                send(event);
                out.putBoolean("cancelled", event.isCanceled());
            }
            case "item_tooltip" -> out.put("lines", HorizonTold.tooltip(about));
            case "living_drops" -> {
                LivingEntity dies = living(about);
                if (dies != null) HorizonTold.drops(dies, source(about), about, out);
            }
            case "left_click_block" -> {
                PlayerInteractEvent.LeftClickBlock event = new PlayerInteractEvent.LeftClickBlock(player(about), new BlockPos(about.getInt("bx"), about.getInt("by"), about.getInt("bz")),
                        Direction.from3DDataValue(about.getInt("face")), PlayerInteractEvent.LeftClickBlock.Action.START);
                send(event);
                // Neither the block's answer nor the digging can be kept alone from Horizon's: a click whose digging is refused is refused whole.
                out.putBoolean("cancelled", event.isCanceled() || event.getUseItem().isFalse());
            }
            case "right_click_item" -> {
                PlayerInteractEvent.RightClickItem event = new PlayerInteractEvent.RightClickItem(player(about), about.getInt("hand") == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
                send(event);
                out.putBoolean("cancelled", event.isCanceled());
                out.putInt("result", HorizonBridge.answered(event.getCancellationResult()));
            }
            case "entity_interact", "entity_interact_at" -> {
                net.minecraft.world.entity.Entity target = HorizonEntities.byNumber(about.getInt("entity"));
                if (target == null) return out;
                InteractionHand hand = about.getInt("hand") == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                if (name.equals("entity_interact")) {
                    PlayerInteractEvent.EntityInteract event = new PlayerInteractEvent.EntityInteract(player(about), hand, target);
                    send(event);
                    out.putBoolean("cancelled", event.isCanceled());
                    out.putInt("result", HorizonBridge.answered(event.getCancellationResult()));
                } else {
                    PlayerInteractEvent.EntityInteractSpecific event = new PlayerInteractEvent.EntityInteractSpecific(player(about), hand, target, new Vec3(about.getDouble("x"), about.getDouble("y"), about.getDouble("z")));
                    send(event);
                    out.putBoolean("cancelled", event.isCanceled());
                    out.putInt("result", HorizonBridge.answered(event.getCancellationResult()));
                }
            }
            // A player over something on the ground: whether they take it.
            case "picks_up" -> {
                if (!(HorizonEntities.byNumber(about.getInt("item")) instanceof net.minecraft.world.entity.item.ItemEntity item)) return out;
                net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre event = new net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre(player(about), item);
                event.setCanPickup(net.neoforged.neoforge.common.util.TriState.valueOf(about.getString("can")));
                send(event);
                out.putString("can", event.canPickup().name());
            }
            case "logged_in" -> send(new PlayerEvent.PlayerLoggedInEvent(player(about)));
            case "logged_out" -> {
                send(new PlayerEvent.PlayerLoggedOutEvent(player(about)));
                net.minecraft.advancements.critereon.HorizonCriteria.forget(player(about).getUUID());
            }
            case "respawned" -> send(new PlayerEvent.PlayerRespawnEvent(player(about), false));
            case "changed_dimension" -> send(new PlayerEvent.PlayerChangedDimensionEvent(player(about), dimension(about.getString("from")), dimension(about.getString("to"))));
            case "right_click_block" -> {
                HorizonPlayer clicks = player(about);
                int flags = about.getInt("flags");
                clicks.now((flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, null, null);
                InteractionHand hand = about.getInt("hand") == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                BlockPos pos = new BlockPos(about.getInt("bx"), about.getInt("by"), about.getInt("bz"));
                BlockHitResult hit = new BlockHitResult(new Vec3(about.getDouble("x"), about.getDouble("y"), about.getDouble("z")), Direction.from3DDataValue(about.getInt("face")), pos, about.getBoolean("inside"));
                PlayerInteractEvent.RightClickBlock event = new PlayerInteractEvent.RightClickBlock(clicks, hand, pos, hit);
                send(event);
                out.putString("block", event.getUseBlock().name());
                out.putString("item", event.getUseItem().name());
                out.putBoolean("cancelled", event.isCanceled());
                out.putInt("result", HorizonBridge.answered(event.getCancellationResult()));
            }
            // The grid as it is before what is made of it is taken; what the listeners left of it, and of what is made.
            case "crafted" -> {
                CompoundTag cells = about.getCompound("grid");
                SimpleContainer grid = new SimpleContainer(about.getInt("size"));
                for (String cell : cells.getAllKeys()) grid.setItem(Integer.parseInt(cell), ItemStack.parseOptional(HorizonAccess.INSTANCE, cells.getCompound(cell)));
                ItemStack made = ItemStack.parseOptional(HorizonAccess.INSTANCE, about.getCompound("made"));
                send(new PlayerEvent.ItemCraftedEvent(player(about), made, grid));
                CompoundTag left = new CompoundTag();
                for (int i = 0; i < grid.getContainerSize(); i++) {
                    CompoundTag now = (CompoundTag) grid.getItem(i).saveOptional(HorizonAccess.INSTANCE);
                    if (!now.equals(cells.getCompound(String.valueOf(i)))) left.put(String.valueOf(i), now);
                }
                out.put("grid", left);
                CompoundTag then = (CompoundTag) made.saveOptional(HorizonAccess.INSTANCE);
                if (!then.equals(about.getCompound("made"))) out.put("made", then);
            }
            case "chunk_ticket" -> send(new ChunkTicketLevelUpdatedEvent(HorizonBridge.serverLevel(), net.minecraft.world.level.ChunkPos.asLong(about.getInt("x"), about.getInt("z")), about.getInt("old"), about.getInt("new"), null));
            case "chunk_load" -> {
                HorizonBridge.serverLevel().invalidateCapabilities(new net.minecraft.world.level.ChunkPos(about.getInt("x"), about.getInt("z")));
                send(new net.neoforged.neoforge.event.level.ChunkEvent.Load(chunk(about), about.getBoolean("new")));
            }
            case "chunk_unload" -> {
                send(new net.neoforged.neoforge.event.level.ChunkEvent.Unload(chunk(about)));
                HorizonBridge.serverLevel().invalidateCapabilities(new net.minecraft.world.level.ChunkPos(about.getInt("x"), about.getInt("z")));
            }
            default -> client(name, about, out);
        }
        return out;
    }

    /** A chunk of the server's level that comes or goes: where it is, and what Horizon answers of it as it is asked. */
    private static net.minecraft.world.level.chunk.LevelChunk chunk(CompoundTag about) {
        return HorizonBridge.serverLevel().horizonChunk(about.getInt("x"), about.getInt("z"));
    }

    /** What a client does by itself of its player's items, each tick (Item.inventoryTick), as their server does (HorizonBridge.itemDoes): of copies, as what they become is their server's to say. */
    private static void carried(net.minecraft.client.player.LocalPlayer player) {
        net.minecraft.world.entity.player.Inventory inventory = player.horizonServers().getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty() || stack.getItemHolder().unwrapKey().orElseThrow().location().getNamespace().equals("minecraft")) continue;
            ItemStack copy = stack.copy();
            try {
                copy.getItem().inventoryTick(copy, player.level(), player, i, i == inventory.selected);
            } catch (UnsupportedOperationException e) {
                if (STOPPED.add(stack.getItem().getClass().getName())) com.mojang.logging.LogUtils.getLogger().warn("what " + stack + " does each tick on a client stopped: " + net.minecraft.HorizonRefused.why(e));
            }
        }
    }

    private static net.neoforged.neoforge.client.event.ViewportEvent.RenderFog fog(CompoundTag about, net.minecraft.client.renderer.FogRenderer.FogMode mode, float near, float far) {
        net.minecraft.world.level.material.FogType type = net.minecraft.world.level.material.FogType.valueOf(about.getString("type"));
        net.neoforged.neoforge.client.event.ViewportEvent.RenderFog event = new net.neoforged.neoforge.client.event.ViewportEvent.RenderFog(mode, type,
                net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.HORIZON.camera, about.getFloat("partial"), near, far,
                type == net.minecraft.world.level.material.FogType.NONE ? com.mojang.blaze3d.shaders.FogShape.CYLINDER : com.mojang.blaze3d.shaders.FogShape.SPHERE);
        send(event);
        return event;
    }

    private static final java.util.Set<String> STOPPED = new java.util.HashSet<>();

    private static void client(String name, CompoundTag about, CompoundTag out) {
        net.minecraft.client.HorizonClient.player(HorizonPlayer.known(new java.util.UUID(about.getLong("most"), about.getLong("least"))));
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) client.player.input.horizonNow(about.getBoolean("jump"), about.getBoolean("sneak"));
        switch (name) {
            case "client_tick_pre" -> {
                send(new ClientTickEvent.Pre());
                if (client.player != null) carried(client.player);
            }
            case "client_tick_post" -> send(new ClientTickEvent.Post());
            // Its level is there, then its player in it, as the server's are.
            case "client_logged_in" -> {
                send(new LevelEvent.Load(client.level));
                send(new ClientPlayerNetworkEvent.LoggingIn(client.gameMode, client.player, null));
                HorizonBridge.keptOut(client.player, client.level, false);
            }
            case "client_logged_out" -> {
                send(new ClientPlayerNetworkEvent.LoggingOut(client.gameMode, client.player, null));
                send(new LevelEvent.Unload(client.level));
            }
            case "client_clone" -> send(new ClientPlayerNetworkEvent.Clone(client.gameMode, client.player, client.player, null));
            // One of the game's layers over the world is about to be drawn, while a screen of the mod's own is open: whether it is left out.
            case "gui_layer" -> {
                net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre event = new net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre(
                        new net.minecraft.client.gui.GuiGraphics(client, new net.minecraft.client.renderer.MultiBufferSource.BufferSource()), client.getTimer(), ResourceLocation.parse(about.getString("layer")),
                        (graphics, timer) -> {});
                send(event);
                out.putBoolean("cancelled", event.isCanceled());
            }
            // The fog about to be drawn, where the eye is: its colour; from where to where it is, the world's and the sky's.
            case "fov" -> {
                if (client.player == null) return;
                net.neoforged.neoforge.client.event.ComputeFovModifierEvent event = new net.neoforged.neoforge.client.event.ComputeFovModifierEvent(client.player, about.getFloat("fov"));
                send(event);
                out.putFloat("fov", event.getNewFovModifier());
            }
            // The keys its player goes by, and how much they go each way by them; what the listeners left of them.
            case "movement" -> {
                if (client.player == null) return;
                net.minecraft.client.player.Input input = client.player.input;
                int keys = about.getInt("keys");
                input.up = (keys & 1) != 0;
                input.down = (keys & 2) != 0;
                input.left = (keys & 4) != 0;
                input.right = (keys & 8) != 0;
                input.forwardImpulse = about.getFloat("forward");
                input.leftImpulse = about.getFloat("strafe");
                send(new net.neoforged.neoforge.client.event.MovementInputUpdateEvent(client.player, input));
                out.putInt("keys", (input.up ? 1 : 0) | (input.down ? 2 : 0) | (input.left ? 4 : 0) | (input.right ? 8 : 0) | (input.jumping ? 16 : 0) | (input.shiftKeyDown ? 32 : 0));
                out.putFloat("forward", input.forwardImpulse);
                out.putFloat("strafe", input.leftImpulse);
            }
            case "fog_color" -> {
                net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor event = new net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor(
                        net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.HORIZON.camera, about.getFloat("partial"), about.getFloat("r"), about.getFloat("g"), about.getFloat("b"));
                send(event);
                out.putFloat("r", event.getRed());
                out.putFloat("g", event.getGreen());
                out.putFloat("b", event.getBlue());
            }
            case "fog" -> {
                net.neoforged.neoforge.client.event.ViewportEvent.RenderFog world = fog(about, net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN, about.getFloat("near"), about.getFloat("far"));
                if (world.isCanceled()) {
                    out.putFloat("near", world.getNearPlaneDistance());
                    out.putFloat("far", world.getFarPlaneDistance());
                }
                net.neoforged.neoforge.client.event.ViewportEvent.RenderFog sky = fog(about, net.minecraft.client.renderer.FogRenderer.FogMode.FOG_SKY, 0.0F, about.getFloat("sky"));
                if (sky.isCanceled()) out.putFloat("sky", sky.getFarPlaneDistance());
            }
            case "scrolled" -> {
                InputEvent.MouseScrollingEvent event = new InputEvent.MouseScrollingEvent(about.getDouble("dx"), about.getDouble("dy"), about.getBoolean("left"), about.getBoolean("middle"), about.getBoolean("right"),
                        about.getDouble("x"), about.getDouble("y"));
                send(event);
                out.putBoolean("cancelled", event.isCanceled());
            }
            default -> throw new IllegalArgumentException("no event is named " + name);
        }
    }
}
