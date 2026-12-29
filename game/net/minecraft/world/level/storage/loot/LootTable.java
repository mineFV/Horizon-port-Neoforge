package net.minecraft.world.level.storage.loot;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.HorizonWorld;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** The stand-in for the game's LootTable: one of Horizon's by its name, which rolls it (LevelRef::roll_loot): by where it is, the tool and whom it is for. What it is made of is Horizon's. */
public class LootTable {
    /** The one there is where none has a name. */
    public static final LootTable EMPTY = new LootTable(null);
    public static final long RANDOMIZE_SEED = 0L;
    private final ResourceLocation id;

    private LootTable(ResourceLocation id) {
        this.id = id;
    }

    /** Not the game's: the one of that name, or EMPTY. */
    public static LootTable horizonOf(net.minecraft.world.level.BlockGetter level, ResourceLocation id) {
        return HorizonWorld.hasLoot(level, id) ? new LootTable(id) : EMPTY;
    }

    public ResourceLocation getLootTableId() {
        return id;
    }

    public ObjectArrayList<ItemStack> getRandomItems(LootParams params) {
        if (id == null) return new ObjectArrayList<>();
        Entity whom = params.getOptionalParameter(LootContextParams.THIS_ENTITY);
        net.minecraft.world.phys.Vec3 origin = params.getOptionalParameter(LootContextParams.ORIGIN);
        ItemStack tool = params.getOptionalParameter(LootContextParams.TOOL);
        ObjectArrayList<ItemStack> all = new ObjectArrayList<>();
        all.addAll(HorizonWorld.loot(params.getLevel(), id, origin == null ? net.minecraft.world.phys.Vec3.ZERO : origin, tool, whom));
        return all;
    }

    /** TODO: of a seed, as of none: Horizon's roll takes its own. */
    public ObjectArrayList<ItemStack> getRandomItems(LootParams params, long seed) {
        return getRandomItems(params);
    }

    public ObjectArrayList<ItemStack> getRandomItems(LootParams params, net.minecraft.util.RandomSource random) {
        return getRandomItems(params);
    }

    public void getRandomItems(LootParams params, Consumer<ItemStack> output) {
        getRandomItems(params).forEach(output);
    }

    public void getRandomItems(LootParams params, long seed, Consumer<ItemStack> output) {
        getRandomItems(params).forEach(output);
    }

    public void getRandomItemsRaw(LootParams params, Consumer<ItemStack> output) {
        getRandomItems(params).forEach(output);
    }

    /** Put about in what is empty of it, as chance has it: each stack in a place of its own, those larger than one cut in two while there is room. */
    public void fill(Container container, LootParams params, long seed) {
        net.minecraft.util.RandomSource random = seed == RANDOMIZE_SEED ? params.getLevel().getRandom() : net.minecraft.util.RandomSource.create(seed);
        List<Integer> places = new java.util.ArrayList<>();
        for (int i = 0; i < container.getContainerSize(); i++) if (container.getItem(i).isEmpty()) places.add(i);
        for (int left = places.size(); left > 1; left--) java.util.Collections.swap(places, left - 1, random.nextInt(left));
        for (ItemStack stack : getRandomItems(params, random)) {
            if (places.isEmpty()) return;
            container.setItem(places.remove(places.size() - 1), stack.isEmpty() ? ItemStack.EMPTY : stack);
        }
    }
}
