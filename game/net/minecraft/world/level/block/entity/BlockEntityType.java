package net.minecraft.world.level.block.entity;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's BlockEntityType: what makes its block entities, and on which blocks. The game's own, each with its blocks (observed: essais' explore BlockEntityTypes); those it is known here how to make are made. */
public class BlockEntityType<T extends BlockEntity> {
    /** The game's own by their ids: before the constants, which fill it. */
    private static final java.util.Map<net.minecraft.resources.ResourceLocation, BlockEntityType<?>> HORIZON = new java.util.HashMap<>();
    public static final BlockEntityType<FurnaceBlockEntity> FURNACE = horizon("furnace", FurnaceBlockEntity::new, "furnace");
    public static final BlockEntityType<ChestBlockEntity> CHEST = horizon("chest", ChestBlockEntity::new, "chest");
    public static final BlockEntityType<TrappedChestBlockEntity> TRAPPED_CHEST = horizon("trapped_chest", TrappedChestBlockEntity::new, "trapped_chest");
    public static final BlockEntityType<?> ENDER_CHEST = horizon("ender_chest", null, "ender_chest");
    public static final BlockEntityType<?> JUKEBOX = horizon("jukebox", null, "jukebox");
    public static final BlockEntityType<DispenserBlockEntity> DISPENSER = horizon("dispenser", DispenserBlockEntity::new, "dispenser");
    public static final BlockEntityType<DropperBlockEntity> DROPPER = horizon("dropper", DropperBlockEntity::new, "dropper");
    public static final BlockEntityType<?> SIGN = horizon("sign", null, "acacia_sign,acacia_wall_sign,bamboo_sign,bamboo_wall_sign,birch_sign,birch_wall_sign,cherry_sign,cherry_wall_sign,crimson_sign,crimson_wall_sign,dark_oak_sign,dark_oak_wall_sign,jungle_sign,jungle_wall_sign,mangrove_sign,mangrove_wall_sign,oak_sign,oak_wall_sign,spruce_sign,spruce_wall_sign,warped_sign,warped_wall_sign");
    public static final BlockEntityType<?> HANGING_SIGN = horizon("hanging_sign", null, "acacia_hanging_sign,acacia_wall_hanging_sign,bamboo_hanging_sign,bamboo_wall_hanging_sign,birch_hanging_sign,birch_wall_hanging_sign,cherry_hanging_sign,cherry_wall_hanging_sign,crimson_hanging_sign,crimson_wall_hanging_sign,dark_oak_hanging_sign,dark_oak_wall_hanging_sign,jungle_hanging_sign,jungle_wall_hanging_sign,mangrove_hanging_sign,mangrove_wall_hanging_sign,oak_hanging_sign,oak_wall_hanging_sign,spruce_hanging_sign,spruce_wall_hanging_sign,warped_hanging_sign,warped_wall_hanging_sign");
    public static final BlockEntityType<?> MOB_SPAWNER = horizon("mob_spawner", null, "spawner");
    public static final BlockEntityType<?> PISTON = horizon("piston", null, "moving_piston");
    public static final BlockEntityType<?> BREWING_STAND = horizon("brewing_stand", null, "brewing_stand");
    public static final BlockEntityType<?> ENCHANTING_TABLE = horizon("enchanting_table", null, "enchanting_table");
    public static final BlockEntityType<?> END_PORTAL = horizon("end_portal", null, "end_portal");
    public static final BlockEntityType<?> BEACON = horizon("beacon", null, "beacon");
    public static final BlockEntityType<?> SKULL = horizon("skull", null, "creeper_head,creeper_wall_head,dragon_head,dragon_wall_head,piglin_head,piglin_wall_head,player_head,player_wall_head,skeleton_skull,skeleton_wall_skull,wither_skeleton_skull,wither_skeleton_wall_skull,zombie_head,zombie_wall_head");
    public static final BlockEntityType<?> DAYLIGHT_DETECTOR = horizon("daylight_detector", null, "daylight_detector");
    public static final BlockEntityType<HopperBlockEntity> HOPPER = horizon("hopper", HopperBlockEntity::new, "hopper");
    public static final BlockEntityType<?> COMPARATOR = horizon("comparator", null, "comparator");
    public static final BlockEntityType<?> BANNER = horizon("banner", null, "black_banner,black_wall_banner,blue_banner,blue_wall_banner,brown_banner,brown_wall_banner,cyan_banner,cyan_wall_banner,gray_banner,gray_wall_banner,green_banner,green_wall_banner,light_blue_banner,light_blue_wall_banner,light_gray_banner,light_gray_wall_banner,lime_banner,lime_wall_banner,magenta_banner,magenta_wall_banner,orange_banner,orange_wall_banner,pink_banner,pink_wall_banner,purple_banner,purple_wall_banner,red_banner,red_wall_banner,white_banner,white_wall_banner,yellow_banner,yellow_wall_banner");
    public static final BlockEntityType<?> STRUCTURE_BLOCK = horizon("structure_block", null, "structure_block");
    public static final BlockEntityType<?> END_GATEWAY = horizon("end_gateway", null, "end_gateway");
    public static final BlockEntityType<?> COMMAND_BLOCK = horizon("command_block", null, "chain_command_block,command_block,repeating_command_block");
    public static final BlockEntityType<?> SHULKER_BOX = horizon("shulker_box", null, "black_shulker_box,blue_shulker_box,brown_shulker_box,cyan_shulker_box,gray_shulker_box,green_shulker_box,light_blue_shulker_box,light_gray_shulker_box,lime_shulker_box,magenta_shulker_box,orange_shulker_box,pink_shulker_box,purple_shulker_box,red_shulker_box,shulker_box,white_shulker_box,yellow_shulker_box");
    public static final BlockEntityType<?> BED = horizon("bed", null, "black_bed,blue_bed,brown_bed,cyan_bed,gray_bed,green_bed,light_blue_bed,light_gray_bed,lime_bed,magenta_bed,orange_bed,pink_bed,purple_bed,red_bed,white_bed,yellow_bed");
    public static final BlockEntityType<?> CONDUIT = horizon("conduit", null, "conduit");
    public static final BlockEntityType<BarrelBlockEntity> BARREL = horizon("barrel", BarrelBlockEntity::new, "barrel");
    public static final BlockEntityType<SmokerBlockEntity> SMOKER = horizon("smoker", SmokerBlockEntity::new, "smoker");
    public static final BlockEntityType<BlastFurnaceBlockEntity> BLAST_FURNACE = horizon("blast_furnace", BlastFurnaceBlockEntity::new, "blast_furnace");
    public static final BlockEntityType<?> LECTERN = horizon("lectern", null, "lectern");
    public static final BlockEntityType<?> BELL = horizon("bell", null, "bell");
    public static final BlockEntityType<?> JIGSAW = horizon("jigsaw", null, "jigsaw");
    public static final BlockEntityType<?> CAMPFIRE = horizon("campfire", null, "campfire,soul_campfire");
    public static final BlockEntityType<?> BEEHIVE = horizon("beehive", null, "bee_nest,beehive");
    public static final BlockEntityType<?> SCULK_SENSOR = horizon("sculk_sensor", null, "sculk_sensor");
    public static final BlockEntityType<?> CALIBRATED_SCULK_SENSOR = horizon("calibrated_sculk_sensor", null, "calibrated_sculk_sensor");
    public static final BlockEntityType<?> SCULK_CATALYST = horizon("sculk_catalyst", null, "sculk_catalyst");
    public static final BlockEntityType<?> SCULK_SHRIEKER = horizon("sculk_shrieker", null, "sculk_shrieker");
    public static final BlockEntityType<?> CHISELED_BOOKSHELF = horizon("chiseled_bookshelf", null, "chiseled_bookshelf");
    public static final BlockEntityType<?> BRUSHABLE_BLOCK = horizon("brushable_block", null, "suspicious_gravel,suspicious_sand");
    public static final BlockEntityType<?> DECORATED_POT = horizon("decorated_pot", null, "decorated_pot");
    public static final BlockEntityType<?> CRAFTER = horizon("crafter", null, "crafter");
    public static final BlockEntityType<?> TRIAL_SPAWNER = horizon("trial_spawner", null, "trial_spawner");
    public static final BlockEntityType<?> VAULT = horizon("vault", null, "vault");

    /** Not the game's: one of its own: made with its blocks when they are first asked. */
    private static <T extends BlockEntity> BlockEntityType<T> horizon(String id, BlockEntitySupplier<? extends T> factory, String blocks) {
        BlockEntityType<T> type = new BlockEntityType<>(factory, null, null);
        type.horizonId = net.minecraft.resources.ResourceLocation.withDefaultNamespace(id);
        type.horizonBlocks = blocks;
        HORIZON.put(type.horizonId, type);
        return type;
    }

    /** Not the game's: one of its own, by its id; null when there is none. */
    public static BlockEntityType<?> horizonOf(net.minecraft.resources.ResourceLocation id) {
        return HORIZON.get(id);
    }

    private net.minecraft.resources.ResourceLocation horizonId;
    private String horizonBlocks;

    private final BlockEntitySupplier<? extends T> factory;
    private Set<Block> validBlocks;

    public BlockEntityType(BlockEntitySupplier<? extends T> factory, Set<Block> validBlocks, com.mojang.datafixers.types.Type<?> dataType) {
        this.factory = factory;
        this.validBlocks = validBlocks;
    }

    public T create(BlockPos pos, BlockState state) {
        if (factory == null) throw new UnsupportedOperationException("a block entity of the game's kind " + horizonId + " isn't made here (horizon-port-neoforge)");
        return factory.create(pos, state);
    }

    private net.minecraft.core.Holder.Reference<BlockEntityType<?>> holder;

    /** Its holder in its registry, one object, by the id it is registered under. */
    public net.minecraft.core.Holder.Reference<BlockEntityType<?>> builtInRegistryHolder() {
        if (holder == null) {
            net.minecraft.resources.ResourceLocation id = horizonId != null ? horizonId : net.neoforged.neoforge.registries.HorizonRegistries.idOf(this);
            if (id == null) throw new IllegalStateException("this block entity type isn't registered");
            holder = net.neoforged.neoforge.registries.HorizonRegistries.holder(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, id), this);
        }
        return holder;
    }

    public Set<Block> getValidBlocks() {
        if (validBlocks == null) {
            Set<Block> blocks = new java.util.HashSet<>();
            for (String id : horizonBlocks.split(",")) blocks.add(net.neoforged.neoforge.registries.HorizonRegistries.block("minecraft:" + id));
            validBlocks = blocks;
        }
        return validBlocks;
    }

    public boolean isValid(BlockState state) {
        return getValidBlocks().contains(state.getBlock());
    }

    /** Not the game's: its id, of the game's own ones; null for a mod's. */
    public net.minecraft.resources.ResourceLocation horizonId() {
        return horizonId;
    }

    /** The stand-in for BlockEntityType.Builder. */
    public static final class Builder<T extends BlockEntity> {
        private final BlockEntitySupplier<? extends T> factory;
        private final Set<Block> validBlocks;

        private Builder(BlockEntitySupplier<? extends T> factory, Set<Block> validBlocks) {
            this.factory = factory;
            this.validBlocks = validBlocks;
        }

        public static <T extends BlockEntity> Builder<T> of(BlockEntitySupplier<? extends T> factory, Block... validBlocks) {
            return new Builder<>(factory, Set.of(validBlocks));
        }

        public BlockEntityType<T> build(com.mojang.datafixers.types.Type<?> dataType) {
            return new BlockEntityType<>(factory, validBlocks, dataType);
        }
    }

    /** The stand-in for BlockEntityType.BlockEntitySupplier. */
    @FunctionalInterface
    public interface BlockEntitySupplier<T extends BlockEntity> {
        T create(BlockPos pos, BlockState state);
    }
}
