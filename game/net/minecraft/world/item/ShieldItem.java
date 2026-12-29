package net.minecraft.world.item;

/** The stand-in for the game's ShieldItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ShieldItem extends net.minecraft.world.item.Item implements net.minecraft.world.item.Equipable {
    public static final int EFFECTIVE_BLOCK_DELAY = 5;
    public static final float MINIMUM_DURABILITY_DAMAGE = 3.0F;

    public ShieldItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShieldItem.use");
    }

    public int getUseDuration(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1) {
        if (horizonGames()) return super.getUseDuration(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShieldItem.getUseDuration");
    }

    public net.minecraft.world.item.UseAnim getUseAnimation(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getUseAnimation(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShieldItem.getUseAnimation");
    }

    public net.minecraft.world.entity.EquipmentSlot getEquipmentSlot() {
        return net.minecraft.world.entity.EquipmentSlot.OFFHAND;
    }

    public java.lang.String getDescriptionId(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getDescriptionId(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShieldItem.getDescriptionId");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShieldItem.appendHoverText");
    }

    public boolean canPerformAction(net.minecraft.world.item.ItemStack p0, net.neoforged.neoforge.common.ItemAbility p1) {
        if (horizonGames()) return super.canPerformAction(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShieldItem.canPerformAction");
    }

    public boolean isValidRepairItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1) {
        if (horizonGames()) return super.isValidRepairItem(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShieldItem.isValidRepairItem");
    }
}
