package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class CellCutTest {

  @ParameterizedTest
  @CsvSource({"-0.1, 1.0", "0.0, 1.1", "0.5, 0.5", "0.7, 0.2"})
  @DisplayName("a cut must lie inside its cell and keep something")
  void aCutLiesInsideItsCell(final double low, final double high) {
    assertThrows(IllegalArgumentException.class, () -> CellCut.rows(low, high));
  }

  @ParameterizedTest
  @EnumSource(Direction.Axis.class)
  @DisplayName("a cut along one axis leaves the other two whole")
  void aCutAlongOneAxisLeavesTheOthersWhole(final Direction.Axis axis) {
    final CellCut cut = CellCut.WHOLE.along(axis, 0.25, 0.5);
    for (final Direction.Axis other : Direction.Axis.values()) {
      assertEquals(other == axis ? 0.25 : 0.0, cut.min(other));
      assertEquals(other == axis ? 0.5 : 1.0, cut.max(other));
    }
  }

  @Test
  @DisplayName("only the whole cell counts as whole")
  void onlyTheWholeCellIsWhole() {
    assertTrue(CellCut.rows(0.0, 1.0).isWhole());
    assertFalse(CellCut.rows(0.0, 0.75).isWhole());
  }
}
