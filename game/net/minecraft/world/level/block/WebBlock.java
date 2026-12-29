package net.minecraft.world.level.block;

/** The stand-in for the game's WebBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WebBlock extends net.minecraft.world.level.block.Block implements net.neoforged.neoforge.common.IShearable {

    public WebBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WebBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("WebBlock.codec");
    }

    protected void entityInside(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3) {
        if (HorizonTouch.theirs(this, p3)) {
            super.entityInside(p0, p1, p2, p3);
            return;
        }
        HorizonTouch.web(p0, p3);
    }
}
