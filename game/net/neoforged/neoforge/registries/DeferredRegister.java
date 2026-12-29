package net.neoforged.neoforge.registries;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;

/**
 * The stand-in for NeoForge's DeferredRegister: what a mod registers, under its namespace, in HorizonRegistries.
 * Values are made when first asked for, not when the mod's bus says so.
 */
public class DeferredRegister<T> {
    private final ResourceKey<?> registryKey;
    private final String namespace;
    private final java.util.Set<DeferredHolder<T, ? extends T>> entries = new java.util.LinkedHashSet<>();
    private final java.util.Set<DeferredHolder<T, ? extends T>> entriesView = java.util.Collections.unmodifiableSet(entries);

    protected DeferredRegister(ResourceKey<?> registryKey, String namespace) {
        this.registryKey = registryKey;
        this.namespace = namespace;
    }

    public static <T> DeferredRegister<T> create(ResourceKey<?> registryKey, String namespace) {
        return new DeferredRegister<>(registryKey, namespace);
    }

    public static <T> DeferredRegister<T> create(net.minecraft.core.Registry<T> registry, String namespace) {
        return new DeferredRegister<>(registry.key(), namespace);
    }

    public static <B> DeferredRegister<B> create(ResourceLocation registryName, String namespace) {
        return new DeferredRegister<>(ResourceKey.createRegistryKey(registryName), namespace);
    }

    public static Items createItems(String namespace) {
        return new Items(namespace);
    }

    public static Blocks createBlocks(String namespace) {
        return new Blocks(namespace);
    }

    public static DataComponents createDataComponents(ResourceKey<net.minecraft.core.Registry<net.minecraft.core.component.DataComponentType<?>>> registryKey, String namespace) {
        return new DataComponents(registryKey, namespace);
    }

    @Deprecated
    public static DataComponents createDataComponents(String namespace) {
        return new DataComponents(Registries.DATA_COMPONENT_TYPE, namespace);
    }

    public ResourceLocation getRegistryName() {
        return registryKey.location();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public net.minecraft.tags.TagKey<T> createTagKey(String path) {
        return createTagKey(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public net.minecraft.tags.TagKey<T> createTagKey(ResourceLocation location) {
        return net.minecraft.tags.TagKey.create((ResourceKey) registryKey, location);
    }

    /**
     * Observed: the value is made by func, given its id, when first asked for (in the game, when the registry is
     * filled); the holder is made before a name registered twice is refused.
     */
    public <I extends T> DeferredHolder<T, I> register(String name, Function<ResourceLocation, ? extends I> func) {
        java.util.Objects.requireNonNull(name);
        java.util.Objects.requireNonNull(func);
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, name);
        DeferredHolder<T, I> holder = createHolder(registryKey, id);
        if (!entries.add(holder)) throw new IllegalArgumentException("Duplicate registration " + name);
        HorizonRegistries.add(holder.getKey(), () -> func.apply(id));
        return holder;
    }

    /** Observed: hands on to register by a function, which a subclass overriding that one sees. */
    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
        return register(name, id -> supplier.get());
    }

    protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<?> registryKey, ResourceLocation key) {
        return DeferredHolder.create(registryKey, key);
    }

    /**
     * Its values are made when first asked for, whatever the bus; its place among the registers of its registry is told
     * here: a registry holds what each attached one registered in the order they were attached (observed, DataMapProbe).
     */
    public void register(IEventBus bus) {
        HorizonRegistries.attached(this);
    }

    /**
     * An old id for a new one: observed in a server (probe/BlockItemProbe.java, aliases), the registry's lookups don't
     * follow it (the old id gives a defaulted registry's default, and nothing else); what NeoForge does with it (the
     * ids of saved data) is Horizon's, so it changes nothing here.
     */
    public void addAlias(ResourceLocation from, ResourceLocation to) {}

