package net.minecraft.world.level.block;

/** The stand-in for the game's NoteBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class NoteBlock extends net.minecraft.world.level.block.Block {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.NoteBlockInstrument> INSTRUMENT = net.minecraft.world.level.block.state.properties.BlockStateProperties.NOTEBLOCK_INSTRUMENT;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty POWERED = net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty NOTE = net.minecraft.world.level.block.state.properties.BlockStateProperties.NOTE;
    public static final int NOTE_VOLUME = 3;

    public NoteBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.NOTE, net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, net.minecraft.world.level.block.state.properties.BlockStateProperties.NOTEBLOCK_INSTRUMENT);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.NoteBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NoteBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NoteBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NoteBlock.getStateForPlacement");
    }

    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3, net.minecraft.core.BlockPos p4, boolean p5) {
        if (horizonOther()) {
            super.neighborChanged(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NoteBlock.neighborChanged");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NoteBlock.useWithoutItem");
    }

    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3, net.minecraft.world.entity.player.Player p4, net.minecraft.world.InteractionHand p5, net.minecraft.world.phys.BlockHitResult p6) {
        if (horizonOther()) return super.useItemOn(p0, p1, p2, p3, p4, p5, p6);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NoteBlock.useItemOn");
    }

    protected boolean triggerEvent(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, int p3, int p4) {
        if (horizonOther()) return super.triggerEvent(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NoteBlock.triggerEvent");
    }

    protected void attack(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3) {
        if (horizonOther()) {
            super.attack(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NoteBlock.attack");
    }

    public static float getPitchFromNote(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NoteBlock.getPitchFromNote");
    }
}
