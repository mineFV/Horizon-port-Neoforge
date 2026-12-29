package net.minecraft.world.level.block;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * The stand-in for the game's SoundType: a block's volume, pitch and sounds (breaking, stepping, placing, hitting,
 * falling); the game's, observed in a server (essais' explore SoundTypes), those a mod names alone going with its
 * translation (Library.named).
 */
public class SoundType {
    public static final SoundType EMPTY = named("1.0 1.0 intentionally_empty intentionally_empty intentionally_empty intentionally_empty intentionally_empty");
    public static final SoundType WOOD = named("1.0 1.0 block.wood.break block.wood.step block.wood.place block.wood.hit block.wood.fall");
    public static final SoundType GRAVEL = named("1.0 1.0 block.gravel.break block.gravel.step block.gravel.place block.gravel.hit block.gravel.fall");
    public static final SoundType GRASS = named("1.0 1.0 block.grass.break block.grass.step block.grass.place block.grass.hit block.grass.fall");
    public static final SoundType LILY_PAD = named("1.0 1.0 block.big_dripleaf.break block.big_dripleaf.step block.lily_pad.place block.big_dripleaf.hit block.big_dripleaf.fall");
    public static final SoundType STONE = named("1.0 1.0 block.stone.break block.stone.step block.stone.place block.stone.hit block.stone.fall");
    public static final SoundType METAL = named("1.0 1.5 block.metal.break block.metal.step block.metal.place block.metal.hit block.metal.fall");
    public static final SoundType GLASS = named("1.0 1.0 block.glass.break block.glass.step block.glass.place block.glass.hit block.glass.fall");
    public static final SoundType WOOL = named("1.0 1.0 block.wool.break block.wool.step block.wool.place block.wool.hit block.wool.fall");
    public static final SoundType SAND = named("1.0 1.0 block.sand.break block.sand.step block.sand.place block.sand.hit block.sand.fall");
    public static final SoundType SNOW = named("1.0 1.0 block.snow.break block.snow.step block.snow.place block.snow.hit block.snow.fall");
    public static final SoundType POWDER_SNOW = named("1.0 1.0 block.powder_snow.break block.powder_snow.step block.powder_snow.place block.powder_snow.hit block.powder_snow.fall");
    public static final SoundType LADDER = named("1.0 1.0 block.ladder.break block.ladder.step block.ladder.place block.ladder.hit block.ladder.fall");
    public static final SoundType ANVIL = named("0.3 1.0 block.anvil.break block.anvil.step block.anvil.place block.anvil.hit block.anvil.fall");
    public static final SoundType SLIME_BLOCK = named("1.0 1.0 block.slime_block.break block.slime_block.step block.slime_block.place block.slime_block.hit block.slime_block.fall");
    public static final SoundType HONEY_BLOCK = named("1.0 1.0 block.honey_block.break block.honey_block.step block.honey_block.place block.honey_block.hit block.honey_block.fall");
    public static final SoundType WET_GRASS = named("1.0 1.0 block.wet_grass.break block.wet_grass.step block.wet_grass.place block.wet_grass.hit block.wet_grass.fall");
    public static final SoundType CORAL_BLOCK = named("1.0 1.0 block.coral_block.break block.coral_block.step block.coral_block.place block.coral_block.hit block.coral_block.fall");
    public static final SoundType BAMBOO = named("1.0 1.0 block.bamboo.break block.bamboo.step block.bamboo.place block.bamboo.hit block.bamboo.fall");
    public static final SoundType BAMBOO_SAPLING = named("1.0 1.0 block.bamboo_sapling.break block.bamboo.step block.bamboo_sapling.place block.bamboo_sapling.hit block.bamboo.fall");
    public static final SoundType SCAFFOLDING = named("1.0 1.0 block.scaffolding.break block.scaffolding.step block.scaffolding.place block.scaffolding.hit block.scaffolding.fall");
    public static final SoundType SWEET_BERRY_BUSH = named("1.0 1.0 block.sweet_berry_bush.break block.grass.step block.sweet_berry_bush.place block.grass.hit block.grass.fall");
    public static final SoundType CROP = named("1.0 1.0 block.crop.break block.grass.step item.crop.plant block.grass.hit block.grass.fall");
    public static final SoundType HARD_CROP = named("1.0 1.0 block.wood.break block.wood.step item.crop.plant block.wood.hit block.wood.fall");
    public static final SoundType VINE = named("1.0 1.0 block.vine.break block.vine.step block.vine.place block.vine.hit block.vine.fall");
    public static final SoundType NETHER_WART = named("1.0 1.0 block.nether_wart.break block.stone.step item.nether_wart.plant block.stone.hit block.stone.fall");
    public static final SoundType LANTERN = named("1.0 1.0 block.lantern.break block.lantern.step block.lantern.place block.lantern.hit block.lantern.fall");
    public static final SoundType STEM = named("1.0 1.0 block.stem.break block.stem.step block.stem.place block.stem.hit block.stem.fall");
    public static final SoundType NYLIUM = named("1.0 1.0 block.nylium.break block.nylium.step block.nylium.place block.nylium.hit block.nylium.fall");
    public static final SoundType FUNGUS = named("1.0 1.0 block.fungus.break block.fungus.step block.fungus.place block.fungus.hit block.fungus.fall");
    public static final SoundType ROOTS = named("1.0 1.0 block.roots.break block.roots.step block.roots.place block.roots.hit block.roots.fall");
    public static final SoundType SHROOMLIGHT = named("1.0 1.0 block.shroomlight.break block.shroomlight.step block.shroomlight.place block.shroomlight.hit block.shroomlight.fall");
    public static final SoundType WEEPING_VINES = named("1.0 1.0 block.weeping_vines.break block.weeping_vines.step block.weeping_vines.place block.weeping_vines.hit block.weeping_vines.fall");
    public static final SoundType TWISTING_VINES = named("1.0 0.5 block.weeping_vines.break block.weeping_vines.step block.weeping_vines.place block.weeping_vines.hit block.weeping_vines.fall");
    public static final SoundType SOUL_SAND = named("1.0 1.0 block.soul_sand.break block.soul_sand.step block.soul_sand.place block.soul_sand.hit block.soul_sand.fall");
    public static final SoundType SOUL_SOIL = named("1.0 1.0 block.soul_soil.break block.soul_soil.step block.soul_soil.place block.soul_soil.hit block.soul_soil.fall");
    public static final SoundType BASALT = named("1.0 1.0 block.basalt.break block.basalt.step block.basalt.place block.basalt.hit block.basalt.fall");
    public static final SoundType WART_BLOCK = named("1.0 1.0 block.wart_block.break block.wart_block.step block.wart_block.place block.wart_block.hit block.wart_block.fall");
    public static final SoundType NETHERRACK = named("1.0 1.0 block.netherrack.break block.netherrack.step block.netherrack.place block.netherrack.hit block.netherrack.fall");
    public static final SoundType NETHER_BRICKS = named("1.0 1.0 block.nether_bricks.break block.nether_bricks.step block.nether_bricks.place block.nether_bricks.hit block.nether_bricks.fall");
    public static final SoundType NETHER_SPROUTS = named("1.0 1.0 block.nether_sprouts.break block.nether_sprouts.step block.nether_sprouts.place block.nether_sprouts.hit block.nether_sprouts.fall");
    public static final SoundType NETHER_ORE = named("1.0 1.0 block.nether_ore.break block.nether_ore.step block.nether_ore.place block.nether_ore.hit block.nether_ore.fall");
    public static final SoundType BONE_BLOCK = named("1.0 1.0 block.bone_block.break block.bone_block.step block.bone_block.place block.bone_block.hit block.bone_block.fall");
    public static final SoundType NETHERITE_BLOCK = named("1.0 1.0 block.netherite_block.break block.netherite_block.step block.netherite_block.place block.netherite_block.hit block.netherite_block.fall");
    public static final SoundType ANCIENT_DEBRIS = named("1.0 1.0 block.ancient_debris.break block.ancient_debris.step block.ancient_debris.place block.ancient_debris.hit block.ancient_debris.fall");
    public static final SoundType LODESTONE = named("1.0 1.0 block.lodestone.break block.lodestone.step block.lodestone.place block.lodestone.hit block.lodestone.fall");
    public static final SoundType CHAIN = named("1.0 1.0 block.chain.break block.chain.step block.chain.place block.chain.hit block.chain.fall");
    public static final SoundType NETHER_GOLD_ORE = named("1.0 1.0 block.nether_gold_ore.break block.nether_gold_ore.step block.nether_gold_ore.place block.nether_gold_ore.hit block.nether_gold_ore.fall");
    public static final SoundType GILDED_BLACKSTONE = named("1.0 1.0 block.gilded_blackstone.break block.gilded_blackstone.step block.gilded_blackstone.place block.gilded_blackstone.hit block.gilded_blackstone.fall");
    public static final SoundType CANDLE = named("1.0 1.0 block.candle.break block.candle.step block.candle.place block.candle.hit block.candle.fall");
    public static final SoundType AMETHYST = named("1.0 1.0 block.amethyst_block.break block.amethyst_block.step block.amethyst_block.place block.amethyst_block.hit block.amethyst_block.fall");
    public static final SoundType AMETHYST_CLUSTER = named("1.0 1.0 block.amethyst_cluster.break block.amethyst_cluster.step block.amethyst_cluster.place block.amethyst_cluster.hit block.amethyst_cluster.fall");
    public static final SoundType SMALL_AMETHYST_BUD = named("1.0 1.0 block.small_amethyst_bud.break block.amethyst_cluster.step block.small_amethyst_bud.place block.amethyst_cluster.hit block.amethyst_cluster.fall");
    public static final SoundType MEDIUM_AMETHYST_BUD = named("1.0 1.0 block.medium_amethyst_bud.break block.amethyst_cluster.step block.medium_amethyst_bud.place block.amethyst_cluster.hit block.amethyst_cluster.fall");
    public static final SoundType LARGE_AMETHYST_BUD = named("1.0 1.0 block.large_amethyst_bud.break block.amethyst_cluster.step block.large_amethyst_bud.place block.amethyst_cluster.hit block.amethyst_cluster.fall");
    public static final SoundType TUFF = named("1.0 1.0 block.tuff.break block.tuff.step block.tuff.place block.tuff.hit block.tuff.fall");
    public static final SoundType TUFF_BRICKS = named("1.0 1.0 block.tuff_bricks.break block.tuff_bricks.step block.tuff_bricks.place block.tuff_bricks.hit block.tuff_bricks.fall");
    public static final SoundType POLISHED_TUFF = named("1.0 1.0 block.polished_tuff.break block.polished_tuff.step block.polished_tuff.place block.polished_tuff.hit block.polished_tuff.fall");
    public static final SoundType CALCITE = named("1.0 1.0 block.calcite.break block.calcite.step block.calcite.place block.calcite.hit block.calcite.fall");
    public static final SoundType DRIPSTONE_BLOCK = named("1.0 1.0 block.dripstone_block.break block.dripstone_block.step block.dripstone_block.place block.dripstone_block.hit block.dripstone_block.fall");
    public static final SoundType POINTED_DRIPSTONE = named("1.0 1.0 block.pointed_dripstone.break block.pointed_dripstone.step block.pointed_dripstone.place block.pointed_dripstone.hit block.pointed_dripstone.fall");
    public static final SoundType COPPER = named("1.0 1.0 block.copper.break block.copper.step block.copper.place block.copper.hit block.copper.fall");
    public static final SoundType COPPER_BULB = named("1.0 1.0 block.copper_bulb.break block.copper_bulb.step block.copper_bulb.place block.copper_bulb.hit block.copper_bulb.fall");
    public static final SoundType COPPER_GRATE = named("1.0 1.0 block.copper_grate.break block.copper_grate.step block.copper_grate.place block.copper_grate.hit block.copper_grate.fall");
    public static final SoundType CAVE_VINES = named("1.0 1.0 block.cave_vines.break block.cave_vines.step block.cave_vines.place block.cave_vines.hit block.cave_vines.fall");
    public static final SoundType SPORE_BLOSSOM = named("1.0 1.0 block.spore_blossom.break block.spore_blossom.step block.spore_blossom.place block.spore_blossom.hit block.spore_blossom.fall");
    public static final SoundType AZALEA = named("1.0 1.0 block.azalea.break block.azalea.step block.azalea.place block.azalea.hit block.azalea.fall");
    public static final SoundType FLOWERING_AZALEA = named("1.0 1.0 block.flowering_azalea.break block.flowering_azalea.step block.flowering_azalea.place block.flowering_azalea.hit block.flowering_azalea.fall");
    public static final SoundType MOSS_CARPET = named("1.0 1.0 block.moss_carpet.break block.moss_carpet.step block.moss_carpet.place block.moss_carpet.hit block.moss_carpet.fall");
    public static final SoundType PINK_PETALS = named("1.0 1.0 block.pink_petals.break block.pink_petals.step block.pink_petals.place block.pink_petals.hit block.pink_petals.fall");
    public static final SoundType MOSS = named("1.0 1.0 block.moss.break block.moss.step block.moss.place block.moss.hit block.moss.fall");
    public static final SoundType BIG_DRIPLEAF = named("1.0 1.0 block.big_dripleaf.break block.big_dripleaf.step block.big_dripleaf.place block.big_dripleaf.hit block.big_dripleaf.fall");
    public static final SoundType SMALL_DRIPLEAF = named("1.0 1.0 block.small_dripleaf.break block.small_dripleaf.step block.small_dripleaf.place block.small_dripleaf.hit block.small_dripleaf.fall");
    public static final SoundType ROOTED_DIRT = named("1.0 1.0 block.rooted_dirt.break block.rooted_dirt.step block.rooted_dirt.place block.rooted_dirt.hit block.rooted_dirt.fall");
    public static final SoundType HANGING_ROOTS = named("1.0 1.0 block.hanging_roots.break block.hanging_roots.step block.hanging_roots.place block.hanging_roots.hit block.hanging_roots.fall");
    public static final SoundType AZALEA_LEAVES = named("1.0 1.0 block.azalea_leaves.break block.azalea_leaves.step block.azalea_leaves.place block.azalea_leaves.hit block.azalea_leaves.fall");
    public static final SoundType SCULK_SENSOR = named("1.0 1.0 block.sculk_sensor.break block.sculk_sensor.step block.sculk_sensor.place block.sculk_sensor.hit block.sculk_sensor.fall");
    public static final SoundType SCULK_CATALYST = named("1.0 1.0 block.sculk_catalyst.break block.sculk_catalyst.step block.sculk_catalyst.place block.sculk_catalyst.hit block.sculk_catalyst.fall");
    public static final SoundType SCULK = named("1.0 1.0 block.sculk.break block.sculk.step block.sculk.place block.sculk.hit block.sculk.fall");
    public static final SoundType SCULK_VEIN = named("1.0 1.0 block.sculk_vein.break block.sculk_vein.step block.sculk_vein.place block.sculk_vein.hit block.sculk_vein.fall");
    public static final SoundType SCULK_SHRIEKER = named("1.0 1.0 block.sculk_shrieker.break block.sculk_shrieker.step block.sculk_shrieker.place block.sculk_shrieker.hit block.sculk_shrieker.fall");
    public static final SoundType GLOW_LICHEN = named("1.0 1.0 block.grass.break block.vine.step block.grass.place block.grass.hit block.grass.fall");
    public static final SoundType DEEPSLATE = named("1.0 1.0 block.deepslate.break block.deepslate.step block.deepslate.place block.deepslate.hit block.deepslate.fall");
    public static final SoundType DEEPSLATE_BRICKS = named("1.0 1.0 block.deepslate_bricks.break block.deepslate_bricks.step block.deepslate_bricks.place block.deepslate_bricks.hit block.deepslate_bricks.fall");
    public static final SoundType DEEPSLATE_TILES = named("1.0 1.0 block.deepslate_tiles.break block.deepslate_tiles.step block.deepslate_tiles.place block.deepslate_tiles.hit block.deepslate_tiles.fall");
    public static final SoundType POLISHED_DEEPSLATE = named("1.0 1.0 block.polished_deepslate.break block.polished_deepslate.step block.polished_deepslate.place block.polished_deepslate.hit block.polished_deepslate.fall");
    public static final SoundType FROGLIGHT = named("1.0 1.0 block.froglight.break block.froglight.step block.froglight.place block.froglight.hit block.froglight.fall");
    public static final SoundType FROGSPAWN = named("1.0 1.0 block.frogspawn.break block.frogspawn.step block.frogspawn.place block.frogspawn.hit block.frogspawn.fall");
    public static final SoundType MANGROVE_ROOTS = named("1.0 1.0 block.mangrove_roots.break block.mangrove_roots.step block.mangrove_roots.place block.mangrove_roots.hit block.mangrove_roots.fall");
    public static final SoundType MUDDY_MANGROVE_ROOTS = named("1.0 1.0 block.muddy_mangrove_roots.break block.muddy_mangrove_roots.step block.muddy_mangrove_roots.place block.muddy_mangrove_roots.hit block.muddy_mangrove_roots.fall");
    public static final SoundType MUD = named("1.0 1.0 block.mud.break block.mud.step block.mud.place block.mud.hit block.mud.fall");
    public static final SoundType MUD_BRICKS = named("1.0 1.0 block.mud_bricks.break block.mud_bricks.step block.mud_bricks.place block.mud_bricks.hit block.mud_bricks.fall");
    public static final SoundType PACKED_MUD = named("1.0 1.0 block.packed_mud.break block.packed_mud.step block.packed_mud.place block.packed_mud.hit block.packed_mud.fall");
    public static final SoundType HANGING_SIGN = named("1.0 1.0 block.hanging_sign.break block.hanging_sign.step block.hanging_sign.place block.hanging_sign.hit block.hanging_sign.fall");
    public static final SoundType NETHER_WOOD_HANGING_SIGN = named("1.0 1.0 block.nether_wood_hanging_sign.break block.nether_wood_hanging_sign.step block.nether_wood_hanging_sign.place block.nether_wood_hanging_sign.hit block.nether_wood_hanging_sign.fall");
    public static final SoundType BAMBOO_WOOD_HANGING_SIGN = named("1.0 1.0 block.bamboo_wood_hanging_sign.break block.bamboo_wood_hanging_sign.step block.bamboo_wood_hanging_sign.place block.bamboo_wood_hanging_sign.hit block.bamboo_wood_hanging_sign.fall");
    public static final SoundType BAMBOO_WOOD = named("1.0 1.0 block.bamboo_wood.break block.bamboo_wood.step block.bamboo_wood.place block.bamboo_wood.hit block.bamboo_wood.fall");
    public static final SoundType NETHER_WOOD = named("1.0 1.0 block.nether_wood.break block.nether_wood.step block.nether_wood.place block.nether_wood.hit block.nether_wood.fall");
    public static final SoundType CHERRY_WOOD = named("1.0 1.0 block.cherry_wood.break block.cherry_wood.step block.cherry_wood.place block.cherry_wood.hit block.cherry_wood.fall");
    public static final SoundType CHERRY_SAPLING = named("1.0 1.0 block.cherry_sapling.break block.cherry_sapling.step block.cherry_sapling.place block.cherry_sapling.hit block.cherry_sapling.fall");
    public static final SoundType CHERRY_LEAVES = named("1.0 1.0 block.cherry_leaves.break block.cherry_leaves.step block.cherry_leaves.place block.cherry_leaves.hit block.cherry_leaves.fall");
    public static final SoundType CHERRY_WOOD_HANGING_SIGN = named("1.0 1.0 block.cherry_wood_hanging_sign.break block.cherry_wood_hanging_sign.step block.cherry_wood_hanging_sign.place block.cherry_wood_hanging_sign.hit block.cherry_wood_hanging_sign.fall");
    public static final SoundType CHISELED_BOOKSHELF = named("1.0 1.0 block.chiseled_bookshelf.break block.chiseled_bookshelf.step block.chiseled_bookshelf.place block.chiseled_bookshelf.hit block.chiseled_bookshelf.fall");
    public static final SoundType SUSPICIOUS_SAND = named("1.0 1.0 block.suspicious_sand.break block.suspicious_sand.step block.suspicious_sand.place block.suspicious_sand.hit block.suspicious_sand.fall");
    public static final SoundType SUSPICIOUS_GRAVEL = named("1.0 1.0 block.suspicious_gravel.break block.suspicious_gravel.step block.suspicious_gravel.place block.suspicious_gravel.hit block.suspicious_gravel.fall");
    public static final SoundType DECORATED_POT = named("1.0 1.0 block.decorated_pot.break block.decorated_pot.step block.decorated_pot.place block.decorated_pot.hit block.decorated_pot.fall");
    public static final SoundType DECORATED_POT_CRACKED = named("1.0 1.0 block.decorated_pot.shatter block.decorated_pot.step block.decorated_pot.place block.decorated_pot.hit block.decorated_pot.fall");
    public static final SoundType TRIAL_SPAWNER = named("1.0 1.0 block.trial_spawner.break block.trial_spawner.step block.trial_spawner.place block.trial_spawner.hit block.trial_spawner.fall");
    public static final SoundType SPONGE = named("1.0 1.0 block.sponge.break block.sponge.step block.sponge.place block.sponge.hit block.sponge.fall");
    public static final SoundType WET_SPONGE = named("1.0 1.0 block.wet_sponge.break block.wet_sponge.step block.wet_sponge.place block.wet_sponge.hit block.wet_sponge.fall");
    public static final SoundType VAULT = named("1.0 1.0 block.vault.break block.vault.step block.vault.place block.vault.hit block.vault.fall");
    public static final SoundType HEAVY_CORE = named("1.0 1.0 block.heavy_core.break block.heavy_core.step block.heavy_core.place block.heavy_core.hit block.heavy_core.fall");
    public static final SoundType COBWEB = named("1.0 1.0 block.cobweb.break block.cobweb.step block.cobweb.place block.cobweb.hit block.cobweb.fall");

