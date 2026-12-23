package horizonneo.probe;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;

/** Data attached to a holder of the probe's own, as a mod attaches some (Mekanism's radiation): types made, data made when asked, put, taken away; and a level that has none. */
final class AttachmentProbe {
    private AttachmentProbe() {}

    private static final class Held extends AttachmentHolder {}

    /** One saved by its own NBT. */
    static final class Own implements net.neoforged.neoforge.common.util.INBTSerializable<net.minecraft.nbt.CompoundTag> {
        String text = "new";

        @Override
        public net.minecraft.nbt.CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
            if (text.equals("none")) return null;
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            tag.putString("text", text + (provider == GameProbe.registries()));
            return tag;
        }

        @Override
        public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, net.minecraft.nbt.CompoundTag tag) {
            if (tag.contains("bad")) throw new IllegalStateException("bad");
            text = text + ">" + tag.getString("text");
        }

        @Override
        public String toString() {
            return "Own " + text;
        }
    }

    /** Types registered, in a server alone. */
    static final class Saved {
        private Saved() {}

        @SuppressWarnings({"unchecked", "rawtypes"})
        static final net.neoforged.neoforge.registries.DeferredRegister<AttachmentType<?>> TYPES = net.neoforged.neoforge.registries.DeferredRegister.create(
                (net.minecraft.resources.ResourceKey) net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "horizonprobe");
        static final Supplier<AttachmentType<List<String>>> LISTED = TYPES.register("listed", () -> AttachmentType.<List<String>>builder(() -> new ArrayList<>()).serialize(Codec.STRING.listOf(), l -> !l.isEmpty()).build());
        static final Supplier<AttachmentType<Own>> OWN = TYPES.register("own", () -> AttachmentType.serializable(Own::new).build());
        static final Supplier<AttachmentType<String>> PLAIN = TYPES.register("plain", () -> AttachmentType.builder(() -> "plain").build());
        static final Supplier<AttachmentType<Integer>> TOLD = TYPES.register("told", () -> AttachmentType.builder(() -> 5).serialize(new net.neoforged.neoforge.attachment.IAttachmentSerializer<net.minecraft.nbt.IntTag, Integer>() {
            @Override
            public Integer read(IAttachmentHolder holder, net.minecraft.nbt.IntTag tag, net.minecraft.core.HolderLookup.Provider provider) {
                HOLDERS.add(holder);
                return tag.getAsInt() + 1;
            }

            @Override
            public net.minecraft.nbt.IntTag write(Integer attachment, net.minecraft.core.HolderLookup.Provider provider) {
                return net.minecraft.nbt.IntTag.valueOf(attachment);
            }
        }).build());
    }

    private static final List<IAttachmentHolder> HOLDERS = new ArrayList<>();

    static void run() {
        p("attachment types", () -> {
            StringBuilder b = new StringBuilder();
            Supplier<AttachmentType.Builder<List<String>>> plain = () -> AttachmentType.builder(() -> new ArrayList<>());
            Codec<List<String>> codec = Codec.STRING.listOf();
            for (Supplier<Object> make : List.<Supplier<Object>>of(() -> plain.get().build() != null, () -> plain.get().copyOnDeath().build() != null, () -> plain.get().serialize(codec).copyOnDeath().build() != null,
                    () -> plain.get().serialize(codec, l -> !l.isEmpty()).build() != null, () -> plain.get().serialize(codec).serialize(codec).build() != null,
                    () -> plain.get().serialize((Codec<List<String>>) null).build() != null, () -> plain.get().copyHandler((l, h, r) -> l).build() != null,
                    () -> plain.get().serialize(codec).copyHandler((l, h, r) -> l).build() != null, () -> plain.get().serialize(codec).copyHandler(null).build() != null,
                    () -> AttachmentType.builder((Supplier<String>) null).build() != null)) b.append(' ').append(FastutilProbe.t(() -> String.valueOf(make.get())));
            return b;
        });
    }

    /** In a server alone: outside, the game wants each type registered before it is asked for. */
    static void server() {
        p("attachments", () -> {
            StringBuilder b = new StringBuilder();
            List<IAttachmentHolder> asked = new ArrayList<>();
            AttachmentType<List<String>> type = AttachmentType.<List<String>>builder(holder -> {
                asked.add(holder);
                return new ArrayList<>(List.of("made" + asked.size()));
            }).build();
            AttachmentType<String> other = AttachmentType.builder(() -> "other").build();
            AttachmentType<String> none = AttachmentType.builder(() -> (String) null).build();
            Held held = new Held();
            b.append(held.hasAttachments()).append(held.hasData(type)).append(held.getExistingData(type)).append(held.getExistingDataOrNull(type)).append(held.getExistingDataOrNull(() -> type)).append(asked.size())
                    .append(held.removeData(type)).append(held.hasAttachments());
            List<String> made = held.getData(type);
            b.append(' ').append(made).append(held.getData(() -> type) == made).append(asked.size()).append(asked.get(0) == held).append(held.hasAttachments()).append(held.hasData(() -> type)).append(held.hasData(other))
                    .append(held.getExistingData(() -> type)).append(held.getExistingDataOrNull(type) == made);
            b.append(' ').append(held.setData(type, List.of("put")) == made).append(held.getData(type)).append(held.setData(other, "x")).append(held.setData(() -> other, "y")).append(held.getData(other));
            b.append(' ').append(held.removeData(type)).append(held.hasData(type)).append(held.hasAttachments()).append(held.removeData(() -> other)).append(held.hasAttachments()).append(held.getData(type)).append(asked.size());
            b.append(' ').append(FastutilProbe.t(() -> String.valueOf(held.setData(other, null)))).append(' ').append(FastutilProbe.t(() -> held.getData(none))).append(held.hasData(none));
            for (Held asking : List.of(held, new Held())) {
                b.append(' ').append(FastutilProbe.t(() -> String.valueOf(asking.hasData((AttachmentType<String>) null)))).append(' ').append(FastutilProbe.t(() -> asking.getData((AttachmentType<String>) null)))
                        .append(' ').append(FastutilProbe.t(() -> asking.getExistingDataOrNull((AttachmentType<String>) null))).append(' ').append(FastutilProbe.t(() -> String.valueOf(asking.getExistingData((AttachmentType<String>) null))))
                        .append(' ').append(FastutilProbe.t(() -> asking.setData((AttachmentType<String>) null, "x"))).append(' ').append(FastutilProbe.t(() -> asking.removeData((AttachmentType<String>) null)));
            }
            return b;
        });
        p("attachments saved", () -> {
            var registries = GameProbe.registries();
            Held owner = new Held();
            AttachmentHolder.AsField held = new AttachmentHolder.AsField(owner);
            List<Object> out = new ArrayList<>();
            out.add(held.serializeAttachments(registries));
            held.setData(Saved.PLAIN.get(), "x");
            out.add(held.serializeAttachments(registries));
            held.setData(Saved.LISTED.get(), List.of());
            Own none = new Own();
            none.text = "none";
            held.setData(Saved.OWN.get(), none);
            out.add(held.serializeAttachments(registries));
            held.setData(Saved.LISTED.get(), List.of("a", "b"));
            none.text = "some";
            held.setData(Saved.TOLD.get(), 7);
            net.minecraft.nbt.CompoundTag tag = held.serializeAttachments(registries);
            out.add(tag);
            AttachmentHolder.AsField read = new AttachmentHolder.AsField(owner);
            HOLDERS.clear();
            read.deserializeInternal(registries, tag);
            out.add(read.getExistingData(Saved.LISTED.get()) + " " + read.getExistingData(Saved.OWN.get()) + " " + read.getExistingData(Saved.TOLD.get()) + " " + read.hasData(Saved.PLAIN.get()) + " " + (HOLDERS.get(0) == owner) + HOLDERS.size());
            // What isn't there, isn't saved, or can't be read.
            net.minecraft.nbt.CompoundTag odd = new net.minecraft.nbt.CompoundTag();
            odd.putString("horizonprobe:nope", "x");
            odd.putString("Bad Name", "x");
            odd.putString("horizonprobe:plain", "x");
            odd.putInt("horizonprobe:listed", 3);
            odd.put("horizonprobe:own", new net.minecraft.nbt.CompoundTag());
            odd.getCompound("horizonprobe:own").putBoolean("bad", true);
            odd.putInt("horizonprobe:told", 1);
            AttachmentHolder.AsField third = new AttachmentHolder.AsField(owner);
            out.add(FastutilProbe.t(() -> {
                third.deserializeInternal(registries, odd);
                return "read";
            }) + " " + third.hasData(Saved.LISTED.get()) + third.hasData(Saved.OWN.get()) + third.hasData(Saved.PLAIN.get()) + third.getExistingData(Saved.TOLD.get()));
            out.add(AttachmentHolder.ATTACHMENTS_NBT_KEY);
            return out;
        });
        p("a level's attachments", () -> {
            AttachmentType<String> type = AttachmentType.builder(() -> "made").build();
            return GameProbe.level().hasAttachments() + " " + GameProbe.level().hasData(type) + " " + GameProbe.level().getExistingData(type) + " " + GameProbe.level().getExistingDataOrNull(type) + " "
                    + GameProbe.level().getExistingDataOrNull(() -> type) + " " + GameProbe.level().removeData(type) + " " + GameProbe.level().players();
        });
    }

    private static void p(String key, Supplier<Object> value) {
        GameProbe.p(key, value);
    }
}
