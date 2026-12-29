package net.minecraft.core.dispenser;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

/** The stand-in for the game's ProjectileDispenseBehavior: a dispenser throws what the item says it is thrown as (Horizon's dispenser.rs, `dispense_projectile`). */
public class ProjectileDispenseBehavior extends DefaultDispenseItemBehavior {
    private final ProjectileItem projectileItem;
    private final ProjectileItem.DispenseConfig dispenseConfig;

    public ProjectileDispenseBehavior(Item projectile) {
        if (!(projectile instanceof ProjectileItem item)) throw new IllegalArgumentException(projectile + " not instance of ProjectileItem");
        this.projectileItem = item;
        this.dispenseConfig = item.createDispenseConfig();
    }

    @Override
    public ItemStack execute(BlockSource blockSource, ItemStack item) {
        Level level = blockSource.level();
        Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
        Position position = dispenseConfig.positionFunction().getDispensePosition(blockSource, direction);
        Projectile thrown = projectileItem.asProjectile(level, position, item, direction);
        projectileItem.shoot(thrown, direction.getStepX(), direction.getStepY(), direction.getStepZ(), dispenseConfig.power(), dispenseConfig.uncertainty());
        level.addFreshEntity(thrown);
        item.shrink(1);
        return item;
    }

    @Override
    protected void playSound(BlockSource blockSource) {
        blockSource.level().levelEvent(dispenseConfig.overrideDispenseEvent().orElse(1002), blockSource.pos(), 0);
    }
}
