package com.example.counter;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.slf4j.Logger;

/**
 * The mod's client side, a @Mod class of its own made only on a client, as Mekanism's MekanismClient is: a dedicated
 * server never makes it. It asks for the side too, and listens to the client's events on the mod's bus, as a constructor may.
 */
@Mod(value = Counter.MODID, dist = Dist.CLIENT)
public final class CounterClient {
    private static final Logger LOGGER = LogUtils.getLogger();

    public CounterClient(Dist side, IEventBus bus, ModContainer container) {
        LOGGER.warn("the client's side of {} is made, on a {}", container.getModId(), side);
        bus.addListener((RegisterMenuScreensEvent event) -> LOGGER.warn("and hears of its screens"));
    }
}
