package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WalkMapTest {

  @ParameterizedTest
  @CsvSource({"0,0,0", "-5,63,12", "200,-60,-300"})
  void keysKeepTheirParts(final int x, final int y, final int z) {
    final long key = WalkMap.key(x, y, z);
    assertEquals(x, WalkMap.keyX(key));
    assertEquals(y, WalkMap.keyY(key));
    assertEquals(z, WalkMap.keyZ(key));
  }

  @Test
  void reachesNearLooksInABox() {
    final WalkMap map = new WalkMap();
    map.stoodIn(3, 4, 5);
    assertTrue(map.reaches(3, 4, 5));
    assertTrue(map.reachesNear(4, 5, 5, 1, 1, 1));
    assertFalse(map.reachesNear(6, 4, 5, 2, 0, 0));
  }
}
