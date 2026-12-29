package net.minecraft.world.item;

/** The stand-in for the game's ProjectileItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface ProjectileItem {
    net.minecraft.world.entity.projectile.Projectile asProjectile(net.minecraft.world.level.Level level, net.minecraft.core.Position pos, net.minecraft.world.item.ItemStack stack, net.minecraft.core.Direction direction);

    default DispenseConfig createDispenseConfig() {
        return DispenseConfig.DEFAULT;
    }

    default void shoot(net.minecraft.world.entity.projectile.Projectile projectile, double x, double y, double z, float velocity, float inaccuracy) {
        projectile.shoot(x, y, z, velocity, inaccuracy);
    }

    /** How a dispenser throws it: from where, how straight, how hard, with what sound (Horizon's dispenser.rs, `dispense_projectile`; observed: LoadingProbe). */
    record DispenseConfig(PositionFunction positionFunction, float uncertainty, float power, java.util.OptionalInt overrideDispenseEvent) {
        public static final DispenseConfig DEFAULT = builder().build();

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private PositionFunction positionFunction = (source, direction) -> net.minecraft.world.level.block.DispenserBlock.getDispensePosition(source, 0.7, new net.minecraft.world.phys.Vec3(0.0, 0.1, 0.0));
            private float uncertainty = 6.0F;
            private float power = 1.1F;
            private java.util.OptionalInt overrideDispenseEvent = java.util.OptionalInt.empty();

            public Builder positionFunction(PositionFunction positionFunction) {
                this.positionFunction = positionFunction;
                return this;
            }

            public Builder uncertainty(float uncertainty) {
                this.uncertainty = uncertainty;
                return this;
            }

            public Builder power(float power) {
                this.power = power;
                return this;
            }

            public Builder overrideDispenseEvent(int overrideDispenseEvent) {
                this.overrideDispenseEvent = java.util.OptionalInt.of(overrideDispenseEvent);
                return this;
            }

            public DispenseConfig build() {
                return new DispenseConfig(positionFunction, uncertainty, power, overrideDispenseEvent);
            }
        }
    }

    @FunctionalInterface
    interface PositionFunction {
        net.minecraft.core.Position getDispensePosition(net.minecraft.core.dispenser.BlockSource source, net.minecraft.core.Direction direction);
    }
}
