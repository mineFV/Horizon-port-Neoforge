package net.minecraft.world.item;

/** The stand-in for the game's DyeItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class DyeItem extends net.minecraft.world.item.Item implements net.minecraft.world.item.SignApplicator {

    public DyeItem(net.minecraft.world.item.DyeColor p0, net.minecraft.world.item.Item.Properties p1) {
        super(p1);
    }

    public net.minecraft.world.InteractionResult interactLivingEntity(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.entity.LivingEntity p2, net.minecraft.world.InteractionHand p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.DyeItem.interactLivingEntity");
    }

    public static net.minecraft.world.item.DyeItem byColor(net.minecraft.world.item.DyeColor p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.DyeItem.byColor");
    }

    public net.minecraft.world.item.DyeColor getDyeColor() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.DyeItem.getDyeColor");
    }
}
