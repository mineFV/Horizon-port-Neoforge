package net.minecraft.commands;

import com.mojang.brigadier.exceptions.BuiltInExceptionProvider;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.network.chat.Component;

/** The stand-in for the game's BrigadierExceptions: Brigadier's own reasons in the game's words (the game's language file; observed: CommandProbe). */
public class BrigadierExceptions implements BuiltInExceptionProvider {
    private static final Dynamic2CommandExceptionType DOUBLETOOLOW = new Dynamic2CommandExceptionType((found, bound) -> Component.translatableEscape("argument.double.low", bound, found));
    private static final Dynamic2CommandExceptionType DOUBLETOOHIGH = new Dynamic2CommandExceptionType((found, bound) -> Component.translatableEscape("argument.double.big", bound, found));
    private static final Dynamic2CommandExceptionType FLOATTOOLOW = new Dynamic2CommandExceptionType((found, bound) -> Component.translatableEscape("argument.float.low", bound, found));
    private static final Dynamic2CommandExceptionType FLOATTOOHIGH = new Dynamic2CommandExceptionType((found, bound) -> Component.translatableEscape("argument.float.big", bound, found));
    private static final Dynamic2CommandExceptionType INTEGERTOOLOW = new Dynamic2CommandExceptionType((found, bound) -> Component.translatableEscape("argument.integer.low", bound, found));
    private static final Dynamic2CommandExceptionType INTEGERTOOHIGH = new Dynamic2CommandExceptionType((found, bound) -> Component.translatableEscape("argument.integer.big", bound, found));
    private static final Dynamic2CommandExceptionType LONGTOOLOW = new Dynamic2CommandExceptionType((found, bound) -> Component.translatableEscape("argument.long.low", bound, found));
    private static final Dynamic2CommandExceptionType LONGTOOHIGH = new Dynamic2CommandExceptionType((found, bound) -> Component.translatableEscape("argument.long.big", bound, found));
    private static final DynamicCommandExceptionType LITERALINCORRECT = new DynamicCommandExceptionType(what -> Component.translatableEscape("argument.literal.incorrect", what));
    private static final SimpleCommandExceptionType READEREXPECTEDSTARTOFQUOTE = new SimpleCommandExceptionType(Component.translatable("parsing.quote.expected.start"));
    private static final SimpleCommandExceptionType READEREXPECTEDENDOFQUOTE = new SimpleCommandExceptionType(Component.translatable("parsing.quote.expected.end"));
    private static final DynamicCommandExceptionType READERINVALIDESCAPE = new DynamicCommandExceptionType(what -> Component.translatableEscape("parsing.quote.escape", what));
    private static final DynamicCommandExceptionType READERINVALIDBOOL = new DynamicCommandExceptionType(what -> Component.translatableEscape("parsing.bool.invalid", what));
    private static final DynamicCommandExceptionType READERINVALIDINT = new DynamicCommandExceptionType(what -> Component.translatableEscape("parsing.int.invalid", what));
    private static final SimpleCommandExceptionType READEREXPECTEDINT = new SimpleCommandExceptionType(Component.translatable("parsing.int.expected"));
    private static final DynamicCommandExceptionType READERINVALIDLONG = new DynamicCommandExceptionType(what -> Component.translatableEscape("parsing.long.invalid", what));
    private static final SimpleCommandExceptionType READEREXPECTEDLONG = new SimpleCommandExceptionType(Component.translatable("parsing.long.expected"));
    private static final DynamicCommandExceptionType READERINVALIDDOUBLE = new DynamicCommandExceptionType(what -> Component.translatableEscape("parsing.double.invalid", what));
    private static final SimpleCommandExceptionType READEREXPECTEDDOUBLE = new SimpleCommandExceptionType(Component.translatable("parsing.double.expected"));
    private static final DynamicCommandExceptionType READERINVALIDFLOAT = new DynamicCommandExceptionType(what -> Component.translatableEscape("parsing.float.invalid", what));
    private static final SimpleCommandExceptionType READEREXPECTEDFLOAT = new SimpleCommandExceptionType(Component.translatable("parsing.float.expected"));
    private static final SimpleCommandExceptionType READEREXPECTEDBOOL = new SimpleCommandExceptionType(Component.translatable("parsing.bool.expected"));
    private static final DynamicCommandExceptionType READEREXPECTEDSYMBOL = new DynamicCommandExceptionType(what -> Component.translatableEscape("parsing.expected", what));
    private static final SimpleCommandExceptionType DISPATCHERUNKNOWNCOMMAND = new SimpleCommandExceptionType(Component.translatable("command.unknown.command"));
    private static final SimpleCommandExceptionType DISPATCHERUNKNOWNARGUMENT = new SimpleCommandExceptionType(Component.translatable("command.unknown.argument"));
    private static final SimpleCommandExceptionType DISPATCHEREXPECTEDARGUMENTSEPARATOR = new SimpleCommandExceptionType(Component.translatable("command.expected.separator"));
    private static final DynamicCommandExceptionType DISPATCHERPARSEEXCEPTION = new DynamicCommandExceptionType(what -> Component.translatableEscape("command.exception", what));

