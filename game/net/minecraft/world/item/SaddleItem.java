package net.minecraft.world.item;

/** The stand-in for the game's SaddleItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SaddleItem extends net.minecraft.world.item.Item {

    public SaddleItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResult interactLivingEntity(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.entity.LivingEntity p2, net.minecraft.world.InteractionHand p3) {
        if (horizonGames()) return super.interactLivingEntity(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SaddleItem.interactLivingEntity");
    }
}
