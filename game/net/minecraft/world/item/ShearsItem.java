package net.minecraft.world.item;

/** The stand-in for the game's ShearsItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ShearsItem extends net.minecraft.world.item.Item {

    public ShearsItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResult interactLivingEntity(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.entity.LivingEntity p2, net.minecraft.world.InteractionHand p3) {
        if (horizonGames()) return super.interactLivingEntity(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShearsItem.interactLivingEntity");
    }

    public boolean canPerformAction(net.minecraft.world.item.ItemStack p0, net.neoforged.neoforge.common.ItemAbility p1) {
        if (horizonGames()) return super.canPerformAction(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShearsItem.canPerformAction");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShearsItem.useOn");
    }

    public boolean mineBlock(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.core.BlockPos p3, net.minecraft.world.entity.LivingEntity p4) {
        if (horizonGames()) return super.mineBlock(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShearsItem.mineBlock");
    }

    public static net.minecraft.world.item.component.Tool createToolProperties() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ShearsItem.createToolProperties");
    }
}
