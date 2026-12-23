package net.minecraft.world.item;

/**
 * The stand-in for the game's BucketItem: an item holding a fluid (`content`, public as NeoForge makes it), made from
 * its properties, its constructor adding nothing to them (observed in a server, probe/BlockItemProbe.java). Its extra
 * content is nothing, and emptying it without the stack is emptying it with none (observed); using it, emptying it or
 * filling it in the world refuses.
 */
public class BucketItem extends Item implements DispensibleContainerItem {
    public final net.minecraft.world.level.material.Fluid content;

    public BucketItem(net.minecraft.world.level.material.Fluid content, Item.Properties properties) {
        super(properties);
        this.content = content;
    }

    @Override
    public void checkExtraContent(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, ItemStack containerStack,
            net.minecraft.core.BlockPos pos) {
    }

    @Override
    public boolean emptyContents(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.phys.BlockHitResult result) {
        return emptyContents(player, level, pos, result, null);
    }

    @Override
    public boolean emptyContents(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.phys.BlockHitResult result, ItemStack container) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BucketItem.emptyContents");
    }

    /** The game's own way of using one is Horizon's: it goes on to it (HorizonBridge.usedItem), whatever a mod's own does before. */
    @Override
    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand usedHand) {
        return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(usedHand));
    }
}
