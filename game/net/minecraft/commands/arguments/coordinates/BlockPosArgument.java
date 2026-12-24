package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** The stand-in for the game's BlockPosArgument: a block's place, loaded or in the world when it must be (observed: essais' explore Commands1). */
public class BlockPosArgument implements ArgumentType<Coordinates> {
    public static final SimpleCommandExceptionType ERROR_NOT_LOADED = new SimpleCommandExceptionType(Component.translatable("argument.pos.unloaded"));
    public static final SimpleCommandExceptionType ERROR_OUT_OF_WORLD = new SimpleCommandExceptionType(Component.translatable("argument.pos.outofworld"));

    public static BlockPosArgument blockPos() {
        return new BlockPosArgument();
    }

    public static BlockPos getBlockPos(CommandContext<CommandSourceStack> context, String name) {
        return BlockPos.containing(context.getArgument(name, Coordinates.class).getPosition(context.getSource()));
    }

    public static BlockPos getLoadedBlockPos(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        BlockPos pos = getBlockPos(context, name);
        if (!context.getSource().getLevel().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) throw ERROR_NOT_LOADED.create();
        if (!context.getSource().getLevel().isInWorldBounds(pos)) throw ERROR_OUT_OF_WORLD.create();
        return pos;
    }
}
