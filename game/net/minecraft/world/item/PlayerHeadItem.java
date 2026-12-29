package net.minecraft.world.item;

/** The stand-in for the game's PlayerHeadItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class PlayerHeadItem extends net.minecraft.world.item.StandingAndWallBlockItem {

    public PlayerHeadItem(net.minecraft.world.level.block.Block p0, net.minecraft.world.level.block.Block p1, net.minecraft.world.item.Item.Properties p2) {
        super(p0, p1, p2, (net.minecraft.core.Direction) null);
    }

    public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getName(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.PlayerHeadItem.getName");
    }

    public void verifyComponentsAfterLoad(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) {
            super.verifyComponentsAfterLoad(p0);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.PlayerHeadItem.verifyComponentsAfterLoad");
    }
}
