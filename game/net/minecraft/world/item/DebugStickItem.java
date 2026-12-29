package net.minecraft.world.item;

/** The stand-in for the game's DebugStickItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class DebugStickItem extends net.minecraft.world.item.Item {

    public DebugStickItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.DebugStickItem.useOn");
    }

    public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3) {
        if (horizonGames()) return super.canAttackBlock(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.DebugStickItem.canAttackBlock");
    }
}
