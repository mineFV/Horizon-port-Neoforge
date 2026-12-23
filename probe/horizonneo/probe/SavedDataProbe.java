package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

/**
 * What a level keeps for a mod (SavedData, DimensionDataStorage): when one is made, when it says it changed, when it is asked for its
 * compound. What is read back from a file in the game comes from Horizon's world in the stand-ins: observed apart (essais' explore SavedDatas).
 */
final class SavedDataProbe {
    private SavedDataProbe() {}

    private static final List<String> CALLS = new ArrayList<>();

    private static final class Data extends SavedData {
        final String from;
        int n;

        Data(String from) {
            this.from = from;
            CALLS.add("made " + from);
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            CALLS.add("save " + from + " " + tag + " " + (registries != null) + " " + isDirty());
            tag.putInt("n", n);
            return tag;
        }
    }

    private static SavedData.Factory<Data> factory() {
        return new SavedData.Factory<>(() -> new Data("new"), (tag, registries) -> new Data("read " + tag));
    }

    private static String called() {
        String out = CALLS.toString();
        CALLS.clear();
        return out;
    }

    private static java.io.File folder() {
        try {
            return java.nio.file.Files.createTempDirectory("horizonprobe").toFile();
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    static void run() {
        p("saved data", () -> {
            called();
            // The game's writes its files here; the stand-ins' have none.
            java.io.File folder = GameProbe.REGISTRIES == null ? null : folder();
            DimensionDataStorage storage = new DimensionDataStorage(folder, null, GameProbe.registries());
            List<Object> out = new ArrayList<>();
            Data bare = new Data("bare");
            out.add(bare.isDirty());
            bare.setDirty();
            out.add(bare.isDirty());
            bare.setDirty(false);
            out.add(bare.isDirty());
            out.add(storage.get(factory(), "a"));
            Data a = storage.computeIfAbsent(factory(), "a");
            out.add(a.from + " " + a.isDirty() + " " + (storage.computeIfAbsent(factory(), "a") == a) + " " + (storage.get(factory(), "a") == a) + " " + called());
            storage.save();
            a.n = 5;
            storage.save();
            out.add("unmarked " + called());
            a.setDirty();
            storage.save();
            out.add("marked " + called() + " " + a.isDirty());
            storage.set("b", bare);
            out.add((storage.get(factory(), "b") == bare) + " " + bare.isDirty());
            bare.setDirty();
            storage.save();
            storage.save();
            out.add("set " + called());
            storage.set("b", a);
            out.add(storage.computeIfAbsent(factory(), "b") == a);
            return out;
        });
        p("saved data factory", () -> {
            java.util.function.Supplier<Data> made = () -> null;
            java.util.function.BiFunction<CompoundTag, HolderLookup.Provider, Data> read = (tag, registries) -> null;
            SavedData.Factory<Data> two = new SavedData.Factory<>(made, read), three = new SavedData.Factory<>(made, read, null);
            return (two.constructor() == made) + " " + (two.deserializer() == read) + " " + two.type() + " " + two.equals(three);
        });
    }
}
