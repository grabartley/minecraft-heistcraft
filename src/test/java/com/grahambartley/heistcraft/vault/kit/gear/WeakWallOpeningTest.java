package com.grahambartley.heistcraft.vault.kit.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WeakWallOpeningTest {

  @Test
  @DisplayName("the charge opens every weak block joined to the one it sits on")
  void opensTheJoinedWall() {
    final Set<BlockPos> weak = new HashSet<>();
    for (int x = 0; x < 3; x++) {
      for (int y = 0; y < 2; y++) {
        weak.add(new BlockPos(x, y, 0));
      }
    }
    assertEquals(weak, WeakWallOpening.wall(new BlockPos(1, 0, 0), weak::contains));
  }

  @Test
  @DisplayName("a weak block that only touches at a corner is a different wall")
  void cornersDoNotJoin() {
    final Set<BlockPos> weak = Set.of(new BlockPos(0, 0, 0), new BlockPos(1, 1, 0));
    assertEquals(
        Set.of(new BlockPos(0, 0, 0)), WeakWallOpening.wall(BlockPos.ORIGIN, weak::contains));
  }

  @Test
  @DisplayName("a charge on a block that is not weak opens nothing")
  void notWeak() {
    assertTrue(WeakWallOpening.wall(BlockPos.ORIGIN, pos -> false).isEmpty());
  }

  @Test
  @DisplayName("one charge never opens more than 32 blocks, however big the weak wall is")
  void capped() {
    assertEquals(
        WeakWallOpening.MOST_BLOCKS,
        WeakWallOpening.wall(BlockPos.ORIGIN, pos -> pos.getZ() == 0).size());
  }
}
