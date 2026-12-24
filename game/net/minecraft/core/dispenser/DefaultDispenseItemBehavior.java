package net.minecraft.core.dispenser;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * The stand-in for the game's DefaultDispenseItemBehavior: what a dispenser does with a stack, then its click and its smoke, by
 * the numbers Horizon's dispenser gives them (game/dispenser.rs, MIT; the order observed: CauldronProbe). A stack no behaviour
 * takes is dropped in front: Horizon's own, which goes on to it (HorizonItems.own).
 */
public class DefaultDispenseItemBehavior implements DispenseItemBehavior {
    public DefaultDispenseItemBehavior() {}

    @Override
    public final ItemStack dispense(BlockSource source, ItemStack stack) {
        ItemStack left = execute(source, stack);
        playSound(source);
        playAnimation(source, source.state().getValue(DispenserBlock.FACING));
        return left;
    }

    protected ItemStack execute(BlockSource source, ItemStack stack) {
        net.minecraft.world.item.HorizonItems.own("a dispenser dropping a stack");
        return stack;
    }

    protected void playSound(BlockSource source) {
        if (!net.minecraft.world.item.HorizonItems.plays(1000)) source.level().levelEvent(1000, source.pos(), 0);
    }

    protected void playAnimation(BlockSource source, Direction direction) {
        if (!net.minecraft.world.item.HorizonItems.plays(0)) source.level().levelEvent(2000, source.pos(), direction.get3DDataValue());
    }
}
