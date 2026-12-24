package com.mojang.brigadier.exceptions;

import com.mojang.brigadier.Message;

/** The stand-in for Brigadier's CommandSyntaxException: why a command failed; where in its line isn't known here. */
public class CommandSyntaxException extends Exception {
    private final transient CommandExceptionType type;
    private final transient Message message;

    public CommandSyntaxException(CommandExceptionType type, Message message) {
        super((String) null);
        this.type = type;
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message.getString();
    }

    public Message getRawMessage() {
        return message;
    }

    public CommandExceptionType getType() {
        return type;
    }
}
