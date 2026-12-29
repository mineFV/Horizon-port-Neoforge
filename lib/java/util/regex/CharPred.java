package java.util.regex;

/**
 * Character predicates for regex atoms, character classes, and Unicode/POSIX properties.
 * All Unicode character data comes from {@link Character}.
 */
@FunctionalInterface
interface CharPred {
    boolean test(int cp);

    default CharPred negate() {
        return cp -> !test(cp);
    }

    default CharPred union(CharPred other) {
        return cp -> test(cp) || other.test(cp);
    }

    default CharPred intersect(CharPred other) {
        return cp -> test(cp) && other.test(cp);
    }

    static boolean isLineTerminator(int cp, boolean unixLines) {
        if (unixLines) return cp == '\n';
        return cp == '\n' || cp == '\r' || cp == 0x85 || cp == 0x2028 || cp == 0x2029;
    }

    static int asciiLower(int cp) {
        return (cp >= 'A' && cp <= 'Z') ? cp + 32 : cp;
    }

    static boolean equalsIgnoreCaseAscii(int a, int b) {
        return a == b || asciiLower(a) == asciiLower(b);
    }

    /** Unicode simple case-insensitive equality matching Character.toUpperCase / toLowerCase. */
    static boolean equalsIgnoreCaseUnicode(int a, int b) {
        if (a == b) return true;
        int ua = Character.toUpperCase(a);
        int ub = Character.toUpperCase(b);
        if (ua == ub) return true;
        int la = Character.toLowerCase(a);
        int lb = Character.toLowerCase(b);
        if (la == lb) return true;
        return Character.toLowerCase(ua) == Character.toLowerCase(ub);
    }

    static CharPred single(int target, boolean ignoreCase, boolean unicodeCase) {
        if (!ignoreCase) return cp -> cp == target;
        if (!unicodeCase) {
            int lo = asciiLower(target);
            if (lo >= 'a' && lo <= 'z') {
                int hi = lo - 32;
                return cp -> cp == lo || cp == hi;
            }
            return cp -> cp == target;
        }
        return cp -> equalsIgnoreCaseUnicode(cp, target);
    }

    static CharPred range(int lo, int hi, boolean ignoreCase, boolean unicodeCase) {
        if (!ignoreCase) return cp -> cp >= lo && cp <= hi;
        if (!unicodeCase) {
            return cp -> {
                if (cp >= lo && cp <= hi) return true;
                if (cp >= 'a' && cp <= 'z') {
                    int up = cp - 32;
                    return up >= lo && up <= hi;
                }
                if (cp >= 'A' && cp <= 'Z') {
                    int dn = cp + 32;
                    return dn >= lo && dn <= hi;
                }
                return false;
            };
        }
        return cp -> {
            if (cp >= lo && cp <= hi) return true;
            int u = Character.toUpperCase(cp);
            if (u >= lo && u <= hi) return true;
            int l = Character.toLowerCase(cp);
            if (l >= lo && l <= hi) return true;
            int lu = Character.toLowerCase(u);
            if (lu >= lo && lu <= hi) return true;
            int ul = Character.toUpperCase(l);
            return ul >= lo && ul <= hi;
        };
    }

    static CharPred dot(boolean dotall, boolean unixLines) {
        if (dotall) return cp -> true;
        if (unixLines) return cp -> cp != '\n';
        return cp -> cp != '\n' && cp != '\r' && cp != 0x85 && cp != 0x2028 && cp != 0x2029;
    }

    static boolean isAsciiSpace(int cp) {
        return cp == ' ' || cp == '\t' || cp == '\n' || cp == 0x0B || cp == '\f' || cp == '\r';
    }

    static boolean isUnicodeSpace(int cp) {
        return (cp >= 0x09 && cp <= 0x0D) || cp == 0x85 || Character.isSpaceChar(cp);
    }

    static boolean isAsciiWord(int cp) {
        return (cp >= 'a' && cp <= 'z') || (cp >= 'A' && cp <= 'Z') || (cp >= '0' && cp <= '9') || cp == '_';
    }

