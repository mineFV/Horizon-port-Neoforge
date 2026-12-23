package net.minecraft.server.level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Not the game's: a player of Horizon's world as its hooks tell of one: who they are (their UUID and name), one object for each;
 * as they use a block, whether they crouch, their game mode and what is in their hands (now). Where they are and what else they have
 * isn't modelled, and refuses.
 */
public final class HorizonPlayer extends ServerPlayer {
    private static final Map<UUID, HorizonPlayer> PLAYERS = new HashMap<>();

    private final com.mojang.authlib.GameProfile profile;
    private boolean shift;
    private boolean creative;
    private boolean spectator;
    private net.minecraft.world.item.ItemStack mainHand;
    private net.minecraft.world.item.ItemStack offHand;

    private HorizonPlayer(com.mojang.authlib.GameProfile profile) {
        this.profile = profile;
    }

    /** The name each was last told of by, those of the world's games before too (HorizonBridge.savedData). */
    private static final Map<UUID, String> NAMES = new java.util.TreeMap<>();

    /** They joined, or the world remembers them: their name (NeoForge's UsernameCache keeps it as they join). */
    public static synchronized void joined(UUID uuid, String name) {
        NAMES.put(uuid, name);
    }

    /** Every name known, by UUID. */
    public static synchronized Map<UUID, String> names() {
        return new java.util.TreeMap<>(NAMES);
    }

    /** The one of that name, whatever its case; null for none known. */
    public static synchronized UUID named(String name) {
        for (Map.Entry<UUID, String> e : NAMES.entrySet()) if (e.getValue().equalsIgnoreCase(name)) return e.getKey();
        return null;
    }

    /** What was attached to each as the world was last saved, until they are told of. */
    private static final Map<UUID, net.minecraft.nbt.CompoundTag> ATTACHED = new java.util.TreeMap<>();

    @Override
    protected boolean horizonKeeps() {
        return true;
    }

    public static synchronized void attachedBefore(UUID uuid, net.minecraft.nbt.CompoundTag tag) {
        ATTACHED.put(uuid, tag);
    }

    /** What is attached to each now, as it is saved. */
    public static synchronized Map<UUID, net.minecraft.nbt.CompoundTag> attached() {
        Map<UUID, net.minecraft.nbt.CompoundTag> all = new java.util.TreeMap<>(ATTACHED);
        for (Map.Entry<UUID, HorizonPlayer> e : PLAYERS.entrySet()) {
            net.minecraft.nbt.CompoundTag tag = e.getValue().serializeAttachments(net.minecraft.core.HorizonAccess.INSTANCE);
            if (tag != null) all.put(e.getKey(), tag);
        }
        return all;
    }

    /** They died, or left the End: another body, with what was attached to the one before that its type keeps. */
    public static synchronized void cloned(UUID uuid, boolean death) {
        HorizonPlayer before = PLAYERS.remove(uuid);
        if (before == null && ATTACHED.containsKey(uuid) && NAMES.containsKey(uuid)) {
            before = of(uuid, NAMES.get(uuid));
            PLAYERS.remove(uuid);
        }
        if (before == null) return;
        of(uuid, before.profile.getName()).horizonCopied(before, death, net.minecraft.core.HorizonAccess.INSTANCE);
    }

    /** The player of that UUID, named so now. */
    public static synchronized HorizonPlayer of(UUID uuid, String name) {
        NAMES.put(uuid, name);
        HorizonPlayer player = PLAYERS.get(uuid);
        if (player == null || !player.profile.getName().equals(name)) {
            HorizonPlayer renamed = player;
            player = new HorizonPlayer(new com.mojang.authlib.GameProfile(uuid, name));
            PLAYERS.put(uuid, player);
            net.minecraft.nbt.CompoundTag before = ATTACHED.remove(uuid);
            if (before != null) player.deserializeAttachments(net.minecraft.core.HorizonAccess.INSTANCE, before);
            else if (renamed != null) player.horizonCopied(renamed, false, net.minecraft.core.HorizonAccess.INSTANCE);
        }
        return player;
    }

    /** None is there any more: the world they were in is gone. */
    public static synchronized void forgetAll() {
        PLAYERS.clear();
        ATTACHED.clear();
    }

    /** The player of that UUID, when Horizon has told of them; null otherwise. */
    public static synchronized HorizonPlayer known(UUID uuid) {
        return PLAYERS.get(uuid);
    }

    /** The name of the player of that UUID, when Horizon has told of them; null otherwise (NeoForge's UsernameCache). */
    public static synchronized String name(UUID uuid) {
        return NAMES.get(uuid);
    }

    /** As they use a block now: crouching or not, their game mode, what is in their hands (null: not told). */
    public void now(boolean shift, boolean creative, boolean spectator, net.minecraft.world.item.ItemStack mainHand, net.minecraft.world.item.ItemStack offHand) {
        this.shift = shift;
        this.creative = creative;
        this.spectator = spectator;
        this.mainHand = mainHand;
        this.offHand = offHand;
        getAbilities().instabuild = creative;
        getAbilities().mayfly = creative || spectator;
        getAbilities().invulnerable = creative || spectator;
    }

    @Override
    public net.minecraft.world.level.Level level() {
        return net.minecraft.world.level.block.entity.HorizonBridge.level();
    }

    /** Where they are and look (null: not told). */
    private net.minecraft.world.phys.Vec3 position;
    private float yaw;
    private float pitch;
    private float eyes;

