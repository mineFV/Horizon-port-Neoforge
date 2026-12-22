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
