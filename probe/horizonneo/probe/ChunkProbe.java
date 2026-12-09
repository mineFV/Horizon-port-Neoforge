package horizonneo.probe;

import net.minecraft.world.level.chunk.status.ChunkStatus;

/** The game's chunk statuses, as GameProbe observes the rest (see there): FULL, the one a mod asks a level for. */
final class ChunkProbe {
    private ChunkProbe() {}

    static void run() {
        p("chunk status full", () -> ChunkStatus.FULL.getName() + " " + ChunkStatus.FULL + " " + ChunkStatus.FULL.getIndex()
                + " " + ChunkStatus.FULL.getClass().getName());
        p("dimension heights", () -> net.minecraft.world.level.dimension.DimensionType.BITS_FOR_Y + " " + net.minecraft.world.level.dimension.DimensionType.MIN_HEIGHT
                + " " + net.minecraft.world.level.dimension.DimensionType.Y_SIZE + " " + net.minecraft.world.level.dimension.DimensionType.MAX_Y
                + " " + net.minecraft.world.level.dimension.DimensionType.MIN_Y + " " + net.minecraft.world.level.dimension.DimensionType.WAY_ABOVE_MAX_Y
                + " " + net.minecraft.world.level.dimension.DimensionType.WAY_BELOW_MIN_Y);
        // The particles a mod names: redstone's dust, smoke and portal, their settings and kinds.
        p("particles", () -> {
            net.minecraft.core.particles.DustParticleOptions r = net.minecraft.core.particles.DustParticleOptions.REDSTONE;
            StringBuilder b = new StringBuilder();
            b.append(r.getColor().x()).append(',').append(r.getColor().y()).append(',').append(r.getColor().z()).append(' ').append(r.getScale()).append(' ')
                    .append(r.getType() == net.minecraft.core.particles.ParticleTypes.DUST).append(' ')
                    .append(net.minecraft.core.particles.DustParticleOptions.REDSTONE_PARTICLE_COLOR == r.getColor()).append(' ')
                    .append(net.minecraft.core.particles.ScalableParticleOptionsBase.MIN_SCALE).append(' ').append(net.minecraft.core.particles.ScalableParticleOptionsBase.MAX_SCALE);
            for (float scale : new float[] {10f, 0f, -1f, 0.5f, Float.NaN, Float.POSITIVE_INFINITY}) {
                b.append(' ').append(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.5f, 0.25f, 1f), scale).getScale());
            }
            b.append(' ').append(net.minecraft.core.particles.ParticleTypes.SMOKE.getType() == net.minecraft.core.particles.ParticleTypes.SMOKE)
                    .append(net.minecraft.core.particles.ParticleTypes.SMOKE.getOverrideLimiter()).append(net.minecraft.core.particles.ParticleTypes.PORTAL.getOverrideLimiter())
                    .append(net.minecraft.core.particles.ParticleTypes.DUST.getOverrideLimiter()).append(' ')
                    .append(net.minecraft.core.particles.ParticleTypes.SMOKE != net.minecraft.core.particles.ParticleTypes.PORTAL).append(' ').append(r.getClass().getName())
                    .append(' ').append(net.minecraft.core.particles.ParticleTypes.SMOKE.getClass().getName()).append(' ')
                    .append(net.minecraft.core.particles.ParticleTypes.DUST.getClass().getName());
            return b;
        });
        // The blocks' sound types a mod names, their sounds, and the custom stats' ids.
        p("sound types", () -> {
            StringBuilder b = new StringBuilder();
            net.minecraft.world.level.block.SoundType[] types = {net.minecraft.world.level.block.SoundType.SAND, net.minecraft.world.level.block.SoundType.GRASS,
                net.minecraft.world.level.block.SoundType.DEEPSLATE, net.minecraft.world.level.block.SoundType.GLASS};
            for (net.minecraft.world.level.block.SoundType t : types) {
                b.append(t.getVolume()).append(' ').append(t.getPitch()).append(' ').append(t.volume).append(' ').append(t.pitch);
                for (net.minecraft.sounds.SoundEvent e : new net.minecraft.sounds.SoundEvent[] {t.getBreakSound(), t.getStepSound(), t.getPlaceSound(), t.getHitSound(), t.getFallSound()}) {
                    b.append(' ').append(e.getLocation()).append('/').append(e.getRange(1.0F)).append('/').append(e.getRange(2.0F));
                }
                b.append("; ");
            }
            b.append(net.minecraft.world.level.block.SoundType.SAND.getBreakSound() == net.minecraft.sounds.SoundEvents.SAND_BREAK).append(' ')
                    .append(net.minecraft.world.level.block.SoundType.GRASS.getFallSound() == net.minecraft.sounds.SoundEvents.GRASS_FALL).append(' ')
                    .append(net.minecraft.world.level.block.SoundType.DEEPSLATE.getHitSound() == net.minecraft.sounds.SoundEvents.DEEPSLATE_HIT).append(' ')
                    .append(net.minecraft.stats.Stats.OPEN_CHEST).append(' ').append(net.minecraft.stats.Stats.OPEN_BARREL);
            return b;
        });
        // The game's sounds a mod names: each one's id and range.
        p("sound events", () -> {
            StringBuilder b = new StringBuilder();
            for (net.minecraft.sounds.SoundEvent e : new net.minecraft.sounds.SoundEvent[] {net.minecraft.sounds.SoundEvents.PLAYER_TELEPORT,
                net.minecraft.sounds.SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON,
                net.minecraft.sounds.SoundEvents.STONE_PRESSURE_PLATE_CLICK_OFF, net.minecraft.sounds.SoundEvents.SHULKER_TELEPORT, net.minecraft.sounds.SoundEvents.SHOVEL_FLATTEN,
                net.minecraft.sounds.SoundEvents.HOE_TILL, net.minecraft.sounds.SoundEvents.GOAT_MILK, net.minecraft.sounds.SoundEvents.FOX_TELEPORT,
                net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, net.minecraft.sounds.SoundEvents.COW_MILK, net.minecraft.sounds.SoundEvents.CHEST_OPEN,
                net.minecraft.sounds.SoundEvents.CHEST_CLOSE, net.minecraft.sounds.SoundEvents.BUCKET_FILL, net.minecraft.sounds.SoundEvents.BUCKET_EMPTY,
                net.minecraft.sounds.SoundEvents.BARREL_OPEN, net.minecraft.sounds.SoundEvents.BARREL_CLOSE, net.minecraft.sounds.SoundEvents.AXE_WAX_OFF,
                net.minecraft.sounds.SoundEvents.AXE_STRIP, net.minecraft.sounds.SoundEvents.AXE_SCRAPE}) {
                b.append(e.getLocation()).append('/').append(e.getRange(1.0F)).append('/').append(e.getRange(2.0F)).append('/').append(e.getClass().getName()).append(' ');
            }
            return b;
        });
        p("block box", () -> ShapeProbe.describe(net.minecraft.world.level.block.Block.box(2, 0, 2, 14, 13, 14)) + " | "
                + ShapeProbe.describe(net.minecraft.world.level.block.Block.box(0, 0, 0, 16, 16, 16)) + " | " + ShapeProbe.describe(net.minecraft.world.level.block.Block.box(1, 1, 1, 15, 3, 15)));
        // The game's folders: under the folder it runs in, in a server and here alike.
        p("fml paths", () -> {
            StringBuilder b = new StringBuilder();
            java.nio.file.Path here = java.nio.file.Path.of("").toAbsolutePath();
            for (net.neoforged.fml.loading.FMLPaths f : net.neoforged.fml.loading.FMLPaths.values()) {
                b.append(f).append(' ').append(f.relative()).append(' ').append(f.get().equals(here.resolve(f.relative()).normalize()))
                        .append(' ').append(f.get().isAbsolute()).append(';');
            }
            return b;
        });
        p("fml paths made", () -> {
            java.nio.file.Path relative = java.nio.file.Path.of("horizonprobe-made", "inner");
            java.nio.file.Path made = net.neoforged.fml.loading.FMLPaths.getOrCreateGameRelativePath(relative);
            String said = made.equals(java.nio.file.Path.of("").toAbsolutePath().resolve(relative)) + " " + java.nio.file.Files.isDirectory(made)
                    + " " + net.neoforged.fml.loading.FMLPaths.getOrCreateGameRelativePath(relative).equals(made);
            try {
                java.nio.file.Files.delete(made);
                java.nio.file.Files.delete(made.getParent());
            } catch (java.io.IOException e) {
                return said + " (not deleted: " + e + ")";
            }
            return said;
        });
    }

    /** What needs no game started: a level's heights. */
    static void heights() {
        // A level's heights, as LevelHeightAccessor's defaults make them of its lowest block and its height (the probe's
        // own, below): its highest, its sections, and where a block is outside them, at their edges and beyond.
        int[][] heights = {{-64, 384}, {0, 256}, {0, 128}, {-2032, 4064}, {-8, 24}, {5, 3}, {-17, 1}, {0, 0}, {16, 16}, {-1, 2}, {GameProbe.MIN, 10}, {GameProbe.MAX - 5, 10}};
        for (int[] h : heights) {
            p("level heights " + h[0] + " " + h[1], () -> {
                Heights l = new Heights(h[0], h[1]);
                StringBuilder b = new StringBuilder().append(l.getMaxBuildHeight()).append(' ').append(l.getSectionsCount()).append(' ')
                        .append(l.getMinSection()).append(' ').append(l.getMaxSection());
                for (int y : new int[] {h[0] - 1, h[0], h[0] + h[1] - 1, h[0] + h[1], 0, -1, 15, 16, -16, -17, GameProbe.MIN, GameProbe.MAX}) {
                    b.append(" | ").append(y).append(' ').append(l.isOutsideBuildHeight(y)).append(' ').append(l.isOutsideBuildHeight(new net.minecraft.core.BlockPos(3, y, -5)))
                            .append(' ').append(l.getSectionIndex(y)).append(' ').append(l.getSectionIndexFromSectionY(y)).append(' ').append(l.getSectionYFromSectionIndex(y));
                }
                return b;
            });
        }
    }

    /** A level's lowest block and height, the probe's own: LevelHeightAccessor's defaults do the rest. */
    private record Heights(int min, int height) implements net.minecraft.world.level.LevelHeightAccessor {
        @Override
        public int getHeight() {
            return height;
        }

        @Override
        public int getMinBuildHeight() {
            return min;
        }
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
