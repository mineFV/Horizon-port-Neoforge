package net.minecraft.world.level.block.state.properties;

/** The stand-in for the game's WoodType, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public record WoodType(String name, BlockSetType setType, net.minecraft.world.level.block.SoundType soundType, net.minecraft.world.level.block.SoundType hangingSignSoundType, net.minecraft.sounds.SoundEvent fenceGateClose,
        net.minecraft.sounds.SoundEvent fenceGateOpen) {
    private static final java.util.Map<String, WoodType> TYPES = new java.util.LinkedHashMap<>();
    public static final com.mojang.serialization.Codec<WoodType> CODEC = com.mojang.serialization.Codec.STRING.xmap(TYPES::get, WoodType::name);
    public static final WoodType OAK = register(new WoodType("oak", net.minecraft.world.level.block.state.properties.BlockSetType.OAK, net.minecraft.world.level.block.SoundType.WOOD, net.minecraft.world.level.block.SoundType.HANGING_SIGN, net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN));
    public static final WoodType SPRUCE = register(new WoodType("spruce", net.minecraft.world.level.block.state.properties.BlockSetType.SPRUCE, net.minecraft.world.level.block.SoundType.WOOD, net.minecraft.world.level.block.SoundType.HANGING_SIGN, net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN));
    public static final WoodType BIRCH = register(new WoodType("birch", net.minecraft.world.level.block.state.properties.BlockSetType.BIRCH, net.minecraft.world.level.block.SoundType.WOOD, net.minecraft.world.level.block.SoundType.HANGING_SIGN, net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN));
    public static final WoodType ACACIA = register(new WoodType("acacia", net.minecraft.world.level.block.state.properties.BlockSetType.ACACIA, net.minecraft.world.level.block.SoundType.WOOD, net.minecraft.world.level.block.SoundType.HANGING_SIGN, net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN));
    public static final WoodType CHERRY = register(new WoodType("cherry", net.minecraft.world.level.block.state.properties.BlockSetType.CHERRY, net.minecraft.world.level.block.SoundType.CHERRY_WOOD, net.minecraft.world.level.block.SoundType.CHERRY_WOOD_HANGING_SIGN, net.minecraft.sounds.SoundEvents.CHERRY_WOOD_FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.CHERRY_WOOD_FENCE_GATE_OPEN));
    public static final WoodType JUNGLE = register(new WoodType("jungle", net.minecraft.world.level.block.state.properties.BlockSetType.JUNGLE, net.minecraft.world.level.block.SoundType.WOOD, net.minecraft.world.level.block.SoundType.HANGING_SIGN, net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN));
    public static final WoodType DARK_OAK = register(new WoodType("dark_oak", net.minecraft.world.level.block.state.properties.BlockSetType.DARK_OAK, net.minecraft.world.level.block.SoundType.WOOD, net.minecraft.world.level.block.SoundType.HANGING_SIGN, net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN));
    public static final WoodType CRIMSON = register(new WoodType("crimson", net.minecraft.world.level.block.state.properties.BlockSetType.CRIMSON, net.minecraft.world.level.block.SoundType.NETHER_WOOD, net.minecraft.world.level.block.SoundType.NETHER_WOOD_HANGING_SIGN, net.minecraft.sounds.SoundEvents.NETHER_WOOD_FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.NETHER_WOOD_FENCE_GATE_OPEN));
    public static final WoodType WARPED = register(new WoodType("warped", net.minecraft.world.level.block.state.properties.BlockSetType.WARPED, net.minecraft.world.level.block.SoundType.NETHER_WOOD, net.minecraft.world.level.block.SoundType.NETHER_WOOD_HANGING_SIGN, net.minecraft.sounds.SoundEvents.NETHER_WOOD_FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.NETHER_WOOD_FENCE_GATE_OPEN));
    public static final WoodType MANGROVE = register(new WoodType("mangrove", net.minecraft.world.level.block.state.properties.BlockSetType.MANGROVE, net.minecraft.world.level.block.SoundType.WOOD, net.minecraft.world.level.block.SoundType.HANGING_SIGN, net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN));
    public static final WoodType BAMBOO = register(new WoodType("bamboo", net.minecraft.world.level.block.state.properties.BlockSetType.BAMBOO, net.minecraft.world.level.block.SoundType.BAMBOO_WOOD, net.minecraft.world.level.block.SoundType.BAMBOO_WOOD_HANGING_SIGN, net.minecraft.sounds.SoundEvents.BAMBOO_WOOD_FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.BAMBOO_WOOD_FENCE_GATE_OPEN));

    /** As oak is (observed: KindProbe). */
    public WoodType(String name, BlockSetType setType) {
        this(name, setType, net.minecraft.world.level.block.SoundType.WOOD, net.minecraft.world.level.block.SoundType.HANGING_SIGN, net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN);
    }

    public static WoodType register(WoodType woodType) {
        TYPES.put(woodType.name(), woodType);
        return woodType;
    }

    public static java.util.stream.Stream<WoodType> values() {
        return TYPES.values().stream();
    }

    /** Not the game's: the one of a name. */
    public static WoodType horizonOf(String name) {
        return TYPES.get(name);
    }
}
