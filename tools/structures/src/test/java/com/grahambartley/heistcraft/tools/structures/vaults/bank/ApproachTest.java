package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ApproachTest {

  @ParameterizedTest
  @CsvSource({"24, 3", "28, 3", "29, 2", "30, 1", "31, 1", "36, 6"})
  void theFloorDropsAtTheEdgeThenRises(final int z, final int floor) {
    assertEquals(floor, Approach.floor(z, 31));
  }

  @Test
  void extendsTheTemplateAndClearsAirAboveTheFloor() {
    final Template t = new Template("x", 35, 26, 31);
    t.set(10, 5, 24, "stone");
    Approach.cut(t);
    assertEquals(37, t.sizeZ());
    assertEquals("minecraft:stone", t.get(10, 5, 24));
    assertEquals("minecraft:air", t.get(10, 6, 36));
    assertEquals(null, t.get(10, 5, 36));
  }
}
