package net.minecraft.world.item;

/** The stand-in for the game's ItemFrameItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ItemFrameItem extends net.minecraft.world.item.HangingEntityItem {

    public ItemFrameItem(net.minecraft.world.entity.EntityType p0, net.minecraft.world.item.Item.Properties p1) {
        super(p0, p1);
    }

    protected boolean mayPlace(net.minecraft.world.entity.player.Player p0, net.minecraft.core.Direction p1, net.minecraft.world.item.ItemStack p2, net.minecraft.core.BlockPos p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ItemFrameItem.mayPlace");
    }
}
