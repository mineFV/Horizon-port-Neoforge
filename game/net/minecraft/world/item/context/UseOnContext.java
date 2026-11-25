package net.minecraft.world.item.context;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class UseOnContext {
    public UseOnContext(net.minecraft.world.entity.player.Player p0, net.minecraft.world.InteractionHand p1, net.minecraft.world.phys.BlockHitResult p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.context.UseOnContext.<init>");
    }
    protected UseOnContext(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2, net.minecraft.world.item.ItemStack p3, net.minecraft.world.phys.BlockHitResult p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.context.UseOnContext.<init>");
    }
    public net.minecraft.world.phys.Vec3 getClickLocation() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.context.UseOnContext.getClickLocation");
    }
    public net.minecraft.core.Direction getClickedFace() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.context.UseOnContext.getClickedFace");
    }
    public net.minecraft.core.BlockPos getClickedPos() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.context.UseOnContext.getClickedPos");
    }
    public net.minecraft.world.InteractionHand getHand() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.context.UseOnContext.getHand");
    }
    public net.minecraft.world.item.ItemStack getItemInHand() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.context.UseOnContext.getItemInHand");
    }
    public net.minecraft.world.level.Level getLevel() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.context.UseOnContext.getLevel");
    }
    public net.minecraft.world.entity.player.Player getPlayer() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.context.UseOnContext.getPlayer");
    }
    public boolean isInside() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.context.UseOnContext.isInside");
    }
}
