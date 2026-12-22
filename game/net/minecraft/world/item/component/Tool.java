package net.minecraft.world.item.component;

import java.util.List;
import java.util.Optional;

/**
 * The stand-in for the game's Tool component: its rules, default speed and damage per block, a record (observed:
 * ToolProbe). What a rule matches isn't modelled (a holder set's contents): a speed or a drop asked refuses.
 */
public record Tool(List<Rule> rules, float defaultMiningSpeed, int damagePerBlock) {
    /** Made, not run: HorizonCodecs.game and the network's HorizonStreamCodecs refuse when they run. */
    public static final com.mojang.serialization.Codec<Tool> CODEC = com.mojang.serialization.HorizonCodecs.game("Tool.CODEC");
    public static final net.minecraft.network.codec.StreamCodec<Object, Tool> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("Tool.STREAM_CODEC");

    /** A tool kept as a stack had it (HorizonCarried.Unread) answers neither of the next two. */
    private void told() {
        if (!rules.isEmpty()) rules.get(0);
    }

    @Override
    public float defaultMiningSpeed() {
        told();
        return defaultMiningSpeed;
    }

    @Override
    public int damagePerBlock() {
        told();
        return damagePerBlock;
    }

    public float getMiningSpeed(net.minecraft.world.level.block.state.BlockState state) {
        throw new UnsupportedOperationException("a tool's speed on a block isn't modelled (horizon-port-neoforge)");
    }

    public boolean isCorrectForDrops(net.minecraft.world.level.block.state.BlockState state) {
        throw new UnsupportedOperationException("whether a tool drops a block isn't modelled (horizon-port-neoforge)");
    }

    /** A rule: the blocks it is for, the speed on them and whether they drop, when it says (a record). */
    public record Rule(net.minecraft.core.HolderSet blocks, Optional<Float> speed, Optional<Boolean> correctForDrops) {
        public static final com.mojang.serialization.Codec<Rule> CODEC = com.mojang.serialization.HorizonCodecs.game("Tool$Rule.CODEC");
        public static final net.minecraft.network.codec.StreamCodec<Object, Rule> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("Tool$Rule.STREAM_CODEC");

        /** Observed: the tag's named set of the blocks' registry, no speed, no drop (ToolProbe). */
        public static Rule deniesDrops(net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> tag) {
            return new Rule(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOrCreateTag(tag), Optional.empty(), Optional.of(false));
        }
    }
}
