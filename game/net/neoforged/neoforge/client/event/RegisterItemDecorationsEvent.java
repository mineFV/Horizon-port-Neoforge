package net.neoforged.neoforge.client.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.IItemDecorator;

/** The stand-in for NeoForge's RegisterItemDecorationsEvent: the mod says what draws over its items' icons. */
public class RegisterItemDecorationsEvent extends Event implements net.neoforged.fml.event.IModBusEvent {
    private final Map<Item, List<IItemDecorator>> decorators;

    public RegisterItemDecorationsEvent(Map<Item, List<IItemDecorator>> decorators) {
        this.decorators = decorators;
    }

    public void register(ItemLike itemLike, IItemDecorator decorator) {
        decorators.computeIfAbsent(itemLike.asItem(), item -> new ArrayList<>()).add(decorator);
    }
}
