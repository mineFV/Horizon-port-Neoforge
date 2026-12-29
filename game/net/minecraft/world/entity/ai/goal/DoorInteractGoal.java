package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;

/** The stand-in for the game's DoorInteractGoal: one does something of a door on its way, after Horizon's mobs/doors.rs (MIT; compared: probe/MindProbe). */
public abstract class DoorInteractGoal extends Goal {
    protected Mob mob;
    protected BlockPos doorPos = BlockPos.ZERO;
    protected boolean hasDoor;
    private boolean passed;
    private float doorOpenDirX;
    private float doorOpenDirZ;

    public DoorInteractGoal(Mob mob) {
        this.mob = mob;
        if (!GoalUtils.hasGroundPathNavigation(mob)) throw new IllegalArgumentException("Unsupported mob type for DoorInteractGoal");
    }

    protected boolean isOpen() {
        if (!hasDoor) return false;
        BlockState state = mob.level().getBlockState(doorPos);
        if (state.getBlock() instanceof DoorBlock) return state.getValue(DoorBlock.OPEN);
        hasDoor = false;
        return false;
    }

    protected void setOpen(boolean open) {
        if (!hasDoor) return;
        BlockState state = mob.level().getBlockState(doorPos);
        if (state.getBlock() instanceof DoorBlock door) door.setOpen(mob, mob.level(), state, doorPos, open);
    }

    @Override
    public boolean canUse() {
        if (!GoalUtils.hasGroundPathNavigation(mob) || !mob.horizonField_horizontalCollision()) return false;
        GroundPathNavigation navigation = (GroundPathNavigation) mob.getNavigation();
        Path path = navigation.getPath();
        if (path == null || path.isDone() || !navigation.canOpenDoors()) return false;
        for (int i = 0; i < Math.min(path.getNextNodeIndex() + 2, path.getNodeCount()); i++) {
            Node node = path.getNode(i);
            doorPos = new BlockPos(node.x, node.y + 1, node.z);
            if (mob.distanceToSqr(doorPos.getX(), mob.getY(), doorPos.getZ()) > 2.25) continue;
            hasDoor = DoorBlock.isWoodenDoor(mob.level(), doorPos);
            if (hasDoor) return true;
        }
        doorPos = mob.blockPosition().above();
        hasDoor = DoorBlock.isWoodenDoor(mob.level(), doorPos);
        return hasDoor;
    }

    @Override
    public boolean canContinueToUse() {
        return !passed;
    }

    @Override
    public void start() {
        passed = false;
        doorOpenDirX = (float) (doorPos.getX() + 0.5 - mob.getX());
        doorOpenDirZ = (float) (doorPos.getZ() + 0.5 - mob.getZ());
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    /** Whether it is on the door's other side. */
    @Override
    public void tick() {
        float x = (float) (doorPos.getX() + 0.5 - mob.getX()), z = (float) (doorPos.getZ() + 0.5 - mob.getZ());
        if (doorOpenDirX * x + doorOpenDirZ * z < 0.0F) passed = true;
    }
}
