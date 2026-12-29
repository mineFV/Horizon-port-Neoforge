package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** What most mods make as they load (2026-12-29): food, bounds, places of interest, particles' options, how cracked a thing looks. In a server only. */
final class LoadingProbe {
    private LoadingProbe() {}

    static void run() {
        p("food made plainly", () -> food(new FoodProperties.Builder().build()));
        p("food made", () -> food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build()) + food(new FoodProperties.Builder().nutrition(7).saturationModifier(1.2F).fast().alwaysEdible().build()));
        FoodProperties rich = new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).effect(() -> new MobEffectInstance(MobEffects.POISON, 100, 1), 0.6F).effect(() -> new MobEffectInstance(MobEffects.HUNGER, 600), 1.0F).usingConvertsTo(Items.BOWL).build();
        p("food with effects", () -> food(rich) + " " + rich.effects().get(0).effect() + rich.effects().get(0).probability() + " " + (rich.effects().get(0).effect() == rich.effects().get(0).effect()));
        p("food's effects can't be added to", () -> rich.effects().add(null));
        p("food saved", () -> uncured(FoodProperties.DIRECT_CODEC.encodeStart(ops(), rich)) + " " + FoodProperties.DIRECT_CODEC.encodeStart(ops(), new FoodProperties.Builder().nutrition(1).build()));
        for (Tag t : List.of(food("nutrition", IntTag.valueOf(-1), "saturation", FloatTag.valueOf(1)), food("nutrition", IntTag.valueOf(3), "saturation", FloatTag.valueOf(1), "eat_seconds", FloatTag.valueOf(0)), food("nutrition", IntTag.valueOf(3)),
                food("nutrition", IntTag.valueOf(3), "saturation", FloatTag.valueOf(2.5F)))) {
            p("food read " + t, () -> FoodProperties.DIRECT_CODEC.parse(ops(), t).toString().replaceAll("effectSupplier=[^,]*", ""));
        }
        MobEffectInstance hiding = new MobEffectInstance(MobEffects.WITHER, 50, 3, true, false, true, new MobEffectInstance(MobEffects.WITHER, 900, 1));
        p("an effect like another", () -> new MobEffectInstance(hiding) + " " + hiding.equals(new MobEffectInstance(hiding)) + " " + uncured(MobEffectInstance.CODEC.encodeStart(ops(), new MobEffectInstance(hiding))) + " " + new MobEffectInstance(hiding).getCures().size());
        p("an effect by its id", () -> MobEffect.CODEC.encodeStart(ops(), MobEffects.GLOWING) + " " + MobEffect.CODEC.parse(ops(), StringTag.valueOf("minecraft:luck")).getOrThrow().unwrapKey() + " " + MobEffect.CODEC.parse(ops(), StringTag.valueOf("minecraft:nope")));

        for (MinMaxBounds.Ints b : List.of(MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.exactly(3), MinMaxBounds.Ints.between(-2, 5), MinMaxBounds.Ints.atLeast(40000), MinMaxBounds.Ints.atMost(-1), MinMaxBounds.Ints.between(4, 1))) {
            p("whole bounds " + b, () -> {
                StringBuilder all = new StringBuilder().append(b.isAny()).append(b.unwrapPoint()).append(b.minSq()).append(b.maxSq()).append(MinMaxBounds.Ints.CODEC.encodeStart(ops(), b)).append(' ');
                for (int i = -3; i < 7; i++) all.append(b.matches(i) ? '1' : '0').append(b.matchesSqr(i) ? '1' : '0');
                return all.append(b.matches(40000)).append(b.matchesSqr(1600000000L)).append(b.equals(MinMaxBounds.Ints.exactly(3)));
            });
        }
        for (MinMaxBounds.Doubles b : List.of(MinMaxBounds.Doubles.ANY, MinMaxBounds.Doubles.exactly(0.5), MinMaxBounds.Doubles.between(-1.5, 2), MinMaxBounds.Doubles.atLeast(1), MinMaxBounds.Doubles.atMost(3.25))) {
            p("bounds " + b, () -> {
                StringBuilder all = new StringBuilder().append(b.isAny()).append(b.unwrapPoint()).append(b.minSq()).append(b.maxSq()).append(MinMaxBounds.Doubles.CODEC.encodeStart(ops(), b)).append(' ');
                for (double d = -2; d < 4; d += 0.25) all.append(b.matches(d) ? '1' : '0').append(b.matchesSqr(d) ? '1' : '0');
                return all.append(b.matches(Double.NaN));
            });
        }
        CompoundTag both = new CompoundTag(), one = new CompoundTag(), wrong = new CompoundTag();
        both.putInt("min", 1);
        both.putInt("max", 9);
        one.putDouble("max", 2.5);
        wrong.putString("min", "x");
        for (Tag t : new Tag[] {both, one, wrong, IntTag.valueOf(4), DoubleTag.valueOf(1.5), StringTag.valueOf("no")}) {
            p("bounds read " + t, () -> MinMaxBounds.Ints.CODEC.parse(ops(), t) + " " + MinMaxBounds.Doubles.CODEC.parse(ops(), t));
        }

        p("a place of interest", () -> {
            PoiType bell = new PoiType(Set.of(Blocks.STONE.defaultBlockState()), 2, 6);
            return bell.matchingStates().size() + " " + bell.maxTickets() + bell.validRange() + " " + bell.is(Blocks.STONE.defaultBlockState()) + bell.is(Blocks.FURNACE.defaultBlockState()) + bell.equals(new PoiType(Set.of(Blocks.STONE.defaultBlockState()), 2, 6)) + PoiType.NONE.test(net.minecraft.core.Holder.direct(bell));
        });
        p("no configuration", () -> NoneFeatureConfiguration.CODEC.encodeStart(ops(), NoneFeatureConfiguration.INSTANCE) + " " + (NoneFeatureConfiguration.CODEC.parse(ops(), new CompoundTag()).getOrThrow() == NoneFeatureConfiguration.INSTANCE));
        for (Crackiness c : new Crackiness[] {Crackiness.GOLEM, Crackiness.WOLF_ARMOR}) {
            p("cracked " + (c == Crackiness.GOLEM), () -> {
                StringBuilder all = new StringBuilder();
                for (int i = 0; i <= 100; i++) all.append(c.byFraction(i / 100.0F).ordinal()).append(c.byDamage(i, 100).ordinal());
                return all.append(c.byDamage(new ItemStack(Items.STICK))).append(c.byFraction(0.95F)).append(c.byFraction(Float.NaN)).append(c.byDamage(1, 0));
            });
        }

        ParticleOptions[] options = {ParticleTypes.HEART, ParticleTypes.EXPLOSION, new DustParticleOptions(new org.joml.Vector3f(0.1F, 0.5F, 1), 2), new DustParticleOptions(new org.joml.Vector3f(0, 0, 0), 9), new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
            new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.STICK))};
        for (int i = 0; i < options.length; i++) {
            ParticleOptions o = options[i];
            p("particles saved " + i, () -> ParticleTypes.CODEC.encodeStart(ops(), o) + " " + o.getType().getOverrideLimiter());
            p("particles read " + i, () -> {
                ParticleOptions read = ParticleTypes.CODEC.parse(ops(), ParticleTypes.CODEC.encodeStart(ops(), o).getOrThrow()).getOrThrow();
                return read.getType() == o.getType() ? ParticleTypes.CODEC.encodeStart(ops(), read) : "another";
            });
        }
        p("bits of a block", () -> {
            BlockParticleOption bits = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.STONE.defaultBlockState());
            return bits.getState() + " " + bits.getPos() + " " + (bits.setPos(new BlockPos(1, 2, 3)) == bits) + bits.getPos();
        });
        p("bits of nothing", () -> new ItemParticleOption(ParticleTypes.ITEM, ItemStack.EMPTY));
        p("coloured", () -> {
            StringBuilder all = new StringBuilder();
            for (ColorParticleOption c : List.of(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0x80402010), ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.25F, 1, 0.999F), ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, -1))) {
                all.append(c.getRed()).append(' ').append(c.getGreen()).append(' ').append(c.getBlue()).append(' ').append(c.getAlpha()).append(';');
            }
            return all;
        });
        ListTag two = new ListTag();
        two.add(FloatTag.valueOf(1));
        two.add(FloatTag.valueOf(2));
        CompoundTag dust = new CompoundTag(), large = new CompoundTag(), nope = new CompoundTag();
        dust.putString("type", "minecraft:dust");
        dust.put("color", two);
        dust.putFloat("scale", 1);
        ListTag three = two.copy();
        three.add(FloatTag.valueOf(3));
        large.putString("type", "dust");
        large.put("color", three);
        large.putFloat("scale", 5);
        nope.putString("type", "minecraft:nope");
        for (Tag t : new Tag[] {dust, large, nope, new CompoundTag()}) p("particles refused " + t, () -> ParticleTypes.CODEC.parse(ops(), t));
    }

    /** What cures an effect is a set in no order. */
    private static String uncured(Object said) {
        return said.toString().replaceAll("\"neoforge:cures\":\\[[^\\]]*\\],?", "");
    }

    private static String food(FoodProperties f) {
        return f.nutrition() + " " + f.saturation() + " " + f.canAlwaysEat() + " " + f.eatSeconds() + " " + f.eatDurationTicks() + " " + f.usingConvertsTo() + " " + f.effects().size() + ";";
    }

    private static CompoundTag food(Object... parts) {
        CompoundTag t = new CompoundTag();
        for (int i = 0; i < parts.length; i += 2) t.put((String) parts[i], (Tag) parts[i + 1]);
        return t;
    }

    private static com.mojang.serialization.DynamicOps<Tag> ops() {
        return GameProbe.registries().createSerializationContext(NbtOps.INSTANCE);
    }
}
