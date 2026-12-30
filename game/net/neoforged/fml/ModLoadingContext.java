package net.neoforged.fml;

import java.util.function.Supplier;

/** The stand-in for FML's ModLoadingContext: which mod is being loaded, the first of the package outside its loading (observed, with one: LoadProbe). */
public class ModLoadingContext {
    private static final ModLoadingContext CONTEXT = new ModLoadingContext();
    private ModContainer active;

    public ModLoadingContext() {}

    public static ModLoadingContext get() {
        return CONTEXT;
    }

    public void setActiveContainer(ModContainer container) {
        active = container;
    }

    public ModContainer getActiveContainer() {
        if (active != null) return active;
        ModContainer now = HorizonModContainer.horizonActive();
        return now != null ? now : ModList.get().horizonOwn();
    }

    public String getActiveNamespace() {
        ModContainer now = getActiveContainer();
        return now == null ? "minecraft" : now.getNamespace();
    }

    public <T extends IExtensionPoint> void registerExtensionPoint(Class<T> point, Supplier<T> extension) {
        getActiveContainer().registerExtensionPoint(point, extension);
    }
}
