package net.minecraft.world.item;

/** The stand-in for the game's DyeItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class DyeItem extends net.minecraft.world.item.Item implements net.minecraft.world.item.SignApplicator {
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.item.DyeColor getDyeColor;

    public DyeItem(net.minecraft.world.item.DyeColor p0, net.minecraft.world.item.Item.Properties p1) {
        super(p1);
        getDyeColor = p0;
    }

    public net.minecraft.world.InteractionResult interactLivingEntity(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.entity.LivingEntity p2, net.minecraft.world.InteractionHand p3) {
        if (horizonGames()) return super.interactLivingEntity(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.DyeItem.interactLivingEntity");
    }

    public static net.minecraft.world.item.DyeItem byColor(net.minecraft.world.item.DyeColor p0) {
        return (DyeItem) net.neoforged.neoforge.registries.HorizonRegistries.item("minecraft:" + p0.getName() + "_dye");
    }

    public net.minecraft.world.item.DyeColor getDyeColor() {
        return getDyeColor;
    }
}
