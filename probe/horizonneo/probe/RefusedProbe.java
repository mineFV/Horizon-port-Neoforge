package horizonneo.probe;

/**
 * The enums among the refusing stand-ins (game/, made from the game's signatures for what the machines observed never
 * run): their constants, in their order, as GameProbe observes the rest (see there). Their other members refuse.
 */
final class RefusedProbe {
    private RefusedProbe() {}

    static void run() {
        Enum<?>[][] all = {net.neoforged.fml.LogicalSide.values(), net.minecraft.world.item.crafting.CraftingBookCategory.values(),
            net.minecraft.world.entity.EquipmentSlotGroup.values(), net.minecraft.world.level.ClipContext.Block.values(),
            net.minecraft.world.level.ClipContext.Fluid.values(), net.minecraft.world.inventory.ClickType.values(),
            net.minecraft.world.phys.HitResult.Type.values(), net.minecraft.util.datafix.DataFixTypes.values()};
        for (Enum<?>[] values : all) {
            p("refused enum " + values.getClass().getComponentType().getName(), () -> {
                StringBuilder b = new StringBuilder();
                for (Enum<?> e : values) b.append(e.ordinal()).append(':').append(e.name()).append(' ');
                return b.toString().trim();
            });
        }
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
