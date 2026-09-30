package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PanelPieceTest {

  @Test
  @DisplayName("a piece running the full height of its cell is drawn without cutting")
  void aFullPieceIsWhole() {
    assertTrue(new PanelPiece(BlockPos.ORIGIN, Vec3d.ZERO, 0.0, 1.0).isWholeCell());
    assertFalse(new PanelPiece(BlockPos.ORIGIN, Vec3d.ZERO, 0.0, 0.75).isWholeCell());
  }

  @ParameterizedTest
  @CsvSource({"-0.1, 1.0", "0.0, 1.1", "0.5, 0.5", "0.7, 0.2"})
  @DisplayName("a piece must lie inside its cell and have some height")
  void aPieceLiesInsideItsCell(final double low, final double high) {
    assertThrows(
        IllegalArgumentException.class,
        () -> new PanelPiece(BlockPos.ORIGIN, Vec3d.ZERO, low, high));
  }
}
