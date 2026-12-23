package com.example.counter;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * An item with code of its own for each way a player uses one: before the block it is used on, refused to one who crouches; on a counter,
 * which it adds five seconds to and is used up by, telling them; in the air, giving them another of it, and counting it (Tallied). A block is used all the same
 * by one who crouches with it.
 */
public class TallyItem extends Item {
    public TallyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return context.isSecondaryUseActive() ? InteractionResult.FAIL : InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof CounterBlockEntity counter)) return InteractionResult.PASS;
        counter.add(5);
        context.getItemInHand().shrink(1);
        player.displayClientMessage(Component.literal("now " + counter.seconds()), true);
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.getInventory().add(new ItemStack(this, 2));
        Tallied.again(player, "in the air");
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, Player player) {
        return true;
    }
}
