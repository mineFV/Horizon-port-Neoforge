package net.minecraft.world.item;

/** The stand-in for the game's MapItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class MapItem extends net.minecraft.world.item.ComplexItem {
    public static final int IMAGE_WIDTH = 128;
    public static final int IMAGE_HEIGHT = 128;

    public MapItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public static net.minecraft.world.item.ItemStack create(net.minecraft.world.level.Level p0, int p1, int p2, byte p3, boolean p4, boolean p5) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MapItem.create");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MapItem.appendHoverText");
    }

    public net.minecraft.network.protocol.Packet<?> getUpdatePacket(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.player.Player p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MapItem.getUpdatePacket");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MapItem.useOn");
    }

    public void inventoryTick(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.Entity p2, int p3, boolean p4) {
        if (horizonGames()) {
            super.inventoryTick(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MapItem.inventoryTick");
    }

    public void onCraftedPostProcess(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1) {
        if (horizonGames()) {
            super.onCraftedPostProcess(p0, p1);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MapItem.onCraftedPostProcess");
    }

    public static net.minecraft.network.chat.Component getTooltipForId(net.minecraft.world.level.saveddata.maps.MapId p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MapItem.getTooltipForId");
    }

    public static void lockMap(net.minecraft.world.level.Level p0, net.minecraft.world.item.ItemStack p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MapItem.lockMap");
    }

    public static void renderBiomePreviewMap(net.minecraft.server.level.ServerLevel p0, net.minecraft.world.item.ItemStack p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MapItem.renderBiomePreviewMap");
    }
}
