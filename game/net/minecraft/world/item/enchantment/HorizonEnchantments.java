package net.minecraft.world.item.enchantment;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

/** Not the game's: the enchantments of Horizon's data, the mods' among them, each read from its file (data/NAMESPACE/enchantment/NAME.json) the first time it is asked for. */
public final class HorizonEnchantments {
    private HorizonEnchantments() {}

    /** Their registry, as a level gives it (HorizonAccess). */
    public static final net.minecraft.core.Registry<Enchantment> REGISTRY = new net.minecraft.core.HorizonRegistry<>(Registries.ENCHANTMENT, null);

    private static final Map<ResourceLocation, Enchantment> READ = new HashMap<>();
    private static int version = -1;

    private static int aheadOf = -1;

    /** As a server's tick begins, its data read anew: each of them is read now, as a stack that has one may be looked at where Horizon gives no world to ask. */
    public static synchronized void ahead() {
        if (aheadOf == net.minecraft.tags.HorizonTags.version()) return;
        String all = net.minecraft.world.level.HorizonAsk.ask("entries enchantment");
        if (all == null) return;
        for (String id : all.split(",")) if (!id.isEmpty()) enchantment(ResourceLocation.parse(id));
        aheadOf = net.minecraft.tags.HorizonTags.version();
    }

    /** That of an id; null for none. */
    public static synchronized Enchantment enchantment(ResourceLocation id) {
        if (version != net.minecraft.tags.HorizonTags.version()) {
            // Another set of data may hold others.
            READ.clear();
            version = net.minecraft.tags.HorizonTags.version();
        }
        Enchantment known = READ.get(id);
        if (known != null) return known;
        String file = net.minecraft.world.level.HorizonWorld.file(id.getNamespace() + ":enchantment/" + id.getPath() + ".json");
        if (file == null) return null;
        // While the world was asked for its file, another thread may have made it.
        known = READ.get(id);
        if (known != null) return known;
        JsonObject json = com.google.gson.JsonParser.parseString(file).getAsJsonObject();
        List<net.minecraft.world.entity.EquipmentSlotGroup> slots = new ArrayList<>();
        for (JsonElement slot : json.getAsJsonArray("slots")) {
            // One of a later version's (a saddle's) is none of these.
            for (net.minecraft.world.entity.EquipmentSlotGroup group : net.minecraft.world.entity.EquipmentSlotGroup.values()) if (group.getSerializedName().equals(slot.getAsString())) slots.add(group);
        }
        Enchantment made = new Enchantment(text(json.get("description")),
                new Enchantment.EnchantmentDefinition(set(Registries.ITEM, json.get("supported_items")),
                        json.has("primary_items") ? Optional.of(set(Registries.ITEM, json.get("primary_items"))) : Optional.empty(), json.get("weight").getAsInt(), json.get("max_level").getAsInt(),
                        cost(json.getAsJsonObject("min_cost")), cost(json.getAsJsonObject("max_cost")), json.get("anvil_cost").getAsInt(), List.copyOf(slots)),
                json.has("exclusive_set") ? new Without(json.get("exclusive_set")) : HolderSet.direct(), new Effects(json.has("effects") ? json.getAsJsonObject("effects") : new JsonObject()));
        READ.put(id, made);
        return made;
    }

