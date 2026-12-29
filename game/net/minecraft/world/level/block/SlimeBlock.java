package net.minecraft.world.level.block;

/** The stand-in for the game's SlimeBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SlimeBlock extends net.minecraft.world.level.block.HalfTransparentBlock {

    public SlimeBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.SlimeBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("SlimeBlock.codec");
    }

    public void stepOn(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.Entity p3) {
        if (HorizonTouch.theirs(this, p3)) {
            super.stepOn(p0, p1, p2, p3);
            return;
        }
        HorizonTouch.slimed(p3);
        super.stepOn(p0, p1, p2, p3);
    }

    public void fallOn(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3, float p4) {
        if (HorizonTouch.theirs(this, p3)) {
            super.fallOn(p0, p1, p2, p3, p4);
            return;
        }
        if (p3.isSuppressingBounce()) super.fallOn(p0, p1, p2, p3, p4);
        else HorizonTouch.softens(p0, p3, p4, 0.0F);
    }

    public void updateEntityAfterFallOn(net.minecraft.world.level.BlockGetter p0, net.minecraft.world.entity.Entity p1) {
        if (HorizonTouch.theirs(this, p1)) {
            super.updateEntityAfterFallOn(p0, p1);
            return;
        }
        if (p1.isSuppressingBounce()) super.updateEntityAfterFallOn(p0, p1);
        else HorizonTouch.bounces(p1, 1.0);
    }
}
