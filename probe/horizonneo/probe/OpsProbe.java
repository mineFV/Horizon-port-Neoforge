package horizonneo.probe;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;

/**
 * A codec's ops over the game's registries (createSerializationContext), as GameProbe observes the rest (see there): the
 * stand-ins are asked with what their bridge gives a block entity's load and save, the game with the server's
 * registries. Each is new, and equal to the others of the same ops and registries.
 */
final class OpsProbe {
    private OpsProbe() {}

    static void run() {
        HolderLookup.Provider r = GameProbe.registries();
        p("serialization context", () -> {
            RegistryOps<Tag> a = r.createSerializationContext(NbtOps.INSTANCE), b = r.createSerializationContext(NbtOps.INSTANCE);
            RegistryOps<Tag> c = RegistryOps.create(NbtOps.INSTANCE, r);
            return a.getClass().getName() + " " + (a == b) + " " + a.equals(b) + " " + b.equals(a) + " " + (a.hashCode() == b.hashCode()) + " " + a.equals(c)
                    + " " + a.equals(null) + " " + a.equals(NbtOps.INSTANCE) + " " + NbtOps.INSTANCE.equals(a) + " " + (a instanceof net.minecraft.resources.DelegatingOps)
                    + " " + a.toString().startsWith(a.getClass().getName() + "@") + " " + (a.hashCode() == NbtOps.INSTANCE.hashCode() * 31 + r.hashCode());
        });
        p("serialization context lookup", () -> {
            RegistryOps<Tag> a = r.createSerializationContext(NbtOps.INSTANCE), b = r.createSerializationContext(NbtOps.INSTANCE);
            Object l = a.lookupProvider;
            return l.getClass().getName() + " " + (l == b.lookupProvider) + " " + l.equals(b.lookupProvider) + " " + (l.hashCode() == r.hashCode())
                    + " " + (((RegistryOps.HolderLookupAdapter) l).lookupProvider == r) + " " + l.equals(new RegistryOps.HolderLookupAdapter(r)) + " " + l.equals(null)
                    + " " + l.equals(r) + " " + l.toString().startsWith(l.getClass().getName() + "@");
        });
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
