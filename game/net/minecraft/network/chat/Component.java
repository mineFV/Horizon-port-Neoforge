package net.minecraft.network.chat;

import java.util.List;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * The stand-in for the game's Component: contents, a style and siblings. Its plain text (getString) is its contents'
 * then its siblings', a translation's from the game's language (Language), observed (`standins --horizon-src`).
 */
public interface Component extends com.mojang.brigadier.Message, FormattedText {
    /** A text in its visual order (bidirectional), for drawing it: the client's, not modelled. */
    net.minecraft.util.FormattedCharSequence getVisualOrderText();

    Style getStyle();

    ComponentContents getContents();

    List<Component> getSiblings();

    @Override
    default String getString() {
        StringBuilder b = new StringBuilder();
        HorizonText.append(this, b);
        return b.toString();
    }

    default MutableComponent plainCopy() {
        return MutableComponent.create(getContents());
    }

    default MutableComponent copy() {
        return new MutableComponent(getContents(), new java.util.ArrayList<>(getSiblings()), getStyle());
    }

    static Component nullToEmpty(String text) {
        return text != null ? literal(text) : CommonComponents.EMPTY;
    }

    static MutableComponent literal(String text) {
        return MutableComponent.create(PlainTextContents.create(text));
    }

    static MutableComponent translatable(String key) {
        return MutableComponent.create(new TranslatableContents(key, null, TranslatableContents.NO_ARGS));
    }

    static MutableComponent translatable(String key, Object... args) {
        return MutableComponent.create(new TranslatableContents(key, null, args));
    }

    static MutableComponent translatableWithFallback(String key, String fallback) {
        return MutableComponent.create(new TranslatableContents(key, fallback, TranslatableContents.NO_ARGS));
    }

    static MutableComponent translatableWithFallback(String key, String fallback, Object... args) {
        return MutableComponent.create(new TranslatableContents(key, fallback, args));
    }

    static MutableComponent empty() {
        return MutableComponent.create(PlainTextContents.EMPTY);
    }

    static Component translationArg(net.minecraft.resources.ResourceLocation id) {
        return literal(id.toString());
    }

    static Component translationArg(java.util.UUID id) {
        return literal(id.toString());
    }

    /**
     * The stand-in for the game's Component.Serializer: a text as JSON and back (a block entity's custom name is saved so),
     * through its codec (observed, TextCodecProbe). Read, plain JSON alone: what else Gson takes, lenient there, refuses.
     */
    class Serializer {
        private Serializer() {}

        public static String toJson(Component text, net.minecraft.core.HolderLookup.Provider registries) {
            return ComponentSerialization.CODEC.encodeStart(registries.createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), text)
                    .getOrThrow(com.google.gson.JsonParseException::new).toString();
        }

        public static MutableComponent fromJson(String json, net.minecraft.core.HolderLookup.Provider registries) {
            return (MutableComponent) ComponentSerialization.CODEC.parse(registries.createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), com.google.gson.JsonParser.parseString(json))
                    .getOrThrow(com.google.gson.JsonParseException::new);
        }
    }
}
