package net.minecraft.world.level.block;

/** The stand-in for the game's WeatheringCopperStairBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WeatheringCopperStairBlock extends net.minecraft.world.level.block.StairBlock implements net.minecraft.world.level.block.WeatheringCopper {
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.level.block.WeatheringCopper.WeatherState getAge;

    public WeatheringCopperStairBlock(net.minecraft.world.level.block.WeatheringCopper.WeatherState p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.block.state.BlockBehaviour.Properties p2) {
        super(p1, p2);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.Half.BOTTOM).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
        getAge = p0;
    }

    public net.minecraft.world.level.block.WeatheringCopper.WeatherState getAge() {
        return getAge;
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WeatheringCopperStairBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperStairBlock.codec");
    }

    protected boolean isRandomlyTicking(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperStairBlock.isRandomlyTicking");
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperStairBlock.randomTick");
    }
}
