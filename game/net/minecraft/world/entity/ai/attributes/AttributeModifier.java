package net.minecraft.world.entity.ai.attributes;

/**
 * The stand-in for the game's AttributeModifier: a change to an attribute, by its id, amount and operation, a record as
 * the game's (its text, hash and equality the record's), and the operations with their names and ids (observed:
 * AttributeProbe asks each). Its codecs aren't stood in for: a mod's use of them isn't translated.
 */
public record AttributeModifier(net.minecraft.resources.ResourceLocation id, double amount, AttributeModifier.Operation operation) {
    /** Whether it is the modifier of that id. */
    public boolean is(net.minecraft.resources.ResourceLocation id) {
        return id.equals(this.id);
    }

    /** Observed (probe/AttributeProbe): its id, its amount and its operation's name. */
    public net.minecraft.nbt.CompoundTag save() {
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putString("id", id.toString());
        tag.putDouble("amount", amount);
        tag.putString("operation", operation.getSerializedName());
        return tag;
    }

    /** Null for what isn't one. */
    public static AttributeModifier load(net.minecraft.nbt.CompoundTag nbt) {
        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(nbt.getString("id"));
        if (id == null || !nbt.contains("id", 8) || !nbt.contains("amount", 99)) return null;
        for (Operation one : Operation.values()) if (one.getSerializedName().equals(nbt.getString("operation"))) return new AttributeModifier(id, nbt.getDouble("amount"), one);
        return null;
    }

    public enum Operation implements net.minecraft.util.StringRepresentable {
        ADD_VALUE("add_value", 0),
        ADD_MULTIPLIED_BASE("add_multiplied_base", 1),
        ADD_MULTIPLIED_TOTAL("add_multiplied_total", 2);

        /** An operation by its id; one out of range is the first (observed). */
        public static final java.util.function.IntFunction<Operation> BY_ID = net.minecraft.util.ByIdMap.continuous(Operation::id, values(), net.minecraft.util.ByIdMap.OutOfBoundsStrategy.ZERO);

        private final String name;
        private final int id;

        Operation(String name, int id) {
            this.name = name;
            this.id = id;
        }

        public int id() {
            return id;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
