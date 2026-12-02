package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BoundedTest {

  @ParameterizedTest
  @CsvSource({
    "0, 0, 0, minecraft:stone",
    "2, 2, 2, minecraft:stone",
    "3, 0, 0, ",
    "0, -1, 0, ",
    "0, 0, 3, "
  })
  void placesOnlyInsideTheTemplate(final int x, final int y, final int z, final String expected) {
    final Template t = new Template("test", 3, 3, 3);
    Bounded.put(t, x, y, z, "stone");
    assertEquals(expected, t.get(x, y, z));
  }
}
