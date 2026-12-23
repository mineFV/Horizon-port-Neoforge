package com.example.counter;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Counter.MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CounterBlockEntity>> COUNTER =
            TYPES.register("counter", () -> BlockEntityType.Builder.of(CounterBlockEntity::new, ModBlocks.COUNTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PusherBlockEntity>> PUSHER =
            TYPES.register("pusher", () -> BlockEntityType.Builder.of(PusherBlockEntity::new, ModBlocks.PUSHER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpBlockEntity>> PUMP =
            TYPES.register("pump", () -> BlockEntityType.Builder.of(PumpBlockEntity::new, ModBlocks.PUMP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DialBlockEntity>> DIAL =
            TYPES.register("dial", () -> BlockEntityType.Builder.of(DialBlockEntity::new, ModBlocks.DIAL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PileBlockEntity>> PILE =
            TYPES.register("pile", () -> BlockEntityType.Builder.of(PileBlockEntity::new, ModBlocks.PILE.get()).build(null));

    private ModBlockEntities() {}
}
