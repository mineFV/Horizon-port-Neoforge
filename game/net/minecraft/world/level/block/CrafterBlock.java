package net.minecraft.world.level.block;

/** The stand-in for the game's CrafterBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class CrafterBlock extends net.minecraft.world.level.block.BaseEntityBlock {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty CRAFTING = net.minecraft.world.level.block.state.properties.BlockStateProperties.CRAFTING;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty TRIGGERED = net.minecraft.world.level.block.state.properties.BlockStateProperties.TRIGGERED;

    public CrafterBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.CRAFTING, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ORIENTATION, net.minecraft.core.FrontAndTop.NORTH_UP).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.TRIGGERED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.ORIENTATION, net.minecraft.world.level.block.state.properties.BlockStateProperties.TRIGGERED, net.minecraft.world.level.block.state.properties.BlockStateProperties.CRAFTING);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        if (horizonOther()) return super.rotate(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.rotate");
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.tick");
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        if (horizonOther()) return super.mirror(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.mirror");
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.newBlockEntity");
    }

    protected com.mojang.serialization.MapCodec<net.minecraft.world.level.block.CrafterBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.codec");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.getStateForPlacement");
    }

    public void setPlacedBy(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.LivingEntity p3, net.minecraft.world.item.ItemStack p4) {
        if (horizonOther()) {
            super.setPlacedBy(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.setPlacedBy");
    }

    public net.minecraft.world.level.block.entity.BlockEntityTicker getTicker(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.block.entity.BlockEntityType p2) {
        if (horizonOther()) return super.getTicker(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.getTicker");
    }

    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3, net.minecraft.core.BlockPos p4, boolean p5) {
        if (horizonOther()) {
            super.neighborChanged(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.neighborChanged");
    }

    protected void onRemove(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        if (horizonOther()) {
            super.onRemove(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.onRemove");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.useWithoutItem");
    }

    protected net.minecraft.world.level.block.RenderShape getRenderShape(net.minecraft.world.level.block.state.BlockState p0) {
        return net.minecraft.world.level.block.RenderShape.MODEL;
    }

    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getAnalogOutputSignal(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.getAnalogOutputSignal");
    }

    protected void dispenseFrom(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.dispenseFrom");
    }

    public static java.util.Optional<net.minecraft.world.item.crafting.RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe>> getPotentialResults(net.minecraft.world.level.Level p0, net.minecraft.world.item.crafting.CraftingInput p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrafterBlock.getPotentialResults");
    }
}
