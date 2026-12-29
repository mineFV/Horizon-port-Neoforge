package net.minecraft.world.effect;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HorizonEntities;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.HorizonAsk;

/**
 * Not the game's: the game's effects (observed in a server, each: essais' explore Slots), and those one of Horizon's entities has: the
 * game's own objects to the mod's Java, which it changes in place; what it changed goes to Horizon as HorizonStack's does.
 */
public final class HorizonEffects implements HorizonEntities.Touched {
    /** One of the game's, by what it says of itself. */
    private static final class Known extends MobEffect {
        final String id;
        final boolean instant;
        final boolean honey;

        Known(String id, MobEffectCategory category, int color, boolean instant, boolean honey) {
            super(category, color);
            this.id = id;
            this.instant = instant;
            this.honey = honey;
        }

        @Override
        public boolean isInstantenous() {
            return instant;
        }
    }

    private static final Map<ResourceLocation, Known> ALL = new HashMap<>();

    private static void effect(String name, MobEffectCategory category, int color, boolean instant, boolean honey) {
        ResourceLocation id = ResourceLocation.withDefaultNamespace(name);
        ALL.put(id, new Known(id.toString(), category, color, instant, honey));
    }

    private static void changes(String name, Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {
        ALL.get(ResourceLocation.withDefaultNamespace(name)).addAttributeModifier(attribute, ResourceLocation.withDefaultNamespace("effect." + name), amount, operation);
    }

    static {
        effect("speed", MobEffectCategory.BENEFICIAL, 3402751, false, false);
        effect("slowness", MobEffectCategory.HARMFUL, 9154528, false, false);
        effect("haste", MobEffectCategory.BENEFICIAL, 14270531, false, false);
        effect("mining_fatigue", MobEffectCategory.HARMFUL, 4866583, false, false);
        effect("strength", MobEffectCategory.BENEFICIAL, 16762624, false, false);
        effect("instant_health", MobEffectCategory.BENEFICIAL, 16262179, true, false);
        effect("instant_damage", MobEffectCategory.HARMFUL, 11101546, true, false);
        effect("jump_boost", MobEffectCategory.BENEFICIAL, 16646020, false, false);
        effect("nausea", MobEffectCategory.HARMFUL, 5578058, false, false);
        effect("regeneration", MobEffectCategory.BENEFICIAL, 13458603, false, false);
        effect("resistance", MobEffectCategory.BENEFICIAL, 9520880, false, false);
        effect("fire_resistance", MobEffectCategory.BENEFICIAL, 16750848, false, false);
        effect("water_breathing", MobEffectCategory.BENEFICIAL, 10017472, false, false);
        effect("invisibility", MobEffectCategory.BENEFICIAL, 16185078, false, false);
        effect("blindness", MobEffectCategory.HARMFUL, 2039587, false, false);
        effect("night_vision", MobEffectCategory.BENEFICIAL, 12779366, false, false);
        effect("hunger", MobEffectCategory.HARMFUL, 5797459, false, false);
        effect("weakness", MobEffectCategory.HARMFUL, 4738376, false, false);
        effect("poison", MobEffectCategory.HARMFUL, 8889187, false, true);
        effect("wither", MobEffectCategory.HARMFUL, 7561558, false, false);
        effect("health_boost", MobEffectCategory.BENEFICIAL, 16284963, false, false);
        effect("absorption", MobEffectCategory.BENEFICIAL, 2445989, false, false);
        effect("saturation", MobEffectCategory.BENEFICIAL, 16262179, true, false);
        effect("glowing", MobEffectCategory.NEUTRAL, 9740385, false, false);
        effect("levitation", MobEffectCategory.HARMFUL, 13565951, false, false);
        effect("luck", MobEffectCategory.BENEFICIAL, 5882118, false, false);
        effect("unluck", MobEffectCategory.HARMFUL, 12624973, false, false);
        effect("slow_falling", MobEffectCategory.BENEFICIAL, 15978425, false, false);
        effect("conduit_power", MobEffectCategory.BENEFICIAL, 1950417, false, false);
        effect("dolphins_grace", MobEffectCategory.BENEFICIAL, 8954814, false, false);
        effect("bad_omen", MobEffectCategory.NEUTRAL, 745784, false, false);
        effect("hero_of_the_village", MobEffectCategory.BENEFICIAL, 4521796, false, false);
        effect("darkness", MobEffectCategory.HARMFUL, 2696993, false, false);
        effect("trial_omen", MobEffectCategory.NEUTRAL, 1484454, false, false);
        effect("raid_omen", MobEffectCategory.NEUTRAL, 14565464, false, false);
        effect("wind_charged", MobEffectCategory.HARMFUL, 12438015, false, false);
        effect("weaving", MobEffectCategory.HARMFUL, 7891290, false, false);
        effect("oozing", MobEffectCategory.HARMFUL, 10092451, false, false);
        effect("infested", MobEffectCategory.HARMFUL, 9214860, false, false);
        // What they change of one's attributes (observed: essais' explore Mods).
        changes("speed", Attributes.MOVEMENT_SPEED, 0.20000000298023224, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        changes("slowness", Attributes.MOVEMENT_SPEED, -0.15000000596046448, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        changes("haste", Attributes.ATTACK_SPEED, 0.10000000149011612, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        changes("mining_fatigue", Attributes.ATTACK_SPEED, -0.10000000149011612, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        changes("strength", Attributes.ATTACK_DAMAGE, 3.0, AttributeModifier.Operation.ADD_VALUE);
        changes("jump_boost", Attributes.SAFE_FALL_DISTANCE, 1.0, AttributeModifier.Operation.ADD_VALUE);
        changes("weakness", Attributes.ATTACK_DAMAGE, -4.0, AttributeModifier.Operation.ADD_VALUE);
        changes("health_boost", Attributes.MAX_HEALTH, 4.0, AttributeModifier.Operation.ADD_VALUE);
        changes("absorption", Attributes.MAX_ABSORPTION, 4.0, AttributeModifier.Operation.ADD_VALUE);
        changes("luck", Attributes.LUCK, 1.0, AttributeModifier.Operation.ADD_VALUE);
        changes("unluck", Attributes.LUCK, -1.0, AttributeModifier.Operation.ADD_VALUE);
    }

    /** One of the game's; null for none. */
    public static MobEffect effect(ResourceLocation id) {
        return ALL.get(id);
    }

    public static ResourceLocation id(MobEffect effect) {
        return effect instanceof Known known ? ResourceLocation.parse(known.id) : null;
    }

    static Holder<MobEffect> named(String name) {
        return net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.withDefaultNamespace(name)).orElseThrow();
    }

    /** What takes it off (observed): milk and a totem any, honey a poison besides. */
    static Set<net.neoforged.neoforge.common.EffectCure> cures(Holder<MobEffect> effect) {
        Set<net.neoforged.neoforge.common.EffectCure> cures = new HashSet<>(net.neoforged.neoforge.common.EffectCures.DEFAULT_CURES);
        if (effect.value() instanceof Known known && known.honey) cures.add(net.neoforged.neoforge.common.EffectCures.HONEY);
        return cures;
    }

    // ---- those an entity has

    private final String whose;
    private final Map<Holder<MobEffect>, MobEffectInstance> now = new LinkedHashMap<>();
    private final Map<Holder<MobEffect>, String> was = new HashMap<>();
    private int at = -1;

    public HorizonEffects(String whose) {
        this.whose = whose;
    }

    private static String line(MobEffectInstance one) {
        return one.getEffect().unwrapKey().orElseThrow().location() + " " + one.getDuration() + " " + one.getAmplifier() + " " + one.isAmbient() + " " + one.isVisible() + " " + one.showIcon();
    }

    /** In the order they came; one Horizon has that 1.21.1 hasn't is left out. */
    public Map<Holder<MobEffect>, MobEffectInstance> all() {
        if (at != HorizonEntities.turn()) {
            String said = HorizonAsk.ask("effects " + whose);
            if (said == null) throw new UnsupportedOperationException("no world says what effects an entity has (horizon-port-neoforge)");
            Map<Holder<MobEffect>, MobEffectInstance> then = new LinkedHashMap<>();
            for (String line : said.split("\n")) {
                if (line.isEmpty()) continue;
                String[] w = line.split(" ");
                Holder<MobEffect> effect = net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(w[0])).orElse(null);
                if (effect == null) continue;
                MobEffectInstance kept = line.equals(was.get(effect)) ? now.get(effect) : null;
                then.put(effect, kept != null ? kept
                        : new MobEffectInstance(effect, Integer.parseInt(w[1]), Integer.parseInt(w[2]), w[3].equals("true"), w[4].equals("true"), w[5].equals("true")));
            }
            now.clear();
            now.putAll(then);
            was.clear();
            for (Map.Entry<Holder<MobEffect>, MobEffectInstance> e : now.entrySet()) was.put(e.getKey(), line(e.getValue()));
            at = HorizonEntities.turn();
        }
        HorizonEntities.touched(this);
        return now;
    }

    @Override
    public void horizonGivesBack() {
        for (Map.Entry<Holder<MobEffect>, MobEffectInstance> e : now.entrySet()) {
            String line = line(e.getValue());
            if (line.equals(was.get(e.getKey()))) continue;
            // One with no time left goes at its next tick, in the game: now.
            HorizonAsk.ask("effect " + whose + " " + line);
            was.put(e.getKey(), line);
        }
    }

    @Override
    public void horizonEnds() {
        at = -1;
    }
}
