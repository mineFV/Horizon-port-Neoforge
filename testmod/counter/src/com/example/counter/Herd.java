package com.example.counter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** What a counter does to those around it, and says of them: takes one of an item on the ground, gives one to what a player holds, harms the others; then it drops one. */
final class Herd {
    private Herd() {}

    static String tend(Level level, BlockPos pos) {
        StringBuilder said = new StringBuilder();
        for (Entity e : level.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(2))) {
            said.append(e.getId()).append(' ').append(e.blockPosition().getY()).append(' ');
            if (e instanceof ItemEntity item) {
                // The very stack of the item: what is changed of it is changed in the world.
                item.getItem().shrink(1);
                said.append("item ").append(item.getItem().getCount()).append(item.hasPickUpDelay());
            } else if (e instanceof Player player) {
                player.getInventory().getItem(0).grow(1);
                said.append("player ").append(player.getInventory().getItem(0).getCount()).append(player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()).append(player.isShiftKeyDown()).append(Turned.of(player));
            } else if (e instanceof LivingEntity living) {
                ItemStack held = living.getMainHandItem();
                held.setCount(5);
                DamageSource magic = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MAGIC));
                boolean harmed = !living.isInvulnerableTo(magic) && living.hurt(magic, 2.5F);
                living.igniteForSeconds(3);
                said.append("living ").append(held.getCount()).append(living.getMainHandItem() == held).append(harmed).append(living.getHealth()).append(living.isAlive());
            } else {
                said.append("other ");
                e.discard();
                said.append(e.isRemoved());
            }
            said.append("; ");
        }
        ItemEntity dropped = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, new ItemStack(ModItems.COUNTER.get(), 2), 0, 0.25, 0);
        dropped.setDefaultPickUpDelay();
        said.append("drops ").append(level.addFreshEntity(dropped)).append(level.addFreshEntity(dropped)).append(dropped.getItem().getCount());
        dropped.getItem().shrink(1);
        Beings.Spark spark = new Beings.Spark(Beings.SPARK.get(), level);
        spark.setPos(pos.getX() + 0.5, pos.getY() + 2, pos.getZ() + 0.5);
        spark.setDeltaMovement(0.125, 0.5, 0);
        said.append("; spark ").append(level.addFreshEntity(spark)).append(spark.isAddedToLevel()).append(level.getEntity(spark.getId()) == spark);
        try {
            said.append("; notes ").append(Notes.read());
        } catch (ReflectiveOperationException e) {
            said.append(e);
        }
        return said.append(' ').toString();
    }
}