    static boolean isUnicodeWord(int cp) {
        if (Character.isAlphabetic(cp)) return true;
        int t = Character.getType(cp);
        return t == Character.NON_SPACING_MARK
                || t == Character.ENCLOSING_MARK
                || t == Character.COMBINING_SPACING_MARK
                || t == Character.DECIMAL_DIGIT_NUMBER
                || t == Character.CONNECTOR_PUNCTUATION
                || cp == 0x200C || cp == 0x200D;
    }

    static boolean isHorizontalWhitespace(int cp) {
        return cp == ' ' || cp == '\t' || cp == 0xA0 || cp == 0x1680 || cp == 0x180E
                || (cp >= 0x2000 && cp <= 0x200A) || cp == 0x202F || cp == 0x205F || cp == 0x3000;
    }

    static boolean isVerticalWhitespace(int cp) {
        return (cp >= 0x0A && cp <= 0x0D) || cp == 0x85 || cp == 0x2028 || cp == 0x2029;
    }

    static boolean isAsciiPunct(int cp) {
        return (cp >= 0x21 && cp <= 0x2F) || (cp >= 0x3A && cp <= 0x40)
                || (cp >= 0x5B && cp <= 0x60) || (cp >= 0x7B && cp <= 0x7E);
    }

    static boolean isUnicodePunct(int cp) {
        int t = Character.getType(cp);
        return t == Character.CONNECTOR_PUNCTUATION
                || t == Character.DASH_PUNCTUATION
                || t == Character.START_PUNCTUATION
                || t == Character.END_PUNCTUATION
                || t == Character.OTHER_PUNCTUATION
                || t == Character.INITIAL_QUOTE_PUNCTUATION
                || t == Character.FINAL_QUOTE_PUNCTUATION;
    }

    static boolean isHexDigit(int cp) {
        return (cp >= '0' && cp <= '9') || (cp >= 'a' && cp <= 'f') || (cp >= 'A' && cp <= 'F')
                || (cp >= 0xFF10 && cp <= 0xFF19) || (cp >= 0xFF21 && cp <= 0xFF26) || (cp >= 0xFF41 && cp <= 0xFF46);
    }

    static boolean isUnicodeBlank(int cp) {
        return cp == '\t' || Character.getType(cp) == Character.SPACE_SEPARATOR;
    }

    static boolean isUnicodeGraph(int cp) {
        if (isUnicodeSpace(cp)) return false;
        int t = Character.getType(cp);
        return t != Character.CONTROL && t != Character.SURROGATE && t != Character.UNASSIGNED;
    }

    static boolean isUnicodePrint(int cp) {
        return (isUnicodeGraph(cp) || isUnicodeBlank(cp)) && Character.getType(cp) != Character.CONTROL;
    }

    static CharPred digit(boolean unicodeClass) {
        return unicodeClass ? Character::isDigit : cp -> cp >= '0' && cp <= '9';
    }

    static CharPred space(boolean unicodeClass) {
        return unicodeClass ? CharPred::isUnicodeSpace : CharPred::isAsciiSpace;
    }

    static CharPred word(boolean unicodeClass) {
        return unicodeClass ? CharPred::isUnicodeWord : CharPred::isAsciiWord;
    }

