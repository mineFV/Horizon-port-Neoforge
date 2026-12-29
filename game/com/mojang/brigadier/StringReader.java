package com.mojang.brigadier;

import com.mojang.brigadier.exceptions.BuiltInExceptionProvider;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

/** The stand-in for Brigadier's StringReader (MIT): what an argument is read from: numbers, words, phrases between quotes (observed: CommandProbe). */
public class StringReader implements ImmutableStringReader {
    private static final char ESCAPE = '\\';
    private final String line;
    private int cursor;

    public StringReader(StringReader other) {
        this.line = other.line;
        this.cursor = other.cursor;
    }

    public StringReader(String string) {
        this.line = string;
    }

    private static BuiltInExceptionProvider why() {
        return CommandSyntaxException.BUILT_IN_EXCEPTIONS;
    }

    @Override
    public String getString() {
        return line;
    }

    public void setCursor(int cursor) {
        this.cursor = cursor;
    }

    @Override
    public int getRemainingLength() {
        return line.length() - cursor;
    }

    @Override
    public int getTotalLength() {
        return line.length();
    }

    @Override
    public int getCursor() {
        return cursor;
    }

    @Override
    public String getRead() {
        return line.substring(0, cursor);
    }

    @Override
    public String getRemaining() {
        return line.substring(cursor);
    }

    @Override
    public boolean canRead(int length) {
        return cursor + length <= line.length();
    }

    @Override
    public boolean canRead() {
        return canRead(1);
    }

    @Override
    public char peek() {
        return line.charAt(cursor);
    }

    @Override
    public char peek(int offset) {
        return line.charAt(cursor + offset);
    }

    public char read() {
        return line.charAt(cursor++);
    }

    public void skip() {
        cursor++;
    }

    public static boolean isAllowedNumber(char c) {
        return c >= '0' && c <= '9' || c == '.' || c == '-';
    }

    public static boolean isQuotedStringStart(char c) {
        return c == '"' || c == '\'';
    }

    public void skipWhitespace() {
        while (canRead() && Character.isWhitespace(peek())) skip();
    }

    /** The signs of a number from here; they are given back when they make none. */
    private String number() {
        int start = cursor;
        while (canRead() && isAllowedNumber(peek())) skip();
        return line.substring(start, cursor);
    }

    private CommandSyntaxException back(int start, com.mojang.brigadier.exceptions.DynamicCommandExceptionType type, String read) {
        cursor = start;
        return type.createWithContext(this, read);
    }

    public int readInt() throws CommandSyntaxException {
        int start = cursor;
        String number = number();
        if (number.isEmpty()) throw why().readerExpectedInt().createWithContext(this);
        try {
            return Integer.parseInt(number);
        } catch (NumberFormatException e) {
            throw back(start, why().readerInvalidInt(), number);
        }
    }

    public long readLong() throws CommandSyntaxException {
        int start = cursor;
        String number = number();
        if (number.isEmpty()) throw why().readerExpectedLong().createWithContext(this);
        try {
            return Long.parseLong(number);
        } catch (NumberFormatException e) {
            throw back(start, why().readerInvalidLong(), number);
        }
    }

    public double readDouble() throws CommandSyntaxException {
        int start = cursor;
        String number = number();
        if (number.isEmpty()) throw why().readerExpectedDouble().createWithContext(this);
        try {
            return Double.parseDouble(number);
        } catch (NumberFormatException e) {
            throw back(start, why().readerInvalidDouble(), number);
        }
    }

    public float readFloat() throws CommandSyntaxException {
        int start = cursor;
        String number = number();
        if (number.isEmpty()) throw why().readerExpectedFloat().createWithContext(this);
        try {
            return Float.parseFloat(number);
        } catch (NumberFormatException e) {
            throw back(start, why().readerInvalidFloat(), number);
        }
    }

    public static boolean isAllowedInUnquotedString(char c) {
        return c >= '0' && c <= '9' || c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c == '_' || c == '-' || c == '.' || c == '+';
    }

    public String readUnquotedString() {
        int start = cursor;
        while (canRead() && isAllowedInUnquotedString(peek())) skip();
        return line.substring(start, cursor);
    }

    public String readQuotedString() throws CommandSyntaxException {
        if (!canRead()) return "";
        char quote = peek();
        if (!isQuotedStringStart(quote)) throw why().readerExpectedStartOfQuote().createWithContext(this);
        skip();
        return readStringUntil(quote);
    }

    public String readStringUntil(char terminator) throws CommandSyntaxException {
        StringBuilder read = new StringBuilder();
        boolean escaped = false;
        while (canRead()) {
            char c = read();
            if (escaped) {
                if (c != terminator && c != ESCAPE) {
                    cursor--;
                    throw why().readerInvalidEscape().createWithContext(this, String.valueOf(c));
                }
                read.append(c);
                escaped = false;
            } else if (c == ESCAPE) {
                escaped = true;
            } else if (c == terminator) {
                return read.toString();
            } else {
                read.append(c);
            }
        }
        throw why().readerExpectedEndOfQuote().createWithContext(this);
    }

    public String readString() throws CommandSyntaxException {
        if (!canRead()) return "";
        char first = peek();
        if (!isQuotedStringStart(first)) return readUnquotedString();
        skip();
        return readStringUntil(first);
    }

    public boolean readBoolean() throws CommandSyntaxException {
        int start = cursor;
        String value = readString();
        if (value.isEmpty()) throw why().readerExpectedBool().createWithContext(this);
        if (value.equals("true")) return true;
        if (value.equals("false")) return false;
        throw back(start, why().readerInvalidBool(), value);
    }

    public void expect(char c) throws CommandSyntaxException {
        if (!canRead() || peek() != c) throw why().readerExpectedSymbol().createWithContext(this, String.valueOf(c));
        skip();
    }
}
