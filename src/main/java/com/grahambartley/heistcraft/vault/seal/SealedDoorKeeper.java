package com.grahambartley.heistcraft.vault.seal;

import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Optional;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class SealedDoorKeeper {

  private static final double HOLD_OPEN_REACH_SQUARED = 64.0;

  private SealedDoorKeeper() {}

  public static void register() {
    VaultEvents.ARMED.register(SealedDoorKeeper::relock);
  }

  public static void relock(final ServerWorld world, final VaultSite site) {
    for (final BlockPos pos : site.fixtures(VaultFixture.SEALED_DOOR)) {
      if (world.isChunkLoaded(pos)) {
        DoorStructures.at(world, pos).ifPresent(door -> shut(world, door));
      }
      DoorLocks.store(world)
          .get(pos)
          .filter(lock -> !lock.locked())
          .map(DoorLock::toggled)
          .ifPresent(lock -> DoorLocks.put(world, pos, lock));
    }
  }

  public static void closeStragglers(final ServerWorld world, final VaultSite site) {
    for (final BlockPos pos : site.fixtures(VaultFixture.SEALED_DOOR)) {
      if (world.isChunkLoaded(pos) && isLocked(world, pos) && !isHeldOpen(world, pos)) {
        DoorStructures.at(world, pos).ifPresent(door -> shut(world, door));
      }
    }
  }

  private static boolean isHeldOpen(final ServerWorld world, final BlockPos door) {
    return !world
        .getPlayers(
            player ->
                VaultWards.isExempt(player)
                    && player.squaredDistanceTo(Vec3d.ofCenter(door)) <= HOLD_OPEN_REACH_SQUARED)
        .isEmpty();
  }

  private static boolean isLocked(final ServerWorld world, final BlockPos pos) {
    final Optional<DoorLock> lock = DoorLocks.store(world).get(pos);
    return lock.isPresent() && lock.get().locked();
  }

  private static void shut(final ServerWorld world, final DoorStructure door) {
    if (DoorStructureToggle.isOpen(world, door)) {
      DoorStructureToggle.setOpen(world, door, false, null);
    }
  }
}