    /**
     * Resolves a {@code \p{name}} or {@code \P{name}} property.
     * Throws {@link UnsupportedOperationException} for valid JDK Unicode properties not modelled by {@code lib/}'s
     * {@link Character}, and returns {@code null} for unknown property names (caller throws PatternSyntaxException).
     */
    static CharPred resolveProperty(String name, boolean unicodeClass, boolean ignoreCase, boolean unicodeCase) {
        // Explicit property=value syntax: gc=..., general_category=..., sc=..., script=..., blk=..., block=...
        int eq = name.indexOf('=');
        if (eq >= 0) {
            String key = name.substring(0, eq);
            String val = name.substring(eq + 1);
            String kl = key.toLowerCase(java.util.Locale.ROOT);
            if (kl.equals("gc") || kl.equals("general_category")) {
                return category(val, ignoreCase);
            }
            if (kl.equals("sc") || kl.equals("script")) {
                if (UnicodeNames.isScript(val)) {
                    throw new UnsupportedOperationException("Unicode script property \\p{" + name + "} isn't modelled (horizon-port-neoforge)");
                }
                return null;
            }
            if (kl.equals("blk") || kl.equals("block")) {
                if (UnicodeNames.isBlock(val)) {
                    throw new UnsupportedOperationException("Unicode block property \\p{" + name + "} isn't modelled (horizon-port-neoforge)");
                }
                return null;
            }
            return null;
        }

        // java.lang.Character methods
        if (name.startsWith("java")) {
            return switch (name) {
                case "javaLowerCase" -> ignoreCase ? CharPred::isAnyCase : Character::isLowerCase;
                case "javaUpperCase" -> ignoreCase ? CharPred::isAnyCase : Character::isUpperCase;
                case "javaTitleCase" -> ignoreCase ? CharPred::isAnyCase : Character::isTitleCase;
                case "javaLetter" -> Character::isLetter;
                case "javaDigit" -> Character::isDigit;
                case "javaLetterOrDigit" -> Character::isLetterOrDigit;
                case "javaAlphabetic" -> Character::isAlphabetic;
                case "javaSpaceChar" -> Character::isSpaceChar;
                case "javaWhitespace" -> Character::isWhitespace;
                case "javaISOControl" -> Character::isISOControl;
                case "javaDefined" -> cp -> Character.getType(cp) != Character.UNASSIGNED;
                case "javaMirrored", "javaIdeographic",
                        "javaJavaIdentifierStart", "javaJavaIdentifierPart",
                        "javaUnicodeIdentifierStart", "javaUnicodeIdentifierPart",
                        "javaIdentifierIgnorable" ->
                        throw new UnsupportedOperationException("Character property \\p{" + name + "} isn't modelled (horizon-port-neoforge)");
                default -> null;
            };
        }

        // Unicode blocks: In...
        if (name.startsWith("In")) {
            if (UnicodeNames.isBlock(name.substring(2))) {
                throw new UnsupportedOperationException("Unicode block property \\p{" + name + "} isn't modelled (horizon-port-neoforge)");
            }
            return null;
        }

        // Is... binary properties, general categories, or Unicode scripts
        if (name.startsWith("Is")) {
            String sub = name.substring(2);
            CharPred bin = unicodeBinaryProperty(sub, ignoreCase);
            if (bin != null) return bin;
            CharPred cat = category(sub, ignoreCase);
            if (cat != null) return cat;
            if (UnicodeNames.isScript(sub)) {
                throw new UnsupportedOperationException("Unicode script property \\p{" + name + "} isn't modelled (horizon-port-neoforge)");
            }
            return null;
        }

        // General categories and aliases (L, Lu, ..., LD, L1, all)
        CharPred cat = category(name, ignoreCase);
        if (cat != null) return cat;

        // POSIX classes
        return posix(name, unicodeClass, ignoreCase);
    }

    private static boolean isAnyCase(int cp) {
        return Character.isLowerCase(cp) || Character.isUpperCase(cp) || Character.isTitleCase(cp);
    }

    private static boolean isCasedCategory(int cp) {
        int t = Character.getType(cp);
        return t == Character.UPPERCASE_LETTER || t == Character.LOWERCASE_LETTER || t == Character.TITLECASE_LETTER;
    }

    private static CharPred unicodeBinaryProperty(String sub, boolean ignoreCase) {
        String up = sub.toUpperCase(java.util.Locale.ROOT);
        return switch (up) {
            case "ALPHABETIC" -> Character::isAlphabetic;
            case "LETTER" -> Character::isLetter;
            case "LOWERCASE", "LOWER" -> ignoreCase ? CharPred::isAnyCase : Character::isLowerCase;
            case "UPPERCASE", "UPPER" -> ignoreCase ? CharPred::isAnyCase : Character::isUpperCase;
            case "TITLECASE" -> ignoreCase ? CharPred::isAnyCase : Character::isTitleCase;
            case "WHITE_SPACE", "WHITESPACE", "SPACE" -> CharPred::isUnicodeSpace;
            case "CONTROL", "CNTRL" -> cp -> Character.getType(cp) == Character.CONTROL;
            case "PUNCTUATION", "PUNCT" -> CharPred::isUnicodePunct;
            case "HEX_DIGIT", "HEXDIGIT" -> CharPred::isHexDigit;
            case "XDIGIT" -> cp -> Character.isDigit(cp) || isHexDigit(cp);
            case "ASSIGNED" -> cp -> Character.getType(cp) != Character.UNASSIGNED;
            case "NONCHARACTER_CODE_POINT" -> cp -> (cp & 0xFFFE) == 0xFFFE || (cp >= 0xFDD0 && cp <= 0xFDEF);
            case "DIGIT" -> Character::isDigit;
            case "ALNUM" -> cp -> Character.isAlphabetic(cp) || Character.isDigit(cp);
            case "BLANK" -> CharPred::isUnicodeBlank;
            case "GRAPH" -> CharPred::isUnicodeGraph;
            case "PRINT" -> CharPred::isUnicodePrint;
            case "WORD" -> CharPred::isUnicodeWord;
            case "JOIN_CONTROL" -> cp -> cp == 0x200C || cp == 0x200D;
            case "IDEOGRAPHIC", "EMOJI", "EMOJI_PRESENTATION", "EMOJI_MODIFIER",
                    "EMOJI_MODIFIER_BASE", "EMOJI_COMPONENT", "EXTENDED_PICTOGRAPHIC" ->
                    throw new UnsupportedOperationException("Unicode binary property \\p{Is" + sub + "} isn't modelled (horizon-port-neoforge)");
            default -> null;
        };
    }

