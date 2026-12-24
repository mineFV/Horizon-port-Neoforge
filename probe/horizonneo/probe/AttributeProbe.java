package horizonneo.probe;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

/** The game's attributes a mod names: ids, description ids, defaults, bounds, sync, sanitizing and colours; RangedAttribute's checks. */
final class AttributeProbe {
    private AttributeProbe() {}

    static void run() {
        java.util.Map<String, Holder<Attribute>> named = new java.util.LinkedHashMap<>();
        named.put("ATTACK_DAMAGE", Attributes.ATTACK_DAMAGE);
        named.put("ATTACK_SPEED", Attributes.ATTACK_SPEED);
        named.put("BLOCK_INTERACTION_RANGE", Attributes.BLOCK_INTERACTION_RANGE);
        named.put("FALL_DAMAGE_MULTIPLIER", Attributes.FALL_DAMAGE_MULTIPLIER);
        named.put("MAX_HEALTH", Attributes.MAX_HEALTH);
        named.put("MOVEMENT_EFFICIENCY", Attributes.MOVEMENT_EFFICIENCY);
        named.put("MOVEMENT_SPEED", Attributes.MOVEMENT_SPEED);
        named.put("SAFE_FALL_DISTANCE", Attributes.SAFE_FALL_DISTANCE);
        named.put("SNEAKING_SPEED", Attributes.SNEAKING_SPEED);
        named.put("STEP_HEIGHT", Attributes.STEP_HEIGHT);
        named.put("SUBMERGED_MINING_SPEED", Attributes.SUBMERGED_MINING_SPEED);
        named.put("WATER_MOVEMENT_EFFICIENCY", Attributes.WATER_MOVEMENT_EFFICIENCY);
        named.forEach((name, h) -> p("attribute " + name, () -> {
            Attribute a = h.value();
            String range = a instanceof RangedAttribute r ? r.getMinValue() + " " + r.getMaxValue() : "-";
            return h.unwrapKey().orElseThrow().location() + " " + a.getClass().getSimpleName() + " " + a.getDescriptionId() + " " + a.getDefaultValue() + " " + a.isClientSyncable()
                    + " " + range + " " + a.sanitizeValue(-1e9) + " " + a.sanitizeValue(1e9) + " " + a.sanitizeValue(Double.NaN) + " " + a.sanitizeValue(0.5) + " " + a.getStyle(true)
                    + " " + a.getStyle(false) + " " + (h.value() == a);
        }));
        double[][] bad = {{5, 10, 1}, {0, 1, 2}, {3, 1, 2}, {1, 1, 1}};
        for (double[] b : bad) {
            p("attribute ranged " + java.util.Arrays.toString(b), () -> {
                try {
                    RangedAttribute r = new RangedAttribute("x", b[0], b[1], b[2]);
                    return r.getDefaultValue() + " " + r.getMinValue() + " " + r.getMaxValue() + " " + r.isClientSyncable() + " " + r.setSyncable(true).isClientSyncable() + " " + r.getStyle(true)
                            + " " + r.setSentiment(Attribute.Sentiment.NEGATIVE).getStyle(true);
                } catch (IllegalArgumentException e) {
                    return e.getMessage();
                }
            });
        }
        for (Attribute.Sentiment s : Attribute.Sentiment.values()) p("attribute sentiment " + s, () -> s.ordinal() + " " + s.getStyle(true) + " " + s.getStyle(false));
    }

