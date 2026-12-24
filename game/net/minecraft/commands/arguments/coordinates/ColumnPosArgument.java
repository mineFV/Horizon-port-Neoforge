package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's ColumnPosArgument: a column of blocks (observed: essais' explore Commands1). */
public class ColumnPosArgument implements ArgumentType<Coordinates> {
    public static ColumnPosArgument columnPos() {
        return new ColumnPosArgument();
    }

    public static ColumnPos getColumnPos(CommandContext<CommandSourceStack> context, String name) {
        Vec3 at = context.getArgument(name, Coordinates.class).getPosition(context.getSource());
        return new ColumnPos(Mth.floor(at.x), Mth.floor(at.z));
    }
}
