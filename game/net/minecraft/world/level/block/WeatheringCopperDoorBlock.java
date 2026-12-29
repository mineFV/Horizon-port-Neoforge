package net.minecraft.world.level.block;

/** The stand-in for the game's WeatheringCopperDoorBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WeatheringCopperDoorBlock extends net.minecraft.world.level.block.DoorBlock implements net.minecraft.world.level.block.WeatheringCopper {
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.level.block.WeatheringCopper.WeatherState getAge;

    public WeatheringCopperDoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType p0, net.minecraft.world.level.block.WeatheringCopper.WeatherState p1, net.minecraft.world.level.block.state.BlockBehaviour.Properties p2) {
        super(p0, p2);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
        getAge = p1;
    }

    public net.minecraft.world.level.block.WeatheringCopper.WeatherState getAge() {
        return getAge;
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WeatheringCopperDoorBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperDoorBlock.codec");
    }

    protected boolean isRandomlyTicking(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperDoorBlock.isRandomlyTicking");
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperDoorBlock.randomTick");
    }
}
