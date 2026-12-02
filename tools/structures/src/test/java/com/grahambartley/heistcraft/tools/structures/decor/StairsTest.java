package com.grahambartley.heistcraft.tools.structures.decor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StairsTest {

  @ParameterizedTest
  @CsvSource({"1, 0, west", "-1, 0, east", "0, 1, north", "0, -1, south"})
  void aFlightFacesBackUpItsRun(final int dx, final int dz, final String facing) {
    final Template t = new Template("x", 9, 9, 9);
    Stairs.flight(t, 4, 6, 4, dx, dz, 2, "stone_stairs");
    assertEquals(
        "minecraft:stone_stairs[facing=" + facing + ",half=bottom,shape=straight]", t.get(4, 6, 4));
    assertEquals(
        "minecraft:stone_stairs[facing=" + facing + ",half=bottom,shape=straight]",
        t.get(4 + dx, 5, 4 + dz));
  }

  @Test
  void aFlightClearsHeadroomAndFillsBelowInsideOnly() {
    final Template t = new Template("x", 3, 6, 3);
    Stairs.flight(t, 0, 2, 1, 1, 0, 5, "stone_stairs", 2, 0, 1, null, 2, "stone");
    assertEquals("minecraft:air", t.get(0, 4, 1));
    assertNull(t.get(0, 5, 1));
    assertEquals("minecraft:stone", t.get(0, 1, 2));
    assertNull(t.get(3, 0, 1));
  }

  @Test
  void aDiagonalFlightIsRefused() {
    assertThrows(
        IllegalArgumentException.class,
        () -> Stairs.flight(new Template("x", 3, 3, 3), 0, 2, 0, 1, 1, 1, "stone_stairs"));
  }

  @Test
  void aSpiralDropsThreeBlocksPerSideAndEndsAtACorner() {
    final Template t = new Template("x", 7, 20, 7);
    final Stairs.SpiralEnd end = Stairs.spiral(t, 0, 0, 18, 5, "stone_stairs", "minecraft:stone");
    assertEquals(new Stairs.SpiralEnd(5, 0, 3), end);
    assertEquals("minecraft:stone", t.get(0, 18, 0));
    assertEquals("minecraft:stone_stairs[facing=west,half=bottom,shape=straight]", t.get(2, 18, 0));
    assertEquals("minecraft:stone", t.get(5, 3, 0));
  }

  @Test
  void aSpiralWithNoSidesIsJustALanding() {
    final Template t = new Template("x", 2, 3, 2);
    assertEquals(
        new Stairs.SpiralEnd(0, 0, 1), Stairs.spiral(t, 0, 0, 1, 0, "s", "minecraft:stone", 1));
    assertEquals("minecraft:stone", t.get(1, 2, 1));
  }
}
