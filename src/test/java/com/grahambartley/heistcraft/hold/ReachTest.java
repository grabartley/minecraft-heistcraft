package com.grahambartley.heistcraft.hold;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Box;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReachTest {

  private static final Box BODY = new Box(0.0, 64.0, 0.0, 0.6, 65.8, 0.6);

  @ParameterizedTest(name = "moved by ({0}, {1}, {2}) the gap is {3}")
  @CsvSource({
    "0, 0, 0, 0",
    "0.6, 0, 0, 0",
    "2.6, 0, 0, 2",
    "-2.6, 0, 0, 2",
    "0, 0, 1.6, 1",
    "0, 3.8, 0, 2",
    "3.6, 0, 4.6, 5",
    "0.3, 0.5, 0.3, 0"
  })
  @DisplayName("reach is measured between the two bodies, not their middles")
  void gap(final double x, final double y, final double z, final double gap) {
    final Box other = BODY.offset(x, y, z);
    assertEquals(gap, Reach.gap(BODY, other), 1.0e-9);
    assertEquals(gap, Reach.gap(other, BODY), 1.0e-9);
  }
}
