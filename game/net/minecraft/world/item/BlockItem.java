package net.minecraft.world.item;

import net.minecraft.world.level.block.Block;

/**
 * The stand-in for the game's BlockItem: an item that stands for a block, which a block then gives as its item
 * (Item.BY_BLOCK, filled when the item is registered: HorizonRegistries). Placing it in a world is Horizon's.
 */
public class BlockItem extends Item {
    private final Block block;

    public BlockItem(Block block, Item.Properties properties) {
        super(properties);
        this.block = block;
    }

    public Block getBlock() {
        return block;
    }

    /** A block item's own lines in its tooltip: the game's are Horizon's, so asking them refuses (as Item's). */
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, java.util.List<net.minecraft.network.chat.Component> tooltip, TooltipFlag flag) {
        throw new UnsupportedOperationException("a block item's own tooltip is Horizon's: appendHoverText (horizon-port-neoforge)");
    }

    /** Observed (`standins --horizon-src`): its block's, unless it is the game's and its own was given. */
    @Override
    public String getDescriptionId() {
        String given = horizonGivenName();
        return given != null ? given : block.getDescriptionId();
    }

    /** Observed: its block to it. */
    public void registerBlocks(java.util.Map<Block, Item> blockToItemMap, Item item) {
        blockToItemMap.put(block, item);
    }

    public void removeFromBlockToItemMap(java.util.Map<Block, Item> blockToItemMap, Item item) {
        blockToItemMap.remove(block);
    }

    /** Placing its block is Horizon's: it goes on to it (HorizonBridge.usedItem), whatever a mod's own does before. */
    @Override
    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
        return net.minecraft.world.InteractionResult.PASS;
    }
}
