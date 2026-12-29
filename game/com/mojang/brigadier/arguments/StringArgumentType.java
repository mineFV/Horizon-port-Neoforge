package com.mojang.brigadier.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;

/** The stand-in for Brigadier's StringArgumentType (MIT): one word, one word or a phrase between quotes, or the rest of the line (observed: CommandProbe). */
public class StringArgumentType implements ArgumentType<String> {
    private final StringType type;

    private StringArgumentType(StringType type) {
        this.type = type;
    }

    public static StringArgumentType word() {
        return new StringArgumentType(StringType.SINGLE_WORD);
    }

    public static StringArgumentType string() {
        return new StringArgumentType(StringType.QUOTABLE_PHRASE);
    }

    public static StringArgumentType greedyString() {
        return new StringArgumentType(StringType.GREEDY_PHRASE);
    }

    public static String getString(CommandContext<?> context, String name) {
        return context.getArgument(name, String.class);
    }

    public StringType getType() {
        return type;
    }

    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        if (type == StringType.GREEDY_PHRASE) {
            String text = reader.getRemaining();
            reader.setCursor(reader.getTotalLength());
            return text;
        }
        return type == StringType.SINGLE_WORD ? reader.readUnquotedString() : reader.readString();
    }

    @Override
    public String toString() {
        return "string()";
    }

    @Override
    public Collection<String> getExamples() {
        return type.getExamples();
    }

    /** Between quotes when it isn't a word. */
    public static String escapeIfRequired(String input) {
        for (char c : input.toCharArray()) if (!StringReader.isAllowedInUnquotedString(c)) return escape(input);
        return input;
    }

    private static String escape(String input) {
        StringBuilder result = new StringBuilder("\"");
        for (char c : input.toCharArray()) {
            if (c == '\\' || c == '"') result.append('\\');
            result.append(c);
        }
        return result.append('"').toString();
    }

    public enum StringType {
        SINGLE_WORD("word", "words_with_underscores"), QUOTABLE_PHRASE("\"quoted phrase\"", "word", "\"\""), GREEDY_PHRASE("word", "words with spaces", "\"and symbols\"");

        private final Collection<String> examples;

        StringType(String... examples) {
            this.examples = List.of(examples);
        }

        public Collection<String> getExamples() {
            return examples;
        }
    }
}
