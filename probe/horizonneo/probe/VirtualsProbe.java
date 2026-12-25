package horizonneo.probe;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.FakePlayer;

/** What a mod asks of the game's own objects here and there, one member at a time: the ones the translation once found on no stand-in (essais' tools/virtuals.py). */
final class VirtualsProbe {
    private VirtualsProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    private static String bits(Vec3 v) {
        return Double.doubleToLongBits(v.x) + " " + Double.doubleToLongBits(v.y) + " " + Double.doubleToLongBits(v.z);
    }

    /** In a server alone: a player of no one's; the tags given (TagProbe). */
    static void run() {
        for (Direction d : Direction.values()) {
            p("rotation " + d, () -> Float.floatToRawIntBits(d.getRotation().x) + " " + Float.floatToRawIntBits(d.getRotation().y) + " " + Float.floatToRawIntBits(d.getRotation().z) + " " + Float.floatToRawIntBits(d.getRotation().w));
        }
        for (String id : new String[] {"oak_stairs", "chest", "comparator", "repeater", "snow"}) {
            p("occludes " + id, () -> BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(id)).defaultBlockState().canOcclude());
        }
        for (Rarity r : Rarity.values()) p("rarity " + r, () -> r.color() + " " + r.getStyleModifier().apply(net.minecraft.network.chat.Style.EMPTY));
        FakePlayer player = new FakePlayer(GameProbe.level(), new com.mojang.authlib.GameProfile(new java.util.UUID(5, 6), "probed"));
        p("items that shine", () -> {
            TreeSet<String> all = new TreeSet<>(), used = new TreeSet<>();
            if (GameProbe.LEVEL == null) {
                // The stand-ins know few of the game's items here: what they say of all of them, as they keep it.
                try {
                    Object[] kept = new Object[3];
                    String[] names = {"SHINES", "USED", "EATEN"};
                    for (int i = 0; i < 3; i++) {
                        java.lang.reflect.Field f = Item.class.getDeclaredField(names[i]);
                        f.setAccessible(true);
                        kept[i] = f.get(null);
                    }
                    for (Object o : (java.util.Set<?>) kept[0]) all.add(o.toString());
                    for (java.util.Map.Entry<?, ?> e : ((java.util.Map<?, ?>) kept[1]).entrySet()) used.add(e.getKey() + "=" + e.getValue());
                    for (Object o : (java.util.Set<?>) kept[2]) used.add(o + "=32");
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
                return all + " " + used;
            }
            for (ResourceLocation id : BuiltInRegistries.ITEM.keySet()) {
                if (!id.getNamespace().equals("minecraft")) continue;
                ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(id));
                if (stack.hasFoil()) all.add(id.getPath());
                if (stack.getUseDuration(player) != 0) used.add(id.getPath() + "=" + stack.getUseDuration(player));
            }
            return all + " " + used;
        });
        p("used and shining", () -> {
            StringBuilder s = new StringBuilder();
            for (String id : new String[] {"apple", "bow", "stick", "stone"}) {
                ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(id)));
                s.append(stack.getUseDuration(player)).append(' ');
            }
            ItemStack stick = new ItemStack(net.minecraft.world.item.Items.STICK);
            return s.append(stick.hasFoil()).append(ComponentProbe.PLAIN.value().getUseDuration(stick, player));
        });
        for (float yaw : new float[] {0, 30, -135.5F, 720}) {
            p("pushed " + yaw, () -> {
                StringBuilder s = new StringBuilder();
                player.setYRot(yaw);
                player.setYHeadRot(yaw / 2);
                player.setXRot(yaw / 9);
                for (Vec3 way : new Vec3[] {new Vec3(0, 0, 1), new Vec3(3, 0, 4), new Vec3(0.1, -0.2, 0.3), new Vec3(1.0E-5, 0, 0), Vec3.ZERO}) {
                    player.setDeltaMovement(0.5, 0.25, -1);
                    player.moveRelative(0.3F, way);
                    s.append(bits(player.getDeltaMovement())).append('|');
                }
                return s.append(bits(player.getUpVector(1.0F)));
            });
        }
        p("a player's odds", () -> {
            player.lerpMotion(1, 2, 3);
            StringBuilder s = new StringBuilder().append(player.getDeltaMovement()).append(player.isVisuallySwimming()).append(player.mayUseItemAt(new BlockPos(1, 2, 3), Direction.UP, ItemStack.EMPTY));
            return s;
        });
        p("distances", () -> {
            BlockPos at = new BlockPos(3, -4, 5);
            return at.distToCenterSqr(1.25, 2, -3) + " " + at.distToCenterSqr(new Vec3(1, 1, 1)) + " " + at.atY(70);
        });
        p("shapes' faces", () -> {
            StringBuilder s = new StringBuilder();
            List<VoxelShape> all = new ArrayList<>();
            all.add(Shapes.empty());
            all.add(Shapes.block());
            all.add(net.minecraft.world.level.block.Block.box(0, 0, 0, 16, 8, 16));
            all.add(net.minecraft.world.level.block.Block.box(2, 0, 3, 14, 16, 13));
            all.add(Shapes.or(net.minecraft.world.level.block.Block.box(0, 0, 0, 16, 8, 16), net.minecraft.world.level.block.Block.box(8, 8, 0, 16, 16, 16)));
            all.add(Shapes.or(net.minecraft.world.level.block.Block.box(1, 1, 1, 5, 15, 5), net.minecraft.world.level.block.Block.box(7, 0, 0, 9, 3, 16)));
            all.add(Shapes.box(-0.5, 0.1, 0.2, 1.5, 0.7, 0.9));
            all.add(net.minecraft.world.level.block.Block.box(3, 4, 5, 6, 7, 8));
            all.add(Shapes.or(net.minecraft.world.level.block.Block.box(1, 1, 1, 5, 15, 5), net.minecraft.world.level.block.Block.box(7, 2, 3, 9, 3, 14), net.minecraft.world.level.block.Block.box(8, 4, 3, 13, 9, 11)));
            for (var shape : all) for (Direction d : Direction.values()) {
                s.append(d);
                VoxelShape face = shape.getFaceShape(d);
                s.append(face.isEmpty()).append(face == shape).append(face.getClass().getSimpleName()).append(' ');
                for (Direction.Axis a : Direction.Axis.values()) s.append(face.min(a)).append("..").append(face.max(a)).append(' ');
                s.append(face.move(0, 1, 0).toAabbs()).append(net.minecraft.world.level.block.Block.isShapeFullBlock(face)).append(' ');
                try {
                    s.append(face.toAabbs()).append(' ');
                } catch (IndexOutOfBoundsException e) {
                    s.append(e).append(' ');
                }
            }
            return s;
        });
        for (String id : new String[] {"stone", "stick", "diamond", "bucket"}) {
            p("tooltip of " + id, () -> {
                StringBuilder s = new StringBuilder();
                ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(id)));
                s.append(stack.getRarity()).append(stack.getTooltipLines(Item.TooltipContext.of(GameProbe.level()), player, TooltipFlag.NORMAL)).append(stack.getTooltipLines(Item.TooltipContext.EMPTY, null, TooltipFlag.ADVANCED))
                        .append(stack.getTooltipImage()).append(' ');
                stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("named"));
                s.append(stack.getTooltipLines(Item.TooltipContext.EMPTY, player, TooltipFlag.NORMAL)).append(stack.getTooltipLines(Item.TooltipContext.EMPTY, player, TooltipFlag.ADVANCED));
                stack.remove(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
                for (Rarity r : Rarity.values()) {
                    stack.set(net.minecraft.core.component.DataComponents.RARITY, r);
                    s.append(stack.getRarity()).append(stack.getTooltipLines(Item.TooltipContext.EMPTY, player, TooltipFlag.NORMAL));
                }
                return s;
            });
        }
        p("tooltips of its own", () -> {
            ItemStack own = new ItemStack(BlockItemProbe.ITEM.get());
            List<net.minecraft.network.chat.Component> plain = new ArrayList<>();
            ComponentProbe.PLAIN.value().appendHoverText(new ItemStack(ComponentProbe.PLAIN.value()), Item.TooltipContext.EMPTY, plain, TooltipFlag.NORMAL);
            own.getItem().appendHoverText(own, Item.TooltipContext.EMPTY, plain, TooltipFlag.ADVANCED);
            return plain + " " + own.getTooltipLines(Item.TooltipContext.EMPTY, null, TooltipFlag.NORMAL) + own.getTooltipLines(Item.TooltipContext.EMPTY, null, TooltipFlag.ADVANCED.asCreative());
        });
        p("sounds of its own", () -> {
            net.minecraft.world.level.block.SoundType sound = BlockItemProbe.SOUNDING.get().defaultBlockState().getSoundType(GameProbe.level(), BlockPos.ZERO, null);
            return sound.getStepSound().getLocation() + " " + (sound == net.minecraft.world.level.block.SoundType.GLASS);
        });
        p("chunks one is told of", () -> {
            // The stand-ins have the rule alone (ChunkMap.horizonTracks).
            java.lang.reflect.Method rule = null;
            try {
                rule = Class.forName("net.minecraft.server.level.ChunkMap").getMethod("horizonTracks", int.class, int.class, int.class, int.class, int.class);
            } catch (ReflectiveOperationException e) {
                // The game's.
            }
            StringBuilder s = new StringBuilder();
            for (int view : new int[] {2, 3, 5, 8, 10, 13, 32}) for (int z = -36; z < 37; z++) {
                Object of = null;
                java.lang.reflect.Method there = null;
                if (rule == null) {
                    try {
                        Class<?> tracking = Class.forName("net.minecraft.server.level.ChunkTrackingView");
                        of = tracking.getMethod("of", net.minecraft.world.level.ChunkPos.class, int.class).invoke(null, new net.minecraft.world.level.ChunkPos(4, -9), view);
                        there = tracking.getMethod("contains", int.class, int.class);
                    } catch (ReflectiveOperationException e) {
                        throw new IllegalStateException(e);
                    }
                }
                int n = 0, first = 99;
                for (int x = -36; x < 37; x++) {
                    boolean told;
                    try {
                        told = rule != null ? (Boolean) rule.invoke(null, 4, -9, view, 4 + x, -9 + z) : (Boolean) there.invoke(of, 4 + x, -9 + z);
                    } catch (ReflectiveOperationException e) {
                        throw new IllegalStateException(e);
                    }
                    if (told) {
                        n++;
                        first = Math.min(first, x);
                    }
                }
                s.append(n).append(',').append(first).append(' ');
            }
            return s;
        });
        p("tags listed", () -> {
            TreeSet<String> names = new TreeSet<>();
            BuiltInRegistries.ITEM.getTags().forEach(t -> {
                if (t.getFirst().location().getNamespace().equals("horizonprobe")) names.add(t.getFirst().location() + "=" + t.getSecond().size());
            });
            HolderLookup.RegistryLookup<Item> stones = BuiltInRegistries.ITEM.asLookup().filterElements(i -> i == net.minecraft.world.item.Items.STONE);
            return names + " " + stones.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, ResourceLocation.parse("stone"))).map(h -> h.key().location())
                    + stones.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, ResourceLocation.parse("stick"))) + stones.key().location()
                    + BuiltInRegistries.ITEM.asLookup().listTagIds().filter(t -> t.location().getNamespace().equals("horizonprobe")).map(t -> t.location().getPath()).sorted().toList();
        });
    }

    /** Its level's, a world open (GameBlocksProbe). */
    static void world(net.minecraft.server.level.ServerLevel level) {
        FakePlayer player = new FakePlayer(level, new com.mojang.authlib.GameProfile(new java.util.UUID(5, 7), "probed too"));
        p("level description", () -> level.getDescription() + " " + level.getDescriptionKey());
        p("level kind", () -> level.dimensionType().ultraWarm() + " " + level.dimensionType().natural() + " " + level.dimensionType().bedWorks());
        p("flows", () -> Fluids.WATER.getTickDelay(level) + " " + Fluids.FLOWING_WATER.getTickDelay(level) + " " + Fluids.LAVA.getTickDelay(level) + " " + Fluids.FLOWING_LAVA.getTickDelay(level)
                + " " + Fluids.EMPTY.getTickDelay(level) + " " + Fluids.WATER.defaultFluidState().getOwnHeight() + " " + Fluids.EMPTY.defaultFluidState().getOwnHeight());
        p("particles on a server's level", () -> {
            level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, 0, 100, 0, 0, 0, 0);
            level.addAlwaysVisibleParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, true, 0, 100, 0, 0, 0, 0);
            return "nothing";
        });
        p("fluids placed", () -> {
            StringBuilder s = new StringBuilder();
            for (net.minecraft.world.level.material.Fluid f : new net.minecraft.world.level.material.Fluid[] {Fluids.WATER, Fluids.FLOWING_WATER, Fluids.LAVA, Fluids.FLOWING_LAVA, Fluids.EMPTY}) {
                BlockPos at = new BlockPos(9, 100, 9);
                net.neoforged.neoforge.fluids.FluidStack stack = f == Fluids.EMPTY ? net.neoforged.neoforge.fluids.FluidStack.EMPTY : new net.neoforged.neoforge.fluids.FluidStack(f, 1000);
                net.neoforged.neoforge.fluids.FluidType type = f.getFluidType();
                s.append(type.canBePlacedInLevel(level, at, stack)).append(type.canBePlacedInLevel(level, at, f.defaultFluidState())).append(type.getStateForPlacement(level, at, stack)).append(type.getBlockForFluidState(level, at, f.defaultFluidState()))
                        .append(type.isVaporizedOnPlacement(level, at, stack)).append(' ');
            }
            return s;
        });
        p("may they", () -> level.mayInteract(player, new BlockPos(1, 2, 3)) + " " + player.hasPermissions(0) + " " + player.hasPermissions(1));
        p("chunks there", () -> level.hasChunksAt(0, 0, 15, 15) + " " + level.hasChunksAt(new BlockPos(0, 60, 0), new BlockPos(15, 80, 15)) + " " + level.hasChunksAt(0, 400, 0, 15, 500, 15));
    }
}
