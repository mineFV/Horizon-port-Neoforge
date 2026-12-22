package net.minecraft.network.chat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.HorizonCodecs;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Stream;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

/**
 * Not the game's: a text's codecs, written from what the game's give for it (observed in a server through JsonOps and
 * NbtOps: TextCodecProbe): a string for a plain text without style nor siblings, a list for one and its siblings (read
 * only), else its contents' fields, its siblings ("extra") and its style's fields. The contents modelled are a plain text
 * and a translation; a key's name, a score, a selector and NBT refuse, and so does a hover event.
 */
final class HorizonTextCodecs {
    private HorizonTextCodecs() {}

    /** A text's codec (ComponentSerialization.CODEC): it holds itself, for its siblings and a translation's arguments. */
    static Codec<Component> text() {
        Codec<Component>[] made = self();
        Codec<Component> self = Codec.lazyInitialized(() -> made[0]);
        Codec<List<Component>> some = ExtraCodecs.nonEmptyList(self.listOf());
        Contents contents = new Contents(self);
        Codec<Component> whole = RecordCodecBuilder.create(i -> i.group(contents.forGetter(Component::getContents), some.optionalFieldOf("extra", List.of()).forGetter(Component::getSiblings),
                style().forGetter(Component::getStyle)).apply(i, (held, siblings, style) -> new MutableComponent(held, new ArrayList<>(siblings), style)));
        made[0] = Codec.either(Codec.either(Codec.STRING, some), whole).xmap(read -> read.map(brief -> brief.map(Component::literal, HorizonTextCodecs::joined), text -> text), text -> {
            String plain = plain(text);
            return plain != null ? Either.left(Either.left(plain)) : Either.right(text);
        });
        return made[0];
    }

    @SuppressWarnings("unchecked")
    private static Codec<Component>[] self() {
        return new Codec[1];
    }

    /** A plain text's own when nothing else is said of it, else null. */
    private static String plain(Component text) {
        return text.getContents() instanceof PlainTextContents p && text.getSiblings().isEmpty() && text.getStyle().isEmpty() ? p.text() : null;
    }

    private static Component joined(List<Component> texts) {
        MutableComponent first = texts.get(0).copy();
        for (int i = 1; i < texts.size(); i++) first.append(texts.get(i));
        return first;
    }

