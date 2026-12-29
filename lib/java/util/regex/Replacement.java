package java.util.regex;

import java.util.ArrayList;
import java.util.Map;

/**
 * A parsed replacement template split into plain-text segments and resolved capturing-group indices.
 * Parsed once per replacement call (or once for an entire {@code replaceAll}) and written against each match.
 */
final class Replacement {
    /** Literal chunks interspersed with group references; {@code chunks.length == groupRefs.length + 1}. */
    private final String[] chunks;
    private final int[] groupRefs;

    private Replacement(String[] chunks, int[] groupRefs) {
        this.chunks = chunks;
        this.groupRefs = groupRefs;
    }

    /**
     * Parses a replacement template against the pattern's capturing groups, throwing the API's
     * {@link IllegalArgumentException} or {@link IndexOutOfBoundsException} on malformed escapes or group references.
     */
    static Replacement parse(String template, int maxGroup, Map<String, Integer> groupNames) {
        int len = template.length();
        ArrayList<String> texts = new ArrayList<>();
        ArrayList<Integer> refs = new ArrayList<>();
        StringBuilder lit = new StringBuilder();
        int i = 0;

        while (i < len) {
            char ch = template.charAt(i);
            if (ch == '\\') {
                i++;
                if (i == len) {
                    throw new IllegalArgumentException("character to be escaped is missing");
                }
                lit.append(template.charAt(i++));
            } else if (ch == '$') {
                i++;
                if (i == len) {
                    throw new IllegalArgumentException("Illegal group reference: group index is missing");
                }
                int groupIndex;
                char next = template.charAt(i);
                if (next == '{') {
                    i++;
                    int nameBegin = i;
                    while (i < len && isNameChar(template.charAt(i))) {
                        i++;
                    }
                    if (i == nameBegin) {
                        throw new IllegalArgumentException("named capturing group has 0 length name");
                    }
                    if (i == len || template.charAt(i) != '}') {
                        throw new IllegalArgumentException("named capturing group is missing trailing '}'");
                    }
                    String name = template.substring(nameBegin, i);
                    i++; // past '}'
                    char head = name.charAt(0);
                    if (head >= '0' && head <= '9') {
                        throw new IllegalArgumentException("capturing group name {" + name + "} starts with digit character");
                    }
                    Integer resolved = groupNames.get(name);
                    if (resolved == null) {
                        throw new IllegalArgumentException("No group with name {" + name + "}");
                    }
                    groupIndex = resolved;
                } else if (next >= '0' && next <= '9') {
                    // Consume the first digit, then as many further digits as stay within the pattern's group count.
                    int num = next - '0';
                    i++;
                    while (i < len) {
                        char d = template.charAt(i);
                        if (d < '0' || d > '9') break;
                        int extended = num * 10 + (d - '0');
                        if (extended > maxGroup) break;
                        num = extended;
                        i++;
                    }
                    if (num > maxGroup) {
                        throw new IndexOutOfBoundsException("No group " + num);
                    }
                    groupIndex = num;
                } else {
                    throw new IllegalArgumentException("Illegal group reference");
                }
                texts.add(lit.toString());
                lit.setLength(0);
                refs.add(groupIndex);
            } else {
                lit.append(ch);
                i++;
            }
        }
        texts.add(lit.toString());

        String[] chunkArray = new String[texts.size()];
        for (int k = 0; k < chunkArray.length; k++) chunkArray[k] = texts.get(k);
        int[] refArray = new int[refs.size()];
        for (int k = 0; k < refArray.length; k++) refArray[k] = refs.get(k);
        return new Replacement(chunkArray, refArray);
    }

    /** Appends this replacement expanded against {@code found} onto {@code dest}. */
    void writeTo(StringBuilder dest, MatchResult found) {
        dest.append(chunks[0]);
        for (int k = 0; k < groupRefs.length; k++) {
            String captured = found.group(groupRefs[k]);
            if (captured != null) {
                dest.append(captured);
            }
            dest.append(chunks[k + 1]);
        }
    }

    private static boolean isNameChar(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
    }
}
