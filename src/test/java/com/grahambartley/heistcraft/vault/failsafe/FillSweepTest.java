package com.grahambartley.heistcraft.vault.failsafe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FillSweepTest {

  private static final BlockPos WAY_OUT = BlockPos.ORIGIN;

  private static BlockPos at(final int x) {
    return new BlockPos(x, 5, 0);
  }

  @Test
  @DisplayName("the far end fills first")
  void farEndFirst() {
    assertEquals(List.of(at(9)), FillSweep.farStrip(List.of(at(1), at(5), at(9)), WAY_OUT, 1.0));
  }

  @Test
  @DisplayName("a wider strip takes more of the far end")
  void widerStrip() {
    assertEquals(
        List.of(at(8), at(9)), FillSweep.farStrip(List.of(at(1), at(8), at(9)), WAY_OUT, 2.0));
  }

  @Test
  @DisplayName("reach ignores height")
  void reachIsFlat() {
    assertEquals(3.0, FillSweep.reach(new BlockPos(3, 90, 0), WAY_OUT));
  }

  @Test
  @DisplayName("repeated strips fill everything and walk steadily toward the way out")
  void walksToTheWayOut() {
    final List<BlockPos> left = new ArrayList<>(List.of(at(1), at(2), at(3), at(4)));
    int nearest = Integer.MAX_VALUE;
    while (!left.isEmpty()) {
      final List<BlockPos> strip = FillSweep.farStrip(left, WAY_OUT, 1.0);
      assertTrue(strip.stream().allMatch(cell -> cell.getX() <= 4));
      nearest = Math.min(nearest, strip.getFirst().getX());
      left.removeAll(strip);
    }
    assertEquals(1, nearest);
  }

  @Test
  @DisplayName("nothing to fill gives nothing")
  void empty() {
    assertTrue(FillSweep.farStrip(List.of(), WAY_OUT, 1.0).isEmpty());
  }
}
