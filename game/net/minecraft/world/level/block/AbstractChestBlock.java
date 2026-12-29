package net.minecraft.world.level.block;

/** The stand-in for the game's AbstractChestBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class AbstractChestBlock extends net.minecraft.world.level.block.BaseEntityBlock {
    protected java.util.function.Supplier blockEntityType;

    protected AbstractChestBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0, java.util.function.Supplier p1) {
        super(p0);
        blockEntityType = p1;
    }

    protected abstract com.mojang.serialization.MapCodec codec();
}
