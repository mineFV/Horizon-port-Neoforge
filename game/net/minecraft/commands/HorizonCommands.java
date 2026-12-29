package net.minecraft.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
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

    /** The arguments that have a kind of the package's own (lib.rs, JavaArgument), by their numbers: what they may be is asked of the mod's code. */
    private static final List<ArgumentCommandNode<CommandSourceStack, ?>> OWN = new ArrayList<>();
    /** How many of these the package declares. */
    private static final int MOST = 64;

    /** The server's commands made anew: `post` sends the event the mod adds its to. Each usage a line, after the level it asks for. */
    public static String usages(java.util.function.Consumer<net.neoforged.bus.api.Event> post, ServerLevel level) {
        tree = new CommandDispatcher<>();
        OWN.clear();
        post.accept(new net.neoforged.neoforge.event.RegisterCommandsEvent(tree, Commands.CommandSelection.INTEGRATED));
        StringBuilder out = new StringBuilder();
        for (CommandNode<CommandSourceStack> node : tree.getRoot().getChildren()) usages(node, "", 0, level, List.of(), out);
        return out.toString();
    }

    /** `through`: where it went on elsewhere already, so that a command that goes round (the game's /execute) ends. */
    private static void usages(CommandNode<CommandSourceStack> node, String before, int needs, ServerLevel level, List<CommandNode<CommandSourceStack>> through, StringBuilder out) {
        int allowed = needs;
        while (allowed <= 4 && !node.canUse(new CommandSourceStack(Vec3.ZERO, level, allowed, null)) && !node.canUse(new CommandSourceStack(Vec3.ZERO, level, allowed, someone(level)))) allowed++;
        // One no one may use.
        if (allowed > 4) return;
        String kind = node instanceof ArgumentCommandNode<CommandSourceStack, ?> argument ? kind(argument) : "";
        if (kind == null || kind.equals("text") && !after(node).isEmpty()) {
            com.mojang.logging.LogUtils.getLogger().warn("the command " + before + node.getUsageText() + " isn't given to Horizon: it has no such argument");
            return;
        }
        String usage = before + (kind.isEmpty() ? node.getName() : "<" + node.getName() + ":" + kind + ">");
        if (node.getCommand() != null) out.append(allowed).append(' ').append(usage).append('\n');
        List<CommandNode<CommandSourceStack>> gone = through;
        if (node.getRedirect() != null) {
            if (through.contains(node.getRedirect())) {
                com.mojang.logging.LogUtils.getLogger().warn("the command " + usage + " goes round: it isn't given to Horizon a second time");
                return;
            }
            gone = new ArrayList<>(through);
            gone.add(node.getRedirect());
        }
        for (CommandNode<CommandSourceStack> child : after(node)) usages(child, usage + " ", allowed, level, gone, out);
    }

    /** What may follow it: what follows the one it goes on as, when it does. */
    private static java.util.Collection<CommandNode<CommandSourceStack>> after(CommandNode<CommandSourceStack> node) {
        return node.getRedirect() == null ? node.getChildren() : node.getRedirect().getChildren();
    }

    /** A player, for what is only one's to do (a command that moves who runs it). */
    private static net.minecraft.server.level.ServerPlayer someone(ServerLevel level) {
        return new net.neoforged.neoforge.common.util.FakePlayer(level, new com.mojang.authlib.GameProfile(new java.util.UUID(0L, 0L), "[Commands]"));
    }

    /** Horizon's kind of an argument; null for one it has none of. */
    private static String kind(ArgumentCommandNode<CommandSourceStack, ?> node) {
        Object type = node.getType();
        // What it may be is the mod's to say, or it isn't one of Brigadier's kinds that Horizon has.
        boolean own = node.getCustomSuggestions() != null && (type instanceof StringArgumentType string && string.getType() != StringArgumentType.StringType.GREEDY_PHRASE);
        if (!own) {
            if (type instanceof DoubleArgumentType || type instanceof FloatArgumentType) return "number";
            if (type instanceof IntegerArgumentType) return "integer";
            if (type instanceof BoolArgumentType) return "boolean";
            if (type instanceof StringArgumentType string && string.getType() == StringArgumentType.StringType.SINGLE_WORD) return "word";
            if (type instanceof StringArgumentType string && string.getType() == StringArgumentType.StringType.GREEDY_PHRASE) return "text";
        }
        if (type instanceof EntityArgument entities) return entities.horizonKind();
        if (type instanceof BlockPosArgument) return "block_pos";
        if (type instanceof Vec3Argument) return "vec3";
        if (type instanceof ColumnPosArgument) return "column_pos";
        if (type instanceof DimensionArgument) return "dimension";
        if (type.getClass().getName().startsWith("net.minecraft.") || OWN.size() >= MOST) return null;
        OWN.add(node);
        return "java_" + (OWN.size() - 1);
    }

    /** What that one of them may be after what is typed: each on a line, after a tab why. */
    public static String suggests(int number, CommandSourceStack source, String typed) {
        if (number >= OWN.size()) return "";
        StringBuilder out = new StringBuilder();
        try {
            for (com.mojang.brigadier.suggestion.Suggestion one : OWN.get(number).listSuggestions(new CommandContext<>(source, typed, new HashMap<>()), new com.mojang.brigadier.suggestion.SuggestionsBuilder(typed, 0)).join().getList()) {
                out.append(one.getText()).append('\t').append(one.getTooltip() == null ? "" : one.getTooltip().getString().replace('\n', ' ')).append('\n');
            }
        } catch (CommandSyntaxException e) {
            return "";
        }
        return out.toString();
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
        List<CommandSourceStack> who = List.of(source);
        try {
            next:
            while (!path.isEmpty() || !told.isEmpty()) {
                for (CommandNode<CommandSourceStack> child : after(at)) {
                    if (!(child instanceof ArgumentCommandNode<CommandSourceStack, ?>) && !path.isEmpty() && child.getName().equals(path.get(0))) {
                        path.remove(0);
                        at = child;
                        who = goOn(at, who, words, arguments);
                        continue next;
                    }
                }
                for (CommandNode<CommandSourceStack> child : after(at)) {
                    if (child instanceof ArgumentCommandNode<CommandSourceStack, ?> argument && told.containsKey(child.getName())) {
                        arguments.put(child.getName(), value(argument, told.remove(child.getName()), source));
                        at = child;
                        who = goOn(at, who, words, arguments);
                        continue next;
                    }
                }
                return HorizonCommands.json(Component.literal("the mod has no such command: " + words + " " + given));
            }
            if (at.getCommand() == null) return HorizonCommands.json(Component.literal("the mod has no such command: " + words));
            for (CommandSourceStack one : who) at.getCommand().run(new CommandContext<>(one, words, arguments));
            return "";
        } catch (CommandSyntaxException e) {
            Component why = e.getRawMessage() instanceof Component text ? text : Component.literal(e.getMessage());
            return json(Component.empty().append(why).withStyle(net.minecraft.ChatFormatting.RED));
        }
    }

    /** Those a command goes on for, once it goes on elsewhere (Brigadier's redirect and fork). */
    private static List<CommandSourceStack> goOn(CommandNode<CommandSourceStack> at, List<CommandSourceStack> who, String words, Map<String, Object> arguments) throws CommandSyntaxException {
        if (at.getRedirect() == null || at.getRedirectModifier() == null) return who;
        List<CommandSourceStack> next = new ArrayList<>();
        for (CommandSourceStack one : who) next.addAll(at.getRedirectModifier().apply(new CommandContext<>(one, words, new HashMap<>(arguments))));
        return next;
    }

    private static Object value(ArgumentCommandNode<CommandSourceStack, ?> node, String told, CommandSourceStack source) throws CommandSyntaxException {
        Object type = node.getType();
        // Its bounds and what it says of one that isn't within them are its own.
        if (type instanceof DoubleArgumentType bounds) return within(Double.parseDouble(told), bounds.getMinimum(), bounds.getMaximum(), "double");
        if (type instanceof FloatArgumentType bounds) return within((float) Double.parseDouble(told), bounds.getMinimum(), bounds.getMaximum(), "float");
        if (type instanceof IntegerArgumentType bounds) return within(Integer.parseInt(told), bounds.getMinimum(), bounds.getMaximum(), "integer");
        if (type instanceof BoolArgumentType) return told.equals("true");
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
        // A text comes as it was between its quotes; anything else is the mod's to read.
        // A phrase between quotes comes with them where its kind is the package's own: read as Brigadier reads it.
        if (type instanceof StringArgumentType text && text.getType() == StringArgumentType.StringType.QUOTABLE_PHRASE && (told.startsWith("\"") || told.startsWith("'"))) return text.parse(new com.mojang.brigadier.StringReader(told));
        return type instanceof StringArgumentType ? told : node.getType().parse(new com.mojang.brigadier.StringReader(told), source);
    }

    private static <N extends Comparable<N>> N within(N number, N least, N most, String kind) throws CommandSyntaxException {
        if (number.compareTo(least) < 0) throw failed(Component.translatable("argument." + kind + ".low", least, number));
        if (number.compareTo(most) > 0) throw failed(Component.translatable("argument." + kind + ".big", most, number));
        return number;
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
