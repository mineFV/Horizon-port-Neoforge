package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gear a mod makes, as Mekanism's items do when they are all made: an armour piece and an elytra (registered while the
 * mod loads, InServer), what each is, and whether making it registered something to dispense it (the game's dispenser
 * registry, read by its name: the stand-ins have none).
 */
final class GearProbe {
    private GearProbe() {}

    static final DeferredHolder<Item, ArmorItem> HELMET = ComponentProbe.ITEMS.register("probe_helmet",
            () -> new ArmorItem(ArmorMaterials.NETHERITE, ArmorItem.Type.HELMET, new Item.Properties()));
    static final DeferredHolder<Item, ElytraItem> ELYTRA = ComponentProbe.ITEMS.register("probe_elytra", () -> new ElytraItem(new Item.Properties()));

    /** Makes its items registered with ComponentProbe's, before the registries take them (InServer). */
    static void load() {}

    static void run() {
        p("gear armour", () -> {
            ArmorItem helmet = HELMET.get();
            return (helmet.getMaterial() == ArmorMaterials.NETHERITE) + " " + helmet.getType() + " " + helmet.getEquipmentSlot() + " " + dispensed(helmet, "net.minecraft.world.item.ArmorItem");
        });
        p("gear modifiers", () -> AttributeProbe.entries(HELMET.get().getDefaultAttributeModifiers().modifiers()) + AttributeProbe.entries(new net.minecraft.world.item.ItemStack(HELMET.get()).getAttributeModifiers().modifiers()));
        p("gear elytra flown", () -> {
            StringBuilder s = new StringBuilder();
            net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(ELYTRA.get());
            stack.set(net.minecraft.core.component.DataComponents.MAX_DAMAGE, 20);
            for (int damage : new int[] {0, 1, 17, 18, 19, 20, 25}) {
                stack.set(net.minecraft.core.component.DataComponents.DAMAGE, damage);
                s.append(damage).append(ElytraItem.isFlyEnabled(stack)).append(stack.canElytraFly(null)).append(' ');
            }
            return s.append(new net.minecraft.world.item.ItemStack(ELYTRA.get()).canElytraFly(null)).append(new net.minecraft.world.item.ItemStack(ComponentProbe.PLAIN.value()).canElytraFly(null));
        });
        p("gear elytra", () -> ELYTRA.get().getEquipmentSlot() + " " + dispensed(ELYTRA.get(), "net.minecraft.world.item.ArmorItem"));
        p("dispenser facing", () -> net.minecraft.world.level.block.DispenserBlock.FACING == net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING);
    }

    /**
     * Whether an item is registered to be dispensed, and with the behaviour a class names so: the game's registry, read
     * by its name; the stand-ins' (which holds no game item's, so declares no registry), by its own method.
     */
    private static String dispensed(Item item, String owner) {
        try {
            Class<?> dispenser = Class.forName("net.minecraft.world.level.block.DispenserBlock");
            Object behaviour;
            try {
                behaviour = ((java.util.Map<?, ?>) dispenser.getField("DISPENSER_REGISTRY").get(null)).get(item);
            } catch (NoSuchFieldException e) {
                behaviour = dispenser.getMethod("horizonRegistered", Item.class).invoke(null, item);
            }
            Object armour = Class.forName(owner).getField("DISPENSE_ITEM_BEHAVIOR").get(null);
            return "dispenses " + (behaviour != null) + " " + (behaviour == armour);
        } catch (ReflectiveOperationException e) {
            return "no registry: " + e.getClass().getSimpleName();
        }
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