    /** Observed: what it registered, in that order, as a set that can't be changed: the same view each time. */
    public java.util.Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return entriesView;
    }

    public ResourceKey<?> getRegistryKey() {
        return registryKey;
    }

    public String getNamespace() {
        return namespace;
    }

    /** The stand-in for DeferredRegister.Items: items, and those of blocks, made in short (its documentation). */
    public static class Items extends DeferredRegister<net.minecraft.world.item.Item> {
        protected Items(String namespace) {
            super(Registries.ITEM, namespace);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <I extends net.minecraft.world.item.Item> DeferredItem<I> register(String name, Function<ResourceLocation, ? extends I> func) {
            return (DeferredItem<I>) super.register(name, func);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <I extends net.minecraft.world.item.Item> DeferredItem<I> register(String name, Supplier<? extends I> supplier) {
            return (DeferredItem<I>) super.register(name, supplier);
        }

        public DeferredItem<net.minecraft.world.item.BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, net.minecraft.world.item.Item.Properties properties) {
            return this.register(name, key -> new net.minecraft.world.item.BlockItem(block.get(), properties));
        }

        public DeferredItem<net.minecraft.world.item.BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
            return registerSimpleBlockItem(name, block, new net.minecraft.world.item.Item.Properties());
        }

        public DeferredItem<net.minecraft.world.item.BlockItem> registerSimpleBlockItem(net.minecraft.core.Holder<Block> block, net.minecraft.world.item.Item.Properties properties) {
            return registerSimpleBlockItem(block.unwrapKey().orElseThrow().location().getPath(), block::value, properties);
        }

        public DeferredItem<net.minecraft.world.item.BlockItem> registerSimpleBlockItem(net.minecraft.core.Holder<Block> block) {
            return registerSimpleBlockItem(block, new net.minecraft.world.item.Item.Properties());
        }

        public <I extends net.minecraft.world.item.Item> DeferredItem<I> registerItem(String name, Function<net.minecraft.world.item.Item.Properties, ? extends I> func, net.minecraft.world.item.Item.Properties props) {
            return this.register(name, () -> func.apply(props));
        }

        public <I extends net.minecraft.world.item.Item> DeferredItem<I> registerItem(String name, Function<net.minecraft.world.item.Item.Properties, ? extends I> func) {
            return registerItem(name, func, new net.minecraft.world.item.Item.Properties());
        }

        public DeferredItem<net.minecraft.world.item.Item> registerSimpleItem(String name, net.minecraft.world.item.Item.Properties props) {
            return registerItem(name, net.minecraft.world.item.Item::new, props);
        }

        public DeferredItem<net.minecraft.world.item.Item> registerSimpleItem(String name) {
            return registerItem(name, net.minecraft.world.item.Item::new, new net.minecraft.world.item.Item.Properties());
        }

        @Override
        protected <I extends net.minecraft.world.item.Item> DeferredItem<I> createHolder(ResourceKey<?> registryKey, ResourceLocation key) {
            return DeferredItem.createItem(ResourceKey.create(registryKey, key));
        }
    }

    /** The stand-in for DeferredRegister.DataComponents: a type of component made as its builder is told. */
    public static class DataComponents extends DeferredRegister<net.minecraft.core.component.DataComponentType<?>> {
        protected DataComponents(ResourceKey<?> registryKey, String namespace) {
            super(registryKey, namespace);
        }

        public <D> DeferredHolder<net.minecraft.core.component.DataComponentType<?>, net.minecraft.core.component.DataComponentType<D>> registerComponentType(String name,
                java.util.function.UnaryOperator<net.minecraft.core.component.DataComponentType.Builder<D>> builder) {
            return this.register(name, () -> builder.apply(net.minecraft.core.component.DataComponentType.builder()).build());
        }
    }

    /** The stand-in for DeferredRegister.Blocks. */
    public static class Blocks extends DeferredRegister<Block> {
        protected Blocks(String namespace) {
            super(Registries.BLOCK, namespace);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <B extends Block> DeferredBlock<B> register(String name, Function<ResourceLocation, ? extends B> func) {
            return (DeferredBlock<B>) super.register(name, func);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> supplier) {
            return (DeferredBlock<B>) super.register(name, supplier);
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<net.minecraft.world.level.block.state.BlockBehaviour.Properties, ? extends B> func,
                net.minecraft.world.level.block.state.BlockBehaviour.Properties props) {
            return this.register(name, () -> func.apply(props));
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<net.minecraft.world.level.block.state.BlockBehaviour.Properties, ? extends B> func) {
            return registerBlock(name, func, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
        }

        public DeferredBlock<Block> registerSimpleBlock(String name, net.minecraft.world.level.block.state.BlockBehaviour.Properties props) {
            return registerBlock(name, Block::new, props);
        }

        public DeferredBlock<Block> registerSimpleBlock(String name) {
            return registerSimpleBlock(name, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
        }

        @Override
        protected <I extends Block> DeferredBlock<I> createHolder(ResourceKey<?> registryKey, ResourceLocation key) {
            return DeferredBlock.createBlock(ResourceKey.create(registryKey, key));
        }
    }
}
