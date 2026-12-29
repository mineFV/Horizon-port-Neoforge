package net.minecraft.world.level.block;

/** The stand-in for the game's WeatheringCopperTrapDoorBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WeatheringCopperTrapDoorBlock extends net.minecraft.world.level.block.TrapDoorBlock implements net.minecraft.world.level.block.WeatheringCopper {
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.level.block.WeatheringCopper.WeatherState getAge;

    public WeatheringCopperTrapDoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType p0, net.minecraft.world.level.block.WeatheringCopper.WeatherState p1, net.minecraft.world.level.block.state.BlockBehaviour.Properties p2) {
        super(p0, p2);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.Half.BOTTOM).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
        getAge = p1;
    }

    public net.minecraft.world.level.block.WeatheringCopper.WeatherState getAge() {
        return getAge;
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WeatheringCopperTrapDoorBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperTrapDoorBlock.codec");
    }

    protected boolean isRandomlyTicking(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperTrapDoorBlock.isRandomlyTicking");
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeatheringCopperTrapDoorBlock.randomTick");
    }
}
