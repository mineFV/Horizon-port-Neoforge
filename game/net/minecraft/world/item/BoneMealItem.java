package net.minecraft.world.item;

/** The stand-in for the game's BoneMealItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BoneMealItem extends net.minecraft.world.item.Item {
    public static final int GRASS_SPREAD_WIDTH = 3;
    public static final int GRASS_SPREAD_HEIGHT = 1;
    public static final int GRASS_COUNT_MULTIPLIER = 3;

    public BoneMealItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BoneMealItem.useOn");
    }

    public static boolean growCrop(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BoneMealItem.growCrop");
    }

    public static void addGrowthParticles(net.minecraft.world.level.LevelAccessor p0, net.minecraft.core.BlockPos p1, int p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BoneMealItem.addGrowthParticles");
    }

    public static boolean applyBonemeal(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BoneMealItem.applyBonemeal");
    }

    public static boolean growWaterPlant(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BoneMealItem.growWaterPlant");
    }
}
