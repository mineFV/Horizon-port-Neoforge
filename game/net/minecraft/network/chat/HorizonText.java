package net.minecraft.network.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * Not the game's: a text's plain text, as Component.getString gives it (observed, `standins --horizon-src`): its
 * contents', then its siblings'. A translation is its language's text for the key (else the fallback, else the key),
 * with %s and %1$s replaced by the arguments and %% by %; a template it can't read stands as it is.
 */
public final class HorizonText {
    private HorizonText() {}

    static void append(Component c, StringBuilder out) {
        ComponentContents contents = c.getContents();
        if (contents instanceof PlainTextContents plain) {
            out.append(plain.text());
        } else if (contents instanceof TranslatableContents t) {
            for (FormattedText part : parts(t)) {
                if (part instanceof Component component) append(component, out);
                else out.append(((Letters) part).text());
            }
        } else {
            throw new UnsupportedOperationException("the text of " + contents + " isn't modelled (horizon-port-neoforge)");
        }
        for (Component sibling : c.getSiblings()) append(sibling, out);
    }

    /** What a translation is made of, in its order: its own words, and what its arguments say. One that can't be read is its template alone. */
    public static List<FormattedText> parts(TranslatableContents t) {
        Language language = Language.getInstance();
        String template = t.getFallback() != null ? language.getOrDefault(t.getKey(), t.getFallback()) : language.getOrDefault(t.getKey());
        List<FormattedText> made = new ArrayList<>();
        return format(template, t.getArgs(), made) ? made : List.of(new Letters(template));
    }

    /** Letters without a style of theirs. */
    private record Letters(String text) implements FormattedText {
        @Override
        public <T> Optional<T> visit(ContentConsumer<T> acceptor) {
            return acceptor.accept(text);
        }

        @Override
        public <T> Optional<T> visit(StyledContentConsumer<T> acceptor, Style style) {
            return acceptor.accept(style, text);
        }
    }

    /** False when the template can't be read: a % not followed by s or %, an argument out of range. */
    private static boolean format(String template, Object[] args, List<FormattedText> out) {
        int next = 0, from = 0;
        for (int i = template.indexOf('%'); i >= 0; i = template.indexOf('%', from)) {
            if (i > from) out.add(new Letters(template.substring(from, i)));
            int j = i + 1, index = -1, digits = j;
            while (digits < template.length() && template.charAt(digits) >= '0' && template.charAt(digits) <= '9') digits++;
            if (digits > j && digits < template.length() && template.charAt(digits) == '$') {
                int n = 0;
                for (int d = j; d < digits; d++) n = n * 10 + (template.charAt(d) - '0');
                if (n == 0) return false;
                index = n - 1;
                j = digits + 1;
            }
            if (j >= template.length()) return false;
            char kind = template.charAt(j);
            if (kind == '%' && index < 0) {
                out.add(new Letters("%"));
            } else if (kind == 's') {
                int at = index >= 0 ? index : next++;
                if (at < 0 || at >= args.length) return false;
                out.add(args[at] instanceof Component component ? component : new Letters(args[at] == null ? "null" : args[at].toString()));
            } else {
                return false;
            }
            from = j + 1;
        }
        if (from < template.length()) out.add(new Letters(template.substring(from)));
        return true;
    }

    /**
     * A text in the game's JSON form, as /tellraw and ComponentSerialization take it (its public format), for Horizon to
     * draw (TextHost::text_from_json): "text" for a literal, "translate" with "fallback" and "with" for a translation (an
     * argument that isn't a text as the literal of its String.valueOf, as a translation formats it), the style's colour
     * (TextColor.serialize: a name or #RRGGBB) and formats where they are set, the siblings in "extra"; what a click does
     * and what shows under the mouse as Minecraft writes them since 1.21.5 (an item by its id and count alone).
     */
    public static String json(Component c) {
        StringBuilder out = new StringBuilder();
        json(c, out);
        return out.toString();
    }

