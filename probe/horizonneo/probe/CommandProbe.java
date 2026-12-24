package horizonneo.probe;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.CommandNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ColumnPos;

/** The tree of a mod's commands, as it is made and as Horizon's dispatcher is given it (HorizonCommands). */
final class CommandProbe {
    private CommandProbe() {}

    static void run() {
        p("command tree", () -> {
            CommandDispatcher<CommandSourceStack> d = new CommandDispatcher<>();
            var node = d.register(Commands.literal("top").requires(x -> true).then(Commands.literal("b").executes(c -> 3)).then(Commands.literal("a").then(Commands.argument("n", DoubleArgumentType.doubleArg(0, 5)).executes(c -> 1)))
                    .then(Commands.argument("word", StringArgumentType.word()).executes(c -> 1)));
            StringBuilder b = new StringBuilder().append(node).append(node.getName()).append(node.getUsageText()).append(d.getRoot()).append(d.getRoot().getName()).append(d.getRoot().getChildren()).append(' ').append(shown(node));
            var again = d.register(Commands.literal("top").requires(x -> false).then(Commands.literal("b").then(Commands.literal("more").executes(c -> 1))).executes(c -> 9));
            b.append(again == node).append(again.equals(node)).append(shown(node)).append(shown(node.getChild("b"))).append(node.canUse(null)).append(node.getChild("none"));
            List<CommandNode<CommandSourceStack>> sorted = new ArrayList<>(node.getChildren());
            Collections.sort(sorted);
            b.append(sorted).append(' ').append(Commands.literal("x").getLiteral()).append(Commands.literal("x").getArguments()).append(Commands.literal("x").getCommand()).append(Commands.literal("x").getRequirement().test(null));
            return b.append(Commands.literal("x").build().equals(Commands.literal("x").build())).append(Commands.literal("x").build().equals(Commands.literal("y").build()));
        });
        p("command arguments", () -> StringArgumentType.word() + " " + DoubleArgumentType.doubleArg() + " " + DoubleArgumentType.doubleArg(1) + " " + DoubleArgumentType.doubleArg(1, 2) + " " + DoubleArgumentType.doubleArg(1, 2).equals(DoubleArgumentType.doubleArg(1, 2))
                + DoubleArgumentType.doubleArg(1).equals(DoubleArgumentType.doubleArg(1, 2)) + " " + DoubleArgumentType.doubleArg(1).getMinimum() + " " + DoubleArgumentType.doubleArg(1).getMaximum() + " " + DoubleArgumentType.doubleArg(1, 2).hashCode());
        p("command failures", () -> {
            SimpleCommandExceptionType type = new SimpleCommandExceptionType(Component.translatable("horizonprobe.why", 3));
            CommandSyntaxException e = type.create();
            return type + " " + e.getMessage() + " " + e.getRawMessage() + " " + (e.getType() == type) + " " + e + " " + BlockPosArgument.ERROR_NOT_LOADED.create().getRawMessage() + " " + BlockPosArgument.ERROR_OUT_OF_WORLD.create().getRawMessage();
        });
        p("columns", () -> new ColumnPos(5, -1) + " " + new ColumnPos(5, -1).toChunkPos() + " " + new ColumnPos(-17, 33).toChunkPos() + " " + new ColumnPos(1, 2).equals(new ColumnPos(1, 2)));
    }

    private static String shown(CommandNode<CommandSourceStack> node) {
        StringBuilder b = new StringBuilder("[");
        for (CommandNode<CommandSourceStack> c : node.getChildren()) b.append(c).append('=').append(c.getUsageText()).append('/').append(c.getCommand() != null).append(' ');
        return b.append(']').append(node.getCommand() != null).toString();
    }

    private static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
