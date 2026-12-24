package com.mojang.brigadier.arguments;

import com.mojang.brigadier.context.CommandContext;

/** The stand-in for Brigadier's StringArgumentType: one word, or the rest of the line. */
public class StringArgumentType implements ArgumentType<String> {
    private final String kind;

    private StringArgumentType(String kind) {
        this.kind = kind;
    }

    public static StringArgumentType word() {
        return new StringArgumentType("word");
    }

    public static StringArgumentType greedyString() {
        return new StringArgumentType("text");
    }

    /** Not Brigadier's: "word" or "text", Horizon's kinds. */
    public String horizonKind() {
        return kind;
    }

    public static String getString(CommandContext<?> context, String name) {
        return context.getArgument(name, String.class);
    }

    @Override
    public String toString() {
        return "string()";
    }
}
