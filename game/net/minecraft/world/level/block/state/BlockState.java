package net.minecraft.world.level.block.state;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;

/** The stand-in for the game's BlockState: one state of a block (a block without properties has one). */
public class BlockState extends BlockBehaviour.BlockStateBase implements IBlockStateExtension {
    /** Made, not run: a state's codec isn't modelled (HorizonCodecs.game refuses when it encodes or decodes). */
    public static final com.mojang.serialization.Codec<BlockState> CODEC = com.mojang.serialization.HorizonCodecs.game("BlockState.CODEC");
    /** Block's: the game's own constructor takes the state's properties, which aren't modelled. */
    public BlockState(Block owner, java.util.Map<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> values) {
        super(owner, values);
    }
}