    static CharPred category(String name, boolean ignoreCase) {
        return switch (name) {
            case "Cn" -> cp -> Character.getType(cp) == Character.UNASSIGNED;
            case "Lu" -> ignoreCase ? CharPred::isCasedCategory : (cp -> Character.getType(cp) == Character.UPPERCASE_LETTER);
            case "Ll" -> ignoreCase ? CharPred::isCasedCategory : (cp -> Character.getType(cp) == Character.LOWERCASE_LETTER);
            case "Lt" -> ignoreCase ? CharPred::isCasedCategory : (cp -> Character.getType(cp) == Character.TITLECASE_LETTER);
            case "Lm" -> cp -> Character.getType(cp) == Character.MODIFIER_LETTER;
            case "Lo" -> cp -> Character.getType(cp) == Character.OTHER_LETTER;
            case "Mn" -> cp -> Character.getType(cp) == Character.NON_SPACING_MARK;
            case "Me" -> cp -> Character.getType(cp) == Character.ENCLOSING_MARK;
            case "Mc" -> cp -> Character.getType(cp) == Character.COMBINING_SPACING_MARK;
            case "Nd" -> cp -> Character.getType(cp) == Character.DECIMAL_DIGIT_NUMBER;
            case "Nl" -> cp -> Character.getType(cp) == Character.LETTER_NUMBER;
            case "No" -> cp -> Character.getType(cp) == Character.OTHER_NUMBER;
            case "Zs" -> cp -> Character.getType(cp) == Character.SPACE_SEPARATOR;
            case "Zl" -> cp -> Character.getType(cp) == Character.LINE_SEPARATOR;
            case "Zp" -> cp -> Character.getType(cp) == Character.PARAGRAPH_SEPARATOR;
            case "Cc" -> cp -> Character.getType(cp) == Character.CONTROL;
            case "Cf" -> cp -> Character.getType(cp) == Character.FORMAT;
            case "Co" -> cp -> Character.getType(cp) == Character.PRIVATE_USE;
            case "Cs" -> cp -> Character.getType(cp) == Character.SURROGATE;
            case "Pd" -> cp -> Character.getType(cp) == Character.DASH_PUNCTUATION;
            case "Ps" -> cp -> Character.getType(cp) == Character.START_PUNCTUATION;
            case "Pe" -> cp -> Character.getType(cp) == Character.END_PUNCTUATION;
            case "Pc" -> cp -> Character.getType(cp) == Character.CONNECTOR_PUNCTUATION;
            case "Po" -> cp -> Character.getType(cp) == Character.OTHER_PUNCTUATION;
            case "Sm" -> cp -> Character.getType(cp) == Character.MATH_SYMBOL;
            case "Sc" -> cp -> Character.getType(cp) == Character.CURRENCY_SYMBOL;
            case "Sk" -> cp -> Character.getType(cp) == Character.MODIFIER_SYMBOL;
            case "So" -> cp -> Character.getType(cp) == Character.OTHER_SYMBOL;
            case "Pi" -> cp -> Character.getType(cp) == Character.INITIAL_QUOTE_PUNCTUATION;
            case "Pf" -> cp -> Character.getType(cp) == Character.FINAL_QUOTE_PUNCTUATION;
            case "L" -> Character::isLetter;
            case "LC" -> cp -> {
                int t = Character.getType(cp);
                return t == Character.UPPERCASE_LETTER || t == Character.LOWERCASE_LETTER || t == Character.TITLECASE_LETTER;
            };
            case "M" -> cp -> {
                int t = Character.getType(cp);
                return t == Character.NON_SPACING_MARK || t == Character.ENCLOSING_MARK || t == Character.COMBINING_SPACING_MARK;
            };
            case "N" -> cp -> {
                int t = Character.getType(cp);
                return t == Character.DECIMAL_DIGIT_NUMBER || t == Character.LETTER_NUMBER || t == Character.OTHER_NUMBER;
            };
            case "Z" -> Character::isSpaceChar;
            case "C" -> cp -> {
                int t = Character.getType(cp);
                return t == Character.CONTROL || t == Character.FORMAT || t == Character.PRIVATE_USE
                        || t == Character.SURROGATE || t == Character.UNASSIGNED;
            };
            case "P" -> CharPred::isUnicodePunct;
            case "S" -> cp -> {
                int t = Character.getType(cp);
                return t == Character.MATH_SYMBOL || t == Character.CURRENCY_SYMBOL
                        || t == Character.MODIFIER_SYMBOL || t == Character.OTHER_SYMBOL;
            };
            case "LD" -> Character::isLetterOrDigit;
            case "L1" -> cp -> cp >= 0 && cp <= 0xFF;
            case "all" -> cp -> true;
            default -> null;
        };
    }