    private static Component text(JsonElement text) {
        if (text instanceof JsonObject object && object.size() == 1 && object.has("translate")) return Component.translatable(object.get("translate").getAsString());
        return net.minecraft.network.chat.ComponentSerialization.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, text).getOrThrow();
    }

    private static Enchantment.Cost cost(JsonObject cost) {
        return new Enchantment.Cost(cost.get("base").getAsInt(), cost.get("per_level_above_first").getAsInt());
    }

    /** What a file names: a tag's, one, or several. */
    private static <T> HolderSet<T> set(ResourceKey<net.minecraft.core.Registry<T>> registry, JsonElement named) {
        net.minecraft.core.Registry<T> all = net.minecraft.core.HorizonAccess.INSTANCE.registryOrThrow(registry);
        if (named.isJsonPrimitive() && named.getAsString().startsWith("#")) return all.getOrCreateTag(TagKey.create(registry, ResourceLocation.parse(named.getAsString().substring(1))));
        List<Holder<T>> listed = new ArrayList<>();
        for (JsonElement one : named.isJsonArray() ? named.getAsJsonArray() : List.of(named)) all.getHolder(ResourceLocation.parse(one.getAsString())).ifPresent(listed::add);
        return HolderSet.direct(listed);
    }

    /** Those it doesn't go with, read once they are asked for: each names the others. */
    private static final class Without extends HolderSet.ListBacked<Enchantment> {
        private final JsonElement named;
        private HolderSet<Enchantment> read;

        Without(JsonElement named) {
            this.named = named;
        }

        private HolderSet<Enchantment> read() {
            if (read == null) read = set(Registries.ENCHANTMENT, named);
            return read;
        }

        @Override
        protected List<Holder<Enchantment>> contents() {
            return read().stream().toList();
        }

        @Override
        public com.mojang.datafixers.util.Either<TagKey<Enchantment>, List<Holder<Enchantment>>> unwrap() {
            return read().unwrap();
        }

        @Override
        public boolean contains(Holder<Enchantment> holder) {
            return read().contains(holder);
        }

        @Override
        public Optional<TagKey<Enchantment>> unwrapKey() {
            return read().unwrapKey();
        }

        @Override
        public String toString() {
            return read().toString();
        }
    }

    /** What an enchantment of that level changes of whoever has it in that slot, as its file says it: each told by the slot too in its id. */
    static void changes(Enchantment enchantment, int level, net.minecraft.world.entity.EquipmentSlot slot,
            java.util.function.BiConsumer<Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> action) {
        JsonObject effects = ((Effects) enchantment.effects()).said;
        if (!effects.has("minecraft:attributes") || enchantment.definition().slots().stream().noneMatch(group -> group.test(slot))) return;
        for (JsonElement one : effects.getAsJsonArray("minecraft:attributes")) {
            JsonObject says = one.getAsJsonObject();
            String named = says.get("attribute").getAsString();
            Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute = net.minecraft.world.entity.ai.attributes.HorizonAttributes.named(named);
            if (attribute == null) throw new UnsupportedOperationException("the attribute " + named + " an enchantment changes isn't modelled (horizon-port-neoforge)");
            String how = says.get("operation").getAsString();
            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation operation = null;
            for (net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation o : net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.values()) if (o.getSerializedName().equals(how)) operation = o;
            action.accept(attribute, new net.minecraft.world.entity.ai.attributes.AttributeModifier(ResourceLocation.parse(says.get("id").getAsString()).withSuffix("/" + slot.getName()),
                    amount(says.get("amount"), level), operation));
        }
    }

    /** A number that depends on the level, of the kinds the game's own enchantments have there. */
    private static float amount(JsonElement of, int level) {
        if (of.isJsonPrimitive()) return of.getAsFloat();
        JsonObject o = of.getAsJsonObject();
        String type = o.get("type").getAsString();
        return switch (type) {
            case "minecraft:linear" -> o.get("base").getAsFloat() + o.get("per_level_above_first").getAsFloat() * (level - 1);
            case "minecraft:levels_squared" -> level * level + o.get("added").getAsFloat();
            case "minecraft:fraction" -> amount(o.get("numerator"), level) / amount(o.get("denominator"), level);
            default -> throw new UnsupportedOperationException("a number of an enchantment's by " + type + " isn't modelled (horizon-port-neoforge)");
        };
    }

    /** An enchantment's effects by their types: which there are; what each does is Horizon's. */
    static final class Effects implements DataComponentMap {
        /** The types the game's code names, by their ids. */
        static final Map<DataComponentType<?>, String> NAMED = new HashMap<>();
        private final JsonObject said;

        JsonObject horizonSaid() {
            return said;
        }

        Effects(JsonObject said) {
            this.said = said;
        }

        @Override
        public boolean has(DataComponentType<?> type) {
            String id = NAMED.get(type);
            if (id == null) throw new UnsupportedOperationException("an enchantment's effect of that kind isn't modelled (horizon-port-neoforge): " + type);
            return said.has(id);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T get(DataComponentType<? extends T> type) {
            if (!has(type)) return null;
            if (type == (DataComponentType<?>) EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE) return (T) net.minecraft.util.Unit.INSTANCE;
            throw new UnsupportedOperationException("what an enchantment does isn't modelled (horizon-port-neoforge): " + type);
        }

        @Override
        public Set<DataComponentType<?>> keySet() {
            throw new UnsupportedOperationException("an enchantment's effects aren't modelled (horizon-port-neoforge)");
        }
    }
}
