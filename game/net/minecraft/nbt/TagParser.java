package net.minecraft.nbt;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/** The stand-in for the game's TagParser: a tag of its text (SNBT, as its commands write it), observed on texts of each kind (probe/TagTextProbe). */
public class TagParser {
    public static final SimpleCommandExceptionType ERROR_TRAILING_DATA = new SimpleCommandExceptionType(Component.translatable("argument.nbt.trailing"));
    public static final SimpleCommandExceptionType ERROR_EXPECTED_KEY = new SimpleCommandExceptionType(Component.translatable("argument.nbt.expected.key"));
    public static final SimpleCommandExceptionType ERROR_EXPECTED_VALUE = new SimpleCommandExceptionType(Component.translatable("argument.nbt.expected.value"));
    private static final SimpleCommandExceptionType EXPECTED = new SimpleCommandExceptionType(Component.translatable("parsing.expected", "}"));

    private final String text;
    private int at;

    private TagParser(String text) {
        this.text = text;
    }

    public static CompoundTag parseTag(String text) throws CommandSyntaxException {
        TagParser parser = new TagParser(text);
        parser.blank();
        CompoundTag tag = parser.compound();
        parser.blank();
        if (parser.at < text.length()) throw ERROR_TRAILING_DATA.create();
        return tag;
    }

    private void blank() {
        while (at < text.length() && Character.isWhitespace(text.charAt(at))) at++;
    }

    private boolean next(char c) {
        blank();
        if (at >= text.length() || text.charAt(at) != c) return false;
        at++;
        return true;
    }

    private void expect(char c) throws CommandSyntaxException {
        if (!next(c)) throw EXPECTED.create();
    }

    private CompoundTag compound() throws CommandSyntaxException {
        expect('{');
        CompoundTag tag = new CompoundTag();
        if (next('}')) return tag;
        do {
            blank();
            if (at < text.length() && text.charAt(at) == '}') break;
            String key = word(true);
            if (key.isEmpty()) throw ERROR_EXPECTED_KEY.create();
            expect(':');
            tag.put(key, value());
        } while (next(','));
        expect('}');
        return tag;
    }

    /** One between quotes, whole; else its letters as far as they go. */
    private String word(boolean key) throws CommandSyntaxException {
        blank();
        if (at >= text.length()) throw (key ? ERROR_EXPECTED_KEY : ERROR_EXPECTED_VALUE).create();
        char quote = text.charAt(at);
        if (quote == '"' || quote == '\'') {
            StringBuilder out = new StringBuilder();
            for (at++; at < text.length(); at++) {
                char c = text.charAt(at);
                if (c == quote) {
                    at++;
                    return out.toString();
                }
                if (c == '\\' && at + 1 < text.length()) c = text.charAt(++at);
                out.append(c);
            }
            throw EXPECTED.create();
        }
        int from = at;
        while (at < text.length() && plain(text.charAt(at))) at++;
        return text.substring(from, at);
    }

    private static boolean plain(char c) {
        return c >= '0' && c <= '9' || c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c == '_' || c == '-' || c == '.' || c == '+';
    }

    private Tag value() throws CommandSyntaxException {
        blank();
        if (at >= text.length()) throw ERROR_EXPECTED_VALUE.create();
        char c = text.charAt(at);
        if (c == '{') return compound();
        if (c == '[') return list();
        if (c == '"' || c == '\'') return StringTag.valueOf(word(false));
        String word = word(false);
        if (word.isEmpty()) throw ERROR_EXPECTED_VALUE.create();
        return plain(word);
    }

