package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;
import org.joml.Vector3f;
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

  @ParameterizedTest
  @CsvSource({"0", "90", "180", "270", "-90", "450"})
  @DisplayName("a cut seen in a turned model covers what the turned model draws inside the cut")
  void aCutInATurnedModelCoversTheSameBox(final int degrees) {
    final CellCut world = new CellCut(0.25, 0.0, 0.1, 0.5, 1.0, 0.9);
    final CellCut model = world.inModelTurned(degrees);
    final Quaternionf turn = RotationAxis.POSITIVE_Y.rotationDegrees(-degrees);
    for (final double x : new double[] {model.minX(), model.maxX()}) {
      for (final double z : new double[] {model.minZ(), model.maxZ()}) {
        final Vector3f corner =
            turn.transform(new Vector3f((float) x - 0.5f, 0, (float) z - 0.5f)).add(0.5f, 0, 0.5f);
        assertTrue(
            Math.abs(corner.x() - world.minX()) < 1e-6
                || Math.abs(corner.x() - world.maxX()) < 1e-6);
        assertTrue(
            Math.abs(corner.z() - world.minZ()) < 1e-6
                || Math.abs(corner.z() - world.maxZ()) < 1e-6);
      }
    }
    assertEquals(world.minY(), model.minY());
    assertEquals(world.maxY(), model.maxY());
  }
}
