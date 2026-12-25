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

  static Turn turn(
      final ServerWorld world,
      final BlockPos anchor,
      final ServerPlayerEntity player,
      final ItemStack key,
      final Predicate<LockMetal> fits,
      final String refusalKey) {
    final Optional<DoorLock> lock = DoorLocks.store(world).get(anchor).filter(DoorLock::locked);
    if (lock.isEmpty()) {
      return Turn.NOTHING_TO_OPEN;
    }
    if (!fits.test(lock.get().metal())) {
      player.sendMessage(Text.translatable(refusalKey), true);
      return Turn.REFUSED;
    }
    HeistClocks.start(world, anchor, player);
    DoorLocks.put(world, anchor, lock.get().toggled());
    DoorPowerSettling.settle(world, anchor);
    key.decrementUnlessCreative(1, player);
    LockFeedback.give(world, anchor, player, LockOutcome.UNLOCKED);
    return Turn.OPENED;
  }

  enum Turn {
    NOTHING_TO_OPEN(ActionResult.PASS),
    REFUSED(ActionResult.SUCCESS),
    OPENED(ActionResult.SUCCESS);

    private final ActionResult result;

    Turn(final ActionResult result) {
      this.result = result;
    }

    ActionResult result() {
      return result;
    }
  }
}
