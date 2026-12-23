package net.minecraft.world.item.context;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/** The stand-in for the game's BlockPlaceContext: a block about to be placed where a player clicked: there, when what is there is replaced, else beside it (observed: probe/PlacingProbe). */
public class BlockPlaceContext extends UseOnContext {
    private final BlockPos relativePos;
    protected boolean replaceClicked = true;

    public BlockPlaceContext(Player player, InteractionHand hand, ItemStack itemStack, BlockHitResult hitResult) {
        this(player.level(), player, hand, itemStack, hitResult);
    }

    public BlockPlaceContext(UseOnContext context) {
        this(context.getLevel(), context.getPlayer(), context.getHand(), context.getItemInHand(), context.horizonHit());
    }

    protected BlockPlaceContext(Level level, Player player, InteractionHand hand, ItemStack itemStack, BlockHitResult hitResult) {
        super(level, player, hand, itemStack, hitResult);
        this.relativePos = hitResult.getBlockPos().relative(hitResult.getDirection());
        this.replaceClicked = level.getBlockState(hitResult.getBlockPos()).canBeReplaced(this);
    }

    /** One as if that block were clicked on its face `direction`, in its middle. */
    public static BlockPlaceContext at(BlockPlaceContext context, BlockPos pos, Direction direction) {
        return new BlockPlaceContext(context.getLevel(), context.getPlayer(), context.getHand(), context.getItemInHand(), new BlockHitResult(new net.minecraft.world.phys.Vec3(pos.getX() + 0.5 + direction.getStepX() * 0.5,
                pos.getY() + 0.5 + direction.getStepY() * 0.5, pos.getZ() + 0.5 + direction.getStepZ() * 0.5), direction, pos, false));
    }

    @Override
    public BlockPos getClickedPos() {
        return replaceClicked ? super.getClickedPos() : relativePos;
    }

    public boolean canPlace() {
        return replaceClicked || getLevel().getBlockState(getClickedPos()).canBeReplaced(this);
    }

    public boolean replacingClickedOnBlock() {
        return replaceClicked;
    }

    /** The one of the six the player looks at most. */
    public Direction getNearestLookingDirection() {
        return Direction.orderedByNearest(getPlayer())[0];
    }

    public Direction getNearestLookingVerticalDirection() {
        return getPlayer().getXRot() < 0 ? Direction.UP : Direction.DOWN;
    }

    /** The six from the one the player looks at most; the clicked block's face first when nothing there is replaced. */
    public Direction[] getNearestLookingDirections() {
        Direction[] all = Direction.orderedByNearest(getPlayer());
        if (replaceClicked) return all;
        Direction into = getClickedFace().getOpposite();
        int at = 0;
        while (at < all.length && all[at] != into) at++;
        if (at > 0) {
            System.arraycopy(all, 0, all, 1, at);
            all[0] = into;
        }
        return all;
    }
}
