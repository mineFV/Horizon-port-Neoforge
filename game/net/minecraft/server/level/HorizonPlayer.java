package net.minecraft.server.level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Not the game's: a player of Horizon's world: who they are (their UUID and name), one object for each. As they use something, whether
 * they crouch, their game mode, where they are and what they have, as its hooks tell it with the use (now, at, having); at any other
 * time, what Horizon says of them then (HorizonEntities), as of its other entities, and what they have, which the mod may change:
 * it goes back as its turn ends.
 */
public final class HorizonPlayer extends ServerPlayer implements net.minecraft.world.entity.HorizonEntities.Touched {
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
        for (HorizonPlayer player : PLAYERS.values()) player.horizonEnds();
        PLAYERS.clear();
        ATTACHED.clear();
    }

    /** The player of that UUID, when Horizon has told of them; null otherwise. */
    /** Those met. */
    public static synchronized java.util.List<HorizonPlayer> all() {
        return new java.util.ArrayList<>(PLAYERS.values());
    }

    public static synchronized HorizonPlayer known(UUID uuid) {
        return PLAYERS.get(uuid);
    }

    /** The name of the player of that UUID, when Horizon has told of them; null otherwise (NeoForge's UsernameCache). */
    public static synchronized String name(UUID uuid) {
        return NAMES.get(uuid);
    }

    // ---- one of Horizon's entities ----

    /** In their client's world, when this is that client's own of them, on another game's server (HorizonAfar). */
    @Override
    public net.minecraft.world.level.Level level() {
        return net.neoforged.neoforge.network.registration.HorizonPayloads.there != null ? net.neoforged.neoforge.network.registration.HorizonPayloads.there : super.level();
    }

    @Override
    public String horizonKey() {
        return "p" + getUUID();
    }

    @Override
    public boolean horizonThere() {
        return true;
    }

    /** What Horizon says of them; said when it has them no more, or no world answers. */
    @Override
    protected net.minecraft.world.entity.HorizonFacts horizonFacts() {
        net.minecraft.world.entity.HorizonFacts now = super.horizonFacts();
        if (now == null) throw new UnsupportedOperationException("Horizon doesn't say where or how " + profile.getName() + " is (horizon-port-neoforge)");
        return now;
    }

    /** The turn (HorizonEntities.era) the use told these in; its answers are those of the whole of it. */
    private int toldIn = -1;
    private int placedIn = -1;

    private boolean told() {
        return toldIn == net.minecraft.world.entity.HorizonEntities.era();
    }

    private boolean placed() {
        return position != null && placedIn == net.minecraft.world.entity.HorizonEntities.era();
    }

    /** As they use a block now: crouching or not, their game mode, what is in their hands (null: not told). */
    public void now(boolean shift, boolean creative, boolean spectator, net.minecraft.world.item.ItemStack mainHand, net.minecraft.world.item.ItemStack offHand) {
        this.toldIn = net.minecraft.world.entity.HorizonEntities.era();
        this.abilitiesIn = toldIn;
        this.shift = shift;
        this.creative = creative;
        this.spectator = spectator;
        this.mainHand = mainHand;
        this.offHand = offHand;
        getAbilities().instabuild = creative;
        getAbilities().mayfly = creative || spectator;
        getAbilities().invulnerable = creative || spectator;
    }

    /** Where they are and look (null: not told). */
    private net.minecraft.world.phys.Vec3 position;
    private float yaw;
    private float pitch;
    private float eyes;

    public void at(net.minecraft.world.phys.Vec3 position, float yaw, float pitch, float eyes) {
        this.placedIn = net.minecraft.world.entity.HorizonEntities.era();
        this.position = position;
        this.yaw = yaw;
        this.pitch = pitch;
        this.eyes = eyes;
    }

    @Override
    protected float horizonEyes() {
        return placed() ? eyes : super.horizonEyes();
    }

    @Override
    public net.minecraft.world.phys.Vec3 position() {
        return placed() ? position : super.position();
    }

    @Override
    public float getYRot() {
        return placed() ? yaw : super.getYRot();
    }

    /** A player's head goes where they look. */
    @Override
    public float getYHeadRot() {
        return placed() ? yaw : super.getYHeadRot();
    }

    @Override
    public float getXRot() {
        return placed() ? pitch : super.getXRot();
    }

    @Override
    public boolean isShiftKeyDown() {
        return told() ? shift : super.isShiftKeyDown();
    }

    @Override
    public boolean isCreative() {
        return told() ? creative : getAbilities().instabuild;
    }

    @Override
    public boolean isSpectator() {
        return told() ? spectator : horizonFacts().is('S');
    }

    /** The turn their abilities are of. */
    private int abilitiesIn = -1;

    /** What their game mode lets them do: Horizon's own ("abilities": may fly, flies, takes no harm, uses nothing up, may build). */
    @Override
    public net.minecraft.world.entity.player.Abilities getAbilities() {
        net.minecraft.world.entity.player.Abilities theirs = super.getAbilities();
        if (abilitiesIn != net.minecraft.world.entity.HorizonEntities.era()) {
            String says = net.minecraft.world.level.HorizonAsk.ask("abilities " + horizonKey());
            if (says == null) return theirs;
            abilitiesIn = net.minecraft.world.entity.HorizonEntities.era();
            String[] w = says.split(" ");
            theirs.mayfly = w[0].equals("true");
            theirs.flying = w[1].equals("true");
            theirs.invulnerable = w[2].equals("true");
            theirs.instabuild = w[3].equals("true");
            theirs.mayBuild = w[4].equals("true");
        }
        return theirs;
    }

    /** What the mod changed of it is Horizon's from now on. */
    @Override
    public void onUpdateAbilities() {
        net.minecraft.world.entity.player.Abilities theirs = getAbilities();
        if (!net.minecraft.world.entity.HorizonEntities.did("setabilities " + horizonKey() + " " + theirs.mayfly + " " + theirs.flying + " " + theirs.invulnerable + " " + theirs.instabuild + " " + theirs.mayBuild)) {
            throw new UnsupportedOperationException("Horizon doesn't change what " + profile.getName() + " may do (horizon-port-neoforge)");
        }
    }

    /** As their options have it. */
    @Override
    public net.minecraft.world.entity.HumanoidArm getMainArm() {
        return "left".equals(net.minecraft.world.level.HorizonAsk.ask("mainarm " + horizonKey())) ? net.minecraft.world.entity.HumanoidArm.LEFT : net.minecraft.world.entity.HumanoidArm.RIGHT;
    }

    /** Of the fluids they are in the one that stands the highest, as Horizon has them (its EntityRef::fluid_heights). */
    @Override
    public net.neoforged.neoforge.fluids.FluidType getMaxHeightFluidType() {
        String said = net.minecraft.world.level.HorizonAsk.ask("highestfluid " + horizonKey());
        if (said == null) throw new IllegalStateException("no world says what " + getGameProfile().getName() + " is in");
        if (said.equals("-")) return super.getMaxHeightFluidType();
        return net.minecraft.core.registries.BuiltInRegistries.FLUID.get(net.minecraft.resources.ResourceLocation.parse(said)).getFluidType();
    }

    private net.minecraft.server.PlayerAdvancements horizonAdvancements;

    @Override
    public net.minecraft.server.PlayerAdvancements getAdvancements() {
        if (horizonAdvancements == null) horizonAdvancements = net.minecraft.server.PlayerAdvancements.horizonOf(this);
        return horizonAdvancements;
    }

    /** What they may do here: an operator's, the owner's of a world played alone. */
    @Override
    protected int getPermissionLevel() {
        String level = net.minecraft.world.level.HorizonAsk.ask("permission " + horizonKey());
        if (level == null) throw new UnsupportedOperationException("no world says what " + getGameProfile().getName() + " may do (horizon-port-neoforge)");
        return Integer.parseInt(level);
    }

    /** The recipes their book shows from now on: how many of them it didn't. */
    @Override
    public int awardRecipes(java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<?>> recipes) {
        if (recipes.isEmpty()) return 0;
        StringBuilder ids = new StringBuilder("awardrecipes ").append(horizonKey());
        for (net.minecraft.world.item.crafting.RecipeHolder<?> recipe : recipes) ids.append(' ').append(recipe.id());
        String told = net.minecraft.world.level.HorizonAsk.ask(ids.toString());
        if (told == null) throw new IllegalStateException("no world answers for the recipes " + getGameProfile().getName() + " knows");
        return Integer.parseInt(told);
    }

    /** The game's own advancements for a recipe crafted are Horizon's to grant: it isn't told of what a mod crafts. */
    @Override
    public void triggerRecipeCrafted(net.minecraft.world.item.crafting.RecipeHolder<?> recipe, java.util.List<net.minecraft.world.item.ItemStack> items) {}

    /** Whether their inventory here is the one they have (having), for as long as what they use runs. */
    private boolean having;
    /** Whether it is to be left as it is, empty (HorizonBridge.menuClicked). */
    private boolean bare;
    /** What Horizon said they have, when the mod asked for it this turn; null when it didn't. */
    private net.minecraft.world.item.ItemStack[] had;

    public void bare(boolean bare) {
        this.bare = bare;
    }

    /**
     * What each of their slots held as their inventory was last here. The game keeps a slot's stack, the object, for as long as it holds that item, and a menu made over one keeps it (Mekanism's
     * portable teleporter): Horizon says what is in the slot, and the object that was there is it again.
     */
    private net.minecraft.world.item.ItemStack[] held;

    private net.minecraft.world.item.ItemStack same(int slot, net.minecraft.world.item.ItemStack now) {
        net.minecraft.world.item.ItemStack before = held == null || slot >= held.length ? null : held[slot];
        if (before == null || now == null || now.isEmpty() || before.isEmpty() || !before.is(now.getItem())) return now;
        before.horizonBecomes(now);
        return before;
    }

    private void keep(net.minecraft.world.entity.player.Inventory theirs) {
        if (held == null) held = new net.minecraft.world.item.ItemStack[theirs.getContainerSize()];
        for (int i = 0; i < held.length; i++) held[i] = theirs.getItem(i);
    }

    /** Theirs, as Horizon has it ("inventory"), when it wasn't told with a use: what the mod changes of it goes back as its turn ends. */
    @Override
    public net.minecraft.world.entity.player.Inventory getInventory() {
        net.minecraft.world.entity.player.Inventory theirs = super.getInventory();
        if (having || bare || had != null) return theirs;
        net.minecraft.nbt.Tag tag = net.minecraft.world.level.HorizonAsk.tag("inventory " + horizonKey());
        if (!(tag instanceof net.minecraft.nbt.CompoundTag all)) return theirs;
        had = new net.minecraft.world.item.ItemStack[theirs.getContainerSize()];
        for (int i = 0; i < had.length; i++) {
            net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.parseOptional(net.minecraft.core.HorizonAccess.INSTANCE, all.getCompound(String.valueOf(i)));
            theirs.setItem(i, same(i, stack));
            had[i] = stack.copy();
        }
        theirs.selected = all.getInt("selected");
        net.minecraft.world.entity.HorizonEntities.touched(this);
        return theirs;
    }

    @Override
    public void horizonGivesBack() {
        if (hurtMarked) {
            hurtMarked = false;
            net.minecraft.world.phys.Vec3 now = getDeltaMovement();
            net.minecraft.world.entity.HorizonEntities.did("motion " + horizonKey() + " " + now.x + " " + now.y + " " + now.z);
        }
        if (had == null) return;
        net.minecraft.world.entity.player.Inventory theirs = super.getInventory();
        for (int i = 0; i < had.length; i++) {
            net.minecraft.world.item.ItemStack now = theirs.getItem(i);
            if (net.minecraft.world.item.ItemStack.matches(now, had[i])) continue;
            net.minecraft.world.entity.HorizonStack.give("setslot " + horizonKey() + " " + i, now);
            had[i] = now.copy();
        }
    }

    /** Horizon's again: nothing of it stays here. */
    @Override
    public void horizonEnds() {
        if (had == null) return;
        had = null;
        net.minecraft.world.entity.player.Inventory theirs = super.getInventory();
        keep(theirs);
        for (int i = 0; i < theirs.getContainerSize(); i++) theirs.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
        theirs.selected = 0;
    }

    /**
     * As they use something: what they have, each of their inventory's slots (null: nothing), and the one they hold; and once that has run
     * (`stacks` null), nothing any more: their inventory is Horizon's.
     */
    public void having(net.minecraft.world.item.ItemStack[] stacks, int selected) {
        if (had != null) {
            horizonGivesBack();
            had = null;
            keep(super.getInventory());
        } else if (having) {
            keep(super.getInventory());
        }
        having = true;
        for (int i = 0; i < getInventory().getContainerSize(); i++) getInventory().setItem(i, stacks == null || stacks[i] == null ? net.minecraft.world.item.ItemStack.EMPTY : same(i, stacks[i]));
        getInventory().selected = stacks == null ? 0 : selected;
        having = stacks != null;
    }

    @Override
    public net.minecraft.world.item.ItemStack getItemBySlot(net.minecraft.world.entity.EquipmentSlot slot) {
        if (!having && told()) {
            if (slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND && mainHand != null) return mainHand;
            if (slot == net.minecraft.world.entity.EquipmentSlot.OFFHAND && offHand != null) return offHand;
        }
        net.minecraft.world.item.ItemStack there = super.getItemBySlot(slot);
        if (!having && had == null) throw new UnsupportedOperationException("Horizon doesn't say what " + profile.getName() + " has for " + slot + " (horizon-port-neoforge)");
        return there;
    }

    @Override
    public void setItemSlot(net.minecraft.world.entity.EquipmentSlot slot, net.minecraft.world.item.ItemStack stack) {
        super.setItemSlot(slot, stack);
        if (!having && had == null) throw new UnsupportedOperationException("Horizon doesn't take what " + profile.getName() + " is given for " + slot + " (horizon-port-neoforge)");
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

    /** While a jump of theirs is told of: what moves them besides, which Horizon adds to the jump itself (HorizonEvents); null at any other time. */
    private net.minecraft.world.phys.Vec3 jumping;

    public net.minecraft.world.phys.Vec3 horizonMoves(Runnable told) {
        jumping = net.minecraft.world.phys.Vec3.ZERO;
        try {
            told.run();
            return jumping;
        } finally {
            jumping = null;
        }
    }

    /** How they go here since the mod's Java had them go so, in that turn; null else. */
    private net.minecraft.world.phys.Vec3 goes;
    private int since;

    @Override
    public net.minecraft.world.phys.Vec3 getDeltaMovement() {
        if (jumping != null) return jumping;
        return goes != null && since == net.minecraft.world.entity.HorizonEntities.era() ? goes : super.getDeltaMovement();
    }

    /** A player goes as their client has them go, which is told of it as the turn ends when it is to be (hurtMarked): by itself this changes nothing of that, as in the game. */
    @Override
    public void setDeltaMovement(net.minecraft.world.phys.Vec3 deltaMovement) {
        if (jumping != null) {
            jumping = deltaMovement;
            return;
        }
        this.goes = deltaMovement;
        this.since = net.minecraft.world.entity.HorizonEntities.era();
        net.minecraft.world.entity.HorizonEntities.touched(this);
    }

    /** The menu they have open that Horizon shows nothing of, its slots neither (HorizonScreens.alone): over no block of the mod's. */
    public net.minecraft.world.inventory.AbstractContainerMenu horizonAlone;
}
