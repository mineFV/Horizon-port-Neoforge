package net.minecraft.world.item.alchemy;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;

/** Not the game's: the game's potions, each by what it does (observed in a server: essais' explore Potions). */
public final class HorizonPotions {
    private HorizonPotions() {}

    private static final Map<ResourceLocation, String> SAID = new HashMap<>();
    private static final Map<ResourceLocation, Potion> MADE = new HashMap<>();

    static {
        for (String line : (
                "water ;" +
                "mundane ;" +
                "thick ;" +
                "awkward ;" +
                "night_vision night_vision,3600,0;" +
                "long_night_vision night_vision,9600,0;" +
                "invisibility invisibility,3600,0;" +
                "long_invisibility invisibility,9600,0;" +
                "leaping jump_boost,3600,0;" +
                "long_leaping jump_boost,9600,0;" +
                "strong_leaping jump_boost,1800,1;" +
                "fire_resistance fire_resistance,3600,0;" +
                "long_fire_resistance fire_resistance,9600,0;" +
                "swiftness speed,3600,0;" +
                "long_swiftness speed,9600,0;" +
                "strong_swiftness speed,1800,1;" +
                "slowness slowness,1800,0;" +
                "long_slowness slowness,4800,0;" +
                "strong_slowness slowness,400,3;" +
                "turtle_master slowness,400,3 resistance,400,2;" +
                "long_turtle_master slowness,800,3 resistance,800,2;" +
                "strong_turtle_master slowness,400,5 resistance,400,3;" +
                "water_breathing water_breathing,3600,0;" +
                "long_water_breathing water_breathing,9600,0;" +
                "healing instant_health,1,0;" +
                "strong_healing instant_health,1,1;" +
                "harming instant_damage,1,0;" +
                "strong_harming instant_damage,1,1;" +
                "poison poison,900,0;" +
                "long_poison poison,1800,0;" +
                "strong_poison poison,432,1;" +
                "regeneration regeneration,900,0;" +
                "long_regeneration regeneration,1800,0;" +
                "strong_regeneration regeneration,450,1;" +
                "strength strength,3600,0;" +
                "long_strength strength,9600,0;" +
                "strong_strength strength,1800,1;" +
                "weakness weakness,1800,0;" +
                "long_weakness weakness,4800,0;" +
                "luck luck,6000,0;" +
                "slow_falling slow_falling,1800,0;" +
                "long_slow_falling slow_falling,4800,0;" +
                "wind_charged wind_charged,3600,0;" +
                "weaving weaving,3600,0;" +
                "oozing oozing,3600,0;" +
                "infested infested,3600,0;").split(";")) {
            int space = line.indexOf(' ');
            if (space > 0) SAID.put(ResourceLocation.withDefaultNamespace(line.substring(0, space)), line.substring(space + 1));
        }
    }

    /** One of the game's; null for none. */
    public static synchronized Potion potion(ResourceLocation id) {
        Potion made = MADE.get(id);
        if (made != null) return made;
        String said = SAID.get(id);
        if (said == null) return null;
        String[] all = said.isEmpty() ? new String[0] : said.split(" ");
        MobEffectInstance[] effects = new MobEffectInstance[all.length];
        for (int i = 0; i < all.length; i++) {
            String[] w = all[i].split(",");
            effects[i] = new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.withDefaultNamespace(w[0])).orElseThrow(), Integer.parseInt(w[1]), Integer.parseInt(w[2]));
        }
        made = new Potion(effects);
        MADE.put(id, made);
        return made;
    }

    public static ResourceLocation id(Potion potion) {
        for (Map.Entry<ResourceLocation, Potion> e : MADE.entrySet()) if (e.getValue() == potion) return e.getKey();
        return null;
    }
}
