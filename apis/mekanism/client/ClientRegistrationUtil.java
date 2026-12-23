package mekanism.client;

/** The signature the glue calls (apis/README.md). */
public class ClientRegistrationUtil {
    private ClientRegistrationUtil() {}

    public static void registerFluidExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event, mekanism.common.registration.impl.FluidDeferredRegister register) {
        throw new UnsupportedOperationException("a signature");
    }
}
