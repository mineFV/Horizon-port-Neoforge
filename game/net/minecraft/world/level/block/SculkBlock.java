package net.minecraft.world.level.block;

/** The stand-in for the game's SculkBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SculkBlock extends net.minecraft.world.level.block.DropExperienceBlock implements net.minecraft.world.level.block.SculkBehaviour {

    public SculkBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super((net.minecraft.util.valueproviders.IntProvider) null, p0);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.SculkBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SculkBlock.codec");
    }

    public boolean canChangeBlockStateOnSpread() {
        return false;
    }
}