    private static MapCodec<Style> style() {
        return RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.comapFlatMap(TextColor::parseColor, TextColor::serialize).optionalFieldOf("color").forGetter(s -> Optional.ofNullable(s.color)),
                Codec.BOOL.optionalFieldOf("bold").forGetter(s -> Optional.ofNullable(s.bold)), Codec.BOOL.optionalFieldOf("italic").forGetter(s -> Optional.ofNullable(s.italic)),
                Codec.BOOL.optionalFieldOf("underlined").forGetter(s -> Optional.ofNullable(s.underlined)), Codec.BOOL.optionalFieldOf("strikethrough").forGetter(s -> Optional.ofNullable(s.strikethrough)),
                Codec.BOOL.optionalFieldOf("obfuscated").forGetter(s -> Optional.ofNullable(s.obfuscated)), click().optionalFieldOf("clickEvent").forGetter(s -> Optional.ofNullable(s.clickEvent)),
                HorizonCodecs.<HoverEvent>game("HoverEvent.CODEC").optionalFieldOf("hoverEvent").forGetter(s -> Optional.ofNullable(s.hoverEvent)),
                Codec.STRING.optionalFieldOf("insertion").forGetter(s -> Optional.ofNullable(s.insertion)), ResourceLocation.CODEC.optionalFieldOf("font").forGetter(s -> Optional.ofNullable(s.font)))
                .apply(i, (color, bold, italic, underlined, strikethrough, obfuscated, click, hover, insertion, font) -> Style.of(color.orElse(null), bold.orElse(null), italic.orElse(null), underlined.orElse(null),
                        strikethrough.orElse(null), obfuscated.orElse(null), click.orElse(null), hover.orElse(null), insertion.orElse(null), font.orElse(null))));
    }

    /** Observed: an action a server's text may hold and its value. */
    private static Codec<ClickEvent> click() {
        Codec<ClickEvent.Action> action = net.minecraft.util.StringRepresentable.fromEnum(ClickEvent.Action::values)
                .validate(a -> a.isAllowedFromServer() ? DataResult.success(a, com.mojang.serialization.Lifecycle.stable()) : DataResult.error(() -> "Action not allowed: " + a));
        return RecordCodecBuilder.create(i -> i.group(action.fieldOf("action").forGetter(ClickEvent::getAction), Codec.STRING.fieldOf("value").forGetter(ClickEvent::getValue)).apply(i, ClickEvent::new));
    }

    /**
     * A text's contents, among its other fields: by its "type" when one is written, else the first kind that reads them.
     * Written without it.
     */
    private static final class Contents extends MapCodec<ComponentContents> {
        private static final List<String> OTHERS = List.of("keybind", "score", "selector", "nbt");
        private final MapCodec<PlainTextContents> plain = Codec.STRING.fieldOf("text").xmap(PlainTextContents::create, PlainTextContents::text);
        private final MapCodec<TranslatableContents> translation;

        Contents(Codec<Component> text) {
            Codec<Object> argument = Codec.either(new Value(), text).xmap(read -> read.map(value -> value, c -> {
                String own = HorizonTextCodecs.plain(c);
                return own != null ? own : c;
            }), value -> value instanceof Component c ? Either.right(c) : Either.left(value));
            translation = RecordCodecBuilder.mapCodec(i -> i.group(Codec.STRING.fieldOf("translate").forGetter(TranslatableContents::getKey),
                    Codec.STRING.lenientOptionalFieldOf("fallback").forGetter(t -> Optional.ofNullable(t.getFallback())),
                    argument.listOf().optionalFieldOf("with").forGetter(t -> t.getArgs().length == 0 ? Optional.empty() : Optional.of(Arrays.asList(t.getArgs()))))
                    .apply(i, (key, fallback, args) -> new TranslatableContents(key, fallback.orElse(null), args.map(List::toArray).orElse(TranslatableContents.NO_ARGS))));
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.concat(Stream.concat(plain.keys(ops), translation.keys(ops)), Stream.of(ops.createString("type")));
        }

        @Override
        public <T> DataResult<ComponentContents> decode(DynamicOps<T> ops, MapLike<T> input) {
            T type = input.get("type");
            if (type != null) return Codec.STRING.parse(ops, type).flatMap(name -> typed(name, ops, input));
            DataResult<PlainTextContents> read = plain.decode(ops, input);
            if (read.result().isPresent()) return read.map(c -> c);
            DataResult<TranslatableContents> translated = translation.decode(ops, input);
            if (translated.result().isPresent()) return translated.map(c -> c);
            for (String other : OTHERS) if (input.get(other) != null) throw refused(other);
            return DataResult.error(() -> "No matching codec found");
        }

        private <T> DataResult<ComponentContents> typed(String name, DynamicOps<T> ops, MapLike<T> input) {
            if (name.equals("text")) return plain.decode(ops, input).map(c -> c);
            if (name.equals("translatable")) return translation.decode(ops, input).map(c -> c);
            if (OTHERS.contains(name)) throw refused(name);
            return DataResult.error(() -> "Unknown element name:" + name);
        }

        private static UnsupportedOperationException refused(String kind) {
            return new UnsupportedOperationException("a text's contents of the kind " + kind + " aren't modelled (horizon-port-neoforge)");
        }

        @Override
        public <T> RecordBuilder<T> encode(ComponentContents input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            if (input instanceof PlainTextContents p) return plain.encode(p, ops, prefix);
            if (input instanceof TranslatableContents t) return translation.encode(t, ops, prefix);
            throw new UnsupportedOperationException("writing " + input + " isn't modelled (horizon-port-neoforge)");
        }
    }

    /** A translation's argument that isn't a text: a word, a number or whether something is so. */
    private static final class Value implements Codec<Object> {
        @Override
        public <T> DataResult<Pair<Object, T>> decode(DynamicOps<T> ops, T input) {
            Optional<String> word = ops.getStringValue(input).result();
            if (word.isPresent()) return DataResult.success(Pair.of(word.get(), ops.empty()));
            Optional<Number> number = ops.getNumberValue(input).result();
            if (number.isPresent()) return DataResult.success(Pair.of(least(number.get()), ops.empty()));
            Optional<Boolean> flag = ops.getBooleanValue(input).result();
            if (flag.isPresent()) return DataResult.success(Pair.of(flag.get(), ops.empty()));
            return DataResult.error(() -> "neither a word nor a number: " + input);
        }

        @Override
        public <T> DataResult<T> encode(Object input, DynamicOps<T> ops, T prefix) {
            if (input instanceof String s) return DataResult.success(ops.createString(s));
            if (input instanceof Number n) return DataResult.success(number(n, ops));
            if (input instanceof Boolean b) return DataResult.success(ops.createBoolean(b));
            throw new UnsupportedOperationException("a translation's argument of " + (input == null ? "nothing" : input.getClass().getName()) + " isn't modelled (horizon-port-neoforge)");
        }
    }

    private static <T> T number(Number n, DynamicOps<T> ops) {
        if (n instanceof Integer) return ops.createInt(n.intValue());
        if (n instanceof Long) return ops.createLong(n.longValue());
        if (n instanceof Float) return ops.createFloat(n.floatValue());
        if (n instanceof Double) return ops.createDouble(n.doubleValue());
        if (n instanceof Byte) return ops.createByte(n.byteValue());
        if (n instanceof Short) return ops.createShort(n.shortValue());
        throw new UnsupportedOperationException("a translation's argument of " + n.getClass().getName() + " isn't modelled (horizon-port-neoforge)");
    }

    /** Observed: a number read from NBT as it is; from JSON, of the least type that holds it (a byte first, a float before a double). */
    private static Number least(Number n) {
        if (n instanceof Integer || n instanceof Long || n instanceof Float || n instanceof Double || n instanceof Byte || n instanceof Short) return n;
        double value = n.doubleValue();
        if (Math.abs(value) >= 1L << 53) throw new UnsupportedOperationException("a translation's argument of " + n + " isn't modelled (horizon-port-neoforge)");
        long whole = (long) value;
        if (whole != value) return (float) value == value ? (Number) (float) value : (Number) value;
        if ((byte) whole == whole) return (byte) whole;
        if ((short) whole == whole) return (short) whole;
        return (int) whole == whole ? (Number) (int) whole : (Number) whole;
    }

    /** ComponentSerialization.flatCodec: a text's JSON in a string, its names in their order; read, any JSON the model reads. */
    static final class Flat implements Codec<Component> {
        private final Codec<String> string;

        Flat(int most) {
            this.string = Codec.sizeLimitedString(most);
        }

        private static DynamicOps<JsonElement> json(DynamicOps<?> ops) {
            return ops instanceof RegistryOps<?> registries ? registries.withParent(JsonOps.INSTANCE) : JsonOps.INSTANCE;
        }

        @Override
        public <T> DataResult<Pair<Component, T>> decode(DynamicOps<T> ops, T input) {
            return string.parse(ops, input).flatMap(text -> {
                try {
                    return ComponentSerialization.CODEC.parse(json(ops), JsonParser.parseString(text)).map(c -> Pair.of(c, ops.empty()));
                } catch (JsonParseException e) {
                    return DataResult.error(e::getMessage);
                }
            });
        }

        @Override
        public <T> DataResult<T> encode(Component input, DynamicOps<T> ops, T prefix) {
            return ComponentSerialization.CODEC.encodeStart(json(ops), input).flatMap(made -> string.encodeStart(ops, sorted(made).toString()));
        }

        private static JsonElement sorted(JsonElement json) {
            if (json instanceof JsonArray array) {
                JsonArray out = new JsonArray();
                for (JsonElement e : array) out.add(sorted(e));
                return out;
            }
            if (!(json instanceof JsonObject object)) return json;
            TreeMap<String, JsonElement> byName = new TreeMap<>();
            for (java.util.Map.Entry<String, JsonElement> e : object.entrySet()) byName.put(e.getKey(), sorted(e.getValue()));
            JsonObject out = new JsonObject();
            byName.forEach(out::add);
            return out;
        }
    }
}
