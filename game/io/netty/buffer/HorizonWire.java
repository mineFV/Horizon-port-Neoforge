package io.netty.buffer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HorizonAccess;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Not Netty's: what a buffer holds (HorizonValues) as a text of 16-bit units, for one written here to be read in another game: each value with a letter for what it is, in their order. Only a game
 * with this same package reads it, so it says nothing of itself; what isn't one of the kinds the network's codecs hand over is refused, by its class.
 */
public final class HorizonWire {
    private HorizonWire() {}

    public static String write(HorizonValues values) {
        StringBuilder out = new StringBuilder();
        for (Object value : values.all()) write(out, value);
        return out.toString();
    }

    public static HorizonValues read(String text) {
        Reader in = new Reader(text);
        HorizonValues values = new HorizonValues();
        while (in.at < text.length()) values.add(in.value());
        return values;
    }

    private static void number(StringBuilder out, int n) {
        out.append((char) (n >>> 16)).append((char) n);
    }

    private static void number(StringBuilder out, long n) {
        number(out, (int) (n >>> 32));
        number(out, (int) n);
    }

    private static void text(StringBuilder out, String s) {
        number(out, s.length());
        out.append(s);
    }

    private static void place(StringBuilder out, BlockPos pos) {
        number(out, pos.getX());
        number(out, pos.getY());
        number(out, pos.getZ());
    }

    private static void tag(StringBuilder out, Tag tag) {
        CompoundTag whole = new CompoundTag();
        whole.put("t", tag);
        text(out, whole.toString());
    }

