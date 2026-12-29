package net.minecraft.world.entity.ai.attributes;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.HorizonAsk;

/**
 * The stand-in for the game's AttributeInstance: an attribute of one of the entities of Horizon's world, whose value, base and
 * modifiers are Horizon's own (observed besides: essais' explore Entities). One of an entity that isn't there yet, or that its body there hasn't, keeps them itself.
 */
public class AttributeInstance {
    private final Holder<Attribute> attribute;
    /** What Horizon's questions name it by: whose, and its name there. */
    private final String key;
    /**
     * What one of its own keeps, and whom it tells: each by its name, those that are saved, and what is summed, by what each does. One updated in another way is summed both ways, and one that isn't saved leaves
     * the saved one of its name where it was (observed: BeingMoreProbe).
     */
    private final java.util.Map<ResourceLocation, AttributeModifier> own = new it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap<>();
    private final java.util.Map<ResourceLocation, AttributeModifier> kept = new it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap<>();
    private final java.util.Map<AttributeModifier.Operation, java.util.Map<ResourceLocation, AttributeModifier>> summed = new java.util.EnumMap<>(AttributeModifier.Operation.class);
    private final java.util.function.Consumer<AttributeInstance> onDirty;
    private double base;

    private AttributeInstance(Holder<Attribute> attribute, String key) {
        this.attribute = attribute;
        this.key = key;
        this.onDirty = null;
    }

    public AttributeInstance(Holder<Attribute> attribute, java.util.function.Consumer<AttributeInstance> onDirty) {
        this.attribute = attribute;
        this.key = null;
        this.onDirty = onDirty;
        this.base = attribute.value().getDefaultValue();
    }

    /** Not the game's. */
    public static AttributeInstance horizonOf(Holder<Attribute> attribute, String key) {
        return new AttributeInstance(attribute, key);
    }

    public Holder<Attribute> getAttribute() {
        return attribute;
    }

    private String ask(String what) {
        String answer = HorizonAsk.ask(what + " " + key);
        if (answer == null) throw new IllegalStateException("no world answers for the attribute " + key);
        return answer;
    }

    /** Of its own: the base and what is added, that much more for what is by the base, then each by the whole (after Horizon's horizon-world/attribute_updates.rs). */
    public double getValue() {
        if (key == null) {
            double all = base;
            for (AttributeModifier m : by(AttributeModifier.Operation.ADD_VALUE).values()) all += m.amount();
            double value = all;
            for (AttributeModifier m : by(AttributeModifier.Operation.ADD_MULTIPLIED_BASE).values()) value += all * m.amount();
            for (AttributeModifier m : by(AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL).values()) value *= 1.0 + m.amount();
            return attribute.value().sanitizeValue(value);
        }
        return Double.longBitsToDouble(Long.parseLong(ask("attribute")));
    }

    private java.util.Map<ResourceLocation, AttributeModifier> by(AttributeModifier.Operation operation) {
        return summed.computeIfAbsent(operation, o -> new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>());
    }

    protected void setDirty() {
        if (onDirty != null) onDirty.accept(this);
    }

    public double getBaseValue() {
        return key == null ? base : Double.longBitsToDouble(Long.parseLong(ask("attributebase")));
    }

    public void setBaseValue(double baseValue) {
        if (key == null) {
            if (baseValue == base) return;
            base = baseValue;
            setDirty();
            return;
        }
        net.minecraft.world.entity.HorizonEntities.did("setattributebase " + key + " " + Double.doubleToRawLongBits(baseValue));
    }

    public Set<AttributeModifier> getModifiers() {
        if (key == null) return new LinkedHashSet<>(own.values());
        Set<AttributeModifier> all = new LinkedHashSet<>();
        for (String line : ask("modifiers").split("\n")) {
            if (line.isEmpty()) continue;
            String[] w = line.split(" ");
            all.add(new AttributeModifier(ResourceLocation.parse(w[0]), Double.longBitsToDouble(Long.parseLong(w[1])), AttributeModifier.Operation.BY_ID.apply(Integer.parseInt(w[2]))));
        }
        return all;
    }

