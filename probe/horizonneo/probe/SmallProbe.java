package horizonneo.probe;

import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringUtil;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/** Small things of the game's that mods ask for: what a buffer gives back, potions' colours and texts, changes of attributes told, bars, what each kind of loot is told. In a server only. */
final class SmallProbe {
    private SmallProbe() {}

    private static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    /** What is read of what was written, then whether something is left. */
    private static void buffer(String name, Consumer<FriendlyByteBuf> writes, Function<FriendlyByteBuf, Object> reads) {
        p("buffer " + name, () -> {
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            writes.accept(buffer);
            Object read = reads.apply(buffer);
            return read + (buffer.isReadable() ? " and more" : "");
        });
    }

    private static void buffers() {
        buffer("numbers", b -> b.writeInt(-5).writeLong(1L << 40).writeFloat(1.5F).writeShort(70000).writeByte(300).writeChar('z'),
                b -> b.readInt() + " " + b.readLong() + " " + b.readFloat() + " " + b.readShort() + " " + b.readByte() + " " + b.readChar());
        buffer("unsigned", b -> b.writeInt(-1).writeShort(-2).writeByte(-3), b -> b.readUnsignedInt() + " " + b.readUnsignedShort() + " " + b.readUnsignedByte());
        buffer("left", b -> b.writeInt(1).writeInt(2), FriendlyByteBuf::readInt);
        buffer("text", b -> b.writeUtf("a\u00e9\u20ac").writeUtf(""), b -> b.readUtf() + "|" + b.readUtf());
        buffer("text too long", b -> b.writeUtf("abcdef", 5), FriendlyByteBuf::readUtf);
        buffer("text read too long", b -> b.writeUtf("abcdef"), b -> b.readUtf(5));
        buffer("text by default too long", b -> b.writeUtf("x".repeat(32768)), FriendlyByteBuf::readUtf);
        buffer("ids", b -> b.writeResourceLocation(ResourceLocation.parse("a:b")).writeUtf("c:d").writeResourceLocation(ResourceLocation.parse("e")), b -> b.readUtf() + " " + b.readResourceLocation() + " " + b.readResourceLocation());
        buffer("optional", b -> {
            b.writeOptional(Optional.of(3), (to, n) -> to.writeVarInt(n));
            b.writeOptional(Optional.<Integer>empty(), (to, n) -> to.writeVarInt(n));
        }, b -> b.readOptional(FriendlyByteBuf::readVarInt) + " " + b.readOptional(FriendlyByteBuf::readVarInt));
        buffer("arrays", b -> b.writeVarIntArray(new int[] {1, -2, 300}).writeLongArray(new long[] {4, 5}).writeByteArray(new byte[] {6, 7, 8}),
                b -> java.util.Arrays.toString(b.readVarIntArray()) + java.util.Arrays.toString(b.readLongArray()) + java.util.Arrays.toString(b.readByteArray()));
        buffer("array by hand", b -> b.writeVarIntArray(new int[] {9, 10}), b -> b.readVarInt() + " " + b.readVarInt() + " " + b.readVarInt());
        buffer("array too long", b -> b.writeVarIntArray(new int[] {1, 2, 3}), b -> java.util.Arrays.toString(b.readVarIntArray(2)));
        buffer("bytes too long", b -> b.writeByteArray(new byte[] {1, 2, 3}), b -> java.util.Arrays.toString(b.readByteArray(2)));
        buffer("map", b -> b.writeMap(new java.util.TreeMap<>(Map.of("a", 1, "b", 2)), FriendlyByteBuf::writeUtf, (to, n) -> to.writeVarInt(n)), b -> new java.util.TreeMap<>(b.readMap(FriendlyByteBuf::readUtf, FriendlyByteBuf::readVarInt)));
        buffer("limited", b -> b.writeCollection(List.of(1, 2, 3), (to, n) -> to.writeVarInt(n)), b -> b.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, 2), FriendlyByteBuf::readVarInt));
        buffer("places", b -> b.writeChunkPos(new ChunkPos(-3, 7)).writeSectionPos(SectionPos.of(1, -2, 3)).writeBlockPos(new BlockPos(4, -5, 6)), b -> b.readChunkPos() + " " + b.readSectionPos().toShortString() + " " + b.readBlockPos());
        buffer("vectors", b -> {
            b.writeVec3(new Vec3(1.5, -2, 3));
            b.writeVector3f(new org.joml.Vector3f(1, 2, 3));
            b.writeQuaternion(new org.joml.Quaternionf(1, 2, 3, 4));
        }, b -> {
            Vec3 at = b.readVec3();
            org.joml.Vector3f v = b.readVector3f();
            org.joml.Quaternionf q = b.readQuaternion();
            return at + " " + v.x() + " " + v.y() + " " + v.z() + " " + q.x() + " " + q.y() + " " + q.z() + " " + q.w();
        });
        buffer("bits", b -> {
            BitSet bits = new BitSet();
            bits.set(3);
            bits.set(70);
            b.writeBitSet(bits);
        }, FriendlyByteBuf::readBitSet);
        buffer("nbt", b -> b.writeNbt(net.minecraft.nbt.IntTag.valueOf(5)), b -> b.readNbt());
        buffer("no nbt", b -> b.writeNbt(null), b -> b.readNbt());
        buffer("ints", b -> b.writeIntIdList(new it.unimi.dsi.fastutil.ints.IntArrayList(new int[] {5, 6})), FriendlyByteBuf::readIntIdList);
        buffer("by its number", b -> b.writeById(String::length, "abc"), b -> b.readById(n -> "n" + n));
    }

    @SuppressWarnings("unchecked")
    private static Holder<Potion> named(java.lang.reflect.Field f) {
        try {
            return (Holder<Potion>) f.get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void potions() {
        List<PotionContents> all = new ArrayList<>();
        for (java.lang.reflect.Field f : Potions.class.getFields()) all.add(new PotionContents(named(f)));
        all.add(PotionContents.EMPTY);
        all.add(new PotionContents(Optional.empty(), Optional.of(0x123456), List.of()));
        all.add(new PotionContents(Optional.of(Potions.SWIFTNESS), Optional.empty(), List.of(new MobEffectInstance(MobEffects.POISON, 100, 2), new MobEffectInstance(MobEffects.REGENERATION, -1), new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false), new MobEffectInstance(MobEffects.LUCK, 20))));
        all.add(new PotionContents(Optional.empty(), Optional.empty(), List.of(new MobEffectInstance(MobEffects.POISON, 100, 2, false, false))));
        for (PotionContents one : all) {
            p("potion " + one.potion().map(Holder::getRegisteredName).orElse("-") + " " + one.customEffects().size() + one.customColor(), () -> {
                List<Object> lines = new ArrayList<>();
                one.addPotionTooltip(lines::add, 0.125F, 20.0F);
                one.forEachEffect(lines::add);
                return one.getColor() + " " + PotionContents.getColorOptional(one.getAllEffects()) + " " + lines;
            });
        }
        p("potion of an item", () -> PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.POISON).get(net.minecraft.core.component.DataComponents.POTION_CONTENTS).equals(new PotionContents(Potions.POISON)));
        p("potion changed", () -> new PotionContents(Potions.POISON).withPotion(Potions.LUCK).is(Potions.LUCK) + " " + new PotionContents(Potions.POISON).withEffectAdded(new MobEffectInstance(MobEffects.LUCK, 5)).customEffects());
        for (int ticks : new int[] {0, 19, 20, 59 * 20, 60 * 20, 3599 * 20, 3600 * 20, 360000 * 20, -40}) {
            p("duration " + ticks, () -> StringUtil.formatTickDuration(ticks, 20.0F) + " " + StringUtil.formatTickDuration(ticks, 7.0F) + " " + MobEffectUtil.formatDuration(new MobEffectInstance(MobEffects.LUCK, ticks), 0.5F, 20.0F));
        }
        p("duration endless", () -> MobEffectUtil.formatDuration(new MobEffectInstance(MobEffects.LUCK, -1), 0.5F, 20.0F));
    }

    @SuppressWarnings("unchecked")
    private static void attributes() {
        List<Holder<Attribute>> all = new ArrayList<>(List.of(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED, net.neoforged.neoforge.common.NeoForgeMod.NAMETAG_DISTANCE, net.neoforged.neoforge.common.NeoForgeMod.CREATIVE_FLIGHT));
        for (java.lang.reflect.Field f : net.minecraft.world.entity.ai.attributes.Attributes.class.getFields()) {
            try {
                all.add((Holder<Attribute>) f.get(null));
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        for (String name : new String[] {"attribute", "mob_effect", "potion", "particle_type", "recipe_type"}) {
            p("the whole of " + name, () -> {
                net.minecraft.core.Registry<Object> registry = (net.minecraft.core.Registry<Object>) (Object) net.minecraft.core.registries.BuiltInRegistries.REGISTRY.get(ResourceLocation.withDefaultNamespace(name));
                // But what a probe registered there itself.
                List<ResourceLocation> ids = new ArrayList<>(), held = new ArrayList<>();
                for (Object one : registry) ids.add(registry.getKey(one));
                registry.holders().forEach(one -> held.add(one.key().location()));
                int probes = registry.size();
                ids.removeIf(id -> id.getNamespace().equals("horizonprobe"));
                held.removeIf(id -> id.getNamespace().equals("horizonprobe"));
                probes -= ids.size();
                StringBuilder b = new StringBuilder().append(ids).append(' ').append(held.equals(ids)).append(' ').append(registry.stream().count() - probes).append(' ').append(registry.keySet().size() - probes).append(' ').append(registry.entrySet().size() - probes);
                return b;
            });
        }
        for (Holder<Attribute> one : all) {
            for (AttributeModifier.Operation how : AttributeModifier.Operation.values()) {
                p("attribute told " + one.getRegisteredName() + " " + how, () -> {
                    StringBuilder b = new StringBuilder();
                    for (double amount : new double[] {4, 0.15, -0.6, -1.23456, 0, 1234.5}) {
                        AttributeModifier change = new AttributeModifier(ResourceLocation.parse("a:b"), amount, how);
                        b.append(one.value().toComponent(change, TooltipFlag.NORMAL)).append(' ').append(one.value().toComponent(change, TooltipFlag.ADVANCED)).append(' ');
                    }
                    return b.append(one.value().getBaseId());
                });
            }
        }
    }

    private static void bars() {
        for (BossEvent.BossBarColor one : BossEvent.BossBarColor.values()) p("bar's colour " + one, () -> one.getName() + " " + one.getFormatting().getName() + " " + BossEvent.BossBarColor.byName(one.getName()));
        for (BossEvent.BossBarOverlay one : BossEvent.BossBarOverlay.values()) p("bar's look " + one, () -> one.getName() + " " + BossEvent.BossBarOverlay.byName(one.getName()));
        p("no such bar", () -> BossEvent.BossBarColor.byName("beige") + " " + BossEvent.BossBarOverlay.byName("round"));
        for (String name : new String[] {"red", "RED", "Dark Blue", "dark_blue", "darkblue", "", "none", "reset"}) p("format named " + name, () -> ChatFormatting.getByName(name) == null ? "none" : ChatFormatting.getByName(name).getName());
    }

    private static String names(java.util.Set<LootContextParam<?>> of) {
        TreeSet<String> names = new TreeSet<>();
        for (LootContextParam<?> one : of) names.add(one.getName().toString());
        return names.toString();
    }

    private static void loot(ServerLevel level) {
        for (java.lang.reflect.Field f : LootContextParamSets.class.getFields()) {
            if (!LootContextParamSet.class.isAssignableFrom(f.getType())) continue;
            p("loot told " + f.getName(), () -> {
                try {
                    LootContextParamSet set = (LootContextParamSet) f.get(null);
                    // Its text names them in the order of their identities, another each time.
                    return names(set.getRequired()) + names(set.getAllowed()) + set.toString().length() + set.isAllowed(LootContextParams.TOOL);
                } catch (IllegalAccessException e) {
                    return e;
                }
            });
        }
        p("loot's kinds", () -> LootContextParamSet.builder().required(LootContextParams.ORIGIN).optional(LootContextParams.TOOL).build());
        p("loot's kinds twice", () -> LootContextParamSet.builder().required(LootContextParams.ORIGIN).optional(LootContextParams.ORIGIN).build());
        p("loot's kinds twice, the other way", () -> LootContextParamSet.builder().optional(LootContextParams.ORIGIN).required(LootContextParams.ORIGIN).build());
        // Its text names them in the order of their identities, another each time.
        p("loot not told", () -> {
            try {
                return new LootParams.Builder(level).create(LootContextParamSets.GIFT);
            } catch (IllegalArgumentException e) {
                return e.getMessage().length();
            }
        });
        p("loot asked", () -> new LootParams.Builder(level).getParameter(LootContextParams.ORIGIN));
        p("loot told more", () -> {
            LootParams told = new LootParams.Builder(level).withParameter(LootContextParams.TOOL, ItemStack.EMPTY).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).withOptionalParameter(LootContextParams.THIS_ENTITY, null).withLuck(2).create(LootContextParamSets.CHEST);
            return told.getLuck() + " " + told.hasParam(LootContextParams.TOOL) + told.hasParam(LootContextParams.THIS_ENTITY) + told.getParamOrNull(LootContextParams.THIS_ENTITY) + told.getOptionalParameter(LootContextParams.BLOCK_STATE) + told.getParameter(LootContextParams.ORIGIN);
        });
        p("loot of nothing", () -> LootTable.EMPTY.getLootTableId() + " " + LootTable.EMPTY.getRandomItems(new LootParams.Builder(level).create(LootContextParamSets.EMPTY)));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void run(ServerLevel level) {
        buffers();
        potions();
        attributes();
        bars();
        loot(level);
        for (BlockState state : new BlockState[] {PlantProbe.PLANT.get().defaultBlockState(), PlantProbe.HUNG.get().defaultBlockState()}) {
            for (Property<?> one : state.getProperties().stream().sorted(java.util.Comparator.comparing(Property::getName)).toList()) {
                p("cycle " + BuiltInRegistries.BLOCK.getKey(state.getBlock()) + " " + one.getName(), () -> {
                    StringBuilder b = new StringBuilder();
                    BlockState now = state;
                    for (int i = 0; i < 5; i++) {
                        now = (BlockState) now.cycle((Property) one);
                        b.append(now.getValue(one)).append(' ');
                    }
                    return b;
                });
            }
        }
        HolderOwner<Item> own = BuiltInRegistries.ITEM.holderOwner();
        p("written by its name", () -> Holder.direct(Items.STICK).canSerializeIn(own) + " " + BuiltInRegistries.ITEM.getHolderOrThrow(Items.STICK.builtInRegistryHolder().key()).canSerializeIn(own) + " " + own.canSerializeIn(own) + " " + own.canSerializeIn(null));
        List<Component> some = List.of(Component.literal("a"), Component.literal("b"), Component.literal("c"));
        p("a list told", () -> ComponentUtils.formatList(some, Component.literal("-")) + " " + ComponentUtils.formatList(List.<Component>of(), Component.literal("-")) + " " + ComponentUtils.formatList(some.subList(0, 1), Component.literal("-"))
                + " " + ComponentUtils.formatList(some, Optional.empty(), one -> one));
        Map<String, String> none = new HashMap<>();
        p("nothing", none::toString);
    }
}