    /** The modifiers, which need no server (GameProbe asks them as a library). */
    static void modifiers() {
        // The modifiers: the operations' names, ids and lookup by id, out of range included; a modifier's text, hash,
        // equality and id test.
        p("modifier operations", () -> {
            StringBuilder b = new StringBuilder();
            for (net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation o : net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.values()) {
                b.append(o.ordinal()).append(':').append(o).append('=').append(o.getSerializedName()).append('/').append(o.id()).append(' ');
            }
            for (int id : new int[] {-1, 0, 1, 2, 3, 100, Integer.MIN_VALUE}) b.append(id).append("->").append(net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.BY_ID.apply(id)).append(' ');
            return b;
        });
        for (net.minecraft.world.entity.EquipmentSlotGroup g : net.minecraft.world.entity.EquipmentSlotGroup.values()) p("slots of " + g, () -> {
            StringBuilder b = new StringBuilder(g.getSerializedName());
            for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) b.append(' ').append(g.test(slot)).append(net.minecraft.world.entity.EquipmentSlotGroup.bySlot(slot) == g);
            return b;
        });
        p("a bow drawn", () -> {
            StringBuilder b = new StringBuilder();
            for (int i = -1; i < 30; i++) b.append(net.minecraft.world.item.BowItem.getPowerForTime(i)).append(' ');
            return b;
        });
        p("modifiers", () -> {
            net.minecraft.resources.ResourceLocation a = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("m", "speed");
            net.minecraft.resources.ResourceLocation other = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("m", "other");
            var x = new net.minecraft.world.entity.ai.attributes.AttributeModifier(a, 0.25, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            var y = new net.minecraft.world.entity.ai.attributes.AttributeModifier(a, 0.25, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            var z = new net.minecraft.world.entity.ai.attributes.AttributeModifier(a, -0.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE);
            var w = new net.minecraft.world.entity.ai.attributes.AttributeModifier(a, 0.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE);
            // An enum's hash is its identity's, other in every JVM: hashes are compared, not shown.
            return x + " " + (x.hashCode() == y.hashCode()) + " " + x.equals(y) + " " + x.equals(z) + " " + z.equals(w) + " " + (z.hashCode() == w.hashCode()) + " " + x.is(a) + x.is(other)
                    + " " + x.id() + " " + x.amount() + " " + x.operation() + " " + new net.minecraft.world.entity.ai.attributes.AttributeModifier(a, Double.NaN, null);
        });
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    /** Those that need stacks, in a server alone (GameProbe). */
    static void stacks() {
        p("modifiers of a stack", () -> {
            var group = net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND;
            AttributeModifier one = new AttributeModifier(net.minecraft.resources.ResourceLocation.parse("horizonprobe:one"), 1.5, AttributeModifier.Operation.ADD_VALUE);
            AttributeModifier other = new AttributeModifier(net.minecraft.resources.ResourceLocation.parse("horizonprobe:one"), 2.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            AttributeModifier two = new AttributeModifier(net.minecraft.resources.ResourceLocation.parse("horizonprobe:two"), -3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            var built = net.minecraft.world.item.component.ItemAttributeModifiers.builder().add(Attributes.ARMOR, one, group).add(Attributes.ARMOR, other, net.minecraft.world.entity.EquipmentSlotGroup.ARMOR)
                    .add(Attributes.ATTACK_DAMAGE, two, net.minecraft.world.entity.EquipmentSlotGroup.ANY).build();
            StringBuilder b = new StringBuilder(entries(built.modifiers())).append(built.showInTooltip()).append(built.withTooltip(false).showInTooltip());
            b.append(entries(built.withModifierAdded(Attributes.ARMOR, two, group).modifiers())).append(entries(built.withModifierAdded(Attributes.ARMOR, one, group).modifiers()));
            built.forEach(net.minecraft.world.entity.EquipmentSlot.FEET, (a, m) -> b.append(a.getRegisteredName()).append(m.amount()));
            b.append('|');
            built.forEach(group, (a, m) -> b.append(a.getRegisteredName()).append(m.amount()));
            // The event, as those who listen use it.
            net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK);
            var event = new net.neoforged.neoforge.event.ItemAttributeModifierEvent(stack, built);
            b.append(" event ").append(event.getItemStack() == stack).append(event.getDefaultModifiers() == built).append(event.build() == built);
            b.append(event.addModifier(Attributes.ARMOR, one, group)).append(event.addModifier(Attributes.ARMOR, two, group)).append(event.addModifier(Attributes.GRAVITY, two, group)).append(entries(event.getModifiers()));
            event.replaceModifier(Attributes.ARMOR, new AttributeModifier(one.id(), 9, AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.HEAD);
            event.replaceModifier(Attributes.SCALE, one, group);
            b.append(entries(event.getModifiers())).append(event.removeModifier(Attributes.SCALE, one.id())).append(event.removeModifier(Attributes.SCALE, one.id())).append(event.removeAllModifiersFor(Attributes.ARMOR));
            b.append(entries(event.build().modifiers())).append(event.removeIf(e -> e.modifier().amount() < 0)).append(entries(event.getModifiers()));
            var twice = new net.neoforged.neoforge.event.ItemAttributeModifierEvent(stack, built);
            b.append(" twice ").append(twice.removeModifier(Attributes.ARMOR, one.id())).append(entries(twice.getModifiers())).append(twice.removeModifier(Attributes.ARMOR, one.id())).append(entries(twice.getModifiers()));
            twice = new net.neoforged.neoforge.event.ItemAttributeModifierEvent(stack, built);
            b.append(twice.removeIf(e -> e.modifier() == other)).append(twice.addModifier(Attributes.ARMOR, one, group)).append(entries(twice.getModifiers()));
            event.addModifier(Attributes.ARMOR, two, group);
            event.clearModifiers();
            b.append(entries(event.getModifiers())).append(event.build().showInTooltip());
            try {
                event.getModifiers().add(null);
                b.append("added");
            } catch (UnsupportedOperationException e) {
                b.append("kept");
            }
            return b;
        });
        p("modifiers asked of a stack", () -> {
            net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(ComponentProbe.PLAIN.value());
            java.util.function.Consumer<net.neoforged.neoforge.event.ItemAttributeModifierEvent> hears = e -> {
                if (e.getItemStack() == stack) e.addModifier(Attributes.ARMOR, new AttributeModifier(net.minecraft.resources.ResourceLocation.parse("horizonprobe:heard"), 4, AttributeModifier.Operation.ADD_VALUE),
                        net.minecraft.world.entity.EquipmentSlotGroup.CHEST);
            };
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.ItemAttributeModifierEvent.class, hears);
            StringBuilder b = new StringBuilder(entries(stack.getAttributeModifiers().modifiers()));
            stack.forEachModifier(net.minecraft.world.entity.EquipmentSlot.CHEST, (a, m) -> b.append(a.getRegisteredName()).append(m.amount()));
            stack.forEachModifier(net.minecraft.world.entity.EquipmentSlot.FEET, (a, m) -> b.append("no"));
            return b;
        });
    }

    static String entries(java.util.List<net.minecraft.world.item.component.ItemAttributeModifiers.Entry> all) {
        StringBuilder b = new StringBuilder("[");
        for (var e : all) b.append(e.attribute().getRegisteredName()).append(' ').append(e.modifier()).append(' ').append(e.slot()).append(e.matches(Attributes.ARMOR, e.modifier().id())).append(", ");
        return b.append(']').toString();
    }
}
