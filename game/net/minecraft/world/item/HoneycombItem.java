package net.minecraft.world.item;

/** The stand-in for the game's HoneycombItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class HoneycombItem extends net.minecraft.world.item.Item implements net.minecraft.world.item.SignApplicator {

    public HoneycombItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HoneycombItem.useOn");
    }

    public static java.util.Optional<net.minecraft.world.level.block.state.BlockState> getWaxed(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HoneycombItem.getWaxed");
    }
}
