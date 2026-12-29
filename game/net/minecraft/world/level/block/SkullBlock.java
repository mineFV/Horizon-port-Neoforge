package net.minecraft.world.level.block;

/** The stand-in for the game's SkullBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SkullBlock extends net.minecraft.world.level.block.AbstractSkullBlock {
    public static final int MAX = 15;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty ROTATION = net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16;

    public SkullBlock(net.minecraft.world.level.block.SkullBlock.Type p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p0, p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        super.createBlockStateDefinition(p0);
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return p0.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16, p1.rotate(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16), 16));
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return p0.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16, p1.mirror(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16), 16));
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.SkullBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SkullBlock.codec");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SkullBlock.getStateForPlacement");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getOcclusionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getOcclusionShape(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SkullBlock.getOcclusionShape");
    }

    public interface Type extends net.minecraft.util.StringRepresentable {

    }

    public enum Types implements SkullBlock.Type {
        SKELETON("skeleton"), WITHER_SKELETON("wither_skeleton"), PLAYER("player"), ZOMBIE("zombie"), CREEPER("creeper"), PIGLIN("piglin"), DRAGON("dragon");

        private final String name;

        Types(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
