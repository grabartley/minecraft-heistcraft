package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AuditGridTest {

  @Test
  @DisplayName("a cell outside the grid or never set reads as air")
  void missingCellsAreAir() {
    final AuditGrid grid = new AuditGrid(-1, -1, -1, 1, 1, 1);
    assertTrue(grid.isUnset(0, 0, 0));
    assertSame(AuditCell.AIR, grid.at(0, 0, 0));
    assertSame(AuditCell.AIR, grid.at(5, 5, 5));
    assertFalse(grid.isUnset(5, 5, 5));
  }

  @Test
  @DisplayName("a change to a copy leaves the first grid alone")
  void copiesAreSeparate() {
    final AuditGrid grid = new AuditGrid(0, 0, 0, 1, 1, 1);
    final AuditGrid changed = grid.with(copy -> copy.put(1, 1, 1, AuditCell.WALL));
    assertSame(AuditCell.WALL, changed.at(1, 1, 1));
    assertSame(AuditCell.AIR, grid.at(1, 1, 1));
  }

  @Test
  void visitsEverySetCell() {
    final AuditGrid grid = new AuditGrid(0, 0, 0, 2, 2, 2);
    grid.put(1, 2, 0, AuditCell.WALL);
    grid.put(2, 0, 1, AuditCell.GROUND);
    final int[] seen = {0};
    grid.forEachCell((x, y, z, cell) -> seen[0]++);
    assertEquals(2, seen[0]);
  }
}
