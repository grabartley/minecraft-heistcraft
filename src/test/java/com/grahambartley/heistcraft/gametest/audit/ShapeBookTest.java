package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShapeBookTest {

  private static final ShapeBook BOOK = new ShapeBook();

  @ParameterizedTest
  @CsvSource({"north,1,east", "east,2,west", "south,3,east"})
  void turnsFacing(final String facing, final int turns, final String turned) {
    final AuditCell cell = BOOK.cell("minecraft:ladder", Map.of("facing", facing), turns);
    assertEquals(turned, cell.property("facing"));
  }

  @Test
  @DisplayName("a fence arm turns with its piece")
  void turnsConnections() {
    final AuditCell cell =
        BOOK.cell("minecraft:oak_fence", Map.of("north", "true", "east", "false"), 1);
    assertEquals("true", cell.property("east"));
    assertEquals("false", cell.property("south"));
  }

  @Test
  void aHorizontalChainSwapsAxis() {
    assertEquals("z", BOOK.cell("minecraft:chain", Map.of("axis", "x"), 1).property("axis"));
    assertEquals("y", BOOK.cell("minecraft:chain", Map.of("axis", "y"), 1).property("axis"));
  }

  @Test
  void traitsAreSet() {
    assertTrue(BOOK.cell("minecraft:ladder", Map.of()).climbable());
    assertTrue(BOOK.cell("minecraft:water", Map.of()).water());
    assertTrue(BOOK.cell("minecraft:lava", Map.of()).hazard());
    assertFalse(BOOK.cell("minecraft:stone", Map.of()).hazard());
  }
}