    @Override
    public Dynamic2CommandExceptionType doubleTooLow() {
        return DOUBLETOOLOW;
    }

    @Override
    public Dynamic2CommandExceptionType doubleTooHigh() {
        return DOUBLETOOHIGH;
    }

    @Override
    public Dynamic2CommandExceptionType floatTooLow() {
        return FLOATTOOLOW;
    }

    @Override
    public Dynamic2CommandExceptionType floatTooHigh() {
        return FLOATTOOHIGH;
    }

    @Override
    public Dynamic2CommandExceptionType integerTooLow() {
        return INTEGERTOOLOW;
    }

    @Override
    public Dynamic2CommandExceptionType integerTooHigh() {
        return INTEGERTOOHIGH;
    }

    @Override
    public Dynamic2CommandExceptionType longTooLow() {
        return LONGTOOLOW;
    }

    @Override
    public Dynamic2CommandExceptionType longTooHigh() {
        return LONGTOOHIGH;
    }

    @Override
    public DynamicCommandExceptionType literalIncorrect() {
        return LITERALINCORRECT;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedStartOfQuote() {
        return READEREXPECTEDSTARTOFQUOTE;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedEndOfQuote() {
        return READEREXPECTEDENDOFQUOTE;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidEscape() {
        return READERINVALIDESCAPE;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidBool() {
        return READERINVALIDBOOL;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidInt() {
        return READERINVALIDINT;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedInt() {
        return READEREXPECTEDINT;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidLong() {
        return READERINVALIDLONG;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedLong() {
        return READEREXPECTEDLONG;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidDouble() {
        return READERINVALIDDOUBLE;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedDouble() {
        return READEREXPECTEDDOUBLE;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidFloat() {
        return READERINVALIDFLOAT;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedFloat() {
        return READEREXPECTEDFLOAT;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedBool() {
        return READEREXPECTEDBOOL;
    }

    @Override
    public DynamicCommandExceptionType readerExpectedSymbol() {
        return READEREXPECTEDSYMBOL;
    }

    @Override
    public SimpleCommandExceptionType dispatcherUnknownCommand() {
        return DISPATCHERUNKNOWNCOMMAND;
    }

    @Override
    public SimpleCommandExceptionType dispatcherUnknownArgument() {
        return DISPATCHERUNKNOWNARGUMENT;
    }

    @Override
    public SimpleCommandExceptionType dispatcherExpectedArgumentSeparator() {
        return DISPATCHEREXPECTEDARGUMENTSEPARATOR;
    }

    @Override
    public DynamicCommandExceptionType dispatcherParseException() {
        return DISPATCHERPARSEEXCEPTION;
    }
}