    public final float volume;
    public final float pitch;
    private final SoundEvent breakSound;
    private final SoundEvent stepSound;
    private final SoundEvent placeSound;
    private final SoundEvent hitSound;
    private final SoundEvent fallSound;

    public SoundType(float volume, float pitch, SoundEvent breakSound, SoundEvent stepSound, SoundEvent placeSound, SoundEvent hitSound, SoundEvent fallSound) {
        this.volume = volume;
        this.pitch = pitch;
        this.breakSound = breakSound;
        this.stepSound = stepSound;
        this.placeSound = placeSound;
        this.hitSound = hitSound;
        this.fallSound = fallSound;
    }

    public float getVolume() {
        return volume;
    }

    public float getPitch() {
        return pitch;
    }

    public SoundEvent getBreakSound() {
        return breakSound;
    }

    public SoundEvent getStepSound() {
        return stepSound;
    }

    public SoundEvent getPlaceSound() {
        return placeSound;
    }

    public SoundEvent getHitSound() {
        return hitSound;
    }

    public SoundEvent getFallSound() {
        return fallSound;
    }

    /** Not the game's: one of its own, by how loud and how high, then the ids of its five sounds. */
    private static SoundType named(String all) {
        String[] of = all.split(" ");
        return new SoundType(Float.parseFloat(of[0]), Float.parseFloat(of[1]), sound(of[2]), sound(of[3]), sound(of[4]), sound(of[5]), sound(of[6]));
    }

    private static SoundEvent sound(String id) {
        return SoundEvents.horizonOf(id);
    }
}
