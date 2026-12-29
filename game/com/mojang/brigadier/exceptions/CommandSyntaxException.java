package com.mojang.brigadier.exceptions;

import com.mojang.brigadier.Message;

/** The stand-in for Brigadier's CommandSyntaxException (MIT): why a command failed, and where in its line (observed: CommandProbe). */
public class CommandSyntaxException extends Exception {
    public static final int CONTEXT_AMOUNT = 10;
    public static boolean ENABLE_COMMAND_STACK_TRACES = true;
    public static BuiltInExceptionProvider BUILT_IN_EXCEPTIONS = new net.minecraft.commands.BrigadierExceptions();

    private final transient CommandExceptionType type;
    private final transient Message message;
    private final String input;
    private final int cursor;

    public CommandSyntaxException(CommandExceptionType type, Message message) {
        this(type, message, null, -1);
    }

    public CommandSyntaxException(CommandExceptionType type, Message message, String input, int cursor) {
        super(null, null, ENABLE_COMMAND_STACK_TRACES, ENABLE_COMMAND_STACK_TRACES);
        this.type = type;
        this.message = message;
        this.input = input;
        this.cursor = cursor;
    }

    @Override
    public String getMessage() {
        String context = getContext();
        return context == null ? message.getString() : message.getString() + " at position " + cursor + ": " + context;
    }

    public Message getRawMessage() {
        return message;
    }

    /** The end of what was read of the line, and a mark. */
    public String getContext() {
        if (input == null || cursor < 0) return null;
        int at = Math.min(input.length(), cursor);
        return (at > CONTEXT_AMOUNT ? "..." : "") + input.substring(Math.max(0, at - CONTEXT_AMOUNT), at) + "<--[HERE]";
    }

    public CommandExceptionType getType() {
        return type;
    }

    public String getInput() {
        return input;
    }

    public int getCursor() {
        return cursor;
    }
}
