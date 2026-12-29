package net.minecraft.world.item;

/** The stand-in for the game's CompassItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class CompassItem extends net.minecraft.world.item.Item {

    public CompassItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public java.lang.String getDescriptionId(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getDescriptionId(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CompassItem.getDescriptionId");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CompassItem.useOn");
    }

    public void inventoryTick(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.Entity p2, int p3, boolean p4) {
        if (horizonGames()) {
            super.inventoryTick(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CompassItem.inventoryTick");
    }

    public boolean isFoil(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.isFoil(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CompassItem.isFoil");
    }

    public static net.minecraft.core.GlobalPos getSpawnPosition(net.minecraft.world.level.Level p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CompassItem.getSpawnPosition");
    }
}
