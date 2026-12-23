package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.neoforge.common.EffectCure;
import net.neoforged.neoforge.common.EffectCures;

/** Effects and potions: what each is, one that lasts, written and read; what a mod's access transformer opens of them is asked by reflection. */
final class EffectProbe {
    private EffectProbe() {}

    private static String cures(MobEffectInstance one) {
        TreeSet<String> names = new TreeSet<>();
        for (EffectCure cure : one.getCures()) names.add(cure.name());
        return names.toString();
    }

    static void run() {
        for (String name : List.of("speed", "slowness", "instant_health", "instant_damage", "nausea", "poison", "saturation", "bad_omen", "wither", "infested", "luck")) {
            Holder<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.withDefaultNamespace(name)).orElseThrow();
            p("effect " + name, () -> effect.value().getCategory() + " " + effect.value().getCategory().getTooltipFormatting().getName() + " " + effect.value().isBeneficial() + " " + effect.value().isInstantenous() + " " + effect.value().getColor() + " "
                    + effect.value().getDescriptionId() + " " + effect.value().getDisplayName().getString() + " " + cures(new MobEffectInstance(effect)) + " " + effect.getKey() + " " + BuiltInRegistries.MOB_EFFECT.getKey(effect.value()));
        }
        p("effects named", () -> {
            StringBuilder b = new StringBuilder();
            List<Holder<MobEffect>> all = List.of(MobEffects.MOVEMENT_SPEED, MobEffects.MOVEMENT_SLOWDOWN, MobEffects.DIG_SPEED, MobEffects.DIG_SLOWDOWN, MobEffects.DAMAGE_BOOST, MobEffects.HEAL, MobEffects.HARM, MobEffects.JUMP, MobEffects.CONFUSION,
                    MobEffects.REGENERATION, MobEffects.DAMAGE_RESISTANCE, MobEffects.FIRE_RESISTANCE, MobEffects.WATER_BREATHING, MobEffects.INVISIBILITY, MobEffects.BLINDNESS, MobEffects.NIGHT_VISION, MobEffects.HUNGER, MobEffects.WEAKNESS,
                    MobEffects.POISON, MobEffects.WITHER, MobEffects.HEALTH_BOOST, MobEffects.ABSORPTION, MobEffects.SATURATION, MobEffects.GLOWING, MobEffects.LEVITATION, MobEffects.LUCK, MobEffects.UNLUCK, MobEffects.SLOW_FALLING,
                    MobEffects.CONDUIT_POWER, MobEffects.DOLPHINS_GRACE, MobEffects.BAD_OMEN, MobEffects.HERO_OF_THE_VILLAGE, MobEffects.DARKNESS, MobEffects.TRIAL_OMEN, MobEffects.RAID_OMEN, MobEffects.WIND_CHARGED, MobEffects.WEAVING, MobEffects.OOZING,
                    MobEffects.INFESTED);
            for (Holder<MobEffect> one : all) b.append(one.getRegisteredName()).append(' ');
            return b;
        });
        MobEffectInstance[] some = {new MobEffectInstance(MobEffects.POISON), new MobEffectInstance(MobEffects.POISON, 40), new MobEffectInstance(MobEffects.POISON, 40, 3), new MobEffectInstance(MobEffects.POISON, -1, 300),
            new MobEffectInstance(MobEffects.HEAL, 1, -4), new MobEffectInstance(MobEffects.LUCK, 1200, 0, true, false), new MobEffectInstance(MobEffects.LUCK, 1200, 1, true, false, true), new MobEffectInstance(MobEffects.LUCK, 1200, 1, false, true, false),
            new MobEffectInstance(MobEffects.POISON, 40, 3, false, true, true, new MobEffectInstance(MobEffects.POISON, 90, 1))};
        DynamicOps<Tag> tags = GameProbe.registries().createSerializationContext(NbtOps.INSTANCE);
        DynamicOps<JsonElement> json = GameProbe.registries().createSerializationContext(JsonOps.INSTANCE);
        for (int i = 0; i < some.length; i++) {
            MobEffectInstance one = some[i];
            p("lasting " + i, () -> one + " " + one.getDuration() + " " + one.getAmplifier() + " " + one.isAmbient() + " " + one.isVisible() + " " + one.showIcon() + " " + one.isInfiniteDuration() + " " + one.getDescriptionId() + " " + one.is(MobEffects.POISON)
                    + " " + (one.hashCode() == ((((one.getEffect().hashCode() * 31 + one.getDuration()) * 31 + one.getAmplifier()) * 31 + (one.isAmbient() ? 1 : 0)) * 31 + (one.isVisible() ? 1 : 0)) * 31 + (one.showIcon() ? 1 : 0)));
            p("lasting " + i + " like", () -> {
                StringBuilder b = new StringBuilder();
                for (MobEffectInstance other : some) b.append(one.equals(other)).append(' ');
                return b;
            });
            // The cures are a set's, in no order that lasts: not said.
            p("lasting " + i + " read", () -> {
                Tag tag = MobEffectInstance.CODEC.encodeStart(tags, one).getOrThrow();
                MobEffectInstance back = MobEffectInstance.CODEC.parse(tags, tag).getOrThrow();
                net.minecraft.nbt.CompoundTag shown = ((net.minecraft.nbt.CompoundTag) tag).copy();
                shown.remove("neoforge:cures");
                if (shown.get("hidden_effect") instanceof net.minecraft.nbt.CompoundTag hidden) hidden.remove("neoforge:cures");
                return shown + " " + ((net.minecraft.nbt.ListTag) ((net.minecraft.nbt.CompoundTag) tag).get("neoforge:cures")).size() + " " + back.equals(one) + " " + cures(back);
            });
        }
        for (String text : List.of("{'id':'minecraft:speed'}", "{'id':'speed','amplifier':-1,'duration':5}", "{'id':'probe:none'}", "{}", "{'id':'minecraft:speed','amplifier':300}", "{'id':'minecraft:speed','show_particles':false}",
                "{'id':'minecraft:speed','neoforge:cures':['milk','probe']}", "{'id':'minecraft:speed','neoforge:cures':[]}", "{'id':'minecraft:speed','hidden_effect':{'duration':9,'amplifier':2}}")) {
            p("effect read " + text, () -> MobEffectInstance.CODEC.parse(json, com.google.gson.JsonParser.parseString(text.replace('\'', '"'))).map(one -> one + " " + one.isVisible() + one.showIcon() + " " + cures(one)));
        }
        p("effect in json", () -> {
            JsonElement written = MobEffectInstance.CODEC.encodeStart(json, some[2]).getOrThrow();
            written.getAsJsonObject().remove("neoforge:cures");
            return written;
        });
        opened();
        p("cures", () -> EffectCures.MILK + " " + EffectCures.HONEY.name() + " " + (EffectCure.get("milk") == EffectCures.MILK) + " " + new TreeSet<>(EffectCures.DEFAULT_CURES.stream().map(EffectCure::name).toList()) + " " + EffectCure.get("probe:mine") + " "
                + EffectCure.getAllCures().contains(EffectCure.get("probe:mine")));
        potions(tags);
    }

    /** What Mekanism's access transformer opens: a tick less of one, one that takes another's details, the one it hides. */
    private static void opened() {
        p("ticked down", () -> MatcherProbe.asked(() -> {
            Method down = MobEffectInstance.class.getDeclaredMethod("tickDownDuration"), from = MobEffectInstance.class.getDeclaredMethod("setDetailsFrom", MobEffectInstance.class);
            Field hidden = MobEffectInstance.class.getDeclaredField("hiddenEffect");
            down.setAccessible(true);
            from.setAccessible(true);
            hidden.setAccessible(true);
            StringBuilder b = new StringBuilder();
            MobEffectInstance under = new MobEffectInstance(MobEffects.POISON, 90, 1), one = new MobEffectInstance(MobEffects.POISON, 3, 3, true, false, true, under);
            for (int i = 0; i < 6; i++) b.append(down.invoke(one)).append('/').append(one.getDuration()).append('/').append(under.getDuration()).append(' ');
            b.append(hidden.get(one) == under).append(' ');
            from.invoke(one, under);
            b.append(one).append(' ').append(one.isAmbient()).append(one.isVisible()).append(hidden.get(one) == under).append(' ');
            hidden.set(one, null);
            MobEffectInstance forever = new MobEffectInstance(MobEffects.POISON, -1);
            return b.append(down.invoke(forever)).append(forever);
        }));
    }

    private static void potions(DynamicOps<Tag> tags) {
        for (String name : List.of("water", "awkward", "healing", "strong_healing", "turtle_master", "strong_turtle_master", "long_swiftness", "infested")) {
            Holder<Potion> potion = BuiltInRegistries.POTION.getHolder(ResourceLocation.withDefaultNamespace(name)).orElseThrow();
            p("potion " + name, () -> potion.value().getEffects() + " " + potion.value().hasInstantEffects() + " " + potion.getRegisteredName() + " " + BuiltInRegistries.POTION.getKey(potion.value()));
            p("potion contents " + name, () -> {
                PotionContents c = new PotionContents(potion);
                return list(c.getAllEffects()) + " " + c.is(potion) + " " + c.hasEffects() + " " + PotionContents.CODEC.encodeStart(tags, c);
            });
        }
        Holder<Potion> swift = BuiltInRegistries.POTION.getHolder(ResourceLocation.withDefaultNamespace("swiftness")).orElseThrow();
        PotionContents mixed = new PotionContents(Optional.of(swift), Optional.of(0x123456), List.of(new MobEffectInstance(MobEffects.POISON, 40, 1))), alone = new PotionContents(Optional.empty(), Optional.empty(), List.of(new MobEffectInstance(MobEffects.LUCK, 7)));
        p("potion mixed", () -> list(mixed.getAllEffects()) + " " + mixed.is(swift) + " " + mixed.hasEffects() + " " + list(alone.getAllEffects()) + " " + PotionContents.EMPTY.hasEffects() + " " + PotionContents.EMPTY + " " + PotionContents.CODEC.encodeStart(tags, PotionContents.EMPTY));
        DynamicOps<JsonElement> json = GameProbe.registries().createSerializationContext(JsonOps.INSTANCE);
        for (String text : List.of("'minecraft:swiftness'", "{'potion':'swiftness'}", "{'potion':'probe:none'}", "'probe:none'", "{'custom_color':5}", "{'custom_effects':[{'id':'minecraft:luck','duration':3}]}")) {
            p("potion read " + text, () -> PotionContents.CODEC.parse(json, com.google.gson.JsonParser.parseString(text.replace('\'', '"'))).map(c -> c.potion().map(Holder::getRegisteredName) + " " + c.customColor() + " " + list(c.getAllEffects())));
        }
        p("potion of a stack", () -> {
            ItemStack bottle = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace("potion")));
            bottle.set(DataComponents.POTION_CONTENTS, new PotionContents(swift));
            ItemStack back = ItemStack.parseOptional(GameProbe.registries(), (net.minecraft.nbt.CompoundTag) bottle.save(GameProbe.registries()));
            return bottle.save(GameProbe.registries()) + " " + ItemStack.isSameItemSameComponents(back, bottle) + " " + list(back.get(DataComponents.POTION_CONTENTS).getAllEffects());
        });
    }

    private static String list(Iterable<MobEffectInstance> all) {
        StringBuilder b = new StringBuilder("[");
        for (MobEffectInstance one : all) b.append(one).append("; ");
        return b.append(']').toString();
    }
}
