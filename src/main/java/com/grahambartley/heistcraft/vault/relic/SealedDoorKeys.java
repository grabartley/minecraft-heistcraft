package com.grahambartley.heistcraft.vault.relic;

import com.grahambartley.heistcraft.door.DoorPowerSettling;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockFeedback;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.LockOutcome;
import com.grahambartley.heistcraft.vault.clock.HeistClocks;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

final class SealedDoorKeys {

  private SealedDoorKeys() {}

  static ActionResult open(
      final ServerWorld world,
      final BlockPos anchor,
      final ServerPlayerEntity player,
      final ItemStack key,
      final Predicate<LockMetal> fits,
      final String refusalKey) {
    final Optional<DoorLock> lock = DoorLocks.store(world).get(anchor).filter(DoorLock::locked);
    if (lock.isEmpty()) {
      return ActionResult.PASS;
    }
    if (!fits.test(lock.get().metal())) {
      player.sendMessage(Text.translatable(refusalKey), true);
      return ActionResult.SUCCESS;
    }
    HeistClocks.start(world, anchor, player);
    DoorLocks.put(world, anchor, lock.get().toggled());
    DoorPowerSettling.settle(world, anchor);
    key.decrementUnlessCreative(1, player);
    LockFeedback.give(world, anchor, player, LockOutcome.UNLOCKED);
    return ActionResult.SUCCESS;
  }
}
