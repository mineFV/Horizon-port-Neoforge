package com.example.counter;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/**
 * The mod's client side, a @Mod class of its own made only on a client, as Mekanism's MekanismClient is: a dedicated
 * server (and the translation, which runs as one) never makes it.
 */
@Mod(value = Counter.MODID, dist = Dist.CLIENT)
public final class CounterClient {
    public CounterClient() {
        throw new IllegalStateException("made on a dedicated server");
    }
}
