package net.minecraft.world.level.storage.loot.functions;

/** The stand-in for the game's LootItemFunction: what a loot table does to an item it gives. A mod's own, done by its Java (HorizonLoot). */
public interface LootItemFunction extends net.minecraft.world.level.storage.loot.LootContextUser,
        java.util.function.BiFunction<net.minecraft.world.item.ItemStack, net.minecraft.world.level.storage.loot.LootContext, net.minecraft.world.item.ItemStack> {

    LootItemFunctionType<? extends LootItemFunction> getType();

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static interface Builder {
    }
}
