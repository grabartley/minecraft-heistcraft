package com.grahambartley.heistcraft.tools.structures.decor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorsTest {

  @Test
  void aDoorHasALowerAndAnUpperHalf() {
    final Template t = new Template("x", 1, 2, 1);
    Doors.door(t, 0, 0, 0, "oak_door", "east");
    assertEquals(
        "minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]",
        t.get(0, 0, 0));
    assertEquals(
        "minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]",
        t.get(0, 1, 0));
  }

  @ParameterizedTest
  @CsvSource({
    "north, 1, 0, left, right",
    "south, 1, 0, right, left",
    "east, 0, 1, left, right",
    "west, 0, 1, right, left"
  })
  void aPairHingesOnItsOuterEdges(
      final String facing, final int dx, final int dz, final String first, final String second) {
    final Template t = new Template("x", 2, 2, 2);
    Doors.pair(t, 0, 0, 0, "iron_door", facing);
    assertEquals(first, hinge(t.get(0, 0, 0)));
    assertEquals(second, hinge(t.get(dx, 0, dz)));
  }

  private static String hinge(final String state) {
    return state.replaceAll(".*hinge=(\\w+).*", "$1");
  }
}
