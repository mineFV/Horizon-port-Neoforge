package net.neoforged.fml.loading.moddiscovery;

import java.util.List;
import java.util.Optional;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IConfigurable;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;

/** The stand-in for FML's ModFileInfo: that a mod is there, which it is and its version; what else its file says isn't modelled. */
public class ModFileInfo implements IModFileInfo, IConfigurable {
    private final String id;

    private ModFileInfo(String id) {
        this.id = id;
    }

    /** That of a mod that is here (LoadingModList). */
    public static ModFileInfo horizonOf(String id) {
        return new ModFileInfo(id);
    }

    private ModContainer container() {
        Optional<? extends ModContainer> there = ModList.get().getModContainerById(id);
        if (there.isEmpty()) throw net.minecraft.HorizonRefused.of("what the file of " + id + " says");
        return there.get();
    }

    public List<IModInfo> getMods() {
        return List.of(container().getModInfo());
    }

    public String versionString() {
        return id.equals("minecraft") ? "1.21.1" : container().getModInfo().getVersion().toString();
    }

    public String moduleName() {
        return id;
    }

    @Override
    public <T> Optional<T> getConfigElement(String... key) {
        throw net.minecraft.HorizonRefused.of("what the file of " + id + " says");
    }

    @Override
    public List<? extends IConfigurable> getConfigList(String... key) {
        throw net.minecraft.HorizonRefused.of("what the file of " + id + " says");
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("what the file of " + id + " says");
    }
}
