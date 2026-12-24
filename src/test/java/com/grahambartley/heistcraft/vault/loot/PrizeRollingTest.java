package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PrizeRollingTest {

  @ParameterizedTest
  @CsvSource({"0, true", "15.9, true", "16, true", "16.1, false"})
  @DisplayName("a player's prize is rolled within 16 blocks of the chest")
  void reach(final double away, final boolean rolled) {
    final BlockPos box = new BlockPos(3, 60, 3);
    assertEquals(rolled, PrizeRolling.reaches(box, Vec3d.ofCenter(box).add(away, 0, 0)));
  }
}
