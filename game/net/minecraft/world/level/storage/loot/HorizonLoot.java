package net.minecraft.world.level.storage.loot;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.Map;
import net.minecraft.HorizonRefused;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** Not the game's: a mod's own loot functions, done by its Java to the item a block of its own drops (HorizonBridge.packed): Horizon rolls the block's table without them. */
public final class HorizonLoot {
    private HorizonLoot() {}

    /** The stack once a function of the mod's own (`written`, as the loot table has it) is done to it, the broken block's `entity` what it may ask for. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ItemStack done(String written, ItemStack stack, BlockEntity entity, HolderLookup.Provider registries) {
        JsonObject json = JsonParser.parseString(written).getAsJsonObject();
        ResourceLocation id = ResourceLocation.parse(json.get("function").getAsString());
        Object kind = net.neoforged.neoforge.registries.HorizonRegistries.get(ResourceKey.create((ResourceKey) Registries.LOOT_FUNCTION_TYPE, id));
        if (!(kind instanceof LootItemFunctionType type)) throw HorizonRefused.of("the loot function " + id);
        LootItemFunction function = (LootItemFunction) type.codec().codec().parse(registries.createSerializationContext(JsonOps.INSTANCE), json).getOrThrow();
        ItemStack done = function.apply(stack, context(entity));
        if (done.getItem() != stack.getItem() || done.getCount() != stack.getCount()) throw HorizonRefused.of("a loot function that drops something else, " + id);
        return done;
    }

    private static LootContext context(BlockEntity entity) {
        net.minecraft.server.level.ServerLevel level = entity.getLevel() instanceof net.minecraft.server.level.ServerLevel server ? server : null;
        return new LootContext(new LootParams(level, new java.util.HashMap<>(Map.of(LootContextParams.BLOCK_ENTITY, entity)), Map.of(), 0.0F), level == null ? null : level.getRandom());
    }
}
