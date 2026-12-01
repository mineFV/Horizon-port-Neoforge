package horizonneo.probe;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * What the energy cube's chain runs, as GameProbe observes the rest (see there): Netty's codec exceptions (no server
 * needed); in a server, the registries' keys a mod names, an item's default stack, a block entity's block events and
 * capabilities' invalidation (a cache's listener), a name's defaults, lists of stacks, components set from a map,
 * GlobalPos, fluids' pickup sounds and NeoForge's fluid properties; registered names, emptying buckets, a stack's
 * slots (its item's say), and advancements' player triggers, made.
 */
final class CubeProbe {
    private CubeProbe() {}

    static void run() {
        p("netty exceptions", () -> {
            StringBuilder b = new StringBuilder();
            RuntimeException[] all = {new io.netty.handler.codec.EncoderException("enc"), new io.netty.handler.codec.DecoderException(new IllegalStateException("inner")),
                new io.netty.handler.codec.CodecException(), new io.netty.handler.codec.EncoderException("both", new IllegalArgumentException("x")),
                new io.netty.handler.codec.DecoderException((Throwable) null), new io.netty.handler.codec.CodecException((String) null)};
            for (RuntimeException e : all) {
                b.append(e).append(" | ").append(e.getMessage()).append(" | ").append(e.getCause()).append(" | ")
                        .append(e instanceof io.netty.handler.codec.CodecException).append(e instanceof io.netty.handler.codec.EncoderException).append("; ");
            }
            return b;
        });
        p("guava preconditions", () -> {
            StringBuilder b = new StringBuilder();
            com.google.common.base.Preconditions.checkState(true, "never");
            com.google.common.base.Preconditions.checkArgument(true, "never");
            for (Object message : new Object[] {"state", null, 3}) {
                try {
                    com.google.common.base.Preconditions.checkState(false, message);
                } catch (IllegalStateException e) {
                    b.append(e.getMessage()).append(' ');
                }
                try {
                    com.google.common.base.Preconditions.checkArgument(false, message);
                } catch (IllegalArgumentException e) {
                    b.append(e.getMessage()).append(' ');
                }
            }
            return b;
        });
        p("loot block entity parameter", () -> {
            net.minecraft.world.level.storage.loot.parameters.LootContextParam<?> p = net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY;
            return p + " " + p.getName() + " " + (p == net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY) + " "
                    + new net.minecraft.world.level.storage.loot.parameters.LootContextParam<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("horizonprobe", "x"));
        });
        p("maps made", () -> com.google.common.collect.HashMultimap.create().getClass().getName() + " " + new it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap().getClass().getName()
                + " " + (com.google.common.collect.HashMultimap.create() != com.google.common.collect.HashMultimap.create()));
        p("datagen", () -> net.neoforged.neoforge.data.loading.DatagenModLoader.isRunningDataGen());
        p("registry file codec", () -> net.minecraft.resources.RegistryFileCodec.create((net.minecraft.resources.ResourceKey) net.minecraft.core.registries.Registries.ITEM,
                (com.mojang.serialization.Codec) com.mojang.serialization.Codec.INT).getClass().getName());
    }

    static void server() {
        p("registries keys", () -> List.of(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                net.minecraft.core.registries.Registries.FEATURE, net.minecraft.core.registries.Registries.GAME_EVENT, net.minecraft.core.registries.Registries.HEIGHT_PROVIDER_TYPE,
                net.minecraft.core.registries.Registries.INT_PROVIDER_TYPE, net.minecraft.core.registries.Registries.ITEM_SUB_PREDICATE_TYPE,
                net.minecraft.core.registries.Registries.LOOT_FUNCTION_TYPE, net.minecraft.core.registries.Registries.PARTICLE_TYPE,
                net.minecraft.core.registries.Registries.PLACEMENT_MODIFIER_TYPE, net.minecraft.core.registries.Registries.RECIPE_SERIALIZER,
                net.minecraft.core.registries.Registries.TRIGGER_TYPE, net.minecraft.core.registries.Registries.DIMENSION) + " " + net.minecraft.world.level.Level.OVERWORLD
                + " " + net.minecraft.world.level.Level.NETHER + " " + net.minecraft.world.level.Level.END);
        p("item default instance", () -> {
            ItemStack d = Items.DIAMOND.getDefaultInstance(), e = Items.DIAMOND.getDefaultInstance();
            ItemStack s = ComponentProbe.STACK16.get().getDefaultInstance();
            return d + " " + d.getCount() + " " + d.getComponentsPatch() + " " + (d == e) + " " + ItemStack.matches(d, e) + " " + s + " " + s.getMaxStackSize()
                    + " " + ItemStack.matches(s, new ItemStack(ComponentProbe.STACK16.get()));
        });
        p("block entity events", () -> {
            BlockItemProbe.Saved saved = new BlockItemProbe.Saved(new BlockPos(5, 6, 7), BlockItemProbe.WITH.get().defaultBlockState());
            saved.onLoad();
            saved.requestModelDataUpdate();
            saved.invalidateCapabilities();
            return saved.triggerEvent(0, 0) + " " + saved.triggerEvent(1, 2) + " " + saved.triggerEvent(-1, 5);
        });
        p("capabilities invalidated", () -> {
            net.minecraft.server.level.ServerLevel level = GameProbe.level();
            BlockPos at = new BlockPos(30001, 70, -30001), other = new BlockPos(30001, 71, -30001), inChunk = new BlockPos(30002, 3, -30002);
            int[] heard = new int[3];
            boolean[] valid = {true};
            net.neoforged.neoforge.capabilities.BlockCapabilityCache.create(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, level, at, null,
                    () -> valid[0], () -> heard[0]++);
            net.neoforged.neoforge.capabilities.BlockCapabilityCache.create(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, level, inChunk,
                    net.minecraft.core.Direction.UP, () -> true, () -> heard[1]++);
            level.registerCapabilityListener(other, () -> {
                heard[2]++;
                return heard[2] < 2;
            });
            StringBuilder b = new StringBuilder();
            level.invalidateCapabilities(at);
            b.append(java.util.Arrays.toString(heard)).append(' ');
            BlockItemProbe.Saved saved = new BlockItemProbe.Saved(at, BlockItemProbe.WITH.get().defaultBlockState());
            saved.invalidateCapabilities();
            b.append(java.util.Arrays.toString(heard)).append(' ');
            saved.setLevel(level);
            saved.invalidateCapabilities();
            b.append(java.util.Arrays.toString(heard)).append(' ');
            level.invalidateCapabilities(other);
            level.invalidateCapabilities(other);
            level.invalidateCapabilities(other);
            b.append(java.util.Arrays.toString(heard)).append(' ');
            level.invalidateCapabilities(new net.minecraft.world.level.ChunkPos(at));
            b.append(java.util.Arrays.toString(heard)).append(' ');
            valid[0] = false;
            level.invalidateCapabilities(at);
            valid[0] = true;
            level.invalidateCapabilities(at);
            b.append(java.util.Arrays.toString(heard));
            return b;
        });
        p("nameable", () -> {
            net.minecraft.network.chat.Component name = net.minecraft.network.chat.Component.literal("plain"), custom = net.minecraft.network.chat.Component.literal("given");
            net.minecraft.world.Nameable plain = () -> name;
            net.minecraft.world.Nameable named = new net.minecraft.world.Nameable() {
                @Override
                public net.minecraft.network.chat.Component getName() {
                    return name;
                }

                @Override
                public net.minecraft.network.chat.Component getCustomName() {
                    return custom;
                }
            };
            return plain.hasCustomName() + " " + plain.getCustomName() + " " + (plain.getDisplayName() == name) + " " + named.hasCustomName() + " " + (named.getDisplayName() == name);
        });
        p("stack lists", () -> {
            ItemStack a = new ItemStack(Items.DIAMOND, 3), b = new ItemStack(Items.STONE), c = new ItemStack(Items.DIAMOND, 2);
            b.set(DataComponents.DAMAGE, 4);
            List<ItemStack> one = List.of(a, b), same = List.of(a.copy(), b.copy()), other = List.of(c, b), shorter = List.of(a);
            int fold = 0;
            for (ItemStack s : one) fold = fold * 31 + ItemStack.hashItemAndComponents(s);
            return ItemStack.listMatches(one, same) + " " + ItemStack.listMatches(one, other) + " " + ItemStack.listMatches(one, shorter) + " " + ItemStack.listMatches(List.of(), List.of())
                    + " " + (ItemStack.hashStackList(one) == fold) + " " + (ItemStack.hashStackList(one) == ItemStack.hashStackList(same)) + " " + ItemStack.hashStackList(List.of())
                    + " " + ItemStack.listMatches(List.of(ItemStack.EMPTY), List.of(new ItemStack(Items.AIR)));
        });
        p("stack components from a map", () -> {
            ItemStack s = new ItemStack(Items.DIAMOND);
            s.applyComponents(net.minecraft.core.component.DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, 16).set(DataComponents.DAMAGE, 3)
                    .set(DataComponents.REPAIR_COST, 0).build());
            return s.getComponentsPatch() + " " + s.getMaxStackSize() + " " + s.get(DataComponents.DAMAGE) + " " + s.get(DataComponents.REPAIR_COST);
        });
        p("global pos", () -> {
            net.minecraft.core.GlobalPos g = net.minecraft.core.GlobalPos.of(net.minecraft.world.level.Level.OVERWORLD, new BlockPos(1, -2, 3));
            net.minecraft.core.GlobalPos h = new net.minecraft.core.GlobalPos(net.minecraft.world.level.Level.OVERWORLD, new BlockPos(1, -2, 3));
            net.minecraft.core.GlobalPos n = net.minecraft.core.GlobalPos.of(net.minecraft.world.level.Level.NETHER, new BlockPos(1, -2, 3));
            return g + " | " + g.equals(h) + " " + (g == h) + " " + (g.hashCode() == h.hashCode()) + " " + g.equals(n) + " " + (g.dimension() == net.minecraft.world.level.Level.OVERWORLD)
                    + " " + g.pos() + " " + g.getClass().getName();
        });
        p("fluid pickup sounds", () -> {
            StringBuilder b = new StringBuilder();
            for (net.minecraft.world.level.material.Fluid f : List.of(net.minecraft.world.level.material.Fluids.EMPTY, net.minecraft.world.level.material.Fluids.WATER,
                    net.minecraft.world.level.material.Fluids.FLOWING_WATER, net.minecraft.world.level.material.Fluids.LAVA, net.minecraft.world.level.material.Fluids.FLOWING_LAVA)) {
                java.util.Optional<net.minecraft.sounds.SoundEvent> s = f.getPickupSound();
                b.append(s.map(net.minecraft.sounds.SoundEvent::getLocation)).append(' ').append(s.map(e -> e == net.minecraft.sounds.SoundEvents.BUCKET_FILL || e == net.minecraft.sounds.SoundEvents.BUCKET_FILL_LAVA))
                        .append("; ");
            }
            return b;
        });
        p("flowing fluid properties", () -> {
            net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties p = new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(() -> null, () -> null, () -> null);
            return (p.bucket(() -> null) == p) + " " + (p.block(() -> null) == p) + " " + (p.slopeFindDistance(2) == p) + " " + (p.levelDecreasePerBlock(2) == p) + " "
                    + (p.explosionResistance(100F) == p) + " " + (p.tickRate(10) == p) + " " + p.getClass().getName();
        });
        p("registered names", () -> net.minecraft.Util.getRegisteredName(net.minecraft.core.registries.BuiltInRegistries.BLOCK, BlockItemProbe.WITH.get())
                + " " + net.minecraft.Util.getRegisteredName(net.minecraft.core.registries.BuiltInRegistries.ITEM, Items.DIAMOND) + " "
                + net.minecraft.Util.getRegisteredName(net.minecraft.core.registries.BuiltInRegistries.ITEM, ComponentProbe.PLAIN.get()) + " "
                + net.minecraft.Util.getRegisteredName(net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE, DataComponents.DAMAGE) + " "
                + net.minecraft.Util.getRegisteredName(net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE,
                        net.minecraft.core.component.DataComponentType.<Integer>builder().persistent(com.mojang.serialization.Codec.INT).build()));
        p("buckets emptied", () -> {
            ComponentProbe.EMPTIED.clear();
            BlockPos at = new BlockPos(1, -2, 3);
            net.minecraft.world.item.BucketItem bucket = ComponentProbe.WATCHED_BUCKET.get();
            StringBuilder b = new StringBuilder();
            b.append(bucket.emptyContents(null, null, at, null)).append(' ');
            bucket.checkExtraContent(null, null, ItemStack.EMPTY, at);
            net.minecraft.world.item.DispensibleContainerItem d = (net.minecraft.world.item.DispensibleContainerItem) ComponentProbe.DISPENSIBLE.get();
            b.append(d.emptyContents(null, null, at, null, new ItemStack(Items.DIAMOND))).append(' ');
            d.checkExtraContent(null, null, ItemStack.EMPTY, at);
            return b.append(ComponentProbe.EMPTIED);
        });
        p("stack slots", () -> {
            ItemStack hat = new ItemStack(ComponentProbe.HAT.get());
            return hat.canEquip(net.minecraft.world.entity.EquipmentSlot.HEAD, null) + " " + hat.canEquip(net.minecraft.world.entity.EquipmentSlot.FEET, null);
        });
        p("stack slots of a plain item", () -> new ItemStack(Items.DIAMOND).canEquip(net.minecraft.world.entity.EquipmentSlot.HEAD, null));
        p("player trigger", () -> {
            net.minecraft.advancements.critereon.PlayerTrigger t = new net.minecraft.advancements.critereon.PlayerTrigger();
            return t.getClass().getName() + " " + t.getClass().getSuperclass().getName() + " " + (t instanceof net.minecraft.advancements.CriterionTrigger)
                    + " " + (new net.minecraft.advancements.critereon.PlayerTrigger() == t);
        });
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
