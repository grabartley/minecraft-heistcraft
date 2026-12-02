package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.block.CamouflageDoorBlock;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.KeyAccess;
import com.grahambartley.heistcraft.lock.LockOutcome;
import com.grahambartley.heistcraft.lock.pick.PickTargets;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LockAdvancements {

  private LockAdvancements() {}

  public static void credit(
      final ServerWorld world,
      final BlockPos anchor,
      final PlayerEntity player,
      final LockOutcome outcome) {
    if (!(player instanceof ServerPlayerEntity actor)) {
      return;
    }
    LockAction.of(outcome).ifPresent(action -> ModCriteria.LOCK_ACTION.trigger(actor, action));
    final Optional<DoorLock> lock = PickTargets.at(world, anchor);
    switch (outcome) {
      case PICKED ->
          lock.ifPresent(fitted -> ModCriteria.LOCK_PICKED.trigger(actor, fitted.metal()));
      case FITTED ->
          lock.filter(DoorLock::alarmed)
              .ifPresent(
                  fitted ->
                      ModCriteria.MILESTONE.trigger(actor, DoorMilestone.ALARMED_LOCK_FITTED));
      case LOCKED -> {
        if (CamouflageDoorBlock.isShut(world.getBlockState(anchor))) {
          ModCriteria.MILESTONE.trigger(actor, DoorMilestone.CAMOUFLAGE_LOCKED);
        }
      }
      case PICK_BROKEN -> ModCriteria.MILESTONE.trigger(actor, DoorMilestone.PICK_SNAPPED);
      case PICK_UNPICKABLE -> ModCriteria.MILESTONE.trigger(actor, DoorMilestone.PICK_REFUSED);
      case REFUSED ->
          lock.filter(fitted -> KeyAccess.hasAccess(actor, fitted.id()))
              .ifPresent(
                  fitted ->
                      ModCriteria.MILESTONE.trigger(
                          actor, DoorMilestone.LOCKED_DOOR_TRIED_WITH_KEY));
      default -> {}
    }
  }
}
