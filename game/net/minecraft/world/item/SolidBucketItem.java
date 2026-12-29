package net.minecraft.world.item;

/** The stand-in for the game's SolidBucketItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SolidBucketItem extends net.minecraft.world.item.BlockItem implements net.minecraft.world.item.DispensibleContainerItem {

    public SolidBucketItem(net.minecraft.world.level.block.Block p0, net.minecraft.sounds.SoundEvent p1, net.minecraft.world.item.Item.Properties p2) {
        super(p0, p2);
    }

    public java.lang.String getDescriptionId() {
        if (horizonGames()) return super.getDescriptionId();
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SolidBucketItem.getDescriptionId");
    }

    protected net.minecraft.sounds.SoundEvent getPlaceSound(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SolidBucketItem.getPlaceSound");
    }

    protected net.minecraft.sounds.SoundEvent getPlaceSound(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SolidBucketItem.getPlaceSound");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SolidBucketItem.useOn");
    }

    public boolean emptyContents(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.BlockHitResult p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SolidBucketItem.emptyContents");
    }
}
