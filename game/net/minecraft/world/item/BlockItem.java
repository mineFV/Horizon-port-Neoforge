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

    /** Its item's lines in a tooltip, then its block's (observed: VirtualsProbe). */
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, java.util.List<net.minecraft.network.chat.Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        getBlock().appendHoverText(stack, context, tooltip, flag);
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

    /** Used on a block, it places its own. */
    @Override
    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
        return place(new net.minecraft.world.item.context.BlockPlaceContext(context));
    }

    /**
     * As the game's own way of using one does: where its block can go it is Horizon that puts it there, which this turn's answer then leaves it to (HorizonBridge.usedItem: `places`); where it can't, as the
     * game says.
     */
    public net.minecraft.world.InteractionResult place(net.minecraft.world.item.context.BlockPlaceContext context) {
        if (!context.canPlace()) return net.minecraft.world.InteractionResult.FAIL;
        net.minecraft.world.item.context.BlockPlaceContext there = updatePlacementContext(context);
        net.minecraft.world.level.block.state.BlockState state = there == null ? null : getPlacementState(there);
        if (state == null) return net.minecraft.world.InteractionResult.FAIL;
        // What else a mod's own looks at before it puts it there (room for a large one).
        trying = true;
        try {
            if (!placeBlock(there, state)) return net.minecraft.world.InteractionResult.FAIL;
        } finally {
            trying = false;
        }
        net.minecraft.world.level.block.entity.HorizonBridge.places(there.getClickedPos(), state);
        return net.minecraft.world.InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    public net.minecraft.world.item.context.BlockPlaceContext updatePlacementContext(net.minecraft.world.item.context.BlockPlaceContext context) {
        return context;
    }

    /** The state its block is put there in; null where it can't be. */
    protected net.minecraft.world.level.block.state.BlockState getPlacementState(net.minecraft.world.item.context.BlockPlaceContext context) {
        net.minecraft.world.level.block.state.BlockState state = getBlock().getStateForPlacement(context);
        return state != null && canPlace(context, state) ? state : null;
    }

    /** Whether its block goes there: when it stays there, and no one is in its way (observed: probe/ShownProbe). */
    protected boolean canPlace(net.minecraft.world.item.context.BlockPlaceContext context, net.minecraft.world.level.block.state.BlockState state) {
        net.minecraft.world.entity.player.Player player = context.getPlayer();
        net.minecraft.world.phys.shapes.CollisionContext who = player == null ? net.minecraft.world.phys.shapes.CollisionContext.empty() : net.minecraft.world.phys.shapes.CollisionContext.of(player);
        return (!mustSurvive() || state.canSurvive(context.getLevel(), context.getClickedPos())) && context.getLevel().isUnobstructed(state, context.getClickedPos(), who);
    }

    protected boolean mustSurvive() {
        return true;
    }

    /** Whether it is asked only whether its block could be put there: it is Horizon that does it. */
    private static boolean trying;

    /** Its block put there, the blocks around and the clients told, drawn at once. */
    protected boolean placeBlock(net.minecraft.world.item.context.BlockPlaceContext context, net.minecraft.world.level.block.state.BlockState state) {
        if (trying) return true;
        return context.getLevel().setBlock(context.getClickedPos(), state, 11);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public boolean canFitInsideContainerItems() {
        return super.canFitInsideContainerItems();
    }

    @Override
    public void onDestroyed(net.minecraft.world.entity.item.ItemEntity a0) {
        super.onDestroyed(a0);
    }

    /** Its block's (observed: LoadProbe). */
    @Override
    public net.minecraft.world.flag.FeatureFlagSet requiredFeatures() {
        return getBlock().requiredFeatures();
    }
}