    private static void write(StringBuilder out, Object value) {
        if (value == null) out.append('0');
        else if (value instanceof Boolean b) out.append(b ? 'T' : 'F');
        else if (value instanceof Byte n) out.append('b').append((char) (n & 0xFF));
        else if (value instanceof Short n) out.append('s').append((char) (short) n);
        else if (value instanceof Integer n) {
            // Most are small.
            if (n >= 0 && n < 0x10000) out.append('i').append((char) (int) n);
            else number(out.append('I'), n.intValue());
        } else if (value instanceof Long n) number(out.append('L'), n.longValue());
        else if (value instanceof Float n) number(out.append('f'), Float.floatToRawIntBits(n));
        else if (value instanceof Double n) number(out.append('d'), Double.doubleToRawLongBits(n));
        else if (value instanceof String s) text(out.append('S'), s);
        else if (value instanceof java.util.UUID id) {
            number(out.append('U'), id.getMostSignificantBits());
            number(out, id.getLeastSignificantBits());
        } else if (value instanceof ResourceLocation id) text(out.append('R'), id.toString());
        else if (value instanceof BlockPos pos) place(out.append('P'), pos);
        else if (value instanceof GlobalPos at) {
            text(out.append('G'), at.dimension().location().toString());
            place(out, at.pos());
        } else if (value instanceof Direction side) out.append('D').append((char) side.ordinal());
        else if (value instanceof BlockHitResult hit) {
            out.append('H').append(hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? 'm' : hit.isInside() ? 'i' : 'o').append((char) hit.getDirection().ordinal());
            place(out, hit.getBlockPos());
            number(out, Double.doubleToRawLongBits(hit.getLocation().x));
            number(out, Double.doubleToRawLongBits(hit.getLocation().y));
            number(out, Double.doubleToRawLongBits(hit.getLocation().z));
        } else if (value instanceof ItemStack stack) {
            // More of a thing than a stack holds may travel (a bin's).
            number(out.append('A'), stack.isEmpty() ? 0 : stack.getCount());
            if (!stack.isEmpty()) tag(out, stack.copyWithCount(1).save(HorizonAccess.INSTANCE));
        } else if (value instanceof FluidStack stack) {
            number(out.append('W'), stack.isEmpty() ? 0 : stack.getAmount());
            if (!stack.isEmpty()) tag(out, stack.copyWithAmount(1).save(HorizonAccess.INSTANCE));
        } else if (value instanceof Component text) text(out.append('C'), Component.Serializer.toJson(text, HorizonAccess.INSTANCE));
        else if (value instanceof Tag tag) tag(out.append('N'), tag);
        else if (value instanceof DataComponentPatch patch) tag(out.append('K'), DataComponentPatch.CODEC.encodeStart(HorizonAccess.INSTANCE.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), patch).getOrThrow());
        else if (value instanceof Holder<?> holder && holder.unwrapKey().orElse(null) instanceof ResourceKey<?> key) {
            text(out.append('h'), key.registry().toString());
            text(out, key.location().toString());
        } else if (value instanceof HorizonValues.Registered one) {
            text(out.append('g'), one.registry().location().toString());
            text(out, one.id().toString());
        } else if (value instanceof java.util.List<?> list) {
            number(out.append('l'), list.size());
            for (Object one : list) write(out, one);
        } else if (value instanceof byte[] bytes) {
            HorizonValues within = HorizonValues.standsFor(bytes);
            if (within != null) text(out.append('V'), write(within));
            else {
                number(out.append('B'), bytes.length);
                for (byte b : bytes) out.append((char) (b & 0xFF));
            }
        } else throw new UnsupportedOperationException("a " + value.getClass().getName() + " isn't sent to another game (horizon-port-neoforge)");
    }

    private static final class Reader {
        private final String text;
        int at;

        Reader(String text) {
            this.text = text;
        }

        private int number() {
            return text.charAt(at++) << 16 | text.charAt(at++);
        }

        private long wide() {
            return (long) number() << 32 | number() & 0xFFFFFFFFL;
        }

        private double real() {
            return Double.longBitsToDouble(wide());
        }

        private String text() {
            int length = number();
            String s = text.substring(at, at + length);
            at += length;
            return s;
        }

        private BlockPos place() {
            int x = number(), y = number(), z = number();
            return new BlockPos(x, y, z);
        }

        private Tag tag() {
            try {
                return net.minecraft.nbt.TagParser.parseTag(text()).get("t");
            } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                throw new IllegalStateException("what another game sent can't be read", e);
            }
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        Object value() {
            char kind = text.charAt(at++);
            return switch (kind) {
                case '0' -> null;
                case 'T' -> true;
                case 'F' -> false;
                case 'b' -> (byte) text.charAt(at++);
                case 's' -> (short) text.charAt(at++);
                case 'i' -> (int) text.charAt(at++);
                case 'I' -> number();
                case 'L' -> wide();
                case 'f' -> Float.intBitsToFloat(number());
                case 'd' -> real();
                case 'S' -> text();
                case 'U' -> {
                    long most = wide();
                    yield new java.util.UUID(most, wide());
                }
                case 'R' -> ResourceLocation.parse(text());
                case 'P' -> place();
                case 'G' -> {
                    ResourceLocation dimension = ResourceLocation.parse(text());
                    yield GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dimension), place());
                }
                case 'D' -> Direction.values()[text.charAt(at++)];
                case 'H' -> {
                    char how = text.charAt(at++);
                    Direction side = Direction.values()[text.charAt(at++)];
                    BlockPos pos = place();
                    double x = real(), y = real(), z = real();
                    yield how == 'm' ? BlockHitResult.miss(new Vec3(x, y, z), side, pos) : new BlockHitResult(new Vec3(x, y, z), side, pos, how == 'i');
                }
                case 'A' -> {
                    int count = number();
                    yield count == 0 ? ItemStack.EMPTY : ItemStack.parse(HorizonAccess.INSTANCE, tag()).orElseThrow().copyWithCount(count);
                }
                case 'W' -> {
                    int amount = number();
                    yield amount == 0 ? FluidStack.EMPTY : FluidStack.parse(HorizonAccess.INSTANCE, tag()).orElseThrow().copyWithAmount(amount);
                }
                case 'C' -> Component.Serializer.fromJson(text(), HorizonAccess.INSTANCE);
                case 'N' -> tag();
                case 'K' -> DataComponentPatch.CODEC.parse(HorizonAccess.INSTANCE.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag()).getOrThrow();
                case 'h' -> {
                    ResourceKey registry = ResourceKey.createRegistryKey(ResourceLocation.parse(text()));
                    yield HorizonAccess.INSTANCE.lookupOrThrow(registry).getOrThrow(ResourceKey.create(registry, ResourceLocation.parse(text())));
                }
                case 'g' -> {
                    ResourceKey registry = ResourceKey.createRegistryKey(ResourceLocation.parse(text()));
                    yield new HorizonValues.Registered(registry, net.neoforged.neoforge.registries.HorizonRegistries.registry(registry).get(ResourceLocation.parse(text())));
                }
                case 'l' -> {
                    int size = number();
                    java.util.List<Object> all = new java.util.ArrayList<>();
                    for (int i = 0; i < size; i++) all.add(value());
                    yield all;
                }
                case 'V' -> read(text()).bytes();
                case 'B' -> {
                    byte[] bytes = new byte[number()];
                    for (int i = 0; i < bytes.length; i++) bytes[i] = (byte) text.charAt(at++);
                    yield bytes;
                }
                default -> throw new IllegalStateException("what another game sent can't be read: " + (int) kind + " at " + (at - 1));
            };
        }
    }
}
