package com.example.numbers;

import java.util.Arrays;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Regular expressions (java.util.regex and String's regex methods): fixed patterns, flags, groups, replacements,
 * splits, regions/bounds, lookarounds, long inputs, and syntax/runtime errors.
 */
public final class Patterns {
    private Patterns() {}

    private static final String[] FIXED = {
        "", "a", "a*", "a*?", "a*+", "a+b", "(a)(b)?", "(a|ab)(c|bcd)(d*)", "(?:a|b)+", "(a*)*", "(a*)+", "(a|b)*?c",
        "a{2}", "a{2,}", "a{1,2}?", "a{,2}", "a{2,1}", "[abc]", "[^abc]", "[a-c&&[^b]]", "[a-c[x-z]]",
        "[]a]", "[a", "(a", "a)", "*a", "a**", "\\", "\\d+", "\\D", "\\w+\\s\\W", "\\bab\\b", "\\B", "^a", "a$",
        "^a$", "\\Aa\\z", "a\\Z", "\\Ga", "(?i)aB", "(?i:a)B", "(?m)^b$", "(?s)a.b", "a.b", "(?x) a b # c",
        "(?=a)a", "(?!a).", "(?<=a)b", "(?<!a)b", "(?<=a{1,3})b", "(?<=a*)b", "(?>a*)a", "(a)\\1",
        "(?<n>a)\\k<n>", "(?<n>a)(?<n>b)", "\\k<no>", "(?<1a>x)", "\\Qa.b\\E.", "\\Qa", "\\x41", "\\x{1F600}",
        "\\u0041", "\\0101", "\\cA", "\\t\\n\\r\\f\\a\\e", "\\p{L}+", "\\p{Lu}", "\\p{IsAlphabetic}",
        "\\p{javaLowerCase}", "\\p{Punct}", "\\P{L}", "\\p{Foo}", "\\pL", "\\R", "\\h", "\\v", "\\X", "\\N",
        "(?u)\\w", "(?U)\\w", "(?d)a$", "\\y", "\\8", "(a)\\2", "[\\d&&[^5]]", "[a-]", "[-a]", "[z-a]", "[a-\\d]",
        "(?<n>.)(.)", "()", "(|a)b", "a||b", "\\Z", "x*",
        "(\\w+)@(\\w+)\\.com", "[\\w.-]+", "\\$\\{([^}]+)\\}", "(\\d+)\\.(\\d+)(?:\\.(\\d+))?",
        "([a-z0-9_.-]+):([a-z0-9/._-]+)", "§[0-9a-fk-or]", "\\s*,\\s*", "[\\r\\n]+", "(?<=[a-z])(?=[A-Z])",
    };

    private static final String[] SAMPLE_TEXTS = {
        "", "a", "ab", "aab", "aB", "a\nb", "b\na\n", "a\r\nb", "é", "ÀÉ", "😀a", "a😀",
        "1.21.1", "mod:item/name", "x@y.com", "${a}${b}", "helloWorldAgain", "§aGreen", "a, b ,c", "\t \u00a0", "ab\u0085"
    };

    private static String groups(Matcher m, boolean found) {
        if (!found) return "";
        StringBuilder sb = new StringBuilder("[");
        for (int g = 0; g <= m.groupCount(); g++) {
            sb.append(m.start(g)).append(',').append(m.end(g)).append(',').append(m.group(g)).append(' ');
        }
        return sb.append(']').toString();
    }

    private static String runOne(String regex, int flags, String[] texts) {
        Pattern p;
        try {
            p = Pattern.compile(regex, flags);
        } catch (PatternSyntaxException e) {
            return "PSE " + e.getIndex() + " " + e.getDescription() + " | " + e.getMessage();
        } catch (RuntimeException e) {
            return e.getClass().getName() + " " + e.getMessage();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("ok ").append(p.flags()).append(':');
        for (String t : texts) {
            Matcher m = p.matcher(t);
            boolean ma = m.matches();
            sb.append(ma).append(groups(m, ma)).append('/');
            m.reset();
            boolean la = m.lookingAt();
            sb.append(la).append(m.hitEnd()).append(m.requireEnd()).append('/');
            m.reset();
            for (int i = 0; i < 16 && m.find(); i++) sb.append(groups(m, true));
            sb.append(m.hitEnd()).append(';');
        }
        return sb.toString();
    }

    /** 168 cases (0..167) exercising java.util.regex and String's regex methods. */
    public static String patterns(int n) {
        if (n >= 0 && n < FIXED.length) {
            // Fixed patterns from the judge, each run on 5 varied texts (spread across SAMPLE_TEXTS).
            String[] texts = new String[5];
            texts[0] = SAMPLE_TEXTS[0];
            texts[1] = SAMPLE_TEXTS[1 + (n % 5)];
            texts[2] = SAMPLE_TEXTS[6 + (n % 5)];
            texts[3] = SAMPLE_TEXTS[11 + (n % 5)];
            texts[4] = SAMPLE_TEXTS[16 + (n % 5)];
            int flags = (n % 9 == 0) ? Pattern.CASE_INSENSITIVE
                    : (n % 9 == 3) ? Pattern.MULTILINE
                    : (n % 9 == 6) ? Pattern.UNICODE_CHARACTER_CLASS : 0;
            return runOne(FIXED[n], flags, texts);
        }
        return switch (n - FIXED.length) {
            // ---- Flags & inline modifiers ----
            case 0 -> runOne("a.b", Pattern.DOTALL, new String[] {"a\nb", "a\r\nb", "a\u0085b", "axb"});
            case 1 -> runOne("a$", Pattern.UNIX_LINES, new String[] {"a\n", "a\r", "a\r\n", "a\u0085", "a"});
            case 2 -> runOne("a.b+c", Pattern.LITERAL, new String[] {"a.b+c", "axbc", "A.B+C"});
            case 3 -> runOne("a.b+c", Pattern.LITERAL | Pattern.CASE_INSENSITIVE, new String[] {"a.b+c", "A.B+C", "axbc"});
            case 4 -> runOne("a b # comment\nc [d e]", Pattern.COMMENTS, new String[] {"abcd", "abce", "abc ", "a b c d"});
            case 5 -> runOne("(?i)aB|(?-i)cD", 0, new String[] {"ab", "AB", "cd", "cD", "CD"});
            case 6 -> runOne("(?i:a)B", 0, new String[] {"aB", "AB", "ab", "Ab"});
            case 7 -> runOne("((?i)a)b", 0, new String[] {"ab", "Ab", "aB", "AB"});
            case 8 -> runOne("é", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE, new String[] {"é", "É", "e"});
            case 9 -> runOne("[a-z]", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE, new String[] {"a", "A", "\u212A", "\u017F", "é"});
            case 10 -> runOne("\\p{Lu}\\p{Ll}\\p{Lower}\\p{Upper}", Pattern.CASE_INSENSITIVE, new String[] {"aAaA", "éÉaA", "ÉéAA"});
            case 11 -> runOne("\\w+\\s+\\d+", Pattern.UNICODE_CHARACTER_CLASS, new String[] {"é1\u00A0\u0660", "abc 123", "a\u30001"});
            case 12 -> Pattern.quote("a\\Eb\\Ec") + "|" + Pattern.quote("plain") + "|" + Matcher.quoteReplacement("a$1\\b");
            case 13 -> {
                Pattern p = Pattern.compile("(?U)a");
                Pattern q = Pattern.compile("(?i)a");
                Pattern r = Pattern.compile("(?i:a)");
                yield p.flags() + "," + q.flags() + "," + r.flags() + "," + p.pattern() + "," + p;
            }

            // ---- Groups, named groups, backreferences, MatchResult snapshot, usePattern ----
            case 14 -> {
                Pattern p = Pattern.compile("(?<k>[a-z]+)=(?<v>\\d+)");
                Matcher m = p.matcher("a=1, bb=22, ccc=333");
                StringBuilder sb = new StringBuilder();
                sb.append(m.hasMatch()).append('|').append(m).append('|');
                sb.append(p.namedGroups().get("k")).append(',').append(p.namedGroups().get("v")).append('|');
                m.find();
                MatchResult snap = m.toMatchResult();
                sb.append(m.hasMatch()).append('|').append(m).append('|');
                m.find();
                sb.append(m.group("k")).append('=').append(m.group("v")).append('@').append(m.start("k")).append('-').append(m.end("v")).append('|');
                m.reset();
                sb.append(m.hasMatch()).append('|').append(snap.hasMatch()).append('|').append(snap.group()).append(':').append(snap.group("k")).append('=').append(snap.group("v"));
                yield sb.toString();
            }
            case 15 -> runOne("(a)(b)(c)(d)(e)(f)(g)(h)(i)(j)\\10", 0, new String[] {"abcdefghijj", "abcdefghija0"});
            case 16 -> runOne("(?:\\1|(a)){2}", 0, new String[] {"aa", "ab", "a"});
            case 17 -> runOne("(\\1a|b)+", 0, new String[] {"ba", "bba", "bbab"});
            case 18 -> runOne("(?i)(a)\\1", 0, new String[] {"aa", "aA", "Aa", "ab"});
            case 19 -> runOne("(?iu)(é)\\1", 0, new String[] {"éé", "éÉ", "Éé"});
            case 20 -> {
                Matcher m = Pattern.compile("(a)").matcher("xay");
                m.region(1, 2);
                boolean f1 = m.find();
                m.usePattern(Pattern.compile("(a)(b)?"));
                String s1 = f1 + "," + m.regionStart() + "," + m.regionEnd() + "," + m.hasMatch() + "," + m.start() + "," + m.end() + "," + m.start(1) + "," + m.start(2);
                boolean f2 = m.find(0);
                yield s1 + "|" + f2 + "," + m.regionStart() + "," + m.regionEnd() + "," + m.start() + "," + m.end();
            }

            // ---- Replacements & results() ----
            case 21 -> {
                Matcher m = Pattern.compile("(?<w>[a-z]+)(\\d+)").matcher("a1 b22 c333");
                StringBuilder sb = new StringBuilder();
                while (m.find()) m.appendReplacement(sb, "${w}:[$2]\\$");
                m.appendTail(sb);
                yield sb.toString();
            }
            case 22 -> {
                Matcher m = Pattern.compile("([a-z]+)=(\\d+)").matcher("x=1, y=22, z=333");
                String r1 = m.replaceAll("$2->$1");
                String r2 = m.replaceFirst("FIRST($0)");
                String r3 = m.replaceAll(mr -> mr.group(1).toUpperCase(java.util.Locale.ROOT) + ":" + mr.group(2));
                String r4 = m.replaceFirst(mr -> "[" + mr.start() + "-" + mr.end() + "]");
                yield r1 + "|" + r2 + "|" + r3 + "|" + r4;
            }
            case 23 -> {
                Matcher m = Pattern.compile("(\\w+):(\\d+)").matcher("a:1 b:22 c:333");
                List<String> list = m.results().map(r -> r.group(1) + "=" + r.group(2) + "@" + r.start()).toList();
                yield list.toString();
            }
            case 24 -> {
                Matcher m = Pattern.compile("(?<n>a)(b)").matcher("ab");
                String[] repls = {"$", "\\", "$9", "$12", "${}", "${1a}", "${no}", "${n", "$a", "\\a", "$0", "$01", "${n}"};
                StringBuilder sb = new StringBuilder();
                for (String r : repls) {
                    try {
                        sb.append(m.reset().replaceAll(r)).append('|');
                    } catch (RuntimeException e) {
                        sb.append(e.getClass().getSimpleName()).append(':').append(e.getMessage()).append('|');
                    }
                }
                yield sb.toString();
            }
            case 25 -> {
                Matcher m = Pattern.compile("a").matcher("aa");
                String e1, e2;
                try {
                    e1 = m.replaceAll(mr -> { m.reset(); return "x"; });
                } catch (RuntimeException e) {
                    e1 = e.getClass().getSimpleName();
                }
                try {
                    e2 = m.replaceFirst(mr -> { m.reset(); return "x"; });
                } catch (RuntimeException e) {
                    e2 = e.getClass().getSimpleName();
                }
                yield e1 + "|" + e2;
            }

            // ---- Split, splitWithDelimiters, splitAsStream, predicates, String methods ----
            case 26 -> {
                Pattern p = Pattern.compile(",");
                StringBuilder sb = new StringBuilder();
                for (String t : new String[] {"", ",", ",,", "a,b,", ",a,,b,"}) {
                    for (int lim : new int[] {-1, 0, 1, 2, 4}) {
                        sb.append(Arrays.toString(p.split(t, lim))).append('|');
                        sb.append(Arrays.toString(p.splitWithDelimiters(t, lim))).append(';');
                    }
                }
                yield sb.toString();
            }
            case 27 -> {
                Pattern p = Pattern.compile("");
                Pattern q = Pattern.compile("a*");
                StringBuilder sb = new StringBuilder();
                for (int lim : new int[] {-1, 0, 1, 2}) {
                    sb.append(Arrays.toString(p.split("ab", lim))).append('|');
                    sb.append(Arrays.toString(p.splitWithDelimiters("ab", lim))).append('|');
                    sb.append(Arrays.toString(q.split("a", lim))).append(';');
                }
                yield sb.toString();
            }
            case 28 -> {
                Pattern p = Pattern.compile(",");
                yield p.splitAsStream("").toList() + "|" + p.splitAsStream(",").toList() + "|"
                        + p.splitAsStream(",a,,b,").toList() + "|" + Pattern.compile("").splitAsStream("ab").toList();
            }
            case 29 -> {
                Pattern p = Pattern.compile("\\d+");
                yield p.asPredicate().test("a12b") + "," + p.asPredicate().test("abc") + ","
                        + p.asMatchPredicate().test("123") + "," + p.asMatchPredicate().test("a123") + ","
                        + Pattern.matches("\\d+", "42") + "," + Pattern.matches("\\d+", "a42");
            }
            case 30 -> {
                String s = "foo12bar345baz";
                yield s.matches("[a-z0-9]+") + "|" + s.matches("\\d+") + "|"
                        + s.replaceAll("(\\d+)", "[$1]") + "|" + s.replaceFirst("\\d+", "#") + "|"
                        + Arrays.toString(s.splitWithDelimiters("\\d+", 0)) + "|"
                        + Arrays.toString(s.splitWithDelimiters("\\d+", 2));
            }

            // ---- Regions, transparent & anchoring bounds, surrogate boundaries ----
            case 31 -> {
                StringBuilder sb = new StringBuilder();
                for (String pat : new String[] {"^a", "a$", "(?m)^a$", "(?<=^a)b", "(?=$)", "(?=^+)", "\\ba\\b"}) {
                    Pattern p = Pattern.compile(pat);
                    for (String t : new String[] {"xab", "ab", "b\na\n", "a1b"}) {
                        for (int k = 0; k < 4; k++) {
                            Matcher m = p.matcher(t).region(1, t.length() - 1)
                                    .useAnchoringBounds((k & 1) == 0).useTransparentBounds((k & 2) == 0);
                            sb.append(m.find() ? '1' : '0');
                        }
                        sb.append(',');
                    }
                    sb.append(';');
                }
                yield sb.toString();
            }
            case 32 -> {
                // Region splitting a surrogate pair
                String s = "a😀";
                Matcher m1 = Pattern.compile(".").matcher(s).region(1, 2);
                Matcher m2 = Pattern.compile("[^abc]").matcher(s).region(1, 2);
                Matcher m3 = Pattern.compile(".").matcher(s).region(2, 3);
                yield m1.find() + "," + m1.hitEnd() + "|" + m2.find() + "," + m2.hitEnd() + "|" + m3.find();
            }

            // ---- Lookbehind, atomic, possessive, zero-length loops, tricky backtracking ----
            case 33 -> runOne("(?<=(a*))b", 0, new String[] {"b", "ab", "aaab"});
            case 34 -> runOne("(?<=(a+))b\\1", 0, new String[] {"ab", "aba", "aaaba", "aaabaa"});
            case 35 -> runOne("(?<=(aa|a))b", 0, new String[] {"ab", "aab"});
            case 36 -> runOne("(?<!a+)b", 0, new String[] {"b", "ab", "xb"});
            case 37 -> {
                Matcher m1 = Pattern.compile("(?<=(.))b").matcher("ab");
                Matcher m2 = Pattern.compile("(?<=(.))b").matcher("😀b");
                boolean f1 = m1.find(), f2 = m2.find();
                yield f1 + ":" + m1.start(1) + "," + m1.end(1) + "," + (int) m1.group(1).charAt(0) + "|"
                        + f2 + ":" + m2.start(1) + "," + m2.end(1) + "," + (int) m2.group(1).charAt(0);
            }
            case 38 -> runOne("(a|ab){2}+", 0, new String[] {"aa", "aba", "abab"});
            case 39 -> runOne("(?>(a|ab){2})", 0, new String[] {"aa", "aba", "abab"});
            case 40 -> runOne("(?=(a+))\\1ab", 0, new String[] {"aab", "aaab"});
            case 41 -> runOne("(a*){2,4}", 0, new String[] {"", "a", "aa"});
            case 42 -> runOne("(|a){2,3}b", 0, new String[] {"b", "ab", "aab", "aaab"});
            case 43 -> runOne("((?=b))*", 0, new String[] {"", "b", "bb"});
            case 44 -> runOne("()*", 0, new String[] {"", "a"});
            case 45 -> runOne("a(b*)(\\1)*", 0, new String[] {"a", "ab", "abb"});
            case 46 -> runOne("(?:(.)+){2}", 0, new String[] {"ab", "abc", "abcd"});
            case 47 -> runOne("((?>b??(?i:c{0,2}?))*(ab|(.ca??))*+(?:b\\2?[^a]?|\\2){1,2}|(([a-c].)??\\1*)*+($*+ba|a\\2+a+?)c){1,2}", 0, new String[] {"b-c ", "ab", "bc"});
            case 48 -> runOne("a((([ab]??)b*?|c(a*?a){2})*)(\\w(\\1)*|.+a)", Pattern.UNIX_LINES, new String[] {"ab1céAAé", "ab1", "a1"});

            // ---- Long input (stack safety in Rust; length kept within the JDK's recursive stack for (a|b)*) ----
            case 49 -> {
                String longA = "a".repeat(2000) + "b";
                String medA = "a".repeat(400) + "b";
                boolean b1 = Pattern.compile("a*b").matcher(longA).matches();
                boolean b2 = Pattern.compile("(a|b)*").matcher(medA).matches();
                boolean b3 = Pattern.compile(".*?b").matcher(longA).matches();
                boolean b4 = Pattern.compile("(?<=a*)b").matcher(longA).find();
                boolean b5 = Pattern.compile("(a)+b").matcher(longA).matches();
                yield b1 + "," + b2 + "," + b3 + "," + b4 + "," + b5;
            }

            // ---- Error cases (compile + runtime) ----
            case 50 -> {
                String[] bad = {
                    "a{99999999999}", "a{1,2", "a{abc}", "a{}", "\\k", "\\k<", "\\k<>", "\\k<1a>",
                    "\\x{}", "\\x{110000}", "\\u004", "\\0", "\\c", "\\p", "\\p{", "\\p{}", "\\N{}", "\\N{FOO",
                    "(?z)", "(?i-z)", "(?--i)", "[&&]", "[]", "[^]", "[\\R]", "[\\1]",
                    "\\p{IsFoo}", "\\p{InFoo}", "\\p{sc=Foo}", "\\p{blk=Foo}", "\\p{gc=Foo}", "\\p{javaFoo}"
                };
                StringBuilder sb = new StringBuilder();
                for (String r : bad) {
                    try {
                        Pattern.compile(r);
                        sb.append("OK;");
                    } catch (PatternSyntaxException e) {
                        sb.append(e.getIndex()).append(':').append(e.getDescription()).append(';');
                    }
                }
                yield sb.toString();
            }
            case 51 -> {
                StringBuilder sb = new StringBuilder();
                try { Pattern.compile("a", 0x1000); } catch (RuntimeException e) { sb.append(e.getClass().getSimpleName()).append(':').append(e.getMessage()).append('|'); }
                Matcher m = Pattern.compile("(a)").matcher("a");
                try { m.start(); } catch (RuntimeException e) { sb.append(e.getClass().getSimpleName()).append(':').append(e.getMessage()).append('|'); }
                try { m.toMatchResult().start(); } catch (RuntimeException e) { sb.append(e.getClass().getSimpleName()).append(':').append(e.getMessage()).append('|'); }
                try { m.region(-1, 1); } catch (RuntimeException e) { sb.append(e.getClass().getSimpleName()).append(':').append(e.getMessage()).append('|'); }
                try { m.region(1, 0); } catch (RuntimeException e) { sb.append(e.getClass().getSimpleName()).append(':').append(e.getMessage()).append('|'); }
                try { m.find(5); } catch (RuntimeException e) { sb.append(e.getClass().getSimpleName()).append(':').append(e.getMessage()).append('|'); }
                try { m.usePattern(null); } catch (RuntimeException e) { sb.append(e.getClass().getSimpleName()).append(':').append(e.getMessage()).append('|'); }
                m.find();
                try { m.group(9); } catch (RuntimeException e) { sb.append(e.getClass().getSimpleName()).append(':').append(e.getMessage()).append('|'); }
                try { m.group("no"); } catch (RuntimeException e) { sb.append(e.getClass().getSimpleName()).append(':').append(e.getMessage()).append('|'); }
                yield sb.toString();
            }

            // ---- Edge cases from exhaustive short-pattern checks ----
            case 52 -> runOne("{1}", 0, new String[] {"", "a", "ab"});
            case 53 -> runOne("({0,2}|a)+", 0, new String[] {"", "a", "aa", "b"});
            case 54 -> runOne("\\p\\QP", 0, new String[] {"!", "a", "P", "."});
            case 55 -> runOne("(a)\\1\\Q0\\E", 0, new String[] {"aa0", "a0", "aa"});
            case 56 -> runOne("a\\Q1\\E|a{1\\Q}\\E|\\Q0\\E", 0, new String[] {"a1", "a", "0", "a{1}"});
            case 57 -> runOne("[!-&&]", 0, new String[] {"!", "#", "&", "'", "-", "a"});
            case 58 -> runOne("[a-&&]", 0, new String[] {"a", "&", "-"});
            case 59 -> {
                String[] bad = {"{", "{a", "a{", "{1", "{1,", "{1,a", "{1{"};
                StringBuilder sb = new StringBuilder();
                for (String r : bad) {
                    try {
                        Pattern.compile(r);
                        sb.append("OK;");
                    } catch (PatternSyntaxException e) {
                        sb.append(e.getIndex()).append(':').append(e.getDescription()).append(';');
                    }
                }
                yield sb.toString();
            }
            case 60 -> {
                String[] bad = {"[\\", "(\\", "[a-", "[a-\\", "\\Q\\E\\"};
                StringBuilder sb = new StringBuilder();
                for (String r : bad) {
                    try {
                        Pattern.compile(r);
                        sb.append("OK;");
                    } catch (PatternSyntaxException e) {
                        sb.append(e.getIndex()).append(':').append(e.getDescription()).append(';');
                    }
                }
                yield sb.toString();
            }
            case 61 -> {
                String[] bad = {"(?", "(?$", "(?@", "(?i", "(?-"};
                StringBuilder sb = new StringBuilder();
                for (String r : bad) {
                    try {
                        Pattern.compile(r);
                        sb.append("OK;");
                    } catch (PatternSyntaxException e) {
                        sb.append(e.getIndex()).append(':').append(e.getDescription()).append(';');
                    }
                }
                yield sb.toString();
            }
            case 62 -> {
                String[] pats = {"[&&]", "[&&&", "[&&a]", "[a&&]"};
                StringBuilder sb = new StringBuilder();
                for (String r : pats) {
                    try {
                        Pattern p = Pattern.compile(r);
                        sb.append("OK:").append(p.matcher("a").matches()).append(',').append(p.matcher("&").matches()).append(';');
                    } catch (PatternSyntaxException e) {
                        sb.append(e.getIndex()).append(':').append(e.getDescription()).append(';');
                    }
                }
                yield sb.toString();
            }
            case 63 -> {
                String[] pats = {"\\xE", "\\u\\", "\\x{E\\", "\\c\\Q", "\\c\\\\Q", "\\0\\Q0"};
                StringBuilder sb = new StringBuilder();
                for (String r : pats) {
                    try {
                        Pattern p = Pattern.compile(r);
                        sb.append("OK:").append(p.matcher("\u001c").matches()).append(',').append(p.matcher("\u00000").matches()).append(';');
                    } catch (PatternSyntaxException e) {
                        sb.append(e.getIndex()).append(':').append(e.getDescription()).append(';');
                    }
                }
                yield sb.toString();
            }

            default -> "out of range " + n;
        };
    }
}
