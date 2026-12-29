package net.neoforged.neoforge.fluids;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.MutableDataComponentHolder;

/**
 * The stand-in for NeoForge's FluidStack: a fluid, an amount and components (none of the fluid's own: what the stack
 * set), observed in a server (`standins --horizon-src`).
 */
public final class FluidStack implements MutableDataComponentHolder {
    public static final FluidStack EMPTY = new FluidStack((Void) null);

    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    /** Observed (StackCodecProbe): a fluid's holder by its id (Registry.holderByNameCodec); the empty fluid refused both ways. */
    public static final com.mojang.serialization.Codec<net.minecraft.core.Holder<Fluid>> FLUID_NON_EMPTY_CODEC = net.minecraft.core.registries.BuiltInRegistries.FLUID.holderByNameCodec()
            .validate(h -> h.value() == Fluids.EMPTY ? com.mojang.serialization.DataResult.error(() -> "Fluid must not be minecraft:empty") : com.mojang.serialization.DataResult.success(h));
    /** A fluid that isn't the empty one, an amount above 0, its components when it has some. */
    public static final com.mojang.serialization.Codec<FluidStack> CODEC = com.mojang.serialization.Codec.lazyInitialized(() ->
            com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
                    FluidStack.FLUID_NON_EMPTY_CODEC.fieldOf("id").forGetter(FluidStack::getFluidHolder),
                    net.minecraft.util.ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(FluidStack::getAmount),
                    net.minecraft.core.component.DataComponentPatch.CODEC.optionalFieldOf("components", net.minecraft.core.component.DataComponentPatch.EMPTY)
                            .forGetter(FluidStack::getComponentsPatch)
            ).apply(i, FluidStack::new)));
    /** As CODEC, an empty stack an empty map (ExtraCodecs.optionalEmptyMap). */
    public static final com.mojang.serialization.Codec<FluidStack> OPTIONAL_CODEC = net.minecraft.util.ExtraCodecs.optionalEmptyMap(CODEC)
            .xmap(read -> read.orElse(FluidStack.EMPTY), stack -> stack.isEmpty() ? java.util.Optional.empty() : java.util.Optional.of(stack));
    // The network's codecs: objects that don't run (HorizonStreamCodecs).
    public static final net.minecraft.network.codec.StreamCodec<Object, FluidStack> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("FluidStack.STREAM_CODEC");
    public static final net.minecraft.network.codec.StreamCodec<Object, FluidStack> OPTIONAL_STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("FluidStack.OPTIONAL_STREAM_CODEC");

    private final Fluid fluid;
    private int amount;
    private final net.minecraft.core.component.PatchedDataComponentMap components;

    private FluidStack(Void nothing) {
        this.fluid = null;
        this.components = new net.minecraft.core.component.PatchedDataComponentMap(net.minecraft.core.component.DataComponentMap.EMPTY);
    }

    public FluidStack(Fluid fluid, int amount) {
        this(fluid, amount, new net.minecraft.core.component.PatchedDataComponentMap(net.minecraft.core.component.DataComponentMap.EMPTY));
    }

    private FluidStack(Fluid fluid, int amount, net.minecraft.core.component.PatchedDataComponentMap components) {
        this.fluid = fluid;
        this.amount = amount;
        this.components = components;
    }

    @Override
    public net.minecraft.core.component.DataComponentMap getComponents() {
        return components;
    }

    public net.minecraft.core.component.DataComponentPatch getComponentsPatch() {
        return isEmpty() ? net.minecraft.core.component.DataComponentPatch.EMPTY : components.asPatch();
    }

    @Override
    public <T> T set(net.minecraft.core.component.DataComponentType<? super T> type, T value) {
        return components.set(type, value);
    }

    @Override
    public <T> T remove(net.minecraft.core.component.DataComponentType<? extends T> type) {
        return components.remove(type);
    }

    public boolean isEmpty() {
        return this == EMPTY || fluid == Fluids.EMPTY || amount <= 0;
    }

    public Fluid getFluid() {
        return isEmpty() ? Fluids.EMPTY : fluid;
    }

    public int getAmount() {
        return isEmpty() ? 0 : amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void grow(int n) {
        setAmount(getAmount() + n);
    }

    public void shrink(int n) {
        grow(-n);
    }

    public FluidStack copy() {
        return isEmpty() ? EMPTY : new FluidStack(fluid, amount, components.copy());
    }

    public FluidStack copyWithAmount(int n) {
        if (isEmpty()) return EMPTY;
        FluidStack c = copy();
        c.setAmount(n);
        return c;
    }

    public static boolean matches(FluidStack a, FluidStack b) {
        return a == b || a.getAmount() == b.getAmount() && isSameFluidSameComponents(a, b);
    }

    public static boolean isSameFluid(FluidStack a, FluidStack b) {
        return a.getFluid() == b.getFluid();
    }

    public static boolean isSameFluidSameComponents(FluidStack a, FluidStack b) {
        if (a.getFluid() != b.getFluid()) return false;
        return a.isEmpty() && b.isEmpty() || a.getComponentsPatch().equals(b.getComponentsPatch());
    }

    /**
     * Observed in a server (CustomMapProbe.strategies, by the laws its numbers keep): 31 times (31 plus its fluid's hash)
     * plus its components' hash (PatchedDataComponentMap's over the empty map, even for an empty stack), 0 for none. A
     * fluid's hash is its identity's.
     */
    public static int hashFluidAndComponents(FluidStack stack) {
        return stack == null ? 0 : 31 * (31 + stack.getFluid().hashCode()) + stack.getComponents().hashCode();
    }

    /** Observed (StackCodecProbe): as CODEC, its amount neither written nor read: always the one given. */
    public static com.mojang.serialization.Codec<FluidStack> fixedAmountCodec(int amount) {
        return com.mojang.serialization.Codec.lazyInitialized(() -> com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
                FLUID_NON_EMPTY_CODEC.fieldOf("id").forGetter(FluidStack::getFluidHolder),
                net.minecraft.core.component.DataComponentPatch.CODEC.optionalFieldOf("components", net.minecraft.core.component.DataComponentPatch.EMPTY)
                        .forGetter(FluidStack::getComponentsPatch)
        ).apply(i, (fluid, patch) -> new FluidStack(fluid, amount, patch))));
    }

    public FluidType getFluidType() {
        return getFluid().getFluidType();
    }

    public FluidStack(net.minecraft.core.Holder<Fluid> fluid, int amount) {
        this(fluid.value(), amount);
    }

    /** Observed (StackCodecProbe): the changed components set on it. */
    public FluidStack(net.minecraft.core.Holder<Fluid> fluid, int amount, net.minecraft.core.component.DataComponentPatch patch) {
        this(fluid.value(), amount);
        components.applyPatch(patch);
    }

    /** Observed (HandlerProbe): so much taken out of it, as much as there is. */
    public FluidStack split(int amount) {
        int taken = Math.min(amount, getAmount());
        FluidStack out = copyWithAmount(taken);
        shrink(taken);
        return out;
    }

    /** Observed: all of it taken out. */
    public FluidStack copyAndClear() {
        if (isEmpty()) return EMPTY;
        FluidStack out = copy();
        setAmount(0);
        return out;
    }

    /** Observed: no more than that left of it. */
    public void limitSize(int amount) {
        if (!isEmpty() && getAmount() > amount) setAmount(amount);
    }

    public void applyComponents(net.minecraft.core.component.DataComponentPatch patch) {
        components.applyPatch(patch);
    }

    public void applyComponents(net.minecraft.core.component.DataComponentMap map) {
        components.setAll(map);
    }

    public String getDescriptionId() {
        return getFluidType().getDescriptionId(this);
    }

    public boolean is(java.util.function.Predicate<net.minecraft.core.Holder<Fluid>> predicate) {
        return predicate.test(getFluidHolder());
    }

    public boolean is(net.minecraft.core.HolderSet<Fluid> holders) {
        return holders.contains(getFluidHolder());
    }

    /** Observed: its type's description of it. */
    public net.minecraft.network.chat.Component getHoverName() {
        return getFluidType().getDescription(this);
    }

    public boolean isComponentsPatchEmpty() {
        return getComponentsPatch().isEmpty();
    }

    public boolean is(Fluid fluid) {
        return getFluid() == fluid;
    }

    public boolean is(net.minecraft.core.Holder<Fluid> holder) {
        return is(holder.value());
    }

    public boolean is(FluidType type) {
        return getFluidType() == type;
    }

    public boolean is(net.minecraft.tags.TagKey<Fluid> tag) {
        return getFluidHolder().is(tag);
    }

    public java.util.stream.Stream<net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid>> getTags() {
        return getFluidHolder().tags();
    }

    public net.minecraft.core.Holder<Fluid> getFluidHolder() {
        return getFluid().builtInRegistryHolder();
    }

    /** Observed in a server (`standins --horizon-src`): {amount, id}; an empty stack can't be written. */
    public net.minecraft.nbt.Tag save(net.minecraft.core.HolderLookup.Provider registries) {
        if (isEmpty()) throw new IllegalStateException("Cannot encode empty FluidStack");
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putString("id", String.valueOf(getFluid().horizonId()));
        tag.putInt("amount", getAmount());
        net.minecraft.core.component.DataComponentPatch patch = getComponentsPatch();
        if (!patch.isEmpty()) tag.put("components", net.minecraft.core.component.HorizonComponentCodecs.encode(patch, registries));
        return tag;
    }

    /** Observed: as save, the compound given kept, in a new one (its own entries replaced by the stack's). */
    public net.minecraft.nbt.Tag save(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.nbt.Tag prefix) {
        if (isEmpty()) throw new IllegalStateException("Cannot encode empty FluidStack");
        return CODEC.encode(this, registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), prefix).getOrThrow();
    }

    public net.minecraft.nbt.Tag saveOptional(net.minecraft.core.HolderLookup.Provider registries) {
        return isEmpty() ? new net.minecraft.nbt.CompoundTag() : save(registries);
    }

    /** Observed: CODEC's reading, or its partial one when it can't be read whole (components left out), what was wrong logged. */
    public static java.util.Optional<FluidStack> parse(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.nbt.Tag tag) {
        return CODEC.parse(registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag)
                .resultOrPartial(why -> LOGGER.error("Tried to load invalid fluid: '{}'", why));
    }

    public static FluidStack parseOptional(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.nbt.CompoundTag tag) {
        return tag.isEmpty() ? EMPTY : parse(registries, tag).orElse(EMPTY);
    }

    @Override
    public String toString() {
        return getAmount() + " " + getFluid().horizonId();
    }
}
