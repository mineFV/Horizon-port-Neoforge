package net.neoforged.fml.util.thread;

/**
 * NeoForge's effective side, the side of the thread that asks. Observed in its server (essais/mekanism/trace-v118): the
 * server's (SERVER) on the server's thread, where its tick events and its levels' ticks run, and on threads made there
 * (a Thread, a single thread executor); the client's (CLIENT) everywhere else: the mod's construction and every loading
 * event NeoForge fires (NewRegistryEvent, RegisterEvent, a common config's ModConfigEvent.Loading, FMLCommonSetupEvent,
 * RegisterCapabilitiesEvent, ModifyDefaultComponentsEvent, all on its loading threads) and the common pool. A server
 * config's loading runs on the server's thread.
 *
 * The bridge runs the mod's Java on one thread of its own and says which side each of its calls stands for
 * (HorizonSide, set by HorizonBridge.side): the server's while the server ticks (its tick events, its block entities),
 * the client's while the mod loads. Anywhere else (the client's own calls, a config read, a thread the mod made) the
 * side isn't modelled and this refuses.
 */
public class EffectiveSide {
    public EffectiveSide() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.util.thread.EffectiveSide.<init>");
    }

    public static net.neoforged.fml.LogicalSide get() {
        return HorizonSide.get();
    }
}
