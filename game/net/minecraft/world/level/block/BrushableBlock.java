package net.minecraft.world.level.block;

/** The stand-in for the game's BrushableBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BrushableBlock extends net.minecraft.world.level.block.BaseEntityBlock implements net.minecraft.world.level.block.Fallable {
    public static final int TICK_DELAY = 2;
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.level.block.Block getTurnsInto;

    public BrushableBlock(net.minecraft.world.level.block.Block p0, net.minecraft.sounds.SoundEvent p1, net.minecraft.sounds.SoundEvent p2, net.minecraft.world.level.block.state.BlockBehaviour.Properties p3) {
        super(p3);
        getTurnsInto = p0;
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.DUSTED);
    }

    public void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BrushableBlock.tick");
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BrushableBlock.newBlockEntity");
    }

    public net.minecraft.world.level.block.Block getTurnsInto() {
        return getTurnsInto;
    }

    public net.minecraft.sounds.SoundEvent getBrushSound() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BrushableBlock.getBrushSound");
    }

    public net.minecraft.sounds.SoundEvent getBrushCompletedSound() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BrushableBlock.getBrushCompletedSound");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.BrushableBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BrushableBlock.codec");
    }

    public net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BrushableBlock.updateShape");
    }

    public void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BrushableBlock.onPlace");
    }

    public void animateTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.animateTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BrushableBlock.animateTick");
    }

    public net.minecraft.world.level.block.RenderShape getRenderShape(net.minecraft.world.level.block.state.BlockState p0) {
        return net.minecraft.world.level.block.RenderShape.MODEL;
    }
}
