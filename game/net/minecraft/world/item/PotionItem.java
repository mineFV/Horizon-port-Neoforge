package net.minecraft.world.item;

/** The stand-in for the game's PotionItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class PotionItem extends net.minecraft.world.item.Item {

    public PotionItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.PotionItem.use");
    }

    public int getUseDuration(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.PotionItem.getUseDuration");
    }

    public net.minecraft.world.item.UseAnim getUseAnimation(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.PotionItem.getUseAnimation");
    }

    public net.minecraft.world.item.ItemStack finishUsingItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.LivingEntity p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.PotionItem.finishUsingItem");
    }

    public java.lang.String getDescriptionId(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.PotionItem.getDescriptionId");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.PotionItem.appendHoverText");
    }

    public net.minecraft.world.item.ItemStack getDefaultInstance() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.PotionItem.getDefaultInstance");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.PotionItem.useOn");
    }
}
