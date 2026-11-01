package com.grahambartley.moredoors.vault.loot;

import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class BoxLevels {

  private BoxLevels() {}

  public static LockMetal metalAt(
      final ServerWorld world, final VaultSite site, final BlockPos box) {
    final List<LockMetal> metals = site.type().metals();
    if (metals.size() == 1) {
      return metals.getFirst();
    }
    final List<LevelMetal.Door> doors = new ArrayList<>();
    for (final BlockPos door : site.fixtures(VaultFixture.SEALED_DOOR)) {
      DoorLocks.store(world)
          .get(door)
          .ifPresent(
              lock ->
                  doors.add(
                      new LevelMetal.Door(door.getX(), door.getY(), door.getZ(), lock.metal())));
    }
    return LevelMetal.of(box.getX(), box.getY(), box.getZ(), doors).orElse(metals.getFirst());
  }
}
