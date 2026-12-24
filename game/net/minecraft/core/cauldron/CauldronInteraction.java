package net.minecraft.core.cauldron;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.HorizonRegistries;

/**
 * The stand-in for the game's CauldronInteraction: what using an item on a cauldron does, a map for each kind of cauldron
 * (their names, their items and what an item without one gets are a server's, observed: CauldronProbe). A mod adds its own;
 * the game's are Horizon's, and refuse when run here.
 */
public interface CauldronInteraction {
    Map<String, InteractionMap> INTERACTIONS = new Object2ObjectArrayMap<>();
    Codec<InteractionMap> CODEC = Codec.stringResolver(InteractionMap::name, INTERACTIONS::get);
    CauldronInteraction FILL_WATER = HorizonCauldrons.own("FILL_WATER");
    CauldronInteraction FILL_LAVA = HorizonCauldrons.own("FILL_LAVA");
    CauldronInteraction FILL_POWDER_SNOW = HorizonCauldrons.own("FILL_POWDER_SNOW");
    CauldronInteraction SHULKER_BOX = HorizonCauldrons.own("SHULKER_BOX");
    CauldronInteraction BANNER = HorizonCauldrons.own("BANNER");
    CauldronInteraction DYED_ITEM = HorizonCauldrons.own("DYED_ITEM");
    InteractionMap EMPTY = HorizonCauldrons.map("empty");
    InteractionMap WATER = HorizonCauldrons.map("water");
    InteractionMap LAVA = HorizonCauldrons.map("lava");
    InteractionMap POWDER_SNOW = HorizonCauldrons.map("powder_snow");

    /** A map of no item: one without its own is left to the block. */
    static InteractionMap newInteractionMap(String name) {
        Object2ObjectOpenHashMap<Item, CauldronInteraction> map = new Object2ObjectOpenHashMap<>();
        map.defaultReturnValue(HorizonCauldrons.NONE);
        InteractionMap made = new InteractionMap(name, map);
        INTERACTIONS.put(name, made);
        return made;
    }

    ItemInteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack);

    /** The three full buckets, which every cauldron takes. */
    static void addDefaultInteractions(Map<Item, CauldronInteraction> interactions) {
        interactions.put(HorizonRegistries.item("minecraft:lava_bucket"), FILL_LAVA);
        interactions.put(HorizonRegistries.item("minecraft:water_bucket"), FILL_WATER);
        interactions.put(HorizonRegistries.item("minecraft:powder_snow_bucket"), FILL_POWDER_SNOW);
    }

    record InteractionMap(String name, Map<Item, CauldronInteraction> map) {}
}
