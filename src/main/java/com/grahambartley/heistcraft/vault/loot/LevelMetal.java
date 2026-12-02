package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class LevelMetal {

  private LevelMetal() {}

  public static Optional<LockMetal> of(
      final int x, final int y, final int z, final List<Door> doors) {
    return doors.stream()
        .min(
            Comparator.<Door>comparingInt(door -> Math.abs(door.y() - y))
                .thenComparingInt(door -> door.floorDistanceTo(x, z)))
        .map(Door::metal);
  }

  public record Door(int x, int y, int z, LockMetal metal) {

    private int floorDistanceTo(final int fromX, final int fromZ) {
      final int acrossX = x - fromX;
      final int acrossZ = z - fromZ;
      return acrossX * acrossX + acrossZ * acrossZ;
    }
  }
}
