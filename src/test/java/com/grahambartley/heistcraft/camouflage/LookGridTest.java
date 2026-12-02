package com.grahambartley.heistcraft.camouflage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LookGridTest {

  private static final LookGrid<String> GRID =
      new LookGrid<>(2, 3, List.of("a", "b", "c", "d", "e", "f"));

  @Test
  @DisplayName("cells read by column and row")
  void readsByColumnAndRow() {
    assertEquals("a", GRID.at(0, 0));
    assertEquals("c", GRID.at(0, 2));
    assertEquals("d", GRID.at(1, 0));
    assertEquals("f", GRID.at(1, 2));
  }

  @Test
  @DisplayName("changing one cell leaves the others and the original alone")
  void changesOneCell() {
    final LookGrid<String> changed = GRID.with(1, 1, "z");

    assertEquals("z", changed.at(1, 1));
    assertEquals("e", GRID.at(1, 1));
    assertEquals("d", changed.at(1, 0));
  }

  @Test
  @DisplayName("a grid needs exactly one look per cell, and a cell must be in it")
  void refusesBadShapes() {
    assertThrows(IllegalArgumentException.class, () -> new LookGrid<>(2, 2, List.of("a")));
    assertThrows(IllegalArgumentException.class, () -> GRID.at(2, 0));
  }
}
