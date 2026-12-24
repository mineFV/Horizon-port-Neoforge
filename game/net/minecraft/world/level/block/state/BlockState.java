package net.minecraft.world.level.block.state;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;

/** The stand-in for the game's BlockState: one state of a block (a block without properties has one). */
public class BlockState extends BlockBehaviour.BlockStateBase implements IBlockStateExtension {
    /** By its block's id, `Name`, and its properties' values, `Properties` (HorizonStateCodec). */
    public static final com.mojang.serialization.Codec<BlockState> CODEC = net.minecraft.core.registries.BuiltInRegistries.BLOCK.byNameCodec()
            .<BlockState>dispatch("Name", state -> state.getBlock(), HorizonStateCodec::new).stable();
    /** Block's: the game's own constructor takes the state's properties, which aren't modelled. */
    public BlockState(Block owner, java.util.Map<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> values) {
        super(owner, values);
    }
}
