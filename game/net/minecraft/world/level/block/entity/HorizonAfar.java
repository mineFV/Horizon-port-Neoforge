package net.minecraft.world.level.block.entity;

import io.netty.buffer.HorizonValues;
import io.netty.buffer.HorizonWire;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HorizonAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.HorizonPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.HorizonAsk;

/**
 * Not the game's: a player whose game is another than their server's, each a program of its own with this same package. The server's Java tells theirs, beside the mod's own payloads (HorizonPayloads), of the menus
 * it opens for them and of the block entities of the chunks they are sent; there one of each is made anew at the same place, for the mod's client code to find as it finds the server's own in a world played alone.
 */
public final class HorizonAfar {
    private HorizonAfar() {}

    /** This game's client is on another game's server from now on, or no more: the level it shows is where that is known without a class of a client's own (HorizonPayloads.there). */
    static void on(boolean away) {
        net.neoforged.neoforge.network.registration.HorizonPayloads.away = away;
        net.neoforged.neoforge.network.registration.HorizonPayloads.there = away ? ClientLevel.HORIZON : null;
    }

    /** This game's own player, by the type any player has. */
    static Player me() {
        return Minecraft.getInstance().player;
    }

    // ---- on the server

    /** How many play on this server from another game: none in a world played alone, where nothing here is asked. */
    public static volatile int guests;

    /** Whether that player's client is this very program's. */
    public static boolean playsHere(Player player) {
        return guests == 0 || "here".equals(HorizonAsk.ask("plays " + player.getUUID()));
    }

    private static void tell(Player player, String kind, HorizonValues values) {
        HorizonAsk.ask("payloadto " + player.getUUID() + " !" + kind + "\n" + HorizonWire.write(values));
    }

    /** A menu the mod opened for that player (ServerPlayer.openMenu): their client makes its own of its type, of what the opener wrote for it. */
    public static void opened(Player player, AbstractContainerMenu menu, int window, Component title, Consumer<RegistryFriendlyByteBuf> writes) {
        if (playsHere(player)) return;
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(null, HorizonAccess.INSTANCE);
        buffer.horizonValues.add(net.neoforged.neoforge.registries.HorizonRegistries.idOf(menu.getType()));
        buffer.horizonValues.add(window);
        buffer.horizonValues.add(title);
        if (writes != null) writes.accept(buffer);
        tell(player, "menu", buffer.horizonValues);
    }

    /** The menu just opened for them has no block of the mod's under it, a chest of Horizon's in its place (HorizonBridge.menuLayout): the mod's own screen is all of it. */
    static void alone(Player player) {
        if (!playsHere(player)) tell(player, "alone", new HorizonValues());
    }

    /** That player was sent a chunk with those block entities of the mod's in it ("x y z", spaces between them all). */
    public static void chunk(Player player, ServerLevel level, String places) {
        String[] n = places.split(" ");
        for (int i = 0; i + 2 < n.length; i += 3) tile(player, level, new BlockPos(Integer.parseInt(n[i]), Integer.parseInt(n[i + 1]), Integer.parseInt(n[i + 2])));
    }

    /** The blocks that changed since the last tick ended. */
    private static final Map<ServerLevel, java.util.Set<BlockPos>> CHANGED = new java.util.LinkedHashMap<>();

    /**
     * A block changed there, was put there with a block entity, or clients are to be told of it again (Level.sendBlockUpdated): as its tick ends a level sends those who have the chunk each block that
     * changed in it, and with it what its block entity says of itself (Horizon's hub.rs, broadcast_block_changes). Here, to those who have it in another game.
     */
    public static void updated(ServerLevel level, BlockPos pos) {
        if (guests > 0) CHANGED.computeIfAbsent(level, l -> new java.util.LinkedHashSet<>()).add(pos.immutable());
    }