    public void at(net.minecraft.world.phys.Vec3 position, float yaw, float pitch, float eyes) {
        this.position = position;
        this.yaw = yaw;
        this.pitch = pitch;
        this.eyes = eyes;
    }

    @Override
    protected float horizonEyes() {
        return position == null ? super.horizonEyes() : eyes;
    }

    /** As Horizon has it ("attribute"), by the name Minecraft 26.3 gives it: 1.21.1's without its first part (generic., player., zombie.). */
    @Override
    public double getAttributeValue(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
        net.minecraft.resources.ResourceLocation id = attribute.unwrapKey().orElseThrow().location();
        String path = id.getNamespace().equals("minecraft") ? id.getPath().substring(id.getPath().indexOf('.') + 1) : id.getPath();
        String value = net.minecraft.world.level.HorizonAsk.ask("attribute " + getUUID() + " " + id.getNamespace() + ":" + path);
        if (value == null || value.isEmpty()) throw new UnsupportedOperationException("Horizon doesn't say the attribute " + id + " of " + getName().getString() + " (horizon-port-neoforge)");
        return Double.longBitsToDouble(Long.parseLong(value));
    }

    @Override
    public net.minecraft.world.phys.Vec3 position() {
        return position == null ? super.position() : position;
    }

    @Override
    public float getYRot() {
        return position == null ? super.getYRot() : yaw;
    }

    @Override
    public float getXRot() {
        return position == null ? super.getXRot() : pitch;
    }

    @Override
    public boolean isShiftKeyDown() {
        return shift;
    }

    @Override
    public boolean isCreative() {
        return creative;
    }

    @Override
    public boolean isSpectator() {
        return spectator;
    }

    /** Whether their inventory here is the one they have (having), for as long as what they use runs. */
    private boolean having;

    /**
     * As they use something: what they have, each of their inventory's slots (null: nothing), and the one they hold; and once that has run
     * (`stacks` null), nothing any more: their inventory is Horizon's.
     */
    public void having(net.minecraft.world.item.ItemStack[] stacks, int selected) {
        having = stacks != null;
        for (int i = 0; i < getInventory().getContainerSize(); i++) getInventory().setItem(i, stacks == null || stacks[i] == null ? net.minecraft.world.item.ItemStack.EMPTY : stacks[i]);
        getInventory().selected = stacks == null ? 0 : selected;
    }

    @Override
    public net.minecraft.world.item.ItemStack getItemBySlot(net.minecraft.world.entity.EquipmentSlot slot) {
        if (having) return super.getItemBySlot(slot);
        if (slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND && mainHand != null) return mainHand;
        if (slot == net.minecraft.world.entity.EquipmentSlot.OFFHAND && offHand != null) return offHand;
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Player.getItemBySlot");
    }

    @Override
    public void setItemSlot(net.minecraft.world.entity.EquipmentSlot slot, net.minecraft.world.item.ItemStack stack) {
        if (!having) throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Player.setItemSlot");
        super.setItemSlot(slot, stack);
    }

    /** Thrown before them, Horizon's own ("drop"); the entity it makes isn't given back. */
    @Override
    public net.minecraft.world.entity.item.ItemEntity drop(net.minecraft.world.item.ItemStack droppedItem, boolean dropAround, boolean includeThrowerName) {
        if (droppedItem.isEmpty()) return null;
        if (dropAround) throw new UnsupportedOperationException("a stack thrown all around a player isn't modelled (horizon-port-neoforge)");
        String saved = droppedItem.save(net.minecraft.core.HorizonAccess.INSTANCE).toString();
        if (!"true".equals(net.minecraft.world.level.HorizonAsk.ask("drop " + getUUID() + " " + includeThrowerName + " " + saved))) {
            throw new UnsupportedOperationException("Horizon doesn't drop " + droppedItem + " for " + getName().getString() + " (horizon-port-neoforge)");
        }
        return null;
    }

    /** A statistic of theirs goes up, which Horizon keeps ("stat"). */
    @Override
    public void awardStat(net.minecraft.stats.Stat<?> stat, int increment) {
        net.minecraft.world.level.HorizonAsk.ask("stat " + getUUID() + " " + net.minecraft.stats.StatType.horizonName(stat) + " " + increment);
    }

    /** A line for them alone: over their hotbar, or in their chat ("tell"). */
    @Override
    public void displayClientMessage(net.minecraft.network.chat.Component chatComponent, boolean actionBar) {
        net.minecraft.world.level.HorizonAsk.ask("tell " + getUUID() + (actionBar ? " bar " : " chat ") + net.minecraft.network.chat.HorizonText.json(chatComponent));
    }

    @Override
    public void sendSystemMessage(net.minecraft.network.chat.Component component) {
        displayClientMessage(component, false);
    }

    @Override
    public UUID getUUID() {
        return profile.getId();
    }

    @Override
    public com.mojang.authlib.GameProfile getGameProfile() {
        return profile;
    }

    @Override
    public net.minecraft.network.chat.Component getName() {
        return net.minecraft.network.chat.Component.literal(profile.getName());
    }

    /** Not modelled: a player is saved by Horizon. */
    @Override
    public net.minecraft.nbt.CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
        throw new UnsupportedOperationException("saving a player isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, net.minecraft.nbt.CompoundTag nbt) {
        throw new UnsupportedOperationException("loading a player isn't modelled (horizon-port-neoforge)");
    }

    /** One object for each player: equal to itself alone (the game's compares their entities' numbers). */
    @Override
    public boolean equals(Object o) {
        return this == o;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }

    @Override
    public String toString() {
        return "HorizonPlayer[" + profile.getName() + "]";
    }
}
