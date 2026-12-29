package net.minecraft.world.item;

/** The stand-in for the game's BrushItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BrushItem extends net.minecraft.world.item.Item {
    public static final int ANIMATION_DURATION = 10;

    public BrushItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public void onUseTick(net.minecraft.world.level.Level p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.item.ItemStack p2, int p3) {
        if (horizonGames()) {
            super.onUseTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BrushItem.onUseTick");
    }

    public int getUseDuration(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1) {
        if (horizonGames()) return super.getUseDuration(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BrushItem.getUseDuration");
    }

    public net.minecraft.world.item.UseAnim getUseAnimation(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getUseAnimation(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BrushItem.getUseAnimation");
    }

    public boolean canPerformAction(net.minecraft.world.item.ItemStack p0, net.neoforged.neoforge.common.ItemAbility p1) {
        if (horizonGames()) return super.canPerformAction(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BrushItem.canPerformAction");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BrushItem.useOn");
    }
}