    private static CharPred posix(String name, boolean unicodeClass, boolean ignoreCase) {
        if (unicodeClass) {
            return switch (name) {
                case "Lower" -> ignoreCase ? CharPred::isAnyCase : Character::isLowerCase;
                case "Upper" -> ignoreCase ? CharPred::isAnyCase : Character::isUpperCase;
                case "ASCII" -> cp -> cp >= 0 && cp <= 0x7F;
                case "Alpha" -> Character::isAlphabetic;
                case "Digit" -> Character::isDigit;
                case "Alnum" -> cp -> Character.isAlphabetic(cp) || Character.isDigit(cp);
                case "Punct" -> CharPred::isUnicodePunct;
                case "Graph" -> CharPred::isUnicodeGraph;
                case "Print" -> CharPred::isUnicodePrint;
                case "Blank" -> CharPred::isUnicodeBlank;
                case "Cntrl" -> cp -> Character.getType(cp) == Character.CONTROL;
                case "XDigit" -> cp -> Character.isDigit(cp) || isHexDigit(cp);
                case "Space" -> CharPred::isUnicodeSpace;
                default -> null;
            };
        }
        return switch (name) {
            case "Lower" -> ignoreCase ? (cp -> (cp >= 'a' && cp <= 'z') || (cp >= 'A' && cp <= 'Z')) : (cp -> cp >= 'a' && cp <= 'z');
            case "Upper" -> ignoreCase ? (cp -> (cp >= 'a' && cp <= 'z') || (cp >= 'A' && cp <= 'Z')) : (cp -> cp >= 'A' && cp <= 'Z');
            case "ASCII" -> cp -> cp >= 0 && cp <= 0x7F;
            case "Alpha" -> cp -> (cp >= 'a' && cp <= 'z') || (cp >= 'A' && cp <= 'Z');
            case "Digit" -> cp -> cp >= '0' && cp <= '9';
            case "Alnum" -> cp -> (cp >= 'a' && cp <= 'z') || (cp >= 'A' && cp <= 'Z') || (cp >= '0' && cp <= '9');
            case "Punct" -> CharPred::isAsciiPunct;
            case "Graph" -> cp -> cp >= 0x21 && cp <= 0x7E;
            case "Print" -> cp -> cp >= 0x20 && cp <= 0x7E;
            case "Blank" -> cp -> cp == ' ' || cp == '\t';
            case "Cntrl" -> cp -> (cp >= 0x00 && cp <= 0x1F) || cp == 0x7F;
            case "XDigit" -> cp -> (cp >= '0' && cp <= '9') || (cp >= 'a' && cp <= 'f') || (cp >= 'A' && cp <= 'F');
            case "Space" -> CharPred::isAsciiSpace;
            default -> null;
        };
    }
}
