package net.minecraft.world.level.block;

/** The stand-in for the game's WeatheringCopperBulbBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WeatheringCopperBulbBlock extends net.minecraft.world.level.block.CopperBulbBlock implements net.minecraft.world.level.block.WeatheringCopper {
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.level.block.WeatheringCopper.WeatherState getAge;

    public WeatheringCopperBulbBlock(net.minecraft.world.level.block.WeatheringCopper.WeatherState p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
        getAge = p0;
    }

    public net.minecraft.world.level.block.WeatheringCopper.WeatherState getAge() {
        return getAge;
    }

    protected com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WeatheringCopperBulbBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperBulbBlock.codec");
    }

    protected boolean isRandomlyTicking(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperBulbBlock.isRandomlyTicking");
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperBulbBlock.randomTick");
    }
}