    /** The tick ends: each is told once, as it is now. What one's code can't say (`failed`) keeps none of the others back. */
    static void changesTold(Consumer<String> failed) {
        if (CHANGED.isEmpty()) return;
        Map<ServerLevel, java.util.Set<BlockPos>> changed = new java.util.LinkedHashMap<>(CHANGED);
        CHANGED.clear();
        for (Map.Entry<ServerLevel, java.util.Set<BlockPos>> e : changed.entrySet()) {
            for (BlockPos pos : e.getValue()) {
                try {
                    for (HorizonPlayer player : watching(e.getKey(), pos)) news(player, e.getKey(), pos);
                } catch (UnsupportedOperationException | LinkageError stopped) {
                    failed.accept("what a block entity says of itself isn't told who plays from another game: " + net.minecraft.HorizonRefused.why(stopped));
                }
            }
        }
    }

    /** Its block entity is no more. */
    static void gone(ServerLevel level, BlockPos pos) {
        for (HorizonPlayer player : watching(level, pos)) {
            HorizonValues values = new HorizonValues();
            values.add(pos);
            tell(player, "gone", values);
        }
    }

    /** Those who have the chunk of a place in another game. */
    private static java.util.List<HorizonPlayer> watching(ServerLevel level, BlockPos pos) {
        if (guests == 0) return java.util.List.of();
        String told = net.minecraft.world.level.HorizonWorld.ask(level, "watchers " + (pos.getX() >> 4) + " " + (pos.getZ() >> 4));
        if (told == null || told.isEmpty()) return java.util.List.of();
        java.util.List<HorizonPlayer> all = new java.util.ArrayList<>();
        for (String uuid : told.split(" ")) {
            HorizonPlayer player = HorizonPlayer.known(java.util.UUID.fromString(uuid));
            if (player != null) all.add(player);
        }
        return all;
    }

