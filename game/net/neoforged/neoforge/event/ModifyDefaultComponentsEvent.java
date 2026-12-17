package net.neoforged.neoforge.event;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

/**
 * The stand-in for NeoForge's ModifyDefaultComponentsEvent: the bridge fires it on the mod's bus after
 * RegisterCapabilitiesEvent, as NeoForge fires it once the registries are done. An item's default components are
 * patched (Item.horizonPatchComponents, observed: EventProbe). The game's items aren't all modelled: modifyMatching
 * and getAllItems, which go over all of them, refuse.
 */
public final class ModifyDefaultComponentsEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
    public ModifyDefaultComponentsEvent() {}

    public void modify(ItemLike item, Consumer<DataComponentPatch.Builder> patch) {
        DataComponentPatch.Builder builder = DataComponentPatch.builder();
        patch.accept(builder);
        item.asItem().horizonPatchComponents(builder.build());
    }

    public void modifyMatching(Predicate<? super Item> predicate, Consumer<DataComponentPatch.Builder> patch) {
        throw new UnsupportedOperationException("every item of the game isn't modelled: ModifyDefaultComponentsEvent.modifyMatching (horizon-port-neoforge)");
    }

    public Stream<Item> getAllItems() {
        throw new UnsupportedOperationException("every item of the game isn't modelled: ModifyDefaultComponentsEvent.getAllItems (horizon-port-neoforge)");
    }
}
