package com.mojang.brigadier.exceptions;

import com.mojang.brigadier.Message;

/** The stand-in for Brigadier's SimpleCommandExceptionType: one reason for a command to fail. */
public class SimpleCommandExceptionType implements CommandExceptionType {
    private final Message message;

    public SimpleCommandExceptionType(Message message) {
        this.message = message;
    }

    public CommandSyntaxException create() {
        return new CommandSyntaxException(this, message);
    }

    @Override
    public String toString() {
        return message.getString();
    }
}