    private static void tile(Player player, ServerLevel level, BlockPos pos) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity == null || entity instanceof HorizonGameBlockEntity) return;
        HorizonValues values = new HorizonValues();
        values.add(pos);
        values.add(entity.getUpdateTag(HorizonAccess.INSTANCE));
        tell(player, "tile", values);
    }

    /** What it says as it changes: by the packet its class makes for that, nothing when it makes none (BlockEntity.getUpdatePacket). */
    private static void news(Player player, ServerLevel level, BlockPos pos) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity == null || entity instanceof HorizonGameBlockEntity) return;
        if (!(entity.getUpdatePacket() instanceof ClientboundBlockEntityDataPacket packet)) return;
        HorizonValues values = new HorizonValues();
        values.add(pos);
        values.add(packet.getTag());
        tell(player, "news", values);
    }

    /** The mod's own entities who plays elsewhere is shown, by their number, and by whom. */
    private static final Map<Integer, java.util.Set<HorizonPlayer>> SHOWN = new HashMap<>();

    /** That player's game is shown an entity of the mod's own from now on (`shown`), or no more. */
    public static void entity(HorizonPlayer player, int number, boolean shown) {
        java.util.Set<HorizonPlayer> by = SHOWN.computeIfAbsent(number, n -> new java.util.HashSet<>());
        if (shown) by.add(player);
        else by.remove(player);
        if (by.isEmpty()) {
            SHOWN.remove(number);
            LOOKS.remove(number);
        }
        net.minecraft.world.entity.Entity entity = shown ? net.minecraft.world.entity.HorizonEntities.seen(number) : null;
        if (entity == null || entity.getEntityData() == null) return;
        java.util.List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> values = entity.getEntityData().getNonDefaultValues();
        if (values != null) shows(player, number, values);
        CompoundTag look = net.minecraft.world.entity.HorizonEntities.look(entity);
        if (look != null) looks(player, number, look);
    }

    /** How each of them looked when it was last told. */
    private static final Map<Integer, CompoundTag> LOOKS = new HashMap<>();

    private static void looks(HorizonPlayer player, int number, CompoundTag look) {
        HorizonValues values = new HorizonValues();
        values.add(number);
        values.add(look);
        tell(player, "look", values);
    }

    /** Something befalls one of them that its clients show (HorizonCopies.happens). */
    public static void happens(int number, int what) {
        for (HorizonPlayer player : SHOWN.getOrDefault(number, java.util.Set.of())) {
            HorizonValues values = new HorizonValues();
            values.add(number);
            values.add(what);
            tell(player, "happens", values);
        }
    }

    private static void shows(HorizonPlayer player, int number, java.util.List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> values) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(null, HorizonAccess.INSTANCE);
        buffer.horizonValues.add(number);
        net.minecraft.network.syncher.SynchedEntityData.horizonWrite(values, buffer);
        tell(player, "entity", buffer.horizonValues);
    }

    /** The numbers of those Horizon knows nothing of (HorizonEntities.loose) each of them was told of. */
    private static final Map<HorizonPlayer, java.util.Set<Integer>> LOOSE = new HashMap<>();

    /** A server's tick ends: what those entities show their clients changed; where the others are. */
    static void entitiesChanged() {
        for (HorizonPlayer player : HorizonPlayer.all()) {
            if (playsHere(player) || !player.horizonThere()) continue;
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(null, HorizonAccess.INSTANCE);
            if (net.minecraft.world.entity.HorizonEntities.loose(player, LOOSE.computeIfAbsent(player, p -> new java.util.HashSet<>()), buffer)) tell(player, "loose", buffer.horizonValues);
        }
        for (Map.Entry<Integer, java.util.Set<HorizonPlayer>> e : SHOWN.entrySet()) {
            net.minecraft.world.entity.Entity entity = net.minecraft.world.entity.HorizonEntities.known(e.getKey());
            java.util.List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> values = entity == null || entity.getEntityData() == null ? null : entity.getEntityData().packDirty();
            if (values != null) for (HorizonPlayer player : e.getValue()) shows(player, e.getKey(), values);
            CompoundTag look = entity == null ? null : net.minecraft.world.entity.HorizonEntities.look(entity);
            if (look != null && !look.equals(LOOKS.put(e.getKey(), look))) for (HorizonPlayer player : e.getValue()) looks(player, e.getKey(), look);
        }
    }

    // ---- in the game of who plays on another's server

    /** What that server said of the block entities there with their chunks, and as they changed since, by their places. */
    private static final Map<BlockPos, CompoundTag> TAGS = new HashMap<>(), NEWS = new HashMap<>();

    /** One of these came. */
    public static void receive(String kind, HorizonValues values) {
        switch (kind) {
            case "!tile" -> {
                BlockPos pos = (BlockPos) values.take();
                CompoundTag tag = (CompoundTag) values.take();
                TAGS.put(pos, tag);
                NEWS.remove(pos);
                BlockEntity there = HorizonBridge.keptAt(ClientLevel.HORIZON, pos);
                // Told before its chunk came (again): one is made of it once it is in sight.
                if (there != null && !ClientLevel.HORIZON.isLoaded(pos)) HorizonBridge.letGo(pos);
                else if (there != null) there.handleUpdateTag(tag, HorizonAccess.INSTANCE);
            }
            case "!news" -> {
                BlockPos pos = (BlockPos) values.take();
                CompoundTag tag = (CompoundTag) values.take();
                NEWS.put(pos, tag);
                BlockEntity there = HorizonBridge.keptAt(ClientLevel.HORIZON, pos);
                if (there != null) news(there, tag);
            }
            case "!gone" -> {
                BlockPos pos = (BlockPos) values.take();
                TAGS.remove(pos);
                NEWS.remove(pos);
                if (HorizonBridge.keptAt(ClientLevel.HORIZON, pos) != null) HorizonBridge.letGo(pos);
            }
            case "!menu" -> menu(values);
            case "!loose" -> {
                RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(null, HorizonAccess.INSTANCE);
                buffer.horizonValues = values;
                net.minecraft.world.entity.HorizonEntities.looseNow(buffer);
            }
            case "!entity" -> {
                int number = (Integer) values.take();
                RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(null, HorizonAccess.INSTANCE);
                buffer.horizonValues = values;
                net.minecraft.world.entity.HorizonCopies.data(number, buffer);
            }
            case "!look" -> net.minecraft.world.entity.HorizonCopies.look((Integer) values.take(), (CompoundTag) values.take());
            case "!happens" -> net.minecraft.world.entity.HorizonCopies.happened((Integer) values.take(), (Integer) values.take());
            case "!alone" -> {
                LocalPlayer client = Minecraft.getInstance().player;
                if (client != null) client.horizonServers().horizonAlone = client.horizonServers().containerMenu;
            }
            default -> throw new UnsupportedOperationException("a server's " + kind + " (horizon-port-neoforge)");
        }
    }

    /** The client's own of the block entity its server has there, just made (HorizonBridge.make): given what that one said of it. */
    static BlockEntity made(BlockEntity made) {
        made.setLevel(ClientLevel.HORIZON);
        CompoundTag tag = TAGS.get(made.getBlockPos());
        if (tag != null) made.handleUpdateTag(tag, HorizonAccess.INSTANCE);
        CompoundTag since = NEWS.get(made.getBlockPos());
        if (since != null) news(made, since);
        made.clearRemoved();
        return made;
    }

    private static void news(BlockEntity there, CompoundTag tag) {
        there.onDataPacket(net.minecraft.network.Connection.HORIZON, ClientboundBlockEntityDataPacket.create(there, (e, registries) -> tag), HorizonAccess.INSTANCE);
    }

    /** One of the mod's blocks with a block entity is seen there: whether the client has its own; one of another block that was there goes. */
    static boolean seen(BlockPos pos) {
        BlockEntity before = HorizonBridge.keptAt(ClientLevel.HORIZON, pos);
        if (before != null && ClientLevel.HORIZON.getBlockState(pos).getBlock() != before.getBlockState().getBlock()) HorizonBridge.letGo(pos);
        return ClientLevel.HORIZON.getBlockEntity(pos) != null;
    }

    /** The client is in another world than it was, or in none: nothing of that one stays. */
    static void left() {
        TAGS.clear();
        NEWS.clear();
        net.minecraft.world.entity.HorizonEntities.forgetAll();
        for (BlockPos pos : HorizonBridge.keptPlaces()) HorizonBridge.letGo(pos);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void menu(HorizonValues values) {
        ResourceLocation id = (ResourceLocation) values.take();
        int window = (Integer) values.take();
        Component title = (Component) values.take();
        MenuType<?> type = (MenuType<?>) ((net.minecraft.core.Registry) BuiltInRegistries.MENU).get(id);
        if (type == null) throw new UnsupportedOperationException("a menu " + id + " (horizon-port-neoforge)");
        LocalPlayer before = Minecraft.getInstance().player;
        if (before == null) return;
        HorizonPlayer me = before.horizonServers();
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(null, HorizonAccess.INSTANCE);
        buffer.horizonValues = values;
        me.containerMenu = me.inventoryMenu;
        LocalPlayer client = new LocalPlayer(me);
        Minecraft.getInstance().player = client;
        AbstractContainerMenu menu = type.create(window, client.getInventory(), buffer);
        me.containerMenu = menu;
        me.horizonProvider = new SimpleMenuProvider(null, title);
        client.containerMenu = menu;
        int size = HorizonBridge.screenSize(me.getUUID().getMostSignificantBits(), me.getUUID().getLeastSignificantBits());
        HorizonAsk.ask("afarmenu " + (size >> 16) + " " + (size & 0xFFFF));
    }

    /** What Horizon's menu holds in its slots but the player's, by their number: the client's own menu over it, whose stacks its server has, shows them. */
    static void slots(CompoundTag held) {
        LocalPlayer client = Minecraft.getInstance().player;
        if (client == null) return;
        int n = 0;
        for (net.minecraft.world.inventory.Slot slot : client.horizonServers().containerMenu.slots) {
            if (HorizonBridge.theirs(slot)) continue;
            String at = String.valueOf(n++);
            net.minecraft.world.item.ItemStack now = held.contains(at) ? net.minecraft.world.item.ItemStack.parseOptional(HorizonAccess.INSTANCE, held.getCompound(at)) : net.minecraft.world.item.ItemStack.EMPTY;
            if (!net.minecraft.world.item.ItemStack.matches(slot.getItem(), now)) slot.set(now);
        }
    }

    /** The screen over that menu closed (HorizonBridge.screenClosed): it does too, unless its server opened another since. */
    static void closed(AbstractContainerMenu shown) {
        LocalPlayer client = Minecraft.getInstance().player;
        if (client == null || shown == null || client.horizonServers().containerMenu != shown) return;
        client.horizonServers().closeContainer();
        client.containerMenu = client.horizonServers().containerMenu;
        HorizonAsk.ask("afarmenu none");
    }
}
