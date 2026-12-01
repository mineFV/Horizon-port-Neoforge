package net.minecraft.world.level.storage.loot.parameters;

/** The stand-in for the game's LootContextParams: the parameters a mod names, each under the game's name (observed). */
public class LootContextParams {
    public static final LootContextParam<net.minecraft.world.level.block.entity.BlockEntity> BLOCK_ENTITY =
            new LootContextParam<>(net.minecraft.resources.ResourceLocation.withDefaultNamespace("block_entity"));

    public LootContextParams() {}
}