    private static void click(ClickEvent event, StringBuilder out) {
        String value = event.getValue();
        String key = switch (event.getAction()) {
            case OPEN_URL -> "url";
            case OPEN_FILE -> "path";
            case RUN_COMMAND, SUGGEST_COMMAND -> "command";
            case CHANGE_PAGE -> "page";
            case COPY_TO_CLIPBOARD -> "value";
        };
        out.append(",\"click_event\":{\"action\":");
        quote(event.getAction().getSerializedName(), out);
        out.append(",\"").append(key).append("\":");
        if (event.getAction() == ClickEvent.Action.CHANGE_PAGE && value.matches("[0-9]{1,9}")) out.append(Integer.parseInt(value));
        else quote(value, out);
        out.append('}');
    }

    private static void hover(HoverEvent event, StringBuilder out) {
        out.append(",\"hover_event\":{\"action\":");
        quote(event.getAction().getSerializedName(), out);
        Component text = event.getValue(HoverEvent.Action.SHOW_TEXT);
        HoverEvent.ItemStackInfo item = event.getValue(HoverEvent.Action.SHOW_ITEM);
        HoverEvent.EntityTooltipInfo being = event.getValue(HoverEvent.Action.SHOW_ENTITY);
        if (text != null) {
            out.append(",\"value\":");
            json(text, out);
        } else if (item != null) {
            net.minecraft.world.item.ItemStack stack = item.getItemStack();
            out.append(",\"id\":");
            quote(String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem())), out);
            out.append(",\"count\":").append(stack.getCount());
        } else if (being != null) {
            out.append(",\"id\":");
            quote(String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(being.type)), out);
            out.append(",\"uuid\":");
            quote(being.id.toString(), out);
            if (being.name.isPresent()) {
                out.append(",\"name\":");
                json(being.name.get(), out);
            }
        }
        out.append('}');
    }

    private static void json(Component c, StringBuilder out) {
        ComponentContents contents = c.getContents();
        out.append('{');
        if (contents instanceof PlainTextContents plain) {
            out.append("\"text\":");
            quote(plain.text(), out);
        } else if (contents instanceof TranslatableContents t) {
            out.append("\"translate\":");
            quote(t.getKey(), out);
            if (t.getFallback() != null) {
                out.append(",\"fallback\":");
                quote(t.getFallback(), out);
            }
            Object[] args = t.getArgs();
            if (args.length > 0) {
                out.append(",\"with\":[");
                for (int i = 0; i < args.length; i++) {
                    if (i > 0) out.append(',');
                    if (args[i] instanceof Component arg) {
                        json(arg, out);
                    } else {
                        out.append("{\"text\":");
                        quote(String.valueOf(args[i]), out);
                        out.append('}');
                    }
                }
                out.append(']');
            }
        } else {
            throw new UnsupportedOperationException("the JSON of " + contents + " isn't modelled (horizon-port-neoforge)");
        }
        Style style = c.getStyle();
        if (style.color != null) {
            out.append(",\"color\":");
            quote(style.color.serialize(), out);
        }
        flag("bold", style.bold, out);
        flag("italic", style.italic, out);
        flag("underlined", style.underlined, out);
        flag("strikethrough", style.strikethrough, out);
        flag("obfuscated", style.obfuscated, out);
        if (style.insertion != null) {
            out.append(",\"insertion\":");
            quote(style.insertion, out);
        }
        if (style.clickEvent != null) click(style.clickEvent, out);
        if (style.hoverEvent != null) hover(style.hoverEvent, out);
        java.util.List<Component> siblings = c.getSiblings();
        if (!siblings.isEmpty()) {
            out.append(",\"extra\":[");
            for (int i = 0; i < siblings.size(); i++) {
                if (i > 0) out.append(',');
                json(siblings.get(i), out);
            }
            out.append(']');
        }
        out.append('}');
    }

    private static void flag(String name, Boolean value, StringBuilder out) {
        if (value != null) out.append(",\"").append(name).append("\":").append(value.booleanValue());
    }

    /** A JSON string: quotes and backslashes escaped, control characters as \\u escapes. */
    private static void quote(String text, StringBuilder out) {
        out.append('"');
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '"' || ch == '\\') {
                out.append('\\').append(ch);
            } else if (ch < 0x20) {
                out.append("\\u00").append(HEX[ch >> 4]).append(HEX[ch & 15]);
            } else {
                out.append(ch);
            }
        }
        out.append('"');
    }

    private static final char[] HEX = "0123456789abcdef".toCharArray();
}
