package net.neoforged.neoforge.capabilities;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * Not NeoForge's: the capabilities made, one for each name and kind, and the event that registers their providers,
 * which the bridge fires on the mod's bus once it is loaded (HorizonBridge.capabilities).
 */
public final class HorizonCapabilities {
    private HorizonCapabilities() {}

    private static final Map<String, BaseCapability<?, ?>> MADE = new LinkedHashMap<>();

    /** The capability of a kind ("block", "item", "entity") and name: the one made first, or the one maker makes now. */
    @SuppressWarnings("unchecked")
    static synchronized <K extends BaseCapability<?, ?>> K made(String kind, ResourceLocation name, Class<?> type, Class<?> context, java.util.function.Supplier<K> maker) {
        String key = kind + " " + name;
        BaseCapability<?, ?> old = MADE.get(key);
        if (old != null) {
            // Observed: the type class is checked first, then the context class.
            if (old.typeClass() != type) throw new IllegalStateException("Attempted to register capability " + name + " with existing type class " + old.typeClass() + " != " + type);
            if (old.contextClass() != context) throw new IllegalStateException("Attempted to register capability " + name + " with existing context class " + old.contextClass() + " != " + context);
            return (K) old;
        }
        K made = maker.get();
        MADE.put(key, made);
        return made;
    }

    /** Those of a kind, in the order they were made. */
    @SuppressWarnings("unchecked")
    static synchronized <K> List<K> all(Class<K> kind) {
        List<K> out = new ArrayList<>();
        for (BaseCapability<?, ?> c : MADE.values()) if (kind.isInstance(c)) out.add((K) c);
        return out;
    }

    /**
     * What NeoForge itself gives for an item no mod's provider gave anything for: a bucket as a fluid container
     * (FluidBucketWrapper), the game's empty, water and lava ones, milk's once a mod asked for it as a fluid, and a mod's of
     * the game's own class (observed on every item of a server with Mekanism, essais' explore Buckets, and BucketProbe).
     * Not here: the shulker boxes' items as item handlers (no mod's code asks them for one yet).
     */
    @SuppressWarnings("unchecked")
    static <T> T neoForges(ItemCapability<T, ?> capability, net.minecraft.world.item.ItemStack stack) {
        if (capability != Capabilities.FluidHandler.ITEM || stack.isEmpty()) return null;
        net.minecraft.world.item.Item item = stack.getItem();
        boolean bucket = item.getClass() == net.minecraft.world.item.BucketItem.class
                || net.neoforged.neoforge.common.NeoForgeMod.horizonMilkFluid() && item == net.neoforged.neoforge.registries.HorizonRegistries.item("minecraft:milk_bucket");
        return bucket ? (T) new net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper(stack) : null;
    }

    /**
     * What NeoForge itself gives for an entity no mod's provider gave anything for (observed on each type: essais' explore Entities):
     * all a player has; what a living entity holds and wears; not modelled, what a horse carries, a boat or a minecart holds.
     */
    @SuppressWarnings("unchecked")
    static <T> T neoForges(EntityCapability<T, ?> capability, net.minecraft.world.entity.Entity entity) {
        boolean items = capability == Capabilities.ItemHandler.ENTITY;
        if (!items && capability != Capabilities.ItemHandler.ENTITY_AUTOMATION) return null;
        if (entity instanceof net.minecraft.world.Container) throw new UnsupportedOperationException("what " + entity.getType() + " holds isn't modelled (horizon-port-neoforge)");
        if (!items) return null;
        if (entity instanceof net.minecraft.world.entity.player.Player player) return (T) new net.neoforged.neoforge.items.wrapper.PlayerInvWrapper(player.getInventory());
        if (!(entity instanceof net.minecraft.world.entity.LivingEntity living)) return null;
        if (HORSES.contains(net.minecraft.world.entity.EntityType.getKey(entity.getType()).toString())) throw new UnsupportedOperationException("what " + entity.getType() + " carries isn't modelled (horizon-port-neoforge)");
        return (T) new net.neoforged.neoforge.items.wrapper.CombinedInvWrapper(new net.neoforged.neoforge.items.wrapper.EntityHandsInvWrapper(living), new net.neoforged.neoforge.items.wrapper.EntityArmorInvWrapper(living));
    }

    /** The game's horses: their own inventory is what they give. */
    private static final java.util.Set<String> HORSES = java.util.Set.of("minecraft:camel", "minecraft:donkey", "minecraft:horse", "minecraft:llama", "minecraft:mule", "minecraft:skeleton_horse", "minecraft:trader_llama",
            "minecraft:zombie_horse");

    /**
     * What NeoForge itself gives for a block that isn't the mod's and that no mod's provider gave anything for: the items of a container of the game's (or another mod's), a cauldron's fluid; and what
     * another mod's own provider gives, which here is another program's: its energy, its tanks. On a client's level none is asked for: what it shows of them is its server's to say.
     */
    @SuppressWarnings("unchecked")
    static <T> T neoForges(BlockCapability<T, ?> capability, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, Object side) {
        if (level.isClientSide || state.isAir() || !state.getBlock().horizonOther()) return null;
        if (capability == Capabilities.ItemHandler.BLOCK) return (T) HorizonBlockItems.of(level, pos, (net.minecraft.core.Direction) side);
        boolean fluids = capability == Capabilities.FluidHandler.BLOCK, games = "minecraft".equals(state.getBlock().horizonId().getNamespace());
        if (fluids && games) return (T) HorizonCauldronFluids.of(level, pos, state);
        if (games || !fluids && capability != Capabilities.EnergyStorage.BLOCK) return null;
        return (T) (fluids ? HorizonBlockFluids.of(level, pos, (net.minecraft.core.Direction) side) : HorizonBlockEnergy.of(level, pos, (net.minecraft.core.Direction) side));
    }

    /** A new event of registration, for the bridge to fire. */
    public static RegisterCapabilitiesEvent event() {
        return new RegisterCapabilitiesEvent();
    }
}
