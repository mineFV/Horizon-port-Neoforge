package net.minecraft.world.item;

/** The stand-in for the game's HangingEntityItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class HangingEntityItem extends net.minecraft.world.item.Item {

    public HangingEntityItem(net.minecraft.world.entity.EntityType p0, net.minecraft.world.item.Item.Properties p1) {
        super(p1);
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HangingEntityItem.appendHoverText");
    }

    protected boolean mayPlace(net.minecraft.world.entity.player.Player p0, net.minecraft.core.Direction p1, net.minecraft.world.item.ItemStack p2, net.minecraft.core.BlockPos p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HangingEntityItem.mayPlace");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HangingEntityItem.useOn");
    }
}
