package net.neoforged.neoforge.common;

import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/** The stand-in for NeoForge's DeferredSpawnEggItem: an egg of a kind that isn't registered yet as it is made. */
public class DeferredSpawnEggItem extends net.minecraft.world.item.SpawnEggItem {
    private final Supplier<? extends EntityType<? extends Mob>> typeSupplier;

    public DeferredSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, net.minecraft.world.item.Item.Properties props) {
        super(null, backgroundColor, highlightColor, props);
        this.typeSupplier = type;
    }

    @Override
    protected EntityType<?> getDefaultType() {
        return typeSupplier.get();
    }
}
