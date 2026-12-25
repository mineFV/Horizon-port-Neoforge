package net.minecraft.client.particle;

import net.minecraft.world.level.HorizonAsk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Not the game's: the particles made on the client, the mod's own by its own engine, the game's by Horizon ("particle"); and how one moves among the blocks. */
public final class HorizonParticles {
    private HorizonParticles() {}

    /** One made there: the mod's own by its own engine, within 32 blocks of the eye unless `far`; the game's by Horizon's, which tells by itself. */
    public static void made(net.minecraft.core.particles.ParticleOptions options, boolean far, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        net.minecraft.resources.ResourceLocation id = net.neoforged.neoforge.registries.HorizonRegistries.idOf(options.getType());
        if (id == null || id.getNamespace().equals("minecraft")) {
            HorizonAsk.ask("particle " + x + " " + y + " " + z + " " + xSpeed + " " + ySpeed + " " + zSpeed + " " + named(options));
            return;
        }
        Vec3 eye = net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.HORIZON.camera.getPosition();
        if (!far && eye.distanceToSqr(x, y, z) > 1024.0) return;
        net.minecraft.client.Minecraft.getInstance().particleEngine.createParticle(options, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    /** One of the game's kinds, as Horizon is told it: its id, then a dust's red, green, blue and scale. */
    public static String named(net.minecraft.core.particles.ParticleOptions options) {
        net.minecraft.resources.ResourceLocation id = net.neoforged.neoforge.registries.HorizonRegistries.idOf(options.getType());
        if (options instanceof net.minecraft.core.particles.DustParticleOptions dust) {
            return "minecraft:dust " + dust.getColor().x() + " " + dust.getColor().y() + " " + dust.getColor().z() + " " + dust.getScale();
        }
        if (id == null && options == net.minecraft.core.particles.ParticleTypes.SMOKE) return "minecraft:smoke";
        if (id == null && options == net.minecraft.core.particles.ParticleTypes.PORTAL) return "minecraft:portal";
        if (id == null) throw new UnsupportedOperationException("the particles " + options + " aren't known (horizon-port-neoforge)");
        return id.toString();
    }

    /** What the server sent of the mod's own since the client's last tick, which makes them as it comes: a server's turn has none of the client's files. */
    private static final java.util.List<Runnable> SENT = new java.util.ArrayList<>();
    private static final int MOST = 4096;

    public static void sent(net.minecraft.core.particles.ParticleOptions options, boolean far, double x, double y, double z, double xDist, double yDist, double zDist, double speed, int count) {
        if (SENT.size() < MOST) SENT.add(() -> come(options, far, x, y, z, xDist, yDist, zDist, speed, count));
    }

    /** A tick of the client's: those come. */
    public static void come() {
        if (SENT.isEmpty()) return;
        java.util.List<Runnable> all = new java.util.ArrayList<>(SENT);
        SENT.clear();
        for (Runnable one : all) one.run();
    }

    /** What a client does of a server's particles, as Horizon's does (lan_particles.rs, `spread`): so many around there, at random; none: one, moving so. */
    private static void come(net.minecraft.core.particles.ParticleOptions options, boolean far, double x, double y, double z, double xDist, double yDist, double zDist, double speed, int count) {
        if (count == 0) {
            made(options, far, x, y, z, speed * xDist, speed * yDist, speed * zDist);
            return;
        }
        net.minecraft.util.RandomSource random = net.minecraft.client.multiplayer.ClientLevel.HORIZON.getRandom();
        for (int i = 0; i < count; i++) {
            double dx = random.nextGaussian() * xDist, dy = random.nextGaussian() * yDist, dz = random.nextGaussian() * zDist;
            made(options, far, x + dx, y + dy, z + dz, random.nextGaussian() * speed, random.nextGaussian() * speed, random.nextGaussian() * speed);
        }
    }

    /**
     * How many times a client's tick comes to a block there by chance (`ClientLevel.animateTick`, Horizon's animate_tick.rs): 667 draws among
     * those up to 16 blocks from the player's, 667 among those up to 32, each coordinate the difference of two draws.
     */
    public static int animated(int dx, int dy, int dz, net.minecraft.util.RandomSource random) {
        return drawn(chance(dx, 16) * chance(dy, 16) * chance(dz, 16), random) + drawn(chance(dx, 32) * chance(dy, 32) * chance(dz, 32), random);
    }

    private static double chance(int d, int range) {
        return Math.max(0, range - Math.abs(d)) / (double) (range * range);
    }

    /** How many of 667 draws come to one of that chance. */
    private static int drawn(double chance, net.minecraft.util.RandomSource random) {
        if (chance <= 0.0) return 0;
        double each = Math.log(1.0 - chance);
        int times = 0;
        for (double at = Math.floor(Math.log(1.0 - random.nextDouble()) / each); at < 667; at += 1.0 + Math.floor(Math.log(1.0 - random.nextDouble()) / each)) times++;
        return times;
    }

    /** How far one goes before a block stops it, after Horizon's particles.rs (MIT): up and down first, then the longer way of the two others. */
    static Vec3 collide(AABB from, double x, double y, double z) {
        AABB over = from.expandTowards(x, y, z);
        String answer = HorizonAsk.ask("boxes " + over.minX + " " + over.minY + " " + over.minZ + " " + over.maxX + " " + over.maxY + " " + over.maxZ);
        if (answer == null || answer.isEmpty()) return new Vec3(x, y, z);
        String[] words = answer.split(" ");
        double[] boxes = new double[words.length];
        for (int i = 0; i < words.length; i++) boxes[i] = Double.parseDouble(words[i]);
        if (y != 0.0) {
            y = along(1, from, boxes, y);
            if (y != 0.0) from = from.move(0.0, y, 0.0);
        }
        boolean zFirst = Math.abs(x) < Math.abs(z);
        if (zFirst && z != 0.0) {
            z = along(2, from, boxes, z);
            if (z != 0.0) from = from.move(0.0, 0.0, z);
        }
        if (x != 0.0) {
            x = along(0, from, boxes, x);
            if (!zFirst && x != 0.0) from = from.move(x, 0.0, 0.0);
        }
        if (!zFirst && z != 0.0) z = along(2, from, boxes, z);
        return new Vec3(x, y, z);
    }

    private static double along(int axis, AABB of, double[] boxes, double way) {
        double[] min = {of.minX, of.minY, of.minZ}, max = {of.maxX, of.maxY, of.maxZ};
        int a = (axis + 1) % 3, b = (axis + 2) % 3;
        for (int i = 0; i + 5 < boxes.length; i += 6) {
            if (Math.abs(way) < 1.0E-7) return 0.0;
            if (boxes[i + 3 + a] - 1.0E-7 <= min[a] || boxes[i + a] + 1.0E-7 >= max[a] || boxes[i + 3 + b] - 1.0E-7 <= min[b] || boxes[i + b] + 1.0E-7 >= max[b]) continue;
            if (way > 0.0) {
                double left = boxes[i + axis] - max[axis];
                if (left >= -1.0E-7) way = Math.min(way, left);
            } else {
                double left = boxes[i + 3 + axis] - min[axis];
                if (left <= 1.0E-7) way = Math.max(way, left);
            }
        }
        return way;
    }
}