    /** One without quotes: a number by its last letter, or by its point; true and false, 1 and 0; else its letters. */
    private static Tag plain(String word) {
        String number = word.substring(0, word.length() - 1);
        try {
            char last = word.toLowerCase(Locale.ROOT).charAt(word.length() - 1);
            if (whole(number)) {
                if (last == 'b') return ByteTag.valueOf(Byte.parseByte(number));
                if (last == 's') return ShortTag.valueOf(Short.parseShort(number));
                if (last == 'l') return LongTag.valueOf(Long.parseLong(number));
            }
            if (real(number)) {
                if (last == 'f') return FloatTag.valueOf(Float.parseFloat(number));
                if (last == 'd') return DoubleTag.valueOf(Double.parseDouble(number));
            }
            if (whole(word)) return IntTag.valueOf(Integer.parseInt(word));
            if (real(word) && word.indexOf('.') >= 0) return DoubleTag.valueOf(Double.parseDouble(word));
        } catch (NumberFormatException e) {
            return StringTag.valueOf(word);
        }
        if (word.equalsIgnoreCase("true")) return ByteTag.valueOf((byte) 1);
        if (word.equalsIgnoreCase("false")) return ByteTag.valueOf((byte) 0);
        return StringTag.valueOf(word);
    }

    /** A sign or none, then 0 or digits that don't begin with it. */
    private static boolean whole(String s) {
        int from = !s.isEmpty() && (s.charAt(0) == '-' || s.charAt(0) == '+') ? 1 : 0;
        if (from == s.length()) return false;
        for (int i = from; i < s.length(); i++) if (s.charAt(i) < '0' || s.charAt(i) > '9') return false;
        return s.charAt(from) != '0' || s.length() == from + 1;
    }

    /** A sign or none, digits with a point among them or none, a power of ten or none. */
    private static boolean real(String s) {
        int i = !s.isEmpty() && (s.charAt(0) == '-' || s.charAt(0) == '+') ? 1 : 0, digits = 0;
        while (i < s.length() && s.charAt(i) >= '0' && s.charAt(i) <= '9') {
            i++;
            digits++;
        }
        if (i < s.length() && s.charAt(i) == '.') {
            i++;
            while (i < s.length() && s.charAt(i) >= '0' && s.charAt(i) <= '9') {
                i++;
                digits++;
            }
        }
        if (digits == 0) return false;
        if (i == s.length()) return true;
        if (s.charAt(i) != 'e' && s.charAt(i) != 'E') return false;
        i++;
        if (i < s.length() && (s.charAt(i) == '-' || s.charAt(i) == '+')) i++;
        int from = i;
        while (i < s.length() && s.charAt(i) >= '0' && s.charAt(i) <= '9') i++;
        return i > from && i == s.length();
    }

    private Tag list() throws CommandSyntaxException {
        expect('[');
        blank();
        if (at + 1 < text.length() && text.charAt(at + 1) == ';' && "BIL".indexOf(text.charAt(at)) >= 0) {
            char kind = text.charAt(at);
            at += 2;
            return array(kind);
        }
        ListTag list = new ListTag();
        if (next(']')) return list;
        do {
            blank();
            if (at < text.length() && text.charAt(at) == ']') break;
            Tag one = value();
            if (!list.isEmpty() && list.get(0).getId() != one.getId()) throw new SimpleCommandExceptionType(Component.translatable("argument.nbt.list.mixed", one.getId(), list.get(0).getId())).create();
            list.add(one);
        } while (next(','));
        expect(']');
        return list;
    }

    private Tag array(char kind) throws CommandSyntaxException {
        List<Long> numbers = new ArrayList<>();
        if (!next(']')) {
            do {
                blank();
                if (at < text.length() && text.charAt(at) == ']') break;
                if (!(value() instanceof NumericTag number) || number.getId() != (kind == 'B' ? 1 : kind == 'I' ? 3 : 4)) {
                    throw new SimpleCommandExceptionType(Component.translatable("argument.nbt.array.mixed", kind, kind)).create();
                }
                numbers.add(number.getAsLong());
            } while (next(','));
            expect(']');
        }
        if (kind == 'I') {
            int[] all = new int[numbers.size()];
            for (int i = 0; i < all.length; i++) all[i] = numbers.get(i).intValue();
            return new IntArrayTag(all);
        }
        if (kind == 'L') {
            long[] all = new long[numbers.size()];
            for (int i = 0; i < all.length; i++) all[i] = numbers.get(i);
            return new LongArrayTag(all);
        }
        byte[] all = new byte[numbers.size()];
        for (int i = 0; i < all.length; i++) all[i] = numbers.get(i).byteValue();
        return new ByteArrayTag(all);
    }
}
