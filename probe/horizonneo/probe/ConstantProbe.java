package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.TicketType;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** The game's constants, every one a class of these declares: what each says of itself (2026-12-29). In a server only. */
final class ConstantProbe {
    private ConstantProbe() {}

    private interface Say<T> {
        Object of(T value) throws Exception;
    }

    /** By their names: the stand-ins declare them in another order. */
    private static Field[] fields(Class<?> of) {
        Field[] all = of.getFields();
        java.util.Arrays.sort(all, java.util.Comparator.comparing(Field::getName));
        return all;
    }

    @SuppressWarnings("unchecked")
    private static <T> void all(Class<?> of, Class<T> type, Say<T> say) {
        for (Field f : fields(of)) {
            if (!Modifier.isStatic(f.getModifiers()) || f.getDeclaringClass() != of || !type.isAssignableFrom(f.getType())) continue;
            p("constant " + of.getSimpleName() + "." + f.getName(), () -> {
                try {
                    return say.of((T) f.get(null));
                } catch (RuntimeException e) {
                    throw e;
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            });
        }
    }

    static void run() {
        all(EntityType.class, EntityType.class, t -> t + " " + t.getCategory() + t.canSerialize() + t.canSummon() + t.fireImmune() + t.canSpawnFarFromPlayer() + " " + t.getWidth() + " " + t.getHeight() + " " + t.clientTrackingRange() + " " + t.updateInterval() + " "
                + t.getDescriptionId() + " " + BuiltInRegistries.ENTITY_TYPE.getKey(t));
        all(GameEvent.class, Holder.Reference.class, h -> h.key() + " " + h.value());
        GameRules rules = GameProbe.level().getGameRules();
        all(GameRules.class, GameRules.Key.class, k -> k + " " + k.getId() + " " + k.getCategory() + " " + k.getDescriptionId());
        for (Field f : fields(GameRules.class)) {
            // Those 26.3 has otherwise, or no more, are Horizon's own to answer.
            if (!GameRules.Key.class.isAssignableFrom(f.getType()) || f.getName().equals("RULE_SPAWN_CHUNK_RADIUS")) continue;
            p("the rule " + f.getName(), () -> {
                try {
                    return rules.getRule((GameRules.Key<?>) f.get(null));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(e);
                }
            });
        }
        all(Registries.class, ResourceKey.class, k -> k);
        all(Biomes.class, ResourceKey.class, k -> k);
        // Every one of the stand-ins' is a DefaultedRegistry, one without a default having none to say.
        all(BuiltInRegistries.class, Registry.class, r -> r.key() + " " + (r instanceof DefaultedRegistry<?> d && d.getDefaultKey() != null ? d.getDefaultKey() : "-"));
        all(LootContextParams.class, LootContextParam.class, l -> l + " " + l.getName());
        all(DataComponents.class, DataComponentType.class, t -> t + " " + t.isTransient() + (t.codec() != null) + " " + BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(t));
        all(MenuType.class, MenuType.class, m -> m.requiredFeatures().equals(net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
        all(Stats.class, net.minecraft.resources.ResourceLocation.class, s -> s);
        all(Stats.class, StatType.class, s -> s.getRegistry().key());
        all(CommonComponents.class, Component.class, c -> c);
        all(ArmorMaterials.class, Holder.class, h -> {
            ArmorMaterial m = (ArmorMaterial) h.value();
            StringBuilder all = new StringBuilder(String.valueOf(h.unwrapKey()));
            for (ArmorItem.Type t : ArmorItem.Type.values()) all.append(' ').append(t).append(m.getDefense(t));
            return all.append(' ').append(m.enchantmentValue()).append(' ').append(m.equipSound().value().getLocation()).append(' ').append(m.toughness()).append(' ').append(m.knockbackResistance());
        });
        all(TicketType.class, TicketType.class, t -> t + " " + t.timeout());
        all(ChunkStatus.class, ChunkStatus.class, s -> s + " " + s.getIndex());
    }
}
