package net.minecraft.world.item;

/** The stand-in for the game's MobBucketItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class MobBucketItem extends net.minecraft.world.item.BucketItem {

    public MobBucketItem(net.minecraft.world.entity.EntityType<?> p0, net.minecraft.world.level.material.Fluid p1, net.minecraft.sounds.SoundEvent p2, net.minecraft.world.item.Item.Properties p3) {
        super(p1, p3);
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MobBucketItem.appendHoverText");
    }

    public void checkExtraContent(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.Level p1, net.minecraft.world.item.ItemStack p2, net.minecraft.core.BlockPos p3) {
        if (horizonGames()) {
            super.checkExtraContent(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MobBucketItem.checkExtraContent");
    }

    protected void playEmptySound(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.LevelAccessor p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MobBucketItem.playEmptySound");
    }
}
