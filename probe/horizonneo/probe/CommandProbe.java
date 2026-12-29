package horizonneo.probe;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.CommandNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
        reads();
        suggests();
        elsewhere();
        p("columns", () -> new ColumnPos(5, -1) + " " + new ColumnPos(5, -1).toChunkPos() + " " + new ColumnPos(-17, 33).toChunkPos() + " " + new ColumnPos(1, 2).equals(new ColumnPos(1, 2)));
    }

    /** What a line says to each reader, and where that leaves it. */
    private static void reads() {
        String[] lines = {"", "12", "-3 x", "1.5", "-", "12-3", ".5", "word", "wo_rd+1.2 more", "\"a b\" c", "'it\"s' c", "\"a\\\"b\\\\c\"", "\"open", "\"bad\\n\"", "true", "false x", "\"true\"", "TRUE", "99999999999", "1e5", "  x", "é", "a:b", "minecraft:stone[x=1]", "12345678901234567890 and much more after it"};
        interface Reads { Object from(StringReader r) throws CommandSyntaxException; }
        java.util.Map<String, Reads> all = new java.util.LinkedHashMap<>();
        all.put("int", StringReader::readInt);
        all.put("long", StringReader::readLong);
        all.put("float", StringReader::readFloat);
        all.put("double", StringReader::readDouble);
        all.put("boolean", StringReader::readBoolean);
        all.put("unquoted", StringReader::readUnquotedString);
        all.put("quoted", StringReader::readQuotedString);
        all.put("string", StringReader::readString);
        all.put("until x", r -> r.readStringUntil('x'));
        all.put("w", r -> {
            r.expect('w');
            return "";
        });
        all.put("white", r -> {
            r.skipWhitespace();
            return r.canRead() ? r.peek() + "" + r.read() + r.getRemainingLength() + r.canRead(2) : "end";
        });
        all.put("argument int", IntegerArgumentType.integer(0, 20)::parse);
        all.put("argument long", LongArgumentType.longArg(5)::parse);
        all.put("argument float", FloatArgumentType.floatArg(0F, 1F)::parse);
        all.put("argument double", DoubleArgumentType.doubleArg(-1, 1)::parse);
        all.put("argument bool", BoolArgumentType.bool()::parse);
        all.put("argument word", StringArgumentType.word()::parse);
        all.put("argument string", StringArgumentType.string()::parse);
        all.put("argument greedy", StringArgumentType.greedyString()::parse);
        all.forEach((name, reads) -> {
            for (String line : lines) for (int from : new int[] {0, 2}) {
                if (from > line.length()) continue;
                p("command reads " + name + " from " + from + " of " + line, () -> {
                    StringReader r = new StringReader(line);
                    r.setCursor(from);
                    String said;
                    try {
                        said = "" + reads.from(r);
                    } catch (CommandSyntaxException e) {
                        said = "failed " + e.getMessage() + " | " + e.getRawMessage() + " | " + e.getContext() + " " + e.getCursor() + e.getInput().equals(line);
                    }
                    return said + " then " + r.getCursor() + " '" + r.getRead() + "' '" + r.getRemaining() + "' " + r.canRead();
                });
            }
        });
        p("command kinds", () -> {
            StringBuilder b = new StringBuilder();
            for (ArgumentType<?> one : List.of(IntegerArgumentType.integer(), IntegerArgumentType.integer(1), IntegerArgumentType.integer(1, 2), LongArgumentType.longArg(), LongArgumentType.longArg(1), LongArgumentType.longArg(1, 2), FloatArgumentType.floatArg(), FloatArgumentType.floatArg(1),
                    FloatArgumentType.floatArg(1, 2), StringArgumentType.word(), StringArgumentType.string(), StringArgumentType.greedyString())) b.append(one).append(one.getExamples()).append(one instanceof StringArgumentType s ? s.getType() : one.hashCode()).append(' ');
            b.append(BoolArgumentType.bool().getExamples()).append(IntegerArgumentType.integer(1).equals(IntegerArgumentType.integer(1))).append(StringArgumentType.escapeIfRequired("a b")).append(StringArgumentType.escapeIfRequired("ab")).append(StringArgumentType.escapeIfRequired("a\"\\"));
            for (char c : "09azAZ_-.+ :/\"'é".toCharArray()) b.append(StringReader.isAllowedInUnquotedString(c)).append(StringReader.isAllowedNumber(c)).append(StringReader.isQuotedStringStart(c));
            return b;
        });
    }

    private static void suggests() {
        List<String> words = List.of("apple", "Apricot", "banana", "big_apple", "under.apply", "path/apart", "a:b", "x-ap", "x:ap", "ap", "z_a_p");
        List<ResourceLocation> ids = java.util.stream.Stream.of("minecraft:stone", "minecraft:red_stone", "horizonprobe:stone", "horizonprobe:minecart", "minecraft:path/stone", "stony:x", "minecraft:a.stone").map(ResourceLocation::parse).toList();
        for (String typed : new String[] {"", "a", "ap", "AP", "p", "b", "z", "a_", "app", "apple", "x", "sto", "minecraft", "minecraft:", "minecraft:s", "horizonprobe:sto", ":", "#", "#sto", "#minecraft:s", "red_s", "_s", "/s"}) {
            p("command suggests after '" + typed + "'", () -> {
                StringBuilder b = new StringBuilder();
                for (int start : new int[] {0, 4}) {
                    String line = "    ".substring(0, start) + typed;
                    b.append(SharedSuggestionProvider.suggest(words, new SuggestionsBuilder(line, start)).join()).append(SharedSuggestionProvider.suggest(words.stream(), new SuggestionsBuilder(line, start)).join().getList().size())
                            .append(SharedSuggestionProvider.suggest(words.toArray(String[]::new), new SuggestionsBuilder(line, start)).join().getList().size()).append(SharedSuggestionProvider.suggest(words, new SuggestionsBuilder(line, start), w -> w, w -> Component.literal("why " + w)).join().getList().size());
                    b.append(SharedSuggestionProvider.suggestResource(ids, new SuggestionsBuilder(line, start)).join()).append(SharedSuggestionProvider.suggestResource(ids, new SuggestionsBuilder(line, start), "#").join()).append(SharedSuggestionProvider.suggestResource(ids.stream(), new SuggestionsBuilder(line, start)).join().getList().size());
                    b.append(BoolArgumentType.bool().listSuggestions(null, new SuggestionsBuilder(line, start)).join());
                }
                return b;
            });
        }
        p("command suggestions", () -> {
            SuggestionsBuilder b = new SuggestionsBuilder("say Hello wo", 4);
            b.suggest("world").suggest("hello").suggest(12).suggest(3, Component.literal("three")).suggest("Hello wo").suggest("world").suggest("Zed", Component.literal("z"));
            Suggestions all = b.build();
            StringBuilder out = new StringBuilder(all + " " + b.getRemaining() + b.getRemainingLowerCase() + b.getInput() + b.getStart() + all.getRange().getLength() + all.isEmpty());
            for (Suggestion one : all.getList()) out.append(one.apply("say Hello wo")).append('|').append(one.expand("say Hello wo", StringRange.between(2, 12)).getText()).append('|');
            SuggestionsBuilder later = b.createOffset(10);
            later.suggest("worms");
            out.append(later.build()).append(Suggestions.merge("say Hello wo", List.of(all, later.build()))).append(b.restart().build()).append(Suggestions.empty().join()).append(b.add(later).build());
            return out.append(new StringRange(1, 2)).append(StringRange.at(3)).append(StringRange.encompassing(new StringRange(1, 2), StringRange.at(7))).append(StringRange.at(3).isEmpty()).append(new StringRange(1, 3).get("abcd")).append(new StringRange(1, 3).hashCode()).append(new StringRange(1, 3).equals(StringRange.between(1, 3)));
        });
    }

    /** A command that goes on as another. */
    private static void elsewhere() {
        p("command elsewhere", () -> {
            CommandDispatcher<CommandSourceStack> d = new CommandDispatcher<>();
            var first = d.register(Commands.literal("first").then(Commands.literal("in").executes(c -> 1)));
            var other = d.register(Commands.literal("other").redirect(first));
            var forks = d.register(Commands.literal("forks").fork(first, c -> List.of()));
            StringBuilder b = new StringBuilder().append(other.getRedirect() == first).append(other.getChildren()).append(other.isFork()).append(other.getRedirectModifier()).append(forks.isFork()).append(forks.getRedirectModifier() != null);
            for (Supplier<Object> wrong : List.<Supplier<Object>>of(() -> Commands.literal("x").then(Commands.literal("y")).redirect(first), () -> Commands.literal("x").redirect(first).then(Commands.literal("y")), () -> d.getRoot().createBuilder())) {
                try {
                    b.append(wrong.get());
                } catch (IllegalStateException e) {
                    b.append(e.getMessage());
                }
            }
            return b.append(first.createBuilder().getLiteral()).append(first.createBuilder().getArguments()).append(first.getExamples()).append(first.listSuggestions(null, new SuggestionsBuilder("fi", 0)).join()).append(first.listSuggestions(null, new SuggestionsBuilder("no", 0)).join());
        });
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
