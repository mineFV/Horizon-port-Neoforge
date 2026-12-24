package net.minecraft.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Not the game's: the mod's commands, given to Horizon's own dispatcher as it wants them, a usage for each place one may end ("mek tp <location:vec3>"), with
 * how much one must be allowed; Horizon reads what a player types and says which words and arguments it found, and the mod's code for them is run.
 */
public final class HorizonCommands {
    private HorizonCommands() {}

    private static CommandDispatcher<CommandSourceStack> tree = new CommandDispatcher<>();

    /** The server's commands made anew: `post` sends the event the mod adds its to. Each usage a line, after the level it asks for. */
    public static String usages(java.util.function.Consumer<net.neoforged.bus.api.Event> post, ServerLevel level) {
        tree = new CommandDispatcher<>();
        post.accept(new net.neoforged.neoforge.event.RegisterCommandsEvent(tree, Commands.CommandSelection.INTEGRATED));
        StringBuilder out = new StringBuilder();
        for (CommandNode<CommandSourceStack> node : tree.getRoot().getChildren()) usages(node, "", 0, level, out);
        return out.toString();
    }

    private static void usages(CommandNode<CommandSourceStack> node, String before, int needs, ServerLevel level, StringBuilder out) {
        int allowed = needs;
        while (allowed <= 4 && !node.canUse(new CommandSourceStack(Vec3.ZERO, level, allowed, null)) && !node.canUse(new CommandSourceStack(Vec3.ZERO, level, allowed, someone(level)))) allowed++;
        // One no one may use.
        if (allowed > 4) return;
        String kind = node instanceof ArgumentCommandNode<CommandSourceStack, ?> argument ? kind(argument) : "";
        if (kind == null || kind.equals("text") && !node.getChildren().isEmpty()) {
            com.mojang.logging.LogUtils.getLogger().warn("the command " + before + node.getUsageText() + " isn't given to Horizon: it has no such argument");
            return;
        }
        String usage = before + (kind.isEmpty() ? node.getName() : "<" + node.getName() + ":" + kind + ">");
        if (node.getCommand() != null) out.append(allowed).append(' ').append(usage).append('\n');
        for (CommandNode<CommandSourceStack> child : node.getChildren()) usages(child, usage + " ", allowed, level, out);
    }

    /** A player, for what is only one's to do (a command that moves who runs it). */
    private static net.minecraft.server.level.ServerPlayer someone(ServerLevel level) {
        return new net.neoforged.neoforge.common.util.FakePlayer(level, new com.mojang.authlib.GameProfile(new java.util.UUID(0L, 0L), "[Commands]"));
    }

    /** Horizon's kind of an argument; null for one it has none of. */
    private static String kind(ArgumentCommandNode<CommandSourceStack, ?> node) {
        Object type = node.getType();
        if (type instanceof DoubleArgumentType) return "number";
        if (type instanceof StringArgumentType string) return string.horizonKind();
        if (type instanceof EntityArgument entities) return entities.horizonKind();
        if (type instanceof BlockPosArgument) return "block_pos";
        if (type instanceof Vec3Argument) return "vec3";
        if (type instanceof ColumnPosArgument) return "column_pos";
        return type instanceof DimensionArgument ? "dimension" : null;
    }

    /**
     * One of them run by `source`: `words`, those Horizon found, and `given`, its arguments, a line each: its name, then what Horizon made of it (a text; numbers for a
     * place; entities by their numbers). Why it failed, as a text in the game's JSON; empty when it did not.
     */
    public static String run(CommandSourceStack source, String words, String given) {
        Map<String, String> told = new HashMap<>();
        for (String line : given.split("\n")) {
            int tab = line.indexOf('\t');
            if (tab > 0) told.put(line.substring(0, tab), line.substring(tab + 1));
        }
        List<String> path = new ArrayList<>(List.of(words.split(" ")));
        Map<String, Object> arguments = new HashMap<>();
        CommandNode<CommandSourceStack> at = tree.getRoot();
        try {
            next:
            while (!path.isEmpty() || !told.isEmpty()) {
                for (CommandNode<CommandSourceStack> child : at.getChildren()) {
                    if (!(child instanceof ArgumentCommandNode<CommandSourceStack, ?>) && !path.isEmpty() && child.getName().equals(path.get(0))) {
                        path.remove(0);
                        at = child;
                        continue next;
                    }
                }
                for (CommandNode<CommandSourceStack> child : at.getChildren()) {
                    if (child instanceof ArgumentCommandNode<CommandSourceStack, ?> argument && told.containsKey(child.getName())) {
                        arguments.put(child.getName(), value(argument, told.remove(child.getName()), source));
                        at = child;
                        continue next;
                    }
                }
                return HorizonCommands.json(Component.literal("the mod has no such command: " + words + " " + given));
            }
            if (at.getCommand() == null) return HorizonCommands.json(Component.literal("the mod has no such command: " + words));
            at.getCommand().run(new CommandContext<>(source, words, arguments));
            return "";
        } catch (CommandSyntaxException e) {
            Component why = e.getRawMessage() instanceof Component text ? text : Component.literal(e.getMessage());
            return json(Component.empty().append(why).withStyle(net.minecraft.ChatFormatting.RED));
        }
    }

    private static Object value(ArgumentCommandNode<CommandSourceStack, ?> node, String told, CommandSourceStack source) throws CommandSyntaxException {
        Object type = node.getType();
        if (type instanceof DoubleArgumentType bounds) {
            double number = Double.parseDouble(told);
            if (number < bounds.getMinimum()) throw failed(Component.translatable("argument.double.low", bounds.getMinimum(), number));
            if (number > bounds.getMaximum()) throw failed(Component.translatable("argument.double.big", bounds.getMaximum(), number));
            return number;
        }
        if (type instanceof DimensionArgument) return ResourceLocation.parse(told);
        if (type instanceof EntityArgument) {
            List<Entity> all = new ArrayList<>();
            for (String number : told.split(" ")) {
                Entity entity = net.minecraft.world.entity.HorizonEntities.byNumber(Integer.parseInt(number));
                if (entity != null) all.add(entity);
            }
            return all;
        }
        if (type instanceof BlockPosArgument || type instanceof Vec3Argument) {
            String[] n = told.split(" ");
            Vec3 there = new Vec3(Double.parseDouble(n[0]), Double.parseDouble(n[1]), Double.parseDouble(n[2]));
            return (Coordinates) s -> there;
        }
        if (type instanceof ColumnPosArgument) {
            String[] n = told.split(" ");
            Vec3 there = new Vec3(Integer.parseInt(n[0]), 0, Integer.parseInt(n[1]));
            return (Coordinates) s -> there;
        }
        return told;
    }

    private static CommandSyntaxException failed(Component why) {
        return new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(why).create();
    }

    private static String json(Component text) {
        return net.minecraft.network.chat.HorizonText.json(text);
    }

    /** What a command says of itself, to who ran it. */
    static void tell(Component text, boolean failure) {
        net.minecraft.world.level.HorizonAsk.ask((failure ? "commandfails " : "commandsays ") + json(text));
    }
}
