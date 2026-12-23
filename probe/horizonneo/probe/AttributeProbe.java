package horizonneo.probe;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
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
}
