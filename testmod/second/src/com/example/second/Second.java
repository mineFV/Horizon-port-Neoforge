package com.example.second;

import com.example.counter.ModBlocks;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.slf4j.Logger;

/** Another mod, in one jar with the counter it needs (the tool's `join`): what each is told of itself and finds of the other as they load, in its log. */
@Mod("second")
public final class Second {
    private static final Logger LOGGER = LogUtils.getLogger();

    public Second(IEventBus bus, ModContainer container) {
        ModList mods = ModList.get();
        LOGGER.warn("second: made as {}, the active one {}; the counter loaded {}, on another bus {}; a third {}", container.getModId(), active(), mods.isLoaded("counter"),
                mods.getModContainerById("counter").orElseThrow().getEventBus() != bus, mods.isLoaded("third"));
        bus.addListener(FMLCommonSetupEvent.class, event -> {
            LOGGER.warn("second: set up as {}, beside {}", active(), BuiltInRegistries.BLOCK.getKey(ModBlocks.COUNTER.get()));
            event.enqueueWork(() -> LOGGER.warn("second: its work as {}", active()));
        });
        bus.addListener(InterModEnqueueEvent.class, event -> InterModComms.sendTo("counter", "greeting", () -> "hello"));
    }

    private static String active() {
        return ModLoadingContext.get().getActiveContainer().getModId();
    }

    /** Its own subscriber, on its own bus: once what the counter gives is registered. */
    @EventBusSubscriber(modid = "second", bus = EventBusSubscriber.Bus.MOD)
    static final class Heard {
        @SubscribeEvent
        static void capabilities(RegisterCapabilitiesEvent event) {
            LOGGER.warn("second: heard as {}, the counter's items there {}", active(), event.isBlockRegistered(Capabilities.ItemHandler.BLOCK, ModBlocks.COUNTER.get()));
        }
    }
}
