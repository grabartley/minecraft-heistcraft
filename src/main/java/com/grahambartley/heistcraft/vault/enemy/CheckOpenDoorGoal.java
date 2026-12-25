package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.block.StructureBlock;
import com.grahambartley.heistcraft.sight.Sight;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class CheckOpenDoorGoal extends Goal {

  private static final int LOOK_EVERY_CHECKS = 20;
  private static final int REACH = 7;
  private static final int RISE = 2;
  private static final int OWN_DOOR_SQUARED = 9;
  private static final double AT_THE_DOOR = 2.0;
  private static final double CLOSES_SQUARED = 6.25;
  private static final double SPEED = 1.0;
  private static final double SIGHT_SLACK_SQUARED = 3.0;

  private final CountingOrderEntity mob;
  private BlockPos door;
  private int checksUntilLook;

  public CheckOpenDoorGoal(final CountingOrderEntity mob) {
    this.mob = mob;
    setControls(EnumSet.of(Control.MOVE));
  }

  @Override
  public boolean canStart() {
    if (checksUntilLook > 0) {
      checksUntilLook--;
      return false;
    }
    checksUntilLook = LOOK_EVERY_CHECKS;
    if (mob.getTarget() != null
        || mob.site().filter(site -> !site.run().band().atLeast(HeatBand.ALARM)).isEmpty()) {
      return false;
    }
    door = findOpenDoor().orElse(null);
    return door != null;
  }

  @Override
  public boolean shouldContinue() {
    return door != null && mob.getTarget() == null && isOpenDoor(door);
  }

  @Override
  public void start() {
    mob.getNavigation().startMovingTo(door.getX(), door.getY(), door.getZ(), SPEED);
  }

  @Override
  public void tick() {
    if (mob.squaredDistanceTo(door.toCenterPos()) <= CLOSES_SQUARED) {
      close();
    } else if (mob.getNavigation().isIdle()) {
      start();
    }
  }

  private void close() {
    final ServerWorld world = (ServerWorld) mob.getWorld();
    final BlockState state = world.getBlockState(door);
    if (state.getBlock() instanceof StructureBlock) {
      DoorStructures.at(world, door)
          .ifPresent(found -> DoorStructureToggle.setOpen(world, found, false, mob));
    } else if (state.getBlock() instanceof DoorBlock block) {
      block.setOpen(mob, world, state, door, false);
    }
    mob.site().ifPresent(site -> report(world, site));
    door = null;
  }

  private void report(final ServerWorld world, final VaultSite site) {
    VaultNoise.hear(world, site, door);
    VaultHeat.add(world, site, HeatSource.FOUND_OPEN.byNobody());
  }

  private Optional<BlockPos> findOpenDoor() {
    final BlockPos feet = mob.getBlockPos();
    for (final BlockPos pos : BlockPos.iterateOutwards(feet, REACH, RISE, REACH)) {
      if (isOpenDoor(pos)
          && pos.getSquaredDistance(feet) > OWN_DOOR_SQUARED
          && !isAGuardPassing(pos)
          && canSee(pos)
          && mob.site().filter(site -> site.contains(pos)).isPresent()) {
        return Optional.of(pos.toImmutable());
      }
    }
    return Optional.empty();
  }

  private boolean isAGuardPassing(final BlockPos pos) {
    return !mob.getWorld()
        .getEntitiesByClass(
            CountingOrderEntity.class,
            new Box(pos).expand(AT_THE_DOOR),
            guard -> guard != mob && isOnTheMove(guard))
        .isEmpty();
  }

  private static boolean isOnTheMove(final CountingOrderEntity guard) {
    return guard.isAlive()
        && !guard.isLying()
        && (guard.shiftBreak().isPresent() || guard.getNavigation().isFollowingPath());
  }

  private boolean isOpenDoor(final BlockPos pos) {
    final BlockState state = mob.getWorld().getBlockState(pos);
    return state.getBlock() instanceof DoorBlock
        && state.get(DoorBlock.OPEN)
        && state.get(DoorBlock.HALF) == DoubleBlockHalf.LOWER;
  }

  private boolean canSee(final BlockPos pos) {
    final Vec3d eye = mob.getEyePos();
    final Vec3d target = pos.toCenterPos();
    if (Sight.lost(mob, target)) {
      return false;
    }
    final BlockHitResult hit =
        mob.getWorld()
            .raycast(
                new RaycastContext(
                    eye,
                    target,
                    RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE,
                    mob));
    return hit.getType() == HitResult.Type.MISS
        || hit.getBlockPos().getSquaredDistance(pos) <= SIGHT_SLACK_SQUARED;
  }
}
