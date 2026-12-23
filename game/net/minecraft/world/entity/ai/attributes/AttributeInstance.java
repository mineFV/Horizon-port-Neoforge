package net.minecraft.world.entity.ai.attributes;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.HorizonAsk;

/**
 * The stand-in for the game's AttributeInstance: an attribute of one of the entities of Horizon's world, whose value, base and
 * modifiers are Horizon's own (observed besides: essais' explore Entities).
 */
public class AttributeInstance {
    private final Holder<Attribute> attribute;
    /** What Horizon's questions name it by: whose, and its name there. */
    private final String key;

    private AttributeInstance(Holder<Attribute> attribute, String key) {
        this.attribute = attribute;
        this.key = key;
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

    public double getValue() {
        return Double.longBitsToDouble(Long.parseLong(ask("attribute")));
    }

    public double getBaseValue() {
        return Double.longBitsToDouble(Long.parseLong(ask("attributebase")));
    }

    public void setBaseValue(double baseValue) {
        net.minecraft.world.entity.HorizonEntities.did("setattributebase " + key + " " + Double.doubleToRawLongBits(baseValue));
    }

    public Set<AttributeModifier> getModifiers() {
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
        return net.minecraft.world.entity.HorizonEntities.did("removemodifier " + key + " " + id);
    }

    public void removeModifiers() {
        for (AttributeModifier m : getModifiers()) removeModifier(m);
    }
}
