package horizonneo.probe;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Every constant a stand-in declares that can be told in words (the tool lists them: StandIns.constants), whatever its class: a wrong name (a kind of harm's, once) says nothing until it is looked for. In a server only. */
final class AllConstantsProbe {
    private AllConstantsProbe() {}

    static void run() {
        String list;
        try (InputStream in = AllConstantsProbe.class.getResourceAsStream("/horizonneo/probe/constants.txt")) {
            list = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        String of = null;
        StringBuilder b = new StringBuilder();
        // One answer a class: a few thousand constants, by the names of their fields.
        for (String line : (list + "- -\n").split("\n")) {
            String[] w = line.split(" ");
            if (!w[0].equals(of)) {
                String text = b.toString();
                if (of != null) GameProbe.p("constants of " + of, () -> text);
                of = w[0];
                b = new StringBuilder();
            }
            if (!of.equals("-")) b.append(w[1]).append('=').append(told(of, w[1])).append("; ");
        }
    }

    private static String told(String of, String field) {
        try {
            return say(Class.forName(of).getField(field).get(null));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            Throwable why = e;
            while (why.getCause() != null && why.getCause() != why) why = why.getCause();
            return "throws " + why.getClass().getName();
        }
    }

    @SuppressWarnings("unchecked")
    private static String named(Registry<?> registry, Object value) {
        return ((Registry<Object>) registry).getResourceKey(value).map(ResourceKey::toString).orElse("not registered");
    }

    private static String say(Object value) {
        if (value instanceof Optional<?> o) return o.map(AllConstantsProbe::say).orElse("empty");
        if (value instanceof TagKey<?> tag) return tag.registry().location() + "#" + tag.location();
        if (value instanceof Holder<?> holder) return holder.unwrapKey().map(k -> k.toString()).orElseGet(() -> "direct " + say(holder.value()));
        // By what they say of themselves: the probe's world knows few of the game's.
        if (value instanceof Block || value instanceof Item) return value.toString();
        if (value instanceof Fluid fluid) return named(BuiltInRegistries.FLUID, fluid);
        if (value instanceof EntityType<?> type) return named(BuiltInRegistries.ENTITY_TYPE, type);
        if (value instanceof MobEffect effect) return named(BuiltInRegistries.MOB_EFFECT, effect);
        if (value instanceof Attribute attribute) return named(BuiltInRegistries.ATTRIBUTE, attribute);
        if (value instanceof SoundEvent sound) return sound.getLocation().toString();
        if (value instanceof SoundType s) return s.getVolume() + "/" + s.getPitch() + "/" + say(s.getBreakSound()) + "/" + say(s.getStepSound()) + "/" + say(s.getPlaceSound()) + "/" + say(s.getHitSound()) + "/" + say(s.getFallSound());
        if (value instanceof Component text) return text.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t ? "key " + t.getKey() : text.getString().replace("\n", "/n");
        if (value instanceof VoxelShape shape) return shape.toAabbs().toString();
        if (value instanceof Property<?> property) return property.getName() + property.getPossibleValues();
        if (value instanceof Enum<?> e) return e.name();
        if (value instanceof ResourceKey<?> || value instanceof ResourceLocation || value instanceof String || value instanceof Number || value instanceof Boolean || value instanceof Character
                || value instanceof Vec3 || value instanceof Vec3i || value instanceof AABB || value instanceof EntityDimensions) return String.valueOf(value);
        return value == null ? "null" : "something";
    }
}