    /** That modifier; null for none (observed). */
    public AttributeModifier getModifier(ResourceLocation id) {
        for (AttributeModifier m : getModifiers()) if (m.is(id)) return m;
        return null;
    }

    public boolean hasModifier(ResourceLocation id) {
        return getModifier(id) != null;
    }

    private void add(AttributeModifier modifier, boolean kept) {
        if (hasModifier(modifier.id())) throw new IllegalArgumentException("Modifier is already applied on this attribute!");
        if (key == null) {
            own.put(modifier.id(), modifier);
            by(modifier.operation()).put(modifier.id(), modifier);
            setDirty();
            if (kept) this.kept.put(modifier.id(), modifier);
            return;
        }
        net.minecraft.world.entity.HorizonEntities.did("addmodifier " + key + " " + modifier.id() + " " + Double.doubleToRawLongBits(modifier.amount()) + " " + modifier.operation().id() + " " + kept);
    }

    /** One that isn't saved. */
    public void addTransientModifier(AttributeModifier modifier) {
        add(modifier, false);
    }

    /** One saved with it. */
    public void addPermanentModifier(AttributeModifier modifier) {
        add(modifier, true);
    }

    public void addOrUpdateTransientModifier(AttributeModifier modifier) {
        if (key == null) {
            if (modifier.equals(own.put(modifier.id(), modifier))) return;
            by(modifier.operation()).put(modifier.id(), modifier);
            setDirty();
            return;
        }
        removeModifier(modifier.id());
        add(modifier, false);
    }

    public void addOrReplacePermanentModifier(AttributeModifier modifier) {
        removeModifier(modifier.id());
        add(modifier, true);
    }

    public void removeModifier(AttributeModifier modifier) {
        removeModifier(modifier.id());
    }

    /** Whether there was one. */
    public boolean removeModifier(ResourceLocation id) {
        if (key == null) {
            AttributeModifier was = own.remove(id);
            if (was == null) return false;
            by(was.operation()).remove(id);
            kept.remove(id);
            setDirty();
            return true;
        }
        return net.minecraft.world.entity.HorizonEntities.did("removemodifier " + key + " " + id);
    }

    public void removeModifiers() {
        for (AttributeModifier m : getModifiers()) removeModifier(m);
    }

    /** Not the game's: what one of its own has goes to one of Horizon's. */
    public void horizonGoesTo(AttributeInstance there) {
        if (there.getBaseValue() != base) there.setBaseValue(base);
        for (AttributeModifier m : own.values()) if (!there.hasModifier(m.id())) there.add(m, kept.containsKey(m.id()));
    }

    /** Its base, and those of its modifiers that are saved. */
    public net.minecraft.nbt.CompoundTag save() {
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putString("id", attribute.getRegisteredName());
        tag.putDouble("base", getBaseValue());
        net.minecraft.nbt.ListTag all = new net.minecraft.nbt.ListTag();
        for (AttributeModifier m : kept.values()) all.add(m.save());
        if (!all.isEmpty()) tag.put("modifiers", all);
        return tag;
    }

    public void load(net.minecraft.nbt.CompoundTag nbt) {
        if (key != null) throw new UnsupportedOperationException("the attributes of one of Horizon's are its own to load (horizon-port-neoforge)");
        base = nbt.getDouble("base");
        net.minecraft.nbt.ListTag all = nbt.getList("modifiers", 10);
        for (int i = 0; i < all.size(); i++) {
            AttributeModifier read = AttributeModifier.load(all.getCompound(i));
            if (read == null) continue;
            own.put(read.id(), read);
            by(read.operation()).put(read.id(), read);
            kept.put(read.id(), read);
        }
        setDirty();
    }
}
